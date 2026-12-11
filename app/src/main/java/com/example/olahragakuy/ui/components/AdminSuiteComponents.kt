package com.example.olahragakuy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.businessVenueUi
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.search
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

// =============================================================================
// Token Warna Admin Suite (Selaras bahasa desain Dark-Navy X/IG di atas HomeNavy)
// =============================================================================

val AdminSurfaceTonal = Color(0xFF13263B)
val AdminSurfaceElevated = Color(0xFF172D45)
val AdminDialogSurface = Color(0xFF112236)
val AdminHairlineDivider = Color.White.copy(alpha = 0.08f)
val AdminSubtleBorder = Color.White.copy(alpha = 0.12f)
val AdminMutedText = Color(0xFF8FA6C0)
val AdminChevronColor = Color.White.copy(alpha = 0.42f)
val AdminDangerAccent = Color(0xFFEF5350)
val AdminDangerContent = Color(0xFFFF8A80)
val AdminSuccessAccent = Color(0xFF22C55E)
val AdminSuccessContent = Color(0xFF6EE7B7)
val AdminWarningContent = Color(0xFFFFB74D)
val AdminInfoAccent = Color(0xFF60A5FA)
val AdminInfoContent = Color(0xFF93C5FD)

/**
 * Variasi nada tonal untuk badge pill, banner umpan balik, dan indikator status di Admin Suite.
 */
enum class AdminBadgeTone {
    PENDING_WARNING,
    APPROVED_SUCCESS,
    REJECTED_DANGER,
    NEUTRAL_INFO,
}

private data class AdminBadgePalette(
    val containerColor: Color,
    val borderColor: Color,
    val contentColor: Color,
)

private fun AdminBadgeTone.palette(): AdminBadgePalette = when (this) {
    AdminBadgeTone.PENDING_WARNING -> AdminBadgePalette(
        containerColor = HomeOrange.copy(alpha = 0.14f),
        borderColor = HomeOrange.copy(alpha = 0.44f),
        contentColor = AdminWarningContent,
    )

    AdminBadgeTone.APPROVED_SUCCESS -> AdminBadgePalette(
        containerColor = AdminSuccessAccent.copy(alpha = 0.14f),
        borderColor = AdminSuccessAccent.copy(alpha = 0.40f),
        contentColor = AdminSuccessContent,
    )

    AdminBadgeTone.REJECTED_DANGER -> AdminBadgePalette(
        containerColor = AdminDangerAccent.copy(alpha = 0.15f),
        borderColor = AdminDangerAccent.copy(alpha = 0.44f),
        contentColor = AdminDangerContent,
    )

    AdminBadgeTone.NEUTRAL_INFO -> AdminBadgePalette(
        containerColor = AdminInfoAccent.copy(alpha = 0.14f),
        borderColor = AdminInfoAccent.copy(alpha = 0.36f),
        contentColor = AdminInfoContent,
    )
}

// =============================================================================
// Search Bar & Filter Chip Bersama
// =============================================================================

/**
 * Search bar pill gelap tonal bersama untuk seluruh layar Admin Suite.
 * Tidak memakai outline oranye tebal; hanya menampilkan aksen halus [HomeOrange] saat fokus
 * serta tombol hapus `×` otomatis ketika [query] tidak kosong.
 */
