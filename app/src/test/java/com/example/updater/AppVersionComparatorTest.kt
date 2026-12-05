package com.example.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionComparatorTest {

    @Test
    fun isNewerVersion_sameVersion_returnsFalse() {
        assertFalse(AppVersionComparator.isNewerVersion("v1.1.0", "1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("1.1.0", "1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("V1.1.0", "v1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("v1.2", "1.2.0"))
    }

    @Test
    fun isNewerVersion_newerMinorOrPatch_returnsTrue() {
        assertTrue(AppVersionComparator.isNewerVersion("v1.2.0", "1.1.0"))
        assertTrue(AppVersionComparator.isNewerVersion("v1.1.1", "1.1.0"))
        assertTrue(AppVersionComparator.isNewerVersion("v2.0.0", "1.9.9"))
        assertTrue(AppVersionComparator.isNewerVersion("v1.2.1", "1.2"))
    }

    @Test
    fun isNewerVersion_multiDigitSegment_comparesNumericallyNotLexicographically() {
        assertTrue(AppVersionComparator.isNewerVersion("v1.10.0", "1.9.0"))
        assertTrue(AppVersionComparator.isNewerVersion("v1.2.10", "1.2.9"))
        assertTrue(AppVersionComparator.isNewerVersion("v10.0.0", "9.9.9"))
        assertFalse(AppVersionComparator.isNewerVersion("v1.9.0", "1.10.0"))
    }

    @Test
    fun isNewerVersion_olderVersion_returnsFalse() {
        assertFalse(AppVersionComparator.isNewerVersion("v1.0.9", "1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("v0.9.9", "1.0.0"))
        assertFalse(AppVersionComparator.isNewerVersion("v1.1.0", "1.2.0"))
    }

    @Test
    fun isNewerVersion_malformedOrBlank_returnsFalse() {
        assertFalse(AppVersionComparator.isNewerVersion("", "1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("v1.2.0", ""))
        assertFalse(AppVersionComparator.isNewerVersion("invalid", "1.1.0"))
        assertFalse(AppVersionComparator.isNewerVersion("v1.a.0", "1.1.0"))
    }

    @Test
    fun selectApkAsset_picksPrefixedApkOverOtherFiles() {
        val assets = listOf(
            GitHubReleaseAsset(
                name = "checksums.txt",
                browserDownloadUrl = "https://github.com/ghufronrosyid/POH-Order/releases/download/v1.2.0/checksums.txt",
                size = 512L
            ),
            GitHubReleaseAsset(
                name = "other-debug.apk",
                browserDownloadUrl = "https://github.com/ghufronrosyid/POH-Order/releases/download/v1.2.0/other-debug.apk",
                size = 10_000_000L
            ),
            GitHubReleaseAsset(
                name = "poh-order-admin-v1.2.0.apk",
                browserDownloadUrl = "https://github.com/ghufronrosyid/POH-Order/releases/download/v1.2.0/poh-order-admin-v1.2.0.apk",
                size = 24_500_000L
            )
        )
        val picked = AppVersionComparator.selectApkAsset(assets)
        assertNotNull(picked)
        assertEquals("poh-order-admin-v1.2.0.apk", picked?.name)
        assertTrue(picked!!.browserDownloadUrl.endsWith("poh-order-admin-v1.2.0.apk"))
    }

    @Test
    fun selectApkAsset_returnsNullWhenNoHttpsApkExists() {
        val assets = listOf(
            GitHubReleaseAsset(name = "notes.md", browserDownloadUrl = "https://example.com/notes.md"),
            GitHubReleaseAsset(name = "poh-order-admin-v1.2.0.apk", browserDownloadUrl = "http://insecure.example.com/app.apk")
        )
        assertNull(AppVersionComparator.selectApkAsset(assets))
    }

    @Test
    fun formatReleaseNotes_truncatesLongBodyAndHandlesEmpty() {
        assertTrue(AppVersionComparator.formatReleaseNotes(null).isNotBlank())
        val longText = "A".repeat(2000)
        val truncated = AppVersionComparator.formatReleaseNotes(longText, maxChars = 100)
        assertTrue(truncated.length <= 102)
        assertTrue(truncated.endsWith("…"))
    }
}
