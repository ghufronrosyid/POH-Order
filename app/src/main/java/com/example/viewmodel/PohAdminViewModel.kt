package com.example.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BillingNotification
import com.example.data.model.BillingResponse
import com.example.data.model.BottomTab
import com.example.data.model.Category
import com.example.data.model.ChartRange
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.CreateProductRequest
import com.example.data.model.DashboardStatsResponse
import com.example.data.model.Faq
import com.example.data.model.FaqSuggestion
import com.example.data.model.LaporanResponse
import com.example.data.model.MoreScreen
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.OrderTypesResponse
import com.example.data.model.PaymentSettings
import com.example.data.model.Product
import com.example.data.model.ReportPeriod
import com.example.data.model.SuperadminInvoice
import com.example.data.model.SuperadminInvoicesResponse
import com.example.data.model.SuperadminLead
import com.example.data.model.SuperadminNotification
import com.example.data.model.SuperadminStatsResponse
import com.example.data.model.SuperadminTab
import com.example.data.model.SuperadminTenant
import com.example.data.model.SuperadminUser
import com.example.data.model.TenantProfile
import com.example.data.network.PohNetworkProvider
import com.example.data.repository.ApiResult
import com.example.data.repository.PohOrderRepository
import com.example.fcm.PohFcmManager
import com.example.updater.AppUpdaterManager
import com.example.util.OrderAlertNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean

enum class AuthStatus {
    CHECKING,
    UNAUTHENTICATED,
    AUTHENTICATED,
    SUPERADMIN_AUTHENTICATED
}

data class PohAdminUiState(
    // Auth
    val authStatus: AuthStatus = AuthStatus.CHECKING,
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    val isChangingPassword: Boolean = false,
    /** Error ganti password — ditampilkan INLINE di dalam dialog (bukan snackbar),
     *  karena snackbar tertutup jendela Dialog saat dialog masih terbuka. */
    val passwordChangeError: String? = null,

    // Navigation
    val currentTab: BottomTab = BottomTab.RINGKASAN,
    val currentMoreScreen: MoreScreen = MoreScreen.MENU,
    val selectedOrderId: String? = null,
    val selectedChatSessionId: String? = null,

    // Global busy/loading flags
    val isDashboardLoading: Boolean = false,
    val isOrdersLoading: Boolean = false,
    val isVerificationsLoading: Boolean = false,
    val isProductsLoading: Boolean = false,
    val isChatLoading: Boolean = false,
    val isChatMessagesLoading: Boolean = false,
    val isProfileLoading: Boolean = false,
    val isPaymentLoading: Boolean = false,
    val isOrderTypesLoading: Boolean = false,
    val isReportLoading: Boolean = false,
    val isBillingLoading: Boolean = false,
    val isMutating: Boolean = false,
    // S6: aksi mutasi yang sedang berjalan — `isMutating` adalah gabungannya
    // (true bila ada satu pun aksi berjalan). Layar memakai isMutatingAction()
    // agar aksi lain tidak mematikan tombolnya.
    val mutatingActions: Set<String> = emptySet(),
    val isTestingTelegram: Boolean = false,

    // Screen 1: Ringkasan
    val chartRange: ChartRange = ChartRange.HARIAN,
    val stats: DashboardStatsResponse = DashboardStatsResponse(),
    val notifications: List<BillingNotification> = emptyList(),
    val unreadNotificationsCount: Int = 0,

    // Screen 2: Pesanan
    val orders: List<Order> = emptyList(),
    val orderCounts: Map<String, Int> = emptyMap(),
    val orderFilter: OrderStatus? = null,
    val orderSearchQuery: String = "",
    val ordersLimit: Int = 100,
    val isLoadingMoreOrders: Boolean = false,

    // Screen 3: Verifikasi
    val verificationTabStatus: OrderStatus = OrderStatus.MENUNGGU_VERIFIKASI,
    val verificationOrders: List<Order> = emptyList(),

    // Screen 4: Produk & Kategori
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val productsPage: Int = 1,
    val hasMoreProducts: Boolean = false,
    val isLoadingMoreProducts: Boolean = false,

    // Screen 5: Chat / Konsultasi AI + FAQ + Saran AI
    val chatSessions: List<ChatSession> = emptyList(),
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val faqs: List<Faq> = emptyList(),
    val faqSuggestions: List<FaqSuggestion> = emptyList(),
    val chatSessionsPage: Int = 1,
    val hasMoreChatSessions: Boolean = false,
    val isLoadingMoreChats: Boolean = false,
    // AN-R2: pagination FAQ (server mengirim pagination.hasMore).
    val faqsPage: Int = 1,
    val hasMoreFaqs: Boolean = false,
    val isLoadingMoreFaqs: Boolean = false,

    // Screen 6 & 10: Tenant Profile & Pengaturan
    val tenantProfile: TenantProfile = TenantProfile(),
    val lastTelegramTestMessage: String? = null,

    // Screen 7: Pembayaran
    val paymentSettings: PaymentSettings = PaymentSettings(),

    // Screen 8: Tipe Pesanan
    val orderTypesState: OrderTypesResponse = OrderTypesResponse(),

    // Screen 9: Laporan
    val reportPeriod: ReportPeriod = ReportPeriod.TIGA_PULUH_HARI,
    val laporan: LaporanResponse = LaporanResponse(),
    // AN-R2: pagination rincian laporan (server mengirim pagination.hasMore).
    val laporanPage: Int = 1,
    val hasMoreLaporan: Boolean = false,
    val isLoadingMoreLaporan: Boolean = false,

    // Screen 11: Tagihan
    val billing: BillingResponse = BillingResponse(),
    // AN-R2: pagination invoice tagihan (server mengirim pagination.hasMore).
    // Layar hanya menampilkan 1 card teratas (perintah user, AN-R3) sehingga
    // tombol muat-lagi tidak ditampilkan — state ini disiapkan untuk pemakaian
    // mendatang tanpa mengubah tampilan.
    val billingPage: Int = 1,
    val hasMoreBilling: Boolean = false,
    val isLoadingMoreBilling: Boolean = false,

    // Mode superadmin native
    val superadminTab: SuperadminTab = SuperadminTab.RINGKASAN,
    val isSuperadminLoading: Boolean = false,
    val superadminProfile: SuperadminUser = SuperadminUser(),
    val superadminStats: SuperadminStatsResponse = SuperadminStatsResponse(),
    val superadminTenants: List<SuperadminTenant> = emptyList(),
    val superadminInvoices: SuperadminInvoicesResponse = SuperadminInvoicesResponse(),
    val superadminNotifications: List<SuperadminNotification> = emptyList(),
    val superadminUnreadNotifications: Int = 0,
    val superadminLeads: List<SuperadminLead> = emptyList(),

    // Connectivity & Feedback
    val isOnline: Boolean = true,
    val snackbarMessage: String? = null,
    // S7: nomor urut pesan snackbar — LaunchedEffect keyed by ini (bukan
    // teks pesan) agar pesan yang sama berturut-turut tetap tampil.
    val snackbarNonce: Long = 0
) {
    val isStoreOpen: Boolean get() = !tenantProfile.manuallyClosed
    /** S6: apakah salah satu aksi mutasi [keys] sedang berjalan — dipakai layar
     *  untuk mematikan hanya tombol aksinya sendiri. */
    fun isMutatingAction(vararg keys: String): Boolean = keys.any { it in mutatingActions }
    val pendingVerificationCount: Int
        get() = orderCounts[OrderStatus.MENUNGGU_VERIFIKASI.apiValue]
            ?: stats.pendingVerif
    val displayStoreName: String
        get() = tenantProfile.name.ifBlank { stats.tenantName.ifBlank { "POH Order" } }
}

