package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AiFlag
import com.example.data.model.BillingPaymentMethod
import com.example.data.model.Invoice
import com.example.data.model.InvoiceStatus
import com.example.data.model.ProofResult
import com.example.data.model.formatIsoDateOnlyWib
import com.example.data.model.resolvePohImageUrl
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassOverlayLoadingBar
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassPullToRefresh
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.InteractiveMapPinCard
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohInfoBg
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.PohWarning
import com.example.ui.theme.PohWarningBg
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SubScreenTopBar
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.rememberIsListScrolled
import com.example.util.CoordinateParser
import com.example.util.OrderAlertNotifier
import com.example.util.PohAdminUtils
import com.example.viewmodel.PohAdminUiState
import com.example.viewmodel.PohAdminViewModel
import java.util.Locale

// ============================================================================
// SCREEN 10: PENGATURAN (GET/PATCH admin/pengaturan + POST admin/telegram-test)
// ============================================================================
@Composable
fun PengaturanScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onSaveSettings: (Boolean, String, String, Double?, Double?, Double?, String) -> Unit,
    onTestTelegram: (String) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val p = state.tenantProfile
    var isClosed by remember(p) { mutableStateOf(p.manuallyClosed) }
    var openTime by remember(p) { mutableStateOf(p.openTime.orEmpty()) }
    var closeTime by remember(p) { mutableStateOf(p.closeTime.orEmpty()) }
    var lat by remember(p) { mutableStateOf(p.storeLat) }
    var lng by remember(p) { mutableStateOf(p.storeLng) }
    var latInput by remember(p) { mutableStateOf(p.storeLat?.let { String.format(Locale.US, "%.6f", it) }.orEmpty()) }
    var lngInput by remember(p) { mutableStateOf(p.storeLng?.let { String.format(Locale.US, "%.6f", it) }.orEmpty()) }
    var mapsLinkInput by remember { mutableStateOf("") }
    var isFetchingGps by remember { mutableStateOf(false) }

    var radiusText by remember(p) {
        mutableStateOf(
            p.deliveryRadiusKm?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            }.orEmpty()
        )
    }
    var telegramChatId by remember(p) { mutableStateOf(p.telegramChatId.orEmpty()) }

    var orderSoundEnabled by remember { mutableStateOf(OrderAlertNotifier.isSoundEnabled(context)) }
    var hasNotifPermission by remember { mutableStateOf(OrderAlertNotifier.hasNotificationPermission(context)) }

    val applyCoordinates: (Double, Double) -> Unit = { newLat, newLng ->
        lat = newLat
        lng = newLng
        latInput = String.format(Locale.US, "%.6f", newLat)
        lngInput = String.format(Locale.US, "%.6f", newLng)
    }

    val requestCurrentGps: () -> Unit = {
        isFetchingGps = true
        fetchDeviceLocation(
            context = context,
            onResult = { newLat, newLng ->
                isFetchingGps = false
                applyCoordinates(newLat, newLng)
                onShowMessage("Lokasi GPS toko berhasil diperbarui")
            },
            onFailure = { msg ->
                isFetchingGps = false
                onShowMessage(msg)
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestCurrentGps()
        } else {
            onShowMessage("Izin lokasi ditolak. Anda tetap bisa tempel link Google Maps atau isi koordinat manual.")
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onShowMessage("Notifikasi pesanan baru diaktifkan")
        } else {
            onShowMessage("Izin notifikasi ditolak; suara dalam aplikasi tetap dapat digunakan.")
        }
    }

    val parsedRadius: Double? = radiusText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
    val openTimeError = if (!PohAdminUtils.isValidTimeHhMm(openTime)) "Format HH:MM (mis. 08:00)" else null
    val closeTimeError = if (!PohAdminUtils.isValidTimeHhMm(closeTime)) "Format HH:MM (mis. 22:00)" else null
    val parsedLatVal = latInput.trim().toDoubleOrNull()
    val parsedLngVal = lngInput.trim().toDoubleOrNull()
    val latError = if (latInput.isNotBlank() && (parsedLatVal == null || parsedLatVal !in -90.0..90.0)) "Harus -90 s/d 90" else null
    val lngError = if (lngInput.isNotBlank() && (parsedLngVal == null || parsedLngVal !in -180.0..180.0)) "Harus -180 s/d 180" else null
    val radiusError = when {
        radiusText.isBlank() -> null
        parsedRadius == null -> "Masukkan angka valid"
        parsedRadius <= 0.0 || parsedRadius > 200.0 -> "Harus antara 0.1 – 200 km"
        else -> null
    }
    val displayLat = lat ?: -6.2088
    val displayLng = lng ?: 106.8456

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        // 1. Tutup Sementara Toggle
        item {
            GlassCard(highlightBorder = isClosed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        GlassIconBadge(
                            icon = PohIcons.Store,
                            tint = if (isClosed) PohDanger else PohSuccess,
                            bgColor = if (isClosed) PohDangerBg else PohSuccessBg
                        )
                        Column {
                            Text("Tutup Sementara", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text(
                                text = if (isClosed) "Pesanan baru sedang dijeda" else "Toko buka sesuai jam operasional",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isClosed) PohDanger else PohTextSecondary
                            )
                        }
                    }
                    GlassSwitch(
                        checked = isClosed,
                        onCheckedChange = { isClosed = it },
                        tag = "temp_close_toggle"
                    )
                }
            }
        }

        // 2. Jam Buka / Tutup (kosong = buka 24 jam)
        item {
            GlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassIconBadge(icon = PohIcons.Clock, tint = PohMint)
                    Column {
                        Text("Jam Operasional", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                        Text("Format HH:MM (WIB) • Kosongkan untuk buka 24 jam", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassTextField(
                        value = openTime,
                        onValueChange = { if (it.length <= 5) openTime = it },
                        label = "Jam Buka",
                        placeholder = "08:00",
                        errorText = openTimeError,
                        modifier = Modifier.weight(1f),
                        tag = "open_time_input"
                    )
                    GlassTextField(
                        value = closeTime,
                        onValueChange = { if (it.length <= 5) closeTime = it },
                        label = "Jam Tutup",
                        placeholder = "22:00",
                        errorText = closeTimeError,
                        modifier = Modifier.weight(1f),
                        tag = "close_time_input"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("08:00" to "21:00", "09:00" to "22:00", "" to "").forEach { (o, c) ->
                        val chipLabel = if (o.isEmpty()) "24 Jam" else "$o–$c"
                        val isActivePreset = openTime.trim() == o && closeTime.trim() == c
                        val chipBg by animateColorAsState(
                            targetValue = if (isActivePreset) PohTealPrimary else PohGlassFill,
                            animationSpec = tween(180),
                            label = "preset_bg_$chipLabel"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (isActivePreset) PohMint.copy(alpha = 0.72f) else PohBorderGlass,
                            animationSpec = tween(180),
                            label = "preset_border_$chipLabel"
                        )
                        val chipText by animateColorAsState(
                            targetValue = if (isActivePreset) PohOnAccent else PohMint,
                            animationSpec = tween(180),
                            label = "preset_text_$chipLabel"
                        )
                        Surface(
                            onClick = {
                                openTime = o
                                closeTime = c
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = chipBg,
                            border = BorderStroke(1.dp, chipBorder)
                        ) {
                            Text(
                                text = chipLabel,
                                style = MonoMetricSmall,
                                color = chipText,
                                fontWeight = if (isActivePreset) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Lokasi & Radius Antar (Map Pin + Radius KM, empty = no limit)
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        GlassIconBadge(icon = PohIcons.MapPin, tint = PohTealAccent)
                        Column {
                            Text("Lokasi & Radius Antar", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text("Ketuk peta atur pin • server sinkronkan alamat otomatis", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = if (parsedRadius == null) "Tanpa Batas" else "${radiusText} km",
                        color = if (parsedRadius == null) PohInfo else PohMint
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                InteractiveMapPinCard(
                    latitude = displayLat,
                    longitude = displayLng,
                    label = if (lat != null && lng != null) p.name.ifBlank { "Titik Toko" } else "Belum ada pin (ketuk peta)",
                    radiusKm = parsedRadius,
                    interactive = true,
                    onLocationPicked = { newLat, newLng ->
                        applyCoordinates(newLat, newLng)
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassOutlinedButton(
                        text = if (isFetchingGps) "Mengambil GPS..." else "Gunakan GPS Saat Ini",
                        icon = PohIcons.Navigation,
                        tint = PohMint,
                        enabled = !isFetchingGps,
                        modifier = Modifier.weight(1f),
                        tag = "use_current_gps_button",
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                requestCurrentGps()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                    if (lat != null && lng != null) {
                        GlassOutlinedButton(
                            text = "Hapus",
                            icon = PohIcons.X,
                            tint = PohTextSecondary,
                            tag = "clear_location_pin_button",
                            onClick = {
                                lat = null
                                lng = null
                                latInput = ""
                                lngInput = ""
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassTextField(
                        value = mapsLinkInput,
                        onValueChange = { mapsLinkInput = it },
                        label = "Tempel Link Google Maps / Koordinat",
                        placeholder = "Contoh: -6.2088, 106.8456",
                        leadingIcon = PohIcons.MapPin,
                        modifier = Modifier.weight(1f),
                        tag = "maps_link_input"
                    )
                    GlassOutlinedButton(
                        text = "Pakai",
                        tint = PohTealAccent,
                        enabled = mapsLinkInput.isNotBlank(),
                        tag = "apply_maps_link_button",
                        onClick = {
                            val parsed = CoordinateParser.parse(mapsLinkInput)
                            if (parsed != null) {
                                applyCoordinates(parsed.first, parsed.second)
                                mapsLinkInput = ""
                                onShowMessage("Koordinat lokasi berhasil diterapkan")
                            } else {
                                onShowMessage("Format koordinat / link Google Maps tidak dikenali")
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextField(
                        value = latInput,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() || it == '.' || it == '-' }
                            latInput = clean
                            val parsedLat = clean.toDoubleOrNull()
                            val parsedLng = lngInput.toDoubleOrNull()
                            if (CoordinateParser.isValid(parsedLat, parsedLng)) {
                                lat = parsedLat
                                lng = parsedLng
                            }
                        },
                        label = "Latitude",
                        placeholder = "-6.208800",
                        errorText = latError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        tag = "store_lat_input"
                    )
                    GlassTextField(
                        value = lngInput,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() || it == '.' || it == '-' }
                            lngInput = clean
                            val parsedLat = latInput.toDoubleOrNull()
                            val parsedLng = clean.toDoubleOrNull()
                            if (CoordinateParser.isValid(parsedLat, parsedLng)) {
                                lat = parsedLat
                                lng = parsedLng
                            }
                        },
                        label = "Longitude",
                        placeholder = "106.845600",
                        errorText = lngError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        tag = "store_lng_input"
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                GlassTextField(
                    value = radiusText,
                    onValueChange = { input ->
                        radiusText = input.filter { it.isDigit() || it == '.' }
                    },
                    label = "Radius Antar Maksimal (km, 0.1–200)",
                    placeholder = "Kosongkan = tanpa batas",
                    errorText = radiusError,
                    supportingText = if (parsedRadius == null) {
                        "Kosong = Tanpa batas jarak pengiriman"
                    } else {
                        "Pengantaran dibatasi maksimal $radiusText km dari titik toko"
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = PohIcons.Delivery,
                    tag = "delivery_radius_input"
                )
            }
        }

        // 4. Notifikasi Telegram Chat ID + POST admin/telegram-test
        item {
            GlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassIconBadge(icon = PohIcons.Send, tint = PohInfo, bgColor = PohInfoBg)
                    Column {
                        Text("Notifikasi Telegram", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                        Text("Pastikan sudah membuka @pohagent_bot dan menekan Start", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                GlassTextField(
                    value = telegramChatId,
                    onValueChange = { input ->
                        telegramChatId = input.filter { it.isDigit() }.take(20)
                    },
                    label = "Telegram Chat ID (angka, maks 20 digit)",
                    placeholder = "123456789",
                    leadingIcon = PohIcons.Bell,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    tag = "telegram_chat_id_input"
                )

                AnimatedVisibility(
                    visible = !state.lastTelegramTestMessage.isNullOrBlank(),
                    enter = fadeIn(tween(180)) + expandVertically(),
                    exit = fadeOut(tween(140)) + shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassInnerBox(contentPadding = PaddingValues(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(PohIcons.CheckCircle, contentDescription = null, tint = PohSuccess, modifier = Modifier.size(16.dp))
                                Text(
                                    text = state.lastTelegramTestMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohSuccess
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                if (state.isTestingTelegram) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PohMint, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    GlassOutlinedButton(
                        text = "Kirim Tes Telegram",
                        icon = PohIcons.Send,
                        tint = PohInfo,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "test_telegram_button",
                        onClick = { onTestTelegram(telegramChatId) }
                    )
                }
            }
        }

        // 5. Notifikasi & Suara Pesanan Baru (Perangkat Ini)
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        GlassIconBadge(icon = PohIcons.Bell, tint = PohMint)
                        Column {
                            Text("Suara & Notifikasi Pesanan Baru", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text(
                                text = "Sinkronisasi otomatis tiap 45 detik saat aplikasi aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextSecondary
                            )
                        }
                    }
                    GlassSwitch(
                        checked = orderSoundEnabled,
                        onCheckedChange = { enabled ->
                            orderSoundEnabled = enabled
                            OrderAlertNotifier.setSoundEnabled(context, enabled)
                            onShowMessage(
                                if (enabled) "Suara notifikasi pesanan diaktifkan" else "Suara notifikasi dimatikan"
                            )
                        },
                        tag = "order_sound_alert_toggle"
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassOutlinedButton(
                        text = "Izinkan Notifikasi Status Bar",
                        icon = PohIcons.Bell,
                        tint = PohMint,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "request_notif_permission_button",
                        onClick = {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                }
            }
        }

        // Save All Settings
        item {
            GlassPrimaryButton(
                text = "Simpan Semua Pengaturan",
                icon = PohIcons.Check,
                enabled = !state.isMutatingAction(PohAdminViewModel.MUT_SETTINGS),
                modifier = Modifier.fillMaxWidth(),
                tag = "save_settings_button",
                onClick = {
                    onSaveSettings(
                        isClosed,
                        openTime,
                        closeTime,
                        lat,
                        lng,
                        parsedRadius,
                        telegramChatId
                    )
                }
            )
        }
        }
        SubScreenTopBar(
            title = "Pengaturan Toko",
            subtitle = "Jam operasional, lokasi pin, radius antar & Telegram",
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        GlassOverlayLoadingBar(
            visible = state.isProfileLoading || state.isMutatingAction(PohAdminViewModel.MUT_SETTINGS),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchDeviceLocation(
    context: Context,
    onResult: (Double, Double) -> Unit,
    onFailure: (String) -> Unit
) {
    val hasFine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) {
        onFailure("Izin lokasi belum diberikan")
        return
    }

    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (lm == null) {
        onFailure("Layanan lokasi tidak tersedia di perangkat ini")
        return
    }

    val provider = when {
        lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> null
    }

    val bestLastKnown: Location? = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    ).mapNotNull { p ->
        runCatching { lm.getLastKnownLocation(p) }.getOrNull()
    }.maxByOrNull { it.time }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && provider != null) {
        runCatching {
            lm.getCurrentLocation(
                provider,
                CancellationSignal(),
                context.mainExecutor
            ) { location ->
                val resolved = location ?: bestLastKnown
                if (resolved != null) {
                    onResult(resolved.latitude, resolved.longitude)
                } else {
                    onFailure("Lokasi GPS belum ditemukan. Pastikan GPS aktif atau tempel link Google Maps.")
                }
            }
        }.onFailure {
            if (bestLastKnown != null) {
                onResult(bestLastKnown.latitude, bestLastKnown.longitude)
            } else {
                onFailure("Gagal membaca GPS. Silakan tempel link Google Maps.")
            }
        }
    } else if (bestLastKnown != null) {
        onResult(bestLastKnown.latitude, bestLastKnown.longitude)
    } else {
        onFailure("Aktifkan GPS perangkat atau tempel link Google Maps untuk menentukan titik toko.")
    }
}

// ============================================================================
// SCREEN 11: TAGIHAN (GET admin/billing + POST admin/billing/proof multipart)
// Dynamic fees & payment methods from server — ZERO hardcoded pricing!
// ============================================================================
@Composable
fun TagihanScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onUploadProof: (Context, String, Uri) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val billing = state.billing
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    var pendingInvoiceId by remember { mutableStateOf<String?>(null) }
    var zoomPreview by remember { mutableStateOf<Triple<String, String, ProofResult?>?>(null) }

    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val invId = pendingInvoiceId
        if (uri != null && invId != null) {
            onUploadProof(context, invId, uri)
        }
        pendingInvoiceId = null
    }

    // Hanya tagihan bulanan (Langganan) yang ditampilkan — tagihan SETUP
    // tidak perlu tampil di menu ini. Yang LUNAS juga disembunyikan
    // (perintah user): tampil cukup bulan yang masih nunggak.
    val monthlyInvoices = billing.invoices.filter { it.kind != "SETUP" && it.statusEnum != InvoiceStatus.LUNAS }

    val activeMethods = billing.paymentMethods
        .filter { it.isActive }
        .sortedBy { it.sortOrder }

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPullToRefresh(
            isRefreshing = state.isBillingLoading,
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

        if (monthlyInvoices.isEmpty() && !state.isBillingLoading) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Money,
                    title = "Belum Ada Tagihan",
                    subtitle = "Tagihan langganan bulanan yang belum lunas akan tampil di sini."
                )
            }
        } else {
            // Hanya 1 card teratas (tagihan bulanan terbaru yang belum lunas);
            // bulan lama tidak ditampilkan — bila tidak dibayar toko
            // ditangguhkan (tenggang 7 hari), bila dibayar aktif kembali.
            val topInvoice = monthlyInvoices.sortedByDescending { it.period }.firstOrNull()
            if (topInvoice != null) {
                item(key = topInvoice.id) {
                    BillingInvoiceCard(
                        invoice = topInvoice,
                        packageName = billing.tenant.packageName,
                        paymentMethods = activeMethods,
                        isMutating = state.isMutatingAction(PohAdminViewModel.MUT_BILLING_PROOF),
                        onRefresh = onRefresh,
                        onZoomProof = { url ->
                            zoomPreview = Triple(topInvoice.periodLabel ?: topInvoice.period, url, topInvoice.aiCheckResult)
                        },
                        onZoomImage = { label, url ->
                            zoomPreview = Triple(label, url, null)
                        },
                        onUploadClick = {
                            pendingInvoiceId = topInvoice.id
                            proofPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onShowMessage = onShowMessage
                    )
                }
            }
        }
            }
        }
        SubScreenTopBar(
            title = "Tagihan & Langganan",
            subtitle = "Paket ${billing.tenant.packageName.ifBlank { "-" }} • ${billing.tenant.status.ifBlank { "-" }}",
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
            trailing = {
                ThemeModeToggleButton(
                    buttonSize = 44.dp,
                    iconSize = 18.dp,
                    tag = "theme_toggle_billing_button"
                )
            }
        )
        GlassOverlayLoadingBar(
            visible = state.isMutatingAction(PohAdminViewModel.MUT_BILLING_PROOF),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    zoomPreview?.let { (title, url, aiResult) ->
        ZoomableNetworkProofDialog(
            title = title,
            subtitle = "Ketuk dua kali atau cubit untuk zoom",
            imageUrl = url,
            aiResult = aiResult,
            onDismiss = { zoomPreview = null }
        )
    }
}

@Composable
private fun BillingInvoiceCard(
    invoice: Invoice,
    packageName: String,
    paymentMethods: List<BillingPaymentMethod>,
    isMutating: Boolean,
    onRefresh: () -> Unit,
    onZoomProof: (String) -> Unit,
    onZoomImage: (String, String) -> Unit,
    onUploadClick: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val st = invoice.statusEnum
    // Alur bayar di dalam card (perintah user): Bayar -> pilih metode ->
    // preview QRIS / detail bank -> upload bukti.
    var paying by remember { mutableStateOf(false) }
    var selectedMethod by remember { mutableStateOf<BillingPaymentMethod?>(null) }
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val (statusColor, statusBg, statusIcon) = when (st) {
        InvoiceStatus.LUNAS -> Triple(PohSuccess, PohSuccessBg, PohIcons.CheckCircle)
        InvoiceStatus.BELUM_LUNAS -> Triple(PohDanger, PohDangerBg, PohIcons.Alert)
        InvoiceStatus.MENUNGGU_VERIFIKASI -> Triple(PohWarning, PohWarningBg, PohIcons.Clock)
    }
    val proofFullUrl = resolvePohImageUrl(invoice.proofUrl)
    val ai = invoice.aiCheckResult
    val aiFlag = AiFlag.fromApi(ai?.flag)
    val pkgLabel = packageName.ifBlank { "Langganan" }
    val overdueDays = invoice.overdueDays ?: 0
    val isOverdue = overdueDays > 0 && st != InvoiceStatus.LUNAS

    GlassCard(
        highlightBorder = st == InvoiceStatus.BELUM_LUNAS,
        contentPadding = PaddingValues(15.dp),
        modifier = Modifier.animateContentSize()
    ) {
        // Baris atas — Tag (jenis tagihan) + Status, keduanya diutamakan.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = "LANGGANAN",
                color = PohTealAccent
            )
            StatusPill(
                text = st.label,
                color = statusColor,
                backgroundColor = statusBg,
                icon = statusIcon
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Nama paket = judul utama card.
        Text(
            text = "Paket $pkgLabel",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PohTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = invoice.periodLabel ?: "Langganan ${invoice.period}",
            style = MaterialTheme.typography.bodyMedium,
            color = PohTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))
        // Jatuh tempo — ditonjolkan: label kecil + tanggal tebal + pill terlambat.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                PohIcons.Calendar,
                contentDescription = null,
                tint = if (isOverdue) PohDanger else PohTealAccent,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Jatuh tempo",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextMuted
                )
                Text(
                    text = formatIsoDateOnlyWib(invoice.dueDate),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isOverdue) PohDanger else PohTextPrimary
                )
            }
            if (isOverdue) {
                StatusPill(
                    text = "Terlambat $overdueDays hari",
                    color = PohDanger,
                    backgroundColor = PohDangerBg
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formatRupiah(invoice.amount.toLong()),
            style = MonoMetricLarge,
            color = PohMint,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        if (st == InvoiceStatus.BELUM_LUNAS) {
            Spacer(modifier = Modifier.height(12.dp))
            AnimatedVisibility(
                visible = !paying,
                enter = fadeIn(animationSpec = tween(200)) + expandVertically(animationSpec = tween(250)),
                exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(animationSpec = tween(200))
            ) {
                GlassPrimaryButton(
                    text = "Bayar",
                    icon = PohIcons.Money,
                    enabled = !isMutating,
                    tag = "pay_invoice_${invoice.id}",
                    onClick = { paying = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            AnimatedVisibility(
                visible = paying,
                enter = fadeIn(animationSpec = tween(200)) + expandVertically(animationSpec = tween(250)),
                exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(animationSpec = tween(200))
            ) {
                Column {
                    Text(
                        text = "Pilih metode pembayaran:",
                        style = MaterialTheme.typography.labelMedium,
                        color = PohTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        paymentMethods.forEach { method ->
                            val selected = selectedMethod?.id == method.id
                            // Animasi chip: warna mengalir + skala "pop" saat dipilih.
                            val chipBg by animateColorAsState(
                                targetValue = if (selected) PohTealPrimary else PohGlassFill,
                                animationSpec = tween(250), label = "chipBg"
                            )
                            val chipBorder by animateColorAsState(
                                targetValue = if (selected) PohTealPrimary else PohBorderGlass,
                                animationSpec = tween(250), label = "chipBorder"
                            )
                            val chipText by animateColorAsState(
                                targetValue = if (selected) PohOnAccent else PohTextPrimary,
                                animationSpec = tween(250), label = "chipText"
                            )
                            val chipScale by animateFloatAsState(
                                targetValue = if (selected) 1.06f else 1f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                                label = "chipScale"
                            )
                            Surface(
                                onClick = { selectedMethod = method },
                                shape = RoundedCornerShape(999.dp),
                                color = chipBg,
                                border = BorderStroke(1.dp, chipBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer(scaleX = chipScale, scaleY = chipScale)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = method.label.ifBlank { method.type },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = chipText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = selectedMethod != null,
                        enter = fadeIn(animationSpec = tween(200)) + expandVertically(animationSpec = tween(250)),
                        exit = fadeOut(animationSpec = tween(150)) + shrinkVertically(animationSpec = tween(200))
                    ) {
                        val method = selectedMethod
                        if (method != null) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                GlassInnerBox(contentPadding = PaddingValues(12.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val methodImg = resolvePohImageUrl(method.imageUrl)
                                        if (methodImg != null) {
                                            AsyncImage(
                                                model = methodImg,
                                                imageLoader = PohNetworkProvider.imageLoader,
                                                contentDescription = method.label,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .size(180.dp)
                                                    .align(Alignment.CenterHorizontally)
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .border(1.dp, PohBorderGlass, RoundedCornerShape(20.dp))
                                                    .clickable { onZoomImage(method.label, methodImg) }
                                            )
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Ketuk gambar untuk memperbesar",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = PohTextMuted
                                                )
                                            }
                                        }
                                        if (!method.accountNumber.isNullOrBlank()) {
                                            Text(
                                                text = method.label.ifBlank { method.bankName ?: method.type },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = PohMint
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "${method.bankName.orEmpty()} ${method.accountNumber}".trim(),
                                                    style = MonoMetricSmall,
                                                    color = PohTextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Surface(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(method.accountNumber))
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onShowMessage("Nomor rekening disalin")
                                                    },
                                                    shape = CircleShape,
                                                    color = PohTealAccent.copy(alpha = 0.16f),
                                                    border = BorderStroke(1.dp, PohTealAccent.copy(alpha = 0.35f)),
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(PohIcons.Copy, contentDescription = "Salin nomor rekening", tint = PohTealAccent, modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                            }
                                            if (!method.accountHolder.isNullOrBlank()) {
                                                Text("a.n. ${method.accountHolder}", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                                            }
                                        }
                                        if (!method.instructions.isNullOrBlank()) {
                                            Text(method.instructions, style = MaterialTheme.typography.bodySmall, color = PohTextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassPrimaryButton(
                        text = if (proofFullUrl != null) "Ganti Bukti" else "Upload Bukti",
                        icon = PohIcons.Upload,
                        enabled = !isMutating,
                        tag = "upload_invoice_proof_${invoice.id}",
                        onClick = onUploadClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { paying = false; selectedMethod = null }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = "Tutup",
                            style = MaterialTheme.typography.labelMedium,
                            color = PohTextMuted
                        )
                    }
                }
            }
        } else if (st == InvoiceStatus.MENUNGGU_VERIFIKASI) {
            Spacer(modifier = Modifier.height(12.dp))
            GlassPrimaryButton(
                text = "Ganti Bukti",
                icon = PohIcons.Upload,
                enabled = !isMutating,
                tag = "upload_invoice_proof_${invoice.id}",
                onClick = onUploadClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (proofFullUrl != null) {
            Spacer(modifier = Modifier.height(10.dp))
            GlassInnerBox(contentPadding = PaddingValues(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = proofFullUrl,
                        imageLoader = PohNetworkProvider.imageLoader,
                        contentDescription = "Bukti bayar terunggah",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, PohBorderGlass, RoundedCornerShape(18.dp))
                            .clickable { onZoomProof(proofFullUrl) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        if (ai == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StatusPill(text = "Cek AI belum selesai", color = PohInfo, backgroundColor = PohInfoBg)
                                }
                                Surface(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(18.dp),
                                    color = PohInfoBg
                                ) {
                                    Text(
                                        text = "Refresh",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PohInfo,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            val badgeColor = when (aiFlag) {
                                AiFlag.HIJAU -> PohSuccess
                                AiFlag.KUNING -> PohWarning
                                AiFlag.MERAH -> PohDanger
                                null -> PohInfo
                            }
                            StatusPill(
                                text = "AI: ${aiFlag?.label ?: "Tinjau"}",
                                color = badgeColor
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = ai.catatan.ifBlank { "${ai.nominal} • ${ai.tanggal}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

