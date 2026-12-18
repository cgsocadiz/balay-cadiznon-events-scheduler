package com.cgso.balaycadiznoneventsscheduler.data.repository

import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class EventRepository(
    private val isFirebaseAvailable: Boolean
) {
    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) Firebase.firestore else null

    fun observeEvents(): Flow<Result<List<EventBooking>>> {
        val db = firestore ?: return flowOf(Result.success(emptyList()))
        return callbackFlow {
            val registration = db.collection(COLLECTION_EVENTS)
                .orderBy("startTime", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(Result.failure(error))
                        return@addSnapshotListener
                    }
                    val events = snapshot?.documents
                        ?.map { EventBooking.fromDocument(it) }
                        .orEmpty()
                    trySend(Result.success(events))
                }
            awaitClose { registration.remove() }
        }
    }

    suspend fun createEvent(event: EventBooking, createdByUid: String): Result<String> {
        val db = firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))
        return try {
            val now = Timestamp.now()
            val payload = event.toFirestoreMap(
                createdByUid = createdByUid,
                createdTimestamp = now,
                updatedTimestamp = now
            )
            val docRef = db.collection(COLLECTION_EVENTS).add(payload).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to create event booking."))
        }
    }

    suspend fun updateEvent(event: EventBooking): Result<Unit> {
        val db = firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))
        if (event.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Missing event ID."))
        }
        return try {
            val payload = event.toFirestoreMap(
                createdByUid = event.createdBy,
                createdTimestamp = event.createdAt,
                updatedTimestamp = Timestamp.now()
            )
            db.collection(COLLECTION_EVENTS)
                .document(event.id)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to update event booking."))
        }
    }

    suspend fun updateEventStatus(existingEvent: EventBooking, newStatus: EventStatus): Result<Unit> {
        return updateEvent(existingEvent.copy(status = newStatus))
    }

    suspend fun recordPayment(
        existingEvent: EventBooking,
        amountDue: Double,
        amountPaid: Double,
        paymentStatus: PaymentStatus,
        orNumber: String?,
        paymentDate: Timestamp?
    ): Result<Unit> {
        val updated = existingEvent.copy(
            amountDue = amountDue.coerceAtLeast(0.0),
            amountPaid = amountPaid.coerceAtLeast(0.0),
            paymentStatus = paymentStatus,
            orNumber = orNumber?.trim()?.takeIf { it.isNotEmpty() },
            paymentDate = paymentDate
        )
        return updateEvent(updated)
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        val db = firestore
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))
        return try {
            db.collection(COLLECTION_EVENTS).document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to delete event booking."))
        }
    }

    companion object {
        const val COLLECTION_EVENTS = "events"
    }
}
