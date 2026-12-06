package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.SuperadminInvoice
import com.example.data.model.SuperadminLead
import com.example.data.model.SuperadminTab
import com.example.data.model.SuperadminTenant
import com.example.data.model.formatIsoDateOnlyWib
import com.example.data.model.formatIsoToWib
import com.example.data.model.resolvePohImageUrl
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassOverlayLoadingBar
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassPullToRefresh
import com.example.ui.theme.GlassSearchBar
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.PohAlertTone
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohGlassNavFill
import com.example.ui.theme.PohGlassDialog
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohInputBgUnfocused
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohWarning
import com.example.ui.theme.StatusPill
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.liquidBubbleSurface
import com.example.ui.theme.liquidEntrance
import com.example.viewmodel.PohAdminUiState

private data class SuperadminConfirmAction(
    val title: String,
    val message: String,
    val confirmText: String,
    val danger: Boolean = false,
    val action: () -> Unit
)

@Composable
fun SuperadminScreen(
    state: PohAdminUiState,
    onSelectTab: (SuperadminTab) -> Unit,
    onRefresh: (String?) -> Unit,
    onUpdateTenant: (SuperadminTenant, String?, String?, String?) -> Unit,
    onUpdateInvoice: (SuperadminInvoice, String) -> Unit,
    onRecheckInvoice: (SuperadminInvoice) -> Unit,
    onMarkNotificationRead: (String?) -> Unit,
    onUpdateLead: (SuperadminLead, String) -> Unit,
    onDeleteLead: (SuperadminLead) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onClearPasswordError: () -> Unit,
    onLogout: () -> Unit
) {
    var confirmAction by remember { mutableStateOf<SuperadminConfirmAction?>(null) }
    val busy = state.isSuperadminLoading || state.isMutating

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        SuperadminHeader(
            state = state,
            busy = busy,
            onRefresh = { onRefresh(null) }
        )
        GlassOverlayLoadingBar(visible = busy)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
            ) {
                GlassPullToRefresh(
                    isRefreshing = state.isSuperadminLoading,
                    onRefresh = { onRefresh(null) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = state.superadminTab,
                        transitionSpec = {
                            val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                            (fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(520, easing = FastOutSlowInEasing)) {
                                    direction * it / 5
                                } +
                                slideInVertically(tween(520, easing = FastOutSlowInEasing)) { it / 28 } +
                                scaleIn(
                                    initialScale = 0.94f,
                                    animationSpec = spring(
                                        dampingRatio = 0.64f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )) togetherWith
                                (fadeOut(tween(240)) +
                                    slideOutHorizontally(tween(360, easing = FastOutSlowInEasing)) {
                                        -direction * it / 7
                                    } +
                                    slideOutVertically(tween(360)) { -it / 36 } +
                                    scaleOut(targetScale = 0.97f, animationSpec = tween(320))) using
                                SizeTransform(clip = false)
                        },
                        label = "liquid_superadmin_tab_transition",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            SuperadminTab.RINGKASAN -> SuperadminSummaryTab(
                                state = state,
                                onSelectTab = onSelectTab
                            )
                            SuperadminTab.KLIEN -> SuperadminClientsTab(
                                state = state,
                                busy = busy,
                                onConfirm = { confirmAction = it },
                                onUpdateTenant = onUpdateTenant
                            )
                            SuperadminTab.TAGIHAN -> SuperadminInvoicesTab(
                                state = state,
                                busy = busy,
                                onSelectPeriod = { onRefresh(it) },
                                onConfirm = { confirmAction = it },
                                onUpdateInvoice = onUpdateInvoice,
                                onRecheckInvoice = onRecheckInvoice
                            )
                            SuperadminTab.LEADS -> SuperadminLeadsTab(
                                state = state,
                                busy = busy,
                                onConfirm = { confirmAction = it },
                                onUpdateLead = onUpdateLead,
                                onDeleteLead = onDeleteLead
                            )
                            SuperadminTab.LAINNYA -> SuperadminMoreTab(
                                state = state,
                                busy = busy,
                                onConfirm = { confirmAction = it },
                                onMarkNotificationRead = onMarkNotificationRead,
                                onUpdateProfile = onUpdateProfile,
                                onChangePassword = onChangePassword,
                                onClearPasswordError = onClearPasswordError,
                                onLogout = onLogout
                            )
                        }
                    }
                }
            }
        }

        SuperadminBottomNav(
            state = state,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }

    confirmAction?.let { pending ->
        PohGlassDialog(
            onDismissRequest = { confirmAction = null },
            title = pending.title,
            subtitle = "Konfirmasi aksi superadmin",
            tone = if (pending.danger) PohAlertTone.DANGER else PohAlertTone.BRAND,
            icon = if (pending.danger) PohIcons.Alert else PohIcons.ShieldCheck,
            tag = "superadmin_confirm_dialog",
            confirmButton = {
                GlassPrimaryButton(
                    text = pending.confirmText,
                    icon = PohIcons.Check,
                    containerColor = if (pending.danger) PohDanger else PohTealPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        confirmAction = null
                        pending.action()
                    }
                )
            }
        ) {
            Text(
                text = pending.message,
                style = MaterialTheme.typography.bodySmall,
                color = PohTextSecondary
            )
        }
    }
}

