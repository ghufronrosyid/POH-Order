package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.model.ApiErrorResponse
import com.example.data.model.BillingResponse
import com.example.data.model.CategoryNameRequest
import com.example.data.model.ChangePasswordRequest
import com.example.data.model.DeleteSuperadminLeadRequest
import com.example.data.model.ChatMessagesResponse
import com.example.data.model.ChatSessionsResponse
import com.example.data.model.CreateFaqRequest
import com.example.data.model.CreateProductRequest
import com.example.data.model.DashboardStatsResponse
import com.example.data.model.FaqSuggestionActionRequest
import com.example.data.model.FaqSuggestionsResponse
import com.example.data.model.FaqsListResponse
import com.example.data.model.LaporanResponse
import com.example.data.model.LoginRequest
import com.example.data.model.LoginResponse
import com.example.data.model.MarkNotificationsReadRequest
import com.example.data.model.MarkSuperadminNotificationReadRequest
import com.example.data.model.NotificationsResponse
import com.example.data.model.OkResponse
import com.example.data.model.OrderTypesResponse
import com.example.data.model.OrdersListResponse
import com.example.data.model.PaymentSettings
import com.example.data.model.ProductsListResponse
import com.example.data.model.RecheckSuperadminInvoiceResponse
import com.example.data.model.SuperadminInvoicesResponse
import com.example.data.model.SuperadminLeadsResponse
import com.example.data.model.SuperadminNotificationsResponse
import com.example.data.model.SuperadminProfileResponse
import com.example.data.model.SuperadminStatsResponse
import com.example.data.model.SuperadminTenantsResponse
import com.example.data.model.TenantProfile
import com.example.data.model.UpdateOrderStatusRequest
import com.example.data.model.UpdateSuperadminInvoiceRequest
import com.example.data.model.UpdateSuperadminInvoiceResponse
import com.example.data.model.UpdateSuperadminLeadRequest
import com.example.data.model.UpdateSuperadminProfileRequest
import com.example.data.model.UpdateSuperadminTenantRequest
import com.example.data.model.UpdateSuperadminTenantResponse
import com.example.data.model.UpdateOrderTypesRequest
import com.example.data.model.UpdateOrderTypesResponse
import com.example.data.network.PohNetworkProvider
import com.example.data.network.PohOrderApiService
import com.example.fcm.PohFcmManager
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import com.squareup.moshi.JsonEncodingException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

/**
 * Real-backend repository communicating directly with https://order.mazpoh.site/api/
 * Parses server `{ "error": "..." }` messages verbatim and uses persistent session cookies.
 */
