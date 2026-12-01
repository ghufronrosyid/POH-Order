package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.AiFlag
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.formatIsoToWib
import com.example.data.model.resolvePohImageUrl
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassOverlayLoadingBar
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassPullToRefresh
import com.example.ui.theme.GlassSegmentedControl
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohInfoBg
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohWarning
import com.example.ui.theme.PohWarningBg
import com.example.ui.theme.FixedGlassHeaderTitle
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.StatusPill
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.rememberIsListScrolled
import com.example.viewmodel.PohAdminUiState

@Composable
fun VerifikasiScreen(
    state: PohAdminUiState,
    onRefresh: () -> Unit,
    onSelectStatusTab: (OrderStatus) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit
) {
    var zoomOrder by remember { mutableStateOf<Order?>(null) }
    var rejectTarget by remember { mutableStateOf<Order?>(null) }
    var rejectReasonInput by remember { mutableStateOf("") }

    val tabs = listOf(
        OrderStatus.MENUNGGU_VERIFIKASI,
        OrderStatus.DIVERIFIKASI,
        OrderStatus.DIBATALKAN
    )
    val selectedTabIndex = tabs.indexOf(state.verificationTabStatus).coerceAtLeast(0)

    val pendingCount = state.orderCounts[OrderStatus.MENUNGGU_VERIFIKASI.apiValue] ?: 0
    val verifiedCount = state.orderCounts[OrderStatus.DIVERIFIKASI.apiValue] ?: 0
    val cancelledCount = state.orderCounts[OrderStatus.DIBATALKAN.apiValue] ?: 0
    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPullToRefresh(
            isRefreshing = state.isVerificationsLoading,
            onRefresh = onRefresh,
            indicatorTopPadding = PohTopBarClearance
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

        item {
            GlassSegmentedControl(
                options = listOf(
                    "Menunggu ($pendingCount)",
                    "Diterima ($verifiedCount)",
                    "Ditolak ($cancelledCount)"
                ),
                selectedIndex = selectedTabIndex,
                onSelect = { idx -> onSelectStatusTab(tabs[idx]) }
            )
        }

        if (state.verificationOrders.isEmpty() && !state.isVerificationsLoading) {
            item {
                GlassEmptyState(
                    icon = PohIcons.ShieldCheck,
                    title = "Tidak Ada Antrean",
                    subtitle = "Belum ada pesanan pada tab ${state.verificationTabStatus.label.lowercase()}."
                )
            }
        } else {
            items(state.verificationOrders, key = { it.id }) { order ->
                VerificationOrderCard(
                    order = order,
                    isMutating = state.isMutating,
                    onRefreshAi = onRefresh,
                    onZoomProof = { zoomOrder = order },
                    onApprove = { onApprove(order.id) },
                    onRejectClick = {
                        rejectReasonInput = ""
                        rejectTarget = order
                    }
                )
            }
        }
            }
        }

        FixedGlassTopBar(
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            FixedGlassHeaderTitle(
                title = "Verifikasi Pembayaran",
                subtitle = "$pendingCount bukti menunggu tinjauan admin",
                isScrolled = isScrolled,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            ThemeModeToggleButton(
                buttonSize = 42.dp,
                iconSize = 19.dp,
                tag = "theme_toggle_verifications_button"
            )
        }

        GlassOverlayLoadingBar(
            visible = state.isMutating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    zoomOrder?.let { target ->
        val fullUrl = resolvePohImageUrl(target.paymentProofUrl)
        if (fullUrl != null) {
            ZoomableNetworkProofDialog(
                title = "Bukti Bayar ${target.code}",
                subtitle = "${target.paymentMethod} • ${formatRupiah(target.subtotal.toLong())}",
                imageUrl = fullUrl,
                onDismiss = { zoomOrder = null }
            )
        }
    }

    rejectTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = PohSurfaceElevated,
            titleContentColor = PohTextPrimary,
            textContentColor = PohTextSecondary,
            title = { Text("Tolak Bukti ${target.code}?") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pesanan akan dibatalkan dan stok produk akan dikembalikan otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                    GlassTextField(
                        value = rejectReasonInput,
                        onValueChange = { if (it.length <= 300) rejectReasonInput = it },
                        label = "Alasan Penolakan (maks 300 karakter)",
                        placeholder = "Contoh: Nominal kurang / struk tidak terbaca",
                        singleLine = false,
                        minLines = 2,
                        tag = "reject_reason_input"
                    )
                }
            },
            confirmButton = {
                GlassPrimaryButton(
                    text = "Tolak Bukti",
                    icon = PohIcons.X,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    tag = "confirm_reject_button",
                    onClick = {
                        onReject(target.id, rejectReasonInput)
                        rejectTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) {
                    Text("Batal", color = PohTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun VerificationOrderCard(
    order: Order,
    isMutating: Boolean,
    onRefreshAi: () -> Unit,
    onZoomProof: () -> Unit,
    onApprove: () -> Unit,
    onRejectClick: () -> Unit
) {
    val ai = order.aiCheckResult
    val aiFlag = AiFlag.fromApi(ai?.flag)
    val proofUrl = resolvePohImageUrl(order.paymentProofUrl)
    val canVerify = order.statusEnum == OrderStatus.MENUNGGU_VERIFIKASI || order.statusEnum == OrderStatus.BARU

    GlassCard(
        highlightBorder = canVerify && (aiFlag == AiFlag.KUNING || aiFlag == AiFlag.MERAH)
    ) {
        // Header: Code + AI Badge (null => neutral "Cek AI belum selesai", NEVER red)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.code,
                    style = MonoMetricSmall,
                    color = PohMint,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "${order.customerName} • ${formatIsoToWib(order.createdAt, includeDate = false)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = PohTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            when (aiFlag) {
                AiFlag.HIJAU -> StatusPill(
                    text = "AI: Cocok",
                    color = PohSuccess,
                    backgroundColor = PohSuccessBg,
                    icon = PohIcons.CheckCircle
                )
                AiFlag.KUNING -> StatusPill(
                    text = "AI: Perlu Dicek",
                    color = PohWarning,
                    backgroundColor = PohWarningBg,
                    icon = PohIcons.Alert
                )
                AiFlag.MERAH -> StatusPill(
                    text = "AI: Bermasalah",
                    color = PohDanger,
                    backgroundColor = PohDangerBg,
                    icon = PohIcons.X
                )
                null -> StatusPill(
                    text = "Cek AI belum selesai",
                    color = PohInfo,
                    backgroundColor = PohInfoBg,
                    icon = PohIcons.Clock
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Proof Thumbnail + Order Amount Info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 112.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PohGlassFill)
                    .border(1.dp, PohMint.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .clickable(enabled = proofUrl != null, onClick = onZoomProof)
                    .testTag("zoom_proof_${order.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (proofUrl != null) {
                    AsyncImage(
                        model = proofUrl,
                        imageLoader = PohNetworkProvider.imageLoader,
                        contentDescription = "Bukti transfer ${order.code}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(PohCharcoalBg.copy(alpha = 0.78f))
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(PohIcons.ZoomIn, contentDescription = null, tint = PohMint, modifier = Modifier.size(12.dp))
                            Text("Zoom", style = MaterialTheme.typography.labelSmall, color = PohMint)
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(PohIcons.Card, contentDescription = null, tint = PohTextMuted, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Belum ada\nbukti", style = MaterialTheme.typography.labelSmall, color = PohTextMuted)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = order.paymentMethod,
                    style = MaterialTheme.typography.labelMedium,
                    color = PohTextSecondary
                )
                Text(
                    text = "Tagihan: ${formatRupiah(order.subtotal.toLong())}",
                    style = MonoMetricSmall,
                    color = PohTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (ai != null) {
                    Text(
                        text = "Terbaca AI: ${ai.nominal}",
                        style = MonoMetricSmall,
                        color = when (aiFlag) {
                            AiFlag.HIJAU -> PohSuccess
                            AiFlag.KUNING -> PohWarning
                            AiFlag.MERAH -> PohDanger
                            null -> PohInfo
                        }
                    )
                    if (ai.catatan.isNotBlank()) {
                        Text(
                            text = ai.catatan,
                            style = MaterialTheme.typography.bodySmall,
                            color = PohTextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "Pemeriksaan AI sedang diproses di latar belakang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PohTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Detailed AI Breakdown: Nominal / Tanggal / Penerima
        GlassInnerBox(contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(PohIcons.Bot, contentDescription = null, tint = PohMint, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Analisis AI (Nominal • Tanggal • Penerima)",
                        style = MaterialTheme.typography.labelMedium,
                        color = PohMint
                    )
                }
                if (ai == null) {
                    Surface(
                        onClick = onRefreshAi,
                        shape = RoundedCornerShape(8.dp),
                        color = PohInfoBg,
                        border = BorderStroke(1.dp, PohInfo.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Refresh",
                            style = MaterialTheme.typography.labelSmall,
                            color = PohInfo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (ai != null) {
                AiFieldRow("Nominal", ai.nominal)
                Spacer(modifier = Modifier.height(4.dp))
                AiFieldRow("Tanggal", ai.tanggal)
                Spacer(modifier = Modifier.height(4.dp))
                AiFieldRow("Penerima", ai.penerima)
            } else {
                Text(
                    text = "Cek AI belum selesai — ketuk Refresh untuk memeriksa hasil terbaru atau verifikasi manual secara langsung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }

        if (canVerify) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassOutlinedButton(
                    text = "Tolak",
                    icon = PohIcons.X,
                    tint = PohDanger,
                    onClick = onRejectClick,
                    modifier = Modifier.weight(1f),
                    tag = "reject_btn_${order.id}"
                )
                GlassPrimaryButton(
                    text = "Terima",
                    icon = PohIcons.Check,
                    enabled = !isMutating,
                    containerColor = PohTealPrimary,
                    contentColor = PohTextPrimary,
                    onClick = onApprove,
                    modifier = Modifier.weight(1.2f),
                    tag = "approve_btn_${order.id}"
                )
            }
        } else if (!order.rejectReason.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Alasan ditolak: ${order.rejectReason}",
                style = MaterialTheme.typography.bodySmall,
                color = PohDanger
            )
        } else if (!order.verifiedAt.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Diverifikasi pada ${formatIsoToWib(order.verifiedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = PohSuccess
            )
        }
    }
}

@Composable
private fun AiFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = PohTextMuted)
        Text(
            text = value.ifBlank { "-" },
            style = MonoMetricSmall,
            color = PohTextPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ZoomableNetworkProofDialog(
    title: String,
    subtitle: String,
    imageUrl: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val smoothScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "proof_zoom_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5060B0A))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            offset = if (nextScale > 1f) offset + pan else Offset.Zero
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    imageLoader = PohNetworkProvider.imageLoader,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .graphicsLayer(
                            scaleX = smoothScale,
                            scaleY = smoothScale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PohGlassFill)
                        .border(1.dp, PohBorderGlass, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = PohTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MonoMetricSmall,
                        color = PohMint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = PohGlassFill,
                    border = BorderStroke(1.dp, PohBorderGlass),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_zoom_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PohIcons.X, contentDescription = "Tutup", tint = PohTextPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PohGlassFill)
                    .border(1.dp, PohBorderGlass, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = {
                        scale = (scale - 0.5f).coerceAtLeast(1f)
                        if (scale == 1f) offset = Offset.Zero
                    },
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PohIcons.ZoomOut, contentDescription = "Perkecil", tint = PohMint, modifier = Modifier.size(20.dp))
                    }
                }
                Text("${(scale * 100).toInt()}%", style = MonoMetricSmall, color = PohTextPrimary)
                Surface(
                    onClick = { scale = (scale + 0.5f).coerceAtMost(4f) },
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PohIcons.ZoomIn, contentDescription = "Perbesar", tint = PohMint, modifier = Modifier.size(20.dp))
                    }
                }
                Surface(
                    onClick = {
                        scale = 1f
                        offset = Offset.Zero
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = PohTealPrimary.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        color = PohMint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