@Composable
private fun SuperadminHeader(
    state: PohAdminUiState,
    busy: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .liquidEntrance()
            .shadow(
                elevation = 18.dp,
                shape = RoundedCornerShape(50),
                ambientColor = PohTealAccent.copy(alpha = 0.46f),
                spotColor = PohTealAccent.copy(alpha = 0.56f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    listOf(
                        PohGlassFillLight,
                        PohGlassNavFill,
                        PohTealPrimary.copy(alpha = 0.18f)
                    )
                )
            )
            .liquidBubbleSurface(50.dp)
            .border(1.25.dp, PohBorderGlass, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassIconBadge(
            icon = PohIcons.ShieldCheck,
            tint = PohMint,
            bgColor = PohTealPrimary.copy(alpha = 0.24f),
            size = 46.dp,
            iconSize = 23.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "POH Superadmin",
                style = MaterialTheme.typography.headlineSmall,
                color = PohTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = state.superadminProfile.name.ifBlank { "Mode native" } +
                    if (state.superadminProfile.email.isNotBlank()) {
                        " • ${state.superadminProfile.email}"
                    } else {
                        ""
                    },
                style = MaterialTheme.typography.bodySmall,
                color = PohTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            onClick = onRefresh,
            enabled = !busy,
            shape = CircleShape,
            color = PohGlassFill,
            border = BorderStroke(1.dp, PohBorderGlass),
            modifier = Modifier
                .size(42.dp)
                .liquidBubbleSurface(21.dp)
                .testTag("superadmin_refresh_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (busy) {
                    CircularProgressIndicator(
                        color = PohMint,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = PohIcons.Refresh,
                        contentDescription = "Muat ulang",
                        tint = PohMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        ThemeModeToggleButton(
            buttonSize = 42.dp,
            iconSize = 18.dp,
            tag = "theme_toggle_superadmin_button"
        )
    }
}

@Composable
private fun SuperadminBottomNav(
    state: PohAdminUiState,
    onSelectTab: (SuperadminTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = PohGlassNavFill,
        shadowElevation = 22.dp,
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.72f),
                    PohMint.copy(alpha = 0.58f),
                    PohTealAccent.copy(alpha = 0.34f),
                    PohBorderSubtle
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .liquidEntrance()
            .liquidBubbleSurface(50.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val segmentWidth = maxWidth / SuperadminTab.entries.size
            val lensOffset by animateDpAsState(
                targetValue = segmentWidth * state.superadminTab.ordinal,
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquid_superadmin_nav_lens_offset"
            )
            val lensScale = remember { Animatable(1f) }
            LaunchedEffect(state.superadminTab) {
                lensScale.snapTo(0.90f)
                lensScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.48f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = lensOffset, y = (-5).dp)
                    .width(segmentWidth)
                    .height(64.dp)
                    .graphicsLayer {
                        scaleX = lensScale.value
                        scaleY = 1.05f
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = PohTealAccent.copy(alpha = 0.58f),
                        spotColor = PohTealAccent.copy(alpha = 0.68f)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.30f),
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
                                Color.White.copy(alpha = 0.88f),
                                PohMint.copy(alpha = 0.72f),
                                Color(0xFFFF6482).copy(alpha = 0.30f),
                                PohTealAccent.copy(alpha = 0.64f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SuperadminTab.entries.forEach { tab ->
                    val selected = tab == state.superadminTab
                    val badgeCount = when (tab) {
                        SuperadminTab.LEADS -> state.superadminLeads.count { it.status == "BARU" }
                        SuperadminTab.LAINNYA -> state.superadminUnreadNotifications
                        else -> 0
                    }
                    val tint by animateColorAsState(
                        targetValue = if (selected) Color.White else PohTextMuted,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        label = "liquid_superadmin_nav_tint"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.10f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.52f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "liquid_superadmin_nav_item_scale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectTab(tab) }
                            .testTag("superadmin_nav_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(itemScale)
                        ) {
                            Box {
                                Icon(
                                    imageVector = superadminTabIcon(tab),
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = badgeCount > 0,
                                    enter = fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.4f,
                                        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                                    ),
                                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.4f, animationSpec = tween(160)),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(PohDanger)
                                            .border(1.5.dp, PohCharcoalBg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (badgeCount > 9) "9+" else "$badgeCount",
                                            fontSize = 9.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun superadminTabIcon(tab: SuperadminTab): ImageVector = when (tab) {
    SuperadminTab.RINGKASAN -> PohIcons.Home
    SuperadminTab.KLIEN -> PohIcons.Store
    SuperadminTab.TAGIHAN -> PohIcons.Receipt
    SuperadminTab.LEADS -> PohIcons.Chat
    SuperadminTab.LAINNYA -> PohIcons.Grid
}

@Composable
private fun SuperadminSummaryTab(
    state: PohAdminUiState,
    onSelectTab: (SuperadminTab) -> Unit
) {
    val stats = state.superadminStats
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                highlightBorder = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Pendapatan berulang bulanan",
                    style = MaterialTheme.typography.labelLarge,
                    color = PohTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(stats.mrr),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PohMint,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Periode ${periodLabel(stats.period)} • " +
                        "${stats.activeTenants} toko aktif dari ${stats.totalTenants} klien",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SuperadminMetricCard(
                    title = "Terkumpul",
                    value = formatRupiah(stats.invoices.collected),
                    subtitle = "dari ${formatRupiah(stats.invoices.total)}",
                    icon = PohIcons.Money,
                    modifier = Modifier.weight(1f)
                )
                SuperadminMetricCard(
                    title = "Belum terkumpul",
                    value = formatRupiah(stats.invoices.outstanding),
                    subtitle = "${stats.invoices.unpaid} tagihan belum lunas",
                    icon = PohIcons.Receipt,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SuperadminMetricCard(
                    title = "Pesanan bulan ini",
                    value = "${stats.monthOrders}",
                    subtitle = formatRupiah(stats.monthOmzet),
                    icon = PohIcons.Bag,
                    modifier = Modifier.weight(1f)
                )
                SuperadminMetricCard(
                    title = "Klien baru",
                    value = "${stats.newTenantsThisMonth}",
                    subtitle = "${stats.suspendedTenants} ditangguhkan",
                    icon = PohIcons.Store,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SuperadminMetricCard(
                    title = "Total pesanan",
                    value = "${stats.totalOrders}",
                    subtitle = formatRupiah(stats.totalOmzet),
                    icon = PohIcons.Chart,
                    modifier = Modifier.weight(1f)
                )
                SuperadminMetricCard(
                    title = "Pengguna",
                    value = "${stats.totalUsers}",
                    subtitle = "akun terdaftar",
                    icon = PohIcons.User,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (stats.daily.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Pesanan 14 hari terakhir",
                        style = MaterialTheme.typography.titleMedium,
                        color = PohTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    val maxCount = stats.daily.maxOf { it.count }.coerceAtLeast(1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.daily.forEach { day ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = "${day.count}",
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    color = PohTextMuted,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height((12 + (52f * day.count / maxCount)).dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                        .background(PohMint.copy(alpha = 0.82f))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = day.date.takeLast(2),
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    color = PohTextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Perlu perhatian",
                style = MaterialTheme.typography.titleMedium,
                color = PohTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SuperadminAttentionCard(
                    title = "${stats.invoices.pendingVerif} bukti menunggu verifikasi",
                    subtitle = "Periksa bukti pembayaran tagihan klien",
                    icon = PohIcons.CheckCircle,
                    color = PohWarning,
                    onClick = { onSelectTab(SuperadminTab.TAGIHAN) }
                )
                SuperadminAttentionCard(
                    title = "${stats.invoices.overdue} tagihan lewat jatuh tempo",
                    subtitle = "Pantau tunggakan periode berjalan",
                    icon = PohIcons.Alert,
                    color = PohDanger,
                    onClick = { onSelectTab(SuperadminTab.TAGIHAN) }
                )
                SuperadminAttentionCard(
                    title = "${stats.leads["BARU"] ?: 0} lead baru",
                    subtitle = "Hubungi calon klien dari intake AI",
                    icon = PohIcons.Chat,
                    color = PohMint,
                    onClick = { onSelectTab(SuperadminTab.LEADS) }
                )
                SuperadminAttentionCard(
                    title = "${stats.suspendedTenants} toko ditangguhkan",
                    subtitle = "Tinjau status dan tagihan klien",
                    icon = PohIcons.Store,
                    color = PohTealAccent,
                    onClick = { onSelectTab(SuperadminTab.KLIEN) }
                )
            }
        }
    }
}

@Composable
private fun SuperadminMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        GlassIconBadge(
            icon = icon,
            tint = PohMint,
            bgColor = PohTealPrimary.copy(alpha = 0.20f),
            size = 38.dp,
            iconSize = 19.dp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = PohTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = PohTextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = PohTextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SuperadminAttentionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = icon,
                tint = color,
                bgColor = color.copy(alpha = 0.16f),
                size = 42.dp,
                iconSize = 20.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
            Icon(
                imageVector = PohIcons.ChevronRight,
                contentDescription = null,
                tint = PohTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SuperadminClientsTab(
    state: PohAdminUiState,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateTenant: (SuperadminTenant, String?, String?, String?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("SEMUA") }
    val filters = listOf("SEMUA", "ACTIVE", "TRIAL", "SUSPENDED", "TUTUP")
    val tenants = state.superadminTenants.filter { tenant ->
        val matchesStatus = statusFilter == "SEMUA" || tenant.status == statusFilter
        val q = query.trim().lowercase()
        val matchesQuery = q.isBlank() ||
            tenant.name.lowercase().contains(q) ||
            tenant.slug.lowercase().contains(q) ||
            tenant.industry.lowercase().contains(q)
        matchesStatus && matchesQuery
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari nama, slug, atau industri",
                    tag = "superadmin_client_search"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        SuperadminFilterChip(
                            label = tenantStatusLabel(filter),
                            selected = statusFilter == filter,
                            onClick = { statusFilter = filter }
                        )
                    }
                }
                Text(
                    text = "${tenants.size} klien ditampilkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }

        if (tenants.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Store,
                    title = "Tidak ada klien",
                    subtitle = "Coba ubah pencarian atau filter status."
                )
            }
        }

        items(tenants, key = { it.id }) { tenant ->
            SuperadminTenantCard(
                tenant = tenant,
                busy = busy,
                onConfirm = onConfirm,
                onUpdateTenant = onUpdateTenant
            )
        }
    }
}

@Composable
private fun SuperadminTenantCard(
    tenant: SuperadminTenant,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateTenant: (SuperadminTenant, String?, String?, String?) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = PohIcons.Store,
                tint = PohMint,
                bgColor = PohTealPrimary.copy(alpha = 0.20f),
                size = 44.dp,
                iconSize = 21.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tenant.name.ifBlank { tenant.slug },
                    style = MaterialTheme.typography.titleMedium,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tenant.slug} • ${tenant.industry.ifBlank { "-" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = tenantStatusLabel(tenant.status),
                color = tenantStatusColor(tenant.status)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(text = "Paket ${tenant.packageName}", color = PohMint)
            if (tenant.billingSuspended) {
                StatusPill(text = "Suspend tagihan", color = PohDanger)
            }
            tenant.invStatus?.let { invoiceStatus ->
                StatusPill(
                    text = invoiceStatusLabel(invoiceStatus),
                    color = invoiceStatusColor(invoiceStatus)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SuperadminInfoRow("Pesanan", "${tenant.orderCount}")
        SuperadminInfoRow("Omzet", formatRupiah(tenant.omzet))
        tenant.invAmount?.let { amount ->
            SuperadminInfoRow("Tagihan berjalan", formatRupiah(amount))
        }
        tenant.invDueDate?.let { dueDate ->
            SuperadminInfoRow("Jatuh tempo", formatIsoDateOnlyWib(dueDate))
        }
        tenant.trialEndsAt?.let { trialEndsAt ->
            SuperadminInfoRow("Trial berakhir", formatIsoToWib(trialEndsAt))
        }
        tenant.phone?.takeIf { it.isNotBlank() }?.let { phone ->
            SuperadminInfoRow("Telepon", phone)
        }
        tenant.address?.takeIf { it.isNotBlank() }?.let { address ->
            SuperadminInfoRow("Alamat", address)
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Paket",
            style = MaterialTheme.typography.labelLarge,
            color = PohTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("BASIC", "PRO", "ENTERPRISE").forEach { packageName ->
                GlassOutlinedButton(
                    text = packageName,
                    tint = if (tenant.packageName == packageName) PohMint else PohTextSecondary,
                    enabled = !busy && tenant.packageName != packageName,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onConfirm(
                            SuperadminConfirmAction(
                                title = "Ubah paket ${tenant.name}?",
                                message = "Paket akan diubah dari ${tenant.packageName} " +
                                    "menjadi $packageName. Tagihan bulan berjalan yang " +
                                    "belum dibayar mengikuti tarif paket baru.",
                                confirmText = "Ubah Paket",
                                action = {
                                    onUpdateTenant(tenant, null, packageName, null)
                                }
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val actions = buildList {
            if (tenant.status == "TRIAL") {
                add("Perpanjang Trial" to "extend-trial")
            }
            if (tenant.status != "ACTIVE") {
                add("Aktifkan" to "ACTIVE")
            }
            if (tenant.status == "ACTIVE") {
                add("Tangguhkan" to "SUSPENDED")
            }
            if (tenant.status != "TUTUP") {
                add("Tutup Toko" to "TUTUP")
            }
        }
        actions.chunked(2).forEach { rowActions ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowActions.forEach { (label, action) ->
                    val danger = action == "SUSPENDED" || action == "TUTUP"
                    GlassOutlinedButton(
                        text = label,
                        tint = if (danger) PohDanger else PohMint,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onConfirm(
                                SuperadminConfirmAction(
                                    title = "$label ${tenant.name}?",
                                    message = tenantActionMessage(tenant, action),
                                    confirmText = label,
                                    danger = danger,
                                    action = {
                                        if (action == "extend-trial") {
                                            onUpdateTenant(tenant, null, null, action)
                                        } else {
                                            onUpdateTenant(tenant, action, null, null)
                                        }
                                    }
                                )
                            )
                        }
                    )
                }
                if (rowActions.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SuperadminInvoicesTab(
    state: PohAdminUiState,
    busy: Boolean,
    onSelectPeriod: (String) -> Unit,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateInvoice: (SuperadminInvoice, String) -> Unit,
    onRecheckInvoice: (SuperadminInvoice) -> Unit
) {
    var statusFilter by remember { mutableStateOf("SEMUA") }
    val response = state.superadminInvoices
    val filters = listOf("SEMUA", "MENUNGGU_VERIFIKASI", "BELUM_LUNAS", "LUNAS")
    val invoices = response.invoices.filter {
        statusFilter == "SEMUA" || it.status == statusFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (response.periods.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        response.periods.forEach { period ->
                            SuperadminFilterChip(
                                label = periodLabel(period),
                                selected = response.period == period,
                                onClick = { if (!busy) onSelectPeriod(period) }
                            )
                        }
                    }
                }
                GlassCard(
                    highlightBorder = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = response.periodLabel.ifBlank { periodLabel(response.period) },
                        style = MaterialTheme.typography.titleMedium,
                        color = PohTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SuperadminInfoRow("Total tagihan", formatRupiah(response.summary.total))
                    SuperadminInfoRow("Sudah dibayar", formatRupiah(response.summary.paid))
                    SuperadminInfoRow("Belum terkumpul", formatRupiah(response.summary.outstanding))
                    SuperadminInfoRow("Belum lunas", "${response.summary.unpaidCount} tagihan")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        SuperadminFilterChip(
                            label = invoiceStatusLabel(filter),
                            selected = statusFilter == filter,
                            onClick = { statusFilter = filter }
                        )
                    }
                }
            }
        }

        if (invoices.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Receipt,
                    title = "Tidak ada tagihan",
                    subtitle = "Tidak ada tagihan pada periode dan filter ini."
                )
            }
        }

        items(invoices, key = { it.id }) { invoice ->
            SuperadminInvoiceCard(
                invoice = invoice,
                busy = busy,
                onConfirm = onConfirm,
                onUpdateInvoice = onUpdateInvoice,
                onRecheckInvoice = onRecheckInvoice
            )
        }
    }
}

@Composable
private fun SuperadminInvoiceCard(
    invoice: SuperadminInvoice,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateInvoice: (SuperadminInvoice, String) -> Unit,
    onRecheckInvoice: (SuperadminInvoice) -> Unit
) {
    val proofUrl = resolvePohImageUrl(invoice.proofUrl)
    var showProofZoom by remember(invoice.id) { mutableStateOf(false) }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = PohIcons.Receipt,
                tint = invoiceStatusColor(invoice.status),
                bgColor = invoiceStatusColor(invoice.status).copy(alpha = 0.16f),
                size = 44.dp,
                iconSize = 21.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = invoice.tenantName.ifBlank { invoice.tenantSlug },
                    style = MaterialTheme.typography.titleMedium,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${invoice.kind} • Paket ${invoice.tenantPackage} • " +
                        periodLabel(invoice.period),
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = invoiceStatusLabel(invoice.status),
                color = invoiceStatusColor(invoice.status)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = formatRupiah(invoice.amount),
            style = MaterialTheme.typography.headlineSmall,
            color = PohMint,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        SuperadminInfoRow("Jatuh tempo", formatIsoDateOnlyWib(invoice.dueDate))
        if (invoice.overdueDays > 0 && invoice.status != "LUNAS") {
            SuperadminInfoRow("Keterlambatan", "${invoice.overdueDays} hari")
        }
        invoice.paidAt?.let { paidAt ->
            SuperadminInfoRow("Dibayar", formatIsoToWib(paidAt))
        }
        invoice.lastReminder?.let { reminder ->
            SuperadminInfoRow(
                "Pengingat terakhir",
                "${reminder.stage} • ${formatIsoToWib(reminder.sentAt)}"
            )
        }

        if (proofUrl != null) {
            Spacer(modifier = Modifier.height(12.dp))
            AsyncImage(
                model = proofUrl,
                imageLoader = PohNetworkProvider.imageLoader,
                contentDescription = "Bukti pembayaran ${invoice.tenantName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, PohBorderSubtle, RoundedCornerShape(26.dp))
                    .clickable { showProofZoom = true }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ketuk gambar untuk memperbesar bukti pembayaran.",
                style = MaterialTheme.typography.labelSmall,
                color = PohTextMuted
            )
        }

        invoice.aiCheckResult?.let { ai ->
            Spacer(modifier = Modifier.height(12.dp))
            GlassInnerBox(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = PohIcons.Bot,
                        contentDescription = null,
                        tint = aiFlagColor(ai.flag),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Hasil cek AI: ${ai.flag.ifBlank { "-" }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = aiFlagColor(ai.flag),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SuperadminInfoRow("Nominal terbaca", ai.nominal)
                SuperadminInfoRow("Tanggal terbaca", ai.tanggal)
                SuperadminInfoRow("Penerima terbaca", ai.penerima)
                if (ai.catatan.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = ai.catatan,
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                }
            }
        }

        when (invoice.status) {
            "MENUNGGU_VERIFIKASI" -> {
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPrimaryButton(
                        text = "Setujui",
                        icon = PohIcons.Check,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onConfirm(
                                SuperadminConfirmAction(
                                    title = "Setujui pembayaran?",
                                    message = "Tagihan ${invoice.tenantName} sebesar " +
                                        "${formatRupiah(invoice.amount)} akan ditandai lunas.",
                                    confirmText = "Setujui",
                                    action = { onUpdateInvoice(invoice, "LUNAS") }
                                )
                            )
                        }
                    )
                    GlassOutlinedButton(
                        text = "Tolak",
                        icon = PohIcons.X,
                        tint = PohDanger,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onConfirm(
                                SuperadminConfirmAction(
                                    title = "Tolak bukti pembayaran?",
                                    message = "Bukti tagihan ${invoice.tenantName} akan " +
                                        "dihapus dan klien dapat mengunggah ulang.",
                                    confirmText = "Tolak Bukti",
                                    danger = true,
                                    action = { onUpdateInvoice(invoice, "BELUM_LUNAS") }
                                )
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                GlassOutlinedButton(
                    text = "Cek Ulang AI",
                    icon = PohIcons.Bot,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onRecheckInvoice(invoice) }
                )
            }
            "BELUM_LUNAS" -> {
                Spacer(modifier = Modifier.height(14.dp))
                GlassPrimaryButton(
                    text = "Tandai Lunas",
                    icon = PohIcons.Check,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onConfirm(
                            SuperadminConfirmAction(
                                title = "Tandai tagihan lunas?",
                                message = "Tagihan ${invoice.tenantName} sebesar " +
                                    "${formatRupiah(invoice.amount)} akan ditandai lunas " +
                                    "tanpa bukti pembayaran.",
                                confirmText = "Tandai Lunas",
                                action = { onUpdateInvoice(invoice, "LUNAS") }
                            )
                        )
                    }
                )
            }
        }
    }

    if (showProofZoom && proofUrl != null) {
        PohGlassDialog(
            onDismissRequest = { showProofZoom = false },
            title = "Bukti Pembayaran",
            subtitle = invoice.tenantName,
            tone = PohAlertTone.BRAND,
            icon = PohIcons.Receipt,
            tag = "superadmin_proof_zoom_dialog",
            dismissButtonText = "Tutup"
        ) {
            AsyncImage(
                model = proofUrl,
                imageLoader = PohNetworkProvider.imageLoader,
                contentDescription = "Bukti pembayaran ${invoice.tenantName}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, PohBorderSubtle, RoundedCornerShape(26.dp))
            )
        }
    }
}

@Composable
private fun SuperadminLeadsTab(
    state: PohAdminUiState,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateLead: (SuperadminLead, String) -> Unit,
    onDeleteLead: (SuperadminLead) -> Unit
) {
    var statusFilter by remember { mutableStateOf("SEMUA") }
    val filters = listOf("SEMUA", "BARU", "DIHUBUNGI", "DEAL", "BATAL")
    val leads = state.superadminLeads.filter {
        statusFilter == "SEMUA" || it.status == statusFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        SuperadminFilterChip(
                            label = leadStatusLabel(filter),
                            selected = statusFilter == filter,
                            onClick = { statusFilter = filter }
                        )
                    }
                }
                Text(
                    text = "${leads.size} lead ditampilkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }

        if (leads.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Chat,
                    title = "Tidak ada lead",
                    subtitle = "Belum ada lead pada filter ini."
                )
            }
        }

        items(leads, key = { it.id }) { lead ->
            SuperadminLeadCard(
                lead = lead,
                busy = busy,
                onConfirm = onConfirm,
                onUpdateLead = onUpdateLead,
                onDeleteLead = onDeleteLead
            )
        }
    }
}

@Composable
private fun SuperadminLeadCard(
    lead: SuperadminLead,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onUpdateLead: (SuperadminLead, String) -> Unit,
    onDeleteLead: (SuperadminLead) -> Unit
) {
    val context = LocalContext.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = PohIcons.User,
                tint = leadStatusColor(lead.status),
                bgColor = leadStatusColor(lead.status).copy(alpha = 0.16f),
                size = 44.dp,
                iconSize = 21.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.name?.takeIf { it.isNotBlank() } ?: "Lead tanpa nama",
                    style = MaterialTheme.typography.titleMedium,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lead.businessType?.takeIf { it.isNotBlank() } ?: "Jenis usaha belum diisi",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = leadStatusLabel(lead.status),
                color = leadStatusColor(lead.status)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        lead.waNumber?.takeIf { it.isNotBlank() }?.let {
            SuperadminInfoRow("WhatsApp", it)
        }
        lead.email?.takeIf { it.isNotBlank() }?.let {
            SuperadminInfoRow("Email", it)
        }
        SuperadminInfoRow("Masuk", formatIsoToWib(lead.createdAt))
        lead.summary?.takeIf { it.isNotBlank() }?.let { summary ->
            Spacer(modifier = Modifier.height(10.dp))
            GlassInnerBox(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }

        val waNumber = lead.waNumber?.filter { it.isDigit() }.orEmpty()
        if (waNumber.isNotBlank() || !lead.email.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (waNumber.isNotBlank()) {
                    GlassOutlinedButton(
                        text = "WhatsApp",
                        icon = PohIcons.Chat,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val normalized = if (waNumber.startsWith("0")) {
                                "62${waNumber.drop(1)}"
                            } else {
                                waNumber
                            }
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://wa.me/$normalized")
                                    )
                                )
                            }
                        }
                    )
                }
                if (!lead.email.isNullOrBlank()) {
                    GlassOutlinedButton(
                        text = "Email",
                        icon = PohIcons.Mail,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${lead.email}"))
                                )
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("BARU", "DIHUBUNGI", "DEAL", "BATAL").forEach { status ->
                SuperadminFilterChip(
                    label = leadStatusLabel(status),
                    selected = lead.status == status,
                    onClick = {
                        if (!busy && lead.status != status) {
                            onUpdateLead(lead, status)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        GlassOutlinedButton(
            text = "Hapus Lead",
            icon = PohIcons.Trash,
            tint = PohDanger,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onConfirm(
                    SuperadminConfirmAction(
                        title = "Hapus lead ini?",
                        message = "Lead ${lead.name ?: "tanpa nama"} akan dihapus permanen.",
                        confirmText = "Hapus",
                        danger = true,
                        action = { onDeleteLead(lead) }
                    )
                )
            }
        )
    }
}

@Composable
private fun SuperadminMoreTab(
    state: PohAdminUiState,
    busy: Boolean,
    onConfirm: (SuperadminConfirmAction) -> Unit,
    onMarkNotificationRead: (String?) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onClearPasswordError: () -> Unit,
    onLogout: () -> Unit
) {
    var profileName by remember(state.superadminProfile.name) {
        mutableStateOf(state.superadminProfile.name)
    }
    var profileEmail by remember(state.superadminProfile.email) {
        mutableStateOf(state.superadminProfile.email)
    }
    var showPasswordDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                highlightBorder = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconBadge(
                        icon = PohIcons.ShieldCheck,
                        tint = PohMint,
                        bgColor = PohTealPrimary.copy(alpha = 0.22f),
                        size = 50.dp,
                        iconSize = 25.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.superadminProfile.name.ifBlank { "Superadmin" },
                            style = MaterialTheme.typography.titleLarge,
                            color = PohTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.superadminProfile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = PohTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                GlassTextField(
                    value = profileName,
                    onValueChange = { profileName = it },
                    label = "Nama Superadmin",
                    placeholder = "Nama",
                    leadingIcon = PohIcons.User,
                    tag = "superadmin_profile_name"
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlassTextField(
                    value = profileEmail,
                    onValueChange = { profileEmail = it },
                    label = "Email Superadmin",
                    placeholder = "superadmin@poh.id",
                    leadingIcon = PohIcons.Mail,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    tag = "superadmin_profile_email"
                )
                Spacer(modifier = Modifier.height(14.dp))
                GlassPrimaryButton(
                    text = "Simpan Profil",
                    icon = PohIcons.Check,
                    enabled = !busy &&
                        profileName.isNotBlank() &&
                        profileEmail.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onUpdateProfile(profileName, profileEmail) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassOutlinedButton(
                    text = "Ganti Password",
                    icon = PohIcons.Lock,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onClearPasswordError()
                        showPasswordDialog = true
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Notifikasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = PohTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.superadminUnreadNotifications} belum dibaca",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                }
                if (state.superadminUnreadNotifications > 0) {
                    GlassOutlinedButton(
                        text = "Baca Semua",
                        icon = PohIcons.Check,
                        enabled = !busy,
                        onClick = { onMarkNotificationRead(null) }
                    )
                }
            }
        }

        if (state.superadminNotifications.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Bell,
                    title = "Tidak ada notifikasi",
                    subtitle = "Notifikasi superadmin akan tampil di sini."
                )
            }
        }

        items(state.superadminNotifications, key = { it.id }) { notification ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (!busy && notification.isUnread) {
                        onMarkNotificationRead(notification.id)
                    }
                }
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconBadge(
                        icon = PohIcons.Bell,
                        tint = if (notification.isUnread) PohMint else PohTextMuted,
                        bgColor = if (notification.isUnread) {
                            PohTealPrimary.copy(alpha = 0.22f)
                        } else {
                            PohGlassFill
                        },
                        size = 42.dp,
                        iconSize = 20.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = PohTextPrimary,
                            fontWeight = if (notification.isUnread) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            }
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = notification.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = PohTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatIsoToWib(notification.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = PohTextMuted
                        )
                    }
                    if (notification.isUnread) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(PohMint)
                        )
                    }
                }
            }
        }

        item {
            GlassOutlinedButton(
                text = "Keluar dari Superadmin",
                icon = PohIcons.Logout,
                tint = PohDanger,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onConfirm(
                        SuperadminConfirmAction(
                            title = "Keluar dari superadmin?",
                            message = "Sesi superadmin di perangkat ini akan diakhiri.",
                            confirmText = "Keluar",
                            danger = true,
                            action = onLogout
                        )
                    )
                }
            )
        }
    }

    if (showPasswordDialog) {
        SuperadminPasswordDialog(
            state = state,
            onDismiss = {
                showPasswordDialog = false
                onClearPasswordError()
            },
            onSubmit = { currentPassword, newPassword ->
                onChangePassword(currentPassword, newPassword) {
                    showPasswordDialog = false
                }
            }
        )
    }
}

@Composable
private fun SuperadminPasswordDialog(
    state: PohAdminUiState,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val mismatch = confirmPassword.isNotEmpty() && newPassword != confirmPassword
    val canSubmit = !state.isChangingPassword &&
        currentPassword.isNotBlank() &&
        newPassword.length >= 8 &&
        confirmPassword.isNotEmpty() &&
        !mismatch

    PohGlassDialog(
        onDismissRequest = onDismiss,
        title = "Ganti Password Superadmin",
        subtitle = "Keamanan akun pemilik platform",
        tone = PohAlertTone.BRAND,
        icon = PohIcons.Lock,
        tag = "superadmin_change_password_dialog",
        confirmButton = {
            GlassPrimaryButton(
                text = "Ubah Password",
                icon = PohIcons.Check,
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSubmit(currentPassword, newPassword) }
            )
        }
    ) {
        Text(
            text = "Setelah password diganti, seluruh sesi superadmin akan berakhir " +
                "dan Anda perlu login ulang.",
            style = MaterialTheme.typography.bodySmall,
            color = PohTextSecondary
        )
        SuperadminPasswordField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            label = "Password Saat Ini"
        )
        SuperadminPasswordField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = "Password Baru",
            supportingText = "Minimal 8 karakter"
        )
        SuperadminPasswordField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Ulangi Password Baru",
            errorText = if (mismatch) "Password baru tidak sama" else null
        )
        state.passwordChangeError?.takeIf { it.isNotBlank() }?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = PohDanger
            )
        }
    }
}

