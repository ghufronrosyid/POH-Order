package com.example.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.icons.PohIcons

enum class PohAlertTone {
    BRAND,
    INFO,
    SUCCESS,
    WARNING,
    DANGER
}

fun classifyPohAlertTone(message: String): PohAlertTone {
    val lower = message.lowercase()
    return when {
        listOf(
            "gagal", "error", "tidak cocok", "tidak valid", "tidak dapat",
            "terputus", "ditolak", "wajib", "minimal", "maksimal", "salah",
            "kadaluarsa", "habis"
        ).any { it in lower } -> PohAlertTone.DANGER

        listOf(
            "menunggu", "peringatan", "harus", "belum", "pilih", "perhatian"
        ).any { it in lower } -> PohAlertTone.WARNING

        listOf(
            "berhasil", "disimpan", "diperbarui", "ditambahkan", "disalin",
            "dihapus", "ditandai", "selesai", "aktif", "disetujui", "diterima",
            "diunggah", "terkirim"
        ).any { it in lower } -> PohAlertTone.SUCCESS

        else -> PohAlertTone.INFO
    }
}

private data class PohAlertVisualSpec(
    val accent: Color,
    val badgeBg: Color,
    val borderBrush: Brush,
    val defaultIcon: ImageVector
)

@Composable
private fun rememberAlertVisualSpec(tone: PohAlertTone): PohAlertVisualSpec {
    val isDark = PohThemeState.isDark
    return when (tone) {
        PohAlertTone.BRAND -> PohAlertVisualSpec(
            accent = PohMint,
            badgeBg = PohTealPrimary.copy(alpha = if (isDark) 0.24f else 0.14f),
            borderBrush = Brush.linearGradient(
                listOf(PohMint.copy(alpha = 0.65f), PohTealAccent.copy(alpha = 0.28f), PohBorderSubtle)
            ),
            defaultIcon = PohIcons.Sparkles
        )
        PohAlertTone.INFO -> PohAlertVisualSpec(
            accent = PohInfo,
            badgeBg = PohInfoBg,
            borderBrush = Brush.linearGradient(
                listOf(PohInfo.copy(alpha = 0.65f), PohMint.copy(alpha = 0.25f), PohBorderSubtle)
            ),
            defaultIcon = PohIcons.Bell
        )
        PohAlertTone.SUCCESS -> PohAlertVisualSpec(
            accent = PohSuccess,
            badgeBg = PohSuccessBg,
            borderBrush = Brush.linearGradient(
                listOf(PohSuccess.copy(alpha = 0.68f), PohMint.copy(alpha = 0.25f), PohBorderSubtle)
            ),
            defaultIcon = PohIcons.CheckCircle
        )
        PohAlertTone.WARNING -> PohAlertVisualSpec(
            accent = PohWarning,
            badgeBg = PohWarningBg,
            borderBrush = Brush.linearGradient(
                listOf(PohWarning.copy(alpha = 0.70f), PohWarning.copy(alpha = 0.25f), PohBorderSubtle)
            ),
            defaultIcon = PohIcons.Alert
        )
        PohAlertTone.DANGER -> PohAlertVisualSpec(
            accent = PohDanger,
            badgeBg = PohDangerBg,
            borderBrush = Brush.linearGradient(
                listOf(PohDanger.copy(alpha = 0.72f), PohDanger.copy(alpha = 0.28f), PohBorderSubtle)
            ),
            defaultIcon = PohIcons.Alert
        )
    }
}

/**
 * Unified theme-adaptive frosted-glass modal alert / form dialog used across all POH Order Admin screens.
 */
