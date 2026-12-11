package com.example.olahragakuy.pages.business

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteEmptyState
import com.example.olahragakuy.ui.components.AdminSuiteErrorState
import com.example.olahragakuy.ui.components.AdminSuiteFilterChip
import com.example.olahragakuy.ui.components.AdminSuiteLoadingState
import com.example.olahragakuy.ui.components.AdminSuiteSearchBar
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val BadgeSubmittedAmber = Color(0xFFFBBF24)
private val BadgeEditedOrange = Color(0xFFFF8A3D)
private val BadgeAdminEditedSkyBlue = Color(0xFF60A5FA)
private val BadgeApprovedGreen = Color(0xFF4ADE80)
private val BadgeRejectedRed = Color(0xFFF87171)
private val BadgeCancelledGray = Color(0xFF94A3B8)
private val BadgeDeletedMutedRed = Color(0xFFE57373)

internal data class HistoryBadgeStyle(
    val label: String,
    val color: Color,
)

internal fun historyBadgeStyleFor(
    action: VenueHistoryAction,
    language: AppLanguage = AppLanguage.ID,
): HistoryBadgeStyle {
    val strings = AppStringsProvider.get(language).business
    return when (action) {
        VenueHistoryAction.CREATED -> HistoryBadgeStyle(
            label = strings.historyBadgeCreated,
            color = BadgeApprovedGreen,
        )
        VenueHistoryAction.SUBMITTED -> HistoryBadgeStyle(
            label = strings.historyBadgeSubmitted,
            color = BadgeSubmittedAmber,
        )
        VenueHistoryAction.EDITED -> HistoryBadgeStyle(
            label = strings.historyBadgeEdited,
            color = BadgeEditedOrange,
        )
        VenueHistoryAction.APPROVED -> HistoryBadgeStyle(
            label = strings.historyBadgeApproved,
            color = BadgeApprovedGreen,
        )
        VenueHistoryAction.REJECTED -> HistoryBadgeStyle(
            label = strings.historyBadgeRejected,
            color = BadgeRejectedRed,
        )
        VenueHistoryAction.CANCELLED -> HistoryBadgeStyle(
            label = strings.historyBadgeCancelled,
            color = BadgeCancelledGray,
        )
        VenueHistoryAction.DELETED -> HistoryBadgeStyle(
            label = strings.historyBadgeDeleted,
            color = BadgeDeletedMutedRed,
        )
        VenueHistoryAction.CLAIMED -> HistoryBadgeStyle(
            label = strings.historyBadgeClaimed,
            color = BadgeApprovedGreen,
        )
    }
}

internal fun historyBadgeStyleFor(
    item: VenueHistoryItem,
    language: AppLanguage = AppLanguage.ID,
): HistoryBadgeStyle =
    if (isAdminDirectEditHistory(item)) {
        HistoryBadgeStyle(
            label = AppStringsProvider.get(language).business.historyBadgeAdminDirectEdit,
            color = BadgeAdminEditedSkyBlue,
        )
    } else {
        historyBadgeStyleFor(item.action, language = language)
    }

private fun historyBadgeToneFor(item: VenueHistoryItem): AdminBadgeTone =
    if (isAdminDirectEditHistory(item)) {
        AdminBadgeTone.NEUTRAL_INFO
    } else {
        when (item.action) {
            VenueHistoryAction.SUBMITTED,
            VenueHistoryAction.EDITED,
            -> AdminBadgeTone.PENDING_WARNING

            VenueHistoryAction.APPROVED,
            VenueHistoryAction.CLAIMED,
            VenueHistoryAction.CREATED,
            -> AdminBadgeTone.APPROVED_SUCCESS

            VenueHistoryAction.REJECTED,
            VenueHistoryAction.DELETED,
            -> AdminBadgeTone.REJECTED_DANGER

            VenueHistoryAction.CANCELLED -> AdminBadgeTone.NEUTRAL_INFO
        }
    }

/**
 * Layar **`History Pengajuan`** (Akun Bisnis) / **`History Moderasi`** (Admin) menampilkan
 * lini masa kronologis bergaya X minimalis (terbaru di atas) terkait pengajuan, penambahan
 * langsung, pengeditan, persetujuan, penolakan, pembatalan, klaim, dan penghapusan lokasi.
 * Pada mode Admin (`isAdmin == true`), tersedia Search Bar & deretan Filter Chip full-bleed.
 */
