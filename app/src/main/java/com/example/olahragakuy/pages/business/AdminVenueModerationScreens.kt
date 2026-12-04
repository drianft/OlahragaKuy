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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.olahragakuy.pages.venuefinder.ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH
import com.example.olahragakuy.pages.venuefinder.SampleVenueLocationRequests
import com.example.olahragakuy.pages.venuefinder.VenueLocationRequestUiModel
import com.example.olahragakuy.pages.venuefinder.approveVenueLocationRequest
import com.example.olahragakuy.pages.venuefinder.declineVenueLocationRequest
import com.example.olahragakuy.ui.components.KuyBackButton
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val ModerationCardStart = Color(0xFF1E3B5C)
private val ModerationCardEnd = Color(0xFF122740)
private val ModerationPendingAmber = Color(0xFFFBBF24)
private val ModerationEditBlue = Color(0xFF38BDF8)
private val ModerationBadgeRed = Color(0xFFEF4444)
private val ModerationRejectRed = Color(0xFFE53935)
private val ModerationDialogNavy = Color(0xFF162D48)

/**
 * Layar **`Permintaan Lokasi`** khusus Admin dengan 2 tab simetris:
 * 1. **`Lokasi & Edit`** — pengajuan lokasi baru & draft edit venue aktif.
 * 2. **`Klaim Lokasi`** — permintaan klaim kepemilikan venue dari akun bisnis.
 */
