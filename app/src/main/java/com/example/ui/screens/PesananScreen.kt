package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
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
import com.example.ui.theme.InteractiveMapPinCard
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohCharcoalDeep
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohNeutralPillBg
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.StatusPill
import com.example.data.model.TenantProfile
import com.example.ui.theme.FixedGlassHeaderTitle
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.SubScreenTopBar
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.rememberIsListScrolled
import com.example.util.PohAdminUtils
import com.example.util.PohPrintHelper
import com.example.viewmodel.PohAdminUiState
import java.util.Locale

@Composable
fun PesananScreen(
    state: PohAdminUiState,
    onRefresh: () -> Unit,
    onSelectFilter: (OrderStatus?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenOrder: (String) -> Unit,
    onCloseOrder: () -> Unit,
    onUpdateStatus: (String, OrderStatus, String?) -> Unit,
    onShowMessage: (String) -> Unit,
    onLoadMore: () -> Unit = {}
) {
    val selectedOrder = state.orders.find { it.id == state.selectedOrderId }

    AnimatedContent(
        targetState = selectedOrder,
        contentKey = { it?.id },
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { it / 10 }) togetherWith fadeOut(tween(140))
            } else {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            }
        },
        label = "order_list_detail"
    ) { activeOrder ->
        if (activeOrder != null) {
            OrderDetailView(
                order = activeOrder,
                storeProfile = state.tenantProfile,
                isMutating = state.isMutating,
                onBack = onCloseOrder,
                onUpdateStatus = { newStatus, reason -> onUpdateStatus(activeOrder.id, newStatus, reason) },
                onShowMessage = onShowMessage
            )
        } else {
            val filteredOrders = state.orders.filter { order ->
                val q = state.orderSearchQuery.trim()
                q.isEmpty() ||
                    order.customerName.contains(q, ignoreCase = true) ||
                    order.code.contains(q, ignoreCase = true) ||
                    (order.tableNumber?.contains(q, ignoreCase = true) == true)
            }

            val totalCount = state.orderCounts[""] ?: state.orders.size
            val listState = rememberLazyListState()
            val isScrolled by rememberIsListScrolled(listState)

            Box(modifier = Modifier.fillMaxSize()) {
                GlassPullToRefresh(
                    isRefreshing = state.isOrdersLoading,
                    onRefresh = onRefresh,
                    indicatorTopPadding = PohTopBarClearance
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .imePadding(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassSearchBar(
                    query = state.orderSearchQuery,
                    onQueryChange = onSearchChange,
                    placeholder = "Cari nama, kode POH-XXXXXXXX, atau meja...",
                    tag = "order_search_input"
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OrderFilterChip(
                            label = "Semua",
                            count = totalCount,
                            selected = state.orderFilter == null,
                            onClick = { onSelectFilter(null) }
                        )
                    }
                    items(OrderStatus.entries) { status ->
                        val count = state.orderCounts[status.apiValue] ?: 0
                        OrderFilterChip(
                            label = status.label,
                            count = count,
                            selected = state.orderFilter == status,
                            onClick = { onSelectFilter(status) }
                        )
                    }
                }
            }
        }

                    if (filteredOrders.isEmpty() && !state.isOrdersLoading) {
                        item {
                            GlassEmptyState(
                                icon = PohIcons.Receipt,
                                title = "Belum Ada Pesanan",
                                subtitle = "Tidak ditemukan pesanan untuk filter atau pencarian ini."
                            )
                        }
                    } else {
                        items(filteredOrders, key = { it.id }) { order ->
                            OrderListCard(
                                order = order,
                                onClick = { onOpenOrder(order.id) }
                            )
                        }
                        if (state.orders.size >= state.ordersLimit && state.ordersLimit < 500) {
                            item {
                                GlassOutlinedButton(
                                    text = if (state.isLoadingMoreOrders) "Memuat Pesanan..." else "Muat Pesanan Lebih Banyak",
                                    icon = PohIcons.Refresh,
                                    tint = PohMint,
                                    enabled = !state.isLoadingMoreOrders,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "load_more_orders_button",
                                    onClick = onLoadMore
                                )
                            }
                        }
                    }
                    }
                }

                FixedGlassTopBar(
                    isScrolled = isScrolled,
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    FixedGlassHeaderTitle(
                        title = "Daftar Pesanan",
                        subtitle = "$totalCount total pesanan tercatat",
                        isScrolled = isScrolled,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ThemeModeToggleButton(
                        buttonSize = 42.dp,
                        iconSize = 19.dp,
                        tag = "theme_toggle_orders_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderFilterChip(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) PohTealPrimary else PohGlassFill,
        animationSpec = tween(180),
        label = "chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) PohMint else PohBorderGlass,
        animationSpec = tween(180),
        label = "chip_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) PohOnAccent else PohTextSecondary,
        animationSpec = tween(180),
        label = "chip_text"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .height(38.dp)
            .testTag("order_filter_${label.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) Color.Black.copy(alpha = 0.22f)
                        else PohTealPrimary.copy(alpha = 0.16f)
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PohOnAccent else PohMint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderListCard(
    order: Order,
    onClick: () -> Unit
) {
    val status = order.statusEnum
    val type = order.typeEnum
    val (statusColor, statusBg) = orderStatusStyle(status)
    val typeIcon = orderTypeIcon(type)

    GlassCard(
        contentPadding = PaddingValues(15.dp),
        highlightBorder = status == OrderStatus.BARU || status == OrderStatus.MENUNGGU_VERIFIKASI,
        onClick = onClick,
        modifier = Modifier.testTag("order_card_${order.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = order.code,
                    style = MonoMetricSmall,
                    color = PohMint,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "• ${formatIsoToWib(order.createdAt, includeDate = false)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = status.label, color = statusColor, backgroundColor = statusBg)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.customerName.ifBlank { "Pelanggan" },
                    style = MaterialTheme.typography.titleMedium,
                    color = PohTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val distLabel = order.distanceKm?.let { String.format(Locale.US, " • %.1f km", it) }.orEmpty()
                    StatusPill(
                        text = when (type) {
                            OrderType.DELIVERY -> "Delivery$distLabel"
                            OrderType.DINE_IN -> "Dine-in • ${order.tableNumber ?: "Meja -"}"
                            OrderType.PICKUP -> "Takeaway"
                        },
                        color = PohTealAccent,
                        icon = typeIcon
                    )
                    StatusPill(
                        text = order.paymentMethod,
                        color = PohTextSecondary,
                        backgroundColor = PohNeutralPillBg
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupiah(order.subtotal.toLong()),
                    style = MonoMetricSmall,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${order.items.sumOf { it.qty }} item",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextMuted
                )
            }
        }

        if (!order.deliveryAddress.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = PohIcons.MapPin,
                    contentDescription = null,
                    tint = PohTextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = order.deliveryAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderDetailView(
    order: Order,
    storeProfile: TenantProfile,
    isMutating: Boolean,
    onBack: () -> Unit,
    onUpdateStatus: (OrderStatus, String?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val status = order.statusEnum
    val type = order.typeEnum
    val (statusColor, statusBg) = orderStatusStyle(status)
    val allowedNext = status.allowedNextStatuses()

    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }
    var showProofZoom by remember { mutableStateOf(false) }

    val proofFullUrl = resolvePohImageUrl(order.paymentProofUrl)
    val detailListState = rememberLazyListState()
    val detailScrolled by rememberIsListScrolled(detailListState)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = detailListState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        // Order Type & Customer Card
        item {
            GlassCard(highlightBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassIconBadge(icon = orderTypeIcon(type), tint = PohMint)
                        Column {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = PohTextPrimary
                            )
                            Text(
                                text = when (type) {
                                    OrderType.DELIVERY -> order.distanceKm?.let {
                                        String.format(Locale.US, "Jarak antar %.1f km", it)
                                    } ?: "Pengantaran Delivery"
                                    OrderType.DINE_IN -> "Nomor Meja: ${order.tableNumber ?: "-"}"
                                    OrderType.PICKUP -> "Ambil langsung di kasir toko"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = PohMint
                            )
                        }
                    }
                    StatusPill(
                        text = order.paymentMethod,
                        color = PohTealAccent,
                        icon = PohIcons.Card
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PohBorderSubtle)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(PohIcons.User, contentDescription = null, tint = PohTextSecondary, modifier = Modifier.size(16.dp))
                        Text(
                            text = order.customerName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PohTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = order.customerWa.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(order.customerWa))
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onShowMessage("Nomor WhatsApp pelanggan disalin")
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Icon(PohIcons.Phone, contentDescription = null, tint = PohMint, modifier = Modifier.size(15.dp))
                        Text(order.customerWa.ifBlank { "-" }, style = MonoMetricSmall, color = PohMint)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val waChatUrl = PohAdminUtils.buildWhatsAppChatUrl(
                    rawPhone = order.customerWa,
                    message = PohAdminUtils.buildOrderWhatsAppTemplate(storeProfile.name, order)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassOutlinedButton(
                        text = "Salin Kode",
                        icon = PohIcons.Copy,
                        tint = PohTealAccent,
                        modifier = Modifier.weight(1f),
                        tag = "copy_order_code_button",
                        onClick = {
                            clipboardManager.setText(AnnotatedString(order.code))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onShowMessage("Kode ${order.code} disalin")
                        }
                    )
                    if (waChatUrl != null) {
                        GlassOutlinedButton(
                            text = "Chat WA",
                            icon = PohIcons.Chat,
                            tint = PohSuccess,
                            modifier = Modifier.weight(1f),
                            tag = "quick_chat_wa_button",
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waChatUrl)))
                                }.onFailure {
                                    onShowMessage("Tidak dapat membuka WhatsApp")
                                }
                            }
                        )
                    }
                }

                if (type == OrderType.DINE_IN && !order.tableNumber.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassInnerBox {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(PohIcons.DineIn, contentDescription = null, tint = PohMint, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Makan di Tempat • Meja ${order.tableNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PohMint
                            )
                        }
                    }
                }

                if (type == OrderType.DELIVERY) {
                    if (!order.deliveryAddress.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = order.deliveryAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PohTextSecondary
                        )
                    }
                    if (order.deliveryLat != null && order.deliveryLng != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val distText = order.distanceKm?.let { String.format(Locale.US, " (%.1f km)", it) }.orEmpty()
                        InteractiveMapPinCard(
                            latitude = order.deliveryLat,
                            longitude = order.deliveryLng,
                            label = "${order.customerName}$distText",
                            interactive = false
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassPrimaryButton(
                            text = "Navigasi ke Lokasi$distText",
                            icon = PohIcons.Navigation,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "navigate_maps_button",
                            onClick = {
                                val geoUri = Uri.parse(
                                    "geo:${order.deliveryLat},${order.deliveryLng}?q=${order.deliveryLat},${order.deliveryLng}(${Uri.encode(order.customerName)})"
                                )
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                }.onFailure {
                                    onShowMessage("Tidak ditemukan aplikasi peta untuk navigasi")
                                }
                            }
                        )
                    }
                }
            }
        }

        // Proof Thumbnail Card if attached
        if (proofFullUrl != null) {
            item {
                GlassCard(onClick = { showProofZoom = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = proofFullUrl,
                            imageLoader = PohNetworkProvider.imageLoader,
                            contentDescription = "Bukti pembayaran",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, PohBorderGlass, RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bukti Pembayaran Terlampir", style = MaterialTheme.typography.titleSmall, color = PohTextPrimary)
                            Text("Ketuk untuk melihat & memperbesar bukti", style = MaterialTheme.typography.bodySmall, color = PohMint)
                        }
                        Icon(PohIcons.ZoomIn, contentDescription = "Perbesar", tint = PohMint, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Order Items Card
        item {
            GlassCard {
                Text("Rincian Pesanan", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                order.items.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.qty}x ${item.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PohTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!item.notes.isNullOrBlank()) {
                                Text(
                                    text = "Catatan: ${item.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohTextMuted
                                )
                            }
                        }
                        Text(
                            text = formatRupiah((item.price.toLong()) * item.qty),
                            style = MonoMetricSmall,
                            color = PohTextSecondary
                        )
                    }
                    if (idx < order.items.lastIndex) {
                        HorizontalDivider(color = PohBorderSubtle)
                    }
                }

                if (!order.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassInnerBox {
                        Text(
                            text = "Catatan Pelanggan: ${order.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PohMint
                        )
                    }
                }

                if (!order.rejectReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassInnerBox {
                        Text(
                            text = "Alasan Dibatalkan: ${order.rejectReason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PohDanger
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PohBorderGlass)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Subtotal", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                    Text(formatRupiah(order.subtotal.toLong()), style = MonoMetricLarge, color = PohMint)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassPrimaryButton(
                        text = "Cetak Struk",
                        icon = PohIcons.Printer,
                        modifier = Modifier.weight(1f),
                        tag = "print_receipt_button",
                        onClick = {
                            PohPrintHelper.printOrderReceipt(
                                context = context,
                                storeProfile = storeProfile,
                                order = order,
                                onError = onShowMessage
                            )
                        }
                    )
                    GlassOutlinedButton(
                        text = "Bagikan",
                        icon = PohIcons.Send,
                        tint = PohMint,
                        modifier = Modifier.weight(1f),
                        tag = "share_receipt_button",
                        onClick = {
                            val receiptText = PohPrintHelper.buildOrderReceiptText(storeProfile, order)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                setType("text/plain")
                                putExtra(Intent.EXTRA_SUBJECT, "Struk Pesanan ${order.code}")
                                putExtra(Intent.EXTRA_TEXT, receiptText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Struk Pesanan"))
                            }.onFailure {
                                onShowMessage("Gagal membuka menu bagikan")
                            }
                        }
                    )
                }
            }
        }

        // Strict Server State-Machine Status Panel
        item {
            GlassCard(modifier = Modifier.animateContentSize()) {
                Text("Ubah Status Pesanan", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                if (allowedNext.isEmpty()) {
                    Text(
                        text = "Pesanan berada pada status akhir (${status.label}) dan tidak dapat diubah lagi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                } else {
                    Text(
                        text = "Transisi status yang valid dari ${status.label}:",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allowedNext.forEach { nextStatus ->
                            val (c, bg) = orderStatusStyle(nextStatus)
                            Surface(
                                onClick = {
                                    if (nextStatus == OrderStatus.DIBATALKAN) {
                                        cancelReason = ""
                                        showCancelDialog = true
                                    } else {
                                        onUpdateStatus(nextStatus, null)
                                    }
                                },
                                enabled = !isMutating,
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(1.dp, c.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("change_status_${nextStatus.apiValue.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (nextStatus == OrderStatus.DIBATALKAN) PohIcons.X else PohIcons.Check,
                                        contentDescription = null,
                                        tint = c,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (nextStatus == OrderStatus.DIBATALKAN) "Batalkan" else "Ubah ke ${nextStatus.label}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = c,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
        SubScreenTopBar(
            title = order.code,
            subtitle = "${order.customerName} • ${formatIsoToWib(order.createdAt)}",
            onBack = onBack,
            isScrolled = detailScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
            trailing = {
                StatusPill(text = status.label, color = statusColor, backgroundColor = statusBg)
            }
        )
        GlassOverlayLoadingBar(
            visible = isMutating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = PohSurfaceElevated,
            titleContentColor = PohTextPrimary,
            textContentColor = PohTextSecondary,
            title = { Text("Batalkan Pesanan ${order.code}?") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Stok produk yang terpotong akan dikembalikan otomatis oleh server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                    GlassTextField(
                        value = cancelReason,
                        onValueChange = { if (it.length <= 300) cancelReason = it },
                        label = "Alasan Pembatalan (opsional, maks 300)",
                        placeholder = "Kosongkan untuk 'Dibatalkan admin'",
                        singleLine = false,
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                GlassPrimaryButton(
                    text = "Batalkan Pesanan",
                    icon = PohIcons.X,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    onClick = {
                        showCancelDialog = false
                        onUpdateStatus(OrderStatus.DIBATALKAN, cancelReason)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Kembali", color = PohTextSecondary)
                }
            }
        )
    }

    if (showProofZoom && proofFullUrl != null) {
        ZoomableNetworkProofDialog(
            title = "Bukti Bayar ${order.code}",
            subtitle = "${order.paymentMethod} • ${formatRupiah(order.subtotal.toLong())}",
            imageUrl = proofFullUrl,
            onDismiss = { showProofZoom = false }
        )
    }
}
