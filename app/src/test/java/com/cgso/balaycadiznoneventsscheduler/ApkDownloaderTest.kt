package com.cgso.balaycadiznoneventsscheduler

import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.cgso.balaycadiznoneventsscheduler.util.ApkDownloaderInstaller
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApkDownloaderTest {

    @Test
    fun parseDohIpv4Answer_skipsCnameAndReturnsFirstValidIpv4() {
        val dohJson = """
            {
              "Status": 0,
              "Answer": [
                {"name": "objects.githubusercontent.com.", "type": 5, "TTL": 300, "data": "github.map.fastly.net."},
                {"name": "github.map.fastly.net.", "type": 1, "TTL": 60, "data": "185.199.108.133"},
                {"name": "github.map.fastly.net.", "type": 1, "TTL": 60, "data": "185.199.109.133"}
              ]
            }
        """.trimIndent()

        assertEquals("185.199.108.133", ApkDownloaderInstaller.parseDohIpv4Answer(dohJson))
    }

    @Test
    fun parseDohIpv4Answer_rejectsInvalidIpsAndEmptyAnswers() {
        val invalidJson = """
            {
              "Status": 0,
              "Answer": [
                {"name": "github.com.", "type": 28, "data": "2606:50c0:8000::154"},
                {"name": "github.com.", "type": 1, "data": "999.10.10.10"}
              ]
            }
        """.trimIndent()

        assertNull(ApkDownloaderInstaller.parseDohIpv4Answer(invalidJson))
        assertNull(ApkDownloaderInstaller.parseDohIpv4Answer("not json"))
    }

    @Test
    fun resolveRedirectUrl_handlesRelativeAndAbsoluteLocations() {
        val base = "https://github.com/cgsocadiz/balay-cadiznon-events-scheduler/releases/download/v1.0.3/app.apk"
        assertEquals(
            "https://github.com/cgsocadiz/other/app.apk",
            ApkDownloaderInstaller.resolveRedirectUrl(base, "/cgsocadiz/other/app.apk")
        )
        assertEquals(
            "https://objects.githubusercontent.com/github-production-release-asset/123.apk",
            ApkDownloaderInstaller.resolveRedirectUrl(base, "https://objects.githubusercontent.com/github-production-release-asset/123.apk")
        )
    }

    @Test
    fun candidateUrls_deduplicatesAndFiltersHttpsOnly() {
        val info = AppUpdateInfo(
            latestVersionCode = 103L,
            latestVersionName = "1.0.3",
            apkUrl = "https://github.com/example/v1.0.3.apk",
            fallbackApkUrl = "https://mirror.example.com/v1.0.3.apk"
        )
        assertEquals(
            listOf("https://github.com/example/v1.0.3.apk", "https://mirror.example.com/v1.0.3.apk"),
            info.candidateUrls()
        )

        val duplicateOrInsecure = info.copy(fallbackApkUrl = "http://insecure.example.com/app.apk")
        assertEquals(
            listOf("https://github.com/example/v1.0.3.apk"),
            duplicateOrInsecure.candidateUrls()
        )
    }
}
