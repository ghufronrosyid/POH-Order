package com.example.util

import com.example.data.model.LaporanResponse
import com.example.data.model.Order
import com.example.data.model.POH_ORIGIN
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Pure Kotlin utility helpers for store admin operations:
 *  - WhatsApp phone normalization & wa.me deep-link builder
 *  - Storefront URL builder from tenant slug
 *  - Operational time HH:MM validator
 *  - RFC-4180 CSV sales report exporter
 */
object PohAdminUtils {

    private val TIME_HH_MM_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    fun normalizeWhatsAppNumber(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val digits = raw.filter { it.isDigit() }
        if (digits.length < 8) return null
        val normalized = when {
            digits.startsWith("0") -> "62" + digits.drop(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
        return normalized.takeIf { it.length in 9..16 }
    }

    fun buildWhatsAppChatUrl(rawPhone: String?, message: String? = null): String? {
        val normalized = normalizeWhatsAppNumber(rawPhone) ?: return null
        val cleanMsg = message?.trim()?.takeIf { it.isNotEmpty() } ?: return "https://wa.me/$normalized"
        val encoded = URLEncoder.encode(cleanMsg, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return "https://wa.me/$normalized?text=$encoded"
    }

    fun buildOrderWhatsAppTemplate(storeName: String, order: Order): String {
        val safeStore = storeName.ifBlank { "Toko Kami" }
        val customer = order.customerName.ifBlank { "Kak" }
        return "Halo Kak $customer, ini admin $safeStore terkait pesanan *${order.code}* (status: ${order.statusEnum.label}). "
    }

    fun buildStorefrontUrl(slug: String?): String? {
        val clean = slug?.trim()?.trim('/')?.takeIf { it.isNotEmpty() } ?: return null
        return "$POH_ORIGIN/$clean"
    }

    /**
     * Blank string is valid (represents 24-hour open operation). Otherwise must be HH:MM (00:00..23:59).
     */
    fun isValidTimeHhMm(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isEmpty() || TIME_HH_MM_REGEX.matches(trimmed)
    }

    fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }

    fun buildSalesReportCsv(
        storeName: String,
        periodLabel: String,
        periodSubtitle: String,
        laporan: LaporanResponse
    ): String = buildString {
        appendLine("Toko,${csvEscape(storeName.ifBlank { "POH Order" })}")
        appendLine("Periode,${csvEscape("$periodLabel ($periodSubtitle)")}")
        appendLine("Total Omzet,${laporan.ringkasan.omzet}")
        appendLine("Total Pesanan,${laporan.ringkasan.pesanan}")
        appendLine("Rata-rata per Pesanan,${laporan.ringkasan.rataRata}")
        appendLine()

        if (laporan.produkTerlaris.isNotEmpty()) {
            appendLine("Peringkat,Produk,Terjual,Omzet (Rp)")
            laporan.produkTerlaris.forEachIndexed { idx, item ->
                appendLine("${idx + 1},${csvEscape(item.nama)},${item.qty},${item.omzet}")
            }
            appendLine()
        }

        if (laporan.perHari.isNotEmpty()) {
            appendLine("Tanggal,Jumlah Pesanan,Omzet (Rp),Rata-rata (Rp)")
            laporan.perHari.forEach { row ->
                val avg = if (row.pesanan > 0) row.omzet / row.pesanan else 0L
                appendLine("${csvEscape(row.tanggal)},${row.pesanan},${row.omzet},$avg")
            }
        }
    }
}
