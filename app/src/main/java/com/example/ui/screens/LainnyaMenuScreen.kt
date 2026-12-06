package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.model.InvoiceStatus
import com.example.data.model.MoreScreen
import com.example.data.model.resolvePohImageUrl
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.ui.theme.FixedGlassHeaderTitle
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.PohAlertTone
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassDialog
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohInputBgUnfocused
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohPurple
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.PohWarning
import com.example.ui.theme.StatusPill
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.rememberIsListScrolled
import com.example.util.PohAdminUtils
import com.example.viewmodel.PohAdminUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LainnyaMenuScreen(
    state: PohAdminUiState,
    onNavigate: (MoreScreen) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onClearPasswordError: () -> Unit = {},
    onReplayIntro: () -> Unit,
    onLogout: (Context) -> Unit,
    onShowMessage: (String) -> Unit = {},
    isCheckingUpdate: Boolean = false,
    onCheckForUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    // Hitung tagihan bulanan yang belum lunas — termasuk yang buktinya
    // sudah diupload tapi menunggu verifikasi (MENUNGGU_VERIFIKASI),
    // agar banner tidak keliru mengklaim "Semua Tagihan Lunas".
    val unpaidInvoices = state.billing.invoices.count { it.kind != "SETUP" && it.statusEnum != InvoiceStatus.LUNAS }
    // Konsisten dengan layar Tagihan: hanya tagihan bulanan (Langganan)
    // yang dihitung — tagihan SETUP tidak ditampilkan di menu Tagihan.
    val totalUnpaid = state.billing.invoices.filter { it.kind != "SETUP" && it.statusEnum != InvoiceStatus.LUNAS }.sumOf { it.amount.toLong() }
    val monthlyFee = if (state.billing.monthlyFee > 0) state.billing.monthlyFee else state.billing.tenant.monthlyFee
    val logoUrl = resolvePohImageUrl(state.tenantProfile.logoUrl)
    val storefrontUrl = PohAdminUtils.buildStorefrontUrl(state.tenantProfile.slug)
    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(
                    highlightBorder = true,
                    onClick = { onNavigate(MoreScreen.PROFIL_TOKO) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(PohTealPrimary.copy(alpha = 0.25f))
                                .border(1.5.dp, PohMint.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (logoUrl != null) {
                                AsyncImage(
                                    model = logoUrl,
                                    imageLoader = PohNetworkProvider.imageLoader,
                                    contentDescription = "Logo toko",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(PohIcons.Store, contentDescription = null, tint = PohMint, modifier = Modifier.size(26.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.displayStoreName,
                                style = MaterialTheme.typography.titleMedium,
                                color = PohTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.tenantProfile.address?.takeIf { it.isNotBlank() }
                                    ?: state.tenantProfile.slug.ifBlank { "POH Order Store" },
                                style = MaterialTheme.typography.bodySmall,
                                color = PohTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(
                                    text = if (state.isStoreOpen) "Toko Buka" else "Tutup Sementara",
                                    color = if (state.isStoreOpen) PohSuccess else PohDanger,
                                    backgroundColor = if (state.isStoreOpen) PohSuccessBg else PohDangerBg
                                )
                                if (state.tenantProfile.slug.isNotBlank()) {
                                    StatusPill(text = "/${state.tenantProfile.slug}", color = PohMint)
                                }
                            }
                        }
                        Icon(PohIcons.ChevronRight, contentDescription = null, tint = PohMint, modifier = Modifier.size(20.dp))
                    }

                    if (storefrontUrl != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = PohBorderSubtle)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassOutlinedButton(
                                text = "Salin Link Toko",
                                icon = PohIcons.Copy,
                                tint = PohMint,
                                modifier = Modifier.weight(1f),
                                tag = "copy_storefront_link_button",
                                onClick = {
                                    // Salin link + buka preview storefront di browser.
                                    clipboardManager.setText(AnnotatedString(storefrontUrl))
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onShowMessage("Link storefront disalin — membuka preview toko")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(storefrontUrl)))
                                    }.onFailure {
                                        onShowMessage("Link disalin, tapi preview toko tidak bisa dibuka")
                                    }
                                }
                            )
                            GlassPrimaryButton(
                                text = "Bagikan",
                                icon = PohIcons.Share,
                                modifier = Modifier.weight(0.9f),
                                tag = "share_storefront_link_button",
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Order Online ${state.displayStoreName}")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Pesan menu ${state.displayStoreName} langsung online di: $storefrontUrl"
                                        )
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Link Toko"))
                                    }.onFailure {
                                        onShowMessage("Gagal membuka menu bagikan")
                                    }
                                }
                            )
                        }
                    }
                }
            }

        // Banner Langganan — status langganan tampil menonjol sebagai banner
        // (bukan baris menu biasa): paket, status, biaya bulanan & tagihan belum lunas.
        // Disembunyikan selama TRIAL (belum ada tagihan — banner "Semua Tagihan
        // Lunas" menyesatkan); tampil otomatis saat trial habis (status ACTIVE).
        if (state.billing.tenant.status != "TRIAL") {
        item {
            GlassCard(
                highlightBorder = totalUnpaid > 0 || state.billing.tenant.billingSuspended,
                onClick = { onNavigate(MoreScreen.TAGIHAN) },
                modifier = Modifier.testTag("banner_langganan")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconBadge(
                        icon = PohIcons.Money,
                        tint = if (totalUnpaid > 0) PohWarning else PohSuccess,
                        bgColor = if (totalUnpaid > 0) PohWarning.copy(alpha = 0.16f) else PohSuccessBg,
                        size = 48.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Langganan",
                                style = MaterialTheme.typography.titleMedium,
                                color = PohTextPrimary
                            )
                            if (state.billing.tenant.packageName.isNotBlank()) {
                                StatusPill(text = "Paket ${state.billing.tenant.packageName}", color = PohMint)
                            }
                            if (state.billing.tenant.status.isNotBlank()) {
                                val stColor = when (state.billing.tenant.status) {
                                    "ACTIVE" -> PohSuccess
                                    "TRIAL" -> PohInfo
                                    else -> PohDanger
                                }
                                StatusPill(text = state.billing.tenant.status, color = stColor)
                            }
                        }
                        if (monthlyFee > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${formatRupiah(monthlyFee)} / bulan",
                                style = MonoMetricLarge,
                                color = if (totalUnpaid > 0) PohWarning else PohTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (totalUnpaid > 0) "$unpaidInvoices Belum Lunas • Total ${formatRupiah(totalUnpaid)}" else "Semua Tagihan Lunas",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (totalUnpaid > 0) PohWarning else PohSuccess
                        )
                    }
                    Icon(PohIcons.ChevronRight, contentDescription = null, tint = PohMint, modifier = Modifier.size(20.dp))
                }
            }
        }
        }

        item {
            Text(
                text = "KELOLA TOKO",
                style = MaterialTheme.typography.labelMedium,
                color = PohTextMuted,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoreMenuRow(
                    title = "Profil Toko",
                    subtitle = "Logo, nama toko, WhatsApp & alamat",
                    icon = PohIcons.Store,
                    accent = PohMint,
                    tag = "menu_profil_toko",
                    onClick = { onNavigate(MoreScreen.PROFIL_TOKO) }
                )
                MoreMenuRow(
                    title = "Pembayaran",
                    subtitle = "QRIS, rekening transfer bank & tunai",
                    icon = PohIcons.Card,
                    accent = PohTealAccent,
                    tag = "menu_pembayaran",
                    onClick = { onNavigate(MoreScreen.PEMBAYARAN) }
                )
                MoreMenuRow(
                    title = "Tipe Pesanan",
                    subtitle = "Aktifkan Delivery, Takeaway & Dine-in",
                    icon = PohIcons.Delivery,
                    accent = PohInfo,
                    tag = "menu_tipe_pesanan",
                    onClick = { onNavigate(MoreScreen.TIPE_PESANAN) }
                )
            }
        }

        item {
            Text(
                text = "ANALITIK & OPERASIONAL",
                style = MaterialTheme.typography.labelMedium,
                color = PohTextMuted,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoreMenuRow(
                    title = "Laporan Penjualan",
                    subtitle = "Omzet, rata-rata, produk terlaris, tabel harian & cetak",
                    icon = PohIcons.Chart,
                    accent = PohPurple,
                    tag = "menu_laporan",
                    onClick = { onNavigate(MoreScreen.LAPORAN) }
                )
                MoreMenuRow(
                    title = "Pengaturan Toko",
                    subtitle = "Jam buka/tutup, pin lokasi, radius antar & Telegram",
                    icon = PohIcons.Settings,
                    accent = PohMint,
                    tag = "menu_pengaturan",
                    onClick = { onNavigate(MoreScreen.PENGATURAN) }
                )
            }
        }

        item {
            Text(
                text = "KEAMANAN AKUN",
                style = MaterialTheme.typography.labelMedium,
                color = PohTextMuted,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoreMenuRow(
                    title = "Ganti Password Admin",
                    subtitle = "Mengubah password akan mengeluarkan semua sesi di perangkat lain",
                    icon = PohIcons.Lock,
                    accent = PohWarning,
                    tag = "menu_change_password",
                    onClick = { showPasswordDialog = true }
                )
                MoreMenuRow(
                    title = "Intro POH Agent AI",
                    subtitle = "Lihat kembali panduan 3 langkah layanan POH Agent",
                    icon = PohIcons.Bot,
                    accent = PohMint,
                    tag = "menu_replay_intro",
                    onClick = onReplayIntro
                )
                MoreMenuRow(
                    title = "Periksa Pembaruan",
                    subtitle = if (isCheckingUpdate) {
                        "Memeriksa versi terbaru..."
                    } else {
                        "Versi terinstal v${BuildConfig.VERSION_NAME} • Cek rilis terbaru"
                    },
                    icon = PohIcons.Refresh,
                    accent = PohTealAccent,
                    badge = if (isCheckingUpdate) "Memeriksa" else "v${BuildConfig.VERSION_NAME}",
                    badgeColor = PohTealAccent,
                    tag = "menu_check_update",
                    onClick = { if (!isCheckingUpdate) onCheckForUpdate() }
                )
            }
        }

        item {
            GlassCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Terhubung ke Server POH Order",
                            style = MaterialTheme.typography.labelLarge,
                            color = PohTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = PohNetworkProvider.BASE_URL,
                            style = MonoMetricSmall,
                            color = PohMint
                        )
                    }
                    StatusPill(text = "Live", color = PohSuccess, backgroundColor = PohSuccessBg)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            GlassOutlinedButton(
                text = "Keluar dari Admin Toko",
                icon = PohIcons.Logout,
                tint = PohDanger,
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                tag = "logout_button"
            )
        }
        }

        FixedGlassTopBar(
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            FixedGlassHeaderTitle(
                title = "Menu Lainnya",
                subtitle = state.displayStoreName,
                isScrolled = isScrolled,
                modifier = Modifier.weight(1f)
            )
            ThemeModeToggleButton(
                buttonSize = 42.dp,
                iconSize = 18.dp,
                tag = "theme_toggle_more_button"
            )
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            isBusy = state.isChangingPassword,
            error = state.passwordChangeError,
            onDismiss = {
                showPasswordDialog = false
                onClearPasswordError()
            },
            onSubmit = { current, next ->
                onChangePassword(current, next) {
                    showPasswordDialog = false
                }
            }
        )
    }

    if (showLogoutDialog) {
        PohGlassDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = "Keluar dari POH Order Admin?",
            subtitle = "Konfirmasi akhiri sesi perangkat",
            tone = PohAlertTone.DANGER,
            icon = PohIcons.Logout,
            tag = "logout_confirm_dialog",
            confirmButton = {
                GlassPrimaryButton(
                    text = "Keluar",
                    icon = PohIcons.Logout,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        showLogoutDialog = false
                        onLogout(context)
                    }
                )
            }
        ) {
            GlassInnerBox {
                Text(
                    text = "Sesi login Anda akan diakhiri dan cookie lokal dihapus dari perangkat ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}

@Composable
private fun ChangePasswordDialog(
    isBusy: Boolean,
    error: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val mismatch = confirmPassword.isNotEmpty() && newPassword != confirmPassword
    // Validasi inline (di dalam dialog) — JANGAN via snackbar, karena snackbar
    // tertutup jendela Dialog saat dialog masih terbuka.
    val currentBlank = currentPassword.isBlank()
    val newTooShort = newPassword.isNotEmpty() && newPassword.length < 8
    val inlineError: String? = when {
        error != null -> error
        mismatch -> "Konfirmasi password tidak cocok"
        newTooShort -> "Password baru minimal 8 karakter"
        else -> null
    }

    PohGlassDialog(
        onDismissRequest = onDismiss,
        title = "Ganti Password",
        subtitle = "Keamanan akun admin toko",
        tone = PohAlertTone.BRAND,
        icon = PohIcons.Lock,
        tag = "change_password_dialog",
        confirmButton = {
            GlassPrimaryButton(
                text = "Ubah Password",
                icon = PohIcons.Check,
                enabled = !isBusy && !currentBlank && newPassword.length >= 8 && !mismatch && confirmPassword.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSubmit(currentPassword, newPassword) }
            )
        }
    ) {
        Text(
            text = "Setelah ganti password, seluruh sesi akan berakhir dan Anda perlu login ulang.",
            style = MaterialTheme.typography.bodySmall,
            color = PohTextSecondary
        )
        PasswordInputField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            label = "Password Saat Ini"
        )
        PasswordInputField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = "Password Baru (min 8 karakter)"
        )
        PasswordInputField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Konfirmasi Password Baru"
        )
        if (inlineError != null) {
            Text(
                text = inlineError,
                style = MaterialTheme.typography.bodySmall,
                color = PohDanger
            )
        }
    }
}

@Composable
private fun PasswordInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(26.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PohMint,
            unfocusedBorderColor = PohBorderGlass,
            focusedContainerColor = PohInputBgFocused,
            unfocusedContainerColor = PohInputBgUnfocused,
            focusedLabelColor = PohMint,
            unfocusedLabelColor = PohTextSecondary,
            focusedTextColor = PohTextPrimary,
            unfocusedTextColor = PohTextPrimary,
            cursorColor = PohMint
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun MoreMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badge: String? = null,
    badgeColor: Color = PohMint,
    tag: String,
    onClick: () -> Unit
) {
    GlassCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = icon,
                tint = accent,
                bgColor = accent.copy(alpha = 0.16f),
                size = 42.dp,
                iconSize = 20.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = PohTextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                StatusPill(
                    text = badge,
                    color = badgeColor,
                    backgroundColor = badgeColor.copy(alpha = 0.16f)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Icon(PohIcons.ChevronRight, contentDescription = null, tint = PohTextMuted, modifier = Modifier.size(18.dp))
        }
    }
}
