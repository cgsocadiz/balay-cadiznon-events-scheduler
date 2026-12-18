package com.cgso.balaycadiznoneventsscheduler.data.repository

import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class VenueRepository(
    private val isFirebaseAvailable: Boolean
) {
    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) Firebase.firestore else null

    fun observeVenues(): Flow<List<Venue>> {
        val db = firestore ?: return flowOf(listOf(Venue.Default))
        return callbackFlow {
            val registration = db.collection(COLLECTION_VENUES)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        return@addSnapshotListener
                    }
                    val venues = snapshot.documents
                        .map { Venue.fromDocument(it) }
                        .sortedBy { it.name.lowercase() }
                    trySend(venues.ifEmpty { listOf(Venue.Default) })
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun saveVenue(venue: Venue): Result<Unit> {
        val db = firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))
        return try {
            db.collection(COLLECTION_VENUES)
                .document(venue.id.ifBlank { Venue.DEFAULT_VENUE_ID })
                .set(venue.toFirestoreMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to update venue settings."))
        }
    }

    companion object {
        const val COLLECTION_VENUES = "venues"
    }
}
