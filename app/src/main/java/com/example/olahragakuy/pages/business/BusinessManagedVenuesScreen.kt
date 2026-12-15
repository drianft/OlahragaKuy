package com.example.olahragakuy.pages.business

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.pages.venuefinder.localizedOperatingHoursLabel
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.pages.venuefinder.softDeleteAdminVenue
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminDialogSurface
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteChevron
import com.example.olahragakuy.ui.components.AdminSuiteEmptyState
import com.example.olahragakuy.ui.components.AdminSuiteErrorState
import com.example.olahragakuy.ui.components.AdminSuiteFeedbackBanner
import com.example.olahragakuy.ui.components.AdminSuiteLoadingState
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSuiteTopBarActionPill
import com.example.olahragakuy.ui.components.AdminSurfaceElevated
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
import com.example.olahragakuy.ui.components.AdminWarningContent
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessVenueUi
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

/**
 * Layar **`Atur Lokasi`** (Akun Bisnis) / **`Atur & Tambah Lokasi`** (Admin)
 * menampilkan venue yang sudah disetujui dan sedang aktif tampil di peta umum
 * (`approvalStatus == APPROVED && isActive`).
 */
@Composable
fun BusinessManagedVenuesScreen(
    venues: List<BusinessVenueItem>,
    onBack: () -> Unit,
    onSelectVenue: (BusinessVenueItem) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    isAdmin: Boolean = false,
    onAddVenueClick: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val activeVenues = remember(venues) { filterApprovedActiveVenues(venues) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = HomeNavy,
        topBar = {
            KuySubScreenTopBar(
                title = if (isAdmin) {
                    strings.business.hubManageAndAddVenuesTitle
                } else {
                    strings.business.hubManageVenuesTitle
                },
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
                actions = {
                    when {
                        isAdmin && onAddVenueClick != null -> {
                            AdminSuiteTopBarActionPill(
                                label = strings.businessVenueUi.addLocationShortButton,
                                leadingIcon = Icons.Rounded.Add,
                                onClick = onAddVenueClick,
                            )
                        }

                        !isAdmin && activeVenues.isNotEmpty() -> {
                            AdminSuiteBadgePill(
                                text = activeVenues.size.toString(),
                                tone = AdminBadgeTone.NEUTRAL_INFO,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(innerPadding),
        ) {
            when {
                isLoading && activeVenues.isEmpty() -> {
                    AdminSuiteLoadingState(
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                !errorMessage.isNullOrBlank() && activeVenues.isEmpty() -> {
                    AdminSuiteErrorState(
                        title = strings.common.genericError,
                        message = errorMessage,
                        retryLabel = strings.common.retry,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                activeVenues.isEmpty() -> {
                    AdminSuiteEmptyState(
                        icon = Icons.Rounded.Storefront,
                        title = strings.businessVenueUi.emptyManagedVenuesTitle,
                        body = if (isAdmin) {
                            strings.businessVenueUi.emptyManagedVenuesBodyAdmin
                        } else {
                            strings.businessVenueUi.emptyManagedVenuesBodyBusiness
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(
                            items = activeVenues,
                            key = { it.id },
                        ) { venue ->
                            ManagedVenueListRow(
                                venue = venue,
                                showOwnerInfo = isAdmin,
                                onClick = { onSelectVenue(venue) },
                            )
                            AdminSuiteSectionDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagedVenueListRow(
    venue: BusinessVenueItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showOwnerInfo: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val categoryLabel = localizedVenueCategoryLabel(venue.sportCategory, strings)
    val metaLine = remember(
        categoryLabel,
        venue.operatingHours,
        venue.ownerName,
        showOwnerInfo,
        strings,
    ) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = HomeOrange,
                    fontWeight = FontWeight.SemiBold,
                ),
            ) {
                append(categoryLabel)
            }
            if (venue.operatingHours.isNotBlank()) {
                append(" • ")
                append(localizedOperatingHoursLabel(venue.operatingHours, strings))
            }
            if (showOwnerInfo) {
                append(" • ")
                append(venue.ownerName.ifBlank { strings.business.unclaimedVenueBadge })
            }
        }
    }
    val summaryText = venue.shortDescription
        .ifBlank { venue.description }
        .ifBlank { venue.address }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val thumbShape = RoundedCornerShape(12.dp)
        BusinessVenueThumbnail(
            imageUrl = venue.imageUrl,
            contentDescription = venue.name,
            modifier = Modifier
                .size(60.dp)
                .clip(thumbShape)
                .border(0.8.dp, AdminSubtleBorder, thumbShape),
        )

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = venue.name,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                AdminSuiteBadgePill(
                    text = strings.business.statusActive,
                    tone = AdminBadgeTone.APPROVED_SUCCESS,
                )
            }

            Text(
                text = metaLine,
                color = AdminMutedText,
                fontFamily = Poppins,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (summaryText.isNotBlank()) {
                Text(
                    text = summaryText,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (venue.hasPendingEdit || venue.isActiveWithRejectedEdit) {
                Spacer(Modifier.height(1.dp))
                AdminSuiteBadgePill(
                    text = if (venue.hasPendingEdit) {
                        strings.businessVenueUi.pendingEditBadge
                    } else {
                        strings.businessVenueUi.rejectedEditBadge
                    },
                    tone = if (venue.hasPendingEdit) {
                        AdminBadgeTone.PENDING_WARNING
                    } else {
                        AdminBadgeTone.REJECTED_DANGER
                    },
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        AdminSuiteChevron()
    }
}

/**
 * Layar **`Detail Atur Lokasi`** untuk venue yang sudah disetujui dan aktif:
 * - Hero foto venue dengan judul, kategori, dan ikon Edit oranye.
 * - Section `"Detail Lokasi"` dengan ikon Edit oranye & Hapus merah, tabel metadata lengkap.
 * - Mini-map MapLibre dark navy dengan pin oranye.
 * - Dialog konfirmasi Soft Delete yang memanggil [softDeleteAdminVenue] (Admin)
 *   atau [softDeleteBusinessVenue] (Akun Bisnis).
 */
@Composable
fun BusinessManagedVenueDetailScreen(
    venue: BusinessVenueItem,
    onBack: () -> Unit,
    onEditVenue: (BusinessVenueItem) -> Unit,
    onVenueDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val localizedCategory = localizedVenueCategoryLabel(venue.sportCategory, strings)
    val localizedHours = venue.operatingHours
        .takeIf { it.isNotBlank() }
        ?.let { localizedOperatingHoursLabel(it, strings) }
        ?: "-"
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var deleteError by rememberSaveable { mutableStateOf<String?>(null) }

    if (showDeleteDialog) {
        ConfirmSoftDeleteVenueDialog(
            venueName = venue.name,
            isDeleting = isDeleting,
            errorMessage = deleteError,
            onDismiss = {
                if (!isDeleting) {
                    showDeleteDialog = false
                    deleteError = null
                }
            },
            onConfirm = {
                if (isDeleting) return@ConfirmSoftDeleteVenueDialog
                deleteError = null
                if (isPreview) {
                    showDeleteDialog = false
                    onVenueDeleted()
                    return@ConfirmSoftDeleteVenueDialog
                }
                isDeleting = true
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val resolvedBusinessStrings = AppStringsProvider.get(resolvedLanguage).businessVenueUi
                val onDeleteSuccess = {
                    isDeleting = false
                    showDeleteDialog = false
                    Toast.makeText(
                        context,
                        resolvedBusinessStrings.formatToastVenueDeactivated(venue.name),
                        Toast.LENGTH_SHORT,
                    ).show()
                    onVenueDeleted()
                }
                val onDeleteError: (String) -> Unit = { message ->
                    isDeleting = false
                    deleteError = message
                }
                val onDeleteConflict: (String) -> Unit = { conflictMessage ->
                    isDeleting = false
                    showDeleteDialog = false
                    deleteError = null
                    Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                    onVenueDeleted()
                }
                if (isAdmin) {
                    softDeleteAdminVenue(
                        venue = venue,
                        onSuccess = onDeleteSuccess,
                        onError = onDeleteError,
                        language = resolvedLanguage,
                    )
                } else {
                    softDeleteBusinessVenue(
                        venue = venue,
                        onSuccess = onDeleteSuccess,
                        onError = onDeleteError,
                        onConflict = onDeleteConflict,
                        language = resolvedLanguage,
                    )
                }
            },
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = HomeNavy,
        topBar = {
            KuySubScreenTopBar(
                title = strings.businessVenueUi.venueDetailTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(14.dp))

            // Hero Foto Venue dengan overlay gradien, judul, kategori, & ikon edit oranye
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(0.8.dp, AdminSubtleBorder, RoundedCornerShape(16.dp)),
            ) {
                BusinessVenueThumbnail(
                    imageUrl = venue.imageUrl,
                    contentDescription = venue.name,
                    modifier = Modifier.fillMaxSize(),
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f),
                                    HomeNavy.copy(alpha = 0.92f),
                                ),
                            ),
                        ),
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        AdminSuiteBadgePill(
                            text = localizedCategory,
                            tone = AdminBadgeTone.PENDING_WARNING,
                        )
                        Text(
                            text = venue.name,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Surface(
                        onClick = { onEditVenue(venue) },
                        shape = CircleShape,
                        color = AdminDialogSurface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, AdminSubtleBorder),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = strings.businessVenueUi.editVenueContentDescription,
                                tint = HomeOrange,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            if (venue.hasPendingEdit || venue.isActiveWithRejectedEdit) {
                Spacer(Modifier.height(14.dp))
                val borderAccent = if (venue.hasPendingEdit) {
                    HomeOrange.copy(alpha = 0.44f)
                } else {
                    AdminDangerAccent.copy(alpha = 0.44f)
                }
                val titleColor = if (venue.hasPendingEdit) {
                    AdminWarningContent
                } else {
                    AdminDangerContent
                }
                val bannerTitle = if (venue.hasPendingEdit) {
                    strings.businessVenueUi.pendingEditBadge
                } else {
                    strings.businessVenueUi.rejectedEditBadge
                }
                val bannerBody = if (venue.hasPendingEdit) {
                    strings.businessVenueUi.pendingEditBannerBody
                } else {
                    venue.pendingEditRejectionReason.ifBlank {
                        strings.businessVenueUi.rejectedEditBannerFallback
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AdminSurfaceTonal,
                    border = BorderStroke(1.dp, borderAccent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = bannerTitle,
                            color = titleColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                        Text(
                            text = bannerBody,
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Section Detail Lokasi
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AdminSurfaceTonal,
                border = BorderStroke(0.8.dp, AdminSubtleBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = strings.businessVenueUi.venueDetailTitle,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = { onEditVenue(venue) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = strings.businessVenueUi.editVenueContentDescription,
                                    tint = HomeOrange,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    deleteError = null
                                    showDeleteDialog = true
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.business.deleteVenueAction,
                                    tint = AdminDangerAccent,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }

                    AdminSuiteSectionDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VenueDetailInfoRow(label = strings.businessVenueUi.detailLabelVenueName, value = venue.name)
                        VenueDetailInfoRow(label = strings.businessVenueUi.detailLabelCategory, value = localizedCategory)
                        VenueDetailInfoRow(
                            label = strings.business.fieldOperatingHoursLabel,
                            value = localizedHours,
                        )
                        VenueDetailInfoRow(
                            label = strings.businessVenueUi.detailLabelOwner,
                            value = venue.ownerName.ifBlank { strings.business.unclaimedVenueBadge },
                        )
                        if (venue.address.isNotBlank()) {
                            VenueDetailInfoRow(label = strings.businessVenueUi.detailLabelAddress, value = venue.address)
                        }
                        VenueDetailInfoRow(label = strings.businessVenueUi.detailLabelDescription, value = venue.description)
                        VenueDetailInfoRow(
                            label = strings.businessVenueUi.detailLabelCreatedAt,
                            value = formatIndonesianDate(venue.createdAtMillis, language = language),
                        )
                        VenueDetailInfoRow(
                            label = strings.businessVenueUi.detailLabelApprovedAt,
                            value = formatIndonesianDate(venue.approvedAtMillis, language = language),
                        )
                        VenueDetailInfoRow(
                            label = strings.businessVenueUi.detailLabelUpdatedAt,
                            value = formatIndonesianDate(venue.updatedAtMillis, language = language),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = HomeOrange,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = strings.businessVenueUi.mapLocationSectionTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                    )
                }
                Text(
                    text = formatBusinessCoordinate(venue.coordinate),
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                )
            }

            Spacer(Modifier.height(10.dp))

            BusinessVenueMiniMap(
                coordinate = venue.coordinate,
                height = 166.dp,
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun VenueDetailInfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = AdminMutedText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            modifier = Modifier.width(116.dp),
        )
        Text(
            text = ":",
            color = AdminMutedText.copy(alpha = 0.6f),
            fontFamily = Poppins,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = value,
            color = HomeText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ConfirmSoftDeleteVenueDialog(
    venueName: String,
    isDeleting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Dialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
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
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AdminDangerAccent.copy(alpha = 0.14f))
                            .border(1.dp, AdminDangerAccent.copy(alpha = 0.36f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = AdminDangerAccent,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = strings.business.confirmDeleteVenueTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = strings.businessVenueUi.formatConfirmDeleteVenueMessage(venueName),
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AdminSuiteFeedbackBanner(
                            message = errorMessage,
                            tone = AdminBadgeTone.REJECTED_DANGER,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isDeleting,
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
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = onConfirm,
                            enabled = !isDeleting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AdminDangerAccent,
                                contentColor = Color.White,
                                disabledContainerColor = AdminDangerAccent.copy(alpha = 0.55f),
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                        ) {
                            if (isDeleting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = strings.common.delete,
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
    }
}

@Composable
internal fun BusinessVenueThumbnail(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(AdminSurfaceTonal),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                error = {
                    BusinessThumbnailPlaceholder()
                },
            )
        } else {
            BusinessThumbnailPlaceholder()
        }
    }
}

@Composable
private fun BusinessThumbnailPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminSurfaceElevated),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Image,
            contentDescription = null,
            tint = AdminMutedText.copy(alpha = 0.65f),
            modifier = Modifier.size(26.dp),
        )
    }
}

@Preview(
    name = "Atur Lokasi - Business (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenuesScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
        )
    }
}

@Preview(
    name = "Manage Venues - Business (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenuesScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
        )
    }
}

@Preview(
    name = "Atur & Tambah Lokasi - Admin (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenuesAdminScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
            isAdmin = true,
            onAddVenueClick = {},
        )
    }
}

@Preview(
    name = "Manage & Add Venues - Admin (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenuesAdminScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
            isAdmin = true,
            onAddVenueClick = {},
        )
    }
}

@Preview(
    name = "Detail Atur Lokasi - ID",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenueDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessManagedVenueDetailScreen(
            venue = SampleBusinessVenues.first(),
            onBack = {},
            onEditVenue = {},
            onVenueDeleted = {},
        )
    }
}

@Preview(
    name = "Venue Details - EN",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessManagedVenueDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessManagedVenueDetailScreen(
            venue = SampleBusinessVenues.first(),
            onBack = {},
            onEditVenue = {},
            onVenueDeleted = {},
        )
    }
}
