package com.example.data.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import coil.ImageLoader
import com.example.BuildConfig
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import com.example.data.model.BillingResponse
import com.example.data.model.CategoryNameRequest
import com.example.data.model.ChangePasswordRequest
import com.example.data.model.ChatMessagesResponse
import com.example.data.model.ChatSessionsResponse
import com.example.data.model.CreateFaqRequest
import com.example.data.model.CreateProductRequest
import com.example.data.model.DashboardStatsResponse
import com.example.data.model.FaqSingleResponse
import com.example.data.model.FaqSuggestionActionRequest
import com.example.data.model.FaqSuggestionsResponse
import com.example.data.model.FaqsListResponse
import com.example.data.model.FcmTokenDeleteRequest
import com.example.data.model.FcmTokenRegisterRequest
import com.example.data.model.LaporanResponse
import com.example.data.model.LoginRequest
import com.example.data.model.LoginResponse
import com.example.data.model.MarkNotificationsReadRequest
import com.example.data.model.NotificationsResponse
import com.example.data.model.OkResponse
import com.example.data.model.OrderTypesResponse
import com.example.data.model.OrdersListResponse
import com.example.data.model.PaymentSettings
import com.example.data.model.DeleteSuperadminLeadRequest
import com.example.data.model.MarkSuperadminNotificationReadRequest
import com.example.data.model.ProductsListResponse
import com.example.data.model.RecheckSuperadminInvoiceResponse
import com.example.data.model.SuperadminInvoicesResponse
import com.example.data.model.SuperadminLeadsResponse
import com.example.data.model.SuperadminNotificationsResponse
import com.example.data.model.SuperadminProfileResponse
import com.example.data.model.SuperadminStatsResponse
import com.example.data.model.SuperadminTenantsResponse
import com.example.data.model.TenantProfile
import com.example.data.model.UpdateSuperadminInvoiceRequest
import com.example.data.model.UpdateSuperadminInvoiceResponse
import com.example.data.model.UpdateSuperadminLeadRequest
import com.example.data.model.UpdateSuperadminProfileRequest
import com.example.data.model.UpdateSuperadminTenantRequest
import com.example.data.model.UpdateSuperadminTenantResponse
import com.example.data.model.UpdateOrderStatusRequest
import com.example.data.model.UpdateOrderTypesRequest
import com.example.data.model.UpdateOrderTypesResponse
import com.example.data.model.UploadImageResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Complete Retrofit API contract matching https://order.mazpoh.site/api/
 * Uses persistent HttpOnly session cookie (poh_admin_session). No Authorization header.
 */
interface PohOrderApiService {

    // --- Auth & Account ---
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @DELETE("auth/login")
    suspend fun logout(): Response<OkResponse>

    @PATCH("admin/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<OkResponse>

    // --- Ringkasan ---
    @GET("admin/stats")
    suspend fun getStats(@Query("days") days: Int = 7): Response<DashboardStatsResponse>

    // --- Pesanan & Verifikasi ---
    @GET("admin/orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 100
    ): Response<OrdersListResponse>

    @PATCH("admin/orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") orderId: String,
        @Body body: UpdateOrderStatusRequest
    ): Response<OkResponse>

    // --- Produk & Kategori ---
    @GET("admin/products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ProductsListResponse>

    @POST("admin/products")
    suspend fun createProduct(@Body body: CreateProductRequest): Response<OkResponse>

    @PATCH("admin/products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: String,
        @Body body: RequestBody
    ): Response<OkResponse>

    @DELETE("admin/products/{id}")
    suspend fun deleteProduct(@Path("id") productId: String): Response<OkResponse>

    @POST("admin/categories")
    suspend fun createCategory(@Body body: CategoryNameRequest): Response<OkResponse>

    @PATCH("admin/categories/{id}")
    suspend fun updateCategory(
        @Path("id") categoryId: String,
        @Body body: CategoryNameRequest
    ): Response<OkResponse>

    @DELETE("admin/categories/{id}")
    suspend fun deleteCategory(@Path("id") categoryId: String): Response<OkResponse>

    @Multipart
    @POST("admin/upload-image")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part
    ): Response<UploadImageResponse>