@Composable
private fun SuperadminPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    supportingText: String? = null,
    errorText: String? = null
) {
    var visible by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = !errorText.isNullOrBlank(),
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = PohIcons.Lock,
                    contentDescription = null,
                    tint = PohMint,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { visible = !visible },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (visible) PohIcons.EyeOff else PohIcons.Eye,
                        contentDescription = if (visible) {
                            "Sembunyikan password"
                        } else {
                            "Lihat password"
                        },
                        tint = PohTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            visualTransformation = if (visible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(36.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PohMint,
                unfocusedBorderColor = PohBorderGlass,
                errorBorderColor = PohDanger,
                focusedContainerColor = PohInputBgFocused,
                unfocusedContainerColor = PohInputBgUnfocused,
                errorContainerColor = PohInputBgUnfocused,
                focusedLabelColor = PohMint,
                unfocusedLabelColor = PohTextSecondary,
                errorLabelColor = PohDanger,
                focusedTextColor = PohTextPrimary,
                unfocusedTextColor = PohTextPrimary,
                cursorColor = PohMint
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(36.dp),
                    ambientColor = PohTealAccent.copy(alpha = 0.38f),
                    spotColor = PohTealAccent.copy(alpha = 0.48f)
                )
        )
        val helper = errorText ?: supportingText
        if (!helper.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helper,
                style = MaterialTheme.typography.bodySmall,
                color = if (!errorText.isNullOrBlank()) PohDanger else PohTextMuted,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun SuperadminFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else PohTextSecondary,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "liquid_superadmin_chip_tint"
    )
    val chipScale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_superadmin_chip_scale"
    )
    Box(
        modifier = Modifier
            .scale(chipScale)
            .shadow(
                elevation = if (selected) 14.dp else 6.dp,
                shape = RoundedCornerShape(50),
                ambientColor = PohTealAccent.copy(alpha = 0.48f),
                spotColor = PohTealAccent.copy(alpha = 0.58f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    if (selected) {
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            PohMint.copy(alpha = 0.38f),
                            PohTealAccent.copy(alpha = 0.52f),
                            PohTealPrimary.copy(alpha = 0.64f)
                        )
                    } else {
                        listOf(
                            PohGlassFillLight,
                            PohGlassFill,
                            PohTealPrimary.copy(alpha = 0.12f)
                        )
                    }
                )
            )
            .liquidBubbleSurface(50.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (selected) 0.82f else 0.42f),
                        PohMint.copy(alpha = if (selected) 0.68f else 0.34f),
                        PohTealAccent.copy(alpha = if (selected) 0.54f else 0.26f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun SuperadminInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PohTextMuted,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = PohTextPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.58f)
        )
    }
}

