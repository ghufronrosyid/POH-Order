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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohMintSoft
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import com.example.ui.theme.PohWarning
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SvgEmerald = Color(0xFF0A753B)
private val SvgGold = Color(0xFFF2BC38)

/**
 * Pure resolution-independent animated SVG/Vector illustrations for the 3-step Splash/Onboarding flow.
 * Adapts dynamically to Dark and Light Glass modes with synchronized page-entry & continuous loops.
 */
@Composable
fun SplashStepSvgScene(
    stepIndex: Int,
    isActivePage: Boolean,
    modifier: Modifier = Modifier
) {
    val entrance = remember(stepIndex) { Animatable(0f) }
    val secondaryEntrance = remember(stepIndex) { Animatable(0f) }

    LaunchedEffect(isActivePage, stepIndex) {
        if (isActivePage) {
            entrance.snapTo(0.15f)
            secondaryEntrance.snapTo(0f)
            launch {
                entrance.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                secondaryEntrance.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                )
            }
        } else {
            entrance.snapTo(1f)
            secondaryEntrance.snapTo(1f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "splash_svg_loop_$stepIndex")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "svg_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "svg_pulse"
    )
    val sweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "svg_sweep"
    )

    val isDark = PohThemeState.isDark
    val surfaceTop = if (isDark) Color(0xFF10221D) else Color(0xFFF6FCFA)
    val surfaceBottom = if (isDark) Color(0xFF091311) else Color(0xFFE4F4EF)
    val cardCardBg = if (isDark) Color(0xEE142923) else Color(0xF8FFFFFF)
    val cardCardAlt = if (isDark) Color(0xDD0E1D19) else Color(0xFFF0FAF7)
    val strokeTint = PohMint
    val primaryTeal = PohTealPrimary
    val accentTeal = PohTealAccent
    val successColor = PohSuccess
    val infoColor = PohInfo
    val warningColor = PohWarning
    val textStrong = PohTextPrimary
    val textSoft = PohTextSecondary
    val subtleBorder = PohBorderGlass

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("splash_svg_scene_${stepIndex + 1}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Shared ambient SVG blueprint backdrop & diagonal mesh
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(surfaceTop, surfaceBottom),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )
            drawBlueprintGrid(
                w = w,
                h = h,
                lineColor = strokeTint.copy(alpha = if (isDark) 0.08f else 0.11f)
            )

            val e = entrance.value
            val s = secondaryEntrance.value

            when (stepIndex) {
                0 -> drawStep1AiAgentScene(
                    w = w,
                    h = h,
                    entrance = e,
                    secondary = s,
                    phase = phase,
                    pulse = pulse,
                    isDark = isDark,
                    cardBg = cardCardBg,
                    cardAlt = cardCardAlt,
                    mint = strokeTint,
                    teal = primaryTeal,
                    tealAccent = accentTeal,
                    success = successColor,
                    textStrong = textStrong,
                    textSoft = textSoft,
                    border = subtleBorder
                )
                1 -> drawStep2VerifyScanScene(
                    w = w,
                    h = h,
                    entrance = e,
                    secondary = s,
                    phase = phase,
                    pulse = pulse,
                    scanProgress = sweep,
                    isDark = isDark,
                    cardBg = cardCardBg,
                    cardAlt = cardCardAlt,
                    mint = strokeTint,
                    teal = primaryTeal,
                    tealAccent = accentTeal,
                    success = successColor,
                    warning = warningColor,
                    textStrong = textStrong,
                    textSoft = textSoft,
                    border = subtleBorder
                )
                else -> drawStep3StoreHubScene(
                    w = w,
                    h = h,
                    entrance = e,
                    secondary = s,
                    phase = phase,
                    pulse = pulse,
                    sweep = sweep,
                    isDark = isDark,
                    cardBg = cardCardBg,
                    cardAlt = cardCardAlt,
                    mint = strokeTint,
                    teal = primaryTeal,
                    tealAccent = accentTeal,
                    success = successColor,
                    info = infoColor,
                    warning = warningColor,
                    textStrong = textStrong,
                    textSoft = textSoft,
                    border = subtleBorder
                )
            }
        }
    }
}

private fun DrawScope.drawBlueprintGrid(w: Float, h: Float, lineColor: Color) {
    val cols = 8
    val rows = 6
    for (c in 1 until cols) {
        val x = w * c / cols
        drawLine(lineColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.dp.toPx())
    }
    for (r in 1 until rows) {
        val y = h * r / rows
        drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
    }
}