@Composable
fun AdminSuiteSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
    clearContentDescription: String = LocalAppStrings.current.search.clearSearchDesc,
    searchContentDescription: String = LocalAppStrings.current.search.searchIconDesc,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) HomeOrange.copy(alpha = 0.65f) else AdminSubtleBorder

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(AdminSurfaceTonal)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = searchContentDescription,
            tint = if (isFocused) HomeOrange else AdminMutedText,
            modifier = Modifier.size(19.dp),
        )

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = HomeText,
                fontFamily = Poppins,
                fontSize = 13.5.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = AdminMutedText,
                            fontFamily = Poppins,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )

        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = clearContentDescription,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = clearContentDescription,
                    tint = HomeText.copy(alpha = 0.8f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/**
 * Filter chip gelap tonal beraksen [HomeOrange] saat aktif (menggantikan chip putih silau lama).
 * Mendukung opsional angka [count], [leadingIcon], serta [trailingIcon] (mis. dropdown atau dismiss `×`).
 */
@Composable
fun AdminSuiteFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null,
) {
    val containerColor = if (selected) HomeOrange.copy(alpha = 0.16f) else AdminSurfaceTonal
    val borderColor = if (selected) HomeOrange.copy(alpha = 0.72f) else AdminSubtleBorder
    val contentColor = if (selected) HomeOrange else HomeText.copy(alpha = 0.86f)
    val countContainerColor = if (selected) {
        HomeOrange.copy(alpha = 0.24f)
    } else {
        Color.White.copy(alpha = 0.08f)
    }
    val countTextColor = if (selected) HomeOrange else AdminMutedText

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp),
                )
            }

            Text(
                text = label,
                color = contentColor,
                fontFamily = Poppins,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (count != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(countContainerColor)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > 99) "99+" else count.toString(),
                        color = countTextColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                    )
                }
            }

            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = trailingContentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

// =============================================================================
// Badge Pill, Container Daftar, Divider, & Chevron Standar
// =============================================================================

/**
 * Badge pill tonal kompak dan konsisten untuk status, jenis laporan, maupun tipe aksi moderasi.
 */
@Composable
fun AdminSuiteBadgePill(
    text: String,
    tone: AdminBadgeTone,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val palette = tone.palette()
    Surface(
        shape = RoundedCornerShape(50),
        color = palette.containerColor,
        border = BorderStroke(0.8.dp, palette.borderColor),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.contentColor,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = text,
                color = palette.contentColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Container baris/kartu gelap tonal rapi untuk item daftar Admin Suite
 * (menggantikan blok `HomeBlue` tebal & kartu gradien berat).
 */
@Composable
fun AdminSuiteListItemContainer(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = AdminSurfaceTonal,
    borderColor: Color = AdminSubtleBorder,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .then(clickableModifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Garis pembatas horizontal halus untuk memisahkan metadata di dalam kartu maupun antar baris.
 */
@Composable
fun AdminSuiteSectionDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 0.8.dp,
    color: Color = AdminHairlineDivider,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color,
    )
}

/**
 * Ikon chevron standar Admin Suite (menggantikan ikon segitiga `PlayArrow` oranye lama).
 */
@Composable
fun AdminSuiteChevron(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = AdminChevronColor,
    size: Dp = 20.dp,
) {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
    )
}

// =============================================================================
// Top Bar Action Pill, Baris Menu Minimalis, & Underline Tabs ala X
// =============================================================================

/**
 * Tombol pill kompak beraksen [HomeOrange] untuk slot `actions` kanan `KuySubScreenTopBar`
 * (seragam dengan `PostComposerPrimaryButton` bergaya X).
 */
@Composable
fun AdminSuiteTopBarActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HomeOrange,
            contentColor = Color.White,
            disabledContainerColor = HomeOrange.copy(alpha = 0.38f),
            disabledContentColor = Color.White.copy(alpha = 0.65f),
        ),
        contentPadding = PaddingValues(
            horizontal = if (leadingIcon != null) 12.dp else 14.dp,
            vertical = 0.dp,
        ),
        modifier = modifier.height(34.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Baris menu datar minimalis ala X/IG (selaras `SettingsMenuRow`) tanpa kartu gradien berat.
 * Menampilkan wadah ikon tonal `38.dp`, judul tegas, subjudul padat maks. 1 baris opsional,
 * badge angka kompak opsional ketika [badgeCount] > 0, dan [AdminSuiteChevron] di kanan.
 */
@Composable
fun AdminSuiteMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeCount: Int = 0,
    badgeTone: AdminBadgeTone = AdminBadgeTone.PENDING_WARNING,
    iconTint: Color = HomeOrange,
    iconContainerColor: Color = AdminSurfaceTonal,
    enabled: Boolean = true,
) {
    val iconShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(iconShape)
                .background(iconContainerColor)
                .border(0.8.dp, AdminSubtleBorder, iconShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (badgeCount > 0) {
            Spacer(Modifier.width(8.dp))
            AdminSuiteBadgePill(
                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                tone = badgeTone,
            )
        }

        Spacer(Modifier.width(8.dp))

        AdminSuiteChevron()
    }
}

