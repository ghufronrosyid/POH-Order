package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.icons.PohIcons
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp ${formatter.format(amount)}"
}

fun formatRupiahCompact(amount: Long): String {
    return when {
        amount >= 1_000_000L -> String.format(Locale("in", "ID"), "Rp %.1fjt", amount / 1_000_000.0)
        amount >= 1_000L -> String.format(Locale("in", "ID"), "Rp %.0frb", amount / 1_000.0)
        else -> "Rp $amount"
    }
}

@Composable
fun DarkGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PohCharcoalBg)
            .drawBehind {
                // Ambient top-left emerald glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohTealPrimary.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.06f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.12f, size.height * 0.06f)
                )
                // Ambient right-center subtle mint aurora
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohMint.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.42f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.92f, size.height * 0.42f)
                )
                // Ambient bottom-left deep teal glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PohTealAccent.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.25f, size.height * 0.92f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.25f, size.height * 0.92f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = if (highlightBorder) {
            listOf(
                PohMint.copy(alpha = 0.55f),
                PohTealAccent.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.06f)
            )
        } else {
            listOf(
                PohMint.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.03f)
            )
        }
    )
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xD4142622),
            Color(0xC20E1B18)
        )
    )
    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassInnerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0x8A0A1513))
            .border(1.dp, PohBorderSubtle, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    backgroundColor: Color = color.copy(alpha = 0.16f),
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassIconBadge(
    icon: ImageVector,
    tint: Color = PohMint,
    bgColor: Color = PohTealPrimary.copy(alpha = 0.22f),
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    tag: String = "search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = PohTextMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = PohIcons.Search,
                contentDescription = "Cari",
                tint = PohMint,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PohIcons.X,
                        contentDescription = "Hapus pencarian",
                        tint = PohTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PohTealAccent,
            unfocusedBorderColor = PohBorderGlass,
            focusedContainerColor = Color(0xAA0E1C19),
            unfocusedContainerColor = Color(0x8A0E1C19),
            focusedTextColor = PohTextPrimary,
            unfocusedTextColor = PohTextPrimary,
            cursorColor = PohMint
        ),
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: ImageVector? = null,
    supportingText: String? = null,
    tag: String = ""
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = PohTextMuted) }
            } else null,
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = PohMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PohMint,
                unfocusedBorderColor = PohBorderGlass,
                focusedContainerColor = Color(0x990D1A17),
                unfocusedContainerColor = Color(0x780D1A17),
                focusedLabelColor = PohMint,
                unfocusedLabelColor = PohTextSecondary,
                focusedTextColor = PohTextPrimary,
                unfocusedTextColor = PohTextPrimary,
                cursorColor = PohMint
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
        )
        if (!supportingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = PohTextMuted,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = PohCharcoalDeep,
            checkedTrackColor = PohMint,
            checkedBorderColor = PohMint,
            uncheckedThumbColor = PohTextSecondary,
            uncheckedTrackColor = Color(0xFF1A2A26),
            uncheckedBorderColor = PohBorderGlass
        ),
        modifier = modifier.then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    )
}

@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = PohTealPrimary,
    contentColor: Color = PohTextPrimary,
    tag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = PohGlassFillLight,
            disabledContentColor = PohTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .height(48.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = PohMint,
    tag: String = ""
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = tint.copy(alpha = 0.08f),
            contentColor = tint
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .height(48.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x990D1A17))
            .border(1.dp, PohBorderGlass, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(PohTealPrimary, PohTealAccent))
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { onSelect(index) }
                    .testTag("segment_${label.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) PohCharcoalDeep else PohTextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = PohGlassFill,
            border = BorderStroke(1.dp, PohBorderGlass),
            modifier = Modifier
                .size(48.dp)
                .testTag("back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PohIcons.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PohMint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun GlassEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassIconBadge(
                icon = icon,
                tint = PohMint,
                bgColor = PohTealPrimary.copy(alpha = 0.2f),
                size = 56.dp,
                iconSize = 26.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PohTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PohTextSecondary
            )
        }
    }
}

/**
 * Interactive dark-glass vector map card with road grid, optional delivery radius ring,
 * and tappable pin relocation for Pengaturan & Pesanan Detail.
 */
