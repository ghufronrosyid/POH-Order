package com.example.ui.screens

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnimatedPohOrderLogo
import com.example.ui.components.rememberLoginChoreography
import com.example.ui.components.syncedRowReveal
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohInputBgUnfocused
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohPurple
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import com.example.ui.theme.ThemeModeToggleButton
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private val LiquidViolet = Color(0xFF16A34A)
private val LiquidBlue = Color(0xFF22C55E)
private val LiquidCyan = Color(0xFF86EFAC)
private val LiquidTeal = Color(0xFF4ADE80)
private val LiquidPink = Color(0xFFFF6482)

private const val LiquidLensShaderSource = """
uniform shader content;
uniform float2 resolution;
uniform float2 center;
uniform float2 radius;
uniform float strength;
uniform float chromatic;

half4 main(float2 fragCoord) {
    float2 uv = (fragCoord - center) / radius;
    float distance = length(uv);
    float mask = 1.0 - smoothstep(0.68, 1.0, distance);
    float bulge = mask * mask * (3.0 - 2.0 * mask);
    float2 direction = distance > 0.001 ? uv / distance : float2(0.0, 0.0);
    float2 sampleCoord = fragCoord -
        direction * bulge * strength * radius.x * (0.18 + 0.82 * distance);
    sampleCoord = clamp(sampleCoord, float2(0.0, 0.0), resolution);

    float2 redCoord = clamp(
        sampleCoord + direction * chromatic * bulge,
        float2(0.0, 0.0),
        resolution
    );
    float2 blueCoord = clamp(
        sampleCoord - direction * chromatic * bulge,
        float2(0.0, 0.0),
        resolution
    );

    half4 color;
    color.r = content.eval(redCoord).r;
    color.g = content.eval(sampleCoord).g;
    color.b = content.eval(blueCoord).b;
    color.a = content.eval(sampleCoord).a;

    float rim = smoothstep(0.80, 0.97, distance) *
        (1.0 - smoothstep(0.97, 1.04, distance));
    color.rgb += rim * 0.16;
    return color;
}
"""