/** Item tab untuk [AdminSuiteUnderlineTabs]. */
data class AdminSuiteTabItem(
    val label: String,
    val badgeCount: Int = 0,
)

/**
 * Underline tab bar full-width ala X (selaras `FollowListTabRow`) dengan badge angka tonal
 * kompak ketika [AdminSuiteTabItem.badgeCount] > 0, indikator garis [HomeOrange] `2.5.dp` di
 * bawah tab aktif, dan [AdminSuiteSectionDivider] tipis di bagian dasar.
 */
@Composable
fun AdminSuiteUnderlineTabs(
    tabs: List<AdminSuiteTabItem>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectTab(index) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = tab.label,
                            color = if (selected) HomeText else AdminMutedText,
                            fontFamily = Poppins,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (tab.badgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) {
                                            HomeOrange.copy(alpha = 0.20f)
                                        } else {
                                            Color.White.copy(alpha = 0.08f)
                                        },
                                    )
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (tab.badgeCount > 99) "99+" else tab.badgeCount.toString(),
                                    color = if (selected) HomeOrange else AdminMutedText,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                            .background(if (selected) HomeOrange else Color.Transparent),
                    )
                }
            }
        }
        AdminSuiteSectionDivider()
    }
}

// =============================================================================
// State Loading, Kosong, Error, Banner Umpan Balik, & Dialog Gelap Seragam
// =============================================================================

/** Indikator loading terpusat seragam untuk layar Admin Suite. */
@Composable
fun AdminSuiteLoadingState(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = HomeOrange,
            strokeWidth = 2.6.dp,
        )
    }
}

/** State kosong terpusat dengan ikon tonal, judul, deskripsi, dan tombol aksi opsional (mis. Reset Filter). */
@Composable
fun AdminSuiteEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AdminSurfaceTonal)
                .border(1.dp, AdminSubtleBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = title,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = body,
            color = AdminMutedText,
            fontFamily = Poppins,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center,
        )

        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = HomeOrange.copy(alpha = 0.12f),
                    contentColor = HomeOrange,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    text = actionLabel,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                )
            }
        }
    }
}

