package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.BottomTab
import com.example.data.model.MoreScreen
import com.example.data.network.PohNetworkProvider
import com.example.fcm.PohFcmManager
import com.example.util.NetworkMonitor
import com.example.util.OrderAlertNotifier
import kotlinx.coroutines.delay
import com.example.ui.icons.PohIcons
import com.example.ui.screens.AppUpdateScreen
import com.example.ui.screens.ChatAiScreen
import com.example.ui.screens.LainnyaMenuScreen
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OnboardingPreferences
import com.example.ui.screens.PembayaranScreen
import com.example.ui.screens.PengaturanScreen
import com.example.ui.screens.PesananScreen
import com.example.ui.screens.ProdukScreen
import com.example.ui.screens.ProfilTokoScreen
import com.example.ui.screens.RingkasanScreen
import com.example.ui.screens.SplashOnboardingScreen
import com.example.ui.screens.SuperadminScreen
import com.example.ui.screens.TagihanScreen
import com.example.ui.screens.TipePesananScreen
import com.example.ui.screens.VerifikasiScreen
import com.example.ui.theme.DarkGlassBackdrop
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohGlassNavFill
import com.example.ui.theme.PohGlassToastBanner
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOfflineGlassBanner
import com.example.ui.theme.PohOrderTheme
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import com.example.ui.theme.liquidBubbleSurface
import com.example.ui.theme.liquidEntrance
import com.example.ui.theme.pressScaleFeedback
import com.example.updater.AppUpdaterManager
import com.example.updater.ManualCheckOutcome
import com.example.viewmodel.AuthStatus
import com.example.viewmodel.PohAdminUiState
import com.example.viewmodel.PohAdminViewModel

data class PendingNotificationRoute(
    val orderId: String?,
    val nonce: Long
)

