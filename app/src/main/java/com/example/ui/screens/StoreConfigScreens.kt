package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BankAccount
import com.example.data.model.PaymentSettings
import com.example.data.model.resolvePohImageUrl
import com.example.data.network.PohNetworkProvider
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassOverlayLoadingBar
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohNeutralPillBg
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSuccessBg
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.SubScreenTopBar
import com.example.ui.theme.rememberIsListScrolled
import com.example.util.PohAdminUtils
import com.example.viewmodel.PohAdminUiState

// ============================================================================
// SCREEN 6: PROFIL TOKO (GET / PATCH admin/pengaturan + multipart upload-image)
// ============================================================================
@Composable
fun ProfilTokoScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onSave: (Context, String, String, String, Uri?) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val p = state.tenantProfile

    var name by remember(p) { mutableStateOf(p.name) }
    var nameTouched by remember(p) { mutableStateOf(false) }
    var phone by remember(p) { mutableStateOf(p.phone.orEmpty()) }
    var address by remember(p) { mutableStateOf(p.address.orEmpty()) }
    var localLogoUri by remember(p) { mutableStateOf<Uri?>(null) }
    val storefrontUrl = PohAdminUtils.buildStorefrontUrl(p.slug)

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) localLogoUri = uri
    }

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

        item {
            GlassCard(highlightBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val previewModel: Any? = localLogoUri ?: resolvePohImageUrl(p.logoUrl)
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(PohTealPrimary.copy(alpha = 0.25f))
                            .border(2.dp, PohMint.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (previewModel != null) {
                            AsyncImage(
                                model = previewModel,
                                imageLoader = PohNetworkProvider.imageLoader,
                                contentDescription = "Logo Toko",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(PohIcons.Store, contentDescription = null, tint = PohMint, modifier = Modifier.size(40.dp))
                        }
                    }

                    GlassOutlinedButton(
                        text = "Ubah Logo Toko",
                        icon = PohIcons.Upload,
                        tag = "upload_logo_button",
                        onClick = {
                            logoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    if (storefrontUrl != null) {
                        GlassInnerBox(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Link Storefront Toko",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PohTextSecondary
                                    )
                                    Text(
                                        text = storefrontUrl,
                                        style = MonoMetricSmall,
                                        color = PohMint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(storefrontUrl))
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onShowMessage("Link storefront disalin")
                                    },
                                    shape = CircleShape,
                                    color = PohTealPrimary.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(PohIcons.Copy, contentDescription = "Salin link storefront", tint = PohMint, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassTextField(
                        value = name,
                        onValueChange = {
                            nameTouched = true
                            if (it.length <= 100) name = it
                        },
                        label = "Nama Toko (maks 100)",
                        leadingIcon = PohIcons.Store,
                        errorText = if (nameTouched && name.isBlank()) "Nama toko wajib diisi" else null,
                        tag = "store_name_input"
                    )
                    GlassTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 30) phone = it },
                        label = "Nomor WhatsApp Toko (maks 30)",
                        placeholder = "62812xxxxxxxx",
                        leadingIcon = PohIcons.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        tag = "store_wa_input"
                    )
                    GlassTextField(
                        value = address,
                        onValueChange = { if (it.length <= 300) address = it },
                        label = "Alamat Lengkap Toko (maks 300)",
                        leadingIcon = PohIcons.MapPin,
                        singleLine = false,
                        minLines = 3,
                        supportingText = "Jika alamat diubah, server otomatis menyelaraskan titik lokasi toko.",
                        tag = "store_address_input"
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    GlassPrimaryButton(
                        text = "Simpan Profil Toko",
                        icon = PohIcons.Check,
                        enabled = !state.isMutating && name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        tag = "save_store_profile_button",
                        onClick = { onSave(context, name, phone, address, localLogoUri) }
                    )
                }
            }
        }
        }
        SubScreenTopBar(
            title = "Profil Toko",
            subtitle = if (p.slug.isNotBlank()) "Slug: /${p.slug}" else "Identitas toko POH Order",
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        GlassOverlayLoadingBar(
            visible = state.isProfileLoading || state.isMutating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }
}

