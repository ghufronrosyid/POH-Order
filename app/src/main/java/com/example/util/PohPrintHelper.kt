package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.LaporanResponse
import com.example.data.model.Order
import com.example.data.model.OrderType
import com.example.data.model.TenantProfile
import com.example.data.model.formatIsoToWib
import com.example.ui.theme.formatRupiah
import java.util.Locale

/**
 * Native Android PrintManager / Save-as-PDF helper for sales reports and order receipts.
 * All dynamic strings are strictly HTML-escaped before rendering into print WebView.
 */
object PohPrintHelper {

    // Hold active WebView reference until print adapter takes ownership so it isn't GC'd mid-load
    private var pendingPrintWebView: WebView? = null

    fun escapeHtml(raw: String): String {
        return buildString(raw.length + 16) {
            for (ch in raw) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(ch)
                }
            }
        }
    }

    fun buildOrderReceiptText(storeProfile: TenantProfile, order: Order): String {
        val storeName = storeProfile.name.ifBlank { "POH Order" }
        val type = order.typeEnum
        return buildString {
            appendLine("===============================")
            appendLine(storeName.uppercase(Locale.getDefault()))
            if (!storeProfile.address.isNullOrBlank()) appendLine(storeProfile.address)
            if (!storeProfile.phone.isNullOrBlank()) appendLine("WA: ${storeProfile.phone}")
            appendLine("===============================")
            appendLine("Kode     : ${order.code}")
            appendLine("Waktu    : ${formatIsoToWib(order.createdAt)}")
            appendLine("Status   : ${order.statusEnum.label}")
            appendLine("Tipe     : ${type.label}")
            when (type) {
                OrderType.DINE_IN -> if (!order.tableNumber.isNullOrBlank()) appendLine("Meja     : ${order.tableNumber}")
                OrderType.DELIVERY -> {
                    if (!order.deliveryAddress.isNullOrBlank()) appendLine("Alamat   : ${order.deliveryAddress}")
                    order.distanceKm?.let { appendLine(String.format(Locale.US, "Jarak    : %.1f km", it)) }
                }
                OrderType.PICKUP -> Unit
            }
            appendLine("Pelanggan: ${order.customerName} (${order.customerWa})")
            appendLine("Bayar    : ${order.paymentMethod}")
            appendLine("-------------------------------")
            order.items.forEach { item ->
                val lineTotal = formatRupiah(item.price.toLong() * item.qty)
                appendLine("${item.qty}x ${item.name}  $lineTotal")
                if (!item.notes.isNullOrBlank()) {
                    appendLine("   Catatan: ${item.notes}")
                }
            }
            if (!order.notes.isNullOrBlank()) {
                appendLine("-------------------------------")
                appendLine("Catatan: ${order.notes}")
            }
            appendLine("-------------------------------")
            appendLine("TOTAL    : ${formatRupiah(order.subtotal.toLong())}")
            appendLine("===============================")
            appendLine("Terima kasih telah memesan!")
        }
    }

    fun printSalesReport(
        context: Context,
        storeName: String,
        periodLabel: String,
        periodSubtitle: String,
        laporan: LaporanResponse,
        onError: (String) -> Unit
    ) {
        val safeStore = escapeHtml(storeName.ifBlank { "POH Order" })
        val safePeriod = escapeHtml(periodLabel)
        val safeSub = escapeHtml(periodSubtitle)

        val topRows = laporan.produkTerlaris.take(5).mapIndexed { index, item ->
            """
            <tr>
                <td>${index + 1}</td>
                <td>${escapeHtml(item.nama)}</td>
                <td class="num">${item.qty}x</td>
                <td class="num">${escapeHtml(formatRupiah(item.omzet))}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        val dailyRows = laporan.perHari.joinToString("\n") { row ->
            val avg = if (row.pesanan > 0) row.omzet / row.pesanan else 0L
            """
            <tr>
                <td>${escapeHtml(row.tanggal)}</td>
                <td class="num">${row.pesanan}</td>
                <td class="num">${escapeHtml(formatRupiah(row.omzet))}</td>
                <td class="num">${escapeHtml(formatRupiah(avg))}</td>
            </tr>
            """.trimIndent()
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8" />
            <style>
                body { font-family: sans-serif; color: #111827; padding: 20px; font-size: 13px; }
                .header { border-bottom: 2px solid #0D9488; padding-bottom: 12px; margin-bottom: 16px; }
                h1 { margin: 0 0 4px 0; font-size: 20px; color: #0F172A; }
                .meta { color: #475569; font-size: 12px; }
                .summary { display: flex; gap: 12px; margin-bottom: 18px; }
                .kpi { flex: 1; border: 1px solid #CBD5E1; border-radius: 10px; padding: 10px 12px; background: #F8FAFC; }
                .kpi-label { font-size: 11px; color: #64748B; text-transform: uppercase; }
                .kpi-val { font-size: 16px; font-weight: 700; color: #0D9488; margin-top: 4px; }
                h2 { font-size: 14px; color: #0F172A; margin: 18px 0 8px 0; }
                table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
                th, td { border-bottom: 1px solid #E2E8F0; padding: 7px 6px; text-align: left; }
                th { background: #F1F5F9; font-size: 11px; color: #334155; text-transform: uppercase; }
                .num { text-align: right; font-variant-numeric: tabular-nums; }
                .footer { margin-top: 24px; font-size: 11px; color: #64748B; text-align: center; border-top: 1px dashed #CBD5E1; padding-top: 10px; }
            </style>
            </head>
            <body>
                <div class="header">
                    <h1>Laporan Penjualan — $safeStore</h1>
                    <div class="meta">Periode: $safePeriod ($safeSub)</div>
                </div>
                <div class="summary">
                    <div class="kpi">
                        <div class="kpi-label">Total Omzet</div>
                        <div class="kpi-val">${escapeHtml(formatRupiah(laporan.ringkasan.omzet))}</div>
                    </div>
                    <div class="kpi">
                        <div class="kpi-label">Total Pesanan</div>
                        <div class="kpi-val">${laporan.ringkasan.pesanan}</div>
                    </div>
                    <div class="kpi">
                        <div class="kpi-label">Rata-rata / Pesanan</div>
                        <div class="kpi-val">${escapeHtml(formatRupiah(laporan.ringkasan.rataRata))}</div>
                    </div>
                </div>
                ${if (topRows.isNotEmpty()) """
                <h2>Top 5 Produk Terlaris</h2>
                <table>
                    <thead><tr><th>#</th><th>Produk</th><th class="num">Terjual</th><th class="num">Omzet</th></tr></thead>
                    <tbody>$topRows</tbody>
                </table>
                """ else ""}
                ${if (dailyRows.isNotEmpty()) """
                <h2>Ringkasan Harian</h2>
                <table>
                    <thead><tr><th>Tanggal</th><th class="num">Pesanan</th><th class="num">Omzet</th><th class="num">Rata-rata</th></tr></thead>
                    <tbody>$dailyRows</tbody>
                </table>
                """ else ""}
                <div class="footer">Dicetak dari POH Order Admin</div>
            </body>
            </html>
        """.trimIndent()

        printHtmlDocument(
            context = context,
            jobName = "Laporan_${storeName.replace(" ", "_")}_$periodLabel",
            html = html,
            onError = onError
        )
    }

    fun printOrderReceipt(
        context: Context,
        storeProfile: TenantProfile,
        order: Order,
        onError: (String) -> Unit
    ) {
        val safeStore = escapeHtml(storeProfile.name.ifBlank { "POH Order" })
        val safeAddr = escapeHtml(storeProfile.address.orEmpty())
        val safeWa = escapeHtml(storeProfile.phone.orEmpty())
        val type = order.typeEnum

        val extraTypeHtml = when (type) {
            OrderType.DINE_IN -> if (!order.tableNumber.isNullOrBlank()) {
                "<div><strong>Meja:</strong> ${escapeHtml(order.tableNumber)}</div>"
            } else ""
            OrderType.DELIVERY -> buildString {
                if (!order.deliveryAddress.isNullOrBlank()) {
                    append("<div><strong>Alamat:</strong> ${escapeHtml(order.deliveryAddress)}</div>")
                }
                order.distanceKm?.let {
                    append(String.format(Locale.US, "<div><strong>Jarak:</strong> %.1f km</div>", it))
                }
            }
            OrderType.PICKUP -> ""
        }

        val itemsHtml = order.items.joinToString("\n") { item ->
            val noteRow = if (!item.notes.isNullOrBlank()) {
                "<div class=\"note\">Catatan: ${escapeHtml(item.notes)}</div>"
            } else ""
            """
            <tr>
                <td>
                    <div>${item.qty}x ${escapeHtml(item.name)}</div>
                    $noteRow
                </td>
                <td class="num">${escapeHtml(formatRupiah(item.price.toLong() * item.qty))}</td>
            </tr>
            """.trimIndent()
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8" />
            <style>
                body { font-family: monospace, sans-serif; color: #111; padding: 16px; max-width: 380px; margin: 0 auto; font-size: 12px; }
                .center { text-align: center; }
                .store { font-size: 16px; font-weight: 700; margin-bottom: 4px; }
                .sub { font-size: 11px; color: #444; }
                .divider { border-top: 1px dashed #666; margin: 10px 0; }
                .meta div { margin: 2px 0; }
                table { width: 100%; border-collapse: collapse; }
                td { padding: 4px 0; vertical-align: top; }
                .num { text-align: right; white-space: nowrap; }
                .note { font-size: 10px; color: #555; padding-left: 10px; }
                .total-row { font-size: 15px; font-weight: 700; display: flex; justify-content: space-between; margin-top: 6px; }
            </style>
            </head>
            <body>
                <div class="center">
                    <div class="store">$safeStore</div>
                    ${if (safeAddr.isNotBlank()) "<div class=\"sub\">$safeAddr</div>" else ""}
                    ${if (safeWa.isNotBlank()) "<div class=\"sub\">WA: $safeWa</div>" else ""}
                </div>
                <div class="divider"></div>
                <div class="meta">
                    <div><strong>Kode:</strong> ${escapeHtml(order.code)}</div>
                    <div><strong>Waktu:</strong> ${escapeHtml(formatIsoToWib(order.createdAt))}</div>
                    <div><strong>Tipe:</strong> ${escapeHtml(type.label)} • ${escapeHtml(order.statusEnum.label)}</div>
                    $extraTypeHtml
                    <div><strong>Pelanggan:</strong> ${escapeHtml(order.customerName)} (${escapeHtml(order.customerWa)})</div>
                    <div><strong>Pembayaran:</strong> ${escapeHtml(order.paymentMethod)}</div>
                </div>
                <div class="divider"></div>
                <table>
                    <tbody>$itemsHtml</tbody>
                </table>
                ${if (!order.notes.isNullOrBlank()) "<div class=\"divider\"></div><div><strong>Catatan:</strong> ${escapeHtml(order.notes)}</div>" else ""}
                <div class="divider"></div>
                <div class="total-row">
                    <span>TOTAL</span>
                    <span>${escapeHtml(formatRupiah(order.subtotal.toLong()))}</span>
                </div>
                <div class="divider"></div>
                <div class="center sub">Terima kasih telah berbelanja!</div>
            </body>
            </html>
        """.trimIndent()

        printHtmlDocument(
            context = context,
            jobName = "Struk_${order.code}",
            html = html,
            onError = onError
        )
    }

    private fun printHtmlDocument(
        context: Context,
        jobName: String,
        html: String,
        onError: (String) -> Unit
    ) {
        runCatching {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: throw IllegalStateException("Layanan cetak tidak tersedia di perangkat ini")

            val webView = WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = true

                    override fun onPageFinished(view: WebView, url: String?) {
                        runCatching {
                            val adapter = view.createPrintDocumentAdapter(jobName)
                            printManager.print(
                                jobName,
                                adapter,
                                PrintAttributes.Builder().build()
                            )
                        }.onFailure {
                            onError("Gagal membuka dialog cetak: ${it.localizedMessage ?: "error"}")
                        }
                        pendingPrintWebView = null
                    }
                }
            }
            pendingPrintWebView = webView
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }.onFailure {
            pendingPrintWebView = null
            onError(it.localizedMessage ?: "Gagal menyiapkan dokumen cetak")
        }
    }
}
