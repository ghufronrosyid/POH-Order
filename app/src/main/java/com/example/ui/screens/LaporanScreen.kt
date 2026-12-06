package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ReportPeriod
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassPullToRefresh
import com.example.util.PohAdminUtils
import com.example.util.PohPrintHelper
import androidx.core.content.FileProvider
import java.io.File
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohAlertTone
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohCharcoalDeep
import com.example.ui.theme.PohGlassDialog
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassInset
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SubScreenTopBar
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.formatRupiahCompact
import com.example.ui.theme.rememberIsListScrolled
import com.example.viewmodel.PohAdminUiState

// ============================================================================
// SCREEN 9: LAPORAN (GET admin/laporan?range=hari|7d|30d|bulan)
// ============================================================================
@Composable
fun LaporanScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val laporan = state.laporan
    var showPrintDialog by remember { mutableStateOf(false) }

    val top5 = laporan.produkTerlaris.take(5)
    val maxSold = (top5.maxOfOrNull { it.qty } ?: 1).coerceAtLeast(1)
    val periodSubtitle = if (laporan.periode.mulai.isNotBlank() && laporan.periode.sampai.isNotBlank()) {
        "${laporan.periode.mulai} – ${laporan.periode.sampai}"
    } else {
        state.reportPeriod.label
    }

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPullToRefresh(
            isRefreshing = state.isReportLoading,
            onRefresh = { onSelectPeriod(state.reportPeriod) },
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ReportPeriod.entries) { period ->
                        val selected = period == state.reportPeriod
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) PohTealPrimary else PohGlassFill,
                            animationSpec = tween(180),
                            label = "period_bg_${period.name}"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) PohMint.copy(alpha = 0.72f) else PohBorderGlass,
                            animationSpec = tween(180),
                            label = "period_border_${period.name}"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) PohOnAccent else PohTextSecondary,
                            animationSpec = tween(180),
                            label = "period_text_${period.name}"
                        )
                        Surface(
                            onClick = { onSelectPeriod(period) },
                            shape = RoundedCornerShape(50),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("period_${period.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = period.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textColor,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Summary KPI Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(highlightBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Omzet (${state.reportPeriod.label})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PohTextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(laporan.ringkasan.omzet),
                                    style = MonoMetricLarge,
                                    color = PohMint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GlassIconBadge(icon = PohIcons.Money, tint = PohMint)
                        }
                    }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text("Rata-rata / Pesanan", style = MaterialTheme.typography.labelSmall, color = PohTextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(formatRupiah(laporan.ringkasan.rataRata), style = MonoMetricSmall, color = PohTextPrimary, fontWeight = FontWeight.Bold)
                    }
                    GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text("Total Pesanan", style = MaterialTheme.typography.labelSmall, color = PohTextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${laporan.ringkasan.pesanan}", style = MonoMetricLarge, color = PohTealAccent)
                    }
                }
            }
        }

        // Per Payment Method Breakdown (if available)
        if (laporan.perMetode.isNotEmpty()) {
            item {
                GlassCard {
                    Text("Per Metode Pembayaran", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        laporan.perMetode.forEach { (method, stat) ->
                            GlassInnerBox(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = method,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PohMint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${stat.pesanan} pesanan • ${formatRupiah(stat.omzet)}",
                                        style = MonoMetricSmall,
                                        color = PohTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top 5 Produk Terlaris
        item {
            if (top5.isEmpty() && !state.isReportLoading) {
                GlassEmptyState(
                    icon = PohIcons.Chart,
                    title = "Belum Ada Penjualan",
                    subtitle = "Belum ada data produk terjual pada periode ${state.reportPeriod.label.lowercase()}."
                )
            } else {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Top 5 Produk Terlaris", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                        StatusPill(text = "Terlaris", color = PohMint, icon = PohIcons.Chart)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        top5.forEachIndexed { idx, prod ->
                            val rank = idx + 1
                            val targetFraction = (prod.qty.toFloat() / maxSold.toFloat()).coerceIn(0.15f, 1f)
                            val animatedFraction by animateFloatAsState(
                                targetValue = targetFraction,
                                animationSpec = tween(420),
                                label = "top_prod_bar_$rank"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (rank == 1) PohMint else PohTealPrimary.copy(alpha = 0.28f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$rank",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (rank == 1) PohCharcoalDeep else PohMint,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.nama,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PohTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${prod.qty} terjual",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PohTextMuted
                                        )
                                    }
                                    Text(
                                        text = formatRupiahCompact(prod.omzet),
                                        style = MonoMetricSmall,
                                        color = PohMint,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(PohGlassInset)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedFraction)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Brush.horizontalGradient(listOf(PohTealPrimary, PohMint)))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Table (perHari)
        if (laporan.perHari.isNotEmpty()) {
            item {
                GlassCard {
                    Text("Tabel Harian", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(PohTealPrimary.copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text("Tanggal", style = MaterialTheme.typography.labelSmall, color = PohMint, modifier = Modifier.weight(1.3f))
                        Text("Ord", style = MaterialTheme.typography.labelSmall, color = PohMint, textAlign = TextAlign.End, modifier = Modifier.weight(0.55f))
                        Text("Omzet", style = MaterialTheme.typography.labelSmall, color = PohMint, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                        Text("Rata²", style = MaterialTheme.typography.labelSmall, color = PohMint, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    laporan.perHari.forEachIndexed { idx, row ->
                        val avg = if (row.pesanan > 0) row.omzet / row.pesanan else 0L
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.tanggal,
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextPrimary,
                                modifier = Modifier.weight(1.3f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${row.pesanan}",
                                style = MonoMetricSmall,
                                color = PohTextSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.55f)
                            )
                            Text(
                                text = formatRupiahCompact(row.omzet),
                                style = MonoMetricSmall,
                                color = PohMint,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.1f)
                            )
                            Text(
                                text = formatRupiahCompact(avg),
                                style = MonoMetricSmall,
                                color = PohTextSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.95f)
                            )
                        }
                        if (idx < laporan.perHari.lastIndex) {
                            HorizontalDivider(color = PohBorderSubtle)
                        }
                    }
                }
            }
        }
            }
        }

        SubScreenTopBar(
            title = "Laporan Penjualan",
            subtitle = periodSubtitle,
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
            trailing = {
                GlassPrimaryButton(
                    text = "Cetak",
                    icon = PohIcons.Printer,
                    tag = "print_report_button",
                    onClick = { showPrintDialog = true }
                )
            }
        )
    }

    if (showPrintDialog) {
        val reportText = buildString {
            appendLine("LAPORAN PENJUALAN ${state.displayStoreName.uppercase()}")
            appendLine("Periode: ${state.reportPeriod.label} ($periodSubtitle)")
            appendLine("--------------------------------")
            appendLine("Total Omzet     : ${formatRupiah(laporan.ringkasan.omzet)}")
            appendLine("Total Pesanan   : ${laporan.ringkasan.pesanan}")
            appendLine("Rata-rata/Order : ${formatRupiah(laporan.ringkasan.rataRata)}")
            if (top5.isNotEmpty()) {
                appendLine()
                appendLine("PRODUK TERLARIS:")
                top5.forEachIndexed { i, it ->
                    appendLine("${i + 1}. ${it.nama} (${it.qty}x) - ${formatRupiah(it.omzet)}")
                }
            }
            if (laporan.perHari.isNotEmpty()) {
                appendLine()
                appendLine("RINGKASAN HARIAN:")
                laporan.perHari.take(15).forEach {
                    appendLine("${it.tanggal}: ${it.pesanan} ord • ${formatRupiah(it.omzet)}")
                }
            }
        }

        PohGlassDialog(
            onDismissRequest = { showPrintDialog = false },
            title = "Cetak Laporan ${state.reportPeriod.label}",
            subtitle = periodSubtitle,
            tone = PohAlertTone.BRAND,
            icon = PohIcons.Printer,
            scrollableBody = false,
            tag = "print_report_dialog",
            footerContent = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassOutlinedButton(
                            text = "Bagikan",
                            icon = PohIcons.Send,
                            tint = PohMint,
                            modifier = Modifier.weight(1f),
                            tag = "share_report_text_button",
                            onClick = {
                                showPrintDialog = false
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan ${state.displayStoreName}")
                                    putExtra(Intent.EXTRA_TEXT, reportText)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "Bagikan Laporan"))
                                }.onFailure {
                                    onShowMessage("Gagal membuka menu bagikan")
                                }
                            }
                        )
                        GlassOutlinedButton(
                            text = "Export CSV",
                            icon = PohIcons.Download,
                            tint = PohTealAccent,
                            modifier = Modifier.weight(1f),
                            tag = "export_report_csv_button",
                            onClick = {
                                showPrintDialog = false
                                runCatching {
                                    val csvContent = "\uFEFF" + PohAdminUtils.buildSalesReportCsv(
                                        storeName = state.displayStoreName,
                                        periodLabel = state.reportPeriod.label,
                                        periodSubtitle = periodSubtitle,
                                        laporan = laporan
                                    )
                                    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                                    val safeSlug = state.tenantProfile.slug.ifBlank { "toko" }
                                        .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                    val file = File(exportDir, "Laporan_POH_${safeSlug}_${state.reportPeriod.apiRange}.csv")
                                    file.writeText(csvContent, Charsets.UTF_8)
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file
                                    )
                                    val csvIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_SUBJECT, "Laporan CSV ${state.displayStoreName} (${state.reportPeriod.label})")
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(csvIntent, "Simpan / Bagikan CSV"))
                                }.onFailure {
                                    onShowMessage("Gagal mengekspor laporan CSV")
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassOutlinedButton(
                            text = "Tutup",
                            tint = PohTextSecondary,
                            onClick = { showPrintDialog = false },
                            modifier = Modifier.weight(0.8f)
                        )
                        GlassPrimaryButton(
                            text = "Cetak / PDF",
                            icon = PohIcons.Printer,
                            modifier = Modifier.weight(1.4f),
                            tag = "confirm_print_pdf_button",
                            onClick = {
                                showPrintDialog = false
                                PohPrintHelper.printSalesReport(
                                    context = context,
                                    storeName = state.displayStoreName,
                                    periodLabel = state.reportPeriod.label,
                                    periodSubtitle = periodSubtitle,
                                    laporan = laporan,
                                    onError = onShowMessage
                                )
                            }
                        )
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                GlassInnerBox(modifier = Modifier.fillMaxWidth()) {
                    Text(text = reportText, style = MonoMetricSmall, color = PohTextPrimary)
                }
            }
        }
    }
}
