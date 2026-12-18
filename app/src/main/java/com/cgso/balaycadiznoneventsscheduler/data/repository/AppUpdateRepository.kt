package com.cgso.balaycadiznoneventsscheduler.data.repository

import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class AppUpdateRepository(
    private val isFirebaseAvailable: Boolean
) {
    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) Firebase.firestore else null

    fun observeLatestRelease(): Flow<AppUpdateInfo?> {
        val db = firestore ?: return flowOf(null)
        return callbackFlow {
            val registration = db.collection(AppUpdateInfo.COLLECTION_APP_CONFIG)
                .document(AppUpdateInfo.DOC_ANDROID_RELEASE)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        return@addSnapshotListener
                    }
                    trySend(AppUpdateInfo.fromDocument(snapshot))
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun publishRelease(updateInfo: AppUpdateInfo): Result<Unit> {
        val db = firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))
        if (!updateInfo.apkUrl.trim().startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("APK URL must start with https://"))
        }
        return try {
            db.collection(AppUpdateInfo.COLLECTION_APP_CONFIG)
                .document(AppUpdateInfo.DOC_ANDROID_RELEASE)
                .set(updateInfo.toFirestoreMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to publish update metadata."))
        }
    }
}