private fun tenantStatusLabel(status: String): String = when (status) {
    "SEMUA" -> "Semua"
    "ACTIVE" -> "Aktif"
    "TRIAL" -> "Trial"
    "SUSPENDED" -> "Ditangguhkan"
    "TUTUP" -> "Tutup"
    else -> status
}

private fun tenantStatusColor(status: String): Color = when (status) {
    "ACTIVE" -> PohMint
    "TRIAL" -> PohWarning
    "SUSPENDED", "TUTUP" -> PohDanger
    else -> PohTextSecondary
}

private fun tenantActionMessage(tenant: SuperadminTenant, action: String): String =
    when (action) {
        "extend-trial" -> "Masa trial ${tenant.name} akan diperpanjang 7 hari."
        "ACTIVE" -> "${tenant.name} akan diaktifkan. Bila sebelumnya trial, " +
            "invoice setup dibuat sesuai alur backend."
        "SUSPENDED" -> "${tenant.name} akan ditangguhkan dan storefront-nya diblokir."
        "TUTUP" -> "${tenant.name} akan ditandai tutup."
        else -> "Status ${tenant.name} akan diperbarui."
    }

private fun invoiceStatusLabel(status: String): String = when (status) {
    "SEMUA" -> "Semua"
    "MENUNGGU_VERIFIKASI" -> "Menunggu Verifikasi"
    "BELUM_LUNAS" -> "Belum Lunas"
    "LUNAS" -> "Lunas"
    else -> status
}