// ============================================================================
// SCREEN 7: PEMBAYARAN (GET / PUT full PaymentSettings + multipart QRIS upload)
// ============================================================================
@Composable
fun PembayaranScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onSavePaymentSettings: (PaymentSettings, String) -> Unit,
    onUploadQris: (Context, Uri) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val config = state.paymentSettings

    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var showBankDialog by remember { mutableStateOf(false) }
    var tunaiNoteInput by remember(config.tunaiNote) { mutableStateOf(config.tunaiNote) }

    val qrisPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadQris(context, uri)
    }

    val qrisFullUrl = resolvePohImageUrl(config.qrisImageUrl)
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

        // 1. QRIS
        item {
            GlassCard(highlightBorder = config.qrisEnabled) {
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
                        GlassIconBadge(icon = PohIcons.QrCode, tint = PohMint)
                        Column {
                            Text("Pembayaran QRIS", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text("Scan instan dari semua e-wallet & m-banking", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                        }
                    }
                    GlassSwitch(
                        checked = config.qrisEnabled,
                        onCheckedChange = { enabled ->
                            onSavePaymentSettings(
                                config.copy(qrisEnabled = enabled),
                                if (enabled) "QRIS diaktifkan" else "QRIS dinonaktifkan"
                            )
                        },
                        tag = "qris_toggle"
                    )
                }

                AnimatedVisibility(
                    visible = config.qrisEnabled,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))
                        if (qrisFullUrl != null) {
                            AsyncImage(
                                model = qrisFullUrl,
                                imageLoader = PohNetworkProvider.imageLoader,
                                contentDescription = "Gambar QRIS Toko",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, PohBorderGlass, RoundedCornerShape(16.dp))
                            )
                        } else {
                            GlassInnerBox {
                                Text(
                                    text = "Belum ada gambar QRIS diunggah. Unggah gambar QRIS toko Anda di bawah ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PohTextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassOutlinedButton(
                            text = if (qrisFullUrl != null) "Ganti Gambar QRIS" else "Upload Gambar QRIS",
                            icon = PohIcons.Upload,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "upload_qris_button",
                            onClick = {
                                qrisPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                }
            }
        }

        // 2. Transfer Bank + CRUD Bank Accounts (max 10)
        item {
            GlassCard(highlightBorder = config.transferEnabled) {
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
                        GlassIconBadge(icon = PohIcons.Building, tint = PohTealAccent)
                        Column {
                            Text("Transfer Bank", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text("Kelola rekening tujuan transfer (maks 10)", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                        }
                    }
                    GlassSwitch(
                        checked = config.transferEnabled,
                        onCheckedChange = { enabled ->
                            onSavePaymentSettings(
                                config.copy(transferEnabled = enabled),
                                if (enabled) "Transfer bank diaktifkan" else "Transfer bank dinonaktifkan"
                            )
                        },
                        tag = "transfer_toggle"
                    )
                }

                AnimatedVisibility(
                    visible = config.transferEnabled,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (config.bankAccounts.isEmpty()) {
                                GlassInnerBox {
                                    Text(
                                        text = "Belum ada rekening bank terdaftar.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PohTextSecondary
                                    )
                                }
                            } else {
                                config.bankAccounts.forEachIndexed { index, bank ->
                                    GlassInnerBox {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = bank.bank,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = PohMint,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = bank.number,
                                                    style = MonoMetricSmall,
                                                    color = PohTextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "a.n. ${bank.holder}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = PohTextSecondary
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(bank.number))
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onShowMessage("Nomor rekening ${bank.bank} disalin")
                                                    },
                                                    shape = CircleShape,
                                                    color = PohTealAccent.copy(alpha = 0.16f),
                                                    border = BorderStroke(1.dp, PohTealAccent.copy(alpha = 0.35f)),
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(PohIcons.Copy, contentDescription = "Salin nomor rekening", tint = PohTealAccent, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Surface(
                                                    onClick = {
                                                        editingIndex = index
                                                        showBankDialog = true
                                                    },
                                                    shape = CircleShape,
                                                    color = PohTealPrimary.copy(alpha = 0.22f),
                                                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.35f)),
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(PohIcons.Edit, contentDescription = "Edit rekening", tint = PohMint, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Surface(
                                                    onClick = {
                                                        val updatedList = config.bankAccounts.filterIndexed { i, _ -> i != index }
                                                        onSavePaymentSettings(
                                                            config.copy(bankAccounts = updatedList),
                                                            "Rekening ${bank.bank} dihapus"
                                                        )
                                                    },
                                                    shape = CircleShape,
                                                    color = PohDangerBg,
                                                    border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.35f)),
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(PohIcons.Trash, contentDescription = "Hapus rekening", tint = PohDanger, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (config.bankAccounts.size < 10) {
                                GlassPrimaryButton(
                                    text = "Tambah Rekening Bank",
                                    icon = PohIcons.Plus,
                                    enabled = !state.isMutating,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "add_bank_account_button",
                                    onClick = {
                                        editingIndex = null
                                        showBankDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Tunai Toggle + Note
        item {
            GlassCard(highlightBorder = config.tunaiEnabled) {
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
                        GlassIconBadge(icon = PohIcons.Money, tint = PohSuccess, bgColor = PohSuccessBg)
                        Column {
                            Text("Tunai (Kasir / COD)", style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                            Text("Pelanggan bayar langsung saat ambil atau di meja", style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
                        }
                    }
                    GlassSwitch(
                        checked = config.tunaiEnabled,
                        onCheckedChange = { enabled ->
                            onSavePaymentSettings(
                                config.copy(tunaiEnabled = enabled),
                                if (enabled) "Pembayaran tunai diaktifkan" else "Pembayaran tunai dinonaktifkan"
                            )
                        },
                        tag = "cash_toggle"
                    )
                }

                AnimatedVisibility(
                    visible = config.tunaiEnabled,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassTextField(
                            value = tunaiNoteInput,
                            onValueChange = { tunaiNoteInput = it },
                            label = "Catatan Pembayaran Tunai",
                            placeholder = "Contoh: Bayar langsung di kasir saat pengambilan"
                        )
                        AnimatedVisibility(
                            visible = tunaiNoteInput != config.tunaiNote,
                            enter = fadeIn(tween(160)) + expandVertically(),
                            exit = fadeOut(tween(120)) + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                GlassOutlinedButton(
                                    text = "Simpan Catatan Tunai",
                                    icon = PohIcons.Check,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        onSavePaymentSettings(
                                            config.copy(tunaiNote = tunaiNoteInput.trim()),
                                            "Catatan pembayaran tunai disimpan"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        SubScreenTopBar(
            title = "Metode Pembayaran",
            subtitle = "Atur QRIS, rekening transfer bank & tunai",
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        GlassOverlayLoadingBar(
            visible = state.isPaymentLoading || state.isMutating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    if (showBankDialog) {
        val currentBank = editingIndex?.let { config.bankAccounts.getOrNull(it) }
        BankAccountEditorDialog(
            bank = currentBank,
            onDismiss = { showBankDialog = false },
            onSave = { bankName, number, holder ->
                val newItem = BankAccount(bank = bankName.trim(), number = number.trim(), holder = holder.trim())
                val updatedList = config.bankAccounts.toMutableList()
                val idx = editingIndex
                if (idx != null && idx in updatedList.indices) {
                    updatedList[idx] = newItem
                } else {
                    updatedList.add(newItem)
                }
                onSavePaymentSettings(
                    config.copy(bankAccounts = updatedList),
                    if (idx == null) "Rekening ${newItem.bank} ditambahkan" else "Rekening ${newItem.bank} diperbarui"
                )
                showBankDialog = false
            }
        )
    }
}

@Composable
private fun BankAccountEditorDialog(
    bank: BankAccount?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var bankName by remember { mutableStateOf(bank?.bank ?: "") }
    var bankTouched by remember { mutableStateOf(false) }
    var number by remember { mutableStateOf(bank?.number ?: "") }
    var numberTouched by remember { mutableStateOf(false) }
    var holder by remember { mutableStateOf(bank?.holder ?: "") }
    var holderTouched by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PohSurfaceElevated,
        titleContentColor = PohTextPrimary,
        textContentColor = PohTextSecondary,
        title = { Text(if (bank == null) "Tambah Rekening Bank" else "Edit Rekening Bank") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassTextField(
                    value = bankName,
                    onValueChange = {
                        bankTouched = true
                        bankName = it
                    },
                    label = "Nama Bank",
                    placeholder = "BCA / Mandiri / BRI / BNI",
                    errorText = if (bankTouched && bankName.isBlank()) "Nama bank wajib diisi" else null
                )
                GlassTextField(
                    value = number,
                    onValueChange = {
                        numberTouched = true
                        number = it.filter(Char::isDigit)
                    },
                    label = "Nomor Rekening",
                    errorText = if (numberTouched && number.length < 4) "Nomor rekening minimal 4 digit" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                GlassTextField(
                    value = holder,
                    onValueChange = {
                        holderTouched = true
                        holder = it
                    },
                    label = "Atas Nama",
                    errorText = if (holderTouched && holder.isBlank()) "Nama pemilik rekening wajib diisi" else null
                )
            }
        },
        confirmButton = {
            GlassPrimaryButton(
                text = "Simpan",
                icon = PohIcons.Check,
                enabled = bankName.isNotBlank() && number.length >= 4 && holder.isNotBlank(),
                onClick = { onSave(bankName, number, holder) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = PohTextSecondary)
            }
        }
    )
}

// ============================================================================
// SCREEN 8: TIPE PESANAN (GET / PUT admin/order-types; hides DINE_IN if unsupported)
// ============================================================================
@Composable
fun TipePesananScreen(
    state: PohAdminUiState,
    onBack: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    BackHandler(onBack = onBack)
    val orderTypesState = state.orderTypesState
    val dineInSupported = orderTypesState.dineInSupported

    var delivery by remember(orderTypesState) { mutableStateOf("DELIVERY" in orderTypesState.orderTypes) }
    var pickup by remember(orderTypesState) { mutableStateOf("PICKUP" in orderTypesState.orderTypes) }
    var dineIn by remember(orderTypesState) { mutableStateOf(dineInSupported && "DINE_IN" in orderTypesState.orderTypes) }

    val selectedList = buildList {
        if (delivery) add("DELIVERY")
        if (pickup) add("PICKUP")
        if (dineInSupported && dineIn) add("DINE_IN")
    }

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        item {
            OrderTypeToggleCard(
                title = "Delivery (Antar)",
                description = "Pesanan diantar ke alamat pelanggan sesuai pin peta & radius antar.",
                icon = PohIcons.Delivery,
                accent = PohMint,
                checked = delivery,
                tag = "toggle_delivery",
                onCheckedChange = { delivery = it }
            )
        }

        item {
            OrderTypeToggleCard(
                title = "Takeaway / Pickup",
                description = "Pelanggan memesan lalu mengambil pesanan langsung di toko.",
                icon = PohIcons.Bag,
                accent = PohTealAccent,
                checked = pickup,
                tag = "toggle_takeaway",
                onCheckedChange = { pickup = it }
            )
        }

        // Only display DINE_IN when server confirms dineInSupported == true
        if (dineInSupported) {
            item {
                OrderTypeToggleCard(
                    title = "Dine-in (Makan di Tempat)",
                    description = "Pelanggan memesan langsung dari meja dengan nomor meja.",
                    icon = PohIcons.DineIn,
                    accent = PohInfo,
                    checked = dineIn,
                    tag = "toggle_dinein",
                    onCheckedChange = { dineIn = it }
                )
            }
        }

        item {
            GlassCard {
                Text("Pratinjau Pilihan Pelanggan", style = MaterialTheme.typography.titleSmall, color = PohTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (selectedList.isEmpty()) {
                        "Minimal aktifkan 1 tipe pesanan agar pelanggan dapat checkout."
                    } else {
                        "${selectedList.size} layanan aktif ditampilkan di halaman checkout toko."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedList.isEmpty()) PohDanger else PohTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                GlassPrimaryButton(
                    text = "Simpan Tipe Pesanan",
                    icon = PohIcons.Check,
                    enabled = !state.isMutating && selectedList.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    tag = "save_order_types_button",
                    onClick = { onSave(selectedList) }
                )
            }
        }
        }
        SubScreenTopBar(
            title = "Tipe Pesanan",
            subtitle = "Pilih layanan pemesanan yang aktif di storefront",
            onBack = onBack,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        GlassOverlayLoadingBar(
            visible = state.isOrderTypesLoading || state.isMutating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }
}

@Composable
private fun OrderTypeToggleCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val iconTint by animateColorAsState(
        targetValue = if (checked) accent else PohTextMuted,
        animationSpec = tween(200),
        label = "order_type_tint"
    )
    val iconBg by animateColorAsState(
        targetValue = if (checked) accent.copy(alpha = 0.18f) else PohNeutralPillBg,
        animationSpec = tween(200),
        label = "order_type_bg"
    )

    GlassCard(highlightBorder = checked) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(
                icon = icon,
                tint = iconTint,
                bgColor = iconBg,
                size = 46.dp,
                iconSize = 22.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = PohTextPrimary)
                Spacer(modifier = Modifier.height(3.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
            }
            GlassSwitch(checked = checked, onCheckedChange = onCheckedChange, tag = tag)
        }
    }
}
