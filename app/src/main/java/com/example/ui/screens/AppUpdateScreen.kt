package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.icons.PohIcons
import com.example.ui.theme.DarkGlassBackdrop
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohWarning
import com.example.ui.theme.PohWarningBg
import com.example.ui.theme.StatusPill
import com.example.updater.AppUpdateUiState
import com.example.updater.AppUpdaterManager
import com.example.updater.AppVersionComparator
import com.example.updater.UpdatePhase

/**
 * Blocking fullscreen in-app updater screen.
 * Cannot be dismissed via UI buttons or the hardware/gesture Back button while an update is active,
 * KECUALI tombol "Nanti Saja" pada fase ERROR (unduhan/install gagal) — jalan keluar agar pengguna
 * tidak terkunci di fullscreen. Overlay ini juga hanya tampil saat sudah login (MainActivity).
 */
@Composable
fun AppUpdateScreen(
    updateState: AppUpdateUiState,
    modifier: Modifier = Modifier
) {
    val info = updateState.updateInfo ?: return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Block hardware/gesture back navigation completely while update is required.
    BackHandler(enabled = true) { }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        AppUpdaterManager.onReturnedFromInstallPermissionSettings(context)
    }

    // Also resume install automatically when returning from Settings via ON_RESUME.
    DisposableEffect(lifecycleOwner, updateState.phase) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                updateState.phase == UpdatePhase.NEEDS_INSTALL_PERMISSION
            ) {
                AppUpdaterManager.onReturnedFromInstallPermissionSettings(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launchUnknownSources: (android.content.Intent) -> Unit = { settingsIntent ->
        runCatching { unknownSourcesLauncher.launch(settingsIntent) }
            .onFailure {
                runCatching { context.startActivity(settingsIntent) }
            }
    }

    val activeStepIndex = when (updateState.phase) {
        UpdatePhase.CHECKING -> 0
        UpdatePhase.AVAILABLE -> 1
        UpdatePhase.DOWNLOADING, UpdatePhase.ERROR -> 2
        UpdatePhase.READY_TO_INSTALL, UpdatePhase.NEEDS_INSTALL_PERMISSION -> 3
        UpdatePhase.INSTALLING -> 4
        UpdatePhase.IDLE -> 1
    }

    val statusText = when (updateState.phase) {
        UpdatePhase.CHECKING -> "Memeriksa pembaruan..."
        UpdatePhase.AVAILABLE -> "Pembaruan siap diunduh"
        UpdatePhase.DOWNLOADING -> "Mengunduh pembaruan..."
        UpdatePhase.READY_TO_INSTALL -> "Siap dipasang"
        UpdatePhase.NEEDS_INSTALL_PERMISSION -> "Izin pemasangan diperlukan"
        UpdatePhase.INSTALLING -> "Memasang pembaruan..."
        UpdatePhase.ERROR -> "Unduhan gagal"
        UpdatePhase.IDLE -> "Pembaruan tersedia"
    }

    val statusColor = when (updateState.phase) {
        UpdatePhase.ERROR -> PohDanger
        UpdatePhase.NEEDS_INSTALL_PERMISSION -> PohWarning
        UpdatePhase.READY_TO_INSTALL, UpdatePhase.INSTALLING -> PohSuccess
        else -> PohMint
    }

    val statusBg = when (updateState.phase) {
        UpdatePhase.ERROR -> PohDangerBg
        UpdatePhase.NEEDS_INSTALL_PERMISSION -> PohWarningBg
        UpdatePhase.READY_TO_INSTALL, UpdatePhase.INSTALLING -> PohSuccessBg
        else -> PohTealPrimary.copy(alpha = 0.22f)
    }

    DarkGlassBackdrop {
        Box(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .testTag("app_update_fullscreen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero brand icon badge
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    statusColor.copy(alpha = 0.28f),
                                    PohTealPrimary.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .border(1.5.dp, statusColor.copy(alpha = 0.50f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (updateState.phase) {
                            UpdatePhase.ERROR -> PohIcons.Alert
                            UpdatePhase.READY_TO_INSTALL, UpdatePhase.INSTALLING -> PohIcons.ShieldCheck
                            else -> PohIcons.Download
                        },
                        contentDescription = "Pembaruan Tersedia",
                        tint = statusColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = statusText,
                        color = statusColor,
                        backgroundColor = statusBg
                    )
                    Text(
                        text = "Pembaruan Tersedia",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PohTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Versi terbaru POH Order Admin telah dirilis. Perbarui aplikasi sekarang untuk melanjutkan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PohTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // Version transition card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "VERSI TERINSTAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PohTextMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "v${info.currentVersion}",
                                    style = MonoMetricSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                                    color = PohTextSecondary
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = PohTealPrimary.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, PohMint.copy(alpha = 0.40f))
                            ) {
                                Icon(
                                    imageVector = PohIcons.ChevronRight,
                                    contentDescription = "Ke versi baru",
                                    tint = PohMint,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "VERSI BARU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PohMint
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "v${info.latestVersion}",
                                    style = MonoMetricSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                    color = PohMint
                                )
                            }
                        }

                        // Sequential status tracker
                        UpdateStepProgressStrip(
                            activeStepIndex = activeStepIndex,
                            isError = updateState.phase == UpdatePhase.ERROR
                        )
                    }
                }

                // Release notes card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Catatan Rilis",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = PohTextPrimary
                            )
                            if (info.assetSizeBytes > 0L) {
                                Text(
                                    text = AppVersionComparator.formatMegabytes(info.assetSizeBytes),
                                    style = MonoMetricSmall,
                                    color = PohTextMuted
                                )
                            }
                        }

                        GlassInnerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp, max = 210.dp)
                        ) {
                            Text(
                                text = info.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                            )
                        }
                    }
                }

                // Dynamic progress / error / permission / action panel
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (updateState.phase) {
                            UpdatePhase.AVAILABLE, UpdatePhase.CHECKING -> {
                                GlassPrimaryButton(
                                    text = "Perbarui Sekarang",
                                    icon = PohIcons.Download,
                                    containerColor = PohTealPrimary,
                                    contentColor = PohOnAccent,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_now_button",
                                    onClick = {
                                        AppUpdaterManager.startDownload(
                                            context = context,
                                            onRequestUnknownSourcesPermission = launchUnknownSources
                                        )
                                    }
                                )
                                // AN-S2: jalan keluar sebelum unduhan dimulai —
                                // pengguna tidak terkunci bila berubah pikiran.
                                if (updateState.phase == UpdatePhase.AVAILABLE) {
                                    GlassOutlinedButton(
                                        text = "Nanti Saja",
                                        icon = PohIcons.X,
                                        tint = PohTextSecondary,
                                        modifier = Modifier.fillMaxWidth(),
                                        tag = "update_postpone_button",
                                        onClick = { AppUpdaterManager.dismissUpdate() }
                                    )
                                }
                            }

                            UpdatePhase.DOWNLOADING -> {
                                val targetFraction = (updateState.progressPercent / 100f).coerceIn(0f, 1f)
                                val animatedProgress by animateFloatAsState(
                                    targetValue = targetFraction,
                                    animationSpec = tween(220),
                                    label = "apk_download_progress"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Mengunduh ${info.apkFileName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PohTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${updateState.progressPercent}%",
                                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PohMint
                                    )
                                }

                                if (updateState.totalBytes > 0L) {
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .testTag("update_progress_bar"),
                                        color = PohMint,
                                        trackColor = PohGlassFill,
                                        strokeCap = StrokeCap.Round
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .testTag("update_progress_bar"),
                                        color = PohMint,
                                        trackColor = PohGlassFill,
                                        strokeCap = StrokeCap.Round
                                    )
                                }

                                val mbLabel = if (updateState.totalBytes > 0L) {
                                    "${AppVersionComparator.formatMegabytes(updateState.downloadedBytes)} / ${AppVersionComparator.formatMegabytes(updateState.totalBytes)}"
                                } else {
                                    AppVersionComparator.formatMegabytes(updateState.downloadedBytes)
                                }
                                Text(
                                    text = mbLabel,
                                    style = MonoMetricSmall,
                                    color = PohTextSecondary
                                )
                                // AN-S2: batalkan unduhan yang macet — dismissUpdate
                                // menghentikan polling DAN unduhan DownloadManager,
                                // lalu menutup overlay.
                                GlassOutlinedButton(
                                    text = "Batalkan Unduhan",
                                    icon = PohIcons.X,
                                    tint = PohTextSecondary,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_cancel_download_button",
                                    onClick = { AppUpdaterManager.dismissUpdate() }
                                )
                            }

                            UpdatePhase.READY_TO_INSTALL -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = PohSuccess,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Unduhan selesai (${AppVersionComparator.formatMegabytes(updateState.totalBytes)}). Siap dipasang...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PohTextPrimary
                                    )
                                }
                                GlassPrimaryButton(
                                    text = "Pasang Pembaruan",
                                    icon = PohIcons.ShieldCheck,
                                    containerColor = PohTealPrimary,
                                    contentColor = PohOnAccent,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_install_button",
                                    onClick = {
                                        AppUpdaterManager.triggerInstall(
                                            context = context,
                                            onRequestUnknownSourcesPermission = launchUnknownSources
                                        )
                                    }
                                )
                            }

                            UpdatePhase.NEEDS_INSTALL_PERMISSION -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PohWarningBg,
                                    border = BorderStroke(1.dp, PohWarning.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Aktifkan \"Izinkan dari sumber ini\" di Pengaturan Android, lalu kembali ke aplikasi untuk melanjutkan pemasangan otomatis.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PohTextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                GlassPrimaryButton(
                                    text = "Buka Pengaturan Izin",
                                    icon = PohIcons.Settings,
                                    containerColor = PohTealPrimary,
                                    contentColor = PohOnAccent,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_permission_button",
                                    onClick = {
                                        launchUnknownSources(
                                            AppUpdaterManager.buildUnknownSourcesSettingsIntent(context)
                                        )
                                    }
                                )
                            }

                            UpdatePhase.INSTALLING -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = PohIcons.CheckCircle,
                                        contentDescription = "Memasang",
                                        tint = PohSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Installer sistem telah dibuka. Ikuti langkah pemasangan hingga selesai.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PohTextPrimary
                                    )
                                }
                                GlassOutlinedButton(
                                    text = "Buka Installer Lagi",
                                    icon = PohIcons.Refresh,
                                    tint = PohMint,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_reopen_installer_button",
                                    onClick = {
                                        AppUpdaterManager.triggerInstall(
                                            context = context,
                                            onRequestUnknownSourcesPermission = launchUnknownSources
                                        )
                                    }
                                )
                            }

                            UpdatePhase.ERROR -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PohDangerBg,
                                    border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = updateState.errorMessage
                                            ?: "Gagal mengunduh pembaruan. Periksa koneksi internet lalu coba lagi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PohTextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                GlassPrimaryButton(
                                    text = "Coba Lagi",
                                    icon = PohIcons.Refresh,
                                    containerColor = PohTealPrimary,
                                    contentColor = PohOnAccent,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_retry_button",
                                    onClick = {
                                        AppUpdaterManager.startDownload(
                                            context = context,
                                            onRequestUnknownSourcesPermission = launchUnknownSources
                                        )
                                    }
                                )
                                // K3: jalan keluar saat unduhan/install gagal berulang —
                                // tanpa ini pengguna terkunci di fullscreen dan satu-satunya
                                // jalan keluar adalah hapus data/uninstall.
                                GlassOutlinedButton(
                                    text = "Nanti Saja",
                                    icon = PohIcons.X,
                                    tint = PohTextSecondary,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "update_dismiss_button",
                                    onClick = { AppUpdaterManager.dismissUpdate() }
                                )
                            }

                            UpdatePhase.IDLE -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateStepProgressStrip(
    activeStepIndex: Int,
    isError: Boolean
) {
    val labels = listOf("Cek", "Tersedia", "Unduh", "Siap", "Pasang")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { idx, label ->
            val isCompleted = idx < activeStepIndex
            val isCurrent = idx == activeStepIndex
            val dotColor = when {
                isCurrent && isError -> PohDanger
                isCompleted -> PohSuccess
                isCurrent -> PohMint
                else -> PohBorderSubtle
            }
            val textColor = when {
                isCurrent && isError -> PohDanger
                isCompleted || isCurrent -> PohTextPrimary
                else -> PohTextMuted
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(
                            width = if (isCurrent) 1.5.dp else 0.dp,
                            color = if (isCurrent) PohBorderGlass else Color.Transparent,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
