package com.cgso.balaycadiznoneventsscheduler.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

enum class EventCategory(val value: String, val label: String) {
    GOVERNMENT("government", "Government"),
    PRIVATE("private", "Private");

    companion object {
        fun fromValue(value: String?): EventCategory =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: GOVERNMENT
    }
}

enum class EventStatus(val value: String, val label: String) {
    TENTATIVE("tentative", "Tentative"),
    CONFIRMED("confirmed", "Confirmed"),
    CANCELLED("cancelled", "Cancelled");

    companion object {
        fun fromValue(value: String?): EventStatus =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: TENTATIVE
    }
}

enum class PaymentStatus(val value: String, val label: String) {
    EXEMPT("exempt", "Exempt"),
    UNPAID("unpaid", "Unpaid"),
    PARTIAL("partial", "Partial"),
    PAID("paid", "Paid"),
    WAIVED("waived", "Waived");

    val requiresCollection: Boolean
        get() = this == UNPAID || this == PARTIAL

    companion object {
        fun fromValue(value: String?): PaymentStatus =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: EXEMPT
    }
}

data class EventBooking(
    val id: String = "",
    val venueId: String = Venue.DEFAULT_VENUE_ID,
    val venueName: String = Venue.DEFAULT_VENUE_NAME,
    val title: String = "",
    val organizer: String = "",
    val contactInfo: String = "",
    val category: EventCategory = EventCategory.GOVERNMENT,
    val status: EventStatus = EventStatus.TENTATIVE,
    val paymentStatus: PaymentStatus = PaymentStatus.EXEMPT,
    val amountDue: Double = 0.0,
    val amountPaid: Double = 0.0,
    val orNumber: String? = null,
    val paymentDate: Timestamp? = null,
    val startTime: Timestamp = Timestamp.now(),
    val endTime: Timestamp = Timestamp.now(),
    val notes: String = "",
    val createdBy: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    val balanceDue: Double
        get() = when {
            status == EventStatus.CANCELLED -> 0.0
            paymentStatus == PaymentStatus.EXEMPT || paymentStatus == PaymentStatus.WAIVED -> 0.0
            else -> (amountDue - amountPaid).coerceAtLeast(0.0)
        }

    fun startLocalDateTime(zoneId: ZoneId = ZoneId.systemDefault()): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochSecond(startTime.seconds, startTime.nanoseconds.toLong()), zoneId)

    fun endLocalDateTime(zoneId: ZoneId = ZoneId.systemDefault()): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochSecond(endTime.seconds, endTime.nanoseconds.toLong()), zoneId)

    fun startLocalDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        startLocalDateTime(zoneId).toLocalDate()

    fun endLocalDateInclusive(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        val startDt = startLocalDateTime(zoneId)
        val endDt = endLocalDateTime(zoneId)
        val startDate = startDt.toLocalDate()
        val endDate = endDt.toLocalDate()
        return when {
            endDate.isBefore(startDate) -> startDate
            endDate.isAfter(startDate) && endDt.toLocalTime() == java.time.LocalTime.MIDNIGHT -> endDate.minusDays(1)
            else -> endDate
        }
    }

    fun coveredDates(zoneId: ZoneId = ZoneId.systemDefault()): List<LocalDate> {
        val start = startLocalDate(zoneId)
        val end = endLocalDateInclusive(zoneId)
        val dates = mutableListOf<LocalDate>()
        var cursor = start
        var guard = 0
        while (!cursor.isAfter(end) && guard < 62) {
            dates.add(cursor)
            cursor = cursor.plusDays(1)
            guard++
        }
        return dates
    }

    fun coversDate(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Boolean {
        val start = startLocalDate(zoneId)
        val end = endLocalDateInclusive(zoneId)
        return !date.isBefore(start) && !date.isAfter(end)
    }

    fun overlapsWith(otherStart: Timestamp, otherEnd: Timestamp): Boolean {
        if (status == EventStatus.CANCELLED) return false
        val startMs = startTime.toDate().time
        val endMs = endTime.toDate().time
        val oStartMs = otherStart.toDate().time
        val oEndMs = otherEnd.toDate().time
        return startMs < oEndMs && oStartMs < endMs
    }

    fun toFirestoreMap(
        createdByUid: String = createdBy,
        createdTimestamp: Timestamp = createdAt,
        updatedTimestamp: Timestamp = updatedAt
    ): Map<String, Any?> = mapOf(
        "venueId" to venueId.trim(),
        "venueName" to venueName.trim(),
        "title" to title.trim(),
        "organizer" to organizer.trim(),
        "contactInfo" to contactInfo.trim(),
        "category" to category.value,
        "status" to status.value,
        "paymentStatus" to paymentStatus.value,
        "amountDue" to amountDue.coerceAtLeast(0.0),
        "amountPaid" to amountPaid.coerceAtLeast(0.0),
        "orNumber" to orNumber?.trim()?.takeIf { it.isNotEmpty() },
        "paymentDate" to paymentDate,
        "startTime" to startTime,
        "endTime" to endTime,
        "notes" to notes.trim(),
        "createdBy" to createdByUid,
        "createdAt" to createdTimestamp,
        "updatedAt" to updatedTimestamp
    )

    companion object {
        fun fromDocument(doc: DocumentSnapshot): EventBooking {
            return EventBooking(
                id = doc.id,
                venueId = doc.getString("venueId").orEmpty().ifBlank { Venue.DEFAULT_VENUE_ID },
                venueName = doc.getString("venueName").orEmpty().ifBlank { Venue.DEFAULT_VENUE_NAME },
                title = doc.getString("title").orEmpty(),
                organizer = doc.getString("organizer").orEmpty(),
                contactInfo = doc.getString("contactInfo").orEmpty(),
                category = EventCategory.fromValue(doc.getString("category")),
                status = EventStatus.fromValue(doc.getString("status")),
                paymentStatus = PaymentStatus.fromValue(doc.getString("paymentStatus")),
                amountDue = doc.getDouble("amountDue")
                    ?: doc.getLong("amountDue")?.toDouble()
                    ?: 0.0,
                amountPaid = doc.getDouble("amountPaid")
                    ?: doc.getLong("amountPaid")?.toDouble()
                    ?: 0.0,
                orNumber = doc.getString("orNumber"),
                paymentDate = doc.getTimestamp("paymentDate"),
                startTime = doc.getTimestamp("startTime") ?: Timestamp.now(),
                endTime = doc.getTimestamp("endTime") ?: Timestamp.now(),
                notes = doc.getString("notes").orEmpty(),
                createdBy = doc.getString("createdBy").orEmpty(),
                createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now()
            )
        }
    }
}