/**
 * Login screen for POH Order Admin (single account = single store, no store picker).
 * Features a separated multi-layer animated POH Order logo synchronized beat-by-beat
 * with every row of the login form — including a seamless choreographed arrival after Step 3.
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String, Boolean) -> Unit,
    onShowIntro: (() -> Unit)? = null,
    entranceKey: Int = 0,
    fromOnboardingStep3: Boolean = false
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var superadminMode by remember { mutableStateOf(false) }
    var hiddenDotTapCount by remember { mutableIntStateOf(0) }
    var hiddenDotFirstTapAt by remember { mutableLongStateOf(0L) }
    var liquidTransitionNonce by remember { mutableIntStateOf(0) }
    val hiddenDotInteractionSource = remember { MutableInteractionSource() }
    val liquidWash = remember { Animatable(1f) }
    val hiddenDotPulse = remember { Animatable(1f) }
    val liquidLensShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(LiquidLensShaderSource)
        } else {
            null
        }
    }

    val liquidProgress by animateFloatAsState(
        targetValue = if (superadminMode) 1f else 0f,
        animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing),
        label = "liquid_superadmin_progress"
    )
    val liquidAccent by animateColorAsState(
        targetValue = if (superadminMode) LiquidViolet else PohMint,
        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
        label = "liquid_login_accent"
    )
    val liquidSecondaryAccent by animateColorAsState(
        targetValue = if (superadminMode) LiquidCyan else PohTealAccent,
        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
        label = "liquid_login_secondary_accent"
    )
    var liquidDrift = 0.5f
    var liquidPulse = 0.5f
    if (superadminMode || liquidProgress > 0.01f) {
        val liquidInfinite = rememberInfiniteTransition(label = "liquid_login_ambient")
        val animatedDrift by liquidInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "liquid_login_drift"
        )
        val animatedPulse by liquidInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "liquid_login_pulse"
        )
        liquidDrift = animatedDrift
        liquidPulse = animatedPulse
    }

    LaunchedEffect(liquidTransitionNonce) {
        if (liquidTransitionNonce > 0) {
            liquidWash.snapTo(0f)
            liquidWash.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = 82f,
                    visibilityThreshold = 0.001f
                )
            )
        }
    }

    val choreography = rememberLoginChoreography(
        entranceKey = entranceKey,
        fromOnboardingStep3 = fromOnboardingStep3
    )
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        LiquidLoginBackdrop(
            progress = liquidProgress,
            drift = liquidDrift,
            pulse = liquidPulse
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            val morphPeak = liquidProgress * (1f - liquidProgress) * 4f
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .graphicsLayer {
                        val morphScale = 1f + (0.028f * morphPeak) + (0.006f * liquidProgress)
                        scaleX = morphScale
                        scaleY = 1f + (0.018f * morphPeak)
                        rotationY = morphPeak * if (superadminMode) 7f else -7f
                        rotationZ = morphPeak * if (superadminMode) -0.7f else 0.7f
                        translationY = -12f * morphPeak
                        cameraDistance = 18f * density
                        shadowElevation = (10f + (34f * liquidProgress) + (18f * morphPeak)) * density
                        spotShadowColor = LiquidViolet.copy(alpha = 0.72f)
                        ambientShadowColor = LiquidBlue.copy(alpha = 0.48f)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 10.dp)
                        .clip(RoundedCornerShape((30f + (14f * liquidProgress)).dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    LiquidViolet.copy(alpha = 0.42f * liquidProgress),
                                    LiquidBlue.copy(alpha = 0.34f * liquidProgress),
                                    LiquidTeal.copy(alpha = 0.38f * liquidProgress)
                                )
                            )
                        )
                        .alpha(0.72f)
                )

                GlassCard(
                    highlightBorder = true,
                    cornerRadius = (22f + (12f * liquidProgress)).dp,
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .syncedRowReveal(
                            progress = choreography.cardProgress.value,
                            slideDistanceDp = if (fromOnboardingStep3) 34f else 22f,
                            startScale = if (fromOnboardingStep3) 0.94f else 0.97f
                        )
                        .graphicsLayer {
                            val shader = liquidLensShader
                            val washProgress = liquidWash.value
                            if (shader != null && washProgress < 0.999f) {
                                val lensCenter = liquidLensCenter(
                                    progress = washProgress,
                                    toSuperadmin = superadminMode,
                                    width = size.width,
                                    height = size.height
                                )
                                val lensRadius = liquidLensRadius(
                                    progress = washProgress,
                                    density = density
                                )
                                val envelope = liquidLensEnvelope(washProgress)
                                shader.setFloatUniform(
                                    "resolution",
                                    size.width,
                                    size.height
                                )
                                shader.setFloatUniform("center", lensCenter.x, lensCenter.y)
                                shader.setFloatUniform("radius", lensRadius.x, lensRadius.y)
                                shader.setFloatUniform("strength", 0.34f * envelope)
                                shader.setFloatUniform(
                                    "chromatic",
                                    7f * density * envelope
                                )
                                renderEffect = RenderEffect
                                    .createRuntimeShaderEffect(shader, "content")
                                    .asComposeRenderEffect()
                            }
                        }
                        .drawBehind {
                            if (liquidProgress > 0.01f) {
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.30f * liquidProgress),
                                            LiquidPink.copy(alpha = 0.13f * liquidProgress),
                                            LiquidCyan.copy(alpha = 0.16f * liquidProgress),
                                            Color.Transparent
                                        ),
                                        start = Offset(
                                            x = size.width * (liquidDrift - 0.35f),
                                            y = 0f
                                        ),
                                        end = Offset(
                                            x = size.width * (liquidDrift + 0.65f),
                                            y = size.height
                                        )
                                    ),
                                    cornerRadius = CornerRadius(
                                        x = (22f + (12f * liquidProgress)).dp.toPx(),
                                        y = (22f + (12f * liquidProgress)).dp.toPx()
                                    )
                                )
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.72f * liquidProgress),
                                            LiquidCyan.copy(alpha = 0.38f * liquidProgress),
                                            LiquidViolet.copy(alpha = 0.46f * liquidProgress),
                                            Color.White.copy(alpha = 0.18f * liquidProgress)
                                        )
                                    ),
                                    cornerRadius = CornerRadius(
                                        x = (22f + (12f * liquidProgress)).dp.toPx(),
                                        y = (22f + (12f * liquidProgress)).dp.toPx()
                                    ),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }
                        }
                ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // BEAT 0..6: Separated POH Order vector logo (Headband, Left/Right Earcups,
                    // Curved Mic Boom, Gold Mic Orb, 4-Point AI Sparkle Star, Lock-in Shimmer)
                    LiquidLogoHalo(
                        progress = liquidProgress,
                        drift = liquidDrift,
                        pulse = liquidPulse
                    ) {
                        AnimatedPohOrderLogo(
                            choreography = choreography,
                            isLoading = isLoading,
                            size = 96.dp,
                            onClick = {
                                scope.launch { choreography.replayLogoOnly() }
                            }
                        )
                    }

                    // BEAT 2 (synced with Earcup pills snapping into place): Header Row
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.headerRowProgress.value,
                                slideDistanceDp = 18f,
                                startScale = 0.96f
                            )
                    ) {
                        AnimatedContent(
                            targetState = superadminMode,
                            transitionSpec = {
                                (
                                    fadeIn(tween(520, delayMillis = 120)) +
                                        slideInVertically(
                                            animationSpec = tween(620, easing = FastOutSlowInEasing)
                                        ) { height -> if (targetState) height / 2 else -height / 2 } +
                                        scaleIn(
                                            initialScale = 0.92f,
                                            animationSpec = tween(620, easing = FastOutSlowInEasing)
                                        )
                                    ) togetherWith (
                                    fadeOut(tween(260)) +
                                        slideOutVertically(
                                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                                        ) { height -> if (targetState) -height / 3 else height / 3 } +
                                        scaleOut(
                                            targetScale = 0.96f,
                                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                                        )
                                    ) using SizeTransform(clip = false)
                            },
                            label = "liquid_login_header_swap"
                        ) { superMode ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (superMode || fromOnboardingStep3) {
                                    LiquidModeBadge(superMode = superMode)
                                    Spacer(modifier = Modifier.height(9.dp))
                                }

                                Text(
                                    text = if (superMode) "POH Superadmin" else "POH Order Admin",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PohTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (superMode) {
                                        "Ruang kendali POH Agent dalam mode liquid glass"
                                    } else {
                                        "Masuk menggunakan akun admin toko Anda"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = superadminMode,
                        enter = fadeIn(tween(520, delayMillis = 180)) +
                            expandVertically(
                                animationSpec = tween(640, easing = FastOutSlowInEasing),
                                expandFrom = Alignment.Top
                            ) +
                            slideInVertically(
                                animationSpec = tween(640, easing = FastOutSlowInEasing)
                            ) { height -> -height / 3 },
                        exit = fadeOut(tween(240)) +
                            shrinkVertically(
                                animationSpec = tween(420, easing = FastOutSlowInEasing),
                                shrinkTowards = Alignment.Top
                            ) +
                            slideOutVertically(
                                animationSpec = tween(420, easing = FastOutSlowInEasing)
                            ) { height -> -height / 3 }
                    ) {
                        LiquidSecurityStrip(
                            progress = liquidProgress,
                            drift = liquidDrift
                        )
                    }

                    AnimatedVisibility(
                        visible = !errorMessage.isNullOrBlank(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PohDangerBg)
                                .border(1.dp, PohDanger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = PohIcons.Alert,
                                contentDescription = null,
                                tint = PohDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = PohDanger
                            )
                        }
                    }

                    val liquidFieldShape = RoundedCornerShape((16f + (14f * liquidProgress)).dp)
                    val liquidFocusedContainer = lerp(
                        PohInputBgFocused,
                        if (PohThemeState.isDark) Color(0xC7144A32) else Color(0xF2FFFFFF),
                        liquidProgress
                    )
                    val liquidUnfocusedContainer = lerp(
                        PohInputBgUnfocused,
                        if (PohThemeState.isDark) Color(0x9E123D2A) else Color(0xD9E7F7EC),
                        liquidProgress
                    )
                    val liquidUnfocusedBorder = lerp(
                        PohBorderGlass,
                        LiquidBlue.copy(alpha = 0.42f),
                        liquidProgress
                    )

                    // BEAT 3 (synced with Mic Boom Arm sweeping out): Email Input Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.emailRowProgress.value,
                                slideDistanceDp = 22f,
                                startScale = 0.965f
                            )
                    ) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = {
                                Text(
                                    text = if (superadminMode) "Email Superadmin" else "Email Admin Toko",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            placeholder = {
                                Text(
                                    text = if (superadminMode) "superadmin@poh.id" else "admin@toko.id",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PohTextMuted
                                )
                            },
                            leadingIcon = {
                                LiquidFieldIcon(
                                    icon = PohIcons.Mail,
                                    progress = liquidProgress,
                                    accent = liquidAccent
                                )
                            },
                            trailingIcon = {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = superadminMode,
                                    enter = fadeIn(tween(420, delayMillis = 160)) +
                                        scaleIn(initialScale = 0.55f, animationSpec = tween(520)),
                                    exit = fadeOut(tween(180)) +
                                        scaleOut(targetScale = 0.55f, animationSpec = tween(260))
                                ) {
                                    LiquidFieldIcon(
                                        icon = PohIcons.ShieldCheck,
                                        progress = liquidProgress,
                                        accent = LiquidViolet,
                                        compact = true
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            shape = liquidFieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = liquidAccent,
                                unfocusedBorderColor = liquidUnfocusedBorder,
                                focusedContainerColor = liquidFocusedContainer,
                                unfocusedContainerColor = liquidUnfocusedContainer,
                                focusedLabelColor = liquidAccent,
                                unfocusedLabelColor = PohTextSecondary,
                                focusedTextColor = PohTextPrimary,
                                unfocusedTextColor = PohTextPrimary,
                                cursorColor = liquidAccent
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = (10f * liquidProgress).dp,
                                    shape = liquidFieldShape,
                                    clip = false,
                                    ambientColor = LiquidBlue.copy(alpha = 0.34f),
                                    spotColor = LiquidViolet.copy(alpha = 0.42f)
                                )
                                .testTag("login_email_input")
                        )
                    }

                    // BEAT 4 (synced with Gold Mic Tip Orb landing): Password Input Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.passwordRowProgress.value,
                                slideDistanceDp = 22f,
                                startScale = 0.965f
                            )
                    ) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password", style = MaterialTheme.typography.labelMedium) },
                            placeholder = {
                                Text(
                                    "Masukkan password",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PohTextMuted
                                )
                            },
                            leadingIcon = {
                                LiquidFieldIcon(
                                    icon = PohIcons.Lock,
                                    progress = liquidProgress,
                                    accent = liquidSecondaryAccent
                                )
                            },
                            trailingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    LiquidViolet.copy(alpha = 0.20f * liquidProgress),
                                                    LiquidCyan.copy(alpha = 0.16f * liquidProgress)
                                                )
                                            )
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.34f * liquidProgress),
                                            shape = CircleShape
                                        )
                                        .clickable { passwordVisible = !passwordVisible },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) PohIcons.EyeOff else PohIcons.Eye,
                                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                                        tint = lerp(PohTextSecondary, LiquidViolet, liquidProgress),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!isLoading) onLogin(email, password, superadminMode)
                                }
                            ),
                            shape = liquidFieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = liquidSecondaryAccent,
                                unfocusedBorderColor = liquidUnfocusedBorder,
                                focusedContainerColor = liquidFocusedContainer,
                                unfocusedContainerColor = liquidUnfocusedContainer,
                                focusedLabelColor = liquidSecondaryAccent,
                                unfocusedLabelColor = PohTextSecondary,
                                focusedTextColor = PohTextPrimary,
                                unfocusedTextColor = PohTextPrimary,
                                cursorColor = liquidSecondaryAccent
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = (10f * liquidProgress).dp,
                                    shape = liquidFieldShape,
                                    clip = false,
                                    ambientColor = LiquidCyan.copy(alpha = 0.30f),
                                    spotColor = LiquidBlue.copy(alpha = 0.40f)
                                )
                                .testTag("login_password_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // BEAT 5 (synced with 4-Point AI Sparkle Star blooming): Submit Button Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.buttonRowProgress.value,
                                slideDistanceDp = 24f,
                                startScale = 0.95f
                            )
                    ) {
                        LiquidSubmitButton(
                            superMode = superadminMode,
                            progress = liquidProgress,
                            drift = liquidDrift,
                            isLoading = isLoading,
                            enabled = email.isNotBlank() && password.isNotBlank(),
                            onClick = { onLogin(email, password, superadminMode) }
                        )
                    }

                    // BEAT 6 (synced with final logo lock-in shimmer): Footer & Replay Intro Row
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.footerRowProgress.value,
                                slideDistanceDp = 16f,
                                startScale = 0.98f
                            )
                    ) {
                        AnimatedContent(
                            targetState = superadminMode,
                            transitionSpec = {
                                (
                                    fadeIn(tween(460, delayMillis = 220)) +
                                        slideInVertically(tween(560, easing = FastOutSlowInEasing)) { it / 2 }
                                    ) togetherWith (
                                    fadeOut(tween(220)) +
                                        slideOutVertically(tween(360, easing = FastOutSlowInEasing)) { -it / 2 }
                                    ) using SizeTransform(clip = false)
                            },
                            label = "liquid_login_footer_swap"
                        ) { superMode ->
                            Text(
                                text = if (superMode) {
                                    "Akses superadmin tetap diverifikasi server."
                                } else {
                                    "Sesi admin disimpan aman dengan cookie terenkripsi (7 hari)."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = PohTextMuted,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (onShowIntro != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onShowIntro() }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("login_replay_intro_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = PohIcons.Bot,
                                    contentDescription = null,
                                    tint = liquidAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Lihat Intro POH Agent AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = liquidAccent
                                )
                            }
                        }
                    }
                }
                }

                LiquidLensOverlay(
                    progress = liquidWash.value,
                    toSuperadmin = superadminMode,
                    modifier = Modifier.matchParentSize()
                )
            }
        }

        LiquidTransitionWash(
            progress = liquidWash.value,
            toSuperadmin = superadminMode
        )

        // Titik akses tersembunyi: ketuk 5 kali dalam 3 detik untuk
        // berpindah mode login. Ini hanya pintu UI; otorisasi tetap
        // sepenuhnya diverifikasi server berdasarkan role akun.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 4.dp)
                .size(48.dp)
                .clickable(
                    interactionSource = hiddenDotInteractionSource,
                    indication = null
                ) {
                    scope.launch {
                        hiddenDotPulse.snapTo(0f)
                        hiddenDotPulse.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                        )
                    }
                    val now = System.currentTimeMillis()
                    if (hiddenDotTapCount == 0 || now - hiddenDotFirstTapAt > 3_000L) {
                        hiddenDotFirstTapAt = now
                        hiddenDotTapCount = 1
                    } else {
                        hiddenDotTapCount += 1
                    }
                    if (hiddenDotTapCount >= 5) {
                        superadminMode = !superadminMode
                        liquidTransitionNonce += 1
                        password = ""
                        passwordVisible = false
                        hiddenDotTapCount = 0
                        hiddenDotFirstTapAt = 0L
                    }
                }
                .testTag("hidden_superadmin_dot"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .scale(0.55f + (0.75f * hiddenDotPulse.value))
                    .alpha((1f - hiddenDotPulse.value) * 0.72f)
                    .border(
                        width = 1.2.dp,
                        color = lerp(PohMint, LiquidViolet, liquidProgress),
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size((7f + (4f * liquidProgress)).dp)
                    .shadow(
                        elevation = (8f * liquidProgress).dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = LiquidBlue.copy(alpha = 0.55f),
                        spotColor = LiquidViolet.copy(alpha = 0.72f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                lerp(
                                    PohTextMuted.copy(alpha = 0.28f),
                                    LiquidViolet,
                                    liquidProgress
                                ),
                                lerp(
                                    PohTextMuted.copy(alpha = 0.28f),
                                    LiquidCyan,
                                    liquidProgress
                                )
                            )
                        )
                    )
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.55f * liquidProgress),
                        shape = CircleShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 1.5.dp)
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.72f * liquidProgress))
                )
            }
        }

        ThemeModeToggleButton(
            buttonSize = 42.dp,
            iconSize = 18.dp,
            tag = "theme_toggle_login_button",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
                .syncedRowReveal(
                    progress = choreography.cardProgress.value,
                    slideDistanceDp = -12f,
                    startScale = 0.92f
                )
        )
    }
}

@Composable
private fun LiquidLoginBackdrop(
    progress: Float,
    drift: Float,
    pulse: Float
) {
    if (progress <= 0.01f) return

    val isDark = PohThemeState.isDark
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val strength = progress * if (isDark) 0.38f else 0.52f
        val driftX = (drift - 0.5f) * width * 0.08f
        val driftY = (pulse - 0.5f) * height * 0.035f

        fun liquidBlob(
            center: Offset,
            radius: Float,
            colors: List<Color>
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = colors,
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        liquidBlob(
            center = Offset(width * 0.88f + driftX, height * 0.08f + driftY),
            radius = width * (0.62f + (0.05f * pulse)),
            colors = listOf(
                LiquidViolet.copy(alpha = 0.46f * strength),
                LiquidBlue.copy(alpha = 0.24f * strength),
                Color.Transparent
            )
        )
        liquidBlob(
            center = Offset(width * 0.04f - driftX, height * 0.88f - driftY),
            radius = width * (0.66f + (0.04f * drift)),
            colors = listOf(
                LiquidCyan.copy(alpha = 0.38f * strength),
                LiquidTeal.copy(alpha = 0.20f * strength),
                Color.Transparent
            )
        )
        liquidBlob(
            center = Offset(width * 0.12f + driftY, height * 0.38f + driftX * 0.35f),
            radius = width * 0.46f,
            colors = listOf(
                LiquidPink.copy(alpha = 0.30f * strength),
                LiquidViolet.copy(alpha = 0.12f * strength),
                Color.Transparent
            )
        )
        liquidBlob(
            center = Offset(width * 0.96f - driftY, height * 0.68f - driftX * 0.3f),
            radius = width * 0.50f,
            colors = listOf(
                LiquidBlue.copy(alpha = 0.32f * strength),
                LiquidCyan.copy(alpha = 0.14f * strength),
                Color.Transparent
            )
        )

        val ringCenters = listOf(
            Offset(width * 0.90f, height * 0.18f),
            Offset(width * 0.08f, height * 0.76f),
            Offset(width * 0.78f, height * 0.92f)
        )
        ringCenters.forEachIndexed { index, center ->
            val baseRadius = width * (0.13f + (index * 0.035f) + (0.018f * pulse))
            repeat(3) { ring ->
                drawCircle(
                    color = when (ring) {
                        0 -> LiquidViolet
                        1 -> LiquidBlue
                        else -> LiquidCyan
                    }.copy(alpha = (0.28f - (ring * 0.07f)) * strength),
                    radius = baseRadius + (ring * width * 0.055f),
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.52f * strength),
                radius = 3.dp.toPx(),
                center = center
            )
        }

        val bubbles = listOf(
            Triple(0.18f, 0.16f, 13f),
            Triple(0.72f, 0.28f, 9f),
            Triple(0.28f, 0.66f, 11f),
            Triple(0.84f, 0.54f, 15f),
            Triple(0.58f, 0.86f, 8f),
            Triple(0.38f, 0.08f, 7f)
        )
        bubbles.forEachIndexed { index, bubble ->
            val bob = if (index % 2 == 0) driftY else -driftY
            val center = Offset(
                x = width * bubble.first + (driftX * if (index % 2 == 0) 0.35f else -0.35f),
                y = height * bubble.second + bob
            )
            val radius = bubble.third.dp.toPx() * (0.9f + (0.18f * pulse))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.46f * strength),
                        LiquidCyan.copy(alpha = 0.16f * strength),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.42f * strength),
                radius = radius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.78f * strength),
                radius = radius * 0.18f,
                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.38f)
            )
        }
    }
}

@Composable
private fun LiquidTransitionWash(
    progress: Float,
    toSuperadmin: Boolean
) {
    if (progress >= 0.999f) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width - 28.dp.toPx(), size.height - 28.dp.toPx())
        val maxRadius = max(size.width, size.height) * 1.28f
        val radius = maxRadius * progress
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val lead = if (toSuperadmin) LiquidViolet else PohMint
        val middle = if (toSuperadmin) LiquidBlue else PohTealAccent
        val tail = if (toSuperadmin) LiquidCyan else LiquidTeal

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    lead.copy(alpha = 0.18f * alpha),
                    middle.copy(alpha = 0.12f * alpha),
                    tail.copy(alpha = 0.08f * alpha),
                    LiquidPink.copy(alpha = 0.035f * alpha),
                    Color.Transparent
                ),
                center = center,
                radius = max(radius, 1f)
            ),
            radius = radius,
            center = center
        )
        listOf(0.68f, 0.84f, 1f).forEachIndexed { index, fraction ->
            drawCircle(
                color = when (index) {
                    0 -> Color.White
                    1 -> tail
                    else -> lead
                }.copy(alpha = (0.58f - (index * 0.13f)) * alpha),
                radius = radius * fraction,
                center = center,
                style = Stroke(width = (2.2f - (index * 0.45f)).dp.toPx())
            )
        }
    }
}

@Composable
private fun LiquidLogoHalo(
    progress: Float,
    drift: Float,
    pulse: Float,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.size((104f + (38f * progress)).dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (progress <= 0.01f) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val glowRadius = size.minDimension * (0.46f + (0.035f * pulse))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidViolet.copy(alpha = 0.34f * progress),
                        LiquidBlue.copy(alpha = 0.22f * progress),
                        LiquidCyan.copy(alpha = 0.14f * progress),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
            listOf(0.39f, 0.455f, 0.495f).forEachIndexed { index, fraction ->
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            LiquidViolet.copy(alpha = (0.62f - index * 0.14f) * progress),
                            LiquidCyan.copy(alpha = (0.58f - index * 0.12f) * progress),
                            LiquidPink.copy(alpha = (0.42f - index * 0.08f) * progress),
                            LiquidViolet.copy(alpha = (0.62f - index * 0.14f) * progress)
                        ),
                        center = center
                    ),
                    radius = size.minDimension * fraction,
                    center = center,
                    style = Stroke(width = (1.6f - index * 0.3f).dp.toPx())
                )
            }
            drawArc(
                color = Color.White.copy(alpha = 0.78f * progress),
                startAngle = -148f + (drift * 24f),
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(center.x - glowRadius, center.y - glowRadius),
                size = Size(glowRadius * 2f, glowRadius * 2f),
                style = Stroke(width = 2.4.dp.toPx())
            )
            repeat(3) { index ->
                val angle = (drift * 6.28318f) + (index * 2.0944f)
                val orbitRadius = size.minDimension * 0.475f
                val orbCenter = Offset(
                    x = center.x + cos(angle) * orbitRadius,
                    y = center.y + sin(angle) * orbitRadius
                )
                val orbRadius = (4.5f + index).dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f * progress),
                            when (index) {
                                0 -> LiquidViolet
                                1 -> LiquidCyan
                                else -> LiquidPink
                            }.copy(alpha = 0.78f * progress),
                            Color.Transparent
                        ),
                        center = orbCenter,
                        radius = orbRadius * 2.2f
                    ),
                    radius = orbRadius * 2.2f,
                    center = orbCenter
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-8).dp, y = 12.dp)
                .alpha(progress)
                .scale(0.68f + (0.32f * progress))
                .rotate(-10f + (8f * drift))
                .size(34.dp)
                .shadow(
                    elevation = (10f * progress).dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = LiquidBlue.copy(alpha = 0.45f),
                    spotColor = LiquidViolet.copy(alpha = 0.62f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(LiquidViolet, LiquidBlue, LiquidCyan)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.62f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PohIcons.Sparkles,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 8.dp, y = (-10).dp)
                .alpha(progress)
                .scale(0.68f + (0.32f * progress))
                .rotate(9f - (7f * pulse))
                .size(32.dp)
                .shadow(
                    elevation = (9f * progress).dp,
                    shape = RoundedCornerShape(12.dp),
                    clip = false,
                    ambientColor = LiquidCyan.copy(alpha = 0.42f),
                    spotColor = LiquidTeal.copy(alpha = 0.58f)
                )
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(LiquidCyan, LiquidTeal, LiquidBlue)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.62f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PohIcons.ShieldCheck,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        Box(modifier = Modifier.scale(1f + (0.035f * progress))) {
            content()
        }
    }
}

@Composable
private fun LiquidModeBadge(superMode: Boolean) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .shadow(
                elevation = if (superMode) 12.dp else 0.dp,
                shape = shape,
                clip = false,
                ambientColor = LiquidBlue.copy(alpha = 0.42f),
                spotColor = LiquidViolet.copy(alpha = 0.62f)
            )
            .clip(shape)
            .background(
                if (superMode) {
                    Brush.linearGradient(
                        colors = listOf(LiquidViolet, LiquidBlue, LiquidCyan)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(PohGlassFillLight, PohGlassFillLight)
                    )
                }
            )
            .border(
                width = 1.dp,
                color = if (superMode) Color.White.copy(alpha = 0.66f) else PohMint.copy(alpha = 0.45f),
                shape = shape
            )
            .testTag("login_step3_ready_badge")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(13.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (superMode) 0.42f else 0.10f),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (superMode) PohIcons.ShieldCheck else PohIcons.Sparkles,
                contentDescription = null,
                tint = if (superMode) Color.White else PohMint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (superMode) "MODE SUPERADMIN" else "POH Agent Siap Aktif",
                style = MaterialTheme.typography.labelSmall,
                color = if (superMode) Color.White else PohMint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LiquidSecurityStrip(
    progress: Float,
    drift: Float
) {
    val shape = RoundedCornerShape(27.dp)
    val isDark = PohThemeState.isDark
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = (14f * progress).dp,
                shape = shape,
                clip = false,
                ambientColor = LiquidBlue.copy(alpha = 0.34f),
                spotColor = LiquidViolet.copy(alpha = 0.48f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        LiquidViolet.copy(alpha = if (isDark) 0.30f else 0.20f),
                        LiquidBlue.copy(alpha = if (isDark) 0.24f else 0.16f),
                        LiquidCyan.copy(alpha = if (isDark) 0.20f else 0.18f),
                        LiquidPink.copy(alpha = if (isDark) 0.14f else 0.16f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        LiquidCyan.copy(alpha = 0.46f),
                        LiquidViolet.copy(alpha = 0.52f),
                        Color.White.copy(alpha = 0.28f)
                    )
                ),
                shape = shape
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f * progress),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.12f * progress)
                        ),
                        start = Offset(size.width * (drift - 0.25f), 0f),
                        end = Offset(size.width * (drift + 0.45f), size.height)
                    ),
                    cornerRadius = CornerRadius(27.dp.toPx(), 27.dp.toPx())
                )
            }
            .padding(13.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(
                        elevation = 9.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = LiquidBlue.copy(alpha = 0.42f),
                        spotColor = LiquidViolet.copy(alpha = 0.60f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LiquidViolet, LiquidBlue, LiquidCyan)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.66f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PohIcons.ShieldCheck,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Akses terbatas",
                    style = MaterialTheme.typography.titleSmall,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Role SUPERADMIN diverifikasi server",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = if (isDark) 0.16f else 0.58f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.52f),
                        RoundedCornerShape(999.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "LIQUID",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) Color.White else LiquidViolet,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidSecurityChip(
                text = "Cookie terenkripsi",
                icon = PohIcons.Lock,
                modifier = Modifier.weight(1f)
            )
            LiquidSecurityChip(
                text = "Sesi 7 hari",
                icon = PohIcons.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LiquidSecurityChip(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val isDark = PohThemeState.isDark
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = if (isDark) 0.13f else 0.52f))
            .border(
                1.dp,
                Color.White.copy(alpha = if (isDark) 0.28f else 0.72f),
                RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDark) LiquidCyan else LiquidViolet,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = PohTextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun LiquidFieldIcon(
    icon: ImageVector,
    progress: Float,
    accent: Color,
    compact: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(if (compact) 34.dp else 36.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.12f + (0.30f * progress)),
                        LiquidCyan.copy(alpha = 0.08f + (0.24f * progress))
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.16f + (0.42f * progress)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(17.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 7.dp, y = 5.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.58f * progress))
        )
    }
}

@Composable
private fun LiquidSubmitButton(
    superMode: Boolean,
    progress: Float,
    drift: Float,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape((18f + (18f * progress)).dp)
    val interactionSource = remember { MutableInteractionSource() }
    val canClick = enabled && !isLoading
    val gradientColors = listOf(
        lerp(PohTealAccent, LiquidViolet, progress),
        lerp(PohMint, LiquidBlue, progress),
        lerp(PohTealAccent, LiquidCyan, progress)
    ).map { color -> if (canClick) color else color.copy(alpha = 0.38f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((52f + (7f * progress)).dp)
            .shadow(
                elevation = if (canClick) (8f + (17f * progress)).dp else 0.dp,
                shape = shape,
                clip = false,
                ambientColor = LiquidBlue.copy(alpha = 0.42f),
                spotColor = LiquidViolet.copy(alpha = 0.64f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(drift * -160f, 0f),
                    end = Offset(620f + (drift * 160f), 180f)
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.20f + (0.48f * progress)),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = canClick,
                onClick = onClick
            )
            .testTag("login_submit_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(24.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f + (0.30f * progress)),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(37.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f + (0.10f * progress)))
                    .border(1.dp, Color.White.copy(alpha = 0.46f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(21.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (superMode) PohIcons.ShieldCheck else PohIcons.Store,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            AnimatedContent(
                targetState = superMode,
                transitionSpec = {
                    (
                        fadeIn(tween(420, delayMillis = 140)) +
                            slideInVertically(tween(520, easing = FastOutSlowInEasing)) { it / 2 }
                        ) togetherWith (
                        fadeOut(tween(200)) +
                            slideOutVertically(tween(360, easing = FastOutSlowInEasing)) { -it / 2 }
                        ) using SizeTransform(clip = false)
                },
                label = "liquid_submit_text_swap"
            ) { mode ->
                Text(
                    text = when {
                        isLoading && mode -> "Memverifikasi superadmin…"
                        isLoading -> "Memverifikasi…"
                        mode -> "Masuk ke Superadmin"
                        else -> "Masuk ke Admin Toko"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (canClick || isLoading) Color.White else PohTextMuted,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = PohIcons.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = if (canClick) 0.92f else 0.38f),
                modifier = Modifier
                    .size(19.dp)
                    .offset(x = (3f * progress * drift).dp)
            )
        }
    }
}

private fun liquidLensEnvelope(progress: Float): Float {
    val clamped = progress.coerceIn(0f, 1f)
    return (4f * clamped * (1f - clamped)).coerceIn(0f, 1f)
}

private fun liquidLensCenter(
    progress: Float,
    toSuperadmin: Boolean,
    width: Float,
    height: Float
): Offset {
    val t = progress.coerceIn(0f, 1f)
    val dot = Offset(width * 1.04f, height * 1.02f)
    val control = Offset(width * 0.78f, height * 0.58f)
    val logo = Offset(width * 0.50f, height * 0.20f)
    val start = if (toSuperadmin) dot else logo
    val end = if (toSuperadmin) logo else dot
    val inverse = 1f - t
    return Offset(
        x = (inverse * inverse * start.x) +
            (2f * inverse * t * control.x) +
            (t * t * end.x),
        y = (inverse * inverse * start.y) +
            (2f * inverse * t * control.y) +
            (t * t * end.y)
    )
}

private fun liquidLensRadius(
    progress: Float,
    density: Float
): Offset {
    val envelope = liquidLensEnvelope(progress)
    return Offset(
        x = (58f + (142f * envelope)) * density,
        y = (40f + (58f * envelope)) * density
    )
}

@Composable
private fun LiquidLensOverlay(
    progress: Float,
    toSuperadmin: Boolean,
    modifier: Modifier = Modifier
) {
    if (progress <= 0.001f || progress >= 0.999f) return

    Canvas(modifier = modifier) {
        val center = liquidLensCenter(
            progress = progress,
            toSuperadmin = toSuperadmin,
            width = size.width,
            height = size.height
        )
        val radius = liquidLensRadius(progress = progress, density = density)
        val envelope = liquidLensEnvelope(progress)
        val alpha = (0.18f + (0.82f * envelope)).coerceIn(0f, 1f)
        val topLeft = Offset(center.x - radius.x, center.y - radius.y)
        val lensSize = Size(radius.x * 2f, radius.y * 2f)
        val corner = CornerRadius(radius.y, radius.y)

        drawRoundRect(
            color = Color.Black.copy(alpha = 0.22f * alpha),
            topLeft = Offset(topLeft.x, topLeft.y + 10.dp.toPx()),
            size = lensSize,
            cornerRadius = corner
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.13f * alpha),
                    LiquidBlue.copy(alpha = 0.05f * alpha),
                    Color.Black.copy(alpha = 0.10f * alpha)
                ),
                startY = topLeft.y,
                endY = topLeft.y + lensSize.height
            ),
            topLeft = topLeft,
            size = lensSize,
            cornerRadius = corner
        )

        drawRoundRect(
            color = LiquidPink.copy(alpha = 0.54f * alpha),
            topLeft = Offset(topLeft.x - 2.2.dp.toPx(), topLeft.y),
            size = lensSize,
            cornerRadius = corner,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF30D158).copy(alpha = 0.46f * alpha),
            topLeft = Offset(topLeft.x + 1.4.dp.toPx(), topLeft.y - 1.2.dp.toPx()),
            size = lensSize,
            cornerRadius = corner,
            style = Stroke(width = 1.3.dp.toPx())
        )
        drawRoundRect(
            color = LiquidCyan.copy(alpha = 0.62f * alpha),
            topLeft = Offset(topLeft.x + 2.4.dp.toPx(), topLeft.y + 1.2.dp.toPx()),
            size = lensSize,
            cornerRadius = corner,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.78f * alpha),
            topLeft = topLeft,
            size = lensSize,
            cornerRadius = corner,
            style = Stroke(width = 1.4.dp.toPx())
        )

        drawArc(
            color = Color.White.copy(alpha = 0.88f * alpha),
            startAngle = 198f,
            sweepAngle = 104f,
            useCenter = false,
            topLeft = Offset(topLeft.x + 5.dp.toPx(), topLeft.y + 4.dp.toPx()),
            size = Size(lensSize.width - 10.dp.toPx(), lensSize.height - 8.dp.toPx()),
            style = Stroke(width = 2.2.dp.toPx())
        )
        drawArc(
            color = LiquidCyan.copy(alpha = 0.72f * alpha),
            startAngle = 24f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = Offset(topLeft.x + 6.dp.toPx(), topLeft.y + 5.dp.toPx()),
            size = Size(lensSize.width - 12.dp.toPx(), lensSize.height - 10.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.58f * alpha),
                    Color.Transparent
                ),
                center = Offset(
                    center.x - radius.x * 0.42f,
                    center.y - radius.y * 0.48f
                ),
                radius = radius.x * 0.42f
            ),
            topLeft = Offset(
                center.x - radius.x * 0.78f,
                center.y - radius.y * 0.78f
            ),
            size = Size(radius.x * 0.72f, radius.y * 0.52f)
        )
    }
}