class PohOrderRepository(
    private val api: PohOrderApiService = PohNetworkProvider.apiService
) {

    private val errorAdapter by lazy {
        PohNetworkProvider.moshi.adapter(ApiErrorResponse::class.java)
    }

    private suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Respons server kosong", response.code())
                }
            } else {
                val rawError = response.errorBody()?.string()
                val parsedMessage = try {
                    if (!rawError.isNullOrBlank()) errorAdapter.fromJson(rawError)?.error else null
                } catch (_: Exception) {
                    null
                }
                val fallback = when (response.code()) {
                    401 -> "Sesi berakhir, silakan login kembali"
                    403 -> "Akses ditolak"
                    404 -> "Data tidak ditemukan"
                    409 -> "Konflik status data, silakan muat ulang"
                    429 -> "Terlalu banyak percobaan, coba lagi nanti"
                    502 -> "Gagal menghubungi layanan eksternal"
                    else -> "Terjadi kesalahan server (${response.code()})"
                }
                ApiResult.Error(parsedMessage?.takeIf { it.isNotBlank() } ?: fallback, response.code())
            }
        } catch (_: JsonEncodingException) {
            // S1: JsonDataException (subclass JsonEncodingException) adalah
            // kesalahan PARSE respons server, bukan gangguan jaringan —
            // jangan laporkan sebagai "gagal terhubung".
            ApiResult.Error("Respons server tidak dapat dibaca. Silakan coba lagi nanti.")
        } catch (e: CancellationException) {
            // AN-S1: CancellationException (subclass Exception) JANGAN ditelan
            // jadi Error biasa — pembatalan (timeout withTimeoutOrNull,
            // ganti filter, dsb.) harus merambat agar pemanggil bisa
            // membedakan "dibatalkan" dari "gagal", dan pesan timeout
            // "Koneksi lambat..." dari ViewModel bisa tampil.
            throw e
        } catch (_: IOException) {
            ApiResult.Error("Gagal terhubung ke server. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }
    }

    fun hasActiveSession(): Boolean = PohNetworkProvider.cookieJar.hasValidSessionCookie()

    fun authRoleHint(): String? = PohNetworkProvider.cookieJar.authRoleHint()

    fun rememberAuthRole(role: String) {
        PohNetworkProvider.cookieJar.saveAuthRoleHint(role)
    }

    fun clearLocalSession() {
        PohFcmManager.resetSessionSyncFlag()
        PohNetworkProvider.cookieJar.clearCookies()
    }

    // --- Auth ---
    suspend fun login(
        email: String,
        password: String,
        superadminMode: Boolean = false
    ): ApiResult<LoginResponse> {
        val result = safeCall { api.login(LoginRequest(email.trim(), password)) }
        if (result is ApiResult.Success) {
            val role = result.data.role
            val expectedRole = if (superadminMode) "SUPERADMIN" else "TENANT_ADMIN"
            if (role != expectedRole) {
                // Mode login harus cocok dengan role dari server. Sesi yang
                // terlanjur dibuat langsung dicabut agar tidak nyangkut di
                // dashboard yang salah.
                runCatching { api.logout() }
                clearLocalSession()
                return ApiResult.Error(
                    if (superadminMode) {
                        "Akun ini bukan superadmin"
                    } else if (role == "SUPERADMIN") {
                        "Akun ini superadmin, gunakan mode superadmin"
                    } else {
                        "Role akun tidak diizinkan untuk aplikasi admin toko"
                    },
                    403
                )
            }
            rememberAuthRole(expectedRole)
        }
        return result
    }

    suspend fun logout(): ApiResult<OkResponse> {
        if (authRoleHint() != "SUPERADMIN") {
            PohFcmManager.unregisterTokenBeforeLogout()
        }
        val res = safeCall { api.logout() }
        clearLocalSession()
        return res
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): ApiResult<OkResponse> {
        val res = safeCall { api.changePassword(ChangePasswordRequest(currentPassword, newPassword)) }
        if (res is ApiResult.Success) {
            clearLocalSession()
        }
        return res
    }

    // --- Superadmin native ---
    suspend fun getSuperadminProfile(): ApiResult<SuperadminProfileResponse> =
        safeCall { api.getSuperadminProfile() }

    suspend fun updateSuperadminProfile(
        name: String,
        email: String
    ): ApiResult<SuperadminProfileResponse> = safeCall {
        api.updateSuperadminProfile(UpdateSuperadminProfileRequest(name.trim(), email.trim()))
    }

    suspend fun changeSuperadminPassword(
        currentPassword: String,
        newPassword: String
    ): ApiResult<OkResponse> {
        val res = safeCall {
            api.changeSuperadminPassword(ChangePasswordRequest(currentPassword, newPassword))
        }
        if (res is ApiResult.Success) {
            clearLocalSession()
        }
        return res
    }

    suspend fun getSuperadminStats(): ApiResult<SuperadminStatsResponse> =
        safeCall { api.getSuperadminStats() }

    suspend fun getSuperadminTenants(): ApiResult<SuperadminTenantsResponse> =
        safeCall { api.getSuperadminTenants(page = 1, limit = 100) }

    suspend fun updateSuperadminTenant(
        tenantId: String,
        status: String? = null,
        packageName: String? = null,
        action: String? = null
    ): ApiResult<UpdateSuperadminTenantResponse> = safeCall {
        api.updateSuperadminTenant(
            tenantId,
            UpdateSuperadminTenantRequest(
                status = status,
                packageName = packageName,
                action = action
            )
        )
    }

    suspend fun getSuperadminInvoices(
        period: String? = null
    ): ApiResult<SuperadminInvoicesResponse> =
        safeCall { api.getSuperadminInvoices(period = period, page = 1, limit = 100) }

    suspend fun updateSuperadminInvoice(
        invoiceId: String,
        status: String
    ): ApiResult<UpdateSuperadminInvoiceResponse> = safeCall {
        api.updateSuperadminInvoice(invoiceId, UpdateSuperadminInvoiceRequest(status))
    }

    suspend fun recheckSuperadminInvoice(
        invoiceId: String
    ): ApiResult<RecheckSuperadminInvoiceResponse> =
        safeCall { api.recheckSuperadminInvoice(invoiceId) }

    suspend fun getSuperadminNotifications(): ApiResult<SuperadminNotificationsResponse> =
        safeCall { api.getSuperadminNotifications() }

    suspend fun markSuperadminNotificationsRead(
        id: String? = null
    ): ApiResult<OkResponse> = safeCall {
        api.markSuperadminNotificationsRead(MarkSuperadminNotificationReadRequest(id))
    }

    suspend fun getSuperadminLeads(): ApiResult<SuperadminLeadsResponse> =
        safeCall { api.getSuperadminLeads() }

    suspend fun updateSuperadminLead(
        id: String,
        status: String
    ): ApiResult<OkResponse> = safeCall {
        api.updateSuperadminLead(UpdateSuperadminLeadRequest(id, status))
    }

    suspend fun deleteSuperadminLead(id: String): ApiResult<OkResponse> =
        safeCall { api.deleteSuperadminLead(DeleteSuperadminLeadRequest(id)) }

    // --- Ringkasan ---
    suspend fun getStats(days: Int = 7): ApiResult<DashboardStatsResponse> =
        safeCall { api.getStats(days.coerceIn(1, 90)) }

    // --- Pesanan & Verifikasi ---
    suspend fun getOrders(status: String? = null, limit: Int = 100): ApiResult<OrdersListResponse> =
        safeCall { api.getOrders(status = status, limit = limit.coerceIn(1, 500)) }

    suspend fun updateOrderStatus(
        orderId: String,
        status: String,
        rejectReason: String? = null
    ): ApiResult<OkResponse> = safeCall {
        api.updateOrderStatus(
            orderId = orderId,
            body = UpdateOrderStatusRequest(
                status = status,
                rejectReason = rejectReason?.trim()?.take(300)?.takeIf { it.isNotEmpty() }
            )
        )
    }

    // --- Produk & Kategori ---
    suspend fun getProducts(page: Int = 1, limit: Int = 100): ApiResult<ProductsListResponse> =
        safeCall { api.getProducts(page, limit) }

    suspend fun uploadImage(context: Context, uri: Uri): ApiResult<String> {
        val partResult = PohNetworkProvider.buildImagePart(context, uri, "file")
        val part = partResult.getOrElse { err ->
            return ApiResult.Error(err.message ?: "Gagal memproses gambar")
        }
        return when (val res = safeCall { api.uploadImage(part) }) {
            is ApiResult.Success -> {
                val url = res.data.url
                if (!url.isNullOrBlank()) ApiResult.Success(url)
                else ApiResult.Error("URL gambar tidak diterima dari server")
            }
            is ApiResult.Error -> res
        }
    }

    suspend fun createProduct(req: CreateProductRequest): ApiResult<OkResponse> =
        safeCall { api.createProduct(req) }

    suspend fun updateProduct(productId: String, fields: Map<String, Any?>): ApiResult<OkResponse> =
        safeCall { api.updateProduct(productId, PohNetworkProvider.toPatchJsonBody(fields)) }

    suspend fun deleteProduct(productId: String): ApiResult<OkResponse> =
        safeCall { api.deleteProduct(productId) }

    suspend fun createCategory(name: String): ApiResult<OkResponse> =
        safeCall { api.createCategory(CategoryNameRequest(name.trim())) }

    suspend fun updateCategory(categoryId: String, name: String): ApiResult<OkResponse> =
        safeCall { api.updateCategory(categoryId, CategoryNameRequest(name.trim())) }

    suspend fun deleteCategory(categoryId: String): ApiResult<OkResponse> =
        safeCall { api.deleteCategory(categoryId) }

    // --- Chat & FAQ ---
    suspend fun getChatSessions(page: Int = 1, limit: Int = 100): ApiResult<ChatSessionsResponse> =
        safeCall { api.getChatSessions(page, limit) }

    suspend fun getChatMessages(sessionId: String): ApiResult<ChatMessagesResponse> =
        safeCall { api.getChatMessages(sessionId) }

    suspend fun deleteChatSession(sessionId: String): ApiResult<OkResponse> =
        safeCall { api.deleteChatSession(sessionId) }

    suspend fun getFaqs(page: Int = 1, limit: Int = 100): ApiResult<FaqsListResponse> =
        safeCall { api.getFaqs(page, limit) }

    suspend fun createFaq(question: String, answer: String): ApiResult<OkResponse> {
        return when (val res = safeCall { api.createFaq(CreateFaqRequest(question.trim(), answer.trim())) }) {
            is ApiResult.Success -> ApiResult.Success(OkResponse(ok = true, id = res.data.faq?.id))
            is ApiResult.Error -> res
        }
    }

    suspend fun updateFaq(faqId: String, fields: Map<String, Any?>): ApiResult<OkResponse> {
        return when (val res = safeCall { api.updateFaq(faqId, PohNetworkProvider.toPatchJsonBody(fields)) }) {
            is ApiResult.Success -> ApiResult.Success(OkResponse(ok = true, id = res.data.faq?.id))
            is ApiResult.Error -> res
        }
    }

    suspend fun deleteFaq(faqId: String): ApiResult<OkResponse> =
        safeCall { api.deleteFaq(faqId) }

    suspend fun getFaqSuggestions(): ApiResult<FaqSuggestionsResponse> =
        safeCall { api.getFaqSuggestions() }

    suspend fun approveFaqSuggestion(
        suggestionId: String,
        answer: String,
        question: String?
    ): ApiResult<OkResponse> = safeCall {
        api.actionFaqSuggestion(
            suggestionId = suggestionId,
            body = FaqSuggestionActionRequest(
                action = "approve",
                answer = answer.trim(),
                question = question?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun rejectFaqSuggestion(suggestionId: String): ApiResult<OkResponse> = safeCall {
        api.actionFaqSuggestion(
            suggestionId = suggestionId,
            body = FaqSuggestionActionRequest(action = "reject")
        )
    }

    // --- Profil Toko & Pengaturan ---
    suspend fun getPengaturan(): ApiResult<TenantProfile> =
        safeCall { api.getPengaturan() }

    suspend fun updatePengaturan(fields: Map<String, Any?>): ApiResult<OkResponse> =
        safeCall { api.updatePengaturan(PohNetworkProvider.toPatchJsonBody(fields)) }

    suspend fun testTelegram(): ApiResult<OkResponse> =
        safeCall { api.testTelegram() }

    // --- Pembayaran ---
    suspend fun getPaymentSettings(): ApiResult<PaymentSettings> =
        safeCall { api.getPaymentSettings() }

    suspend fun updatePaymentSettings(settings: PaymentSettings): ApiResult<OkResponse> =
        safeCall {
            api.updatePaymentSettings(
                PohNetworkProvider.toJsonBodyWithNulls(settings, PaymentSettings::class.java)
            )
        }

    // --- Tipe Pesanan ---
    suspend fun getOrderTypes(): ApiResult<OrderTypesResponse> =
        safeCall { api.getOrderTypes() }

    suspend fun updateOrderTypes(orderTypes: List<String>): ApiResult<UpdateOrderTypesResponse> =
        safeCall { api.updateOrderTypes(UpdateOrderTypesRequest(orderTypes)) }

    // --- Laporan ---
    suspend fun getLaporan(range: String, page: Int = 1, limit: Int = 500): ApiResult<LaporanResponse> =
        safeCall { api.getLaporan(range, page, limit) }

    // --- Tagihan ---
    suspend fun getBilling(page: Int = 1, limit: Int = 100): ApiResult<BillingResponse> =
        safeCall { api.getBilling(page, limit) }

    suspend fun uploadBillingProof(context: Context, invoiceId: String, uri: Uri): ApiResult<String> {
        val partResult = PohNetworkProvider.buildImagePart(context, uri, "proof")
        val proofPart = partResult.getOrElse { err ->
            return ApiResult.Error(err.message ?: "Gagal memproses bukti bayar")
        }
        val invoiceIdBody = invoiceId.toRequestBody("text/plain".toMediaType())
        return when (val res = safeCall { api.uploadBillingProof(invoiceIdBody, proofPart) }) {
            is ApiResult.Success -> ApiResult.Success(res.data.url.orEmpty())
            is ApiResult.Error -> res
        }
    }

    // --- Notifikasi ---
    suspend fun getNotifications(): ApiResult<NotificationsResponse> =
        safeCall { api.getNotifications() }

    suspend fun markAllNotificationsRead(): ApiResult<OkResponse> =
        safeCall { api.markNotificationsRead(MarkNotificationsReadRequest(all = true)) }

    suspend fun markNotificationsRead(ids: List<String>): ApiResult<OkResponse> =
        safeCall { api.markNotificationsRead(MarkNotificationsReadRequest(ids = ids.take(100))) }
}