    // --- Chat / Konsultasi AI & FAQ ---
    @GET("admin/chats")
    suspend fun getChatSessions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ChatSessionsResponse>

    @GET("admin/chats/{sessionId}")
    suspend fun getChatMessages(
        @Path("sessionId") sessionId: String
    ): Response<ChatMessagesResponse>

    @DELETE("admin/chats/{sessionId}")
    suspend fun deleteChatSession(
        @Path("sessionId") sessionId: String
    ): Response<OkResponse>

    @GET("admin/faqs")
    suspend fun getFaqs(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<FaqsListResponse>

    @POST("admin/faqs")
    suspend fun createFaq(@Body body: CreateFaqRequest): Response<FaqSingleResponse>

    @PATCH("admin/faqs/{id}")
    suspend fun updateFaq(
        @Path("id") faqId: String,
        @Body body: RequestBody
    ): Response<FaqSingleResponse>

    @DELETE("admin/faqs/{id}")
    suspend fun deleteFaq(@Path("id") faqId: String): Response<OkResponse>

    @GET("admin/faq-suggestions")
    suspend fun getFaqSuggestions(): Response<FaqSuggestionsResponse>

    @PATCH("admin/faq-suggestions/{id}")
    suspend fun actionFaqSuggestion(
        @Path("id") suggestionId: String,
        @Body body: FaqSuggestionActionRequest
    ): Response<OkResponse>

    // --- Profil Toko & Pengaturan ---
    @GET("admin/pengaturan")
    suspend fun getPengaturan(): Response<TenantProfile>

    @PATCH("admin/pengaturan")
    suspend fun updatePengaturan(
        @Body body: RequestBody
    ): Response<OkResponse>

    @POST("admin/telegram-test")
    suspend fun testTelegram(): Response<OkResponse>

    // --- Pembayaran ---
    @GET("admin/payment-settings")
    suspend fun getPaymentSettings(): Response<PaymentSettings>

    @PUT("admin/payment-settings")
    suspend fun updatePaymentSettings(@Body body: RequestBody): Response<OkResponse>

    // --- Tipe Pesanan ---
    @GET("admin/order-types")
    suspend fun getOrderTypes(): Response<OrderTypesResponse>

    @PUT("admin/order-types")
    suspend fun updateOrderTypes(@Body body: UpdateOrderTypesRequest): Response<UpdateOrderTypesResponse>

    // --- Laporan ---
    @GET("admin/laporan")
    suspend fun getLaporan(
        @Query("range") range: String = "30d",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 500
    ): Response<LaporanResponse>

    // --- Tagihan ---
    @GET("admin/billing")
    suspend fun getBilling(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<BillingResponse>

    @Multipart
    @POST("admin/billing/proof")
    suspend fun uploadBillingProof(
        @Part("invoiceId") invoiceId: RequestBody,
        @Part proof: MultipartBody.Part
    ): Response<UploadImageResponse>

    // --- Notifikasi ---
    @GET("admin/notifications")
    suspend fun getNotifications(): Response<NotificationsResponse>

    @PATCH("admin/notifications")
    suspend fun markNotificationsRead(@Body body: MarkNotificationsReadRequest): Response<OkResponse>

    // --- Superadmin native ---
    @GET("superadmin/profile")
    suspend fun getSuperadminProfile(): Response<SuperadminProfileResponse>

    @PATCH("superadmin/profile")
    suspend fun updateSuperadminProfile(
        @Body body: UpdateSuperadminProfileRequest
    ): Response<SuperadminProfileResponse>

    @PATCH("superadmin/password")
    suspend fun changeSuperadminPassword(
        @Body body: ChangePasswordRequest
    ): Response<OkResponse>

    @GET("superadmin/stats")
    suspend fun getSuperadminStats(): Response<SuperadminStatsResponse>

    @GET("superadmin/tenants")
    suspend fun getSuperadminTenants(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<SuperadminTenantsResponse>

    @PATCH("superadmin/tenants/{id}")
    suspend fun updateSuperadminTenant(
        @Path("id") tenantId: String,
        @Body body: UpdateSuperadminTenantRequest
    ): Response<UpdateSuperadminTenantResponse>

    @GET("superadmin/invoices")
    suspend fun getSuperadminInvoices(
        @Query("period") period: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<SuperadminInvoicesResponse>

    @PATCH("superadmin/invoices/{id}")
    suspend fun updateSuperadminInvoice(
        @Path("id") invoiceId: String,
        @Body body: UpdateSuperadminInvoiceRequest
    ): Response<UpdateSuperadminInvoiceResponse>

    @POST("superadmin/invoices/{id}/recheck")
    suspend fun recheckSuperadminInvoice(
        @Path("id") invoiceId: String
    ): Response<RecheckSuperadminInvoiceResponse>

    @GET("superadmin/notifications")
    suspend fun getSuperadminNotifications(): Response<SuperadminNotificationsResponse>

    @PATCH("superadmin/notifications")
    suspend fun markSuperadminNotificationsRead(
        @Body body: MarkSuperadminNotificationReadRequest
    ): Response<OkResponse>

    @GET("superadmin/intakes")
    suspend fun getSuperadminLeads(): Response<SuperadminLeadsResponse>

    @PATCH("superadmin/intakes")
    suspend fun updateSuperadminLead(
        @Body body: UpdateSuperadminLeadRequest
    ): Response<OkResponse>

    @HTTP(method = "DELETE", path = "superadmin/intakes", hasBody = true)
    suspend fun deleteSuperadminLead(
        @Body body: DeleteSuperadminLeadRequest
    ): Response<OkResponse>

    // --- FCM Push Token ---
    @POST("admin/fcm-token")
    suspend fun registerFcmToken(@Body body: FcmTokenRegisterRequest): Response<OkResponse>

    @HTTP(method = "DELETE", path = "admin/fcm-token", hasBody = true)
    suspend fun deleteFcmToken(@Body body: FcmTokenDeleteRequest): Response<OkResponse>
}

object PohNetworkProvider {
    const val BASE_URL = "https://order.mazpoh.site/api/"
    private const val MAX_IMAGE_BYTES = 5 * 1024 * 1024 // 5 MB server limit

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    @Volatile
    private var initialized = false

    lateinit var cookieJar: PersistentCookieJar
        private set

    lateinit var okHttpClient: OkHttpClient
        private set

    lateinit var moshi: Moshi
        private set

    lateinit var apiService: PohOrderApiService
        private set

    lateinit var imageLoader: ImageLoader
        private set

    lateinit var mapTileImageLoader: ImageLoader
        private set

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext

        cookieJar = PersistentCookieJar(appContext)

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
        }

        // Global 401 interceptor: clear stored cookie and redirect to login without retrying
        val unauthorizedInterceptor = Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)
            val isLoginCall = request.url.encodedPath.endsWith("/auth/login")
            val isFcmTokenCall = request.url.encodedPath.endsWith("/admin/fcm-token")
            if (response.code == 401 && !isLoginCall && !isFcmTokenCall) {
                cookieJar.clearCookies()
                _unauthorizedEvents.tryEmit(Unit)
            }
            response
        }

        okHttpClient = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .cache(null) // Never cache admin responses (server sends Cache-Control: no-store)
            .addInterceptor(unauthorizedInterceptor)
            .addInterceptor(logging)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        apiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PohOrderApiService::class.java)

