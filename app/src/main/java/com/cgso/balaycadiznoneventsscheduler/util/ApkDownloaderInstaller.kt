package com.cgso.balaycadiznoneventsscheduler.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object ApkDownloaderInstaller {
    private const val UPDATES_DIR = "updates"
    private const val APK_FILENAME = "balay-cadiznon-update.apk"
    private const val MAX_REDIRECTS = 8

    fun getInstalledVersionCode(context: Context): Long {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return PackageInfoCompat.getLongVersionCode(info)
    }

    fun getInstalledVersionName(context: Context): String {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return info.versionName.orEmpty().ifBlank { "1.0" }
    }

    fun canRequestPackageInstalls(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun clearCachedApks(context: Context) {
        runCatching {
            File(context.cacheDir, UPDATES_DIR).deleteRecursively()
        }
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        versionCode: Long = 0L,
        onProgress: (Float?) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!apkUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Only HTTPS download links are allowed."))
        }

        try {
            val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.deleteRecursively() }
            val targetName = if (versionCode > 0L) "balay-cadiznon-v$versionCode.apk" else APK_FILENAME
            val tempFile = File(updatesDir, "$targetName.tmp")
            val finalFile = File(updatesDir, targetName)

            val connection = openFollowingRedirects(apkUrl)
            try {
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    return@withContext Result.failure(
                        IllegalStateException("Download failed (HTTP $responseCode). Verify the APK link.")
                    )
                }

                val totalBytes = connection.contentLengthLong
                onProgress(if (totalBytes > 0) 0f else null)

                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }
            } finally {
                connection.disconnect()
            }

            if (tempFile.length() < 100_000L) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalStateException("Downloaded file does not appear to be a valid APK. Make sure the link is a direct APK download URL.")
                )
            }

            if (finalFile.exists()) finalFile.delete()
            tempFile.renameTo(finalFile)
            onProgress(1f)
            Result.success(finalFile)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unable to download update. Check your connection."))
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return try {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unable to open Android package installer."))
        }
    }

    private fun openFollowingRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects <= MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "BalayCadiznonEventsScheduler-Android")
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("Accept-Encoding", "identity")
            }
            val code = conn.responseCode
            if (code in listOf(
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308
                )
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank() || !location.startsWith("https://", ignoreCase = true)) {
                    throw IllegalStateException("Invalid redirect URL while downloading update.")
                }
                currentUrl = location
                redirects++
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK.")
    }
}
