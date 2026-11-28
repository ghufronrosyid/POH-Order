package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val POH_ORIGIN = "https://order.mazpoh.site"

fun resolvePohImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    val trimmed = path.trim()
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("content://")) {
        return trimmed
    }
    val normalized = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
    return "$POH_ORIGIN$normalized"
}

/**
 * Converts ISO 8601 UTC timestamp from server into WIB (Asia/Jakarta, UTC+7) display string.
 */
fun formatIsoToWib(iso: String?, includeDate: Boolean = true): String {
    if (iso.isNullOrBlank()) return "-"
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )
    var parsed: Date? = null
    for (pattern in patterns) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            parsed = sdf.parse(iso)
            if (parsed != null) break
        } catch (_: Exception) {
        }
    }
    if (parsed == null) return iso
    val outPattern = if (includeDate) "dd MMM yyyy, HH:mm 'WIB'" else "HH:mm 'WIB'"
    val out = SimpleDateFormat(outPattern, Locale("in", "ID")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }
    return out.format(parsed)
}

fun formatIsoDateOnlyWib(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd"
    )
    var parsed: Date? = null
    for (pattern in patterns) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            parsed = sdf.parse(iso)
            if (parsed != null) break
        } catch (_: Exception) {
        }
    }
    if (parsed == null) return iso
    val out = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }
    return out.format(parsed)
}

// ============================================================================
// Navigation Enums
// ============================================================================
enum class BottomTab(val label: String) {
    RINGKASAN("Ringkasan"),
    PESANAN("Pesanan"),
    VERIFIKASI("Verifikasi"),
    PRODUK("Produk"),
    CHAT("Chat"),
    LAINNYA("Lainnya")
}

enum class MoreScreen {
    MENU,
    PROFIL_TOKO,
    PEMBAYARAN,
    TIPE_PESANAN,
    LAPORAN,
    PENGATURAN,
    TAGIHAN
}

// ============================================================================
// Domain Enums matching backend strings
// ============================================================================
enum class OrderStatus(val apiValue: String, val label: String) {
    BARU("BARU", "Baru"),
    MENUNGGU_VERIFIKASI("MENUNGGU_VERIFIKASI", "Verifikasi"),
    DIVERIFIKASI("DIVERIFIKASI", "Diverifikasi"),
    DIPROSES("DIPROSES", "Diproses"),
    SIAP("SIAP", "Siap"),
    SELESAI("SELESAI", "Selesai"),
    DIBATALKAN("DIBATALKAN", "Batal");

    fun allowedNextStatuses(): List<OrderStatus> = when (this) {
        BARU -> listOf(MENUNGGU_VERIFIKASI, DIVERIFIKASI, DIBATALKAN)
        MENUNGGU_VERIFIKASI -> listOf(DIVERIFIKASI, DIBATALKAN)
        DIVERIFIKASI -> listOf(DIPROSES, DIBATALKAN)
        DIPROSES -> listOf(SIAP, DIBATALKAN)
        SIAP -> listOf(SELESAI, DIBATALKAN)
        SELESAI, DIBATALKAN -> emptyList()
    }

    companion object {
        fun fromApi(value: String?): OrderStatus =
            entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: BARU
    }
}

enum class OrderType(val apiValue: String, val label: String) {
    DELIVERY("DELIVERY", "Delivery"),
    PICKUP("PICKUP", "Takeaway"),
    DINE_IN("DINE_IN", "Dine-in");

    companion object {
        fun fromApi(value: String?): OrderType =
            entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: PICKUP
    }
}

enum class AiFlag(val apiValue: String, val label: String) {
    HIJAU("HIJAU", "Cocok"),
    KUNING("KUNING", "Perlu Dicek"),
    MERAH("MERAH", "Bermasalah");

    companion object {
        fun fromApi(value: String?): AiFlag? =
            entries.find { it.apiValue.equals(value, ignoreCase = true) }
    }
}