        imageLoader = ImageLoader.Builder(appContext)
            .okHttpClient(okHttpClient)
            .build()

        val mapTileClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "POHOrderAdmin/1.0 (Android)")
                    .build()
                chain.proceed(req)
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        mapTileImageLoader = ImageLoader.Builder(appContext)
            .okHttpClient(mapTileClient)
            .crossfade(160)
            .build()

        initialized = true
    }

    /**
     * Reads a picked Content URI into a validated multipart image part (<= 5 MB, JPG/PNG/WebP/GIF).
     * Automatically downsamples and compresses oversized non-GIF camera photos so uploads succeed reliably.
     */
    fun buildImagePart(
        context: Context,
        uri: Uri,
        fieldName: String
    ): Result<MultipartBody.Part> {
        return runCatching {
            val resolver = context.contentResolver
            val originalMime = (resolver.getType(uri) ?: "image/jpeg").lowercase()
            val allowedMimes = setOf("image/jpeg", "image/jpg", "image/png", "image/webp", "image/gif")
            require(originalMime in allowedMimes) {
                "Format gambar harus JPG, PNG, WebP, atau GIF"
            }

            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalArgumentException("Gagal membaca file gambar")

            require(rawBytes.isNotEmpty()) { "File gambar kosong" }

            var fileName = "upload_${System.currentTimeMillis()}.jpg"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val queried = cursor.getString(idx)
                        if (!queried.isNullOrBlank()) fileName = queried
                    }
                }
            }

            var finalBytes = rawBytes
            var finalMime = originalMime

            // Auto-compress oversized non-GIF images (> 1.8 MB or > 5 MB)
            val compressThreshold = 1_800_000
            if (originalMime != "image/gif" && rawBytes.size > compressThreshold) {
                val compressed = compressImageBytes(rawBytes, targetMaxBytes = 4_500_000)
                if (compressed != null && compressed.size < rawBytes.size) {
                    finalBytes = compressed
                    finalMime = "image/jpeg"
                    val baseName = fileName.substringBeforeLast('.', fileName)
                    fileName = "${baseName}.jpg"
                }
            }

            require(finalBytes.size <= MAX_IMAGE_BYTES) {
                "Ukuran gambar masih melebihi batas 5 MB setelah dikompresi"
            }

            val requestBody = finalBytes.toRequestBody(finalMime.toMediaType())
            MultipartBody.Part.createFormData(fieldName, fileName, requestBody)
        }
    }

    private fun compressImageBytes(rawBytes: ByteArray, targetMaxBytes: Int): ByteArray? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            val maxDim = 1600
            var sampleSize = 1
            while ((srcW / sampleSize) > maxDim * 2 || (srcH / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return null

            val longest = max(decoded.width, decoded.height)
            val scaled = if (longest > maxDim) {
                val ratio = maxDim.toFloat() / longest.toFloat()
                val dstW = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
                val dstH = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, dstW, dstH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            try {
                val qualities = intArrayOf(86, 76, 66, 56, 46)
                var bestBytes: ByteArray? = null
                for (q in qualities) {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, q, out)
                    val candidate = out.toByteArray()
                    bestBytes = candidate
                    if (candidate.size <= targetMaxBytes) {
                        return candidate
                    }
                }
                bestBytes
            } finally {
                scaled.recycle()
            }
        }.getOrNull()
    }

    /**
     * Serializes a partial PATCH map preserving explicit `null` values (e.g. clearing
     * stock, deliveryRadiusKm, openTime, closeTime, or telegramChatId on the server).
     */
    fun toPatchJsonBody(fields: Map<String, Any?>): RequestBody {
        val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        val adapter = moshi.adapter<Map<String, Any?>>(mapType).serializeNulls()
        return adapter.toJson(fields).toRequestBody("application/json; charset=utf-8".toMediaType())
    }

    /**
     * Serializes a typed PUT body preserving explicit `null` fields (e.g. PaymentSettings.qrisImageUrl).
     */
    fun <T> toJsonBodyWithNulls(value: T, clazz: Class<T>): RequestBody {
        val adapter = moshi.adapter(clazz).serializeNulls()
        return adapter.toJson(value).toRequestBody("application/json; charset=utf-8".toMediaType())
    }
}