class MainActivity : ComponentActivity() {
    private var pendingNotificationRoute by mutableStateOf<PendingNotificationRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PohNetworkProvider.init(applicationContext)
        PohThemeState.init(applicationContext)
        NetworkMonitor.init(applicationContext)
        OrderAlertNotifier.ensureChannel(applicationContext)
        PohFcmManager.init(applicationContext)
        handleNotificationIntent(intent)
        val initialBarStyle = if (PohThemeState.isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = initialBarStyle,
            navigationBarStyle = initialBarStyle
        )
        setContent {
            val isDark = PohThemeState.isDark
            val view = LocalView.current
            SideEffect {
                runCatching {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDark
                    controller.isAppearanceLightNavigationBars = !isDark
                }
            }
            PohOrderTheme(darkTheme = isDark) {
                PohOrderAdminApp(
                    pendingNotificationRoute = pendingNotificationRoute,
                    onNotificationRouteConsumed = { pendingNotificationRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val orderId = intent.getStringExtra(PohFcmManager.EXTRA_ORDER_ID)
            ?: intent.getStringExtra("orderId")
        val isFromOrderNotification = intent.action == PohFcmManager.ACTION_OPEN_ORDER ||
            !orderId.isNullOrBlank()
        if (isFromOrderNotification) {
            pendingNotificationRoute = PendingNotificationRoute(
                orderId = orderId?.trim()?.takeIf { it.isNotEmpty() },
                nonce = System.nanoTime()
            )
            intent.removeExtra(PohFcmManager.EXTRA_ORDER_ID)
            intent.removeExtra("orderId")
        }
    }
}

@Composable
fun PohOrderAdminApp(
    viewModel: PohAdminViewModel = viewModel(),
    pendingNotificationRoute: PendingNotificationRoute? = null,
    onNotificationRouteConsumed: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOnline by NetworkMonitor.isOnline.collectAsStateWithLifecycle()
    val updateState by AppUpdaterManager.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasSeenSplash by remember(context) {
        mutableStateOf(OnboardingPreferences.hasSeenSplash(context))
    }
    var forceReplaySplash by remember { mutableStateOf(false) }
    var enteredLoginFromStep3 by remember { mutableStateOf(false) }
    var loginEntranceNonce by remember { mutableIntStateOf(0) }
    val showSplash = !hasSeenSplash || forceReplaySplash

    val fcmNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Do not force or prompt again if denied; token registration proceeds regardless.
    }

    LaunchedEffect(state.authStatus, showSplash) {
        if (state.authStatus == AuthStatus.AUTHENTICATED && !showSplash) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !PohFcmManager.hasNotificationPermission(context) &&
                !PohFcmManager.hasRequestedNotificationPermission(context)
            ) {
                PohFcmManager.markNotificationPermissionRequested(context)
                fcmNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            AppUpdaterManager.checkAutomaticallyOncePerColdStart(context)
        } else if (
            state.authStatus == AuthStatus.SUPERADMIN_AUTHENTICATED && !showSplash
        ) {
            // Superadmin tidak memakai token FCM admin toko, tetapi tetap
            // menerima pemeriksaan update aplikasi.
            AppUpdaterManager.checkAutomaticallyOncePerColdStart(context)
        }
    }

    LaunchedEffect(pendingNotificationRoute, state.authStatus, showSplash) {
        val route = pendingNotificationRoute
        if (route != null && state.authStatus == AuthStatus.AUTHENTICATED && !showSplash) {
            viewModel.openOrderFromNotification(route.orderId)
            onNotificationRouteConsumed()
        }
    }

    LaunchedEffect(isOnline) {
        viewModel.onConnectivityChanged(isOnline)
    }

    // Foreground silent polling every 45s while authenticated and online
    LaunchedEffect(state.authStatus, state.isOnline, lifecycleOwner) {
        if (state.authStatus == AuthStatus.AUTHENTICATED && state.isOnline) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(45_000L)
                    viewModel.pollSilently(context)
                }
            }
        }
    }

    // AN-R6: antrean snackbar — dua pesan <350ms berurutan sebelumnya
    // saling membatalkan (LaunchedEffect keyed by nonce me-restart saat
    // nonce berubah, efek pertama di-cancel selagi delay(350), sehingga
    // hanya pesan terakhir yang tampil). Pesan kini masuk antrean tanpa
    // suspension (tidak bisa dibatalkan di tengah jalan) dan ditampilkan
    // satu per satu oleh satu loop drainer yang hidup terus.
    val snackbarQueue = remember { ArrayDeque<String>() }
    LaunchedEffect(state.snackbarNonce) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarQueue.addLast(msg)
            viewModel.clearSnackbar()
        }
    }
    LaunchedEffect(snackbarQueue) {
        while (true) {
            val msg = snackbarQueue.removeFirstOrNull()
            if (msg == null) {
                delay(100)
                continue
            }
            // Jeda singkat agar dialog yang sedang ditutup sempat hilang dulu.
            // SnackbarHost ada di konten utama, sedangkan Dialog adalah window
            // terpisah DI ATAS konten — snackbar yang muncul selagi dialog
            // masih menutup akan tertutup dialog dan tidak kelihatan.
            delay(350)
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val shouldBackToRingkasan = state.authStatus == AuthStatus.AUTHENTICATED &&
        !showSplash &&
        state.currentTab != BottomTab.RINGKASAN &&
        state.selectedOrderId == null &&
        state.selectedChatSessionId == null &&
        (state.currentTab != BottomTab.LAINNYA || state.currentMoreScreen == MoreScreen.MENU)
    BackHandler(enabled = shouldBackToRingkasan) {
        viewModel.selectTab(BottomTab.RINGKASAN)
    }

    DarkGlassBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = if (showSplash) "splash" else "app",
                transitionSpec = {
                    if (targetState == "app") {
                        (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(560, easing = FastOutSlowInEasing)) { it / 18 } +
                            scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))) togetherWith
                            (fadeOut(tween(260)) + slideOutVertically(tween(340)) { -it / 24 } +
                                scaleOut(targetScale = 1.04f, animationSpec = tween(340)))
                    } else {
                        (fadeIn(tween(360)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))) togetherWith
                            (fadeOut(tween(220)) + scaleOut(targetScale = 0.96f, animationSpec = tween(220)))
                    }
                },
                label = "splash_app_transition"
            ) { mode ->
                when (mode) {
                    "splash" -> {
                        SplashOnboardingScreen(
                            onFinished = { completedStep3 ->
                                enteredLoginFromStep3 = completedStep3
                                loginEntranceNonce += 1
                                forceReplaySplash = false
                                hasSeenSplash = true
                                OnboardingPreferences.markSplashCompleted(context)
                            }
                        )
                    }
                    else -> AnimatedContent(
                        targetState = state.authStatus,
                        transitionSpec = {
                            (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                                slideInVertically(tween(560, easing = FastOutSlowInEasing)) { it / 16 } +
                                scaleIn(
                                    initialScale = 0.92f,
                                    animationSpec = spring(
                                        dampingRatio = 0.62f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )) togetherWith
                                (fadeOut(tween(260)) +
                                    slideOutVertically(tween(340)) { -it / 22 } +
                                    scaleOut(targetScale = 1.04f, animationSpec = tween(340))) using
                                SizeTransform(clip = false)
                        },
                        label = "liquid_auth_transition"
                    ) { authStatus ->
                        when (authStatus) {
                AuthStatus.CHECKING -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.liquidEntrance()
                        ) {
                            CircularProgressIndicator(
                                color = PohMint,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Memeriksa sesi admin...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PohTextSecondary
                            )
                        }
                    }
                }

                AuthStatus.UNAUTHENTICATED -> {
                    LoginScreen(
                        isLoading = state.isLoggingIn,
                        errorMessage = state.loginError,
                        onLogin = viewModel::login,
                        onShowIntro = { forceReplaySplash = true },
                        entranceKey = loginEntranceNonce,
                        fromOnboardingStep3 = enteredLoginFromStep3
                    )
                }

                AuthStatus.SUPERADMIN_AUTHENTICATED -> {
                    SuperadminScreen(
                        state = state,
                        onSelectTab = viewModel::selectSuperadminTab,
                        onRefresh = viewModel::loadSuperadminBundle,
                        onUpdateTenant = viewModel::updateSuperadminTenant,
                        onUpdateInvoice = viewModel::updateSuperadminInvoice,
                        onRecheckInvoice = viewModel::recheckSuperadminInvoice,
                        onMarkNotificationRead = viewModel::markSuperadminNotificationRead,
                        onUpdateLead = viewModel::updateSuperadminLead,
                        onDeleteLead = viewModel::deleteSuperadminLead,
                        onUpdateProfile = viewModel::updateSuperadminProfile,
                        onChangePassword = viewModel::changeSuperadminPassword,
                        onClearPasswordError = viewModel::clearPasswordChangeError,
                        onLogout = { viewModel.logout(context) }
                    )
                }

                AuthStatus.AUTHENTICATED -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 720.dp

                        if (isExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            ) {
                                FloatingGlassSideRail(
                                    currentTab = state.currentTab,
                                    verificationBadgeCount = state.pendingVerificationCount,
                                    onSelectTab = viewModel::selectTab
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                                        MainScreenContent(
                                            state = state,
                                            viewModel = viewModel,
                                            onReplayIntro = { forceReplaySplash = true },
                                            isCheckingUpdate = updateState.isManualCheckRunning,
                                            onCheckForUpdate = {
                                                AppUpdaterManager.checkManually(context) { outcome ->
                                                    when (outcome) {
                                                        is ManualCheckOutcome.AlreadyUpToDate ->
                                                            viewModel.showMessage("Aplikasi sudah versi terbaru (v${outcome.currentVersion})")
                                                        is ManualCheckOutcome.Failed ->
                                                            viewModel.showMessage(outcome.message)
                                                        is ManualCheckOutcome.UpdateFound -> Unit
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                MainScreenContent(
                                    state = state,
                                    viewModel = viewModel,
                                    onReplayIntro = { forceReplaySplash = true },
                                    isCheckingUpdate = updateState.isManualCheckRunning,
                                    onCheckForUpdate = {
                                        AppUpdaterManager.checkManually(context) { outcome ->
                                            when (outcome) {
                                                is ManualCheckOutcome.AlreadyUpToDate ->
                                                    viewModel.showMessage("Aplikasi sudah versi terbaru (v${outcome.currentVersion})")
                                                is ManualCheckOutcome.Failed ->
                                                    viewModel.showMessage(outcome.message)
                                                is ManualCheckOutcome.UpdateFound -> Unit
                                            }
                                        }
                                    }
                                )

                                FloatingPillBottomNav(
                                    currentTab = state.currentTab,
                                    verificationBadgeCount = state.pendingVerificationCount,
                                    onSelectTab = viewModel::selectTab,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
                        }
                    }
                }
            }

            // Offline Glass Status Banner
            AnimatedVisibility(
                visible = !state.isOnline && !showSplash,
                enter = fadeIn(tween(320)) + expandVertically(
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
                ) + slideInVertically(tween(420, easing = FastOutSlowInEasing)) { -it } +
                    scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(240)) +
                    slideOutVertically(tween(260)) { -it } + scaleOut(targetScale = 0.94f, animationSpec = tween(220)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                PohOfflineGlassBanner()
            }

            // Global Theme-Adaptive Top Glass Toast Alert
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = if (!state.isOnline && !showSplash) 68.dp else 10.dp)
            ) { data ->
                PohGlassToastBanner(snackbarData = data)
            }

            // Blocking Fullscreen In-App Updater (shown strictly when a newer release exists)
            // K3: hanya tampil saat sudah login — bila overlay tampil saat belum
            // login (mis. sesudah logout), ia menutupi LoginScreen dan pengguna
            // tidak bisa login kembali tanpa menyelesaikan update.
            AnimatedVisibility(
                visible = updateState.isBlockingFullscreenVisible &&
                    (state.authStatus == AuthStatus.AUTHENTICATED ||
                        state.authStatus == AuthStatus.SUPERADMIN_AUTHENTICATED),
                enter = fadeIn(tween(420)) + slideInVertically(tween(560, easing = FastOutSlowInEasing)) { it / 12 } +
                    scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(tween(260)) + slideOutVertically(tween(340)) { it / 16 } +
                    scaleOut(targetScale = 0.96f, animationSpec = tween(300))
            ) {
                AppUpdateScreen(
                    updateState = updateState,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MainScreenContent(
    state: PohAdminUiState,
    viewModel: PohAdminViewModel,
    onReplayIntro: () -> Unit,
    isCheckingUpdate: Boolean,
    onCheckForUpdate: () -> Unit
) {
    AnimatedContent(
        targetState = Pair(state.currentTab, state.currentMoreScreen),
        transitionSpec = {
            val tabDirection = targetState.first.ordinal - initialState.first.ordinal
            val moreDirection = when {
                targetState.first != initialState.first -> 0
                initialState.second == MoreScreen.MENU &&
                    targetState.second != MoreScreen.MENU -> 1
                initialState.second != MoreScreen.MENU &&
                    targetState.second == MoreScreen.MENU -> -1
                else -> 0
            }
            val direction = when {
                tabDirection > 0 || moreDirection > 0 -> 1
                tabDirection < 0 || moreDirection < 0 -> -1
                else -> 1
            }
            (fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                slideInHorizontally(tween(520, easing = FastOutSlowInEasing)) {
                    direction * it / 5
                } +
                slideInVertically(tween(520, easing = FastOutSlowInEasing)) { it / 28 } +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.64f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )) togetherWith
                (fadeOut(tween(240)) +
                    slideOutHorizontally(tween(360, easing = FastOutSlowInEasing)) {
                        -direction * it / 7
                    } +
                    slideOutVertically(tween(360)) { -it / 36 } +
                    scaleOut(targetScale = 0.97f, animationSpec = tween(320))) using
                SizeTransform(clip = false)
        },
        label = "liquid_screen_transition"
    ) { (tab, moreScreen) ->
        when (tab) {
            BottomTab.RINGKASAN -> RingkasanScreen(
                state = state,
                onRefresh = viewModel::refreshDashboardBundle,
                onToggleStoreOpen = viewModel::toggleStoreOpenStatus,
                onSelectChartRange = viewModel::selectChartRange,
                onOpenOrder = viewModel::openOrderDetail,
                onJumpToTab = viewModel::selectTab,
                onOpenNotification = viewModel::openNotification,
                onMarkAllNotificationsRead = viewModel::markAllNotificationsRead
            )

            BottomTab.PESANAN -> PesananScreen(
                state = state,
                onRefresh = { viewModel.loadOrders(state.orderFilter) },
                onSelectFilter = viewModel::loadOrders,
                onSearchChange = viewModel::setOrderSearch,
                onOpenOrder = viewModel::openOrderDetail,
                onCloseOrder = viewModel::closeOrderDetail,
                onUpdateStatus = viewModel::updateOrderStatus,
                onShowMessage = viewModel::showMessage,
                onLoadMore = viewModel::loadMoreOrders
            )

            BottomTab.VERIFIKASI -> VerifikasiScreen(
                state = state,
                onRefresh = { viewModel.loadVerifications(state.verificationTabStatus) },
                onSelectStatusTab = viewModel::loadVerifications,
                onApprove = viewModel::approveVerificationOrder,
                onReject = viewModel::rejectVerificationOrder
            )

            BottomTab.PRODUK -> ProdukScreen(
                state = state,
                onRefresh = viewModel::loadProductsAndCategories,
                onUpsertProduct = viewModel::upsertProduct,
                onDeleteProduct = viewModel::deleteProduct,
                onToggleProductActive = viewModel::toggleProductActive,
                onUpsertCategory = viewModel::upsertCategory,
                onDeleteCategory = viewModel::deleteCategory,
                onLoadMoreProducts = viewModel::loadMoreProducts
            )

            BottomTab.CHAT -> ChatAiScreen(
                state = state,
                onRefresh = viewModel::loadChatHub,
                onOpenSession = viewModel::openChatSession,
                onCloseSession = viewModel::closeChatSession,
                onDeleteSession = viewModel::deleteChatSession,
                onUpsertFaq = viewModel::upsertFaq,
                onToggleFaqActive = viewModel::toggleFaqActive,
                onDeleteFaq = viewModel::deleteFaq,
                onApproveSuggestion = viewModel::approveSuggestion,
                onRejectSuggestion = viewModel::rejectSuggestion,
                onLoadMoreSessions = viewModel::loadMoreChatSessions,
                onLoadMoreFaqs = viewModel::loadMoreFaqs,
                onShowMessage = viewModel::showMessage
            )

            BottomTab.LAINNYA -> when (moreScreen) {
                MoreScreen.MENU -> LainnyaMenuScreen(
                    state = state,
                    onNavigate = viewModel::openMoreScreen,
                    onChangePassword = viewModel::changePassword,
                    onClearPasswordError = viewModel::clearPasswordChangeError,
                    onReplayIntro = onReplayIntro,
                    onLogout = viewModel::logout,
                    onShowMessage = viewModel::showMessage,
                    isCheckingUpdate = isCheckingUpdate,
                    onCheckForUpdate = onCheckForUpdate
                )
                MoreScreen.PROFIL_TOKO -> ProfilTokoScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onSave = viewModel::saveStoreProfile,
                    onShowMessage = viewModel::showMessage
                )
                MoreScreen.PEMBAYARAN -> PembayaranScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onSavePaymentSettings = viewModel::savePaymentSettings,
                    onUploadQris = viewModel::uploadQrisImageAndSave,
                    onShowMessage = viewModel::showMessage
                )
                MoreScreen.TIPE_PESANAN -> TipePesananScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onSave = viewModel::saveOrderTypes
                )
                MoreScreen.LAPORAN -> LaporanScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onSelectPeriod = viewModel::loadLaporan,
                    onShowMessage = viewModel::showMessage
                )
                MoreScreen.PENGATURAN -> PengaturanScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onSaveSettings = viewModel::saveOperationalSettings,
                    onTestTelegram = viewModel::testSendTelegram,
                    onShowMessage = viewModel::showMessage
                )
                MoreScreen.TAGIHAN -> TagihanScreen(
                    state = state,
                    onBack = viewModel::backToMoreMenu,
                    onRefresh = viewModel::loadBilling,
                    onUploadProof = viewModel::uploadBillingProof,
                    onShowMessage = viewModel::showMessage
                )
            }
        }
    }
}