enum class InvoiceStatus(val apiValue: String, val label: String) {
    BELUM_LUNAS("BELUM_LUNAS", "Belum Lunas"),
    MENUNGGU_VERIFIKASI("MENUNGGU_VERIFIKASI", "Menunggu Verifikasi"),
    LUNAS("LUNAS", "Lunas");

    companion object {
        fun fromApi(value: String?): InvoiceStatus =
            entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: BELUM_LUNAS
    }
}

enum class ChartRange(val days: Int, val label: String, val subtitle: String) {
    HARIAN(7, "7 Hari", "7 hari terakhir"),
    BULANAN(30, "30 Hari", "30 hari terakhir")
}

enum class ReportPeriod(val apiRange: String, val label: String) {
    HARI_INI("hari", "Hari Ini"),
    TUJUH_HARI("7d", "7 Hari"),
    TIGA_PULUH_HARI("30d", "30 Hari"),
    BULAN_INI("bulan", "Bulan Ini")
}

// ============================================================================
// Common API DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class ApiErrorResponse(
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class OkResponse(
    val ok: Boolean = false,
    val id: String? = null
)

@JsonClass(generateAdapter = true)
data class UploadImageResponse(
    val ok: Boolean = false,
    val url: String? = null
)

// ============================================================================
// Auth DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val ok: Boolean = false,
    val role: String? = null,
    val redirect: String? = null
)

@JsonClass(generateAdapter = true)
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

// ============================================================================
// Dashboard / Stats DTOs (GET admin/stats)
// ============================================================================
@JsonClass(generateAdapter = true)
data class RecentOrderDto(
    val id: String,
    val code: String = "",
    val customerName: String = "",
    val subtotal: Long = 0L,
    val status: String = "BARU",
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class DailyOmzetDto(
    val day: String = "",
    val total: Long = 0L,
    val count: Int = 0
)

@JsonClass(generateAdapter = true)
data class TopProductStatDto(
    val name: String = "",
    val qty: Int = 0,
    val omzet: Long = 0L
)

@JsonClass(generateAdapter = true)
data class DashboardStatsResponse(
    val todayCount: Int = 0,
    val todayOmzet: Long = 0L,
    val pendingVerif: Int = 0,
    val activeOrders: Int = 0,
    val tenantName: String = "",
    val tenantSlug: String = "",
    val userName: String = "",
    val recentOrders: List<RecentOrderDto> = emptyList(),
    val dailyOmzet: List<DailyOmzetDto> = emptyList(),
    val topProducts: List<TopProductStatDto> = emptyList()
)

// ============================================================================
// Orders & Verification DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class ProofResult(
    val nominal: String = "-",
    val tanggal: String = "-",
    val penerima: String = "-",
    val flag: String = "",
    val catatan: String = ""
)

@JsonClass(generateAdapter = true)
data class OrderItem(
    val productId: String? = null,
    val name: String = "",
    val price: Int = 0,
    val qty: Int = 1,
    val notes: String? = null,
    val stockDecremented: Boolean? = null,
    val imageUrl: String? = null,
    val description: String? = null,
    val category: String? = null
)

@JsonClass(generateAdapter = true)
data class Order(
    val id: String,
    val tenantId: String = "",
    val code: String = "",
    val customerId: String? = null,
    val customerName: String = "",
    val customerWa: String = "",
    val type: String = "PICKUP",
    val status: String = "BARU",
    val subtotal: Int = 0,
    val notes: String? = null,
    val deliveryAddress: String? = null,
    val deliveryLat: Double? = null,
    val deliveryLng: Double? = null,
    val tableNumber: String? = null,
    val paymentMethod: String = "TUNAI",
    val paymentProofUrl: String? = null,
    val aiCheckResult: ProofResult? = null,
    val verifiedAt: String? = null,
    val verifiedBy: String? = null,
    val rejectReason: String? = null,
    val items: List<OrderItem> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
    val distanceKm: Double? = null
) {
    val statusEnum: OrderStatus get() = OrderStatus.fromApi(status)
    val typeEnum: OrderType get() = OrderType.fromApi(type)
}