/** State error terpusat dengan tombol muat ulang opsional. */
@Composable
fun AdminSuiteErrorState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    retryLabel: String = LocalAppStrings.current.common.retry,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(AdminDangerAccent.copy(alpha = 0.14f))
                .border(1.dp, AdminDangerAccent.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = AdminDangerContent,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = title,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )

        if (message.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                color = AdminMutedText,
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
        }

        if (onRetry != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 9.dp),
            ) {
                Text(
                    text = retryLabel,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

/** Banner umpan balik singkat bertema gelap tonal (menggantikan banner `HomeBlue` ber-outline keras). */
@Composable
fun AdminSuiteFeedbackBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: AdminBadgeTone = AdminBadgeTone.APPROVED_SUCCESS,
) {
    val palette = tone.palette()
    val leadingIcon = when (tone) {
        AdminBadgeTone.APPROVED_SUCCESS -> Icons.Rounded.CheckCircle
        AdminBadgeTone.PENDING_WARNING -> Icons.Rounded.WarningAmber
        AdminBadgeTone.REJECTED_DANGER -> Icons.Rounded.ErrorOutline
        AdminBadgeTone.NEUTRAL_INFO -> Icons.Rounded.Info
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AdminDialogSurface,
        border = BorderStroke(1.dp, palette.borderColor),
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = palette.contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                color = HomeText,
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

/**
 * Kartu konfirmasi gelap tonal yang dapat dipakai baik sebagai overlay in-screen
 * maupun isi di dalam [AdminSuiteDarkAlertDialog].
 */
@Composable
fun AdminSuiteConfirmCard(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String? = LocalAppStrings.current.common.cancel,
    confirmContainerColor: Color = HomeOrange,
    isBusy: Boolean = false,
    icon: ImageVector? = null,
    iconTint: Color = confirmContainerColor,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(min = 280.dp, max = 380.dp),
        shape = RoundedCornerShape(22.dp),
        color = AdminDialogSurface,
        border = BorderStroke(1.dp, AdminSubtleBorder),
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.14f))
                        .border(1.dp, iconTint.copy(alpha = 0.36f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            Text(
                text = title,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                textAlign = TextAlign.Center,
            )

            if (message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!cancelLabel.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AdminSubtleBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AdminSurfaceTonal,
                            contentColor = HomeText,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        Text(
                            text = cancelLabel,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Button(
                    onClick = onConfirm,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = confirmContainerColor,
                        contentColor = Color.White,
                        disabledContainerColor = confirmContainerColor.copy(alpha = 0.55f),
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = confirmLabel,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog modal gelap tonal seragam untuk pesan error maupun konfirmasi aksi di Admin Suite.
 */
@Composable
fun AdminSuiteDarkAlertDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String = LocalAppStrings.current.common.gotIt,
    dismissLabel: String? = null,
    confirmContainerColor: Color = HomeOrange,
    isBusy: Boolean = false,
    icon: ImageVector? = null,
    iconTint: Color = confirmContainerColor,
) {
    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AdminSuiteConfirmCard(
                title = title,
                message = message,
                confirmLabel = confirmLabel,
                cancelLabel = dismissLabel,
                onConfirm = onConfirm,
                onDismiss = onDismiss,
                confirmContainerColor = confirmContainerColor,
                isBusy = isBusy,
                icon = icon,
                iconTint = iconTint,
            )
        }
    }
}

// =============================================================================
// Katalog Preview Dwibahasa (ID & EN) — 100% Aman LocalInspectionMode
// =============================================================================

@Composable
private fun AdminSuiteComponentsCatalogPreviewContent() {
    val strings = LocalAppStrings.current
    val moderationStrings = strings.businessClaimModeration
    val businessStrings = strings.business
    val venueUiStrings = strings.businessVenueUi
    val reportStrings = strings.adminReport

    var query by remember { mutableStateOf("BolaKuy") }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Top Bar Action Pill (+ Tambah / + Add)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = businessStrings.hubManageAndAddVenuesTitle,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            AdminSuiteTopBarActionPill(
                label = venueUiStrings.addLocationShortButton,
                leadingIcon = Icons.Rounded.Add,
                onClick = {},
            )
        }

        // 2. Underline Tabs ala X
        AdminSuiteUnderlineTabs(
            tabs = listOf(
                AdminSuiteTabItem(label = businessStrings.tabVenuesAndEdits, badgeCount = 2),
                AdminSuiteTabItem(label = businessStrings.tabVenueClaims, badgeCount = 1),
            ),
            selectedIndex = selectedTab,
            onSelectTab = { selectedTab = it },
        )

        // 3. Baris Menu Minimalis (dengan & tanpa badge)
        Column(modifier = Modifier.fillMaxWidth()) {
            AdminSuiteMenuRow(
                icon = Icons.Rounded.EditLocationAlt,
                title = businessStrings.hubManageAndAddVenuesTitle,
                subtitle = venueUiStrings.hubManageAndAddVenuesSubtitle,
                onClick = {},
            )
            AdminSuiteSectionDivider()
            AdminSuiteMenuRow(
                icon = Icons.AutoMirrored.Rounded.FactCheck,
                title = businessStrings.hubAdminRequestsTitle,
                subtitle = venueUiStrings.hubAdminRequestsSubtitle,
                badgeCount = 3,
                badgeTone = AdminBadgeTone.REJECTED_DANGER,
                onClick = {},
            )
            AdminSuiteSectionDivider()
            AdminSuiteMenuRow(
                icon = Icons.Rounded.History,
                title = businessStrings.hubModerationHistoryTitle,
                subtitle = venueUiStrings.hubModerationHistorySubtitle,
                iconTint = HomeText,
                onClick = {},
            )
            AdminSuiteSectionDivider()
        }

        // 4. Search Bar Gelap Tonal
        AdminSuiteSearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = moderationStrings.adminBusinessNameSearchPlaceholder,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        // 5. Deretan Filter Chips Gelap Tonal beraksen HomeOrange
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdminSuiteFilterChip(
                label = reportStrings.filterChipLabel,
                selected = false,
                leadingIcon = Icons.Rounded.FilterList,
                onClick = {},
            )
            AdminSuiteFilterChip(
                label = businessStrings.statusPending,
                selected = true,
                count = 3,
                onClick = {},
            )
            AdminSuiteFilterChip(
                label = businessStrings.statusApproved,
                selected = false,
                count = 12,
                onClick = {},
            )
            AdminSuiteFilterChip(
                label = reportStrings.allCategoriesLabel,
                selected = false,
                trailingIcon = Icons.Rounded.KeyboardArrowDown,
                onClick = {},
            )
        }

        // 6. 4 Tone Badge Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AdminSuiteBadgePill(
                text = businessStrings.statusPending,
                tone = AdminBadgeTone.PENDING_WARNING,
            )
            AdminSuiteBadgePill(
                text = businessStrings.statusApproved,
                tone = AdminBadgeTone.APPROVED_SUCCESS,
            )
            AdminSuiteBadgePill(
                text = businessStrings.statusRejected,
                tone = AdminBadgeTone.REJECTED_DANGER,
            )
            AdminSuiteBadgePill(
                text = reportStrings.typePost,
                tone = AdminBadgeTone.NEUTRAL_INFO,
            )
        }

        // 7. Contoh List Item Container + Divider Halus + Chevron Standar
        AdminSuiteListItemContainer(
            onClick = {},
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BolaKuy Arena Medan",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = moderationStrings.formatAdminPreviousNamePrefix("BolaKuy Sport Club"),
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdminSuiteBadgePill(
                    text = businessStrings.statusPending,
                    tone = AdminBadgeTone.PENDING_WARNING,
                )
                Spacer(Modifier.width(6.dp))
                AdminSuiteChevron(contentDescription = reportStrings.viewReportDetailDesc)
            }

            AdminSuiteSectionDivider(modifier = Modifier.padding(vertical = 10.dp))

            Text(
                text = moderationStrings.formatAdminBusinessNameReviewedBy("Admin OlahragaKuy"),
                color = AdminMutedText,
                fontFamily = Poppins,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // 8. Banner Umpan Balik
        AdminSuiteFeedbackBanner(
            message = moderationStrings.toastBusinessNameApproved,
            tone = AdminBadgeTone.APPROVED_SUCCESS,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        // 9. Kartu Konfirmasi Gelap Seragam
        AdminSuiteConfirmCard(
            title = moderationStrings.adminBusinessNameConfirmApproveTitle,
            message = moderationStrings.formatAdminBusinessNameConfirmApproveMessage(
                currentName = "BolaKuy Sport Club",
                requestedName = "BolaKuy Arena Medan",
            ),
            confirmLabel = businessStrings.approveActionButton,
            onConfirm = {},
            onDismiss = {},
            icon = Icons.Rounded.Badge,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Preview(
    name = "Katalog Komponen Admin Suite (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 820,
)
@Composable
private fun AdminSuiteComponentsCatalogIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminSuiteComponentsCatalogPreviewContent()
    }
}

@Preview(
    name = "Admin Suite Components Catalog (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 820,
)
@Composable
private fun AdminSuiteComponentsCatalogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminSuiteComponentsCatalogPreviewContent()
    }
}
