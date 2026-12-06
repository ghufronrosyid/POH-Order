package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/** Unified bottom clearance so FloatingPillBottomNav never overlaps scrollable content. */
val PohBottomNavClearance = 124.dp

/** Unified top clearance so FixedGlassTopBar never overlaps the first scrolled card. */
val PohTopBarClearance = 82.dp

/** Unified horizontal screen gutter and card radius across all 11 admin screens. */
val PohScreenHorizontalPadding = 16.dp
val PohCardCornerRadius = 30.dp

/**
 * Shared liquid entrance used by cards and glass surfaces across admin and
 * superadmin. It only transforms the layer, so list layout never shifts.
 */
@Composable
fun Modifier.liquidEntrance(): Modifier {
    val progress = remember { Animatable(0f) }
    val delayMillis = remember { (0..4).random() * 42 }
    val density = LocalDensity.current.density

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 640,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing
            )
        )
    }

    return this.graphicsLayer {
        val value = progress.value.coerceIn(0f, 1f)
        alpha = value
        translationY = (1f - value) * 30f * density
        scaleX = 0.94f + (0.06f * value)
        scaleY = 0.96f + (0.04f * value)
        rotationZ = (1f - value) * -1.1f
        cameraDistance = 18f * density
    }
}

/** Transparent green bubble sheen, rim light, and tiny trapped bubbles. */
fun Modifier.liquidBubbleSurface(cornerRadius: Dp = PohCardCornerRadius): Modifier =
    this.drawBehind {
        if (size.width <= 0f || size.height <= 0f) return@drawBehind
        val radiusPx = cornerRadius.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (PohThemeState.isDark) 0.20f else 0.52f),
                    PohMint.copy(alpha = if (PohThemeState.isDark) 0.13f else 0.18f),
                    Color.Transparent,
                    PohTealAccent.copy(alpha = if (PohThemeState.isDark) 0.10f else 0.12f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (PohThemeState.isDark) 0.62f else 0.88f),
                    PohMint.copy(alpha = 0.42f),
                    PohTealAccent.copy(alpha = 0.30f),
                    Color.White.copy(alpha = 0.20f)
                )
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.25.dp.toPx())
        )

        val bubbles = listOf(
            Triple(0.10f, 0.16f, 15f),
            Triple(0.88f, 0.22f, 10f),
            Triple(0.78f, 0.86f, 18f),
            Triple(0.24f, 0.92f, 8f)
        )
        bubbles.forEach { bubble ->
            val center = Offset(size.width * bubble.first, size.height * bubble.second)
            val bubbleRadius = bubble.third.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (PohThemeState.isDark) 0.20f else 0.46f),
                        PohMint.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = bubbleRadius
                ),
                radius = bubbleRadius,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = if (PohThemeState.isDark) 0.24f else 0.52f),
                radius = bubbleRadius,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = if (PohThemeState.isDark) 0.62f else 0.86f),
                radius = bubbleRadius * 0.16f,
                center = Offset(
                    center.x - bubbleRadius * 0.34f,
                    center.y - bubbleRadius * 0.38f
                )
            )
        }
    }