/**
 * STEP 1 SVG SCENE: POH Agent AI 24/7 (Orbiting rings + Headset Bot Emblem + Floating Chat Bubbles)
 */
private fun DrawScope.drawStep1AiAgentScene(
    w: Float,
    h: Float,
    entrance: Float,
    secondary: Float,
    phase: Float,
    pulse: Float,
    isDark: Boolean,
    cardBg: Color,
    cardAlt: Color,
    mint: Color,
    teal: Color,
    tealAccent: Color,
    success: Color,
    textStrong: Color,
    textSoft: Color,
    border: Color
) {
    val cx = w * 0.50f
    val cy = h * 0.45f
    val u = minOf(w, h) * 0.42f

    // 1. Concentric orbital radar rings
    val outerR = u * (0.96f + 0.04f * pulse)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tealAccent.copy(alpha = if (isDark) 0.25f else 0.16f), Color.Transparent),
            center = Offset(cx, cy),
            radius = outerR * 1.15f
        ),
        radius = outerR * 1.15f,
        center = Offset(cx, cy)
    )
    rotate(degrees = (phase * 180f / PI).toFloat() * 0.35f, pivot = Offset(cx, cy)) {
        drawCircle(
            color = mint.copy(alpha = 0.30f),
            radius = outerR * 0.92f,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            )
        )
    }
    rotate(degrees = -(phase * 180f / PI).toFloat() * 0.5f, pivot = Offset(cx, cy)) {
        drawCircle(
            color = tealAccent.copy(alpha = 0.35f),
            radius = outerR * 0.68f,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 12f), 0f)
            )
        )
    }

    // 2. Left Floating Customer Chat Bubble (gentle float up/down)
    val leftFloatY = sin(phase) * 5.dp.toPx()
    val leftOffsetX = (1f - secondary) * (-24.dp.toPx())
    translate(left = leftOffsetX, top = leftFloatY) {
        val bw = w * 0.31f
        val bh = h * 0.20f
        val bx = w * 0.07f
        val by = h * 0.18f
        drawRoundRect(
            color = cardBg,
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        drawRoundRect(
            color = border,
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.1.dp.toPx())
        )
        // Customer bubble line bars
        val pad = bw * 0.14f
        drawLine(
            color = mint.copy(alpha = 0.85f),
            start = Offset(bx + pad, by + bh * 0.36f),
            end = Offset(bx + bw - pad * 1.4f, by + bh * 0.36f),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = textSoft.copy(alpha = 0.55f),
            start = Offset(bx + pad, by + bh * 0.66f),
            end = Offset(bx + bw * 0.65f, by + bh * 0.66f),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 3. Right Floating AI Reply Bubble with Typing Wave Dots
    val rightFloatY = sin(phase + 2.1f) * 5.dp.toPx()
    val rightOffsetX = (1f - secondary) * (24.dp.toPx())
    translate(left = rightOffsetX, top = rightFloatY) {
        val bw = w * 0.32f
        val bh = h * 0.22f
        val bx = w * 0.61f
        val by = h * 0.52f
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(teal.copy(alpha = if (isDark) 0.42f else 0.16f), cardAlt)
            ),
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        drawRoundRect(
            color = mint.copy(alpha = 0.58f),
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )
        // Animated 3 typing dots
        val dotY = by + bh * 0.40f
        for (i in 0..2) {
            val bounce = sin(phase * 2.2f - i * 0.85f) * 2.5.dp.toPx()
            drawCircle(
                color = if (i == 2) SvgGold else mint,
                radius = 3.dp.toPx(),
                center = Offset(bx + bw * (0.28f + i * 0.17f), dotY + bounce)
            )
        }
        // Fast reply indicator bar
        drawLine(
            color = success,
            start = Offset(bx + bw * 0.18f, by + bh * 0.72f),
            end = Offset(bx + bw * 0.76f, by + bh * 0.72f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 4. Center Hero Vector POH Headset Bot Medallion
    val heroFloatY = sin(phase + 1.0f) * 3.dp.toPx()
    scale(scale = entrance, pivot = Offset(cx, cy)) {
        translate(top = heroFloatY) {
            val emblemR = u * 0.50f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF14382F), Color(0xFF0A1D18)),
                    center = Offset(cx, cy),
                    radius = emblemR
                ),
                radius = emblemR,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = mint.copy(alpha = 0.72f),
                radius = emblemR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.8.dp.toPx())
            )

            // Headset headband arc
            val arcR = emblemR * 0.56f
            drawArc(
                color = Color.White,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - arcR, cy - arcR - emblemR * 0.06f),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round)
            )
            // Left & right earcups
            val cupW = emblemR * 0.22f
            val cupH = emblemR * 0.42f
            drawRoundRect(
                color = SvgEmerald,
                topLeft = Offset(cx - arcR - cupW * 0.55f, cy - cupH * 0.4f),
                size = Size(cupW, cupH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = SvgEmerald,
                topLeft = Offset(cx + arcR - cupW * 0.45f, cy - cupH * 0.4f),
                size = Size(cupW, cupH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Bot Visor + Blinking eyes
            val visorW = emblemR * 0.80f
            val visorH = emblemR * 0.44f
            drawRoundRect(
                color = Color(0xFF0D2822),
                topLeft = Offset(cx - visorW / 2f, cy - visorH * 0.42f),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = mint.copy(alpha = 0.65f),
                topLeft = Offset(cx - visorW / 2f, cy - visorH * 0.42f),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
            val eyeScaleY = if (pulse > 0.93f) 0.18f else 1f
            val eyeY = cy - visorH * 0.20f
            drawRoundRect(
                color = mint,
                topLeft = Offset(cx - visorW * 0.24f, eyeY - (3.5.dp.toPx() * eyeScaleY)),
                size = Size(5.dp.toPx(), 7.dp.toPx() * eyeScaleY),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = mint,
                topLeft = Offset(cx + visorW * 0.14f, eyeY - (3.5.dp.toPx() * eyeScaleY)),
                size = Size(5.dp.toPx(), 7.dp.toPx() * eyeScaleY),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Boom mic + glowing gold orb
            val micPath = Path().apply {
                moveTo(cx + arcR, cy + cupH * 0.45f)
                quadraticTo(cx + arcR * 0.6f, cy + emblemR * 0.56f, cx + emblemR * 0.12f, cy + emblemR * 0.54f)
            }
            drawPath(
                path = micPath,
                color = Color.White,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = SvgGold,
                radius = 4.2.dp.toPx(),
                center = Offset(cx + emblemR * 0.10f, cy + emblemR * 0.54f)
            )

            // Orbiting 4-point AI Gold Sparkle Star
            val orbitAngle = phase * 0.8f - 0.5f
            val sx = cx + cos(orbitAngle) * (emblemR * 1.18f)
            val sy = cy + sin(orbitAngle) * (emblemR * 0.88f)
            drawFourPointStar(
                center = Offset(sx, sy),
                radius = (7.5.dp.toPx()) * (0.85f + 0.25f * pulse),
                color = SvgGold
            )
        }
    }

    // 5. Top-right active live dot beacon
    drawCircle(
        color = success.copy(alpha = 0.25f * (1f - pulse)),
        radius = (9.dp.toPx()) + (7.dp.toPx()) * pulse,
        center = Offset(w * 0.86f, h * 0.18f)
    )
    drawCircle(
        color = success,
        radius = 4.5.dp.toPx(),
        center = Offset(w * 0.86f, h * 0.18f)
    )
}

/**
 * STEP 2 SVG SCENE: AI Payment Proof Verification (Receipt + Animated Laser Scanner + 3 AI Chips + Shield)
 */
private fun DrawScope.drawStep2VerifyScanScene(
    w: Float,
    h: Float,
    entrance: Float,
    secondary: Float,
    phase: Float,
    pulse: Float,
    scanProgress: Float,
    isDark: Boolean,
    cardBg: Color,
    cardAlt: Color,
    mint: Color,
    teal: Color,
    tealAccent: Color,
    success: Color,
    warning: Color,
    textStrong: Color,
    textSoft: Color,
    border: Color
) {
    val receiptW = w * 0.40f
    val receiptH = h * 0.68f
    val rx = w * 0.12f
    val ry = h * 0.12f

    // Ambient halo behind receipt
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tealAccent.copy(alpha = if (isDark) 0.24f else 0.15f), Color.Transparent),
            center = Offset(rx + receiptW * 0.5f, ry + receiptH * 0.5f),
            radius = receiptH * 0.72f
        ),
        radius = receiptH * 0.72f,
        center = Offset(rx + receiptW * 0.5f, ry + receiptH * 0.5f)
    )

    // 1. Center-left Vector Transfer Receipt with Zigzag edge
    scale(scale = entrance, pivot = Offset(rx + receiptW / 2f, ry + receiptH / 2f)) {
        val zigCount = 7
        val stepX = receiptW / zigCount
        val toothH = 6.dp.toPx()
        val receiptPath = Path().apply {
            moveTo(rx + 12.dp.toPx(), ry)
            lineTo(rx + receiptW - 12.dp.toPx(), ry)
            quadraticTo(rx + receiptW, ry, rx + receiptW, ry + 12.dp.toPx())
            lineTo(rx + receiptW, ry + receiptH - toothH)
            for (i in zigCount - 1 downTo 0) {
                lineTo(rx + i * stepX + stepX / 2f, ry + receiptH)
                lineTo(rx + i * stepX, ry + receiptH - toothH)
            }
            lineTo(rx, ry + 12.dp.toPx())
            quadraticTo(rx, ry, rx + 12.dp.toPx(), ry)
            close()
        }
        drawPath(path = receiptPath, color = cardBg)
        drawPath(
            path = receiptPath,
            color = mint.copy(alpha = 0.55f),
            style = Stroke(width = 1.3.dp.toPx())
        )

        // Header chip & bank mark inside receipt
        drawRoundRect(
            color = teal.copy(alpha = if (isDark) 0.35f else 0.14f),
            topLeft = Offset(rx + receiptW * 0.12f, ry + receiptH * 0.11f),
            size = Size(receiptW * 0.76f, receiptH * 0.17f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        drawLine(
            color = mint,
            start = Offset(rx + receiptW * 0.22f, ry + receiptH * 0.195f),
            end = Offset(rx + receiptW * 0.66f, ry + receiptH * 0.195f),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Receipt line items
        val rowsY = listOf(0.38f, 0.50f, 0.62f, 0.74f)
        val rowsEnd = listOf(0.80f, 0.64f, 0.84f, 0.56f)
        rowsY.forEachIndexed { idx, yFrac ->
            val lineY = ry + receiptH * yFrac
            drawLine(
                color = if (idx == 0) textStrong.copy(alpha = 0.8f) else textSoft.copy(alpha = 0.45f),
                start = Offset(rx + receiptW * 0.14f, lineY),
                end = Offset(rx + receiptW * rowsEnd[idx], lineY),
                strokeWidth = if (idx == 0) 4.dp.toPx() else 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Animated sweeping Laser Scan Beam across the receipt!
        val scanY = ry + receiptH * (0.14f + 0.68f * scanProgress)
        val beamTrailH = 22.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    mint.copy(alpha = 0.32f),
                    mint.copy(alpha = 0.05f)
                ),
                startY = scanY - beamTrailH,
                endY = scanY
            ),
            topLeft = Offset(rx + 6.dp.toPx(), scanY - beamTrailH),
            size = Size(receiptW - 12.dp.toPx(), beamTrailH)
        )
        drawLine(
            color = mint,
            start = Offset(rx + 4.dp.toPx(), scanY),
            end = Offset(rx + receiptW - 4.dp.toPx(), scanY),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 2. Right Stack: 3 Animated AI Extraction Chips (Nominal, Tanggal, Penerima)
    val chipX = w * 0.57f
    val chipW = w * 0.36f
    val chipH = h * 0.15f
    val chipSpecs = listOf(
        Triple(0.14f, success, 0.22f),
        Triple(0.34f, mint, 0.48f),
        Triple(0.54f, warning, 0.72f)
    )
    chipSpecs.forEachIndexed { idx, (yFrac, accent, threshold) ->
        val highlighted = scanProgress >= threshold
        val slideOffset = (1f - secondary) * (18.dp.toPx() * (idx + 1))
        val floatY = sin(phase + idx * 1.1f) * 2.dp.toPx()
        translate(left = slideOffset, top = floatY) {
            val cyTop = h * yFrac
            drawRoundRect(
                color = if (highlighted) cardBg else cardAlt,
                topLeft = Offset(chipX, cyTop),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            drawRoundRect(
                color = if (highlighted) accent.copy(alpha = 0.80f) else border,
                topLeft = Offset(chipX, cyTop),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = if (highlighted) 1.5.dp.toPx() else 1.dp.toPx())
            )
            // Check / dot status node
            val nodeCenter = Offset(chipX + 14.dp.toPx(), cyTop + chipH / 2f)
            drawCircle(
                color = accent.copy(alpha = if (highlighted) 0.24f else 0.12f),
                radius = 7.dp.toPx(),
                center = nodeCenter
            )
            drawCircle(
                color = accent,
                radius = 3.2.dp.toPx(),
                center = nodeCenter
            )
            // Chip text bar
            drawLine(
                color = textStrong.copy(alpha = if (highlighted) 0.85f else 0.45f),
                start = Offset(chipX + 28.dp.toPx(), cyTop + chipH * 0.48f),
                end = Offset(chipX + chipW - 14.dp.toPx(), cyTop + chipH * 0.48f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // 3. Floating AI Shield-Check Seal at bottom-right
    val shieldCenter = Offset(w * 0.78f, h * 0.79f)
    val shieldR = minOf(w, h) * 0.125f
    drawCircle(
        color = success.copy(alpha = 0.22f * pulse),
        radius = shieldR * (1.2f + 0.22f * pulse),
        center = shieldCenter
    )
    drawCircle(
        color = success,
        radius = shieldR,
        center = shieldCenter
    )
    val checkPath = Path().apply {
        moveTo(shieldCenter.x - shieldR * 0.42f, shieldCenter.y + shieldR * 0.02f)
        lineTo(shieldCenter.x - shieldR * 0.10f, shieldCenter.y + shieldR * 0.34f)
        lineTo(shieldCenter.x + shieldR * 0.44f, shieldCenter.y - shieldR * 0.28f)
    }
    drawPath(
        path = checkPath,
        color = Color.White,
        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * STEP 3 SVG SCENE: Store Control Hub (Storefront Canopy + Animated Revenue Chart + Floating Widgets)
 */
private fun DrawScope.drawStep3StoreHubScene(
    w: Float,
    h: Float,
    entrance: Float,
    secondary: Float,
    phase: Float,
    pulse: Float,
    sweep: Float,
    isDark: Boolean,
    cardBg: Color,
    cardAlt: Color,
    mint: Color,
    teal: Color,
    tealAccent: Color,
    success: Color,
    info: Color,
    warning: Color,
    textStrong: Color,
    textSoft: Color,
    border: Color
) {
    val dashW = w * 0.62f
    val dashH = h * 0.64f
    val dx = w * 0.10f
    val dy = h * 0.18f

    // 1. Main Dashboard Vector Panel + Store Awning Crown
    scale(scale = entrance, pivot = Offset(dx + dashW / 2f, dy + dashH / 2f)) {
        drawRoundRect(
            color = cardBg,
            topLeft = Offset(dx, dy),
            size = Size(dashW, dashH),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        drawRoundRect(
            color = mint.copy(alpha = 0.55f),
            topLeft = Offset(dx, dy),
            size = Size(dashW, dashH),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 1.3.dp.toPx())
        )

        // Store Awning Stripes across the top of the panel
        val awningH = dashH * 0.16f
        val stripes = 5
        val stripeW = dashW / stripes
        for (i in 0 until stripes) {
            drawRoundRect(
                color = if (i % 2 == 0) teal else tealAccent.copy(alpha = 0.65f),
                topLeft = Offset(dx + i * stripeW + 2.dp.toPx(), dy + 4.dp.toPx()),
                size = Size(stripeW - 4.dp.toPx(), awningH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }

        // Animated 5-Bar Revenue Chart inside the dashboard
        val chartLeft = dx + dashW * 0.10f
        val chartBottom = dy + dashH * 0.86f
        val chartW = dashW * 0.80f
        val maxBarH = dashH * 0.44f
        val baseHeights = listOf(0.42f, 0.62f, 0.52f, 0.78f, 0.94f)
        val barSlot = chartW / baseHeights.size
        val barW = barSlot * 0.56f

        drawLine(
            color = textSoft.copy(alpha = 0.35f),
            start = Offset(chartLeft, chartBottom),
            end = Offset(chartLeft + chartW, chartBottom),
            strokeWidth = 1.4.dp.toPx()
        )

        val peakPoints = mutableListOf<Offset>()
        baseHeights.forEachIndexed { idx, baseFrac ->
            val wave = sin(phase + idx * 0.9f) * 0.06f
            val hFrac = ((baseFrac + wave) * entrance).coerceIn(0.18f, 1f)
            val bh = maxBarH * hFrac
            val bx = chartLeft + idx * barSlot + (barSlot - barW) / 2f
            val by = chartBottom - bh
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(mint, teal.copy(alpha = 0.55f))
                ),
                topLeft = Offset(bx, by),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            peakPoints += Offset(bx + barW / 2f, by - 8.dp.toPx())
        }

        // Smooth Revenue Trend Curve + Traveling Highlight Dot
        if (peakPoints.size >= 2) {
            val curvePath = Path().apply {
                moveTo(peakPoints.first().x, peakPoints.first().y)
                for (i in 1 until peakPoints.size) {
                    val prev = peakPoints[i - 1]
                    val cur = peakPoints[i]
                    val midX = (prev.x + cur.x) / 2f
                    cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                }
            }
            drawPath(
                path = curvePath,
                color = SvgGold,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Interpolate traveling indicator dot along trend points
            val segFloat = sweep * (peakPoints.size - 1)
            val segIdx = segFloat.toInt().coerceIn(0, peakPoints.size - 2)
            val t = segFloat - segIdx
            val p0 = peakPoints[segIdx]
            val p1 = peakPoints[segIdx + 1]
            val dotPos = Offset(
                x = p0.x + (p1.x - p0.x) * t,
                y = p0.y + (p1.y - p0.y) * t
            )
            drawCircle(
                color = SvgGold.copy(alpha = 0.32f),
                radius = 7.dp.toPx(),
                center = dotPos
            )
            drawCircle(
                color = SvgGold,
                radius = 3.5.dp.toPx(),
                center = dotPos
            )
        }
    }

    // 2. Right Column Floating Mini-Cards (Live Notif + AI FAQ Sparkle)
    val widgetX = w * 0.67f
    val widgetW = w * 0.26f
    val widgetH = h * 0.24f

    // Top-right Notification Bell Pill
    val topFloat = sin(phase + 0.6f) * 4.dp.toPx()
    translate(left = (1f - secondary) * 18.dp.toPx(), top = topFloat) {
        val wy = h * 0.15f
        drawRoundRect(
            color = cardAlt,
            topLeft = Offset(widgetX, wy),
            size = Size(widgetW, widgetH),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        drawRoundRect(
            color = border,
            topLeft = Offset(widgetX, wy),
            size = Size(widgetW, widgetH),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.1.dp.toPx())
        )
        // Mini bell + live dot
        val bellC = Offset(widgetX + widgetW * 0.34f, wy + widgetH * 0.50f)
        drawCircle(color = info.copy(alpha = 0.18f), radius = 10.dp.toPx(), center = bellC)
        drawCircle(color = info, radius = 4.dp.toPx(), center = bellC)
        drawCircle(color = Color(0xFFF43F5E), radius = 3.dp.toPx(), center = Offset(bellC.x + 6.dp.toPx(), bellC.y - 6.dp.toPx()))
        drawLine(
            color = textStrong.copy(alpha = 0.78f),
            start = Offset(widgetX + widgetW * 0.58f, wy + widgetH * 0.50f),
            end = Offset(widgetX + widgetW * 0.85f, wy + widgetH * 0.50f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Bottom-right AI FAQ Sparkle Pill
    val bottomFloat = sin(phase + 2.4f) * 4.dp.toPx()
    translate(left = (1f - secondary) * 22.dp.toPx(), top = bottomFloat) {
        val wy = h * 0.46f
        drawRoundRect(
            color = cardAlt,
            topLeft = Offset(widgetX, wy),
            size = Size(widgetW, widgetH),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        drawRoundRect(
            color = mint.copy(alpha = 0.55f),
            topLeft = Offset(widgetX, wy),
            size = Size(widgetW, widgetH),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 1.1.dp.toPx())
        )
        drawFourPointStar(
            center = Offset(widgetX + widgetW * 0.30f, wy + widgetH * 0.50f),
            radius = 7.dp.toPx() * (0.85f + 0.25f * pulse),
            color = SvgGold
        )
        drawLine(
            color = mint,
            start = Offset(widgetX + widgetW * 0.48f, wy + widgetH * 0.42f),
            end = Offset(widgetX + widgetW * 0.86f, wy + widgetH * 0.42f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = success,
            start = Offset(widgetX + widgetW * 0.48f, wy + widgetH * 0.64f),
            end = Offset(widgetX + widgetW * 0.74f, wy + widgetH * 0.64f),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
    drawCircle(color = color.copy(alpha = 0.45f), radius = inner * 1.4f, center = center)
}