@Composable
fun BusinessHistoryScreen(
    histories: List<VenueHistoryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    isAdmin: Boolean = false,
    initialSearchQuery: String = "",
) {
    val strings = LocalAppStrings.current
    val historyStrings = strings.businessClaimModeration
    var searchQuery by rememberSaveable { mutableStateOf(initialSearchQuery) }
    var selectedStatusFilter by rememberSaveable { mutableStateOf(VenueHistoryStatusFilter.ALL) }

    val displayedHistories = remember(histories, isAdmin, searchQuery, selectedStatusFilter) {
        if (isAdmin) {
            filterVenueHistories(
                items = histories,
                query = searchQuery,
                statusFilter = selectedStatusFilter,
            )
        } else {
            sortHistoriesNewestFirst(histories)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        topBar = {
            KuySubScreenTopBar(
                title = if (isAdmin) {
                    strings.business.hubModerationHistoryTitle
                } else {
                    strings.business.hubSubmissionHistoryTitle
                },
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
                actions = {
                    if (displayedHistories.isNotEmpty()) {
                        AdminSuiteBadgePill(
                            text = displayedHistories.size.toString(),
                            tone = AdminBadgeTone.NEUTRAL_INFO,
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
            if (isAdmin) {
                Spacer(Modifier.height(12.dp))

                AdminSuiteSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = historyStrings.historySearchPlaceholder,
                    clearContentDescription = historyStrings.historyClearSearchContentDescription,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = VenueHistoryStatusFilter.entries,
                        key = { it.name },
                    ) { filterOption ->
                        AdminSuiteFilterChip(
                            label = filterOption.localizedLabel(strings),
                            selected = selectedStatusFilter == filterOption,
                            onClick = { selectedStatusFilter = filterOption },
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                AdminSuiteSectionDivider()
            }

            when {
                isLoading && histories.isEmpty() -> {
                    AdminSuiteLoadingState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }

                !errorMessage.isNullOrBlank() && histories.isEmpty() -> {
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

                histories.isEmpty() -> {
                    AdminSuiteEmptyState(
                        icon = Icons.Rounded.History,
                        title = if (isAdmin) {
                            historyStrings.historyEmptyTitleAdmin
                        } else {
                            historyStrings.historyEmptyTitleBusiness
                        },
                        body = if (isAdmin) {
                            historyStrings.historyEmptyBodyAdmin
                        } else {
                            historyStrings.historyEmptyBodyBusiness
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }

                displayedHistories.isEmpty() -> {
                    AdminSuiteEmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = historyStrings.historyFilteredEmptyTitle,
                        body = historyStrings.historyFilteredEmptyBody,
                        actionLabel = historyStrings.historyResetFilterButton,
                        onAction = {
                            searchQuery = ""
                            selectedStatusFilter = VenueHistoryStatusFilter.ALL
                        },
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
                            items = displayedHistories,
                            key = { it.id },
                        ) { item ->
                            VenueHistoryTimelineRow(item = item)
                            AdminSuiteSectionDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueHistoryTimelineRow(
    item: VenueHistoryItem,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val badge = remember(item.action, item.note, language) {
        historyBadgeStyleFor(item, language = language)
    }
    val badgeTone = remember(item.action, item.note) {
        historyBadgeToneFor(item)
    }
    val localizedCategory = localizedVenueCategoryLabel(item.sportCategory, strings)
    val localizedNote = localizedVenueHistoryNote(item.note, strings)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Baris 1: Nama venue tegas + timestamp ringkas rata kanan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = item.venueName,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatIndonesianDateTime(item.createdAtMillis, language = language),
                color = AdminMutedText,
                fontFamily = Poppins,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }

        // Baris 2: Kategori olahraga beraksen HomeOrange sejajar badge status tonal
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = localizedCategory,
                color = HomeOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AdminSuiteBadgePill(
                text = badge.label,
                tone = badgeTone,
            )
        }

        // Baris 3: Catatan aktivitas langsung di atas kanvas (tanpa kotak gelap berlapis)
        if (localizedNote.isNotBlank()) {
            val isRejectionNote = item.action == VenueHistoryAction.REJECTED
            Text(
                text = if (isRejectionNote) {
                    strings.businessClaimModeration.formatHistoryAdminReason(localizedNote)
                } else {
                    localizedNote
                },
                color = if (isRejectionNote) AdminDangerContent else HomeText.copy(alpha = 0.85f),
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Baris 4: Aktor halus
        if (item.actorName.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = AdminMutedText,
                    modifier = Modifier.size(13.5.dp),
                )
                Text(
                    text = item.actorName,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val SampleAdminModerationHistories = listOf(
    VenueHistoryItem(
        id = "hist_admin_claim",
        venueId = "venue_gor_cikal_usu",
        venueName = "GOR Cikal USU",
        sportCategory = "Basket",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.CLAIMED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = "Klaim lokasi oleh \"Cikal Sport Management\" disetujui Admin.",
        createdAtMillis = 1_795_300_000_000L,
    ),
    VenueHistoryItem(
        id = "hist_admin_create",
        venueId = "venue_stadion_usu",
        venueName = "Stadion Mini USU",
        sportCategory = "Sepak Bola",
        ownerUid = "admin_uid",
        action = VenueHistoryAction.CREATED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = "Lokasi ditambahkan langsung oleh Admin dan langsung aktif di peta.",
        createdAtMillis = 1_795_200_000_000L,
    ),
    VenueHistoryItem(
        id = "hist_admin_edit",
        venueId = "biz_venue_bolakuy",
        venueName = "BolaKuy Battle Royale",
        sportCategory = "Sepak Bola",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.EDITED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = ADMIN_DIRECT_EDIT_HISTORY_NOTE,
        createdAtMillis = 1_795_100_000_000L,
    ),
) + SampleVenueHistories

@Preview(
    name = "History Pengajuan - Business (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessHistoryScreen(
            histories = SampleVenueHistories,
            onBack = {},
        )
    }
}

@Preview(
    name = "Submission History - Business (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessHistoryScreen(
            histories = SampleVenueHistories,
            onBack = {},
        )
    }
}

@Preview(
    name = "History Pengajuan - Kosong (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryScreenEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessHistoryScreen(
            histories = emptyList(),
            onBack = {},
        )
    }
}

@Preview(
    name = "History Moderasi - Admin (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryAdminScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessHistoryScreen(
            histories = SampleAdminModerationHistories,
            onBack = {},
            isAdmin = true,
        )
    }
}

@Preview(
    name = "Moderation History - Admin (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryAdminScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessHistoryScreen(
            histories = SampleAdminModerationHistories,
            onBack = {},
            isAdmin = true,
        )
    }
}

@Preview(
    name = "Moderation History - Filtered Empty (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessHistoryAdminFilteredEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessHistoryScreen(
            histories = SampleAdminModerationHistories,
            onBack = {},
            isAdmin = true,
            initialSearchQuery = "nonexistent-venue",
        )
    }
}