@Composable
private fun LiquidBubbleBackdropLayer() {
    val isDark = PohThemeState.isDark
    val infinite = rememberInfiniteTransition(label = "liquid_bubble_backdrop")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid_bubble_drift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid_bubble_pulse"
    )
    val rise by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquid_bubble_rise"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF0A2A1D), Color(0xFF061711), Color(0xFF03100B))
                } else {
                    listOf(Color(0xFFF4FFF7), Color(0xFFE7F7EC), Color(0xFFD9F2E0))
                }
            )
        )

        val blobs = listOf(
            Triple(0.08f, 0.04f, 0.72f),
            Triple(0.96f, 0.34f, 0.62f),
            Triple(0.18f, 0.92f, 0.68f),
            Triple(0.82f, 0.96f, 0.54f)
        )
        blobs.forEachIndexed { index, blob ->
            val center = Offset(
                x = width * blob.first + ((drift - 0.5f) * width * if (index % 2 == 0) 0.07f else -0.07f),
                y = height * blob.second + ((pulse - 0.5f) * height * 0.035f)
            )
            val radius = width * blob.third * (0.96f + (0.07f * pulse))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PohTealAccent.copy(alpha = if (isDark) 0.30f else 0.22f),
                        PohMint.copy(alpha = if (isDark) 0.14f else 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        val bubbles = listOf(
            Triple(0.12f, 0.18f, 34f),
            Triple(0.82f, 0.12f, 22f),
            Triple(0.68f, 0.30f, 13f),
            Triple(0.24f, 0.42f, 18f),
            Triple(0.92f, 0.52f, 42f),
            Triple(0.08f, 0.66f, 26f),
            Triple(0.42f, 0.74f, 12f),
            Triple(0.74f, 0.82f, 30f),
            Triple(0.30f, 0.94f, 20f),
            Triple(0.58f, 0.08f, 10f),
            Triple(0.48f, 0.54f, 9f),
            Triple(0.16f, 0.84f, 11f)
        )
        bubbles.forEachIndexed { index, bubble ->
            val speed = 0.10f + ((index % 4) * 0.035f)
            val wrappedY = ((bubble.second - (rise * speed)) % 1f + 1f) % 1f
            val wobble = sin((rise * 6.28318f) + (index * 1.37f)) * 14.dp.toPx()
            val center = Offset(
                x = width * bubble.first + wobble,
                y = height * wrappedY
            )
            val radius = bubble.third.dp.toPx() * (0.92f + (0.14f * pulse))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.20f else 0.52f),
                        PohMint.copy(alpha = if (isDark) 0.16f else 0.22f),
                        PohTealAccent.copy(alpha = if (isDark) 0.07f else 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = if (isDark) 0.34f else 0.72f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = PohMint.copy(alpha = if (isDark) 0.28f else 0.42f),
                radius = radius * 0.82f,
                center = center,
                style = Stroke(width = 0.7.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = if (isDark) 0.78f else 0.94f),
                radius = radius * 0.15f,
                center = Offset(
                    center.x - radius * 0.36f,
                    center.y - radius * 0.40f
                )
            )
            drawArc(
                color = Color.White.copy(alpha = if (isDark) 0.56f else 0.84f),
                startAngle = 198f,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
                size = Size(radius * 1.72f, radius * 1.72f),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}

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
        targetValue = if (isScrolled) 10.dp else 12.dp,
        animationSpec = springSpec,
        label = "topbar_outer_h"
    )
    val outerTop by animateDpAsState(
        targetValue = if (isScrolled) 6.dp else 8.dp,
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
        targetValue = if (isScrolled) 30.dp else 28.dp,
        animationSpec = springSpec,
        label = "topbar_radius"
    )
    val elevation by animateDpAsState(
        targetValue = if (isScrolled) 18.dp else 10.dp,
        animationSpec = tween(220),
        label = "topbar_elevation"
    )
    val containerColor by animateColorAsState(
        targetValue = PohGlassNavFill,
        animationSpec = tween(220),
        label = "topbar_bg"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = 1f,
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
            modifier = Modifier
                .fillMaxWidth()
                .liquidBubbleSurface(cornerRadius)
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
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it / 2 } +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(340))) togetherWith
                    (fadeOut(tween(160)) + slideOutVertically(tween(220)) { -it / 2 } +
                        scaleOut(targetScale = 0.98f, animationSpec = tween(220))) using
                    SizeTransform(clip = false)
            },
            label = "liquid_header_title"
        ) { animatedTitle ->
            Text(
                text = animatedTitle,
                style = if (isScrolled) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "press_scale"
    )
    return this.graphicsLayer {
        val squash = (1f - scale).coerceIn(-0.04f, 0.12f)
        scaleX = 1f - (squash * 0.72f)
        scaleY = 1f - (squash * 1.28f)
        translationY = squash * 18f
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
                containerColor = PohGlassNavFill,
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
            trackColor = PohGlassInset,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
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
            .pressScaleFeedback(interactionSource, pressedScale = 0.90f)
            .size(buttonSize)
            .liquidBubbleSurface(buttonSize / 2)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isDark,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.55f, animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))) togetherWith
                        (fadeOut(tween(160)) + scaleOut(targetScale = 0.55f, animationSpec = tween(160)))
                },
                label = "theme_mode_icon_swap"
            ) { dark ->
                Icon(
                    imageVector = if (dark) PohIcons.Sun else PohIcons.Moon,
                    contentDescription = if (dark) "Ganti ke mode terang" else "Ganti ke mode gelap",
                    tint = if (dark) PohWarning else PohMint,
                    modifier = Modifier
                        .size(iconSize)
                        .rotate(if (dark) 18f else -18f)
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PohCharcoalBg)
    ) {
        LiquidBubbleBackdropLayer()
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
            PohGlassFill,
            PohCardGradientBottom
        )
    )

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Column(
            modifier = modifier
                .liquidEntrance()
                .pressScaleFeedback(interactionSource, pressedScale = 0.982f)
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = PohTealAccent.copy(alpha = 0.42f),
                    spotColor = PohTealAccent.copy(alpha = 0.52f)
                )
                .clip(shape)
                .background(bgBrush)
                .liquidBubbleSurface(cornerRadius)
                .border(width = 1.25.dp, brush = borderBrush, shape = shape)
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
                .liquidEntrance()
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = PohTealAccent.copy(alpha = 0.36f),
                    spotColor = PohTealAccent.copy(alpha = 0.46f)
                )
                .clip(shape)
                .background(bgBrush)
                .liquidBubbleSurface(cornerRadius)
                .border(width = 1.25.dp, brush = borderBrush, shape = shape)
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
            .background(
                Brush.linearGradient(
                    listOf(
                        PohGlassFillLight,
                        PohGlassInset,
                        PohTealPrimary.copy(alpha = 0.14f)
                    )
                )
            )
            .liquidBubbleSurface(cornerRadius)
            .border(1.dp, PohBorderGlass, shape)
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
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "pill_fg"
    )
    val animatedBg by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "pill_bg"
    )

    Row(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(50), ambientColor = animatedColor, spotColor = animatedColor)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (PohThemeState.isDark) 0.16f else 0.46f),
                        animatedBg,
                        PohTealPrimary.copy(alpha = 0.14f)
                    )
                )
            )
            .liquidBubbleSurface(50.dp)
            .border(1.dp, animatedColor.copy(alpha = 0.48f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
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
        AnimatedContent(
            targetState = text,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 2 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 2 }) using
                    SizeTransform(clip = false)
            },
            label = "liquid_status_pill_text"
        ) { animatedText ->
            Text(
                text = animatedText,
                style = MaterialTheme.typography.labelMedium,
                color = animatedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "badge_tint"
    )
    val animatedBg by animateColorAsState(
        targetValue = bgColor,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "badge_bg"
    )
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                val value = entrance.value
                alpha = value.coerceIn(0f, 1f)
                scaleX = 0.72f + (0.28f * value)
                scaleY = 0.72f + (0.28f * value)
                translationY = (1f - value.coerceIn(0f, 1f)) * 10f
            }
            .shadow(12.dp, CircleShape, ambientColor = animatedTint, spotColor = animatedTint)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = if (PohThemeState.isDark) 0.34f else 0.72f),
                        animatedBg,
                        PohTealPrimary.copy(alpha = 0.24f),
                        PohGlassInset
                    )
                )
            )
            .liquidBubbleSurface(size / 2)
            .border(1.dp, animatedTint.copy(alpha = 0.48f), CircleShape),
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
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldScale by animateFloatAsState(
        targetValue = if (isFocused) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_search_focus_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) PohMint else PohBorderGlass,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "liquid_search_border"
    )
    OutlinedTextField(
        interactionSource = interactionSource,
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
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = borderColor,
            unfocusedBorderColor = borderColor,
            focusedContainerColor = PohInputBgFocused,
            unfocusedContainerColor = PohInputBgUnfocused,
            focusedTextColor = PohTextPrimary,
            unfocusedTextColor = PohTextPrimary,
            cursorColor = PohMint
        ),
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .scale(fieldScale)
            .shadow(
                elevation = if (isFocused) 16.dp else 7.dp,
                shape = RoundedCornerShape(50),
                ambientColor = PohTealAccent.copy(alpha = 0.42f),
                spotColor = PohTealAccent.copy(alpha = 0.52f)
            )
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
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldScale by animateFloatAsState(
        targetValue = if (isFocused) 1.012f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_field_focus_scale"
    )
    Column(modifier = modifier) {
        OutlinedTextField(
            interactionSource = interactionSource,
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
            shape = RoundedCornerShape(28.dp),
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
                .scale(fieldScale)
                .shadow(
                    elevation = if (isFocused) 16.dp else 7.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = PohTealAccent.copy(alpha = 0.38f),
                    spotColor = PohTealAccent.copy(alpha = 0.48f)
                )
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
        )
        AnimatedVisibility(
            visible = hasError,
            enter = fadeIn(tween(220)) + expandVertically(tween(280, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
        ) {
            Column {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = PohDanger,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
        if (false) {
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
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_switch_scale"
    )
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = PohTealAccent.copy(alpha = 0.72f),
            checkedBorderColor = PohMint.copy(alpha = 0.82f),
            uncheckedThumbColor = PohTextSecondary,
            uncheckedTrackColor = PohSwitchOffTrack,
            uncheckedBorderColor = PohBorderGlass
        ),
        modifier = modifier
            .scale(scale)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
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
    val animatedContainer by animateColorAsState(
        targetValue = if (enabled) containerColor else PohGlassFillLight,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "liquid_primary_container"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = if (enabled) contentColor else PohTextMuted,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = PohTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .pressScaleFeedback(interactionSource, pressedScale = 0.965f)
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 4.dp,
                shape = RoundedCornerShape(50),
                ambientColor = animatedContainer.copy(alpha = 0.58f),
                spotColor = animatedContainer.copy(alpha = 0.68f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (enabled) 0.34f else 0.10f),
                        animatedContainer.copy(alpha = if (enabled) 0.82f else 0.62f),
                        PohTealAccent.copy(alpha = if (enabled) 0.72f else 0.28f),
                        animatedContainer.copy(alpha = if (enabled) 0.92f else 0.62f)
                    )
                )
            )
            .liquidBubbleSurface(50.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.72f),
                        PohMint.copy(alpha = 0.58f),
                        PohTealAccent.copy(alpha = 0.42f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 2 } +
                    scaleIn(initialScale = 0.92f, animationSpec = tween(280))) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 2 } +
                        scaleOut(targetScale = 0.94f, animationSpec = tween(180))) using
                    SizeTransform(clip = false)
            },
            label = "liquid_primary_button_text"
        ) { animatedText ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = animatedText,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "liquid_outlined_tint"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (enabled) 0.58f else 0.22f),
                    animatedTint.copy(alpha = if (enabled) 0.62f else 0.24f),
                    PohTealAccent.copy(alpha = if (enabled) 0.42f else 0.18f)
                )
            )
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = animatedTint,
            disabledContentColor = PohTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .pressScaleFeedback(interactionSource, pressedScale = 0.965f)
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 12.dp else 3.dp,
                shape = RoundedCornerShape(50),
                ambientColor = animatedTint.copy(alpha = 0.42f),
                spotColor = animatedTint.copy(alpha = 0.52f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (PohThemeState.isDark) 0.14f else 0.44f),
                        animatedTint.copy(alpha = if (enabled) 0.16f else 0.07f),
                        PohTealPrimary.copy(alpha = if (enabled) 0.18f else 0.08f)
                    )
                )
            )
            .liquidBubbleSurface(50.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 2 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 2 }) using
                    SizeTransform(clip = false)
            },
            label = "liquid_outlined_button_text"
        ) { animatedText ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = animatedTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = animatedText,
                    style = MaterialTheme.typography.labelLarge,
                    color = animatedTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val safeSelectedIndex = selectedIndex.coerceIn(0, options.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(50),
                ambientColor = PohTealAccent.copy(alpha = 0.42f),
                spotColor = PohTealAccent.copy(alpha = 0.52f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    listOf(
                        PohGlassFillLight,
                        PohGlassInset,
                        PohTealPrimary.copy(alpha = 0.16f)
                    )
                )
            )
            .liquidBubbleSurface(50.dp)
            .border(1.dp, PohBorderGlass, RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val lensOffset by animateDpAsState(
            targetValue = segmentWidth * safeSelectedIndex,
            animationSpec = spring(
                dampingRatio = 0.58f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "liquid_segment_lens_offset"
        )
        val lensScale = remember { Animatable(1f) }
        LaunchedEffect(safeSelectedIndex) {
            lensScale.snapTo(0.90f)
            lensScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
            )
        }

        Box(
            modifier = Modifier
                .offset(x = lensOffset, y = (-3).dp)
                .width(segmentWidth)
                .height(54.dp)
                .graphicsLayer {
                    scaleX = lensScale.value
                    scaleY = 1.04f
                }
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = PohTealAccent.copy(alpha = 0.58f),
                    spotColor = PohTealAccent.copy(alpha = 0.68f)
                )
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (PohThemeState.isDark) 0.30f else 0.62f),
                            PohMint.copy(alpha = 0.34f),
                            PohTealAccent.copy(alpha = 0.46f),
                            PohTealPrimary.copy(alpha = 0.58f)
                        )
                    )
                )
                .liquidBubbleSurface(50.dp)
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.86f),
                            PohMint.copy(alpha = 0.72f),
                            Color(0xFFFF6482).copy(alpha = 0.30f),
                            PohTealAccent.copy(alpha = 0.62f)
                        )
                    ),
                    shape = RoundedCornerShape(50)
                )
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == safeSelectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) Color.White else PohTextSecondary,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    label = "liquid_segment_text"
                )
                val itemScale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
                    label = "liquid_segment_item_scale"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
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
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.scale(itemScale)
                    )
                }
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
                .pressScaleFeedback(backInteraction, pressedScale = 0.90f)
                .size(backBtnSize)
                .liquidBubbleSurface(backBtnSize / 2)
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
    val infinite = rememberInfiniteTransition(label = "liquid_empty_float")
    val floatOffset by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid_empty_float_offset"
    )
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    translationY = floatOffset
                    scaleX = 1f + (floatOffset / 220f)
                    scaleY = 1f - (floatOffset / 260f)
                }
            ) {
                GlassIconBadge(
                    icon = icon,
                    tint = PohMint,
                    bgColor = PohTealPrimary.copy(alpha = 0.2f),
                    size = 56.dp,
                    iconSize = 26.dp
                )
            }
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
