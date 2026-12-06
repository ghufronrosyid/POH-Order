package com.example.updater

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipFile

enum class UpdatePhase {
    IDLE,
    CHECKING,
    AVAILABLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    NEEDS_INSTALL_PERMISSION,
    INSTALLING,
    ERROR
}

sealed class ManualCheckOutcome {
    data class UpdateFound(val info: AppUpdateInfo) : ManualCheckOutcome()
    data class AlreadyUpToDate(val currentVersion: String) : ManualCheckOutcome()
    data class Failed(val message: String) : ManualCheckOutcome()
}

data class AppUpdateUiState(
    val phase: UpdatePhase = UpdatePhase.IDLE,
    val updateInfo: AppUpdateInfo? = null,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val progressPercent: Int = 0,
    val downloadedApkPath: String? = null,
    val errorMessage: String? = null,
    val isManualCheckRunning: Boolean = false
) {
    /**
     * Blocking fullscreen update screen is shown strictly when a newer release was found.
     * Never shown when checking fails, offline, or when already up-to-date.
     */
    val isBlockingFullscreenVisible: Boolean
        get() = updateInfo != null && phase != UpdatePhase.IDLE
}

/**
 * Self-hosted in-app updater backed by public GitHub Releases for `ghufronrosyid/POH-Order`.
 * Uses the existing OkHttp + Moshi stack (without cookies or auth tokens) to check latest release,
 * Android DownloadManager to download the `.apk` asset, and FileProvider to launch installation.
 */
object AppUpdaterManager {

    private const val TAG = "PohAppUpdater"
    private const val GITHUB_LATEST_RELEASE_URL =
        "https://api.github.com/repos/ghufronrosyid/POH-Order/releases/latest"
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val hasRunAutoCheckThisColdStart = AtomicBoolean(false)

    private val _uiState = MutableStateFlow(AppUpdateUiState())
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    @Volatile
    private var activeDownloadJob: Job? = null

    @Volatile
    private var activeDownloadId: Long? = null

    @Volatile
    private var downloadContext: Context? = null

