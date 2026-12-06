package com.example.data.model

import com.squareup.moshi.Json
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
/** Pagination yang dikirim server di billing / laporan / faqs / products / chats:
 *  `{ "page": 1, "limit": 100, "hasMore": false }`. */
data class PaginationInfo(
    val page: Int = 1,
    val limit: Int = 100,
    val hasMore: Boolean = false
)

data class ApiErrorResponse(
    val error: String? = null
)

data class OkResponse(
    val ok: Boolean = false,
    val id: String? = null
)

data class UploadImageResponse(
    val ok: Boolean = false,
    val url: String? = null
)

// ============================================================================
// Auth DTOs
// ============================================================================
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val ok: Boolean = false,
    val role: String? = null,
    val redirect: String? = null
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

// ============================================================================
// Dashboard / Stats DTOs (GET admin/stats)
// ============================================================================
data class RecentOrderDto(
    val id: String,
    val code: String = "",
    val customerName: String = "",
    val subtotal: Long = 0L,
    val status: String = "BARU",
    val createdAt: String = ""
)

data class DailyOmzetDto(
    val day: String = "",
    val total: Long = 0L,
    val count: Int = 0
)

data class TopProductStatDto(
    val name: String = "",
    val qty: Int = 0,
    val omzet: Long = 0L
)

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
data class ProofResult(
    val nominal: String = "-",
    val tanggal: String = "-",
    val penerima: String = "-",
    val flag: String = "",
    val catatan: String = ""
)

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

data class OrdersListResponse(
    val orders: List<Order> = emptyList(),
    val counts: Map<String, Int> = emptyMap()
)

data class UpdateOrderStatusRequest(
    val status: String,
    val rejectReason: String? = null
)

// ============================================================================
// Products & Categories DTOs
// ============================================================================
data class Category(
    val id: String,
    val tenantId: String = "",
    val name: String = "",
    val sortOrder: Int = 0
)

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

/** Pagination khusus GET admin/products — server mengirim dua flag terpisah. */
data class ProductsPaginationInfo(
    val page: Int = 1,
    val limit: Int = 100,
    val categoriesHasMore: Boolean = false,
    val productsHasMore: Boolean = false
)

data class ProductsListResponse(
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val pagination: ProductsPaginationInfo = ProductsPaginationInfo()
)

data class CreateProductRequest(
    val name: String,
    val description: String? = null,
    val price: Int,
    val categoryId: String? = null,
    val stock: Int? = null,
    val isActive: Boolean = true,
    val imageUrl: String? = null
)

data class CategoryNameRequest(
    val name: String
)

// ============================================================================
// Chat / FAQ / AI Suggestions DTOs
// ============================================================================
data class ChatSession(
    val sessionId: String,
    val lastMsg: String = "",
    val count: Int = 0
)

data class ChatSessionsResponse(
    val sessions: List<ChatSession> = emptyList(),
    val pagination: PaginationInfo = PaginationInfo()
)

data class ChatMessage(
    val role: String = "user",
    val message: String = "",
    val createdAt: String = ""
)

data class ChatMessagesResponse(
    val messages: List<ChatMessage> = emptyList()
)

data class Faq(
    val id: String,
    val tenantId: String = "",
    val question: String = "",
    val answer: String = "",
    val source: String = "MANUAL",
    val isActive: Boolean = true,
    val createdAt: String = ""
)

data class FaqsListResponse(
    val faqs: List<Faq> = emptyList(),
    val pagination: PaginationInfo = PaginationInfo()
)

data class FaqSingleResponse(
    val faq: Faq? = null
)

data class CreateFaqRequest(
    val question: String,
    val answer: String
)

data class FaqSuggestion(
    val id: String,
    val tenantId: String = "",
    val question: String = "",
    val aiReply: String = "",
    val status: String = "PENDING",
    val createdAt: String = ""
)

data class FaqSuggestionsResponse(
    val suggestions: List<FaqSuggestion> = emptyList()
)

data class FaqSuggestionActionRequest(
    val action: String, // "approve" or "reject"
    val answer: String? = null,
    val question: String? = null
)

// ============================================================================
// Tenant Profile / Pengaturan DTOs
// ============================================================================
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
data class BankAccount(
    val bank: String = "",
    val number: String = "",
    val holder: String = ""
)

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
data class OrderTypesResponse(
    val orderTypes: List<String> = emptyList(),
    val dineInSupported: Boolean = true
)

