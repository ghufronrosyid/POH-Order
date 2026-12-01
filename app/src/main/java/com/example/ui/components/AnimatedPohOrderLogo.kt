package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohTealAccent
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

// Official POH Order brand logo colors (headset emerald + AI sparkle gold)
private val PohLogoEmerald = Color(0xFF0A753B)
private val PohLogoEmeraldHighlight = Color(0xFF13964E)
private val PohLogoGold = Color(0xFFF2BC38)
private val PohLogoGoldGlow = Color(0xFFFFD86B)

/**
 * Master synchronized choreography state driving BOTH the separated POH Order logo
 * elements and every row of the Login form on a single harmonic beat timeline.
 */
@Stable
class LoginChoreographyState {
    // Logo separated element channels
    val badgeProgress = Animatable(0f)
    val headbandSweep = Animatable(0f)
    val headbandSettle = Animatable(0f)
    val earcupProgress = Animatable(0f)
    val boomSweep = Animatable(0f)
    val micOrbScale = Animatable(0f)
    val micRipple = Animatable(0f)
    val starScale = Animatable(0f)
    val starRotation = Animatable(-48f)
    val shimmerSweep = Animatable(0f)

    // Login form row channels (locked to the exact same beats as logo elements)
    val cardProgress = Animatable(0f)
    val headerRowProgress = Animatable(0f)
    val emailRowProgress = Animatable(0f)
    val passwordRowProgress = Animatable(0f)
    val buttonRowProgress = Animatable(0f)
    val footerRowProgress = Animatable(0f)

