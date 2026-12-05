package com.example.updater

import com.squareup.moshi.Json
import java.util.Locale

data class GitHubReleaseAsset(
    val name: String = "",
    @Json(name = "browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0L
)

data class GitHubReleaseResponse(
    @Json(name = "tag_name") val tagName: String = "",
    val name: String? = null,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val assets: List<GitHubReleaseAsset> = emptyList()
)

data class AppUpdateInfo(
    val currentVersion: String,
    val latestVersion: String,
    val tagName: String,
    val releaseNotes: String,
    val apkFileName: String,
    val downloadUrl: String,
    val assetSizeBytes: Long
)

/**
 * Pure version parsing, semantic comparison, and GitHub release asset helpers.
 * Kept free of Android framework dependencies so all logic is directly unit-tested.
 */
object AppVersionComparator {

    private const val APK_PREFIX = "poh-order-admin-"
    private const val APK_SUFFIX = ".apk"
    private const val MAX_RELEASE_NOTES_CHARS = 1200

    /**
     * Strips leading 'v'/'V' and whitespace from a version string (e.g. "v1.1.0" -> "1.1.0").
     */
    fun normalizeVersion(version: String): String {
        val trimmed = version.trim()
        return if (trimmed.startsWith("v", ignoreCase = true)) {
            trimmed.substring(1).trim()
        } else {
            trimmed
        }
    }

    /**
     * Parses numeric dot-separated version segments. Returns null if blank or malformed.
     * Strips optional pre-release/build suffixes (e.g. "1.2.0-rc1" -> [1, 2, 0]).
     */
    fun parseVersionSegments(version: String): List<Int>? {
        val normalized = normalizeVersion(version)
        if (normalized.isEmpty()) return null
        val core = normalized.substringBefore('-').substringBefore('+').trim()
        if (core.isEmpty()) return null
        val parts = core.split('.')
        if (parts.isEmpty()) return null
        val segments = ArrayList<Int>(parts.size)
        for (part in parts) {
            if (part.isEmpty() || !part.all { it.isDigit() }) return null
            val num = part.toIntOrNull() ?: return null
            if (num < 0) return null
            segments.add(num)
        }
        return segments
    }

    /**
     * Returns true strictly when [latest] is numerically newer than [current].
     * Compares segment-by-segment as integers (so "v1.10.0" > "1.9.0").
     */
    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestSegments = parseVersionSegments(latest) ?: return false
        val currentSegments = parseVersionSegments(current) ?: return false
        val maxLen = maxOf(latestSegments.size, currentSegments.size)
        for (i in 0 until maxLen) {
            val l = latestSegments.getOrElse(i) { 0 }
            val c = currentSegments.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    /**
     * Selects the release APK asset from GitHub's `assets[]` list.
     * Prioritizes files starting with `poh-order-admin-` and ending with `.apk`,
     * falling back to any `.apk` asset with a valid HTTPS `browser_download_url`.
     */
    fun selectApkAsset(assets: List<GitHubReleaseAsset>): GitHubReleaseAsset? {
        val validApkAssets = assets.filter { asset ->
            asset.name.trim().endsWith(APK_SUFFIX, ignoreCase = true) &&
                asset.browserDownloadUrl.trim().startsWith("https://", ignoreCase = true)
        }
        return validApkAssets.firstOrNull { asset ->
            asset.name.trim().startsWith(APK_PREFIX, ignoreCase = true)
        } ?: validApkAssets.firstOrNull()
    }

    /**
     * Cleans and safely truncates GitHub release notes for display on the update screen.
     */
    fun formatReleaseNotes(body: String?, maxChars: Int = MAX_RELEASE_NOTES_CHARS): String {
        val cleaned = body?.trim().orEmpty()
        if (cleaned.isEmpty()) {
            return "Peningkatan stabilitas, perbaikan bug, dan penyempurnaan kinerja aplikasi POH Order Admin."
        }
        return if (cleaned.length > maxChars) {
            cleaned.take(maxChars).trimEnd() + "\n…"
        } else {
            cleaned
        }
    }

    fun formatMegabytes(bytes: Long): String {
        if (bytes <= 0L) return "0.0 MB"
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    fun sanitizeApkFileName(rawName: String, fallbackTag: String): String {
        val cleaned = rawName.trim()
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        return if (cleaned.endsWith(APK_SUFFIX, ignoreCase = true) && cleaned.length > APK_SUFFIX.length) {
            cleaned
        } else {
            val safeTag = normalizeVersion(fallbackTag).replace(Regex("[^A-Za-z0-9._-]"), "_")
            "${APK_PREFIX}v${safeTag.ifEmpty { "latest" }}$APK_SUFFIX"
        }
    }
}
