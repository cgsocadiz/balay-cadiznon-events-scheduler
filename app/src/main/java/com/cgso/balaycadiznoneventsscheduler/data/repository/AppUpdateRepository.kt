package com.cgso.balaycadiznoneventsscheduler.data.repository

import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf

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
}