    // Dedicated public HTTP client without POH admin cookies or any Authorization token.
    private val githubHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val releaseAdapter by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
            .adapter(GitHubReleaseResponse::class.java)
    }

    /**
     * Runs once per cold start after login/session restore.
     * Fails completely silently when offline or when GitHub API returns an error.
     */
    fun checkAutomaticallyOncePerColdStart(context: Context) {
        if (!hasRunAutoCheckThisColdStart.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            if (_uiState.value.isBlockingFullscreenVisible) return@launch
            when (val outcome = fetchAndCompareLatestRelease()) {
                is ManualCheckOutcome.UpdateFound -> {
                    _uiState.update {
                        it.copy(
                            phase = UpdatePhase.AVAILABLE,
                            updateInfo = outcome.info,
                            downloadedBytes = 0L,
                            totalBytes = outcome.info.assetSizeBytes.coerceAtLeast(0L),
                            progressPercent = 0,
                            downloadedApkPath = null,
                            errorMessage = null
                        )
                    }
                    Log.i(
                        TAG,
                        "Update available: ${outcome.info.currentVersion} -> ${outcome.info.latestVersion}"
                    )
                }
                is ManualCheckOutcome.AlreadyUpToDate -> {
                    Log.d(TAG, "App is already up-to-date (${outcome.currentVersion})")
                }
                is ManualCheckOutcome.Failed -> {
                    // Silent fallback on auto-check (offline/API error/timeout)
                    Log.d(TAG, "Silent auto update check skipped: ${outcome.message}")
                }
            }
            @Suppress("UNUSED_EXPRESSION")
            appContext
        }
    }

    /**
     * Runs a manual update check triggered from the Lainnya screen.
     */
    fun checkManually(
        context: Context,
        onOutcome: (ManualCheckOutcome) -> Unit
    ) {
        if (_uiState.value.isManualCheckRunning || _uiState.value.isBlockingFullscreenVisible) return
        val appContext = context.applicationContext
        _uiState.update { it.copy(isManualCheckRunning = true) }

        scope.launch {
            val outcome = fetchAndCompareLatestRelease()
            when (outcome) {
                is ManualCheckOutcome.UpdateFound -> {
                    _uiState.update {
                        it.copy(
                            isManualCheckRunning = false,
                            phase = UpdatePhase.AVAILABLE,
                            updateInfo = outcome.info,
                            downloadedBytes = 0L,
                            totalBytes = outcome.info.assetSizeBytes.coerceAtLeast(0L),
                            progressPercent = 0,
                            downloadedApkPath = null,
                            errorMessage = null
                        )
                    }
                }
                is ManualCheckOutcome.AlreadyUpToDate,
                is ManualCheckOutcome.Failed -> {
                    _uiState.update { it.copy(isManualCheckRunning = false) }
                }
            }
            withContext(Dispatchers.Main) {
                onOutcome(outcome)
            }
            @Suppress("UNUSED_EXPRESSION")
            appContext
        }
    }

    /**
     * K3: Jalan keluar dari layar update blocking.
     * Membatalkan unduhan yang sedang berjalan (bila ada) dan me-reset state
     * ke IDLE tanpa info update — overlay fullscreen hilang. Dipakai oleh
     * tombol "Nanti saja" saat fase ERROR dan saat logout, agar pengguna
     * tidak pernah terkunci di layar update (mis. unduhan gagal berulang,
     * ruang kosong, izin install ditolak) dan overlay tidak menutupi layar
     * login sesudah logout. Update akan ditawarkan lagi saat cold start /
     * cek manual berikutnya.
     *
     * AN-S2: pembatalan juga menghentikan unduhan di DownloadManager
     * (remove), bukan hanya polling progres — bila tidak, unduhan lanjut
     * diam-diam di latar belakang walau overlay sudah tertutup.
     */
    fun dismissUpdate() {
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        downloadContext?.let { ctx ->
            activeDownloadId?.let { id ->
                runCatching {
                    (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager)?.remove(id)
                }
            }
        }
        activeDownloadId = null
        _uiState.value = AppUpdateUiState()
    }

    /**
     * Starts downloading the update APK via Android DownloadManager into the app's
     * external Downloads directory, emitting live progress (bytes, MB, %) until ready to install.
     */
    fun startDownload(
        context: Context,
        onRequestUnknownSourcesPermission: (Intent) -> Unit
    ) {
        val info = _uiState.value.updateInfo ?: return
        val currentPhase = _uiState.value.phase
        if (currentPhase == UpdatePhase.DOWNLOADING) return

        val appContext = context.applicationContext
        val downloadManager =
            appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        if (downloadManager == null) {
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "Layanan pengunduh sistem tidak tersedia di perangkat ini."
                )
            }
            return
        }

        val downloadsDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (downloadsDir == null) {
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "Penyimpanan unduhan tidak tersedia. Periksa ruang penyimpanan perangkat."
                )
            }
            return
        }

        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }

        val targetFile = File(downloadsDir, info.apkFileName)
        if (targetFile.exists()) {
            runCatching { targetFile.delete() }
        }

        // Cancel any lingering previous download ID before starting a retry
        activeDownloadId?.let { prevId ->
            runCatching { downloadManager.remove(prevId) }
        }
        activeDownloadJob?.cancel()

        val downloadId = try {
            val request = DownloadManager.Request(Uri.parse(info.downloadUrl))
                .setTitle("POH Order Admin v${info.latestVersion}")
                .setDescription("Mengunduh pembaruan aplikasi...")
                .setMimeType(APK_MIME_TYPE)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                .setDestinationInExternalFilesDir(
                    appContext,
                    Environment.DIRECTORY_DOWNLOADS,
                    info.apkFileName
                )
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            downloadManager.enqueue(request)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to enqueue APK download", t)
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "Gagal memulai unduhan pembaruan. Periksa koneksi internet lalu coba lagi."
                )
            }
            return
        }

        activeDownloadId = downloadId
        downloadContext = appContext
        _uiState.update {
            it.copy(
                phase = UpdatePhase.DOWNLOADING,
                downloadedBytes = 0L,
                totalBytes = info.assetSizeBytes.coerceAtLeast(0L),
                progressPercent = 0,
                downloadedApkPath = null,
                errorMessage = null
            )
        }

        activeDownloadJob = scope.launch {
            pollDownloadProgress(
                appContext = appContext,
                downloadManager = downloadManager,
                downloadId = downloadId,
                expectedFile = targetFile,
                fallbackTotalBytes = info.assetSizeBytes,
                onRequestUnknownSourcesPermission = onRequestUnknownSourcesPermission
            )
        }
    }

    /**
     * Checks unknown-app-sources permission on API 26+ and launches the system package installer.
     *
     * AN-S4: validasi ulang file APK (ukuran + ZIP/AndroidManifest.xml) di
     * sini — file bisa rusak/tertimpa sesudah unduhan selesai (mis. user
     * kembali dari Settings lama sesudah file dihapus aplikasi lain).
     * Jangan instal file yang tidak valid.
     */
    fun triggerInstall(
        context: Context,
        onRequestUnknownSourcesPermission: (Intent) -> Unit
    ) {
        val apkPath = _uiState.value.downloadedApkPath
        val apkFile = apkPath?.let { File(it) }
        if (apkFile == null || !apkFile.exists() || apkFile.length() <= 0L) {
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "File pembaruan tidak ditemukan. Silakan unduh ulang."
                )
            }
            return
        }
        val expectedSize = _uiState.value.updateInfo?.assetSizeBytes ?: 0L
        if (!isValidApkFile(apkFile, expectedSize)) {
            Log.w(TAG, "APK failed validation before install: ${apkFile.absolutePath}")
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "File APK pembaruan rusak atau tidak lengkap. Silakan unduh ulang."
                )
            }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.NEEDS_INSTALL_PERMISSION,
                    errorMessage = null
                )
            }
            val settingsIntent = buildUnknownSourcesSettingsIntent(context)
            onRequestUnknownSourcesPermission(settingsIntent)
            return
        }

        launchSystemApkInstaller(context, apkFile)
    }

    /**
     * Called when the user returns from Android's "Install unknown apps" settings screen.
     * Automatically continues APK installation if permission is now granted.
     */
    fun onReturnedFromInstallPermissionSettings(context: Context) {
        val state = _uiState.value
        if (state.phase != UpdatePhase.NEEDS_INSTALL_PERMISSION) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            // Permission still not granted; stay on the permission prompt step cleanly.
            return
        }
        val apkFile = state.downloadedApkPath?.let { File(it) }
        if (apkFile != null && apkFile.exists() && apkFile.length() > 0L) {
            // AN-S4: validasi ulang sebelum instal — file bisa rusak/tertimpa
            // selama user berada di Settings.
            val expectedSize = state.updateInfo?.assetSizeBytes ?: 0L
            if (!isValidApkFile(apkFile, expectedSize)) {
                Log.w(TAG, "APK failed validation after returning from settings: ${apkFile.absolutePath}")
                _uiState.update {
                    it.copy(
                        phase = UpdatePhase.ERROR,
                        errorMessage = "File APK pembaruan rusak atau tidak lengkap. Silakan unduh ulang."
                    )
                }
            } else {
                launchSystemApkInstaller(context, apkFile)
            }
        } else {
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "File APK pembaruan tidak ditemukan. Silakan unduh ulang."
                )
            }
        }
    }

    fun buildUnknownSourcesSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    private fun launchSystemApkInstaller(context: Context, apkFile: File) {
        try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.INSTALLING,
                    errorMessage = null
                )
            }
            context.startActivity(installIntent)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to launch system APK installer", t)
            _uiState.update {
                it.copy(
                    phase = UpdatePhase.ERROR,
                    errorMessage = "Gagal membuka installer sistem. Coba lagi."
                )
            }
        }
    }

    private suspend fun pollDownloadProgress(
        appContext: Context,
        downloadManager: DownloadManager,
        downloadId: Long,
        expectedFile: File,
        fallbackTotalBytes: Long,
        onRequestUnknownSourcesPermission: (Intent) -> Unit
    ) {
        val query = DownloadManager.Query().setFilterById(downloadId)
        while (scope.isActive) {
            var shouldStop = false
            try {
                downloadManager.query(query)?.use { cursor ->
                    if (!cursor.moveToFirst()) {
                        _uiState.update {
                            it.copy(
                                phase = UpdatePhase.ERROR,
                                errorMessage = "Unduhan dibatalkan oleh sistem. Silakan coba lagi."
                            )
                        }
                        shouldStop = true
                    } else {
                        val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                        val downloadedIdx =
                            cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                        val reasonIdx = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)
                        val localUriIdx = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)

                        val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                        val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx).coerceAtLeast(0L) else 0L
                        val rawTotal = if (totalIdx >= 0) cursor.getLong(totalIdx) else -1L
                        val effectiveTotal = when {
                            rawTotal > 0L -> rawTotal
                            fallbackTotalBytes > 0L -> fallbackTotalBytes
                            else -> 0L
                        }
                        val percent = if (effectiveTotal > 0L) {
                            ((downloaded * 100L) / effectiveTotal).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }

                        when (status) {
                            DownloadManager.STATUS_PENDING,
                            DownloadManager.STATUS_RUNNING,
                            DownloadManager.STATUS_PAUSED -> {
                                _uiState.update {
                                    it.copy(
                                        phase = UpdatePhase.DOWNLOADING,
                                        downloadedBytes = downloaded,
                                        totalBytes = effectiveTotal,
                                        progressPercent = percent
                                    )
                                }
                            }
                            DownloadManager.STATUS_SUCCESSFUL -> {
                                val resolvedFile = resolveDownloadedApkFile(
                                    expectedFile = expectedFile,
                                    localUriString = if (localUriIdx >= 0) cursor.getString(localUriIdx) else null
                                )
                                // S9: verifikasi integritas sebelum instal (ukuran +
                                // struktur ZIP/APK) — jangan instal file rusak.
                                if (resolvedFile != null && isValidApkFile(resolvedFile, effectiveTotal)) {
                                    val finalSize = resolvedFile.length()
                                    _uiState.update {
                                        it.copy(
                                            phase = UpdatePhase.READY_TO_INSTALL,
                                            downloadedBytes = finalSize,
                                            totalBytes = finalSize,
                                            progressPercent = 100,
                                            downloadedApkPath = resolvedFile.absolutePath,
                                            errorMessage = null
                                        )
                                    }
                                    // Brief beat so "Siap dipasang" status is clearly visible before launching installer
                                    delay(350L)
                                    withContext(Dispatchers.Main) {
                                        triggerInstall(
                                            context = appContext,
                                            onRequestUnknownSourcesPermission = onRequestUnknownSourcesPermission
                                        )
                                    }
                                } else {
                                    _uiState.update {
                                        it.copy(
                                            phase = UpdatePhase.ERROR,
                                            errorMessage = "File APK hasil unduhan tidak lengkap atau rusak. Silakan coba lagi."
                                        )
                                    }
                                }
                                shouldStop = true
                            }
                            DownloadManager.STATUS_FAILED -> {
                                val reasonCode = if (reasonIdx >= 0) cursor.getInt(reasonIdx) else -1
                                _uiState.update {
                                    it.copy(
                                        phase = UpdatePhase.ERROR,
                                        errorMessage = mapDownloadFailureReason(reasonCode)
                                    )
                                }
                                shouldStop = true
                            }
                        }
                    }
                } ?: run {
                    _uiState.update {
                        it.copy(
                            phase = UpdatePhase.ERROR,
                            errorMessage = "Tidak dapat memantau status unduhan. Silakan coba lagi."
                        )
                    }
                    shouldStop = true
                }
            } catch (t: Throwable) {
                // S8: CancellationException JANGAN ditelan — pembatalan
                // (mis. dismissUpdate) harus menghentikan polling, bukan
                // malah dilaporkan sebagai error koneksi.
                if (t is CancellationException) throw t
                Log.w(TAG, "Error polling DownloadManager", t)
                _uiState.update {
                    it.copy(
                        phase = UpdatePhase.ERROR,
                        errorMessage = "Koneksi terputus saat mengunduh pembaruan. Silakan coba lagi."
                    )
                }
                shouldStop = true
            }

            if (shouldStop) break
            delay(300L)
        }
    }

    /**
     * S9: verifikasi integritas APK hasil unduhan sebelum instal. File harus
     * berukuran sesuai ukuran aset rilis (bila diketahui) DAN berupa ZIP valid
     * yang memuat AndroidManifest.xml — menangkap unduhan terpotong/rusak.
     * Installer sistem sendiri hanya memvalidasi tanda tangan, bukan
     * kelengkapan unduhan, jadi cek ini lapisan pertahanan pertamanya.
     */
    private fun isValidApkFile(file: File, expectedSizeBytes: Long): Boolean {
        if (!file.exists() || file.length() <= 0L) return false
        if (expectedSizeBytes > 0L && file.length() != expectedSizeBytes) {
            Log.w(TAG, "APK size mismatch: got ${file.length()}, expected $expectedSizeBytes")
            return false
        }
        return try {
            ZipFile(file).use { zip ->
                zip.getEntry("AndroidManifest.xml") != null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Downloaded APK is not a valid ZIP", e)
            false
        }
    }

    private fun resolveDownloadedApkFile(expectedFile: File, localUriString: String?): File? {
        if (expectedFile.exists() && expectedFile.length() > 0L) return expectedFile
        if (!localUriString.isNullOrBlank()) {
            val uri = Uri.parse(localUriString)
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                val file = File(uri.path!!)
                if (file.exists() && file.length() > 0L) return file
            }
        }
        return null
    }

    private fun mapDownloadFailureReason(reasonCode: Int): String {
        return when (reasonCode) {
            DownloadManager.ERROR_INSUFFICIENT_SPACE ->
                "Ruang penyimpanan perangkat tidak mencukupi untuk mengunduh pembaruan."
            DownloadManager.ERROR_HTTP_DATA_ERROR,
            DownloadManager.ERROR_UNHANDLED_HTTP_CODE ->
                "Gagal mengunduh file APK dari server rilis. Silakan coba lagi."
            DownloadManager.ERROR_CANNOT_RESUME ->
                "Unduhan terhenti dan tidak dapat dilanjutkan. Ketuk Coba Lagi."
            DownloadManager.ERROR_TOO_MANY_REDIRECTS ->
                "Terlalu banyak pengalihan saat mengunduh pembaruan. Silakan coba lagi."
            else ->
                "Unduhan gagal. Periksa koneksi internet Anda lalu ketuk Coba Lagi."
        }
    }

    private fun fetchAndCompareLatestRelease(): ManualCheckOutcome {
        return try {
            val request = Request.Builder()
                .url(GITHUB_LATEST_RELEASE_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "POHOrderAdmin/${BuildConfig.VERSION_NAME} (Android)")
                .get()
                .build()

            githubHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return ManualCheckOutcome.Failed("Server rilis merespons HTTP ${response.code}")
                }
                val rawJson = response.body?.string()
                if (rawJson.isNullOrBlank()) {
                    return ManualCheckOutcome.Failed("Respons rilis kosong")
                }
                val release = releaseAdapter.fromJson(rawJson)
                    ?: return ManualCheckOutcome.Failed("Format data rilis tidak valid")

                if (release.draft || release.prerelease || release.tagName.isBlank()) {
                    return ManualCheckOutcome.AlreadyUpToDate(BuildConfig.VERSION_NAME)
                }

                val currentVersion = AppVersionComparator.normalizeVersion(BuildConfig.VERSION_NAME)
                val latestVersion = AppVersionComparator.normalizeVersion(release.tagName)

                if (!AppVersionComparator.isNewerVersion(release.tagName, currentVersion)) {
                    return ManualCheckOutcome.AlreadyUpToDate(currentVersion)
                }

                val apkAsset = AppVersionComparator.selectApkAsset(release.assets)
                    ?: return ManualCheckOutcome.Failed("File APK tidak ditemukan pada rilis terbaru")

                val fileName = AppVersionComparator.sanitizeApkFileName(
                    rawName = apkAsset.name,
                    fallbackTag = release.tagName
                )

                ManualCheckOutcome.UpdateFound(
                    AppUpdateInfo(
                        currentVersion = currentVersion,
                        latestVersion = latestVersion,
                        tagName = release.tagName.trim(),
                        releaseNotes = AppVersionComparator.formatReleaseNotes(release.body),
                        apkFileName = fileName,
                        downloadUrl = apkAsset.browserDownloadUrl.trim(),
                        assetSizeBytes = apkAsset.size
                    )
                )
            }
        } catch (t: Throwable) {
            Log.d(TAG, "GitHub release check failed: ${t.message}")
            ManualCheckOutcome.Failed("Gagal memeriksa pembaruan. Periksa koneksi internet Anda.")
        }
    }
}
