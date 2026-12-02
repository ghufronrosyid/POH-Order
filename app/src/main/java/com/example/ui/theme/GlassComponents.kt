package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.util.MapProjection
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** Unified bottom clearance so FloatingPillBottomNav never overlaps scrollable content. */
val PohBottomNavClearance = 124.dp

/** Unified top clearance so FixedGlassTopBar never overlaps the first scrolled card. */
val PohTopBarClearance = 82.dp

/** Unified horizontal screen gutter and card radius across all 11 admin screens. */
val PohScreenHorizontalPadding = 16.dp
val PohCardCornerRadius = 22.dp

/**
 * Efficient scroll threshold detector backed by derivedStateOf (no per-pixel recomposition).
 */
@Composable
fun rememberIsListScrolled(
    listState: LazyListState,
    thresholdPx: Int = 14
): State<Boolean> {
    return remember(listState, thresholdPx) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > thresholdPx
        }
    }
}

/**
 * Fixed-top frosted glass navbar that smoothly animates into an elevated floating glass pill
 * with glowing mint-teal border and compact spacing as soon as the screen is scrolled.
 */
@Composable
fun FixedGlassTopBar(
    isScrolled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val springSpec = spring<Dp>(stiffness = Spring.StiffnessMediumLow)
    val outerHorizontal by animateDpAsState(
        targetValue = if (isScrolled) 10.dp else 0.dp,
        animationSpec = springSpec,
        label = "topbar_outer_h"
    )
    val outerTop by animateDpAsState(
        targetValue = if (isScrolled) 6.dp else 2.dp,
        animationSpec = springSpec,
        label = "topbar_outer_top"
    )
    val innerHorizontal by animateDpAsState(
        targetValue = if (isScrolled) 12.dp else 16.dp,
        animationSpec = springSpec,
        label = "topbar_inner_h"
    )
    val innerVertical by animateDpAsState(
        targetValue = if (isScrolled) 8.dp else 10.dp,
        animationSpec = springSpec,
        label = "topbar_inner_v"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isScrolled) 22.dp else 0.dp,
        animationSpec = springSpec,
        label = "topbar_radius"
    )
    val elevation by animateDpAsState(
        targetValue = if (isScrolled) 12.dp else 0.dp,
        animationSpec = tween(220),
        label = "topbar_elevation"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isScrolled) PohGlassNavFill else Color.Transparent,
        animationSpec = tween(220),
        label = "topbar_bg"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(220),
        label = "topbar_border_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (isScrolled) 0.992f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "topbar_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = outerHorizontal, end = outerHorizontal, top = outerTop)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("fixed_top_navbar")
    ) {
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = containerColor,
            shadowElevation = elevation,
            border = if (borderAlpha > 0.01f) {
                BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            PohMint.copy(alpha = 0.44f * borderAlpha),
                            PohTealAccent.copy(alpha = 0.22f * borderAlpha),
                            PohBorderSubtle.copy(alpha = borderAlpha)
                        )
                    )
                )
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = innerHorizontal, vertical = innerVertical),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Animated title + subtitle block for FixedGlassTopBar that smoothly collapses the subtitle
 * and compacts when the list is scrolled down.
 */
