package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SplashStepSvgScene
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohMintSoft
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.pressScaleFeedback
import kotlinx.coroutines.launch

/**
 * Synchronous SharedPreferences helper for tracking whether the admin has completed the 3-step splash intro.
 * Avoids any async DataStore startup wait or blank/spinning initial frame.
 */
object OnboardingPreferences {
    private const val PREFS_NAME = "poh_onboarding_prefs_v2"
    private const val KEY_HAS_SEEN_SPLASH = "has_seen_poh_agent_splash_v1"

    fun hasSeenSplash(context: Context): Boolean = runCatching {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HAS_SEEN_SPLASH, false)
    }.getOrDefault(false)

    fun markSplashCompleted(context: Context) {
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_HAS_SEEN_SPLASH, true)
                .apply()
        }
    }
}

private data class SplashHighlight(
    val icon: ImageVector,
    val label: String
)

private data class SplashStepData(
    val stepNumber: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val badgeIcon: ImageVector,
    val badgeText: String,
    val imageDescription: String,
    val highlights: List<SplashHighlight>
)

private val pohAgentSplashSteps = listOf(
    SplashStepData(
        stepNumber = "01",
        eyebrow = "POH AGENT • AI CUSTOMER SERVICE",
        title = "Asisten AI 24/7 Siap Layani Pelanggan",
        description = "POH Agent menjawab pertanyaan produk, stok, harga, hingga status pesanan pelanggan secara instan dan ramah tanpa henti.",
        badgeIcon = PohIcons.Bot,
        badgeText = "POH Agent • Aktif 24/7",
        imageDescription = "Ilustrasi vektor animasi layanan POH Agent AI Customer Service dengan gelembung obrolan otomatis",
        highlights = listOf(
            SplashHighlight(PohIcons.Sparkles, "Respon Instan"),
            SplashHighlight(PohIcons.Chat, "FAQ Pintar"),
            SplashHighlight(PohIcons.Clock, "Siaga 24 Jam")
        )
    ),
    SplashStepData(
        stepNumber = "02",
        eyebrow = "VALIDASI PEMBAYARAN CERDAS",
        title = "Verifikasi Bukti Bayar Lebih Cepat & Akurat",
        description = "AI memeriksa nominal, tanggal transfer, dan penerima secara otomatis sehingga admin cukup satu ketuk untuk menyetujui pesanan.",
        badgeIcon = PohIcons.ShieldCheck,
        badgeText = "AI Verifikasi • Deteksi Otomatis",
        imageDescription = "Ilustrasi vektor animasi pemindaian bukti transfer otomatis oleh AI POH Agent",
        highlights = listOf(
            SplashHighlight(PohIcons.Card, "Cek Nominal"),
            SplashHighlight(PohIcons.CheckCircle, "Badge AI"),
            SplashHighlight(PohIcons.Receipt, "Status Real-time")
        )
    ),
    SplashStepData(
        stepNumber = "03",
        eyebrow = "KENDALI PENUH ADMIN TOKO",
        title = "Pantau Omzet, Produk & FAQ Dalam Satu Layar",
        description = "Atur katalog, jam buka, radius antar, hingga ubah saran pertanyaan dari POH Agent menjadi FAQ resmi toko Anda.",
        badgeIcon = PohIcons.Store,
        badgeText = "POH Order • Sinkronisasi Live",
        imageDescription = "Ilustrasi vektor animasi pusat kendali toko POH Order dengan grafik omzet dan notifikasi",
        highlights = listOf(
            SplashHighlight(PohIcons.Chart, "Grafik Omzet"),
            SplashHighlight(PohIcons.Bell, "Notif Instan"),
            SplashHighlight(PohIcons.Bot, "Saran FAQ AI")
        )
    )
)

/**
 * 3-Step Splash & Onboarding screen introducing POH Agent — AI Customer Service.
 * Styled in POH Order Modern Dark Glass (#0B1210, #0D9488, #14B8A6, #5EEAD4).
 */