@Composable
fun PohGlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String? = null,
    tone: PohAlertTone = PohAlertTone.BRAND,
    icon: ImageVector? = null,
    scrollableBody: Boolean = true,
    dismissButtonText: String? = "Batal",
    tag: String = "poh_glass_dialog",
    footerContent: (@Composable RowScope.() -> Unit)? = null,
    confirmButton: @Composable RowScope.() -> Unit = {},
    body: @Composable ColumnScope.() -> Unit
) {
    val isDark = PohThemeState.isDark
    val spec = rememberAlertVisualSpec(tone)
    val resolvedIcon = icon ?: spec.defaultIcon

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val cardScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_dialog_scale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "glass_dialog_alpha"
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) Color(0xA603100B) else Color(0x6616602D)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                )
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardShape = RoundedCornerShape(36.dp)
            Box(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = 0.94f + (0.06f * cardScale)
                        translationY = (1f - cardAlpha) * 42f
                        rotationZ = (1f - cardAlpha) * -1.4f
                        alpha = cardAlpha
                    }
                    .shadow(
                        elevation = 28.dp,
                        shape = cardShape,
                        ambientColor = PohTealAccent.copy(alpha = 0.52f),
                        spotColor = PohTealAccent.copy(alpha = 0.62f)
                    )
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0xB81B5A40) else Color(0xD9FFFFFF),
                                if (isDark) Color(0x8A123D2A) else Color(0xB8DCF7E5),
                                if (isDark) Color(0x73102F24) else Color(0x99CFF3DA)
                            )
                        )
                    )
                    .liquidBubbleSurface(36.dp)
                    .drawBehind {
                        if (size.width <= 0f || size.height <= 0f) return@drawBehind
                        val r = (size.width * 0.7f).coerceAtLeast(1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    spec.accent.copy(alpha = if (isDark) 0.18f else 0.11f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.16f, 0f),
                                radius = r
                            ),
                            radius = r,
                            center = Offset(size.width * 0.16f, 0f)
                        )
                    }
                    .border(width = 1.25.dp, brush = spec.borderBrush, shape = cardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(20.dp)
                    .testTag(tag)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header row: semantic badge + title/subtitle + close pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassIconBadge(
                            icon = resolvedIcon,
                            tint = spec.accent,
                            bgColor = spec.badgeBg,
                            size = 42.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = PohTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohTextSecondary
                                )
                            }
                        }
                        Surface(
                            onClick = onDismissRequest,
                            shape = CircleShape,
                            color = PohGlassFillLight,
                            border = BorderStroke(1.dp, PohBorderSubtle),
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("${tag}_close")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = PohIcons.X,
                                    contentDescription = "Tutup dialog",
                                    tint = PohTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Body content
                    val bodyModifier = if (scrollableBody) {
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Column(
                        modifier = bodyModifier,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = body
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Action footer
                    if (footerContent != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            content = footerContent
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dismissButtonText != null) {
                                GlassOutlinedButton(
                                    text = dismissButtonText,
                                    tint = PohTextSecondary,
                                    onClick = onDismissRequest,
                                    modifier = Modifier.weight(1f),
                                    tag = "${tag}_dismiss"
                                )
                            }
                            Row(
                                modifier = Modifier.weight(if (dismissButtonText != null) 1.25f else 1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                content = confirmButton
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top-anchored frosted glass toast alert matching Dark/Light theme and auto-classified tone.
 */
@Composable
fun PohGlassToastBanner(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    val message = snackbarData.visuals.message
    val tone = remember(message) { classifyPohAlertTone(message) }
    val spec = rememberAlertVisualSpec(tone)
    val isDark = PohThemeState.isDark

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = if (isDark) Color(0xD9164A36) else Color(0xE6F4FFF7),
        shadowElevation = 14.dp,
        border = BorderStroke(1.1.dp, spec.borderBrush),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .liquidEntrance()
            .liquidBubbleSurface(30.dp)
            .testTag("poh_glass_toast")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = spec.accent.copy(alpha = 0.85f),
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height)
                    )
                }
                .padding(start = 14.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(spec.badgeBg)
                    .border(1.dp, spec.accent.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.defaultIcon,
                    contentDescription = null,
                    tint = spec.accent,
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = PohTextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            val actionLabel = snackbarData.visuals.actionLabel
            if (!actionLabel.isNullOrBlank()) {
                Surface(
                    onClick = { snackbarData.performAction() },
                    shape = RoundedCornerShape(10.dp),
                    color = spec.badgeBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = spec.accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Surface(
                onClick = { snackbarData.dismiss() },
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = PohIcons.X,
                        contentDescription = "Tutup notifikasi",
                        tint = PohTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Consistent themed offline warning pill rendered at top-center when network drops.
 */
@Composable
fun PohOfflineGlassBanner(
    modifier: Modifier = Modifier
) {
    val isDark = PohThemeState.isDark
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = if (isDark) Color(0xD92D1219) else Color(0xE6FFF1F3),
        shadowElevation = 10.dp,
        border = BorderStroke(1.1.dp, PohDanger.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .liquidEntrance()
            .liquidBubbleSurface(30.dp)
            .testTag("offline_status_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(PohDangerBg)
                    .border(1.dp, PohDanger.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PohIcons.Alert,
                    contentDescription = null,
                    tint = PohDanger,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Koneksi internet terputus",
                    style = MaterialTheme.typography.labelMedium,
                    color = PohDanger,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Menunggu jaringan kembali pulih...",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}
