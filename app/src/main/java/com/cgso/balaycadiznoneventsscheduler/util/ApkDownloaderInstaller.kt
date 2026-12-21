package com.cgso.balaycadiznoneventsscheduler.util

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

object ApkDownloaderInstaller {
    private const val UPDATES_DIR = "updates"
    private const val APK_FILENAME = "balay-cadiznon-update.apk"
    private const val MAX_REDIRECTS = 8
    private const val MAX_ATTEMPTS_PER_URL = 3
    private val IPV4_REGEX = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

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

    fun openDownloadInBrowser(context: Context, apkUrl: String): Result<Unit> {
        return try {
            if (!apkUrl.startsWith("https://", ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Only HTTPS download links are allowed."))
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unable to open browser."))
        }
    }

    fun clearCachedApks(context: Context) {
        runCatching {
            File(context.cacheDir, UPDATES_DIR).deleteRecursively()
        }
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        fallbackUrls: List<String> = emptyList(),
        versionCode: Long = 0L,
        onProgress: (Float?) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val urls = (listOf(apkUrl) + fallbackUrls)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        if (urls.isEmpty() || urls.any { !it.startsWith("https://", ignoreCase = true) }) {
            return@withContext Result.failure(IllegalArgumentException("Only HTTPS download links are allowed."))
        }

        if (!hasInternetCapability(context)) {
            return@withContext Result.failure(
                IllegalStateException("No internet connection detected. Connect to Wi-Fi or mobile data and try again.")
            )
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
        updatesDir.listFiles()?.forEach { it.deleteRecursively() }
        val targetName = if (versionCode > 0L) "balay-cadiznon-v$versionCode.apk" else APK_FILENAME
        val tempFile = File(updatesDir, "$targetName.tmp")
        val finalFile = File(updatesDir, targetName)

        var lastError: Exception? = null

        for (candidateUrl in urls) {
            for (attempt in 1..MAX_ATTEMPTS_PER_URL) {
                try {
                    if (tempFile.exists()) tempFile.delete()
                    val forceDoh = attempt > 1
                    downloadSingleUrl(
                        url = candidateUrl,
                        tempFile = tempFile,
                        preferDoh = forceDoh,
                        onProgress = onProgress
                    )

                    if (tempFile.length() < 100_000L) {
                        tempFile.delete()
                        throw IllegalStateException(
                            "Downloaded file does not appear to be a valid APK. Make sure the link is a direct APK download URL."
                        )
                    }

                    if (finalFile.exists()) finalFile.delete()
                    if (!tempFile.renameTo(finalFile)) {
                        tempFile.copyTo(finalFile, overwrite = true)
                        tempFile.delete()
                    }
                    onProgress(1f)
                    return@withContext Result.success(finalFile)
                } catch (e: Exception) {
                    if (tempFile.exists()) tempFile.delete()
                    lastError = e
                    val isRetryable = e is UnknownHostException || e is IOException
                    if (!isRetryable || attempt == MAX_ATTEMPTS_PER_URL) {
                        break
                    }
                    delay(500L * attempt)
                }
            }
        }

        Result.failure(Exception(toReadableDownloadError(lastError)))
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

    private fun downloadSingleUrl(
        url: String,
        tempFile: File,
        preferDoh: Boolean,
        onProgress: (Float?) -> Unit
    ) {
        val connection = openFollowingRedirects(url, preferDoh = preferDoh)
        try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IllegalStateException("Download failed (HTTP $responseCode). Verify the release link.")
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
    }

    private fun openFollowingRedirects(initialUrl: String, preferDoh: Boolean): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects <= MAX_REDIRECTS) {
            val conn = openResilientHttpsConnection(currentUrl, preferDoh = preferDoh)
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
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Invalid redirect URL while downloading update.")
                }
                val resolvedNext = resolveRedirectUrl(currentUrl, location)
                if (!resolvedNext.startsWith("https://", ignoreCase = true)) {
                    throw IllegalStateException("Invalid redirect URL while downloading update.")
                }
                currentUrl = resolvedNext
                redirects++
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK.")
    }

    private fun openResilientHttpsConnection(urlString: String, preferDoh: Boolean): HttpsURLConnection {
        val parsed = URL(urlString)
        val host = parsed.host

        // Try direct DoH-resolved IPv4 first if system DNS already failed on an earlier attempt
        if (preferDoh && !IPV4_REGEX.matches(host)) {
            resolveHostViaDoh(host)?.let { ip ->
                return openDirectIpHttpsConnection(parsed, ip)
            }
        }

        val standardConn = configureHeaders(parsed.openConnection() as HttpsURLConnection, hostHeader = null)
        return try {
            // Trigger DNS/connect now so UnknownHostException is caught and handled with DoH fallback
            standardConn.connect()
            standardConn
        } catch (dnsError: UnknownHostException) {
            standardConn.disconnect()
            val resolvedIp = if (!IPV4_REGEX.matches(host)) resolveHostViaDoh(host) else null
            if (resolvedIp != null) {
                openDirectIpHttpsConnection(parsed, resolvedIp).also { it.connect() }
            } else {
                throw dnsError
            }
        }
    }

    private fun openDirectIpHttpsConnection(originalUrl: URL, resolvedIp: String): HttpsURLConnection {
        val originalHost = originalUrl.host
        val hostHeader = if (originalUrl.port != -1) "$originalHost:${originalUrl.port}" else originalHost
        val ipUrl = URL(originalUrl.protocol, resolvedIp, originalUrl.port, originalUrl.file)
        val baseFactory = HttpsURLConnection.getDefaultSSLSocketFactory()
        val defaultVerifier = HttpsURLConnection.getDefaultHostnameVerifier()

        return configureHeaders(ipUrl.openConnection() as HttpsURLConnection, hostHeader = hostHeader).apply {
            sslSocketFactory = SniSSLSocketFactory(baseFactory, originalHost)
            hostnameVerifier = HostnameVerifier { _, session ->
                defaultVerifier.verify(originalHost, session)
            }
        }
    }

    private fun configureHeaders(conn: HttpsURLConnection, hostHeader: String?): HttpsURLConnection {
        return conn.apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = false
            if (!hostHeader.isNullOrBlank()) {
                setRequestProperty("Host", hostHeader)
            }
            setRequestProperty("User-Agent", "BalayCadiznonEventsScheduler-Android")
            setRequestProperty("Accept", "application/octet-stream")
            setRequestProperty("Accept-Encoding", "identity")
        }
    }

    private fun resolveHostViaDoh(host: String): String? {
        val encodedHost = URLEncoder.encode(host, "UTF-8")
        val dohEndpoints = listOf(
            "https://8.8.8.8/resolve?name=$encodedHost&type=A",
            "https://1.1.1.1/dns-query?name=$encodedHost&type=A"
        )
        for (endpoint in dohEndpoints) {
            val ip = runCatching {
                val conn = (URL(endpoint).openConnection() as HttpsURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/dns-json")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        parseDohIpv4Answer(body)
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
            if (ip != null) return ip
        }
        return null
    }

    internal fun parseDohIpv4Answer(jsonText: String): String? {
        val objectRegex = Regex("""\{[^{}]*\}""")
        val typeOneRegex = Regex(""""type"\s*:\s*1(?![0-9])""")
        val dataIpRegex = Regex(""""data"\s*:\s*"(\d{1,3}(?:\.\d{1,3}){3})"""")

        for (match in objectRegex.findAll(jsonText)) {
            val block = match.value
            if (!typeOneRegex.containsMatchIn(block)) continue
            val ip = dataIpRegex.find(block)?.groupValues?.getOrNull(1)?.trim() ?: continue
            if (isValidIpv4(ip)) {
                return ip
            }
        }
        return null
    }

    internal fun resolveRedirectUrl(currentUrl: String, location: String): String {
        return URL(URL(currentUrl), location.trim()).toString()
    }

    private fun isValidIpv4(ip: String): Boolean {
        if (!IPV4_REGEX.matches(ip)) return false
        return ip.split('.').all { part ->
            val num = part.toIntOrNull() ?: return false
            num in 0..255
        }
    }

    private fun hasInternetCapability(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun toReadableDownloadError(error: Exception?): String {
        return when (error) {
            is UnknownHostException ->
                "Unable to reach update server (DNS failed). Check your Wi-Fi or mobile data, or tap Open in Browser."
            else -> error?.localizedMessage ?: "Unable to download update. Check your connection."
        }
    }

    private class SniSSLSocketFactory(
        private val delegate: SSLSocketFactory,
        private val sniHost: String
    ) : SSLSocketFactory() {

        override fun getDefaultCipherSuites(): Array<String> = delegate.defaultCipherSuites

        override fun getSupportedCipherSuites(): Array<String> = delegate.supportedCipherSuites

        override fun createSocket(s: Socket?, host: String?, port: Int, autoClose: Boolean): Socket =
            applySni(delegate.createSocket(s, sniHost, port, autoClose))

        override fun createSocket(host: String?, port: Int): Socket =
            applySni(delegate.createSocket(host, port))

        override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket =
            applySni(delegate.createSocket(host, port, localHost, localPort))

        override fun createSocket(host: InetAddress?, port: Int): Socket =
            applySni(delegate.createSocket(host, port))

        override fun createSocket(
            address: InetAddress?,
            port: Int,
            localAddress: InetAddress?,
            localPort: Int
        ): Socket = applySni(delegate.createSocket(address, port, localAddress, localPort))

        private fun applySni(socket: Socket): Socket {
            if (socket is SSLSocket) {
                val params = socket.sslParameters
                params.serverNames = listOf(SNIHostName(sniHost))
                socket.sslParameters = params
            }
            return socket
        }
    }
}