@Composable
fun FixedGlassHeaderTitle(
    title: String,
    subtitle: String? = null,
    isScrolled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = if (isScrolled) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
            color = PohTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AnimatedVisibility(
            visible = !isScrolled && !subtitle.isNullOrBlank(),
            enter = fadeIn(tween(180)) + expandVertically(tween(200)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
        ) {
            Text(
                text = subtitle.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = PohTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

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
    indicatorTopPadding: Dp = 0.dp,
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
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = indicatorTopPadding)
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
    errorText: String? = null,
    tag: String = ""
) {
    val hasError = !errorText.isNullOrBlank()
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = hasError,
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
                        tint = if (hasError) PohDanger else PohMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (hasError) PohDanger else PohMint,
                unfocusedBorderColor = if (hasError) PohDanger.copy(alpha = 0.78f) else PohBorderGlass,
                errorBorderColor = PohDanger,
                focusedContainerColor = PohInputBgFocused,
                unfocusedContainerColor = PohInputBgUnfocused,
                errorContainerColor = PohInputBgUnfocused,
                focusedLabelColor = if (hasError) PohDanger else PohMint,
                unfocusedLabelColor = if (hasError) PohDanger else PohTextSecondary,
                errorLabelColor = PohDanger,
                focusedTextColor = PohTextPrimary,
                unfocusedTextColor = PohTextPrimary,
                errorTextColor = PohTextPrimary,
                cursorColor = if (hasError) PohDanger else PohMint
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
        )
        if (hasError) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = PohDanger,
                modifier = Modifier.padding(start = 6.dp)
            )
        } else if (!supportingText.isNullOrBlank()) {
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
    isScrolled: Boolean = false,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val backInteraction = remember { MutableInteractionSource() }
    val backBtnSize by animateDpAsState(
        targetValue = if (isScrolled) 42.dp else 46.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "subbar_back_size"
    )
    FixedGlassTopBar(
        isScrolled = isScrolled,
        modifier = modifier
    ) {
        Surface(
            onClick = onBack,
            interactionSource = backInteraction,
            shape = CircleShape,
            color = PohGlassFill,
            border = BorderStroke(1.dp, PohBorderGlass),
            modifier = Modifier
                .pressScaleFeedback(backInteraction, pressedScale = 0.94f)
                .size(backBtnSize)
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
                style = if (isScrolled) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            AnimatedVisibility(
                visible = !isScrolled && !subtitle.isNullOrBlank(),
                enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
            ) {
                Text(
                    text = subtitle.orEmpty(),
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
 * Real interactive slippy-tile minimap (CartoDB Dark Matter / Voyager OpenStreetMap tiles)
 * with accurate Web Mercator projection for any coordinate worldwide, true metric delivery
 * radius overlay, interactive tap-to-move-pin, and floating zoom controls.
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
    val isDark = PohThemeState.isDark
    val context = LocalContext.current
    val density = LocalDensity.current

    var zoom by remember {
        mutableIntStateOf(MapProjection.recommendedZoomForRadius(radiusKm))
    }

    // Auto-adjust zoom when delivery radius changes significantly so the radius ring remains visible
    LaunchedEffect(radiusKm) {
        if (radiusKm != null && radiusKm > 0.0) {
            zoom = MapProjection.recommendedZoomForRadius(radiusKm)
        }
    }

    val centerTile = remember(latitude, longitude, zoom) {
        MapProjection.latLngToTile(latitude, longitude, zoom)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(if (interactive) 225.dp else 200.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PohMapCanvasBg)
            .border(1.dp, PohBorderGlass, RoundedCornerShape(18.dp))
            .clipToBounds()
            .pointerInput(interactive, latitude, longitude, zoom, density) {
                if (interactive && onLocationPicked != null) {
                    detectTapGestures { offset ->
                        val dxDp = (offset.x - size.width / 2f) / density.density
                        val dyDp = (offset.y - size.height / 2f) / density.density
                        val tappedTileX = centerTile.x + (dxDp / MapProjection.TILE_SIZE_DP)
                        val tappedTileY = centerTile.y + (dyDp / MapProjection.TILE_SIZE_DP)
                        val (newLat, newLng) = MapProjection.tileToLatLng(tappedTileX, tappedTileY, zoom)
                        val roundedLat = Math.round(newLat * 1_000_000.0) / 1_000_000.0
                        val roundedLng = Math.round(newLng * 1_000_000.0) / 1_000_000.0
                        onLocationPicked(roundedLat, roundedLng)
                    }
                }
            }
    ) {
        val widthDp = maxWidth.value
        val heightDp = maxHeight.value

        // 1. Subtle themed fallback grid underneath tiles (visible briefly while loading or offline)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val gridColor = PohMint.copy(alpha = if (isDark) 0.08f else 0.12f)
            for (i in 1..6) {
                drawLine(gridColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), 1.2f)
            }
            for (i in 1..4) {
                drawLine(gridColor, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 1.2f)
            }
        }

        // 2. Real slippy-tile layer measured at exact pixel tile size & placed at integer pixel seams
        val baseTileX = floor(centerTile.x).toInt()
        val baseTileY = floor(centerTile.y).toInt()
        val tileSpanX = ceil((widthDp / 2f) / MapProjection.TILE_SIZE_DP).toInt() + 1
        val tileSpanY = ceil((heightDp / 2f) / MapProjection.TILE_SIZE_DP).toInt() + 1
        val maxTileIndex = (1 shl zoom) - 1

        val visibleTiles = remember(baseTileX, baseTileY, tileSpanX, tileSpanY, zoom, widthDp, heightDp, isDark, centerTile) {
            buildList {
                for (dy in -tileSpanY..tileSpanY) {
                    val ty = baseTileY + dy
                    if (ty !in 0..maxTileIndex) continue
                    for (dx in -tileSpanX..tileSpanX) {
                        val rawTx = baseTileX + dx
                        val leftDp = (widthDp / 2f) + ((rawTx - centerTile.x) * MapProjection.TILE_SIZE_DP).toFloat()
                        val topDp = (heightDp / 2f) + ((ty - centerTile.y) * MapProjection.TILE_SIZE_DP).toFloat()
                        if (leftDp + MapProjection.TILE_SIZE_DP < -8f || leftDp > widthDp + 8f) continue
                        if (topDp + MapProjection.TILE_SIZE_DP < -8f || topDp > heightDp + 8f) continue
                        val wrappedTx = MapProjection.wrapTileX(rawTx, zoom)
                        add(Triple(MapProjection.tileUrl(zoom, wrappedTx, ty, isDark), leftDp, topDp))
                    }
                }
            }
        }

        Layout(
            content = {
                visibleTiles.forEach { (tileUrl, _, _) ->
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(tileUrl)
                            .crossfade(160)
                            .build(),
                        imageLoader = PohNetworkProvider.mapTileImageLoader,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) { measurables, constraints ->
            val tileSizePx = MapProjection.TILE_SIZE_DP.dp.roundToPx()
            val tileConstraints = Constraints.fixed(tileSizePx, tileSizePx)
            val placeables = measurables.map { it.measure(tileConstraints) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { index, placeable ->
                    val (_, leftDp, topDp) = visibleTiles[index]
                    placeable.place(
                        x = leftDp.dp.roundToPx(),
                        y = topDp.dp.roundToPx()
                    )
                }
            }
        }

        // 3. True metric delivery radius circle + glowing center teardrop pin overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val center = Offset(w / 2f, h / 2f)

            if (radiusKm != null && radiusKm > 0.0) {
                val radiusDp = MapProjection.radiusKmToDp(radiusKm, latitude, zoom)
                val rPx = (radiusDp.dp.toPx()).coerceIn(14.dp.toPx(), maxOf(w, h) * 1.4f)
                drawCircle(
                    color = PohTealAccent.copy(alpha = if (isDark) 0.22f else 0.16f),
                    radius = rPx,
                    center = center
                )
                drawCircle(
                    color = PohMint.copy(alpha = 0.85f),
                    radius = rPx,
                    center = center,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )
            } else {
                val haloRadius = 34.dp.toPx().coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PohTealAccent.copy(alpha = 0.34f), Color.Transparent),
                        center = center,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = center
                )
            }

            // Ground shadow dot at exact coordinate tip
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 5.5.dp.toPx(),
                center = Offset(center.x, center.y + 1.dp.toPx())
            )

            // Crisp teardrop map pin whose bottom tip touches exact (center.x, center.y)
            val pinHeadRadius = 10.dp.toPx()
            val pinHeadCenter = Offset(center.x, center.y - 16.dp.toPx())
            val tailPath = Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x - pinHeadRadius * 0.82f, pinHeadCenter.y + pinHeadRadius * 0.42f)
                lineTo(center.x + pinHeadRadius * 0.82f, pinHeadCenter.y + pinHeadRadius * 0.42f)
                close()
            }
            drawPath(path = tailPath, color = PohTealPrimary)
            drawCircle(
                color = PohTealPrimary,
                radius = pinHeadRadius,
                center = pinHeadCenter
            )
            drawCircle(
                color = Color.White,
                radius = pinHeadRadius,
                center = pinHeadCenter,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = PohMint,
                radius = 4.dp.toPx(),
                center = pinHeadCenter
            )
        }

        // 4. Top-left label pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PohCharcoalBg.copy(alpha = 0.88f))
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

        // 5. Right-side floating Zoom Controls (+ / -)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = { zoom = (zoom + 1).coerceAtMost(MapProjection.MAX_ZOOM) },
                enabled = zoom < MapProjection.MAX_ZOOM,
                shape = RoundedCornerShape(12.dp),
                color = PohCharcoalBg.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, PohBorderGlass),
                modifier = Modifier
                    .size(38.dp)
                    .testTag("map_zoom_in_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = PohIcons.Plus,
                        contentDescription = "Perbesar peta",
                        tint = if (zoom < MapProjection.MAX_ZOOM) PohMint else PohTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Surface(
                onClick = { zoom = (zoom - 1).coerceAtLeast(MapProjection.MIN_ZOOM) },
                enabled = zoom > MapProjection.MIN_ZOOM,
                shape = RoundedCornerShape(12.dp),
                color = PohCharcoalBg.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, PohBorderGlass),
                modifier = Modifier
                    .size(38.dp)
                    .testTag("map_zoom_out_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "−",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (zoom > MapProjection.MIN_ZOOM) PohMint else PohTextMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 6. Bottom-left coordinate & hint pill + bottom-right OSM attribution
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 10.dp, end = 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PohCharcoalBg.copy(alpha = 0.88f))
                .border(1.dp, PohBorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.5f, %.5f", latitude, longitude),
                style = MonoMetricSmall,
                color = PohMintSoft,
                maxLines = 1
            )
            if (interactive) {
                Text(
                    text = "• Ketuk peta",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = "© OSM",
            style = MaterialTheme.typography.labelSmall,
            color = PohTextMuted,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(PohCharcoalBg.copy(alpha = 0.72f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}