private fun invoiceStatusColor(status: String): Color = when (status) {
    "LUNAS" -> PohMint
    "MENUNGGU_VERIFIKASI" -> PohWarning
    "BELUM_LUNAS" -> PohDanger
    else -> PohTextSecondary
}

private fun leadStatusLabel(status: String): String = when (status) {
    "SEMUA" -> "Semua"
    "BARU" -> "Baru"
    "DIHUBUNGI" -> "Dihubungi"
    "DEAL" -> "Deal"
    "BATAL" -> "Batal"
    else -> status
}

private fun leadStatusColor(status: String): Color = when (status) {
    "BARU" -> PohWarning
    "DIHUBUNGI" -> PohTealAccent
    "DEAL" -> PohMint
    "BATAL" -> PohDanger
    else -> PohTextSecondary
}

private fun aiFlagColor(flag: String): Color = when (flag.uppercase()) {
    "HIJAU" -> PohMint
    "KUNING" -> PohWarning
    "MERAH" -> PohDanger
    else -> PohTextSecondary
}

private fun periodLabel(period: String): String {
    val parts = period.split("-")
    if (parts.size != 2) return period.ifBlank { "-" }
    val month = parts[1].toIntOrNull() ?: return period
    val monthNames = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    val monthName = monthNames.getOrNull(month - 1) ?: return period
    return "$monthName ${parts[0]}"
}