@Composable
fun SplashOnboardingScreen(
    onFinished: (completedStep3: Boolean) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { pohAgentSplashSteps.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pohAgentSplashSteps.lastIndex

    BackHandler(enabled = currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(
                page = currentPage - 1,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "splash_aura")
    val auraAlpha by pulseTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: Brand + Step Counter + Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = PohGlassFill,
                border = BorderStroke(1.dp, PohBorderGlass)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PohMint)
                    )
                    Text(
                        text = "POH AGENT",
                        style = MaterialTheme.typography.labelMedium,
                        color = PohTextPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "${pohAgentSplashSteps[currentPage].stepNumber} / 0${pohAgentSplashSteps.size}",
                        style = MonoMetricSmall,
                        color = PohMint
                    )
                }
            }

            AnimatedVisibility(
                visible = !isLastPage,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(160))
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onFinished(false) }
                        .padding(horizontal = 14.dp)
                        .testTag("splash_skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Lewati",
                        style = MaterialTheme.typography.labelLarge,
                        color = PohTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main 3-Step Swipeable Content
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 880.dp)
                .testTag("splash_pager")
        ) { pageIndex ->
            val step = pohAgentSplashSteps[pageIndex]
            SplashStepPage(
                stepIndex = pageIndex,
                isActivePage = pageIndex == currentPage,
                step = step,
                auraAlpha = auraAlpha
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Controls: Animated Step Indicators + Back/Next/Start CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Animated Pill Indicators (comfortable vertical tap target)
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pohAgentSplashSteps.forEachIndexed { index, _ ->
                    val selected = index == currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 32.dp else 9.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "indicator_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                            .padding(horizontal = 4.dp)
                            .testTag("splash_dot_${index + 1}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(9.dp)
                                .width(dotWidth)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(listOf(PohTealAccent, PohMint))
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(
                                                PohTextMuted.copy(alpha = 0.45f),
                                                PohTextMuted.copy(alpha = 0.45f)
                                            )
                                        )
                                    }
                                )
                        )
                    }
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(visible = currentPage > 0) {
                    val backInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(currentPage - 1)
                            }
                        },
                        interactionSource = backInteraction,
                        shape = RoundedCornerShape(16.dp),
                        color = PohGlassFill,
                        border = BorderStroke(1.dp, PohBorderGlass),
                        modifier = Modifier
                            .size(52.dp)
                            .pressScaleFeedback(backInteraction)
                            .testTag("splash_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PohIcons.ArrowBack,
                                contentDescription = "Langkah sebelumnya",
                                tint = PohMint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                GlassPrimaryButton(
                    text = if (isLastPage) "Mulai Sekarang" else "Lanjut",
                    icon = if (isLastPage) PohIcons.Check else PohIcons.ChevronRight,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    tag = if (isLastPage) "splash_start_button" else "splash_next_button",
                    onClick = {
                        if (isLastPage) {
                            onFinished(true)
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = currentPage + 1,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SplashStepPage(
    stepIndex: Int,
    isActivePage: Boolean,
    step: SplashStepData,
    auraAlpha: Float
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SplashVisualArtworkCard(
                    stepIndex = stepIndex,
                    isActivePage = isActivePage,
                    step = step,
                    auraAlpha = auraAlpha,
                    modifier = Modifier.weight(1f)
                )
                SplashStepCopySection(
                    step = step,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SplashVisualArtworkCard(
                    stepIndex = stepIndex,
                    isActivePage = isActivePage,
                    step = step,
                    auraAlpha = auraAlpha,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(22.dp))
                SplashStepCopySection(
                    step = step,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SplashVisualArtworkCard(
    stepIndex: Int,
    isActivePage: Boolean,
    step: SplashStepData,
    auraAlpha: Float,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .drawBehind {
                if (size.width <= 0f || size.height <= 0f) return@drawBehind
                val glowRadius = (size.maxDimension * 0.68f).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohTealAccent.copy(alpha = auraAlpha),
                            PohTealPrimary.copy(alpha = auraAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(size.width * 0.5f, size.height * 0.48f)
                )
            }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = cardShape,
            color = PohGlassFill,
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.linearGradient(
                    listOf(
                        PohMint.copy(alpha = 0.60f),
                        PohTealAccent.copy(alpha = 0.25f),
                        PohBorderSubtle
                    )
                )
            ),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .semantics { contentDescription = step.imageDescription }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                SplashStepSvgScene(
                    stepIndex = stepIndex,
                    isActivePage = isActivePage,
                    modifier = Modifier.fillMaxSize()
                )

                // Soft bottom vignette for seamless Glass blending
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    1.0f to PohCharcoalBg.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                // Floating Glass Service Pill Badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PohGlassFill,
                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = step.badgeIcon,
                            contentDescription = null,
                            tint = PohMint,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = step.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = PohMintSoft,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashStepCopySection(
    step: SplashStepData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = step.eyebrow,
            style = MaterialTheme.typography.labelMedium,
            color = PohMint,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Text(
            text = step.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 25.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = PohTextPrimary
        )

        Text(
            text = step.description,
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = 22.sp
            ),
            color = PohTextSecondary
        )

        Spacer(modifier = Modifier.height(2.dp))

        // 3 Frosted Glass Capability Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            step.highlights.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PohGlassFillLight,
                    border = BorderStroke(1.dp, PohBorderGlass),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = PohMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = PohTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
