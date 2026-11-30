package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.ui.icons.PohIcons
import java.text.NumberFormat
import java.util.Locale

/** Unified bottom clearance so FloatingPillBottomNav never overlaps scrollable content. */
val PohBottomNavClearance = 124.dp

/** Unified horizontal screen gutter and card radius across all 11 admin screens. */
val PohScreenHorizontalPadding = 16.dp
val PohCardCornerRadius = 22.dp

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp ${formatter.format(amount)}"
}

fun formatRupiahCompact(amount: Long): String {
    return when {
        amount >= 1_000_000L -> String.format(Locale("in", "ID"), "Rp %.1fjt", amount / 1_000_000.0)
        amount >= 1_000L -> String.format(Locale("in", "ID"), "Rp %.0frb", amount / 1_000.0)
        else -> "Rp $amount"
    }
}

/**
 * Lightweight GPU-only spring press scale for buttons & interactive glass cards.
 */
@Composable
fun Modifier.pressScaleFeedback(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.975f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "press_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Dark-glass Pull-to-Refresh container with mint indicator and smooth overlay progress bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                containerColor = PohSurfaceElevated,
                color = PohMint,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        },
        modifier = modifier.fillMaxSize()
    ) {
        content()
    }
}

/**
 * Non-layout-shifting overlay top progress indicator for mutations and screen loads.
 */