@Composable
fun AdminVenueModerationListScreen(
    pendingRequests: List<VenueLocationRequestUiModel>,
    onBack: () -> Unit,
    onSelectRequest: (VenueLocationRequestUiModel) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    pendingClaims: List<VenueClaimRequestItem> = emptyList(),
    isClaimsLoading: Boolean = false,
    claimsErrorMessage: String? = null,
    onRetryClaims: () -> Unit = {},
    onSelectClaim: (VenueClaimRequestItem) -> Unit = {},
    initialSelectedTab: Int = 0,
) {
    val totalPendingCount = remember(pendingRequests.size, pendingClaims.size) {
        pendingRequests.size + pendingClaims.size
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(initialSelectedTab.coerceIn(0, 1)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        KuyBackButton(onClick = onBack)

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Permintaan Lokasi",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            )

            if (totalPendingCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = ModerationBadgeRed,
                ) {
                    Text(
                        text = if (totalPendingCount > 99) "99+" else totalPendingCount.toString(),
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                    )
                }
            }
        }

        Text(
            text = if (totalPendingCount == 0) {
                "Tinjau pengajuan lokasi dan klaim kepemilikan dari akun bisnis sebelum tampil di peta."
            } else {
                "$totalPendingCount permintaan menunggu persetujuan Admin"
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        Spacer(Modifier.height(14.dp))

        AdminModerationTwoTabBar(
            selectedTab = selectedTab,
            locationRequestCount = pendingRequests.size,
            claimRequestCount = pendingClaims.size,
            onSelectTab = { selectedTab = it },
        )

        Spacer(Modifier.height(16.dp))

        if (selectedTab == 0) {
            when {
                isLoading && pendingRequests.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }

                !errorMessage.isNullOrBlank() && pendingRequests.isEmpty() -> {
                    ModerationErrorState(
                        message = errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }

                pendingRequests.isEmpty() -> {
                    ModerationEmptyState(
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
                            items = pendingRequests,
                            key = { it.id },
                        ) { request ->
                            AdminVenueModerationCard(
                                request = request,
                                onClick = { onSelectRequest(request) },
                            )
                        }
                    }
                }
            }
        } else {
            AdminVenueClaimsTabContent(
                pendingClaims = pendingClaims,
                onSelectClaim = onSelectClaim,
                isLoading = isClaimsLoading,
                errorMessage = claimsErrorMessage,
                onRetry = onRetryClaims,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun AdminModerationTwoTabBar(
    selectedTab: Int,
    locationRequestCount: Int,
    claimRequestCount: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = KuyNavy,
        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AdminModerationTabPill(
                title = "Lokasi & Edit",
                count = locationRequestCount,
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f),
            )
            AdminModerationTabPill(
                title = "Klaim Lokasi",
                count = claimRequestCount,
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AdminModerationTabPill(
    title: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) HomeOrange else Color.Transparent,
        modifier = modifier.height(42.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                color = if (selected) Color.White else HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (count > 0) {
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = if (selected) {
                        Color.White.copy(alpha = 0.24f)
                    } else {
                        ModerationBadgeRed.copy(alpha = 0.85f)
                    },
                ) {
                    Text(
                        text = if (count > 99) "99+" else count.toString(),
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminVenueModerationCard(
    request: VenueLocationRequestUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(ModerationCardStart, ModerationCardEnd),
                ),
            )
            .border(1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BusinessVenueThumbnail(
                imageUrl = request.imageUrl,
                contentDescription = request.name,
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
                        text = request.name,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    val badgeLabel = if (request.isEditRequest) "Pengajuan Edit" else "Menunggu ACC"
                    val badgeColor = if (request.isEditRequest) ModerationEditBlue else ModerationPendingAmber
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.72f)),
                    ) {
                        Text(
                            text = badgeLabel,
                            color = badgeColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }

                if (request.isEditRequest &&
                    request.originalVenueName.isNotBlank() &&
                    !request.originalVenueName.equals(request.name, ignoreCase = true)
                ) {
                    Text(
                        text = "Sebelumnya: ${request.originalVenueName}",
                        color = ModerationEditBlue.copy(alpha = 0.9f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = request.sportCategory,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = HomeText.copy(alpha = 0.65f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = request.requestedByName.ifBlank { "Akun Bisnis" },
                            color = HomeText.copy(alpha = 0.82f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (request.operatingHours.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = HomeOrange,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = request.operatingHours,
                                color = HomeText.copy(alpha = 0.82f),
                                fontFamily = Poppins,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Text(
                    text = request.shortDescription.ifBlank { request.description },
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
}

/**
 * Layar **`Tinjau Permintaan`** untuk Admin meninjau detail lengkap pengajuan lokasi,
 * melihat pratinjau [BusinessVenueMiniMap], lalu memilih **`Setujui (ACC)`** atau **`Tolak`**
 * (disertai dialog alasan penolakan wajib diisi).
 */
@Composable
fun AdminVenueModerationDetailScreen(
    request: VenueLocationRequestUiModel,
    onBack: () -> Unit,
    onModerationCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    var isApproving by rememberSaveable { mutableStateOf(false) }
    var isDeclining by rememberSaveable { mutableStateOf(false) }
    var showRejectDialog by rememberSaveable { mutableStateOf(false) }
    var actionError by rememberSaveable { mutableStateOf<String?>(null) }
    var rejectDialogError by rememberSaveable { mutableStateOf<String?>(null) }

    val isProcessing = isApproving || isDeclining

    if (showRejectDialog) {
        AdminRejectVenueDialog(
            venueName = request.name,
            isEditRequest = request.isEditRequest,
            isSubmitting = isDeclining,
            serverError = rejectDialogError,
            onDismiss = {
                if (!isDeclining) {
                    showRejectDialog = false
                    rejectDialogError = null
                }
            },
            onConfirmReject = { reason ->
                if (isDeclining) return@AdminRejectVenueDialog
                rejectDialogError = null
                if (isPreview) {
                    showRejectDialog = false
                    onModerationCompleted()
                    return@AdminRejectVenueDialog
                }
                isDeclining = true
                declineVenueLocationRequest(
                    request = request,
                    reason = reason,
                    onSuccess = {
                        isDeclining = false
                        showRejectDialog = false
                        Toast.makeText(
                            context,
                            if (request.isEditRequest) {
                                "Pengajuan edit \"${request.name}\" telah ditolak"
                            } else {
                                "Pengajuan \"${request.name}\" telah ditolak"
                            },
                            Toast.LENGTH_SHORT,
                        ).show()
                        onModerationCompleted()
                    },
                    onError = { message ->
                        isDeclining = false
                        rejectDialogError = message
                    },
                    onConflict = { conflictMessage ->
                        isDeclining = false
                        showRejectDialog = false
                        rejectDialogError = null
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                        onModerationCompleted()
                    },
                )
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        KuyBackButton(onClick = { if (!isProcessing) onBack() })

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (request.isEditRequest) "Tinjau Pengajuan Edit" else "Tinjau Permintaan",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )
        Text(
            text = if (request.isEditRequest) {
                "Periksa usulan perubahan data sebelum memperbarui lokasi aktif di peta umum."
            } else {
                "Periksa kelengkapan informasi lokasi sebelum menayangkan di peta umum."
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        if (request.isEditRequest) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ModerationEditBlue.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ModerationEditBlue.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ModerationEditBlue,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Usulan Perubahan Venue Aktif",
                            color = ModerationEditBlue,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                        )
                        val renameInfo = if (request.originalVenueName.isNotBlank() &&
                            !request.originalVenueName.equals(request.name, ignoreCase = true)
                        ) {
                            "Nama lokasi sebelumnya: \"${request.originalVenueName}\". "
                        } else {
                            ""
                        }
                        Text(
                            text = "${renameInfo}Menyetujui akan langsung memperbarui data lokasi aktif. Menolak hanya membatalkan usulan edit ini dan lokasi asli tetap aktif di peta.",
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Hero Foto Venue
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, HomeBlue, RoundedCornerShape(16.dp)),
        ) {
            BusinessVenueThumbnail(
                imageUrl = request.imageUrl,
                contentDescription = request.name,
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

            val heroBadgeColor = if (request.isEditRequest) ModerationEditBlue else ModerationPendingAmber
            val heroBadgeText = if (request.isEditRequest) "Pengajuan Edit" else "Menunggu ACC"
            Surface(
                shape = RoundedCornerShape(50),
                color = HomeNavy.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, heroBadgeColor.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                Text(
                    text = heroBadgeText,
                    color = heroBadgeColor,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HomeOrange.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, HomeOrange),
                ) {
                    Text(
                        text = request.sportCategory,
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = request.name,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Tabel Detail Lengkap
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ModerationCardEnd,
            border = BorderStroke(1.dp, HomeBlue),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = if (request.isEditRequest) "Detail Usulan Perubahan" else "Detail Pengajuan",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.5.sp,
                )

                HorizontalDivider(
                    color = HomeBlue.copy(alpha = 0.75f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 10.dp),
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (request.isEditRequest &&
                        request.originalVenueName.isNotBlank() &&
                        !request.originalVenueName.equals(request.name, ignoreCase = true)
                    ) {
                        ModerationDetailInfoRow(label = "Nama sebelumnya", value = request.originalVenueName)
                    }
                    ModerationDetailInfoRow(label = "Nama lokasi", value = request.name)
                    ModerationDetailInfoRow(label = "Kategori", value = request.sportCategory)
                    ModerationDetailInfoRow(
                        label = "Jam Operasional",
                        value = request.operatingHours.ifBlank { "-" },
                    )
                    ModerationDetailInfoRow(
                        label = "Diajukan oleh",
                        value = request.requestedByName.ifBlank { "Akun Bisnis" },
                    )
                    ModerationDetailInfoRow(
                        label = "Alamat",
                        value = request.address.ifBlank { "-" },
                    )
                    ModerationDetailInfoRow(
                        label = "Deskripsi",
                        value = request.description.ifBlank { request.shortDescription.ifBlank { "-" } },
                    )
                    ModerationDetailInfoRow(
                        label = "Diajukan pada",
                        value = formatIndonesianDateTime(request.createdAtMillis),
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Pratinjau Peta Mini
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
                    text = "Titik Lokasi di Peta",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                )
            }
            Text(
                text = formatBusinessCoordinate(request.coordinate),
                color = KuyOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
            )
        }

        Spacer(Modifier.height(10.dp))

        BusinessVenueMiniMap(
            coordinate = request.coordinate,
            height = 172.dp,
        )

        if (!actionError.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KuyError.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, KuyError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = actionError.orEmpty(),
                    color = KuyError,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Tombol 1: Setujui (ACC)
        Button(
            onClick = {
                if (isProcessing) return@Button
                actionError = null
                if (isPreview) {
                    onModerationCompleted()
                    return@Button
                }
                isApproving = true
                approveVenueLocationRequest(
                    request = request,
                    onSuccess = {
                        isApproving = false
                        Toast.makeText(
                            context,
                            if (request.isEditRequest) {
                                "Perubahan lokasi \"${request.name}\" disetujui dan diperbarui di peta"
                            } else {
                                "Lokasi \"${request.name}\" disetujui dan tampil aktif di peta"
                            },
                            Toast.LENGTH_SHORT,
                        ).show()
                        onModerationCompleted()
                    },
                    onError = { message ->
                        isApproving = false
                        actionError = message
                    },
                    onConflict = { conflictMessage ->
                        isApproving = false
                        actionError = null
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                        onModerationCompleted()
                    },
                )
            },
            enabled = !isProcessing,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                disabledContentColor = Color.White.copy(alpha = 0.7f),
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            if (isApproving) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Menyetujui...",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Setujui (ACC)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Tombol 2: Tolak
        OutlinedButton(
            onClick = {
                if (!isProcessing) {
                    actionError = null
                    rejectDialogError = null
                    showRejectDialog = true
                }
            },
            enabled = !isProcessing,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.4.dp, ModerationRejectRed.copy(alpha = 0.85f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = ModerationRejectRed,
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Cancel,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Tolak",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun AdminRejectVenueDialog(
    venueName: String,
    isEditRequest: Boolean,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onConfirmReject: (String) -> Unit,
) {
    var reason by rememberSaveable { mutableStateOf("") }
    var showEmptyReasonError by rememberSaveable { mutableStateOf(false) }
    val trimmedReason = reason.trim()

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
                shape = RoundedCornerShape(24.dp),
                color = ModerationDialogNavy,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = if (isEditRequest) "Tolak Pengajuan Edit" else "Tolak Permintaan Lokasi",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (isEditRequest) {
                            "Menolak hanya membatalkan usulan edit ini sementara lokasi asli tetap aktif di peta. Berikan alasan penolakan untuk \"$venueName\"."
                        } else {
                            "Berikan alasan penolakan untuk \"$venueName\" agar pemilik bisnis dapat memperbaikinya."
                        },
                        color = HomeText.copy(alpha = 0.84f),
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { next ->
                            if (next.length <= ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH) {
                                reason = next
                                if (next.isNotBlank()) showEmptyReasonError = false
                            }
                        },
                        enabled = !isSubmitting,
                        minLines = 3,
                        maxLines = 5,
                        isError = showEmptyReasonError,
                        placeholder = {
                            Text(
                                text = "Contoh: Foto lokasi kurang jelas atau titik peta belum sesuai...",
                                color = KuyText.copy(alpha = 0.45f),
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                            )
                        },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (showEmptyReasonError) "Alasan penolakan wajib diisi." else "",
                                    color = KuyError,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${trimmedReason.length}/$ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH",
                                    color = KuyText.copy(alpha = 0.6f),
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                )
                            }
                        },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.5.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = HomeBlue,
                            errorBorderColor = KuyError,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.72f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            errorContainerColor = KuyNavy.copy(alpha = 0.65f),
                            cursorColor = HomeOrange,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!serverError.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = serverError,
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.4.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text(
                                text = "Batal",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                            )
                        }

                        Button(
                            onClick = {
                                if (trimmedReason.isEmpty()) {
                                    showEmptyReasonError = true
                                } else {
                                    onConfirmReject(trimmedReason)
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ModerationRejectRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = "Kirim Tolak",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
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
private fun ModerationDetailInfoRow(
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
private fun ModerationEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(HomeBlue.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Semua Permintaan Sudah Ditinjau",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Belum ada permintaan lokasi yang menunggu persetujuan.",
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ModerationErrorState(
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

@Preview(name = "Permintaan Lokasi - Tab Lokasi & Edit", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueModerationListScreenPreview() {
    val sampleWithEdit = listOf(
        SampleVenueLocationRequests.first().copy(
            name = "BolaKuy Arena Premium",
            isEditRequest = true,
            originalVenueName = "BolaKuy",
        ),
    ) + SampleVenueLocationRequests.drop(1)
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme {
        AdminVenueModerationListScreen(
            pendingRequests = sampleWithEdit,
            pendingClaims = samplePendingClaims,
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(name = "Permintaan Lokasi - Tab Klaim Lokasi", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueModerationListClaimsTabPreview() {
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme {
        AdminVenueModerationListScreen(
            pendingRequests = SampleVenueLocationRequests,
            pendingClaims = samplePendingClaims,
            initialSelectedTab = 1,
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(name = "Permintaan Lokasi - Kosong", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueModerationListEmptyPreview() {
    OlahragaKuyTheme {
        AdminVenueModerationListScreen(
            pendingRequests = emptyList(),
            pendingClaims = emptyList(),
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(name = "Tinjau Permintaan - Detail", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueModerationDetailScreenPreview() {
    OlahragaKuyTheme {
        AdminVenueModerationDetailScreen(
            request = SampleVenueLocationRequests.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(name = "Tinjau Pengajuan Edit - Detail", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueModerationEditDetailPreview() {
    OlahragaKuyTheme {
        AdminVenueModerationDetailScreen(
            request = SampleVenueLocationRequests.first().copy(
                name = "BolaKuy Arena Premium",
                isEditRequest = true,
                originalVenueName = "BolaKuy",
            ),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}