@Composable
fun InteractiveMapPinCard(
    latitude: Double,
    longitude: Double,
    label: String,
    radiusKm: Double? = null,
    interactive: Boolean = false,
    onLocationPicked: ((Double, Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Normalize pin position within visual map box from lat/lng offset around Jakarta (-6.2088, 106.8456)
    val pinFractionX = (((longitude - 106.79) / 0.12).coerceIn(0.15, 0.85)).toFloat()
    val pinFractionY = ((((-6.15) - latitude) / 0.12).coerceIn(0.18, 0.82)).toFloat()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0A1916))
            .border(1.dp, PohBorderGlass, RoundedCornerShape(18.dp))
            .pointerInput(interactive) {
                if (interactive && onLocationPicked != null) {
                    detectTapGestures { offset ->
                        val fx = (offset.x / size.width).coerceIn(0.1f, 0.9f)
                        val fy = (offset.y / size.height).coerceIn(0.1f, 0.9f)
                        val newLng = 106.79 + fx * 0.12
                        val newLat = -6.15 - fy * 0.12
                        onLocationPicked(
                            (Math.round(newLat * 10000.0) / 10000.0),
                            (Math.round(newLng * 10000.0) / 10000.0)
                        )
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle map grid & stylized roads
            val gridColor = PohMint.copy(alpha = 0.08f)
            for (i in 1..6) {
                drawLine(gridColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), 1.5f)
            }
            for (i in 1..4) {
                drawLine(gridColor, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 1.5f)
            }
            // Diagonal arterial roads
            val roadColor = PohTealAccent.copy(alpha = 0.22f)
            drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w, h * 0.28f), 5f)
            drawLine(roadColor, Offset(w * 0.22f, 0f), Offset(w * 0.68f, h), 4f)
            drawLine(PohTealPrimary.copy(alpha = 0.16f), Offset(0f, h * 0.25f), Offset(w, h * 0.62f), 3f)

            val pinCenter = Offset(w * pinFractionX, h * pinFractionY)

            // Delivery radius visual circle
            if (radiusKm != null && radiusKm > 0.0) {
                val rPx = (radiusKm.toFloat() / 15f).coerceIn(0.16f, 0.46f) * minOf(w, h)
                drawCircle(
                    color = PohTealAccent.copy(alpha = 0.18f),
                    radius = rPx,
                    center = pinCenter
                )
                drawCircle(
                    color = PohMint.copy(alpha = 0.65f),
                    radius = rPx,
                    center = pinCenter,
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            } else {
                // Soft glow halo around pin
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PohMint.copy(alpha = 0.35f), Color.Transparent),
                        center = pinCenter,
                        radius = 42.dp.toPx()
                    ),
                    radius = 42.dp.toPx(),
                    center = pinCenter
                )
            }

            // Pin marker
            drawCircle(
                color = PohMint,
                radius = 9.dp.toPx(),
                center = pinCenter
            )
            drawCircle(
                color = PohCharcoalDeep,
                radius = 4.dp.toPx(),
                center = pinCenter
            )
        }

        // Top-left label pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PohCharcoalBg.copy(alpha = 0.85f))
                .border(1.dp, PohBorderGlass, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = PohIcons.MapPin,
                contentDescription = null,
                tint = PohMint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PohTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bottom coordinate badge
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PohCharcoalBg.copy(alpha = 0.85f))
                .border(1.dp, PohBorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.4f, %.4f", latitude, longitude),
                style = MonoMetricSmall,
                color = PohMintSoft
            )
            if (interactive) {
                Text(
                    text = "• Ketuk peta geser pin",
                    style = MaterialTheme.typography.labelSmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}

/**
 * Crisp deterministic vector QRIS card preview for Pembayaran screen when no custom image uploaded.
 */
@Composable
fun QrisVectorCard(
    merchantName: String,
    nmid: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF4FBF9))
            .border(1.dp, PohTealAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QRIS",
                style = MaterialTheme.typography.titleLarge,
                color = PohCharcoalBg,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "NMID: $nmid",
                style = MonoMetricSmall,
                color = Color(0xFF334E48)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = merchantName,
            style = MaterialTheme.typography.titleSmall,
            color = PohTealPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .size(152.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(10.dp)
        ) {
            val cells = 15
            val cellSize = size.width / cells
            fun drawFinder(col: Int, row: Int) {
                drawRoundRect(
                    color = PohCharcoalBg,
                    topLeft = Offset(col * cellSize, row * cellSize),
                    size = Size(cellSize * 5f, cellSize * 5f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset((col + 1) * cellSize, (row + 1) * cellSize),
                    size = Size(cellSize * 3f, cellSize * 3f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRect(
                    color = PohTealPrimary,
                    topLeft = Offset((col + 2) * cellSize, (row + 2) * cellSize),
                    size = Size(cellSize, cellSize)
                )
            }
            drawFinder(0, 0)
            drawFinder(cells - 5, 0)
            drawFinder(0, cells - 5)

            // Deterministic pseudo-QR data modules
            for (r in 0 until cells) {
                for (c in 0 until cells) {
                    val inTopLeft = r < 6 && c < 6
                    val inTopRight = r < 6 && c >= cells - 6
                    val inBottomLeft = r >= cells - 6 && c < 6
                    if (!inTopLeft && !inTopRight && !inBottomLeft) {
                        val hash = (r * 31 + c * 17 + r * c) % 5
                        if (hash == 0 || hash == 2) {
                            drawRect(
                                color = PohCharcoalBg,
                                topLeft = Offset(c * cellSize + 1f, r * cellSize + 1f),
                                size = Size(cellSize - 2f, cellSize - 2f)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Scan QR untuk pembayaran instan POH Order",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF47635C)
        )
    }
}
