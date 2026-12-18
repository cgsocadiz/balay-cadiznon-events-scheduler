package com.cgso.balaycadiznoneventsscheduler.data.model

import com.google.firebase.firestore.DocumentSnapshot

enum class MemberRole(val value: String, val label: String) {
    ADMIN("admin", "Admin"),
    MANAGER("manager", "Manager"),
    STAFF("staff", "Staff");

    val canManage: Boolean
        get() = this == ADMIN || this == MANAGER

    companion object {
        fun fromValue(value: String?): MemberRole =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: STAFF
    }
}

data class OfficeMember(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: MemberRole = MemberRole.STAFF,
    val isActive: Boolean = false
) {
    val canManage: Boolean
        get() = isActive && role.canManage

    val isAdmin: Boolean
        get() = isActive && role == MemberRole.ADMIN

    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                parts.size == 1 -> parts.first().take(2).uppercase()
                email.isNotBlank() -> email.take(2).uppercase()
                else -> "CG"
            }
        }

    companion object {
        fun fromDocument(doc: DocumentSnapshot): OfficeMember? {
            if (!doc.exists()) return null
            return OfficeMember(
                uid = doc.id,
                email = doc.getString("email").orEmpty(),
                fullName = doc.getString("fullName").orEmpty().ifBlank { doc.getString("email").orEmpty() },
                role = MemberRole.fromValue(doc.getString("role")),
                isActive = doc.getBoolean("isActive") ?: false
            )
        }
    }
}