data class UpdateOrderTypesRequest(
    val orderTypes: List<String>
)

data class UpdateOrderTypesResponse(
    val ok: Boolean = false,
    val orderTypes: List<String> = emptyList()
)

// ============================================================================
// Reports DTOs (GET admin/laporan)
// ============================================================================
data class ReportPeriodeDto(
    val mulai: String = "",
    val sampai: String = ""
)

data class ReportRingkasanDto(
    val omzet: Long = 0L,
    val pesanan: Int = 0,
    val rataRata: Long = 0L
)

data class ReportPerHariDto(
    val tanggal: String = "",
    val omzet: Long = 0L,
    val pesanan: Int = 0
)

data class ReportProdukTerlarisDto(
    val nama: String = "",
    val qty: Int = 0,
    val omzet: Long = 0L
)

data class ReportPerMetodeDto(
    val pesanan: Int = 0,
    val omzet: Long = 0L
)

data class ReportRincianDto(
    val id: String = "",
    val code: String = "",
    val customerName: String = "",
    val type: String = "",
    val paymentMethod: String = "",
    val subtotal: Long = 0L,
    val createdAt: String = ""
)

data class LaporanResponse(
    val range: String = "30d",
    val periode: ReportPeriodeDto = ReportPeriodeDto(),
    val ringkasan: ReportRingkasanDto = ReportRingkasanDto(),
    val perHari: List<ReportPerHariDto> = emptyList(),
    val produkTerlaris: List<ReportProdukTerlarisDto> = emptyList(),
    val perMetode: Map<String, ReportPerMetodeDto> = emptyMap(),
    val rincian: List<ReportRincianDto> = emptyList(),
    val pagination: PaginationInfo = PaginationInfo()
)

// ============================================================================
// Billing & Notifications DTOs
// ============================================================================
data class BillingTenantInfo(
    val id: String = "",
    val name: String = "",
    @Json(name = "package") val packageName: String = "",
    val monthlyFee: Long = 0L,
    val status: String = "",
    val trialEndsAt: String? = null,
    val billingSuspended: Boolean = false
)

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

data class BillingResponse(
    val tenant: BillingTenantInfo = BillingTenantInfo(),
    val monthlyFee: Long = 0L,
    val paymentMethods: List<BillingPaymentMethod> = emptyList(),
    val invoices: List<Invoice> = emptyList(),
    val pagination: PaginationInfo = PaginationInfo()
)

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

data class NotificationsResponse(
    val unread: Int = 0,
    val notifications: List<BillingNotification> = emptyList()
)

data class MarkNotificationsReadRequest(
    val all: Boolean? = null,
    val ids: List<String>? = null
)

data class FcmTokenRegisterRequest(
    val token: String,
    val deviceLabel: String
)

data class FcmTokenDeleteRequest(
    val token: String
)

// ============================================================================
// Superadmin DTOs (mode native tersembunyi)
// ============================================================================
enum class SuperadminTab(val label: String) {
    RINGKASAN("Ringkasan"),
    KLIEN("Klien"),
    TAGIHAN("Tagihan"),
    LEADS("Leads"),
    LAINNYA("Lainnya")
}

data class SuperadminUser(
    val id: String = "",
    val name: String = "",
    val email: String = ""
)

data class SuperadminProfileResponse(
    val ok: Boolean = false,
    val user: SuperadminUser = SuperadminUser()
)

data class UpdateSuperadminProfileRequest(
    val name: String,
    val email: String
)

data class SuperadminInvoiceStats(
    val total: Long = 0L,
    val collected: Long = 0L,
    val outstanding: Long = 0L,
    val overdue: Int = 0,
    val unpaid: Int = 0,
    val pendingVerif: Int = 0
)

data class SuperadminDailyStat(
    val date: String = "",
    val count: Int = 0,
    val omzet: Long = 0L
)

data class SuperadminStatsResponse(
    val totalTenants: Int = 0,
    val activeTenants: Int = 0,
    val suspendedTenants: Int = 0,
    val newTenantsThisMonth: Int = 0,
    val totalOrders: Int = 0,
    val totalOmzet: Long = 0L,
    val monthOrders: Int = 0,
    val monthOmzet: Long = 0L,
    val totalUsers: Int = 0,
    val mrr: Long = 0L,
    val period: String = "",
    val invoices: SuperadminInvoiceStats = SuperadminInvoiceStats(),
    val leads: Map<String, Int> = emptyMap(),
    val daily: List<SuperadminDailyStat> = emptyList()
)

