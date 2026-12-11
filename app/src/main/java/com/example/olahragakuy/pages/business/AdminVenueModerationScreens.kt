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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.example.olahragakuy.pages.venuefinder.localizedOperatingHoursLabel
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminDialogSurface
import com.example.olahragakuy.ui.components.AdminInfoAccent
import com.example.olahragakuy.ui.components.AdminInfoContent
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteChevron
import com.example.olahragakuy.ui.components.AdminSuiteEmptyState
import com.example.olahragakuy.ui.components.AdminSuiteErrorState
import com.example.olahragakuy.ui.components.AdminSuiteFeedbackBanner
import com.example.olahragakuy.ui.components.AdminSuiteLoadingState
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSuiteTabItem
import com.example.olahragakuy.ui.components.AdminSuiteUnderlineTabs
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.businessVenueUi
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

/**
 * Layar **`Permintaan Lokasi`** khusus Admin dengan 2 tab underline ala X:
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
    val strings = LocalAppStrings.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration
    val totalPendingCount = remember(pendingRequests.size, pendingClaims.size) {
        pendingRequests.size + pendingClaims.size
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(initialSelectedTab.coerceIn(0, 1)) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = HomeNavy,
        topBar = {
            KuySubScreenTopBar(
                title = businessStrings.hubAdminRequestsTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = false,
                actions = {
                    if (totalPendingCount > 0) {
                        AdminSuiteBadgePill(
                            text = if (totalPendingCount > 99) "99+" else totalPendingCount.toString(),
                            tone = AdminBadgeTone.REJECTED_DANGER,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(innerPadding),
        ) {
            AdminSuiteUnderlineTabs(
                tabs = listOf(
                    AdminSuiteTabItem(
                        label = businessStrings.tabVenuesAndEdits,
                        badgeCount = pendingRequests.size,
                    ),
                    AdminSuiteTabItem(
                        label = businessStrings.tabVenueClaims,
                        badgeCount = pendingClaims.size,
                    ),
                ),
                selectedIndex = selectedTab,
                onSelectTab = { selectedTab = it },
            )

            if (selectedTab == 0) {
                when {
                    isLoading && pendingRequests.isEmpty() -> {
                        AdminSuiteLoadingState(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }

                    !errorMessage.isNullOrBlank() && pendingRequests.isEmpty() -> {
                        AdminSuiteErrorState(
                            title = strings.common.genericError,
                            message = errorMessage,
                            retryLabel = strings.common.retry,
                            onRetry = onRetry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }

                    pendingRequests.isEmpty() -> {
                        AdminSuiteEmptyState(
                            icon = Icons.AutoMirrored.Rounded.FactCheck,
                            title = moderationStrings.adminModerationEmptyTitle,
                            body = moderationStrings.adminModerationEmptyBody,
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
                            contentPadding = PaddingValues(bottom = 24.dp),
                        ) {
                            items(
                                items = pendingRequests,
                                key = { it.id },
                            ) { request ->
                                AdminVenueModerationRow(
                                    request = request,
                                    onClick = { onSelectRequest(request) },
                                )
                                AdminSuiteSectionDivider()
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
}

@Composable
private fun AdminVenueModerationRow(
    request: VenueLocationRequestUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration
    val badgeLabel = if (request.isEditRequest) {
        businessStrings.editRequestBadge
    } else {
        businessStrings.statusPending
    }
    val badgeTone = if (request.isEditRequest) {
        AdminBadgeTone.NEUTRAL_INFO
    } else {
        AdminBadgeTone.PENDING_WARNING
    }
    val metaLine = remember(request.requestedByName, request.operatingHours, strings) {
        buildList {
            add(request.requestedByName.ifBlank { businessStrings.businessAccountBadge })
            if (request.operatingHours.isNotBlank()) {
                add(localizedOperatingHoursLabel(request.operatingHours, strings))
            }
        }.joinToString(" • ")
    }
    val secondaryLine = remember(
        request.isEditRequest,
        request.originalVenueName,
        request.name,
        request.shortDescription,
        request.description,
        moderationStrings,
    ) {
        if (request.isEditRequest &&
            request.originalVenueName.isNotBlank() &&
            !request.originalVenueName.equals(request.name, ignoreCase = true)
        ) {
            moderationStrings.formatAdminPreviousNamePrefix(request.originalVenueName)
        } else {
            request.shortDescription.ifBlank { request.description }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val thumbShape = RoundedCornerShape(12.dp)
        BusinessVenueThumbnail(
            imageUrl = request.imageUrl,
            contentDescription = request.name,
            modifier = Modifier
                .size(60.dp)
                .clip(thumbShape)
                .border(0.8.dp, AdminSubtleBorder, thumbShape),
        )

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Baris 1: Lebar penuh untuk nama venue agar tidak terpotong oleh badge status
            Text(
                text = request.name,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Baris 2: Badge status tonal + kategori olahraga beraksen HomeOrange
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdminSuiteBadgePill(
                    text = badgeLabel,
                    tone = badgeTone,
                )
                Text(
                    text = localizedVenueCategoryLabel(request.sportCategory, strings),
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            // Baris 3: Metadata ringkas pemohon & jam operasional
            if (metaLine.isNotBlank()) {
                Text(
                    text = metaLine,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (secondaryLine.isNotBlank()) {
                Text(
                    text = secondaryLine,
                    color = AdminMutedText.copy(alpha = 0.85f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        AdminSuiteChevron()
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
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val businessStrings = strings.business
    val venueUiStrings = strings.businessVenueUi
    val moderationStrings = strings.businessClaimModeration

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
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val toastStrings = AppStringsProvider.get(resolvedLanguage).businessClaimModeration
                declineVenueLocationRequest(
                    request = request,
                    reason = reason,
                    onSuccess = {
                        isDeclining = false
                        showRejectDialog = false
                        Toast.makeText(
                            context,
                            if (request.isEditRequest) {
                                toastStrings.formatToastAdminEditRejected(request.name)
                            } else {
                                toastStrings.formatToastAdminVenueRejected(request.name)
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
                    language = resolvedLanguage,
                )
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
                title = if (request.isEditRequest) {
                    moderationStrings.adminReviewEditTitle
                } else {
                    moderationStrings.adminReviewVenueTitle
                },
                onBackClick = { if (!isProcessing) onBack() },
                backEnabled = !isProcessing,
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
            if (request.isEditRequest) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AdminSurfaceTonal,
                    border = BorderStroke(1.dp, AdminInfoAccent.copy(alpha = 0.44f)),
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
                            tint = AdminInfoContent,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = moderationStrings.adminActiveEditBannerTitle,
                                color = AdminInfoContent,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                            )
                            val renameInfo = if (request.originalVenueName.isNotBlank() &&
                                !request.originalVenueName.equals(request.name, ignoreCase = true)
                            ) {
                                moderationStrings.formatAdminActiveEditRenamePrefix(request.originalVenueName)
                            } else {
                                ""
                            }
                            Text(
                                text = "$renameInfo${moderationStrings.adminActiveEditBannerBody}",
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Hero Foto Venue
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(0.8.dp, AdminSubtleBorder, RoundedCornerShape(16.dp)),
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

                val heroBadgeTone = if (request.isEditRequest) {
                    AdminBadgeTone.NEUTRAL_INFO
                } else {
                    AdminBadgeTone.PENDING_WARNING
                }
                val heroBadgeText = if (request.isEditRequest) {
                    businessStrings.editRequestBadge
                } else {
                    businessStrings.statusPending
                }
                AdminSuiteBadgePill(
                    text = heroBadgeText,
                    tone = heroBadgeTone,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    AdminSuiteBadgePill(
                        text = localizedVenueCategoryLabel(request.sportCategory, strings),
                        tone = AdminBadgeTone.PENDING_WARNING,
                    )
                    Text(
                        text = request.name,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tabel Detail Lengkap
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
                    Text(
                        text = if (request.isEditRequest) {
                            moderationStrings.adminDetailEditHeader
                        } else {
                            moderationStrings.adminDetailVenueHeader
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp,
                    )

                    AdminSuiteSectionDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (request.isEditRequest &&
                            request.originalVenueName.isNotBlank() &&
                            !request.originalVenueName.equals(request.name, ignoreCase = true)
                        ) {
                            ModerationDetailInfoRow(
                                label = moderationStrings.adminDetailPreviousNameLabel,
                                value = request.originalVenueName,
                            )
                        }
                        ModerationDetailInfoRow(
                            label = venueUiStrings.detailLabelVenueName,
                            value = request.name,
                        )
                        ModerationDetailInfoRow(
                            label = venueUiStrings.detailLabelCategory,
                            value = localizedVenueCategoryLabel(request.sportCategory, strings),
                        )
                        ModerationDetailInfoRow(
                            label = businessStrings.fieldOperatingHoursLabel,
                            value = if (request.operatingHours.isBlank()) {
                                "-"
                            } else {
                                localizedOperatingHoursLabel(request.operatingHours, strings)
                            },
                        )
                        ModerationDetailInfoRow(
                            label = moderationStrings.adminDetailSubmittedByLabel,
                            value = request.requestedByName.ifBlank { businessStrings.businessAccountBadge },
                        )
                        ModerationDetailInfoRow(
                            label = venueUiStrings.detailLabelAddress,
                            value = request.address.ifBlank { "-" },
                        )
                        ModerationDetailInfoRow(
                            label = venueUiStrings.detailLabelDescription,
                            value = request.description.ifBlank { request.shortDescription.ifBlank { "-" } },
                        )
                        ModerationDetailInfoRow(
                            label = venueUiStrings.detailLabelSubmittedAt,
                            value = formatIndonesianDateTime(request.createdAtMillis, language = language),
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
                        text = businessStrings.fieldMapLocationLabel,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                    )
                }
                Text(
                    text = formatBusinessCoordinate(request.coordinate),
                    color = HomeOrange,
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
                AdminSuiteFeedbackBanner(
                    message = actionError.orEmpty(),
                    tone = AdminBadgeTone.REJECTED_DANGER,
                    modifier = Modifier.fillMaxWidth(),
                )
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
                    val resolvedLanguage = AppLanguageHolder.resolve(context)
                    val toastStrings = AppStringsProvider.get(resolvedLanguage).businessClaimModeration
                    approveVenueLocationRequest(
                        request = request,
                        onSuccess = {
                            isApproving = false
                            Toast.makeText(
                                context,
                                if (request.isEditRequest) {
                                    toastStrings.formatToastAdminEditApproved(request.name)
                                } else {
                                    toastStrings.formatToastAdminVenueApproved(request.name)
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
                        language = resolvedLanguage,
                    )
                },
                enabled = !isProcessing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                    disabledContainerColor = HomeOrange.copy(alpha = 0.45f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f),
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                if (isApproving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = moderationStrings.adminApprovingLabel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = businessStrings.approveActionButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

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
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = AdminDangerAccent.copy(alpha = 0.10f),
                    contentColor = AdminDangerContent,
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = businessStrings.rejectActionButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }

            Spacer(Modifier.height(28.dp))
        }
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
    val strings = LocalAppStrings.current
    val moderationStrings = strings.businessClaimModeration
    var reason by rememberSaveable { mutableStateOf("") }
    var showEmptyReasonError by rememberSaveable { mutableStateOf(false) }
    val trimmedReason = reason.trim()

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(min = 280.dp, max = 380.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Text(
                        text = if (isEditRequest) {
                            moderationStrings.adminRejectEditDialogTitle
                        } else {
                            moderationStrings.adminRejectVenueDialogTitle
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (isEditRequest) {
                            moderationStrings.formatAdminRejectEditDialogMessage(venueName)
                        } else {
                            moderationStrings.formatAdminRejectVenueDialogMessage(venueName)
                        },
                        color = AdminMutedText,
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
                                text = moderationStrings.adminRejectVenuePlaceholder,
                                color = AdminMutedText.copy(alpha = 0.7f),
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
                                    text = if (showEmptyReasonError) {
                                        strings.business.errRejectionReasonRequired
                                    } else {
                                        ""
                                    },
                                    color = AdminDangerContent,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${trimmedReason.length}/$ADMIN_VENUE_REJECTION_REASON_MAX_LENGTH",
                                    color = AdminMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                )
                            }
                        },
                        textStyle = TextStyle(
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = AdminSubtleBorder,
                            errorBorderColor = AdminDangerAccent,
                            focusedContainerColor = AdminSurfaceTonal,
                            unfocusedContainerColor = AdminSurfaceTonal,
                            errorContainerColor = AdminSurfaceTonal,
                            cursorColor = HomeOrange,
                            focusedTextColor = HomeText,
                            unfocusedTextColor = HomeText,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!serverError.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        AdminSuiteFeedbackBanner(
                            message = serverError,
                            tone = AdminBadgeTone.REJECTED_DANGER,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSubmitting,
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
                            onClick = {
                                if (trimmedReason.isEmpty()) {
                                    showEmptyReasonError = true
                                } else {
                                    onConfirmReject(trimmedReason)
                                }
                            },
                            enabled = !isSubmitting,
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
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = moderationStrings.adminSendRejectShortButton,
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

@Preview(
    name = "Permintaan Lokasi - Tab Lokasi & Edit (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationListScreenPreview() {
    val sampleWithEdit = listOf(
        SampleVenueLocationRequests.first().copy(
            name = "BolaKuy Battle Royale",
            isEditRequest = true,
            originalVenueName = "BolaKuy",
        ),
    ) + SampleVenueLocationRequests.drop(1)
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueModerationListScreen(
            pendingRequests = sampleWithEdit,
            pendingClaims = samplePendingClaims,
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(
    name = "Venue Requests - Venues & Edits Tab (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationListScreenEnPreview() {
    val sampleWithEdit = listOf(
        SampleVenueLocationRequests.first().copy(
            name = "BolaKuy Battle Royale",
            isEditRequest = true,
            originalVenueName = "BolaKuy",
        ),
    ) + SampleVenueLocationRequests.drop(1)
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminVenueModerationListScreen(
            pendingRequests = sampleWithEdit,
            pendingClaims = samplePendingClaims,
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(
    name = "Permintaan Lokasi - Tab Klaim Lokasi (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationListClaimsTabPreview() {
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme(language = AppLanguage.ID) {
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

@Preview(
    name = "Venue Requests - Venue Claims Tab (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationListClaimsTabEnPreview() {
    val samplePendingClaims = SampleVenueClaimRequests.filter {
        it.status == VenueClaimRequestStatus.PENDING
    }
    OlahragaKuyTheme(language = AppLanguage.EN) {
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

@Preview(
    name = "Permintaan Lokasi - Kosong (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationListEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueModerationListScreen(
            pendingRequests = emptyList(),
            pendingClaims = emptyList(),
            onBack = {},
            onSelectRequest = {},
            onSelectClaim = {},
        )
    }
}

@Preview(
    name = "Tinjau Permintaan - Detail (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueModerationDetailScreen(
            request = SampleVenueLocationRequests.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(
    name = "Tinjau Pengajuan Edit - Detail (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationEditDetailPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueModerationDetailScreen(
            request = SampleVenueLocationRequests.first().copy(
                name = "BolaKuy Battle Royale",
                isEditRequest = true,
                originalVenueName = "BolaKuy",
            ),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(
    name = "Review Edit Request - Detail (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueModerationEditDetailEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminVenueModerationDetailScreen(
            request = SampleVenueLocationRequests.first().copy(
                name = "BolaKuy Battle Royale",
                isEditRequest = true,
                originalVenueName = "BolaKuy",
            ),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}
