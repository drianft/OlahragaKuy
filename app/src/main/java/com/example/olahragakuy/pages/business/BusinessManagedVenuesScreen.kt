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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.pages.venuefinder.softDeleteAdminVenue
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val ManagedCardStart = Color(0xFF1E3B5C)
private val ManagedCardEnd = Color(0xFF122740)
private val ActiveBadgeGreen = Color(0xFF4ADE80)
private val PendingEditBadgeAmber = Color(0xFFFBBF24)
private val RejectedEditBadgeRed = Color(0xFFF87171)
private val DeleteActionRed = Color(0xFFE53935)
private val DeleteDialogBg = Color(0xFF162D48)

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
    val activeVenues = remember(venues) { filterApprovedActiveVenues(venues) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = if (isAdmin) "Atur & Tambah Lokasi" else "Atur Lokasi",
            onBackClick = onBack,
            containerColor = HomeNavy,
            showDivider = true,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = when {
                activeVenues.isEmpty() && isAdmin ->
                    "Tambahkan lokasi olahraga baru agar langsung tampil aktif di peta."
                activeVenues.isEmpty() ->
                    "Lokasi yang disetujui Admin dan tampil di peta akan muncul di sini."
                else ->
                    "${activeVenues.size} lokasi aktif tampil di peta OlahragaKuy"
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        if (isAdmin && onAddVenueClick != null) {
            Spacer(Modifier.height(16.dp))
            AddLocationBannerButton(onClick = onAddVenueClick)
        }

        Spacer(Modifier.height(18.dp))

        when {
            isLoading && activeVenues.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HomeOrange)
                }
            }

            !errorMessage.isNullOrBlank() && activeVenues.isEmpty() -> {
                ManagedVenuesErrorState(
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            activeVenues.isEmpty() -> {
                ManagedVenuesEmptyState(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(
                        items = activeVenues,
                        key = { it.id },
                    ) { venue ->
                        ManagedVenueListCard(
                            venue = venue,
                            showOwnerInfo = isAdmin,
                            onClick = { onSelectVenue(venue) },
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun ManagedVenueListCard(
    venue: BusinessVenueItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showOwnerInfo: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(ManagedCardStart, ManagedCardEnd),
                ),
            )
            .border(1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BusinessVenueThumbnail(
            imageUrl = venue.imageUrl,
            contentDescription = venue.name,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(14.dp)),
        )

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = venue.name,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ActiveBadgeGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ActiveBadgeGreen.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = "Aktif",
                        color = ActiveBadgeGreen,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                    )
                }
            }

            Text(
                text = venue.sportCategory,
                color = HomeOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (venue.hasPendingEdit || venue.isActiveWithRejectedEdit) {
                val badgeText = if (venue.hasPendingEdit) "Ada pengajuan edit" else "Edit ditolak"
                val badgeColor = if (venue.hasPendingEdit) PendingEditBadgeAmber else RejectedEditBadgeRed
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.7f)),
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            val metaParts = buildList {
                if (venue.operatingHours.isNotBlank()) add(venue.operatingHours)
                if (showOwnerInfo) add(venue.ownerName.ifBlank { "Belum diklaim" })
            }
            if (metaParts.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (venue.operatingHours.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = HomeOrange,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = metaParts.joinToString(" • "),
                        color = HomeText.copy(alpha = 0.82f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = venue.shortDescription.ifBlank { venue.description },
                color = KuyText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
                val onDeleteSuccess = {
                    isDeleting = false
                    showDeleteDialog = false
                    Toast.makeText(
                        context,
                        "Lokasi \"${venue.name}\" berhasil dinonaktifkan dari peta",
                        Toast.LENGTH_SHORT,
                    ).show()
                    onVenueDeleted()
                }
                val onDeleteError: (String) -> Unit = { message ->
                    isDeleting = false
                    deleteError = message
                }
                if (isAdmin) {
                    softDeleteAdminVenue(
                        venue = venue,
                        onSuccess = onDeleteSuccess,
                        onError = onDeleteError,
                    )
                } else {
                    softDeleteBusinessVenue(
                        venue = venue,
                        onSuccess = onDeleteSuccess,
                        onError = onDeleteError,
                    )
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = "Detail Lokasi",
            onBackClick = onBack,
            containerColor = HomeNavy,
            showDivider = true,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            // Hero Foto Venue dengan overlay gradien, judul, kategori, & ikon edit oranye
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, HomeBlue, RoundedCornerShape(16.dp)),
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HomeOrange.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, HomeOrange),
                    ) {
                        Text(
                            text = venue.sportCategory,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = venue.name,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    onClick = { onEditVenue(venue) },
                    shape = CircleShape,
                    color = HomeNavy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, HomeOrange),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit lokasi",
                            tint = HomeOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        if (venue.hasPendingEdit || venue.isActiveWithRejectedEdit) {
            Spacer(Modifier.height(14.dp))
            val accentColor = if (venue.hasPendingEdit) PendingEditBadgeAmber else RejectedEditBadgeRed
            val bannerTitle = if (venue.hasPendingEdit) "Ada pengajuan edit" else "Edit ditolak"
            val bannerBody = if (venue.hasPendingEdit) {
                "Perubahan lokasi sedang menunggu ACC Admin. Lokasi asli tetap aktif di peta."
            } else {
                venue.pendingEditRejectionReason.ifBlank {
                    "Pengajuan edit sebelumnya ditolak Admin. Lokasi asli tetap aktif di peta."
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = bannerTitle,
                        color = accentColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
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

        Spacer(Modifier.height(20.dp))

        // Section Detail Lokasi
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ManagedCardEnd,
            border = BorderStroke(1.dp, HomeBlue),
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
                        text = "Detail Lokasi",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { onEditVenue(venue) },
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Detail Lokasi",
                                tint = HomeOrange,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                deleteError = null
                                showDeleteDialog = true
                            },
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus Lokasi",
                                tint = DeleteActionRed,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = HomeBlue.copy(alpha = 0.75f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 10.dp),
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VenueDetailInfoRow(label = "Nama lokasi", value = venue.name)
                    VenueDetailInfoRow(label = "Kategori", value = venue.sportCategory)
                    VenueDetailInfoRow(
                        label = "Jam Operasional",
                        value = venue.operatingHours.ifBlank { "-" },
                    )
                    VenueDetailInfoRow(
                        label = "Pemilik",
                        value = venue.ownerName.ifBlank { "Belum diklaim" },
                    )
                    if (venue.address.isNotBlank()) {
                        VenueDetailInfoRow(label = "Alamat", value = venue.address)
                    }
                    VenueDetailInfoRow(label = "Deskripsi", value = venue.description)
                    VenueDetailInfoRow(
                        label = "Dibuat pada",
                        value = formatIndonesianDate(venue.createdAtMillis),
                    )
                    VenueDetailInfoRow(
                        label = "Disetujui pada",
                        value = formatIndonesianDate(venue.approvedAtMillis),
                    )
                    VenueDetailInfoRow(
                        label = "Update terakhir",
                        value = formatIndonesianDate(venue.updatedAtMillis),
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
                    text = "Lokasi di Peta",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                )
            }
            Text(
                text = formatBusinessCoordinate(venue.coordinate),
                color = KuyOrange,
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
            color = HomeText.copy(alpha = 0.68f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            modifier = Modifier.width(116.dp),
        )
        Text(
            text = ":",
            color = HomeText.copy(alpha = 0.55f),
            fontFamily = Poppins,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = value,
            color = Color.White,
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = DeleteDialogBg,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DeleteActionRed.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = DeleteActionRed,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "Hapus Lokasi?",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Lokasi \"$venueName\" akan dinonaktifkan dan dihapus dari peta umum. Aktivitas ini akan tercatat di History Pengajuan Anda.",
                        color = HomeText.copy(alpha = 0.86f),
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = errorMessage,
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isDeleting,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text(
                                text = "Batal",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }

                        Button(
                            onClick = onConfirm,
                            enabled = !isDeleting,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeleteActionRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (isDeleting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = "Hapus",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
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
        modifier = modifier.background(HomeBlue.copy(alpha = 0.55f)),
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
            .background(HomeBlue.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Image,
            contentDescription = null,
            tint = HomeText.copy(alpha = 0.5f),
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
private fun ManagedVenuesEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(HomeBlue.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Belum Ada Lokasi Aktif",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Lokasi olahraga yang Anda ajukan dan sudah disetujui oleh Admin akan tampil di halaman ini.",
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ManagedVenuesErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = KuyError,
            fontFamily = Poppins,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HomeOrange),
        ) {
            Text(
                text = "Coba Lagi",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

@Preview(name = "Atur Lokasi - Business", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessManagedVenuesScreenPreview() {
    OlahragaKuyTheme {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
        )
    }
}

@Preview(name = "Atur & Tambah Lokasi - Admin", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessManagedVenuesAdminScreenPreview() {
    OlahragaKuyTheme {
        BusinessManagedVenuesScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onSelectVenue = {},
            isAdmin = true,
            onAddVenueClick = {},
        )
    }
}

@Preview(name = "Detail Atur Lokasi", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessManagedVenueDetailScreenPreview() {
    OlahragaKuyTheme {
        BusinessManagedVenueDetailScreen(
            venue = SampleBusinessVenues.first(),
            onBack = {},
            onEditVenue = {},
            onVenueDeleted = {},
        )
    }
}
