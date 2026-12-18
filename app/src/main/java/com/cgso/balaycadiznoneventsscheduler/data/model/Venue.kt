package com.cgso.balaycadiznoneventsscheduler.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class Venue(
    val id: String = DEFAULT_VENUE_ID,
    val name: String = DEFAULT_VENUE_NAME,
    val capacity: Int = 300,
    val defaultRate: Double = 15000.0,
    val isActive: Boolean = true
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "name" to name.trim(),
        "capacity" to capacity,
        "defaultRate" to defaultRate,
        "isActive" to isActive
    )

    companion object {
        const val DEFAULT_VENUE_ID = "balay_cadiznon"
        const val DEFAULT_VENUE_NAME = "Balay Cadiznon"

        val Default = Venue()

        fun fromDocument(doc: DocumentSnapshot): Venue {
            return Venue(
                id = doc.id,
                name = doc.getString("name").orEmpty().ifBlank { DEFAULT_VENUE_NAME },
                capacity = (doc.getLong("capacity") ?: 300L).toInt(),
                defaultRate = doc.getDouble("defaultRate")
                    ?: doc.getLong("defaultRate")?.toDouble()
                    ?: 0.0,
                isActive = doc.getBoolean("isActive") ?: true
            )
        }
    }
}