private fun bottomTabIcon(tab: BottomTab): ImageVector = when (tab) {
    BottomTab.RINGKASAN -> PohIcons.Home
    BottomTab.PESANAN -> PohIcons.Receipt
    BottomTab.VERIFIKASI -> PohIcons.Card
    BottomTab.PRODUK -> PohIcons.Box
    BottomTab.CHAT -> PohIcons.Chat
    BottomTab.LAINNYA -> PohIcons.Grid
}

@Composable
private fun FloatingPillBottomNav(
    currentTab: BottomTab,
    verificationBadgeCount: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(50)
    Surface(
        shape = pillShape,
        color = PohGlassNavFill,
        shadowElevation = 22.dp,
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.72f),
                    PohMint.copy(alpha = 0.58f),
                    PohTealAccent.copy(alpha = 0.34f),
                    PohBorderSubtle
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .liquidEntrance()
            .liquidBubbleSurface(50.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val segmentWidth = maxWidth / BottomTab.entries.size
            val lensOffset by animateDpAsState(
                targetValue = segmentWidth * currentTab.ordinal,
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquid_admin_nav_lens_offset"
            )
            val lensScale = remember { Animatable(1f) }
            LaunchedEffect(currentTab) {
                lensScale.snapTo(0.90f)
                lensScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.48f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = lensOffset, y = (-5).dp)
                    .width(segmentWidth)
                    .height(64.dp)
                    .graphicsLayer {
                        scaleX = lensScale.value
                        scaleY = 1.05f
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = PohTealAccent.copy(alpha = 0.58f),
                        spotColor = PohTealAccent.copy(alpha = 0.68f)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.30f),
                                PohMint.copy(alpha = 0.34f),
                                PohTealAccent.copy(alpha = 0.46f),
                                PohTealPrimary.copy(alpha = 0.58f)
                            )
                        )
                    )
                    .liquidBubbleSurface(50.dp)
                    .border(
                        width = 1.25.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.88f),
                                PohMint.copy(alpha = 0.72f),
                                Color(0xFFFF6482).copy(alpha = 0.30f),
                                PohTealAccent.copy(alpha = 0.64f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val badgeCount = if (tab == BottomTab.VERIFIKASI) verificationBadgeCount else 0
                    val interactionSource = remember { MutableInteractionSource() }
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) Color.White else PohTextMuted,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        label = "liquid_nav_tint"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.10f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.52f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "liquid_nav_item_scale"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .pressScaleFeedback(interactionSource, pressedScale = 0.92f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(color = PohMint.copy(alpha = 0.24f))
                            ) { onSelectTab(tab) }
                            .testTag("nav_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(itemScale)
                        ) {
                            Box {
                                Icon(
                                    imageVector = bottomTabIcon(tab),
                                    contentDescription = tab.label,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = badgeCount > 0,
                                    enter = fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.4f,
                                        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                                    ),
                                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.4f, animationSpec = tween(160)),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(PohDanger)
                                            .border(1.5.dp, PohCharcoalBg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (badgeCount > 9) "9+" else "$badgeCount",
                                            fontSize = 9.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = iconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassSideRail(
    currentTab: BottomTab,
    verificationBadgeCount: Int,
    onSelectTab: (BottomTab) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(36.dp),
        color = PohGlassNavFill,
        shadowElevation = 22.dp,
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.68f),
                    PohMint.copy(alpha = 0.52f),
                    PohTealAccent.copy(alpha = 0.32f)
                )
            )
        ),
        modifier = Modifier
            .padding(12.dp)
            .width(96.dp)
            .fillMaxHeight()
            .liquidEntrance()
            .liquidBubbleSurface(36.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 8.dp)
        ) {
            val lensOffset by animateDpAsState(
                targetValue = 72.dp + (68.dp * currentTab.ordinal),
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquid_side_rail_lens_offset"
            )
            val lensScale = remember { Animatable(1f) }
            LaunchedEffect(currentTab) {
                lensScale.snapTo(0.90f)
                lensScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.48f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            Box(
                modifier = Modifier
                    .offset(y = lensOffset)
                    .fillMaxWidth()
                    .height(64.dp)
                    .graphicsLayer {
                        scaleX = 1.04f
                        scaleY = lensScale.value
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = PohTealAccent.copy(alpha = 0.58f),
                        spotColor = PohTealAccent.copy(alpha = 0.68f)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.30f),
                                PohMint.copy(alpha = 0.34f),
                                PohTealAccent.copy(alpha = 0.46f),
                                PohTealPrimary.copy(alpha = 0.58f)
                            )
                        )
                    )
                    .liquidBubbleSurface(50.dp)
                    .border(
                        width = 1.25.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.88f),
                                PohMint.copy(alpha = 0.72f),
                                Color(0xFFFF6482).copy(alpha = 0.30f),
                                PohTealAccent.copy(alpha = 0.64f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "POH",
                    style = MaterialTheme.typography.titleMedium,
                    color = PohMint,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.height(24.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                BottomTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val badge = if (tab == BottomTab.VERIFIKASI) verificationBadgeCount else 0
                    val tint by animateColorAsState(
                        targetValue = if (selected) Color.White else PohTextMuted,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        label = "liquid_side_rail_tint"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.10f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.52f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "liquid_side_rail_item_scale"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.scale(itemScale)
                        ) {
                            Box {
                                Icon(
                                    imageVector = bottomTabIcon(tab),
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = badge > 0,
                                    enter = fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.4f,
                                        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                                    ),
                                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.4f, animationSpec = tween(160)),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clip(CircleShape)
                                            .background(PohDanger),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$badge", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