@JsonClass(generateAdapter = true)
data class OrdersListResponse(
    val orders: List<Order> = emptyList(),
    val counts: Map<String, Int> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class UpdateOrderStatusRequest(
    val status: String,
    val rejectReason: String? = null
)

// ============================================================================
// Products & Categories DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class Category(
    val id: String,
    val tenantId: String = "",
    val name: String = "",
    val sortOrder: Int = 0
)

@JsonClass(generateAdapter = true)
data class Product(
    val id: String,
    val tenantId: String = "",
    val categoryId: String? = null,
    val name: String = "",
    val description: String? = null,
    val price: Int = 0,
    val imageUrl: String? = null,
    val stock: Int? = null,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@JsonClass(generateAdapter = true)
data class ProductsListResponse(
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CategoriesListResponse(
    val categories: List<Category> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CreateProductRequest(
    val name: String,
    val description: String? = null,
    val price: Int,
    val categoryId: String? = null,
    val stock: Int? = null,
    val isActive: Boolean = true,
    val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class CategoryNameRequest(
    val name: String
)

// ============================================================================
// Chat / FAQ / AI Suggestions DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class ChatSession(
    val sessionId: String,
    val lastMsg: String = "",
    val count: Int = 0
)

@JsonClass(generateAdapter = true)
data class ChatSessionsResponse(
    val sessions: List<ChatSession> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val role: String = "user",
    val message: String = "",
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class ChatMessagesResponse(
    val messages: List<ChatMessage> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Faq(
    val id: String,
    val tenantId: String = "",
    val question: String = "",
    val answer: String = "",
    val source: String = "MANUAL",
    val isActive: Boolean = true,
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class FaqsListResponse(
    val faqs: List<Faq> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FaqSingleResponse(
    val faq: Faq? = null
)

@JsonClass(generateAdapter = true)
data class CreateFaqRequest(
    val question: String,
    val answer: String
)

@JsonClass(generateAdapter = true)
data class FaqSuggestion(
    val id: String,
    val tenantId: String = "",
    val question: String = "",
    val aiReply: String = "",
    val status: String = "PENDING",
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class FaqSuggestionsResponse(
    val suggestions: List<FaqSuggestion> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FaqSuggestionActionRequest(
    val action: String, // "approve" or "reject"
    val answer: String? = null,
    val question: String? = null
)

// ============================================================================
// Tenant Profile / Pengaturan DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class TenantProfile(
    val name: String = "",
    val slug: String = "",
    val logoUrl: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val storeLat: Double? = null,
    val storeLng: Double? = null,
    val deliveryRadiusKm: Double? = null,
    val openTime: String? = null,
    val closeTime: String? = null,
    val manuallyClosed: Boolean = false,
    val telegramChatId: String? = null
)

// ============================================================================
// Payment Settings DTOs (GET / PUT admin/payment-settings)
// ============================================================================
@JsonClass(generateAdapter = true)
data class BankAccount(
    val bank: String = "",
    val number: String = "",
    val holder: String = ""
)

@JsonClass(generateAdapter = true)
data class PaymentSettings(
    val qrisEnabled: Boolean = false,
    val qrisImageUrl: String? = null,
    val transferEnabled: Boolean = false,
    val bankAccounts: List<BankAccount> = emptyList(),
    val tunaiEnabled: Boolean = true,
    val tunaiNote: String = ""
)

// ============================================================================
// Order Types DTOs (GET / PUT admin/order-types)
// ============================================================================
@JsonClass(generateAdapter = true)
data class OrderTypesResponse(
    val orderTypes: List<String> = emptyList(),
    val dineInSupported: Boolean = true
)

@JsonClass(generateAdapter = true)
data class UpdateOrderTypesRequest(
    val orderTypes: List<String>
)

@JsonClass(generateAdapter = true)
data class UpdateOrderTypesResponse(
    val ok: Boolean = false,
    val orderTypes: List<String> = emptyList()
)

// ============================================================================
// Reports DTOs (GET admin/laporan)
// ============================================================================
@JsonClass(generateAdapter = true)
data class ReportPeriodeDto(
    val mulai: String = "",
    val sampai: String = ""
)

@JsonClass(generateAdapter = true)
data class ReportRingkasanDto(
    val omzet: Long = 0L,
    val pesanan: Int = 0,
    val rataRata: Long = 0L
)

@JsonClass(generateAdapter = true)
data class ReportPerHariDto(
    val tanggal: String = "",
    val omzet: Long = 0L,
    val pesanan: Int = 0
)

@JsonClass(generateAdapter = true)
data class ReportProdukTerlarisDto(
    val nama: String = "",
    val qty: Int = 0,
    val omzet: Long = 0L
)

@JsonClass(generateAdapter = true)
data class ReportPerMetodeDto(
    val pesanan: Int = 0,
    val omzet: Long = 0L
)

@JsonClass(generateAdapter = true)
data class ReportRincianDto(
    val id: String = "",
    val code: String = "",
    val customerName: String = "",
    val type: String = "",
    val paymentMethod: String = "",
    val subtotal: Long = 0L,
    val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class LaporanResponse(
    val range: String = "30d",
    val periode: ReportPeriodeDto = ReportPeriodeDto(),
    val ringkasan: ReportRingkasanDto = ReportRingkasanDto(),
    val perHari: List<ReportPerHariDto> = emptyList(),
    val produkTerlaris: List<ReportProdukTerlarisDto> = emptyList(),
    val perMetode: Map<String, ReportPerMetodeDto> = emptyMap(),
    val rincian: List<ReportRincianDto> = emptyList()
)

// ============================================================================
// Billing & Notifications DTOs
// ============================================================================
@JsonClass(generateAdapter = true)
data class BillingTenantInfo(
    val id: String = "",
    val name: String = "",
    @Json(name = "package") val packageName: String = "",
    val monthlyFee: Long = 0L,
    val status: String = "",
    val trialEndsAt: String? = null,
    val billingSuspended: Boolean = false
)

@JsonClass(generateAdapter = true)
data class BillingPaymentMethod(
    val id: String = "",
    val type: String = "", // QRIS | BANK
    val label: String = "",
    val imageUrl: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null,
    val accountHolder: String? = null,
    val instructions: String? = null,
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

@JsonClass(generateAdapter = true)
data class Invoice(
    val id: String,
    val tenantId: String = "",
    val period: String = "",
    val kind: String = "LANGGANAN",
    val amount: Int = 0,
    val status: String = "BELUM_LUNAS",
    val dueDate: String = "",
    val paidAt: String? = null,
    val proofUrl: String? = null,
    val aiCheckResult: ProofResult? = null,
    val note: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
    val periodLabel: String? = null,
    val overdueDays: Int? = null
) {
    val statusEnum: InvoiceStatus get() = InvoiceStatus.fromApi(status)
}

@JsonClass(generateAdapter = true)
data class BillingResponse(
    val tenant: BillingTenantInfo = BillingTenantInfo(),
    val monthlyFee: Long = 0L,
    val packageFees: Map<String, Long> = emptyMap(),
    val paymentMethods: List<BillingPaymentMethod> = emptyList(),
    val invoices: List<Invoice> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BillingNotification(
    val id: String,
    val stage: String = "",
    val message: String = "",
    val readAt: String? = null,
    val sentAt: String = "",
    val period: String = "",
    val amount: Int = 0
) {
    val isUnread: Boolean get() = readAt.isNullOrBlank()
}

@JsonClass(generateAdapter = true)
data class NotificationsResponse(
    val unread: Int = 0,
    val notifications: List<BillingNotification> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MarkNotificationsReadRequest(
    val all: Boolean? = null,
    val ids: List<String>? = null
)