data class SuperadminTenant(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    val industry: String = "",
    @Json(name = "package") val packageName: String = "",
    val status: String = "",
    val trialEndsAt: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val monthlyFee: Long? = null,
    val createdAt: String = "",
    val billingSuspended: Boolean = false,
    val orderCount: Int = 0,
    val omzet: Long = 0L,
    val invStatus: String? = null,
    val invAmount: Long? = null,
    val invDueDate: String? = null
)

data class SuperadminTenantsResponse(
    val tenants: List<SuperadminTenant> = emptyList(),
    val total: Int = 0,
    val count: Int = 0,
    val statusCounts: Map<String, Int> = emptyMap(),
    val mrr: Long = 0L,
    val period: String = "",
    val pagination: PaginationInfo = PaginationInfo()
)

data class UpdateSuperadminTenantRequest(
    val status: String? = null,
    @Json(name = "package") val packageName: String? = null,
    val action: String? = null
)

data class UpdateSuperadminTenantResponse(
    val ok: Boolean = false,
    val packageChanged: Boolean = false,
    val monthlyFeeApplied: Boolean = false,
    val trialEndsAt: String? = null
)

data class SuperadminInvoiceReminder(
    val stage: String = "",
    val message: String = "",
    val sentAt: String = ""
)

data class SuperadminInvoice(
    val id: String = "",
    val period: String = "",
    val kind: String = "LANGGANAN",
    val amount: Long = 0L,
    val status: String = "BELUM_LUNAS",
    val dueDate: String = "",
    val paidAt: String? = null,
    val proofUrl: String? = null,
    val aiCheckResult: ProofResult? = null,
    val tenantId: String = "",
    val tenantName: String = "",
    val tenantSlug: String = "",
    val tenantPackage: String = "",
    val tenantStatus: String = "",
    val tenantPhone: String? = null,
    val monthlyFee: Long? = null,
    val overdueDays: Int = 0,
    val lastReminder: SuperadminInvoiceReminder? = null
)

data class SuperadminInvoiceSummary(
    val total: Long = 0L,
    val paid: Long = 0L,
    val outstanding: Long = 0L,
    val unpaidCount: Int = 0
)

data class SuperadminInvoicesResponse(
    val period: String = "",
    val periodLabel: String = "",
    val summary: SuperadminInvoiceSummary = SuperadminInvoiceSummary(),
    val periods: List<String> = emptyList(),
    val invoices: List<SuperadminInvoice> = emptyList(),
    val pagination: PaginationInfo = PaginationInfo()
)

data class UpdateSuperadminInvoiceRequest(
    val status: String
)

data class UpdateSuperadminInvoiceResponse(
    val ok: Boolean = false,
    val reactivated: Boolean = false
)

data class RecheckSuperadminInvoiceResponse(
    val ok: Boolean = false,
    val result: ProofResult? = null,
    val aiFailed: Boolean = false
)

data class SuperadminNotification(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val message: String = "",
    val link: String? = null,
    val readAt: String? = null,
    val createdAt: String = ""
) {
    val isUnread: Boolean get() = readAt.isNullOrBlank()
}

data class SuperadminNotificationsResponse(
    val notifications: List<SuperadminNotification> = emptyList(),
    val unread: Int = 0
)

data class MarkSuperadminNotificationReadRequest(
    val id: String? = null
)

data class SuperadminLead(
    val id: String = "",
    @Json(name = "session_id") val sessionId: String = "",
    val name: String? = null,
    @Json(name = "wa_number") val waNumber: String? = null,
    val email: String? = null,
    @Json(name = "business_type") val businessType: String? = null,
    val summary: String? = null,
    val status: String = "BARU",
    @Json(name = "created_at") val createdAt: String = ""
)

data class SuperadminLeadsResponse(
    val intakes: List<SuperadminLead> = emptyList()
)

data class UpdateSuperadminLeadRequest(
    val id: String,
    val status: String
)

data class DeleteSuperadminLeadRequest(
    val id: String
)