    suspend fun playSynchronizedEntrance(fromOnboardingStep3: Boolean) = coroutineScope {
        // Reset all channels cleanly to initial frame
        badgeProgress.snapTo(0f)
        headbandSweep.snapTo(0f)
        headbandSettle.snapTo(0f)
        earcupProgress.snapTo(0f)
        boomSweep.snapTo(0f)
        micOrbScale.snapTo(0f)
        micRipple.snapTo(0f)
        starScale.snapTo(0f)
        starRotation.snapTo(-48f)
        shimmerSweep.snapTo(0f)

        cardProgress.snapTo(0f)
        headerRowProgress.snapTo(0f)
        emailRowProgress.snapTo(0f)
        passwordRowProgress.snapTo(0f)
        buttonRowProgress.snapTo(0f)
        footerRowProgress.snapTo(0f)

        // When arriving right after Step 3 ("Mulai Sekarang"), wait briefly so the
        // screen crossfade clears before the synchronized logo + form reveal begins.
        if (fromOnboardingStep3) {
            delay(110L)
        }

        // BEAT 0 (0ms): Medallion badge + outer Login GlassCard enter together
        launch {
            badgeProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            cardProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }

        // BEAT 1 (95ms): Top Headband Arch unfurls symmetrically from crown outward
        delay(95L)
        launch {
            headbandSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            headbandSettle.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        // BEAT 2 (115ms -> t=210ms): Left & Right Earcups lock in + Title/Subtitle row rises
        delay(115L)
        launch {
            earcupProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            headerRowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }

        // BEAT 3 (115ms -> t=325ms): Mic Boom Arm sweeps out + Email Input row glides in
        delay(115L)
        launch {
            boomSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        launch {
            emailRowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 330, easing = FastOutSlowInEasing)
            )
        }

        // BEAT 4 (115ms -> t=440ms): Gold Mic Tip Orb pops in + Password Input row glides in
        delay(115L)
        launch {
            micOrbScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.50f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            micRipple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            passwordRowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 330, easing = FastOutSlowInEasing)
            )
        }

        // BEAT 5 (115ms -> t=555ms): 4-Point AI Sparkle Star blooms + Submit CTA button snaps in
        delay(115L)
        launch {
            starScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            starRotation.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.64f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            buttonRowProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        // BEAT 6 (115ms -> t=670ms): Diagonal lock-in shimmer + Footer row settles softly
        delay(115L)
        launch {
            shimmerSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        launch {
            footerRowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
    }

    /**
     * Replays ONLY the separated logo assembly (e.g., when user taps the logo)
     * without disturbing the form rows or keyboard focus.
     */
    suspend fun replayLogoOnly() = coroutineScope {
        headbandSweep.snapTo(0f)
        headbandSettle.snapTo(0f)
        earcupProgress.snapTo(0f)
        boomSweep.snapTo(0f)
        micOrbScale.snapTo(0f)
        micRipple.snapTo(0f)
        starScale.snapTo(0f)
        starRotation.snapTo(-48f)
        shimmerSweep.snapTo(0f)

        launch {
            headbandSweep.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            headbandSettle.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
        }
        delay(100L)
        launch {
            earcupProgress.animateTo(1f, spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMedium))
        }
        delay(100L)
        launch {
            boomSweep.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        }
        delay(100L)
        launch {
            micOrbScale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
        }
        launch {
            micRipple.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        delay(95L)
        launch {
            starScale.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            starRotation.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
        }
        delay(95L)
        launch {
            shimmerSweep.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
        }
    }
}

@Composable
fun rememberLoginChoreography(
    entranceKey: Int,
    fromOnboardingStep3: Boolean
): LoginChoreographyState {
    val state = remember { LoginChoreographyState() }
    LaunchedEffect(entranceKey, fromOnboardingStep3) {
        state.playSynchronizedEntrance(fromOnboardingStep3 = fromOnboardingStep3)
    }
    return state
}

/**
 * Helper modifier that animates a single login form row using a synchronized 0f..1f channel
 * from [LoginChoreographyState] (smooth vertical rise, fade-in, and crisp subtle scale).
 */
fun Modifier.syncedRowReveal(
    progress: Float,
    slideDistanceDp: Float = 22f,
    startScale: Float = 0.965f
): Modifier = this.graphicsLayer {
    val clamped = progress.coerceIn(0f, 1.08f)
    val easedAlpha = progress.coerceIn(0f, 1f)
    alpha = easedAlpha
    translationY = (1f - clamped) * slideDistanceDp * density
    val s = startScale + (1f - startScale) * clamped
    scaleX = s
    scaleY = s
}

/**
 * Animated POH Order vector logo with every geometric piece separated into independent
 * animated layers:
 *  1. Top Headband Arch (symmetrical unfurl from crown)
 *  2. Left Earcup Pill (springs inward from left)
 *  3. Right Earcup Pill (springs inward from right)
 *  4. Curved Mic Boom Arm (sweeps smoothly from right earcup)
 *  5. Gold Mic Tip Orb (bounces onto tip + golden ripple ring)
 *  6. Center 4-Point AI Sparkle Star (blooms with twist + continuous synced idle breathing)
 */
@Composable
fun AnimatedPohOrderLogo(
    choreography: LoginChoreographyState,
    isLoading: Boolean = false,
    size: Dp = 96.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Single shared infinite clock so all idle micro-motions stay phase-locked
    val infiniteTransition = rememberInfiniteTransition(label = "poh_logo_idle_sync")
    val idlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "poh_idle_phase"
    )
    val loadingSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "poh_loading_star_spin"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "poh_aura_pulse"
    )

    val badgeVal = choreography.badgeProgress.value
    val headbandSweepVal = choreography.headbandSweep.value.coerceIn(0f, 1f)
    val headbandSettleVal = choreography.headbandSettle.value
    val earcupVal = choreography.earcupProgress.value
    val boomSweepVal = choreography.boomSweep.value.coerceIn(0f, 1f)
    val micOrbVal = choreography.micOrbScale.value.coerceAtLeast(0f)
    val micRippleVal = choreography.micRipple.value.coerceIn(0f, 1f)
    val starScaleVal = choreography.starScale.value.coerceAtLeast(0f)
    val starRotVal = choreography.starRotation.value
    val shimmerVal = choreography.shimmerSweep.value.coerceIn(0f, 1f)

    // Phase-locked sinusoidal values once assembled
    val assembledWeight = starScaleVal.coerceIn(0f, 1f)
    val sineWave = sin(idlePhase.toDouble()).toFloat()
    val floatOffsetUnits = sineWave * 1.4f * assembledWeight
    val starIdleScale = 1f + (sineWave * 0.065f * assembledWeight)
    val starIdleTilt = sineWave * 6.5f * assembledWeight
    val boomIdleTilt = sineWave * 2.2f * assembledWeight

    val badgeScale = 0.62f + 0.38f * badgeVal
    val badgeAlpha = badgeVal.coerceIn(0f, 1f)

    val borderBrush = Brush.sweepGradient(
        colors = listOf(
            PohMint.copy(alpha = 0.85f),
            PohLogoGold.copy(alpha = 0.90f),
            PohTealAccent.copy(alpha = 0.78f),
            PohMint.copy(alpha = 0.85f)
        )
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                // Soft emerald-to-gold halo pulsing behind the medallion
                val haloRadius = (this.size.maxDimension * 0.78f).coerceAtLeast(1f)
                val alphaFactor = auraPulse * badgeAlpha
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohMint.copy(alpha = alphaFactor * 0.65f),
                            PohLogoGold.copy(alpha = alphaFactor * 0.38f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = center
                )
            }
            .graphicsLayer {
                scaleX = badgeScale
                scaleY = badgeScale
                alpha = badgeAlpha
            }
            .clip(CircleShape)
            .background(Color.White)
            .border(width = 2.2.dp, brush = borderBrush, shape = CircleShape)
            .semantics {
                contentDescription = "Logo POH Order beranimasi"
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = PohMint.copy(alpha = 0.25f)),
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .testTag("login_animated_logo")
            .padding(9.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = this.size.minDimension
            if (side <= 0f) return@Canvas
            val s = side / 100f

            // Subtle synchronized vertical floating breath for the headset assembly
            val floatY = floatOffsetUnits * s

            // ------------------------------------------------------------
            // LAYER 1: TOP HEADBAND ARCH (symmetrical crown-outward unfurl)
            // ------------------------------------------------------------
            if (headbandSweepVal > 0.005f) {
                val archRadius = 27.6f * s
                val archStroke = 8.4f * s
                val archCenterY = 44.0f * s + floatY - ((1f - headbandSettleVal) * 9.5f * s)
                val archCenterX = 50.0f * s
                val halfSweep = 90f * headbandSweepVal

                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(PohLogoEmeraldHighlight, PohLogoEmerald),
                        startY = archCenterY - archRadius,
                        endY = archCenterY + archStroke
                    ),
                    startAngle = 270f - halfSweep,
                    sweepAngle = halfSweep * 2f,
                    useCenter = false,
                    topLeft = Offset(archCenterX - archRadius, archCenterY - archRadius),
                    size = Size(archRadius * 2f, archRadius * 2f),
                    style = Stroke(width = archStroke, cap = StrokeCap.Butt),
                    alpha = headbandSweepVal.coerceIn(0f, 1f)
                )
            }

            // ------------------------------------------------------------
            // LAYER 2 & 3: LEFT & RIGHT EARCUP PILLS (mirrored spring snap)
            // ------------------------------------------------------------
            if (earcupVal > 0.005f) {
                val earAlpha = earcupVal.coerceIn(0f, 1f)
                val earScale = (0.45f + 0.55f * earcupVal).coerceAtLeast(0.01f)
                val earShift = (1f - earcupVal) * 14.5f * s
                val earWidth = 12.6f * s
                val earHeight = 25.0f * s
                val earTop = 45.2f * s + floatY
                val earRadius = CornerRadius(6.3f * s, 6.3f * s)

                // Left earcup pill
                val leftX = 14.4f * s - earShift
                val leftPivot = Offset(leftX + earWidth / 2f, earTop + earHeight / 2f)
                scale(scaleX = earScale, scaleY = earScale, pivot = leftPivot) {
                    drawRoundRect(
                        color = PohLogoEmerald,
                        topLeft = Offset(leftX, earTop),
                        size = Size(earWidth, earHeight),
                        cornerRadius = earRadius,
                        alpha = earAlpha
                    )
                }

                // Right earcup pill
                val rightX = 73.0f * s + earShift
                val rightPivot = Offset(rightX + earWidth / 2f, earTop + earHeight / 2f)
                scale(scaleX = earScale, scaleY = earScale, pivot = rightPivot) {
                    drawRoundRect(
                        color = PohLogoEmerald,
                        topLeft = Offset(rightX, earTop),
                        size = Size(earWidth, earHeight),
                        cornerRadius = earRadius,
                        alpha = earAlpha
                    )
                }
            }

            // ------------------------------------------------------------
            // LAYER 4 & 5: ARTICULATED MIC BOOM ARM + GOLD MIC TIP ORB
            // Both rotate together around the right-earcup hinge so they stay locked!
            // ------------------------------------------------------------
            val hingePivot = Offset(79.3f * s, 67.2f * s + floatY)
            withTransform({
                rotate(degrees = boomIdleTilt, pivot = hingePivot)
            }) {
                // Curved green boom arm sweeping from right earcup to bottom-center
                if (boomSweepVal > 0.005f) {
                    val boomRadius = 18.0f * s
                    val boomCenter = Offset(61.3f * s, 67.2f * s + floatY)
                    drawArc(
                        color = PohLogoEmerald,
                        startAngle = 0f,
                        sweepAngle = 86f * boomSweepVal,
                        useCenter = false,
                        topLeft = Offset(boomCenter.x - boomRadius, boomCenter.y - boomRadius),
                        size = Size(boomRadius * 2f, boomRadius * 2f),
                        style = Stroke(width = 6.2f * s, cap = StrokeCap.Round),
                        alpha = boomSweepVal.coerceIn(0f, 1f)
                    )
                }

                // Gold microphone tip orb + subtle golden landing ripple
                if (micOrbVal > 0.005f) {
                    val orbCenter = Offset(58.5f * s, 85.2f * s + floatY)
                    val baseOrbRadius = 5.6f * s

                    // Expanding golden confirmation ripple when orb lands
                    if (micRippleVal > 0.01f && micRippleVal < 0.99f) {
                        val rippleRadius = baseOrbRadius * (1.0f + 1.55f * micRippleVal)
                        drawCircle(
                            color = PohLogoGold.copy(alpha = (1f - micRippleVal) * 0.55f),
                            radius = rippleRadius,
                            center = orbCenter,
                            style = Stroke(width = 1.6f * s)
                        )
                    }

                    // Soft warm idle halo around gold mic orb
                    val orbHaloRadius = baseOrbRadius * (1.45f + 0.12f * sineWave * assembledWeight)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PohLogoGoldGlow.copy(alpha = 0.42f * micOrbVal.coerceIn(0f, 1f)),
                                Color.Transparent
                            ),
                            center = orbCenter,
                            radius = orbHaloRadius.coerceAtLeast(1f)
                        ),
                        radius = orbHaloRadius.coerceAtLeast(1f),
                        center = orbCenter
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PohLogoGoldGlow, PohLogoGold),
                            center = Offset(orbCenter.x - 1.2f * s, orbCenter.y - 1.2f * s),
                            radius = (baseOrbRadius * 1.4f).coerceAtLeast(1f)
                        ),
                        radius = baseOrbRadius * micOrbVal,
                        center = orbCenter,
                        alpha = micOrbVal.coerceIn(0f, 1f)
                    )
                }
            }

            // ------------------------------------------------------------
            // LAYER 6: CENTER 4-POINT AI SPARKLE STAR (bloom + twist + idle glow)
            // ------------------------------------------------------------
            if (starScaleVal > 0.005f) {
                val starCenter = Offset(50.0f * s, 39.2f * s + floatY * 0.65f)
                val starAlpha = starScaleVal.coerceIn(0f, 1f)
                val combinedScale = starScaleVal * starIdleScale
                val combinedRotation = starRotVal + if (isLoading) loadingSpin else starIdleTilt

                // Warm radial sparkle glow behind the 4-point star
                val glowRadius = (15.5f * s * combinedScale).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohLogoGoldGlow.copy(alpha = (0.36f + 0.14f * sineWave) * starAlpha),
                            Color.Transparent
                        ),
                        center = starCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = starCenter
                )

                val rx = 8.0f * s
                val ry = 9.0f * s
                val waist = 0.19f
                val starPath = Path().apply {
                    moveTo(starCenter.x, starCenter.y - ry)
                    quadraticTo(
                        starCenter.x + rx * waist,
                        starCenter.y - ry * waist,
                        starCenter.x + rx,
                        starCenter.y
                    )
                    quadraticTo(
                        starCenter.x + rx * waist,
                        starCenter.y + ry * waist,
                        starCenter.x,
                        starCenter.y + ry
                    )
                    quadraticTo(
                        starCenter.x - rx * waist,
                        starCenter.y + ry * waist,
                        starCenter.x - rx,
                        starCenter.y
                    )
                    quadraticTo(
                        starCenter.x - rx * waist,
                        starCenter.y - ry * waist,
                        starCenter.x,
                        starCenter.y - ry
                    )
                    close()
                }

                withTransform({
                    rotate(degrees = combinedRotation, pivot = starCenter)
                    scale(scaleX = combinedScale, scaleY = combinedScale, pivot = starCenter)
                }) {
                    drawPath(
                        path = starPath,
                        brush = Brush.linearGradient(
                            colors = listOf(PohLogoGoldGlow, PohLogoGold),
                            start = Offset(starCenter.x - rx, starCenter.y - ry),
                            end = Offset(starCenter.x + rx, starCenter.y + ry)
                        ),
                        alpha = starAlpha
                    )
                }
            }

            // ------------------------------------------------------------
            // LAYER 7: FINAL LOCK-IN DIAGONAL SHIMMER SWEEP
            // ------------------------------------------------------------
            if (shimmerVal > 0.01f && shimmerVal < 0.99f) {
                val sweepPos = (-40f + 180f * shimmerVal) * s
                val bandAlpha = sin(shimmerVal * PI).toFloat() * 0.42f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = bandAlpha),
                            PohLogoGoldGlow.copy(alpha = bandAlpha * 0.65f),
                            Color.Transparent
                        ),
                        start = Offset(sweepPos - 26f * s, 0f),
                        end = Offset(sweepPos + 26f * s, side)
                    )
                )
            }
        }
    }
}
