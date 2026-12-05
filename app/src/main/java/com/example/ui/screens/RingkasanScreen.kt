package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.BillingNotification
import com.example.data.model.BottomTab
import com.example.data.model.ChartRange
import com.example.data.model.DailyOmzetDto
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
import com.example.data.model.RecentOrderDto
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
import com.example.ui.theme.GlassPullToRefresh
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohCharcoalDeep
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohGlassInset
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohPurple
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import com.example.ui.theme.PohWarning
import com.example.ui.theme.PohWarningBg
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.StatusPill
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.formatRupiahCompact
import com.example.ui.theme.rememberIsListScrolled
import com.example.viewmodel.PohAdminUiState
import com.example.viewmodel.PohAdminViewModel

@Composable
fun RingkasanScreen(
    state: PohAdminUiState,
    onRefresh: () -> Unit,
    onToggleStoreOpen: () -> Unit,
    onSelectChartRange: (ChartRange) -> Unit,
    onOpenOrder: (String) -> Unit,
    onJumpToTab: (BottomTab) -> Unit,
    onOpenNotification: (BillingNotification) -> Unit,
    onMarkAllNotificationsRead: () -> Unit
) {
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val openHoursLabel = remember(state.tenantProfile.openTime, state.tenantProfile.closeTime) {
        val o = state.tenantProfile.openTime
        val c = state.tenantProfile.closeTime
        if (o.isNullOrBlank() || c.isNullOrBlank()) "Buka 24 Jam" else "$o–$c WIB"
    }

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPullToRefresh(
            isRefreshing = state.isDashboardLoading,
            onRefresh = onRefresh,
            indicatorTopPadding = PohTopBarClearance
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

        // Closed status banner with smooth reveal
        item {
            AnimatedVisibility(
                visible = !state.isStoreOpen,
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(180))
            ) {
                GlassCard(
                    contentPadding = PaddingValues(14.dp),
                    onClick = onToggleStoreOpen
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassIconBadge(
                            icon = PohIcons.Alert,
                            tint = PohDanger,
                            bgColor = PohDangerBg
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Toko Sedang Tutup Sementara",
                                style = MaterialTheme.typography.titleSmall,
                                color = PohDanger
                            )
                            Text(
                                text = "Ketuk untuk membuka toko kembali dan menerima pesanan baru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Four KPI Stat Cards (2x2 Glass Grid)
        item {
            val stats = state.stats
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        title = "Pesanan Hari Ini",
                        value = "${stats.todayCount}",
                        trend = "Update hari ini",
                        icon = PohIcons.Receipt,
                        accentColor = PohMint,
                        modifier = Modifier.weight(1f),
                        onClick = { onJumpToTab(BottomTab.PESANAN) }
                    )
                    KpiStatCard(
                        title = "Omzet Hari Ini",
                        value = formatRupiahCompact(stats.todayOmzet),
                        trend = formatRupiah(stats.todayOmzet),
                        icon = PohIcons.Money,
                        accentColor = PohTealAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onJumpToTab(BottomTab.LAINNYA) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        title = "Menunggu Verifikasi",
                        value = "${stats.pendingVerif}",
                        trend = if (stats.pendingVerif > 0) "Perlu tindakan" else "Semua beres",
                        icon = PohIcons.Card,
                        accentColor = PohWarning,
                        highlight = stats.pendingVerif > 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onJumpToTab(BottomTab.VERIFIKASI) }
                    )
                    KpiStatCard(
                        title = "Pesanan Aktif",
                        value = "${stats.activeOrders}",
                        trend = "Sedang berjalan",
                        icon = PohIcons.Clock,
                        accentColor = PohInfo,
                        modifier = Modifier.weight(1f),
                        onClick = { onJumpToTab(BottomTab.PESANAN) }
                    )
                }
            }
        }

        // 3. Omzet Chart (7 Hari / 30 Hari from GET admin/stats?days=)
        item {
            RevenueChartCard(
                range = state.chartRange,
                points = state.stats.dailyOmzet,
                onSelectRange = onSelectChartRange
            )
        }

        // 4. Pesanan Terbaru Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pesanan Terbaru",
                        style = MaterialTheme.typography.titleLarge,
                        color = PohTextPrimary
                    )
                    Text(
                        text = "5 pesanan terakhir dari storefront toko",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextMuted
                    )
                }
                Surface(
                    onClick = { onJumpToTab(BottomTab.PESANAN) },
                    shape = RoundedCornerShape(12.dp),
                    color = PohTealPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("see_all_orders_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Semua",
                            style = MaterialTheme.typography.labelMedium,
                            color = PohMint
                        )
                        Icon(
                            imageVector = PohIcons.ChevronRight,
                            contentDescription = null,
                            tint = PohMint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        if (state.stats.recentOrders.isEmpty()) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Receipt,
                    title = "Belum Ada Pesanan Terbaru",
                    subtitle = "Pesanan dari storefront pelanggan akan muncul di sini secara otomatis."
                )
            }
        } else {
            items(state.stats.recentOrders, key = { it.id }) { order ->
                RecentOrderSummaryCard(
                    order = order,
                    onClick = { onOpenOrder(order.id) }
                )
            }
        }
            }
        }

        // Fixed-Top Animated Glass Navbar
        FixedGlassTopBar(
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val logoUrl = resolvePohImageUrl(state.tenantProfile.logoUrl)
            Box(
                modifier = Modifier
                    .size(if (isScrolled) 40.dp else 44.dp)
                    .clip(CircleShape)
                    .background(PohTealPrimary.copy(alpha = 0.25f))
                    .border(1.5.dp, PohMint.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (logoUrl != null) {
                    AsyncImage(
                        model = logoUrl,
                        imageLoader = PohNetworkProvider.imageLoader,
                        contentDescription = "Logo Toko",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = PohIcons.Store,
                        contentDescription = "Logo Toko",
                        tint = PohMint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.displayStoreName,
                    style = MaterialTheme.typography.titleLarge,
                    color = PohTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedVisibility(
                    visible = !isScrolled,
                    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Text(
                        text = openHoursLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Store Buka / Tutup live pill toggle
            val openColor by animateColorAsState(
                targetValue = if (state.isStoreOpen) PohSuccess else PohDanger,
                animationSpec = tween(220),
                label = "store_open_fg"
            )
            val openBg by animateColorAsState(
                targetValue = if (state.isStoreOpen) PohSuccessBg else PohDangerBg,
                animationSpec = tween(220),
                label = "store_open_bg"
            )
            Surface(
                onClick = onToggleStoreOpen,
                enabled = !state.isMutatingAction(PohAdminViewModel.MUT_STORE_OPEN),
                shape = RoundedCornerShape(50),
                color = openBg,
                border = BorderStroke(1.dp, openColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("store_status_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(openColor)
                    )
                    Text(
                        text = if (state.isStoreOpen) "Buka" else "Tutup",
                        style = MaterialTheme.typography.labelLarge,
                        color = openColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            ThemeModeToggleButton(
                buttonSize = 38.dp,
                iconSize = 18.dp,
                tag = "theme_toggle_dashboard_button"
            )

            Spacer(modifier = Modifier.width(4.dp))

            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Surface(
                    onClick = { showNotificationsSheet = true },
                    shape = CircleShape,
                    color = PohGlassFill,
                    border = BorderStroke(1.dp, PohBorderGlass),
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PohIcons.Bell,
                            contentDescription = "Notifikasi",
                            tint = PohMint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (state.unreadNotificationsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(PohDanger)
                            .border(1.5.dp, PohCharcoalBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.unreadNotificationsCount > 9) "9+" else "${state.unreadNotificationsCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        GlassOverlayLoadingBar(
            visible = state.isMutatingAction(PohAdminViewModel.MUT_STORE_OPEN),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    // Top-Anchored Redesigned Notification Peek Drawer (GET / PATCH admin/notifications)
    if (showNotificationsSheet) {
        TopNotificationsPeekDialog(
            notifications = state.notifications,
            unreadCount = state.unreadNotificationsCount,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = onMarkAllNotificationsRead,
            onOpenNotification = { notif ->
                showNotificationsSheet = false
                onOpenNotification(notif)
            }
        )
    }
}

@Composable
private fun TopNotificationsPeekDialog(
    notifications: List<BillingNotification>,
    unreadCount: Int,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (BillingNotification) -> Unit
) {
    val isDark = PohThemeState.isDark
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val slideProgress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "top_notif_slide"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    (if (isDark) Color(0xBD040908) else Color(0x780C1F1C))
                        .copy(alpha = (if (isDark) 0.74f else 0.45f) * slideProgress)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val panelShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = slideProgress.coerceIn(0f, 1f)
                        translationY = (1f - slideProgress) * -180f
                        scaleX = 0.96f + 0.04f * slideProgress
                        scaleY = 0.96f + 0.04f * slideProgress
                    }
                    .clip(panelShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0xFA142723) else Color(0xFCFFFFFF),
                                if (isDark) Color(0xFA0B1614) else Color(0xFAF2FAF7)
                            )
                        )
                    )
                    .drawBehind {
                        if (size.width <= 0f || size.height <= 0f) return@drawBehind
                        val glowR = (size.width * 0.65f).coerceAtLeast(1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    PohMint.copy(alpha = if (isDark) 0.16f else 0.10f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.85f, 0f),
                                radius = glowR
                            ),
                            radius = glowR,
                            center = Offset(size.width * 0.85f, 0f)
                        )
                    }
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                PohMint.copy(alpha = 0.60f),
                                PohTealAccent.copy(alpha = 0.28f),
                                PohBorderSubtle
                            )
                        ),
                        shape = panelShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("top_notifications_peek")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row: Bell Badge + Title + Unread Pill + Mark All + Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassIconBadge(
                                icon = PohIcons.Bell,
                                tint = PohMint,
                                size = 40.dp,
                                iconSize = 19.dp
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Pusat Notifikasi",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PohTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusPill(
                                        text = if (unreadCount > 0) "$unreadCount Baru" else "Terbaca",
                                        color = if (unreadCount > 0) PohWarning else PohSuccess
                                    )
                                }
                                Text(
                                    text = "Pengingat tagihan & info toko",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PohTextSecondary
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (unreadCount > 0) {
                                Surface(
                                    onClick = onMarkAllRead,
                                    shape = RoundedCornerShape(12.dp),
                                    color = PohTealPrimary.copy(alpha = if (isDark) 0.28f else 0.14f),
                                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.42f)),
                                    modifier = Modifier.testTag("mark_all_read_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(PohIcons.Check, contentDescription = null, tint = PohMint, modifier = Modifier.size(13.dp))
                                        Text("Baca Semua", style = MaterialTheme.typography.labelSmall, color = PohMint, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Surface(
                                onClick = onDismiss,
                                shape = CircleShape,
                                color = PohGlassFillLight,
                                border = BorderStroke(1.dp, PohBorderSubtle),
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("close_notifications_peek")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(PohIcons.X, contentDescription = "Tutup notifikasi", tint = PohTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Notification Feed
                    if (notifications.isEmpty()) {
                        GlassInnerBox(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(PohIcons.CheckCircle, contentDescription = null, tint = PohMint, modifier = Modifier.size(28.dp))
                                Text(
                                    text = "Semua Beres!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PohTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Belum ada pengingat tagihan baru untuk toko Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohTextSecondary
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(notifications, key = { it.id }) { notif ->
                                val tint = when {
                                    notif.stage.startsWith("H+") -> PohDanger
                                    notif.stage == "H-0" -> PohWarning
                                    else -> PohMint
                                }
                                val itemShape = RoundedCornerShape(18.dp)
                                Surface(
                                    onClick = { onOpenNotification(notif) },
                                    shape = itemShape,
                                    color = if (notif.isUnread) {
                                        if (isDark) Color(0xFF152C26) else Color(0xFFFFFFFF)
                                    } else {
                                        PohGlassInset
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (notif.isUnread) tint.copy(alpha = 0.50f) else PohBorderSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .drawBehind {
                                                if (notif.isUnread) {
                                                    drawRect(
                                                        color = tint,
                                                        topLeft = Offset.Zero,
                                                        size = Size(3.5.dp.toPx(), size.height)
                                                    )
                                                }
                                            }
                                            .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GlassIconBadge(
                                            icon = PohIcons.Money,
                                            tint = tint,
                                            bgColor = tint.copy(alpha = 0.16f),
                                            size = 36.dp,
                                            iconSize = 17.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    StatusPill(text = notif.stage.ifBlank { "Info" }, color = tint)
                                                    Text(
                                                        text = notif.period,
                                                        style = MonoMetricSmall,
                                                        color = PohTextSecondary
                                                    )
                                                }
                                                if (notif.isUnread) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(tint)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = notif.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PohTextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = formatRupiah(notif.amount.toLong()),
                                                    style = MonoMetricSmall,
                                                    color = PohMint,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = formatIsoToWib(notif.sentAt),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = PohTextMuted
                                                    )
                                                    Icon(
                                                        imageVector = PohIcons.ChevronRight,
                                                        contentDescription = null,
                                                        tint = PohMint,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Top-sheet bottom pull handle & dismiss cue
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(PohBorderGlass)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    trend: String,
    icon: ImageVector,
    accentColor: Color,
    highlight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        highlightBorder = highlight,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconBadge(
                icon = icon,
                tint = accentColor,
                bgColor = accentColor.copy(alpha = 0.16f),
                size = 36.dp,
                iconSize = 18.dp
            )
            Icon(
                imageVector = PohIcons.ChevronRight,
                contentDescription = null,
                tint = PohTextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            style = MonoMetricLarge,
            color = PohTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = PohTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = trend,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RevenueChartCard(
    range: ChartRange,
    points: List<DailyOmzetDto>,
    onSelectRange: (ChartRange) -> Unit
) {
    // Show last 7 bars cleanly on compact width when 30d has many points, or aggregate neatly
    val displayPoints = remember(points) {
        if (points.size <= 10) points else points.takeLast(10)
    }
    var selectedIdx by remember(displayPoints) { mutableIntStateOf(displayPoints.lastIndex.coerceAtLeast(0)) }
    val selectedPoint = displayPoints.getOrNull(selectedIdx)
    val maxVal = (displayPoints.maxOfOrNull { it.total } ?: 1L).coerceAtLeast(1L)

    GlassCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassIconBadge(
                    icon = PohIcons.Chart,
                    tint = PohMint,
                    size = 36.dp,
                    iconSize = 18.dp
                )
                Column {
                    Text(
                        text = "Grafik Omzet",
                        style = MaterialTheme.typography.titleMedium,
                        color = PohTextPrimary
                    )
                    Text(
                        text = range.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextMuted
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PohGlassInset)
                    .border(1.dp, PohBorderGlass, RoundedCornerShape(12.dp))
                    .padding(3.dp)
            ) {
                ChartRange.entries.forEach { option ->
                    val active = option == range
                    val tabBg by animateColorAsState(
                        targetValue = if (active) PohTealPrimary else Color.Transparent,
                        animationSpec = tween(180),
                        label = "chart_tab_bg"
                    )
                    val tabText by animateColorAsState(
                        targetValue = if (active) PohOnAccent else PohTextSecondary,
                        animationSpec = tween(180),
                        label = "chart_tab_fg"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(tabBg)
                            .clickable { onSelectRange(option) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("chart_toggle_${option.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (option == ChartRange.HARIAN) "Hari" else "Bulan",
                            style = MaterialTheme.typography.labelMedium,
                            color = tabText,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (displayPoints.isEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Belum ada data omzet untuk periode ini.",
                style = MaterialTheme.typography.bodySmall,
                color = PohTextMuted
            )
            return@GlassCard
        }

        if (selectedPoint != null) {
            Spacer(modifier = Modifier.height(14.dp))
            GlassInnerBox(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tanggal ${selectedPoint.day}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PohTextSecondary
                        )
                        Text(
                            text = formatRupiah(selectedPoint.total),
                            style = MonoMetricLarge,
                            color = PohMint
                        )
                    }
                    StatusPill(
                        text = "${selectedPoint.count} pesanan",
                        color = PohTealAccent,
                        icon = PohIcons.Receipt
                    )
                }
            }
        }

        val animatedProgress by animateFloatAsState(
            targetValue = if (displayPoints.isEmpty()) 0f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessLow),
            label = "chart_bars_anim"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f || displayPoints.isEmpty()) return@Canvas
            val slotW = w / displayPoints.size
            val barW = (slotW * 0.44f).coerceAtMost(32.dp.toPx())
            val topPad = 14.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val chartH = h - topPad - bottomPad

            for (i in 0..3) {
                val y = topPad + (chartH / 3f) * i
                drawLine(PohBorderSubtle, Offset(0f, y), Offset(w, y), 1f)
            }

            val linePath = Path()
            displayPoints.forEachIndexed { idx, pt ->
                val ratio = ((pt.total.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)) * animatedProgress
                val barH = (chartH * ratio).coerceAtLeast(4.dp.toPx())
                val centerX = slotW * idx + slotW / 2f
                val topY = topPad + (chartH - barH)
                val isSelected = idx == selectedIdx

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = if (isSelected) {
                            listOf(PohMint, PohTealPrimary)
                        } else {
                            listOf(PohTealAccent.copy(alpha = 0.55f), PohTealPrimary.copy(alpha = 0.16f))
                        },
                        startY = topY,
                        endY = topPad + chartH
                    ),
                    topLeft = Offset(centerX - barW / 2f, topY),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                if (idx == 0) linePath.moveTo(centerX, topY) else linePath.lineTo(centerX, topY)
            }

            drawPath(
                path = linePath,
                color = PohMint.copy(alpha = 0.85f),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )

            displayPoints.forEachIndexed { idx, pt ->
                val ratio = (pt.total.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                val centerX = slotW * idx + slotW / 2f
                val topY = topPad + (chartH - chartH * ratio)
                val isSelected = idx == selectedIdx
                drawCircle(
                    color = if (isSelected) PohMint else PohTealAccent,
                    radius = if (isSelected) 5.dp.toPx() else 3.dp.toPx(),
                    center = Offset(centerX, topY)
                )
                if (isSelected) {
                    drawCircle(PohCharcoalDeep, 2.dp.toPx(), Offset(centerX, topY))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            displayPoints.forEachIndexed { idx, pt ->
                val active = idx == selectedIdx
                val shortLabel = pt.day.takeLast(2)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) PohTealPrimary.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { selectedIdx = idx }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) PohMint else PohTextMuted,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentOrderSummaryCard(
    order: RecentOrderDto,
    onClick: () -> Unit
) {
    val st = OrderStatus.fromApi(order.status)
    val (statusColor, statusBg) = orderStatusStyle(st)

    GlassCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                GlassIconBadge(
                    icon = PohIcons.Receipt,
                    tint = PohMint,
                    size = 40.dp,
                    iconSize = 19.dp
                )
                Column {
                    Text(
                        text = order.customerName.ifBlank { "Pelanggan" },
                        style = MaterialTheme.typography.titleSmall,
                        color = PohTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${order.code} • ${formatIsoToWib(order.createdAt, includeDate = false)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(text = st.label, color = statusColor, backgroundColor = statusBg)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiah(order.subtotal),
                    style = MonoMetricSmall,
                    color = PohMint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun orderStatusStyle(status: OrderStatus): Pair<Color, Color> = when (status) {
    OrderStatus.BARU -> PohInfo to PohInfo.copy(alpha = 0.16f)
    OrderStatus.MENUNGGU_VERIFIKASI -> PohWarning to PohWarningBg
    OrderStatus.DIVERIFIKASI -> PohTealAccent to PohTealPrimary.copy(alpha = 0.22f)
    OrderStatus.DIPROSES -> PohPurple to PohPurple.copy(alpha = 0.16f)
    OrderStatus.SIAP -> PohMint to PohTealPrimary.copy(alpha = 0.25f)
    OrderStatus.SELESAI -> PohSuccess to PohSuccessBg
    OrderStatus.DIBATALKAN -> PohDanger to PohDangerBg
}

fun orderTypeIcon(type: OrderType): ImageVector = when (type) {
    OrderType.DELIVERY -> PohIcons.Delivery
    OrderType.PICKUP -> PohIcons.Bag
    OrderType.DINE_IN -> PohIcons.DineIn
}