@Composable
fun GlassOverlayLoadingBar(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(180)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        LinearProgressIndicator(
            color = PohMint,
            trackColor = PohGlassFill,
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

/**
 * Circular frosted-glass toggle button swapping between Dark Mode and Light Mode
 * with animated Sun/Moon SVG vector transition and DataStore persistence.
 */
@Composable
fun ThemeModeToggleButton(
    modifier: Modifier = Modifier,
    buttonSize: Dp = 42.dp,
    iconSize: Dp = 18.dp,
    tag: String = "theme_toggle_button"
) {
    val context = LocalContext.current
    val isDark = PohThemeState.isDark
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = { PohThemeState.toggle(context) },
        interactionSource = interactionSource,
        shape = CircleShape,
        color = PohGlassFill,
        border = BorderStroke(1.dp, PohBorderGlass),
        modifier = modifier
            .pressScaleFeedback(interactionSource, pressedScale = 0.92f)
            .size(buttonSize)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isDark,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.78f, animationSpec = tween(180))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.78f, animationSpec = tween(140)))
                },
                label = "theme_mode_icon_swap"
            ) { dark ->
                Icon(
                    imageVector = if (dark) PohIcons.Sun else PohIcons.Moon,
                    contentDescription = if (dark) "Ganti ke mode terang" else "Ganti ke mode gelap",
                    tint = if (dark) PohWarning else PohMint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
fun DarkGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = PohThemeState.isDark
    val bgColor = PohCharcoalBg
    val glow1 = if (isDark) PohTealPrimary.copy(alpha = 0.24f) else PohTealPrimary.copy(alpha = 0.12f)
    val glow2 = if (isDark) PohMint.copy(alpha = 0.10f) else Color(0xFF5EEAD4).copy(alpha = 0.22f)
    val glow3 = if (isDark) PohTealAccent.copy(alpha = 0.12f) else PohTealAccent.copy(alpha = 0.09f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawBehind {
                if (size.width <= 0f || size.height <= 0f) return@drawBehind
                val radius1 = (size.width * 0.85f).coerceAtLeast(1f)
                val radius2 = (size.width * 0.72f).coerceAtLeast(1f)
                val radius3 = (size.width * 0.75f).coerceAtLeast(1f)
                // Ambient top-left emerald glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow1, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.06f),
                        radius = radius1
                    ),
                    radius = radius1,
                    center = Offset(size.width * 0.12f, size.height * 0.06f)
                )
                // Ambient right-center subtle mint aurora
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow2, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.42f),
                        radius = radius2
                    ),
                    radius = radius2,
                    center = Offset(size.width * 0.92f, size.height * 0.42f)
                )
                // Ambient bottom-left deep teal glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow3, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.92f),
                        radius = radius3
                    ),
                    radius = radius3,
                    center = Offset(size.width * 0.25f, size.height * 0.92f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = PohCardCornerRadius,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = PohThemeState.isDark
    val topBorderColor by animateColorAsState(
        targetValue = if (highlightBorder) {
            PohMint.copy(alpha = if (isDark) 0.55f else 0.62f)
        } else {
            PohBorderGlass
        },
        animationSpec = tween(200),
        label = "card_border_top"
    )
    val midBorderColor by animateColorAsState(
        targetValue = if (highlightBorder) {
            PohTealAccent.copy(alpha = if (isDark) 0.28f else 0.34f)
        } else {
            PohBorderSubtle
        },
        animationSpec = tween(200),
        label = "card_border_mid"
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            topBorderColor,
            midBorderColor,
            PohBorderSubtle
        )
    )
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            PohCardGradientTop,
            PohCardGradientBottom
        )
    )

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Column(
            modifier = modifier
                .pressScaleFeedback(interactionSource, pressedScale = 0.985f)
                .clip(shape)
                .background(bgBrush)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = PohMint.copy(alpha = 0.22f)),
                    onClick = onClick
                )
                .padding(contentPadding),
            content = content
        )
    } else {
        Column(
            modifier = modifier
                .clip(shape)
                .background(bgBrush)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlassInnerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(PohGlassInset)
            .border(1.dp, PohBorderSubtle, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    backgroundColor: Color = color.copy(alpha = 0.16f),
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(targetValue = color, animationSpec = tween(180), label = "pill_fg")
    val animatedBg by animateColorAsState(targetValue = backgroundColor, animationSpec = tween(180), label = "pill_bg")

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(animatedBg)
            .border(1.dp, animatedColor.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = animatedColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = animatedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassIconBadge(
    icon: ImageVector,
    tint: Color = PohMint,
    bgColor: Color = PohTealPrimary.copy(alpha = 0.22f),
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    val animatedTint by animateColorAsState(targetValue = tint, animationSpec = tween(180), label = "badge_tint")
    val animatedBg by animateColorAsState(targetValue = bgColor, animationSpec = tween(180), label = "badge_bg")
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(animatedBg)
            .border(1.dp, animatedTint.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = animatedTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    tag: String = "search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = PohTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = PohIcons.Search,
                contentDescription = "Cari",
                tint = PohMint,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PohIcons.X,
                        contentDescription = "Hapus pencarian",
                        tint = PohTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PohTealAccent,
            unfocusedBorderColor = PohBorderGlass,
            focusedContainerColor = PohInputBgFocused,
            unfocusedContainerColor = PohInputBgUnfocused,
            focusedTextColor = PohTextPrimary,
            unfocusedTextColor = PohTextPrimary,
            cursorColor = PohMint
        ),
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: ImageVector? = null,
    supportingText: String? = null,
    tag: String = ""
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PohTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else null,
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = PohMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PohMint,
                unfocusedBorderColor = PohBorderGlass,
                focusedContainerColor = PohInputBgFocused,
                unfocusedContainerColor = PohInputBgUnfocused,
                focusedLabelColor = PohMint,
                unfocusedLabelColor = PohTextSecondary,
                focusedTextColor = PohTextPrimary,
                unfocusedTextColor = PohTextPrimary,
                cursorColor = PohMint
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
        )
        if (!supportingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = PohTextMuted,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = PohCharcoalDeep,
            checkedTrackColor = PohMint,
            checkedBorderColor = PohMint,
            uncheckedThumbColor = PohTextSecondary,
            uncheckedTrackColor = PohSwitchOffTrack,
            uncheckedBorderColor = PohBorderGlass
        ),
        modifier = modifier.then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    )
}

@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = PohTealPrimary,
    contentColor: Color = PohOnAccent,
    tag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = PohGlassFillLight,
            disabledContentColor = PohTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .pressScaleFeedback(interactionSource)
            .height(48.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = PohMint,
    enabled: Boolean = true,
    tag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = if (enabled) 0.45f else 0.20f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = tint.copy(alpha = 0.08f),
            contentColor = tint
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .pressScaleFeedback(interactionSource)
            .height(48.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PohGlassInset)
            .border(1.dp, PohBorderGlass, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) PohTealPrimary else Color.Transparent,
                animationSpec = tween(180),
                label = "seg_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) PohMint.copy(alpha = 0.45f) else Color.Transparent,
                animationSpec = tween(180),
                label = "seg_border"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) PohOnAccent else PohTextSecondary,
                animationSpec = tween(180),
                label = "seg_text"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .border(if (selected) 1.dp else 0.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable { onSelect(index) }
                    .padding(horizontal = 6.dp)
                    .testTag("segment_${label.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val backInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBack,
            interactionSource = backInteraction,
            shape = CircleShape,
            color = PohGlassFill,
            border = BorderStroke(1.dp, PohBorderGlass),
            modifier = Modifier
                .pressScaleFeedback(backInteraction, pressedScale = 0.94f)
                .size(48.dp)
                .testTag("back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PohIcons.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PohMint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun GlassEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassIconBadge(
                icon = icon,
                tint = PohMint,
                bgColor = PohTealPrimary.copy(alpha = 0.2f),
                size = 56.dp,
                iconSize = 26.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PohTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PohTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Interactive dark-glass vector map card with road grid, optional delivery radius ring,
 * and tappable pin relocation for Pengaturan & Pesanan Detail.
 */
@Composable
fun InteractiveMapPinCard(
    latitude: Double,
    longitude: Double,
    label: String,
    radiusKm: Double? = null,
    interactive: Boolean = false,
    onLocationPicked: ((Double, Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Normalize pin position within visual map box from lat/lng offset around Jakarta (-6.2088, 106.8456)
    val pinFractionX = (((longitude - 106.79) / 0.12).coerceIn(0.15, 0.85)).toFloat()
    val pinFractionY = ((((-6.15) - latitude) / 0.12).coerceIn(0.18, 0.82)).toFloat()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PohMapCanvasBg)
            .border(1.dp, PohBorderGlass, RoundedCornerShape(18.dp))
            .pointerInput(interactive) {
                if (interactive && onLocationPicked != null) {
                    detectTapGestures { offset ->
                        val fx = (offset.x / size.width).coerceIn(0.1f, 0.9f)
                        val fy = (offset.y / size.height).coerceIn(0.1f, 0.9f)
                        val newLng = 106.79 + fx * 0.12
                        val newLat = -6.15 - fy * 0.12
                        onLocationPicked(
                            (Math.round(newLat * 10000.0) / 10000.0),
                            (Math.round(newLng * 10000.0) / 10000.0)
                        )
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Subtle map grid & stylized roads
            val gridColor = PohMint.copy(alpha = 0.08f)
            for (i in 1..6) {
                drawLine(gridColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), 1.5f)
            }
            for (i in 1..4) {
                drawLine(gridColor, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 1.5f)
            }
            // Diagonal arterial roads
            val roadColor = PohTealAccent.copy(alpha = 0.22f)
            drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w, h * 0.28f), 5f)
            drawLine(roadColor, Offset(w * 0.22f, 0f), Offset(w * 0.68f, h), 4f)
            drawLine(PohTealPrimary.copy(alpha = 0.16f), Offset(0f, h * 0.25f), Offset(w, h * 0.62f), 3f)

            val pinCenter = Offset(w * pinFractionX, h * pinFractionY)

            // Delivery radius visual circle
            if (radiusKm != null && radiusKm > 0.0) {
                val rPx = (radiusKm.toFloat() / 15f).coerceIn(0.16f, 0.46f) * minOf(w, h)
                drawCircle(
                    color = PohTealAccent.copy(alpha = 0.18f),
                    radius = rPx,
                    center = pinCenter
                )
                drawCircle(
                    color = PohMint.copy(alpha = 0.65f),
                    radius = rPx,
                    center = pinCenter,
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            } else {
                // Soft glow halo around pin
                val haloRadius = 42.dp.toPx().coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PohMint.copy(alpha = 0.35f), Color.Transparent),
                        center = pinCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = pinCenter
                )
            }

            // Pin marker
            drawCircle(
                color = PohMint,
                radius = 9.dp.toPx(),
                center = pinCenter
            )
            drawCircle(
                color = PohCharcoalDeep,
                radius = 4.dp.toPx(),
                center = pinCenter
            )
        }

        // Top-left label pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PohCharcoalBg.copy(alpha = 0.85f))
                .border(1.dp, PohBorderGlass, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = PohIcons.MapPin,
                contentDescription = null,
                tint = PohMint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bottom coordinate badge
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PohCharcoalBg.copy(alpha = 0.85f))
                .border(1.dp, PohBorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.4f, %.4f", latitude, longitude),
                style = MonoMetricSmall,
                color = PohMintSoft
            )
            if (interactive) {
                Text(
                    text = "• Ketuk peta geser pin",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}
