package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Category
import com.example.data.model.Product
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
import com.example.ui.theme.GlassSearchBar
import com.example.ui.theme.GlassSegmentedControl
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohAlertTone
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassDialog
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohInfoBg
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohWarning
import com.example.ui.theme.PohWarningBg
import com.example.ui.theme.FixedGlassHeaderTitle
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.StatusPill
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.formatRupiah
import com.example.ui.theme.rememberIsListScrolled
import com.example.viewmodel.PohAdminUiState
import com.example.viewmodel.PohAdminViewModel

private enum class ProductStockFilter(val label: String) {
    ALL("Semua Status"),
    LOW_STOCK("Stok Menipis"),
    OUT_OF_STOCK("Stok Habis"),
    INACTIVE("Nonaktif")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukScreen(
    state: PohAdminUiState,
    onRefresh: () -> Unit,
    onUpsertProduct: (Context, String?, String, String?, Int, Int?, String?, Uri?, String?, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onToggleProductActive: (Product) -> Unit,
    onUpsertCategory: (String?, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onLoadMoreProducts: () -> Unit = {}
) {
    val context = LocalContext.current
    var segmentIdx by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedStockFilter by remember { mutableStateOf(ProductStockFilter.ALL) }

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductSheet by remember { mutableStateOf(false) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }

    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    val filteredProducts = state.products.filter { prod ->
        val matchesCat = selectedCategoryId == null || prod.categoryId == selectedCategoryId
        val matchesStock = when (selectedStockFilter) {
            ProductStockFilter.ALL -> true
            ProductStockFilter.LOW_STOCK -> prod.stock != null && prod.stock in 1..5
            ProductStockFilter.OUT_OF_STOCK -> prod.stock != null && prod.stock <= 0
            ProductStockFilter.INACTIVE -> !prod.isActive
        }
        val q = searchQuery.trim()
        val matchesQ = q.isEmpty() || prod.name.contains(q, ignoreCase = true)
        matchesCat && matchesStock && matchesQ
    }

    val listState = rememberLazyListState()
    val isScrolled by rememberIsListScrolled(listState)

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPullToRefresh(
            isRefreshing = state.isProductsLoading,
            onRefresh = onRefresh,
            indicatorTopPadding = PohTopBarClearance
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                GlassSegmentedControl(
                    options = listOf("Produk (${state.products.size})", "Kategori (${state.categories.size})"),
                    selectedIndex = segmentIdx,
                    onSelect = { segmentIdx = it }
                )

                if (segmentIdx == 0) {
                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Cari nama produk...",
                        tag = "product_search_input"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            CategoryFilterPill(
                                label = "Semua Kategori",
                                selected = selectedCategoryId == null,
                                onClick = { selectedCategoryId = null }
                            )
                        }
                        items(state.categories, key = { it.id }) { cat ->
                            CategoryFilterPill(
                                label = cat.name,
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ProductStockFilter.entries) { filter ->
                            CategoryFilterPill(
                                label = filter.label,
                                selected = selectedStockFilter == filter,
                                onClick = { selectedStockFilter = filter }
                            )
                        }
                    }
                }
            }
        }

        if (segmentIdx == 0) {
            if (filteredProducts.isEmpty() && !state.isProductsLoading) {
                item {
                    GlassEmptyState(
                        icon = PohIcons.Box,
                        title = "Produk Tidak Ditemukan",
                        subtitle = "Tambahkan produk baru atau ubah filter/pencarian."
                    )
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    val catName = state.categories.find { it.id == product.categoryId }?.name ?: "Tanpa Kategori"
                    ProductCard(
                        product = product,
                        categoryName = catName,
                        onEdit = {
                            editingProduct = product
                            showProductSheet = true
                        },
                        onDelete = { deletingProduct = product },
                        onToggleActive = { onToggleProductActive(product) }
                    )
                }
                if (state.hasMoreProducts) {
                    item {
                        GlassOutlinedButton(
                            text = if (state.isLoadingMoreProducts) "Memuat Produk..." else "Muat Produk Lainnya",
                            icon = PohIcons.Refresh,
                            tint = PohMint,
                            enabled = !state.isLoadingMoreProducts,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "load_more_products_button",
                            onClick = onLoadMoreProducts
                        )
                    }
                }
            }
        } else {
            if (state.categories.isEmpty() && !state.isProductsLoading) {
                item {
                    GlassEmptyState(
                        icon = PohIcons.Layers,
                        title = "Belum Ada Kategori",
                        subtitle = "Buat kategori agar katalog produk lebih tertata."
                    )
                }
            } else {
                items(state.categories, key = { it.id }) { category ->
                    val count = state.products.count { it.categoryId == category.id }
                    CategoryCard(
                        category = category,
                        productCount = count,
                        onEdit = {
                            editingCategory = category
                            showCategoryDialog = true
                        },
                        onDelete = { deletingCategory = category }
                    )
                }
            }
        }
            }
        }

        FixedGlassTopBar(
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            FixedGlassHeaderTitle(
                title = "Produk & Kategori",
                subtitle = "${state.products.size} produk • ${state.categories.size} kategori",
                isScrolled = isScrolled,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ThemeModeToggleButton(
                    buttonSize = 40.dp,
                    iconSize = 18.dp,
                    tag = "theme_toggle_products_button"
                )
                GlassPrimaryButton(
                    text = if (segmentIdx == 0) "Tambah" else "Kategori",
                    icon = PohIcons.Plus,
                    tag = "add_product_or_category_button",
                    onClick = {
                        if (segmentIdx == 0) {
                            editingProduct = null
                            showProductSheet = true
                        } else {
                            editingCategory = null
                            showCategoryDialog = true
                        }
                    }
                )
            }
        }

        GlassOverlayLoadingBar(
            visible = state.isMutatingAction(PohAdminViewModel.MUT_PRODUCT, PohAdminViewModel.MUT_CATEGORY),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    if (showProductSheet) {
        ProductEditorSheet(
            product = editingProduct,
            categories = state.categories,
            onDismiss = { showProductSheet = false },
            onSave = { name, catId, price, stock, desc, localUri, active ->
                onUpsertProduct(
                    context,
                    editingProduct?.id,
                    name,
                    catId,
                    price,
                    stock,
                    desc,
                    localUri,
                    editingProduct?.imageUrl,
                    active
                )
                showProductSheet = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            category = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = { name ->
                onUpsertCategory(editingCategory?.id, name)
                showCategoryDialog = false
            }
        )
    }

    deletingProduct?.let { target ->
        PohGlassDialog(
            onDismissRequest = { deletingProduct = null },
            title = "Hapus Produk?",
            subtitle = "Aksi permanen katalog toko",
            tone = PohAlertTone.DANGER,
            icon = PohIcons.Trash,
            tag = "delete_product_dialog",
            confirmButton = {
                GlassPrimaryButton(
                    text = "Hapus",
                    icon = PohIcons.Trash,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onDeleteProduct(target.id)
                        deletingProduct = null
                    }
                )
            }
        ) {
            GlassInnerBox {
                Text(
                    text = "Produk \"${target.name}\" akan dihapus permanen dari katalog toko.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }
    }

    deletingCategory?.let { target ->
        PohGlassDialog(
            onDismissRequest = { deletingCategory = null },
            title = "Hapus Kategori?",
            subtitle = "Produk tetap tersimpan aman",
            tone = PohAlertTone.DANGER,
            icon = PohIcons.Trash,
            tag = "delete_category_dialog",
            confirmButton = {
                GlassPrimaryButton(
                    text = "Hapus",
                    icon = PohIcons.Trash,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onDeleteCategory(target.id)
                        deletingCategory = null
                    }
                )
            }
        ) {
            GlassInnerBox {
                Text(
                    text = "Kategori \"${target.name}\" akan dihapus. Produk terkait tetap ada (menjadi tanpa kategori).",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) PohTealPrimary else PohGlassFill,
        animationSpec = tween(180),
        label = "cat_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) PohMint.copy(alpha = 0.72f) else PohBorderGlass,
        animationSpec = tween(180),
        label = "cat_pill_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) PohOnAccent else PohTextSecondary,
        animationSpec = tween(180),
        label = "cat_pill_text"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.height(38.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    categoryName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: () -> Unit
) {
    val stock = product.stock
    val (stockText, stockColor, stockBg) = when {
        stock == null -> Triple("Tidak Dilacak", PohInfo, PohInfoBg)
        stock <= 0 -> Triple("Habis", PohDanger, PohDangerBg)
        stock <= 5 -> Triple("Sisa $stock", PohWarning, PohWarningBg)
        else -> Triple("Stok $stock", PohMint, PohTealPrimary.copy(alpha = 0.2f))
    }
    val imgUrl = resolvePohImageUrl(product.imageUrl)

    GlassCard(contentPadding = PaddingValues(13.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(PohGlassFill)
                    .border(1.dp, PohBorderGlass, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (imgUrl != null) {
                    AsyncImage(
                        model = imgUrl,
                        imageLoader = PohNetworkProvider.imageLoader,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(PohIcons.Box, contentDescription = null, tint = PohMint, modifier = Modifier.size(28.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = PohTealAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(text = stockText, color = stockColor, backgroundColor = stockBg)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = PohTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(product.price.toLong()),
                    style = MonoMetricSmall,
                    color = PohMint,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (product.isActive) "Aktif" else "Nonaktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.isActive) PohTextSecondary else PohTextMuted
                        )
                        GlassSwitch(checked = product.isActive, onCheckedChange = { onToggleActive() })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onEdit,
                            shape = CircleShape,
                            color = PohTealPrimary.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, PohMint.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("edit_product_${product.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(PohIcons.Edit, contentDescription = "Edit produk", tint = PohMint, modifier = Modifier.size(17.dp))
                            }
                        }
                        Surface(
                            onClick = onDelete,
                            shape = CircleShape,
                            color = PohDangerBg,
                            border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("delete_product_${product.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(PohIcons.Trash, contentDescription = "Hapus produk", tint = PohDanger, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    productCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(icon = PohIcons.Layers, tint = PohMint)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PohTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$productCount produk terdaftar",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTealAccent
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onEdit,
                    shape = CircleShape,
                    color = PohTealPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, PohMint.copy(alpha = 0.3f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PohIcons.Edit, contentDescription = "Edit kategori", tint = PohMint, modifier = Modifier.size(17.dp))
                    }
                }
                Surface(
                    onClick = onDelete,
                    shape = CircleShape,
                    color = PohDangerBg,
                    border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.35f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PohIcons.Trash, contentDescription = "Hapus kategori", tint = PohDanger, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorSheet(
    product: Product?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (String, String?, Int, Int?, String?, Uri?, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var nameTouched by remember { mutableStateOf(false) }
    var categoryId by remember { mutableStateOf(product?.categoryId) }
    var priceText by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var priceTouched by remember { mutableStateOf(false) }
    var stockText by remember { mutableStateOf(product?.stock?.toString() ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var isActive by remember { mutableStateOf(product?.isActive ?: true) }

    val nameError = if (nameTouched && name.trim().isEmpty()) "Nama produk wajib diisi" else null
    val parsedPriceValue = priceText.toIntOrNull() ?: 0
    val priceError = when {
        priceTouched && priceText.isBlank() -> "Harga wajib diisi"
        priceText.isNotBlank() && parsedPriceValue <= 0 -> "Harga harus > Rp 0"
        else -> null
    }
    val parsedStockValue = stockText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
    val stockError = if (parsedStockValue != null && parsedStockValue > 1_000_000) "Maks 1.000.000" else null

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PohSurfaceElevated,
        contentColor = PohTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (product == null) "Tambah Produk Baru" else "Edit Produk",
                style = MaterialTheme.typography.headlineSmall,
                color = PohTextPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(PohGlassFill)
                        .border(1.dp, PohBorderGlass, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val previewModel: Any? = pickedUri ?: resolvePohImageUrl(product?.imageUrl)
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            imageLoader = PohNetworkProvider.imageLoader,
                            contentDescription = "Foto produk",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(PohIcons.Box, contentDescription = null, tint = PohMint, modifier = Modifier.size(28.dp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassOutlinedButton(
                        text = "Upload Foto Produk",
                        icon = PohIcons.Upload,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        tag = "pick_product_photo_button"
                    )
                    Text(
                        text = "JPG/PNG/WebP/GIF, maks 5 MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = PohTextMuted
                    )
                }
            }

            GlassTextField(
                value = name,
                onValueChange = {
                    nameTouched = true
                    if (it.length <= 100) name = it
                },
                label = "Nama Produk (maks 100)",
                placeholder = "Masukkan nama produk",
                errorText = nameError,
                tag = "product_name_input"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = PohTextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryFilterPill(
                            label = "Tanpa Kategori",
                            selected = categoryId == null,
                            onClick = { categoryId = null }
                        )
                    }
                    items(categories) { cat ->
                        CategoryFilterPill(
                            label = cat.name,
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = priceText,
                    onValueChange = {
                        priceTouched = true
                        priceText = it.filter(Char::isDigit)
                    },
                    label = "Harga (Rp)",
                    placeholder = "25000",
                    errorText = priceError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.1f),
                    tag = "product_price_input"
                )
                GlassTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter(Char::isDigit).take(7) },
                    label = "Stok (kosong = bebas)",
                    placeholder = "Tak terbatas",
                    errorText = stockError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f),
                    tag = "product_stock_input"
                )
            }

            GlassTextField(
                value = description,
                onValueChange = { if (it.length <= 500) description = it },
                label = "Deskripsi Singkat (maks 500)",
                singleLine = false,
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tampilkan di Storefront", style = MaterialTheme.typography.bodyMedium, color = PohTextPrimary)
                GlassSwitch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Spacer(modifier = Modifier.height(4.dp))
            GlassPrimaryButton(
                text = "Simpan Produk",
                icon = PohIcons.Check,
                enabled = name.isNotBlank() && (priceText.toIntOrNull() ?: 0) > 0,
                modifier = Modifier.fillMaxWidth(),
                tag = "save_product_button",
                onClick = {
                    val parsedPrice = priceText.toIntOrNull() ?: 0
                    val parsedStock = stockText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
                    onSave(
                        name,
                        categoryId,
                        parsedPrice,
                        parsedStock,
                        description.takeIf { it.isNotBlank() },
                        pickedUri,
                        isActive
                    )
                }
            )
        }
    }
}

@Composable
private fun CategoryEditorDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var nameTouched by remember { mutableStateOf(false) }

    PohGlassDialog(
        onDismissRequest = onDismiss,
        title = if (category == null) "Tambah Kategori" else "Edit Kategori",
        subtitle = "Pengelompokan produk menu",
        tone = PohAlertTone.BRAND,
        icon = PohIcons.Layers,
        tag = "category_editor_dialog",
        confirmButton = {
            GlassPrimaryButton(
                text = "Simpan",
                icon = PohIcons.Check,
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSave(name) }
            )
        }
    ) {
        GlassTextField(
            value = name,
            onValueChange = {
                nameTouched = true
                if (it.length <= 50) name = it
            },
            label = "Nama Kategori (maks 50)",
            placeholder = "Contoh: Minuman Dingin",
            errorText = if (nameTouched && name.isBlank()) "Nama kategori wajib diisi" else null,
            tag = "category_name_input"
        )
    }
}
