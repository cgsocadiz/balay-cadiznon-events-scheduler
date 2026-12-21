package com.cgso.balaycadiznoneventsscheduler.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class AppUpdateInfo(
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val apkUrl: String = "",
    val fallbackApkUrl: String = "",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false,
    val updatedAt: Timestamp = Timestamp.now()
) {
    fun isNewerThan(installedVersionCode: Long): Boolean =
        apkUrl.startsWith("https://", ignoreCase = true) && latestVersionCode > installedVersionCode

    fun candidateUrls(): List<String> = listOf(apkUrl.trim(), fallbackApkUrl.trim())
        .filter { it.startsWith("https://", ignoreCase = true) }
        .distinct()

    fun toFirestoreMap(): Map<String, Any> = buildMap {
        put("latestVersionCode", latestVersionCode)
        put("latestVersionName", latestVersionName.trim())
        put("apkUrl", apkUrl.trim())
        if (fallbackApkUrl.isNotBlank()) {
            put("fallbackApkUrl", fallbackApkUrl.trim())
        }
        put("releaseNotes", releaseNotes.trim())
        put("forceUpdate", forceUpdate)
        put("updatedAt", Timestamp.now())
    }

    companion object {
        const val COLLECTION_APP_CONFIG = "app_config"
        const val DOC_ANDROID_RELEASE = "android_release"

        fun fromDocument(doc: DocumentSnapshot): AppUpdateInfo? {
            if (!doc.exists()) return null
            val versionCode = doc.getLong("latestVersionCode") ?: return null
            val url = doc.getString("apkUrl").orEmpty().trim()
            if (url.isBlank()) return null
            return AppUpdateInfo(
                latestVersionCode = versionCode,
                latestVersionName = doc.getString("latestVersionName").orEmpty().ifBlank { versionCode.toString() },
                apkUrl = url,
                fallbackApkUrl = doc.getString("fallbackApkUrl").orEmpty().trim(),
                releaseNotes = doc.getString("releaseNotes").orEmpty(),
                forceUpdate = doc.getBoolean("forceUpdate") ?: false,
                updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now()
            )
        }
    }
}