class PohAdminViewModel(
    private val repository: PohOrderRepository = PohOrderRepository()
) : ViewModel() {

    companion object {
        // S6: kunci aksi mutasi — satu kunci per kelompok aksi agar dua mutasi
        // bersamaan tidak saling menghapus status loading.
        const val MUT_STORE_OPEN = "storeOpen"
        const val MUT_ORDER_STATUS = "orderStatus"
        const val MUT_PRODUCT = "product"
        const val MUT_CATEGORY = "category"
        const val MUT_CHAT = "chat"
        const val MUT_FAQ = "faq"
        const val MUT_PROFILE = "profile"
        const val MUT_SETTINGS = "settings"
        const val MUT_PAYMENT = "payment"
        const val MUT_ORDER_TYPES = "orderTypes"
        const val MUT_BILLING_PROOF = "billingProof"
        const val MUT_SUPERADMIN = "superadmin"
    }

    private val _uiState = MutableStateFlow(PohAdminUiState())
    val uiState: StateFlow<PohAdminUiState> = _uiState.asStateFlow()

    private var lastKnownTodayCount: Int? = null
    private var lastKnownPendingVerif: Int? = null
    private var wasOffline: Boolean = false

    // AN-S3: job load yang bisa dibatalkan — load lama yang dibatalkan tidak
    // boleh menimpa hasil load terbaru (ganti filter / reload paksa).
    private var ordersLoadJob: Job? = null
    private var ordersLoadSeq = 0
    private var verifLoadJob: Job? = null
    private var productsLoadJob: Job? = null
    private var profileLoadJob: Job? = null
    // AN-S3: guard polling senyap (tanpa flag loading di state).
    private var pollInFlight = AtomicBoolean(false)
    // AN-S3: perubahan range chart yang datang saat dashboard sedang dimuat.
    private var pendingChartRange: ChartRange? = null

    /**
     * AN-S3: klaim flag loading secara atomik (check-and-set dalam satu
     * StateFlow.update) SEBELUM viewModelScope.launch — dua pemanggil
     * berurutan tidak bisa sama-sama lolos guard.
     */
    private fun tryClaimLoading(
        isLoading: (PohAdminUiState) -> Boolean,
        markLoading: PohAdminUiState.() -> PohAdminUiState
    ): Boolean {
        var claimed = false
        _uiState.update { s ->
            if (isLoading(s)) s else {
                claimed = true
                s.markLoading()
            }
        }
        return claimed
    }

    init {
        observeGlobalUnauthorized()
        checkExistingSession()
    }

    private fun observeGlobalUnauthorized() {
        viewModelScope.launch {
            PohNetworkProvider.unauthorizedEvents.collect {
                PohFcmManager.resetSessionSyncFlag()
                lastKnownTodayCount = null
                lastKnownPendingVerif = null
                _uiState.update {
                    PohAdminUiState(
                        authStatus = AuthStatus.UNAUTHENTICATED,
                        isOnline = it.isOnline,
                        loginError = "Sesi Anda telah berakhir. Silakan login kembali.",
                        // AN-R7: pertahankan snackbarNonce — reset ke 0 bisa
                        // menelan pesan snackbar berikutnya (LaunchedEffect
                        // keyed by nonce tidak terpicu bila nonce kembali
                        // ke nilai yang sudah pernah tampil).
                        snackbarNonce = it.snackbarNonce
                    )
                }
            }
        }
    }

    fun onConnectivityChanged(online: Boolean) {
        val recovered = wasOffline && online
        wasOffline = !online
        _uiState.update { it.copy(isOnline = online) }
        if (recovered && _uiState.value.authStatus == AuthStatus.AUTHENTICATED) {
            refreshDashboardBundle()
        }
    }

    fun pollSilently(context: Context) {
        val current = _uiState.value
        if (current.authStatus != AuthStatus.AUTHENTICATED || !current.isOnline) return
        // AN-S3: jangan tumpuk polling — interval 45 dtk + koneksi lambat
        // bisa membuat dua polling berjalan bersamaan dan saling menimpa.
        if (!pollInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
            val days = current.chartRange.days
            val statsDef = async { repository.getStats(days) }
            val notifDef = async { repository.getNotifications() }
            val ordersDef = async { repository.getOrders(status = current.orderFilter?.apiValue, limit = current.ordersLimit) }
            val verifDef = if (current.currentTab == BottomTab.VERIFIKASI) {
                async { repository.getOrders(status = current.verificationTabStatus.apiValue, limit = 100) }
            } else null

            val statsRes = statsDef.await()
            val notifRes = notifDef.await()
            val ordersRes = ordersDef.await()
            val verifRes = verifDef?.await()

            var alertSnackbar: String? = null
            if (statsRes is ApiResult.Success) {
                val prevOrders = lastKnownTodayCount
                val prevVerif = lastKnownPendingVerif
                val nextOrders = statsRes.data.todayCount
                val nextVerif = statsRes.data.pendingVerif

                if (prevOrders != null && prevVerif != null) {
                    val deltaOrders = (nextOrders - prevOrders).coerceAtLeast(0)
                    val deltaVerif = (nextVerif - prevVerif).coerceAtLeast(0)
                    if (deltaOrders > 0 || deltaVerif > 0) {
                        val title = when {
                            deltaVerif > 0 -> "Bukti Pembayaran Baru Masuk"
                            else -> "Pesanan Baru Masuk"
                        }
                        val body = buildString {
                            if (deltaOrders > 0) append("+$deltaOrders pesanan baru hari ini")
                            if (deltaOrders > 0 && deltaVerif > 0) append(" • ")
                            if (deltaVerif > 0) append("$nextVerif menunggu verifikasi")
                        }
                        OrderAlertNotifier.notifyNewActivity(context, title, body)
                        alertSnackbar = "$title: $body"
                    }
                }
                lastKnownTodayCount = nextOrders
                lastKnownPendingVerif = nextVerif
            }

            _uiState.update { s ->
                var next = s
                if (statsRes is ApiResult.Success) {
                    next = next.copy(stats = statsRes.data)
                }
                if (notifRes is ApiResult.Success) {
                    next = next.copy(
                        notifications = notifRes.data.notifications,
                        unreadNotificationsCount = notifRes.data.unread
                    )
                }
                // AN-S3: hanya terapkan daftar pesanan bila filter belum
                // berubah selama polling — hasil filter lama tidak boleh
                // menimpa daftar yang sedang dilihat user.
                if (ordersRes is ApiResult.Success && s.orderFilter == current.orderFilter) {
                    next = next.copy(
                        orders = ordersRes.data.orders,
                        orderCounts = ordersRes.data.counts
                    )
                }
                if (verifRes is ApiResult.Success) {
                    next = next.copy(
                        verificationOrders = verifRes.data.orders,
                        orderCounts = verifRes.data.counts
                    )
                }
                if (alertSnackbar != null) {
                    next = next.copy(snackbarMessage = alertSnackbar, snackbarNonce = next.snackbarNonce + 1)
                }
                next
            }
            } finally {
                pollInFlight.set(false)
            }
        }
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            if (!repository.hasActiveSession()) {
                _uiState.update { it.copy(authStatus = AuthStatus.UNAUTHENTICATED) }
                return@launch
            }
            when (repository.authRoleHint()) {
                "SUPERADMIN" -> restoreSuperadminSession()
                "TENANT_ADMIN" -> restoreTenantSession()
                else -> {
                    // Sesi lama dari versi sebelum mode superadmin belum punya
                    // petunjuk role. Profil superadmin membedakan keduanya:
                    // sukses = superadmin, 403 = admin toko.
                    val profileRes = withTimeoutOrNull(8_000L) {
                        repository.getSuperadminProfile()
                    }
                    when {
                        profileRes is ApiResult.Success -> {
                            repository.rememberAuthRole("SUPERADMIN")
                            enterSuperadmin(profileRes.data.user)
                        }
                        profileRes is ApiResult.Error && profileRes.code == 401 -> {
                            repository.clearLocalSession()
                            _uiState.update { it.copy(authStatus = AuthStatus.UNAUTHENTICATED) }
                        }
                        else -> restoreTenantSession()
                    }
                }
            }
        }
    }

    private suspend fun restoreTenantSession() {
        val res = withTimeoutOrNull(8_000L) {
            repository.getPengaturan()
        } ?: ApiResult.Error("Koneksi lambat, tarik ke bawah untuk muat ulang.")
        when (res) {
            is ApiResult.Success -> {
                repository.rememberAuthRole("TENANT_ADMIN")
                _uiState.update {
                    it.copy(
                        authStatus = AuthStatus.AUTHENTICATED,
                        tenantProfile = res.data
                    )
                }
                PohFcmManager.syncCurrentTokenOncePerSession()
                refreshDashboardBundle()
            }
            is ApiResult.Error -> {
                if (res.code == 401 || res.code == 403) {
                    repository.clearLocalSession()
                    _uiState.update { it.copy(authStatus = AuthStatus.UNAUTHENTICATED) }
                } else {
                    // Network hiccup with existing cookie: enter authenticated and show error
                    repository.rememberAuthRole("TENANT_ADMIN")
                    _uiState.update {
                        it.copy(
                            authStatus = AuthStatus.AUTHENTICATED,
                            snackbarMessage = res.message,
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    PohFcmManager.syncCurrentTokenOncePerSession()
                }
            }
        }
    }

    private suspend fun restoreSuperadminSession() {
        val res = withTimeoutOrNull(8_000L) {
            repository.getSuperadminProfile()
        } ?: ApiResult.Error("Koneksi lambat, tarik ke bawah untuk muat ulang.")
        when (res) {
            is ApiResult.Success -> enterSuperadmin(res.data.user)
            is ApiResult.Error -> {
                if (res.code == 401 || res.code == 403) {
                    repository.clearLocalSession()
                    _uiState.update { it.copy(authStatus = AuthStatus.UNAUTHENTICATED) }
                } else {
                    _uiState.update {
                        it.copy(
                            authStatus = AuthStatus.SUPERADMIN_AUTHENTICATED,
                            snackbarMessage = res.message,
                            snackbarNonce = it.snackbarNonce + 1
                        )
                    }
                }
            }
        }
    }

    private fun enterSuperadmin(profile: SuperadminUser) {
        _uiState.update {
            it.copy(
                authStatus = AuthStatus.SUPERADMIN_AUTHENTICATED,
                isLoggingIn = false,
                loginError = null,
                superadminProfile = profile,
                superadminTab = SuperadminTab.RINGKASAN
            )
        }
        loadSuperadminBundle()
    }

    // =========================================================================
    // AUTH: LOGIN / LOGOUT / CHANGE PASSWORD
    // =========================================================================
    fun login(email: String, password: String, superadminMode: Boolean = false) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(loginError = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            // AN-S6: batasi login 8 dtk seperti checkExistingSession — jangan
            // gantung spinner ~50 dtk di koneksi buruk.
            val res = withTimeoutOrNull(8_000L) {
                repository.login(trimmedEmail, password, superadminMode)
            } ?: ApiResult.Error("Koneksi lambat, silakan coba lagi.")
            when (res) {
                is ApiResult.Success -> {
                    if (superadminMode) {
                        val profileRes = withTimeoutOrNull(8_000L) {
                            repository.getSuperadminProfile()
                        }
                        val profile = (profileRes as? ApiResult.Success)?.data?.user
                            ?: SuperadminUser(email = trimmedEmail)
                        enterSuperadmin(profile)
                    } else {
                        // Fetch tenant profile immediately (login does not return tenant info)
                        // S10: batasi 8 dtk seperti checkExistingSession — jangan gantung login.
                        val profileRes = withTimeoutOrNull(8_000L) { repository.getPengaturan() }
                        val profile = (profileRes as? ApiResult.Success)?.data ?: TenantProfile()
                        _uiState.update {
                            it.copy(
                                authStatus = AuthStatus.AUTHENTICATED,
                                isLoggingIn = false,
                                loginError = null,
                                tenantProfile = profile,
                                currentTab = BottomTab.RINGKASAN,
                                currentMoreScreen = MoreScreen.MENU
                            )
                        }
                        PohFcmManager.resetSessionSyncFlag()
                        PohFcmManager.syncCurrentTokenOncePerSession()
                        refreshDashboardBundle()
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginError = res.message
                        )
                    }
                }
            }
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            // AN-R4: JANGAN panggil unregisterTokenBeforeLogout di sini —
            // repository.logout() sudah memanggilnya; panggilan ganda
            // mengirim DELETE fcm-token dua kali.
            // K3: bersihkan state updater agar overlay update blocking tidak
            // menutupi layar login sesudah logout.
            AppUpdaterManager.dismissUpdate()
            val wasSuperadmin =
                _uiState.value.authStatus == AuthStatus.SUPERADMIN_AUTHENTICATED
            repository.logout()
            lastKnownTodayCount = null
            lastKnownPendingVerif = null
            val online = _uiState.value.isOnline
            _uiState.value = PohAdminUiState(
                authStatus = AuthStatus.UNAUTHENTICATED,
                isOnline = online,
                snackbarMessage = if (wasSuperadmin) {
                    "Anda telah keluar dari akun superadmin"
                } else {
                    "Anda telah keluar dari akun admin"
                },
                snackbarNonce = _uiState.value.snackbarNonce + 1)
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onSuccess: () -> Unit) {
        if (currentPassword.isBlank()) {
            _uiState.update { it.copy(passwordChangeError = "Password saat ini wajib diisi") }
            return
        }
        if (newPassword.length < 8) {
            _uiState.update { it.copy(passwordChangeError = "Password baru minimal 8 karakter") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isChangingPassword = true, passwordChangeError = null) }
            when (val res = repository.changePassword(currentPassword, newPassword)) {
                is ApiResult.Success -> {
                    // Tutup dialog dulu, beri jeda hingga jendela dialog hilang,
                    // baru tampilkan snackbar — kalau tidak, snackbar tertutup dialog.
                    onSuccess()
                    delay(350)
                    _uiState.value = PohAdminUiState(
                        authStatus = AuthStatus.UNAUTHENTICATED,
                        loginError = null,
                        snackbarMessage = "Password berhasil diubah. Silakan login kembali.",
                        snackbarNonce = _uiState.value.snackbarNonce + 1)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            passwordChangeError = res.message
                        )
                    }
                }
            }
        }
    }

    /** Bersihkan error ganti password (dipanggil saat dialog dibuka/ditutup). */
    fun clearPasswordChangeError() {
        _uiState.update { it.copy(passwordChangeError = null) }
    }

    // =========================================================================
    // SUPERADMIN NATIVE
    // =========================================================================
    fun selectSuperadminTab(tab: SuperadminTab) {
        _uiState.update { it.copy(superadminTab = tab) }
    }

    fun loadSuperadminBundle(period: String? = null) {
        if (_uiState.value.authStatus != AuthStatus.SUPERADMIN_AUTHENTICATED) return
        if (!tryClaimLoading(
                { it.isSuperadminLoading },
                { copy(isSuperadminLoading = true) }
            )
        ) return
        val invoicePeriod = period ?: _uiState.value.superadminInvoices.period
            .takeIf { it.isNotBlank() }
        viewModelScope.launch {
            try {
                val profileDef = async { repository.getSuperadminProfile() }
                val statsDef = async { repository.getSuperadminStats() }
                val tenantsDef = async { repository.getSuperadminTenants() }
                val invoicesDef = async { repository.getSuperadminInvoices(invoicePeriod) }
                val notificationsDef = async { repository.getSuperadminNotifications() }
                val leadsDef = async { repository.getSuperadminLeads() }

                val profileRes = profileDef.await()
                val statsRes = statsDef.await()
                val tenantsRes = tenantsDef.await()
                val invoicesRes = invoicesDef.await()
                val notificationsRes = notificationsDef.await()
                val leadsRes = leadsDef.await()

                val errors = listOf(
                    profileRes, statsRes, tenantsRes,
                    invoicesRes, notificationsRes, leadsRes
                ).filterIsInstance<ApiResult.Error>()
                    .map { it.message }
                    .distinct()

                _uiState.update { s ->
                    var next = s.copy(isSuperadminLoading = false)
                    if (profileRes is ApiResult.Success) {
                        next = next.copy(superadminProfile = profileRes.data.user)
                    }
                    if (statsRes is ApiResult.Success) {
                        next = next.copy(superadminStats = statsRes.data)
                    }
                    if (tenantsRes is ApiResult.Success) {
                        next = next.copy(superadminTenants = tenantsRes.data.tenants)
                    }
                    if (invoicesRes is ApiResult.Success) {
                        next = next.copy(superadminInvoices = invoicesRes.data)
                    }
                    if (notificationsRes is ApiResult.Success) {
                        next = next.copy(
                            superadminNotifications = notificationsRes.data.notifications,
                            superadminUnreadNotifications = notificationsRes.data.unread
                        )
                    }
                    if (leadsRes is ApiResult.Success) {
                        next = next.copy(superadminLeads = leadsRes.data.intakes)
                    }
                    if (errors.isNotEmpty()) {
                        next = next.copy(
                            snackbarMessage = errors.first(),
                            snackbarNonce = next.snackbarNonce + 1
                        )
                    }
                    next
                }
            } finally {
                _uiState.update { it.copy(isSuperadminLoading = false) }
            }
        }
    }

    private fun runSuperadminMutation(
        successMessage: String,
        block: suspend () -> ApiResult<*>
    ) {
        if (_uiState.value.authStatus != AuthStatus.SUPERADMIN_AUTHENTICATED) return
        if (_uiState.value.isMutatingAction(MUT_SUPERADMIN)) return
        beginMutation(MUT_SUPERADMIN)
        viewModelScope.launch {
            try {
                when (val res = block()) {
                    is ApiResult.Success -> {
                        showMessage(successMessage)
                        loadSuperadminBundle()
                    }
                    is ApiResult.Error -> showMessage(res.message)
                }
            } finally {
                endMutation(MUT_SUPERADMIN)
            }
        }
    }

    fun updateSuperadminTenant(
        tenant: SuperadminTenant,
        status: String? = null,
        packageName: String? = null,
        action: String? = null
    ) {
        val message = when {
            action == "extend-trial" -> "Trial ${tenant.name} diperpanjang 7 hari"
            status != null -> "Status ${tenant.name} diubah menjadi $status"
            packageName != null -> "Paket ${tenant.name} diubah menjadi $packageName"
            else -> "Data ${tenant.name} diperbarui"
        }
        runSuperadminMutation(message) {
            repository.updateSuperadminTenant(
                tenantId = tenant.id,
                status = status,
                packageName = packageName,
                action = action
            )
        }
    }

    fun updateSuperadminInvoice(invoice: SuperadminInvoice, status: String) {
        val message = when (status) {
            "LUNAS" -> "Tagihan ${invoice.tenantName} ditandai lunas"
            "BELUM_LUNAS" -> "Bukti tagihan ${invoice.tenantName} ditolak"
            else -> "Status tagihan ${invoice.tenantName} diperbarui"
        }
        runSuperadminMutation(message) {
            repository.updateSuperadminInvoice(invoice.id, status)
        }
    }

    fun recheckSuperadminInvoice(invoice: SuperadminInvoice) {
        runSuperadminMutation("Cek AI tagihan ${invoice.tenantName} selesai") {
            repository.recheckSuperadminInvoice(invoice.id)
        }
    }

    fun markSuperadminNotificationRead(id: String? = null) {
        runSuperadminMutation(
            if (id == null) "Semua notifikasi ditandai dibaca"
            else "Notifikasi ditandai dibaca"
        ) {
            repository.markSuperadminNotificationsRead(id)
        }
    }

    fun updateSuperadminLead(lead: SuperadminLead, status: String) {
        runSuperadminMutation("Status lead diperbarui menjadi $status") {
            repository.updateSuperadminLead(lead.id, status)
        }
    }

    fun deleteSuperadminLead(lead: SuperadminLead) {
        runSuperadminMutation("Lead dihapus") {
            repository.deleteSuperadminLead(lead.id)
        }
    }

    fun updateSuperadminProfile(name: String, email: String) {
        if (name.isBlank() || email.isBlank()) {
            showMessage("Nama dan email wajib diisi")
            return
        }
        runSuperadminMutation("Profil superadmin diperbarui") {
            repository.updateSuperadminProfile(name, email)
        }
    }

    fun changeSuperadminPassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: () -> Unit
    ) {
        if (currentPassword.isBlank()) {
            _uiState.update { it.copy(passwordChangeError = "Password saat ini wajib diisi") }
            return
        }
        if (newPassword.length < 8) {
            _uiState.update { it.copy(passwordChangeError = "Password baru minimal 8 karakter") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isChangingPassword = true, passwordChangeError = null) }
            when (val res = repository.changeSuperadminPassword(currentPassword, newPassword)) {
                is ApiResult.Success -> {
                    onSuccess()
                    delay(350)
                    _uiState.value = PohAdminUiState(
                        authStatus = AuthStatus.UNAUTHENTICATED,
                        loginError = null,
                        snackbarMessage = "Password superadmin berhasil diubah. Silakan login kembali.",
                        snackbarNonce = _uiState.value.snackbarNonce + 1
                    )
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            passwordChangeError = res.message
                        )
                    }
                }
            }
        }
    }

    // =========================================================================
    // NAVIGATION & GLOBAL SNACKBAR
    // =========================================================================
    fun selectTab(tab: BottomTab) {
        _uiState.update {
            it.copy(
                currentTab = tab,
                selectedOrderId = null,
                selectedChatSessionId = null,
                currentMoreScreen = if (tab == BottomTab.LAINNYA) MoreScreen.MENU else it.currentMoreScreen
            )
        }
        when (tab) {
            BottomTab.RINGKASAN -> refreshDashboardBundle()
            BottomTab.PESANAN -> loadOrders(_uiState.value.orderFilter)
            BottomTab.VERIFIKASI -> loadVerifications(_uiState.value.verificationTabStatus)
            BottomTab.PRODUK -> loadProductsAndCategories()
            BottomTab.CHAT -> loadChatHub()
            BottomTab.LAINNYA -> {
                loadPengaturan()
                loadBilling()
            }
        }
    }

    fun openMoreScreen(screen: MoreScreen) {
        _uiState.update {
            it.copy(currentTab = BottomTab.LAINNYA, currentMoreScreen = screen)
        }
        when (screen) {
            MoreScreen.MENU -> Unit
            MoreScreen.PROFIL_TOKO -> loadPengaturan()
            MoreScreen.PEMBAYARAN -> loadPaymentSettings()
            MoreScreen.TIPE_PESANAN -> loadOrderTypes()
            MoreScreen.LAPORAN -> loadLaporan(_uiState.value.reportPeriod)
            MoreScreen.PENGATURAN -> loadPengaturan()
            MoreScreen.TAGIHAN -> loadBilling()
        }
    }

    fun backToMoreMenu() {
        _uiState.update { it.copy(currentMoreScreen = MoreScreen.MENU) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    /** S6: tandai satu aksi mutasi mulai berjalan. */
    private fun beginMutation(key: String) {
        _uiState.update {
            val next = it.mutatingActions + key
            it.copy(mutatingActions = next, isMutating = true)
        }
    }

    /** S6: tandai satu aksi mutasi selesai. `isMutating` hanya padam bila
     *  tidak ada lagi aksi lain yang berjalan. */
    private fun endMutation(key: String) {
        _uiState.update {
            val next = it.mutatingActions - key
            it.copy(mutatingActions = next, isMutating = next.isNotEmpty())
        }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg, snackbarNonce = it.snackbarNonce + 1) }
    }

    // =========================================================================
    // SCREEN 1: RINGKASAN & NOTIFIKASI
    // =========================================================================
    fun refreshDashboardBundle() {
        // AN-S3: klaim flag SEBELUM launch — guard atomik, bukan cek
        // lalu set di dalam launch.
        if (!tryClaimLoading({ it.isDashboardLoading }, { copy(isDashboardLoading = true) })) return
        viewModelScope.launch {
            val days = _uiState.value.chartRange.days
            val statsDef = async { repository.getStats(days) }
            val profileDef = async { repository.getPengaturan() }
            val notifDef = async { repository.getNotifications() }
            // S4: hormati filter pesanan + limit yang sedang aktif — mengambil
            // tanpa filter akan menimpa daftar Pesanan yang sedang difilter
            // (sama seperti pollSilently).
            val ordersCountDef = async {
                repository.getOrders(
                    status = _uiState.value.orderFilter?.apiValue,
                    limit = _uiState.value.ordersLimit
                )
            }

            val statsRes = statsDef.await()
            val profileRes = profileDef.await()
            val notifRes = notifDef.await()
            val ordersRes = ordersCountDef.await()

            // AN-S7: laporkan SEMUA bagian yang gagal, bukan hanya stats —
            // data basi tidak boleh tampil seolah segar tanpa kabar.
            val failedParts = buildList {
                if (statsRes is ApiResult.Error) add("statistik")
                if (profileRes is ApiResult.Error) add("profil toko")
                if (notifRes is ApiResult.Error) add("notifikasi")
                if (ordersRes is ApiResult.Error) add("pesanan")
            }
            _uiState.update { s ->
                var next = s.copy(isDashboardLoading = false)
                when (statsRes) {
                    is ApiResult.Success -> {
                        lastKnownTodayCount = statsRes.data.todayCount
                        lastKnownPendingVerif = statsRes.data.pendingVerif
                        next = next.copy(stats = statsRes.data)
                    }
                    is ApiResult.Error -> Unit
                }
                if (profileRes is ApiResult.Success) {
                    next = next.copy(tenantProfile = profileRes.data)
                }
                if (notifRes is ApiResult.Success) {
                    next = next.copy(
                        notifications = notifRes.data.notifications,
                        unreadNotificationsCount = notifRes.data.unread
                    )
                }
                if (ordersRes is ApiResult.Success) {
                    next = next.copy(
                        orders = ordersRes.data.orders,
                        orderCounts = ordersRes.data.counts
                    )
                }
                if (failedParts.isNotEmpty()) {
                    next = next.copy(
                        snackbarMessage = "Sebagian data gagal dimuat: ${failedParts.joinToString(", ")}. Tarik ke bawah untuk muat ulang.",
                        snackbarNonce = next.snackbarNonce + 1
                    )
                }
                next
            }
            // AN-S3: jalankan perubahan range chart yang sempat antre.
            pendingChartRange?.let { pending ->
                pendingChartRange = null
                selectChartRange(pending)
            }
        }
    }

    fun selectChartRange(range: ChartRange) {
        _uiState.update { it.copy(chartRange = range) }
        // AN-S3: guard atomik pada flag yang sama dengan dashboard bundle.
        // Bila bundle sedang dimuat, antre — jangan buang perubahan range.
        if (!tryClaimLoading({ it.isDashboardLoading }, { copy(isDashboardLoading = true) })) {
            pendingChartRange = range
            return
        }
        viewModelScope.launch {
            when (val res = repository.getStats(range.days)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isDashboardLoading = false, stats = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDashboardLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
            pendingChartRange?.let { pending ->
                pendingChartRange = null
                selectChartRange(pending)
            }
        }
    }

    fun toggleStoreOpenStatus() {
        val nextClosed = !_uiState.value.tenantProfile.manuallyClosed
        viewModelScope.launch {
            beginMutation(MUT_STORE_OPEN)
            when (val res = repository.updatePengaturan(mapOf("manuallyClosed" to nextClosed))) {
                is ApiResult.Success -> {
                    loadPengaturan(force = true)
                    endMutation(MUT_STORE_OPEN)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = if (nextClosed) "Toko ditutup sementara" else "Toko kembali buka",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                }
                is ApiResult.Error -> {
                    endMutation(MUT_STORE_OPEN)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            when (val res = repository.getNotifications()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        notifications = res.data.notifications,
                        unreadNotificationsCount = res.data.unread
                    )
                }
                is ApiResult.Error -> showMessage(res.message)
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            when (val res = repository.markAllNotificationsRead()) {
                is ApiResult.Success -> {
                    refreshNotifications()
                    showMessage("Semua notifikasi ditandai sudah dibaca")
                }
                is ApiResult.Error -> showMessage(res.message)
            }
        }
    }

    fun openNotification(notification: BillingNotification) {
        viewModelScope.launch {
            if (notification.isUnread) {
                repository.markNotificationsRead(listOf(notification.id))
                refreshNotifications()
            }
            openMoreScreen(MoreScreen.TAGIHAN)
        }
    }

    // =========================================================================
    // SCREEN 2: PESANAN
    // =========================================================================
    fun loadOrders(filter: OrderStatus? = _uiState.value.orderFilter, force: Boolean = false) {
        val current = _uiState.value
        // AN-S3: jangan tumpuk muat pesanan untuk filter yang sama.
        if (current.isOrdersLoading && filter == current.orderFilter && !force) return
        val targetLimit = if (filter == current.orderFilter) current.ordersLimit else 100
        // AN-S3: batalkan load lama — hasilnya (filter lama) tidak boleh
        // menimpa hasil filter terbaru; reload paksa pasca-mutasi juga
        // membatalkan load basi yang sedang berjalan, bukan dibuang diam-diam.
        ordersLoadJob?.cancel()
        val mySeq = ++ordersLoadSeq
        // AN-S3: set flag SEBELUM launch (check-and-set di main thread).
        _uiState.update { it.copy(isOrdersLoading = true, orderFilter = filter, ordersLimit = targetLimit) }
        ordersLoadJob = viewModelScope.launch {
            when (val res = repository.getOrders(status = filter?.apiValue, limit = targetLimit)) {
                is ApiResult.Success -> {
                    // Hanya terapkan bila load ini masih yang terbaru.
                    if (mySeq != ordersLoadSeq) return@launch
                    _uiState.update {
                        it.copy(
                            isOrdersLoading = false,
                            orders = res.data.orders,
                            orderCounts = res.data.counts
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (mySeq != ordersLoadSeq) return@launch
                    _uiState.update {
                        it.copy(isOrdersLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun loadMoreOrders() {
        val current = _uiState.value
        if (current.isLoadingMoreOrders || current.isOrdersLoading) return
        val nextLimit = (current.ordersLimit + 100).coerceAtMost(500)
        if (nextLimit <= current.ordersLimit) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreOrders = true) }
            when (val res = repository.getOrders(status = current.orderFilter?.apiValue, limit = nextLimit)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoadingMoreOrders = false,
                        orders = res.data.orders,
                        orderCounts = res.data.counts,
                        ordersLimit = nextLimit
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreOrders = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun setOrderSearch(query: String) {
        _uiState.update { it.copy(orderSearchQuery = query) }
    }

    fun openOrderDetail(orderId: String) {
        _uiState.update {
            it.copy(currentTab = BottomTab.PESANAN, selectedOrderId = orderId)
        }
        // AN-S8: pertahankan filter aktif — jangan reset ke null. Bila order
        // tidak ada di daftar saat ini, muat ulang dengan filter yang sedang
        // aktif, bukan tanpa filter.
        if (_uiState.value.orders.none { it.id == orderId }) {
            loadOrders(_uiState.value.orderFilter)
        }
    }

    fun openOrderFromNotification(orderId: String?) {
        val cleanId = orderId?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanId != null) {
            _uiState.update {
                it.copy(
                    currentTab = BottomTab.PESANAN,
                    selectedOrderId = cleanId
                )
            }
            // AN-S8: muat dengan filter yang sedang aktif, bukan null.
            loadOrders(_uiState.value.orderFilter)
        } else {
            selectTab(BottomTab.PESANAN)
        }
    }

    fun closeOrderDetail() {
        _uiState.update { it.copy(selectedOrderId = null) }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus, rejectReason: String? = null) {
        viewModelScope.launch {
            beginMutation(MUT_ORDER_STATUS)
            when (val res = repository.updateOrderStatus(orderId, newStatus.apiValue, rejectReason)) {
                is ApiResult.Success -> {
                    endMutation(MUT_ORDER_STATUS)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = "Status pesanan diperbarui ke ${newStatus.label}",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadOrders(_uiState.value.orderFilter, force = true)
                    loadVerifications(_uiState.value.verificationTabStatus, force = true)
                    refreshDashboardStatsOnly()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_ORDER_STATUS)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    private fun refreshDashboardStatsOnly() {
        viewModelScope.launch {
            val res = repository.getStats(_uiState.value.chartRange.days)
            if (res is ApiResult.Success) {
                _uiState.update { it.copy(stats = res.data) }
            }
        }
    }

    // =========================================================================
    // SCREEN 3: VERIFIKASI PEMBAYARAN
    // =========================================================================
    fun loadVerifications(tabStatus: OrderStatus = _uiState.value.verificationTabStatus, force: Boolean = false) {
        // AN-S3: jangan tumpuk muat verifikasi untuk tab yang sama.
        if (!force && _uiState.value.isVerificationsLoading && tabStatus == _uiState.value.verificationTabStatus) return
        // AN-S3: batalkan load lama (ganti tab / reload paksa pasca-mutasi)
        // agar hasilnya tidak menimpa tab terbaru.
        verifLoadJob?.cancel()
        // AN-S3: set flag SEBELUM launch.
        _uiState.update {
            it.copy(isVerificationsLoading = true, verificationTabStatus = tabStatus)
        }
        verifLoadJob = viewModelScope.launch {
            when (val res = repository.getOrders(status = tabStatus.apiValue, limit = 100)) {
                is ApiResult.Success -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(
                            isVerificationsLoading = false,
                            verificationOrders = res.data.orders,
                            orderCounts = res.data.counts
                        )
                    }
                }
                is ApiResult.Error -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(isVerificationsLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun approveVerificationOrder(orderId: String) {
        updateOrderStatus(orderId, OrderStatus.DIVERIFIKASI)
    }

    fun rejectVerificationOrder(orderId: String, reason: String) {
        val clean = reason.trim().take(300)
        updateOrderStatus(orderId, OrderStatus.DIBATALKAN, clean.ifBlank { null })
    }

    // =========================================================================
    // SCREEN 4: PRODUK & KATEGORI (CRUD + MULTIPART IMAGE UPLOAD)
    // =========================================================================
    fun loadProductsAndCategories(force: Boolean = false) {
        // AN-S3: jangan tumpuk muat produk/kategori bila satu sudah berjalan.
        if (!force && _uiState.value.isProductsLoading) return
        // AN-S3: batalkan load lama — reload paksa pasca-mutasi tidak boleh
        // dibuang diam-diam bila load sejenis sedang berjalan.
        productsLoadJob?.cancel()
        // AN-S3: set flag SEBELUM launch.
        _uiState.update { it.copy(isProductsLoading = true) }
        productsLoadJob = viewModelScope.launch {
            when (val res = repository.getProducts(page = 1, limit = 100)) {
                is ApiResult.Success -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(
                            isProductsLoading = false,
                            products = res.data.products,
                            categories = res.data.categories,
                            productsPage = 1,
                            // AN-R6: hasMore dari server — `size >= 100`
                            // memicu satu fetch kosong tambahan bila produk pas 100.
                            hasMoreProducts = res.data.pagination.productsHasMore
                        )
                    }
                }
                is ApiResult.Error -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(isProductsLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun loadMoreProducts() {
        val current = _uiState.value
        if (current.isLoadingMoreProducts || current.isProductsLoading || !current.hasMoreProducts) return
        val nextPage = current.productsPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreProducts = true) }
            when (val res = repository.getProducts(page = nextPage, limit = 100)) {
                is ApiResult.Success -> _uiState.update { s ->
                    val existingIds = s.products.mapTo(HashSet()) { it.id }
                    val appended = res.data.products.filter { it.id !in existingIds }
                    s.copy(
                        isLoadingMoreProducts = false,
                        products = s.products + appended,
                        categories = if (res.data.categories.isNotEmpty()) res.data.categories else s.categories,
                        productsPage = nextPage,
                        // AN-R6: hasMore dari server, bukan `size >= 100`.
                        hasMoreProducts = res.data.pagination.productsHasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreProducts = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun upsertProduct(
        context: Context,
        id: String?,
        name: String,
        categoryId: String?,
        price: Int,
        stock: Int?,
        description: String?,
        localImageUri: Uri?,
        existingImageUrl: String?,
        isActive: Boolean
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 100) {
            showMessage("Nama produk wajib 1–100 karakter")
            return
        }
        if (price <= 0) {
            showMessage("Harga produk harus lebih dari Rp 0")
            return
        }
        if (stock != null && (stock < 0 || stock > 1_000_000)) {
            showMessage("Stok harus antara 0 hingga 1.000.000")
            return
        }
        val trimmedDesc = description?.trim()?.takeIf { it.isNotEmpty() }
        if (trimmedDesc != null && trimmedDesc.length > 500) {
            showMessage("Deskripsi maksimal 500 karakter")
            return
        }

        viewModelScope.launch {
            beginMutation(MUT_PRODUCT)
            var finalImageUrl = existingImageUrl
            if (localImageUri != null) {
                when (val uploadRes = repository.uploadImage(context, localImageUri)) {
                    is ApiResult.Success -> finalImageUrl = uploadRes.data
                    is ApiResult.Error -> {
                        endMutation(MUT_PRODUCT)
                        _uiState.update { it.copy(snackbarMessage = uploadRes.message, snackbarNonce = it.snackbarNonce + 1) }
                        return@launch
                    }
                }
            }

            val result = if (id == null) {
                repository.createProduct(
                    CreateProductRequest(
                        name = trimmedName,
                        description = trimmedDesc,
                        price = price,
                        categoryId = categoryId?.takeIf { it.isNotBlank() },
                        stock = stock,
                        isActive = isActive,
                        imageUrl = finalImageUrl
                    )
                )
            } else {
                val patch = mutableMapOf<String, Any?>(
                    "name" to trimmedName,
                    "description" to trimmedDesc,
                    "price" to price,
                    "categoryId" to categoryId?.takeIf { it.isNotBlank() },
                    "stock" to stock,
                    "isActive" to isActive
                )
                if (finalImageUrl != null) {
                    patch["imageUrl"] = finalImageUrl
                }
                repository.updateProduct(id, patch)
            }

            when (result) {
                is ApiResult.Success -> {
                    endMutation(MUT_PRODUCT)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = if (id == null) "Produk ditambahkan" else "Produk diperbarui",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadProductsAndCategories(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PRODUCT)
                    _uiState.update {
                        it.copy(snackbarMessage = result.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun toggleProductActive(product: Product) {
        viewModelScope.launch {
            beginMutation(MUT_PRODUCT)
            when (val res = repository.updateProduct(product.id, mapOf("isActive" to !product.isActive))) {
                is ApiResult.Success -> {
                    endMutation(MUT_PRODUCT)
                    loadProductsAndCategories(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PRODUCT)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            beginMutation(MUT_PRODUCT)
            when (val res = repository.deleteProduct(productId)) {
                is ApiResult.Success -> {
                    endMutation(MUT_PRODUCT)
                    _uiState.update { it.copy(snackbarMessage = "Produk dihapus", snackbarNonce = it.snackbarNonce + 1) }
                    loadProductsAndCategories(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PRODUCT)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun upsertCategory(id: String?, name: String) {
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 50) {
            showMessage("Nama kategori wajib 1–50 karakter")
            return
        }
        viewModelScope.launch {
            beginMutation(MUT_CATEGORY)
            val res = if (id == null) repository.createCategory(clean) else repository.updateCategory(id, clean)
            when (res) {
                is ApiResult.Success -> {
                    endMutation(MUT_CATEGORY)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = if (id == null) "Kategori ditambahkan" else "Kategori diperbarui",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadProductsAndCategories(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_CATEGORY)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            beginMutation(MUT_CATEGORY)
            when (val res = repository.deleteCategory(categoryId)) {
                is ApiResult.Success -> {
                    endMutation(MUT_CATEGORY)
                    _uiState.update { it.copy(snackbarMessage = "Kategori dihapus", snackbarNonce = it.snackbarNonce + 1) }
                    loadProductsAndCategories(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_CATEGORY)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 5: CHAT / KONSULTASI AI + FAQ + SARAN AI
    // =========================================================================
    fun loadChatHub() {
        // AN-S3: klaim flag SEBELUM launch — guard atomik.
        if (!tryClaimLoading({ it.isChatLoading }, { copy(isChatLoading = true) })) return
        viewModelScope.launch {
            val sessionsDef = async { repository.getChatSessions(page = 1, limit = 100) }
            val faqsDef = async { repository.getFaqs() }
            val sugDef = async { repository.getFaqSuggestions() }

            val sessionsRes = sessionsDef.await()
            val faqsRes = faqsDef.await()
            val sugRes = sugDef.await()

            // AN-S7: laporkan SEMUA bagian yang gagal, bukan hanya yang pertama.
            val failedParts = buildList {
                if (sessionsRes is ApiResult.Error) add("sesi chat")
                if (faqsRes is ApiResult.Error) add("FAQ")
                if (sugRes is ApiResult.Error) add("saran AI")
            }
            _uiState.update { s ->
                var next = s.copy(isChatLoading = false)
                when (sessionsRes) {
                    is ApiResult.Success -> next = next.copy(
                        chatSessions = sessionsRes.data.sessions,
                        chatSessionsPage = 1,
                        // AN-R6: hasMore dari server, bukan `size >= 100`.
                        hasMoreChatSessions = sessionsRes.data.pagination.hasMore
                    )
                    is ApiResult.Error -> Unit
                }
                when (faqsRes) {
                    is ApiResult.Success -> next = next.copy(
                        faqs = faqsRes.data.faqs,
                        faqsPage = 1,
                        // AN-R2: hasMore dari server.
                        hasMoreFaqs = faqsRes.data.pagination.hasMore
                    )
                    is ApiResult.Error -> Unit
                }
                when (sugRes) {
                    is ApiResult.Success -> next = next.copy(faqSuggestions = sugRes.data.suggestions)
                    is ApiResult.Error -> Unit
                }
                if (failedParts.isNotEmpty()) {
                    next = next.copy(
                        snackbarMessage = "Sebagian data gagal dimuat: ${failedParts.joinToString(", ")}.",
                        snackbarNonce = next.snackbarNonce + 1
                    )
                }
                next
            }
        }
    }

    fun loadMoreChatSessions() {
        val current = _uiState.value
        if (current.isLoadingMoreChats || current.isChatLoading || !current.hasMoreChatSessions) return
        val nextPage = current.chatSessionsPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreChats = true) }
            when (val res = repository.getChatSessions(page = nextPage, limit = 100)) {
                is ApiResult.Success -> _uiState.update { s ->
                    val existingIds = s.chatSessions.mapTo(HashSet()) { it.sessionId }
                    val appended = res.data.sessions.filter { it.sessionId !in existingIds }
                    s.copy(
                        isLoadingMoreChats = false,
                        chatSessions = s.chatSessions + appended,
                        chatSessionsPage = nextPage,
                        // AN-R6: hasMore dari server, bukan `size >= 100`.
                        hasMoreChatSessions = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreChats = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    /** AN-R2: muat halaman FAQ berikutnya (dipakai tombol "Muat FAQ Lainnya"). */
    fun loadMoreFaqs() {
        val current = _uiState.value
        if (current.isLoadingMoreFaqs || current.isChatLoading || !current.hasMoreFaqs) return
        val nextPage = current.faqsPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreFaqs = true) }
            when (val res = repository.getFaqs(page = nextPage, limit = 100)) {
                is ApiResult.Success -> _uiState.update { s ->
                    val existingIds = s.faqs.mapTo(HashSet()) { it.id }
                    val appended = res.data.faqs.filter { it.id !in existingIds }
                    s.copy(
                        isLoadingMoreFaqs = false,
                        faqs = s.faqs + appended,
                        faqsPage = nextPage,
                        hasMoreFaqs = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreFaqs = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun openChatSession(sessionId: String) {
        _uiState.update {
            it.copy(
                selectedChatSessionId = sessionId,
                activeChatMessages = emptyList(),
                isChatMessagesLoading = true
            )
        }
        viewModelScope.launch {
            when (val res = repository.getChatMessages(sessionId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isChatMessagesLoading = false, activeChatMessages = res.data.messages)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isChatMessagesLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun closeChatSession() {
        _uiState.update { it.copy(selectedChatSessionId = null, activeChatMessages = emptyList()) }
    }

    fun deleteChatSession(sessionId: String) {
        viewModelScope.launch {
            beginMutation(MUT_CHAT)
            when (val res = repository.deleteChatSession(sessionId)) {
                is ApiResult.Success -> {
                    endMutation(MUT_CHAT)
                    _uiState.update {
                        it.copy(
                            selectedChatSessionId = if (it.selectedChatSessionId == sessionId) null else it.selectedChatSessionId,
                            snackbarMessage = "Sesi chat dihapus",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_CHAT)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun upsertFaq(id: String?, question: String, answer: String, isActive: Boolean) {
        val q = question.trim()
        val a = answer.trim()
        if (q.isEmpty() || q.length > 300) {
            showMessage("Pertanyaan wajib 1–300 karakter")
            return
        }
        if (a.isEmpty() || a.length > 2000) {
            showMessage("Jawaban wajib 1–2000 karakter")
            return
        }
        viewModelScope.launch {
            beginMutation(MUT_FAQ)
            val res = if (id == null) {
                repository.createFaq(q, a)
            } else {
                repository.updateFaq(id, mapOf("question" to q, "answer" to a, "isActive" to isActive))
            }
            when (res) {
                is ApiResult.Success -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = if (id == null) "FAQ toko ditambahkan" else "FAQ toko diperbarui",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun toggleFaqActive(faq: Faq) {
        viewModelScope.launch {
            beginMutation(MUT_FAQ)
            when (val res = repository.updateFaq(faq.id, mapOf("isActive" to !faq.isActive))) {
                is ApiResult.Success -> {
                    endMutation(MUT_FAQ)
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun deleteFaq(faqId: String) {
        viewModelScope.launch {
            beginMutation(MUT_FAQ)
            when (val res = repository.deleteFaq(faqId)) {
                is ApiResult.Success -> {
                    endMutation(MUT_FAQ)
                    _uiState.update { it.copy(snackbarMessage = "FAQ dihapus", snackbarNonce = it.snackbarNonce + 1) }
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun approveSuggestion(suggestion: FaqSuggestion, editedQuestion: String, finalAnswer: String) {
        val q = editedQuestion.trim()
        val a = finalAnswer.trim()
        if (q.isEmpty() || q.length > 300) {
            showMessage("Pertanyaan maksimal 300 karakter")
            return
        }
        if (a.isEmpty() || a.length > 2000) {
            showMessage("Jawaban final wajib diisi (maks 2000 karakter)")
            return
        }
        viewModelScope.launch {
            beginMutation(MUT_FAQ)
            when (val res = repository.approveFaqSuggestion(suggestion.id, a, q)) {
                is ApiResult.Success -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = "Saran AI dijadikan FAQ aktif", snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun rejectSuggestion(suggestionId: String) {
        viewModelScope.launch {
            beginMutation(MUT_FAQ)
            when (val res = repository.rejectFaqSuggestion(suggestionId)) {
                is ApiResult.Success -> {
                    endMutation(MUT_FAQ)
                    _uiState.update { it.copy(snackbarMessage = "Saran AI ditolak", snackbarNonce = it.snackbarNonce + 1) }
                    loadChatHub()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_FAQ)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 6 & 10: PROFIL TOKO & PENGATURAN (GET/PATCH admin/pengaturan)
    // =========================================================================
    fun loadPengaturan(force: Boolean = false) {
        // AN-S3: jangan tumpuk muat pengaturan bila satu sudah berjalan.
        if (!force && _uiState.value.isProfileLoading) return
        // AN-S3: batalkan load lama — reload paksa pasca-mutasi tidak boleh
        // dibuang diam-diam bila load sejenis sedang berjalan.
        profileLoadJob?.cancel()
        // AN-S3: set flag SEBELUM launch.
        _uiState.update { it.copy(isProfileLoading = true) }
        profileLoadJob = viewModelScope.launch {
            when (val res = repository.getPengaturan()) {
                is ApiResult.Success -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(isProfileLoading = false, tenantProfile = res.data)
                    }
                }
                is ApiResult.Error -> {
                    ensureActive()
                    _uiState.update {
                        it.copy(isProfileLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun saveStoreProfile(
        context: Context,
        name: String,
        phone: String,
        address: String,
        localLogoUri: Uri?
    ) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanAddress = address.trim()
        if (cleanName.isEmpty() || cleanName.length > 100) {
            showMessage("Nama toko wajib 1–100 karakter")
            return
        }
        if (cleanPhone.length > 30) {
            showMessage("Nomor WhatsApp maksimal 30 karakter")
            return
        }
        if (cleanAddress.length > 300) {
            showMessage("Alamat maksimal 300 karakter")
            return
        }

        viewModelScope.launch {
            beginMutation(MUT_PROFILE)
            val patch = mutableMapOf<String, Any?>(
                "name" to cleanName,
                "phone" to cleanPhone.ifEmpty { null },
                "address" to cleanAddress.ifEmpty { null }
            )

            if (localLogoUri != null) {
                when (val uploadRes = repository.uploadImage(context, localLogoUri)) {
                    is ApiResult.Success -> patch["logoUrl"] = uploadRes.data
                    is ApiResult.Error -> {
                        endMutation(MUT_PROFILE)
                        _uiState.update { it.copy(snackbarMessage = uploadRes.message, snackbarNonce = it.snackbarNonce + 1) }
                        return@launch
                    }
                }
            }

            when (val res = repository.updatePengaturan(patch)) {
                is ApiResult.Success -> {
                    endMutation(MUT_PROFILE)
                    _uiState.update { it.copy(snackbarMessage = "Profil toko disimpan", snackbarNonce = it.snackbarNonce + 1) }
                    loadPengaturan(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PROFILE)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun saveOperationalSettings(
        manuallyClosed: Boolean,
        openTime: String,
        closeTime: String,
        storeLat: Double?,
        storeLng: Double?,
        deliveryRadiusKm: Double?,
        telegramChatId: String
    ) {
        val timeRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        val cleanOpen = openTime.trim().ifEmpty { null }
        val cleanClose = closeTime.trim().ifEmpty { null }
        if (cleanOpen != null && !timeRegex.matches(cleanOpen)) {
            showMessage("Format jam buka harus HH:MM (contoh 08:00)")
            return
        }
        if (cleanClose != null && !timeRegex.matches(cleanClose)) {
            showMessage("Format jam tutup harus HH:MM (contoh 22:00)")
            return
        }
        if ((storeLat == null) != (storeLng == null)) {
            showMessage("Koordinat latitude & longitude harus berpasangan")
            return
        }
        if (storeLat != null && (storeLat < -90.0 || storeLat > 90.0)) {
            showMessage("Latitude harus antara -90 dan 90")
            return
        }
        if (storeLng != null && (storeLng < -180.0 || storeLng > 180.0)) {
            showMessage("Longitude harus antara -180 dan 180")
            return
        }
        if (deliveryRadiusKm != null && (deliveryRadiusKm <= 0.0 || deliveryRadiusKm > 200.0)) {
            showMessage("Radius antar harus lebih dari 0 dan maksimal 200 km")
            return
        }
        val cleanTg = telegramChatId.trim()
        if (cleanTg.length > 20) {
            showMessage("Telegram Chat ID maksimal 20 digit")
            return
        }

        val patch = mapOf<String, Any?>(
            "manuallyClosed" to manuallyClosed,
            "openTime" to cleanOpen,
            "closeTime" to cleanClose,
            "storeLat" to storeLat,
            "storeLng" to storeLng,
            "deliveryRadiusKm" to deliveryRadiusKm,
            "telegramChatId" to cleanTg.ifEmpty { null }
        )

        viewModelScope.launch {
            beginMutation(MUT_SETTINGS)
            when (val res = repository.updatePengaturan(patch)) {
                is ApiResult.Success -> {
                    endMutation(MUT_SETTINGS)
                    _uiState.update { it.copy(snackbarMessage = "Pengaturan toko disimpan", snackbarNonce = it.snackbarNonce + 1) }
                    loadPengaturan(force = true)
                }
                is ApiResult.Error -> {
                    endMutation(MUT_SETTINGS)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun testSendTelegram(currentChatIdInput: String) {
        val cleanTg = currentChatIdInput.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingTelegram = true, lastTelegramTestMessage = null) }
            // Save updated Chat ID first if it changed and is non-empty
            if (cleanTg != _uiState.value.tenantProfile.telegramChatId.orEmpty()) {
                when (val saveRes = repository.updatePengaturan(mapOf("telegramChatId" to cleanTg.ifEmpty { null }))) {
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isTestingTelegram = false, snackbarMessage = saveRes.message, snackbarNonce = it.snackbarNonce + 1)
                        }
                        return@launch
                    }
                    is ApiResult.Success -> loadPengaturan(force = true)
                }
            }

            when (val res = repository.testTelegram()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isTestingTelegram = false,
                        lastTelegramTestMessage = "Pesan tes berhasil dikirim ke Telegram!",
                        snackbarMessage = "Pesan tes Telegram berhasil dikirim",
                        snackbarNonce = it.snackbarNonce + 1)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isTestingTelegram = false,
                        lastTelegramTestMessage = null,
                        snackbarMessage = res.message,
                        snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 7: PEMBAYARAN (GET / PUT full PaymentSettings)
    // =========================================================================
    fun loadPaymentSettings() {
        // AN-S3: klaim flag SEBELUM launch — guard atomik.
        if (!tryClaimLoading({ it.isPaymentLoading }, { copy(isPaymentLoading = true) })) return
        viewModelScope.launch {
            when (val res = repository.getPaymentSettings()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isPaymentLoading = false, paymentSettings = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isPaymentLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun savePaymentSettings(updated: PaymentSettings, successMessage: String = "Pengaturan pembayaran disimpan") {
        val sanitized = updated.copy(
            bankAccounts = updated.bankAccounts
                .filter { it.number.isNotBlank() }
                .take(10)
        )
        viewModelScope.launch {
            beginMutation(MUT_PAYMENT)
            when (val res = repository.updatePaymentSettings(sanitized)) {
                is ApiResult.Success -> {
                    endMutation(MUT_PAYMENT)
                    _uiState.update { it.copy(snackbarMessage = successMessage, snackbarNonce = it.snackbarNonce + 1) }
                    loadPaymentSettings()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PAYMENT)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    fun uploadQrisImageAndSave(context: Context, uri: Uri) {
        viewModelScope.launch {
            beginMutation(MUT_PAYMENT)
            when (val uploadRes = repository.uploadImage(context, uri)) {
                is ApiResult.Success -> {
                    val full = _uiState.value.paymentSettings.copy(qrisImageUrl = uploadRes.data)
                    when (val putRes = repository.updatePaymentSettings(full)) {
                        is ApiResult.Success -> {
                            endMutation(MUT_PAYMENT)
                            _uiState.update {
                                it.copy(snackbarMessage = "Gambar QRIS diperbarui", snackbarNonce = it.snackbarNonce + 1)
                            }
                            loadPaymentSettings()
                        }
                        is ApiResult.Error -> {
                            endMutation(MUT_PAYMENT)
                            _uiState.update {
                                it.copy(snackbarMessage = putRes.message, snackbarNonce = it.snackbarNonce + 1)
                            }
                        }
                    }
                }
                is ApiResult.Error -> {
                    endMutation(MUT_PAYMENT)
                    _uiState.update {
                        it.copy(snackbarMessage = uploadRes.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 8: TIPE PESANAN (GET / PUT admin/order-types)
    // =========================================================================
    fun loadOrderTypes() {
        // AN-S3: klaim flag SEBELUM launch — guard atomik.
        if (!tryClaimLoading({ it.isOrderTypesLoading }, { copy(isOrderTypesLoading = true) })) return
        viewModelScope.launch {
            when (val res = repository.getOrderTypes()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isOrderTypesLoading = false, orderTypesState = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isOrderTypesLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun saveOrderTypes(selectedTypes: List<String>) {
        val supported = _uiState.value.orderTypesState.dineInSupported
        val filtered = selectedTypes.filter { it != "DINE_IN" || supported }
        if (filtered.isEmpty()) {
            showMessage("Minimal pilih satu tipe pesanan aktif")
            return
        }
        viewModelScope.launch {
            beginMutation(MUT_ORDER_TYPES)
            when (val res = repository.updateOrderTypes(filtered)) {
                is ApiResult.Success -> {
                    endMutation(MUT_ORDER_TYPES)
                    _uiState.update {
                        it.copy(snackbarMessage = "Tipe pesanan disimpan", snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadOrderTypes()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_ORDER_TYPES)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 9: LAPORAN (GET admin/laporan?range=)
    // =========================================================================
    fun loadLaporan(period: ReportPeriod = _uiState.value.reportPeriod) {
        // AN-S3: guard atomik — klaim flag SEBELUM launch; hanya tolak bila
        // periode yang sama sedang dimuat.
        if (!tryClaimLoading(
                { it.isReportLoading && period == it.reportPeriod },
                { copy(isReportLoading = true, reportPeriod = period) }
            )) return
        viewModelScope.launch {
            when (val res = repository.getLaporan(range = period.apiRange, page = 1, limit = 500)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isReportLoading = false,
                        laporan = res.data,
                        laporanPage = 1,
                        // AN-R2: hasMore dari server.
                        hasMoreLaporan = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isReportLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    /** AN-R2: muat halaman rincian laporan berikutnya (append, agregat tetap). */
    fun loadMoreLaporan() {
        val current = _uiState.value
        if (current.isLoadingMoreLaporan || current.isReportLoading || !current.hasMoreLaporan) return
        val nextPage = current.laporanPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreLaporan = true) }
            when (val res = repository.getLaporan(range = current.reportPeriod.apiRange, page = nextPage, limit = 500)) {
                is ApiResult.Success -> _uiState.update { s ->
                    val existingIds = s.laporan.rincian.mapTo(HashSet()) { it.id }
                    val appended = res.data.rincian.filter { it.id !in existingIds }
                    s.copy(
                        isLoadingMoreLaporan = false,
                        laporan = s.laporan.copy(rincian = s.laporan.rincian + appended),
                        laporanPage = nextPage,
                        hasMoreLaporan = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreLaporan = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    // =========================================================================
    // SCREEN 11: TAGIHAN (GET admin/billing & POST admin/billing/proof)
    // =========================================================================
    fun loadBilling() {
        // AN-S3: klaim flag SEBELUM launch — guard atomik.
        if (!tryClaimLoading({ it.isBillingLoading }, { copy(isBillingLoading = true) })) return
        viewModelScope.launch {
            when (val res = repository.getBilling(page = 1, limit = 100)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isBillingLoading = false,
                        billing = res.data,
                        billingPage = 1,
                        // AN-R2: hasMore dari server.
                        hasMoreBilling = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isBillingLoading = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    /** AN-R2: muat halaman invoice berikutnya (append). Layar Tagihan saat
     *  ini hanya menampilkan 1 card teratas (perintah user, AN-R3) sehingga
     *  fungsi ini disiapkan untuk pemakaian mendatang tanpa mengubah tampilan. */
    fun loadMoreBilling() {
        val current = _uiState.value
        if (current.isLoadingMoreBilling || current.isBillingLoading || !current.hasMoreBilling) return
        val nextPage = current.billingPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreBilling = true) }
            when (val res = repository.getBilling(page = nextPage, limit = 100)) {
                is ApiResult.Success -> _uiState.update { s ->
                    val existingIds = s.billing.invoices.mapTo(HashSet()) { it.id }
                    val appended = res.data.invoices.filter { it.id !in existingIds }
                    s.copy(
                        isLoadingMoreBilling = false,
                        billing = s.billing.copy(invoices = s.billing.invoices + appended),
                        billingPage = nextPage,
                        hasMoreBilling = res.data.pagination.hasMore
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMoreBilling = false, snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                }
            }
        }
    }

    fun uploadBillingProof(context: Context, invoiceId: String, uri: Uri) {
        viewModelScope.launch {
            beginMutation(MUT_BILLING_PROOF)
            when (val res = repository.uploadBillingProof(context, invoiceId, uri)) {
                is ApiResult.Success -> {
                    endMutation(MUT_BILLING_PROOF)
                    _uiState.update {
                        it.copy(
                            snackbarMessage = "Bukti bayar diunggah. Cek AI berjalan di latar belakang.",
                            snackbarNonce = it.snackbarNonce + 1)
                    }
                    loadBilling()
                }
                is ApiResult.Error -> {
                    endMutation(MUT_BILLING_PROOF)
                    _uiState.update {
                        it.copy(snackbarMessage = res.message, snackbarNonce = it.snackbarNonce + 1)
                    }
                }
            }
        }
    }
}
