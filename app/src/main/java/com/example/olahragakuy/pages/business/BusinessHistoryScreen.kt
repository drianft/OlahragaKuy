package com.example.olahragakuy.pages.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val HistoryCardStart = Color(0xFF1E3B5C)
private val HistoryCardEnd = Color(0xFF122740)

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

/**
 * Layar **`History Pengajuan`** (Akun Bisnis) / **`History Moderasi`** (Admin) menampilkan
 * catatan kronologis (terbaru di atas) terkait pengajuan, penambahan langsung, pengeditan,
 * persetujuan, penolakan, pembatalan, dan penghapusan lokasi.
 * Pada mode Admin (`isAdmin == true`), tersedia Search Bar & Filter Kategori Status.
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
) {
    val strings = LocalAppStrings.current
    val historyStrings = strings.businessClaimModeration
    var searchQuery by rememberSaveable { mutableStateOf("") }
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

    val hasActiveFilter = isAdmin && (
        searchQuery.isNotBlank() || selectedStatusFilter != VenueHistoryStatusFilter.ALL
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = if (isAdmin) {
                strings.business.hubModerationHistoryTitle
            } else {
                strings.business.hubSubmissionHistoryTitle
            },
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
                    histories.isEmpty() && isAdmin -> historyStrings.historySubtitleEmptyAdmin
                    histories.isEmpty() -> historyStrings.historySubtitleEmptyBusiness
                    hasActiveFilter -> historyStrings.formatHistoryFilteredCount(
                        shown = displayedHistories.size,
                        total = histories.size,
                    )
                    else -> historyStrings.formatHistoryCount(displayedHistories.size)
                },
                color = HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 13.sp,
            )

            if (isAdmin) {
                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HomeOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = historyStrings.historyClearSearchContentDescription,
                                    tint = HomeText.copy(alpha = 0.75f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = historyStrings.historySearchPlaceholder,
                            color = KuyText.copy(alpha = 0.45f),
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                        focusedContainerColor = KuyNavy.copy(alpha = 0.85f),
                        unfocusedContainerColor = KuyNavy.copy(alpha = 0.68f),
                        cursorColor = HomeOrange,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VenueHistoryStatusFilter.entries.forEach { filterOption ->
                        val isSelected = selectedStatusFilter == filterOption
                        Surface(
                            onClick = { selectedStatusFilter = filterOption },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) HomeOrange else KuyNavy.copy(alpha = 0.72f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) HomeOrange else HomeBlue,
                            ),
                        ) {
                            Text(
                                text = filterOption.localizedLabel(strings),
                                color = if (isSelected) Color.White else HomeText.copy(alpha = 0.85f),
                                fontFamily = Poppins,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

        Spacer(Modifier.height(16.dp))

        when {
            isLoading && histories.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HomeOrange)
                }
            }

            !errorMessage.isNullOrBlank() && histories.isEmpty() -> {
                HistoryErrorState(
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            histories.isEmpty() -> {
                HistoryEmptyState(
                    isAdmin = isAdmin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            displayedHistories.isEmpty() -> {
                HistoryFilteredEmptyState(
                    onResetFilter = {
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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(
                        items = displayedHistories,
                        key = { it.id },
                    ) { item ->
                        VenueHistoryCard(item = item)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun VenueHistoryCard(
    item: VenueHistoryItem,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val badge = remember(item.action, item.note, language) {
        historyBadgeStyleFor(item, language = language)
    }
    val localizedCategory = localizedVenueCategoryLabel(item.sportCategory, strings)
    val localizedNote = localizedVenueHistoryNote(item.note, strings)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(HistoryCardStart, HistoryCardEnd),
                ),
            )
            .border(1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.venueName,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = localizedCategory,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = badge.color.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, badge.color.copy(alpha = 0.75f)),
        ) {
            Text(
                text = badge.label,
                color = badge.color,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }

        if (localizedNote.isNotBlank()) {
            val isRejectionNote = item.action == VenueHistoryAction.REJECTED
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isRejectionNote) {
                    BadgeRejectedRed.copy(alpha = 0.12f)
                } else {
                    HomeNavy.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isRejectionNote) {
                        BadgeRejectedRed.copy(alpha = 0.45f)
                    } else {
                        HomeBlue.copy(alpha = 0.65f)
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isRejectionNote) {
                        strings.businessClaimModeration.formatHistoryAdminReason(localizedNote)
                    } else {
                        localizedNote
                    },
                    color = if (isRejectionNote) KuyError else HomeText.copy(alpha = 0.86f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = KuyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = item.actorName,
                    color = KuyText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = KuyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = formatIndonesianDateTime(item.createdAtMillis, language = language),
                    color = KuyText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun HistoryEmptyState(
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val historyStrings = LocalAppStrings.current.businessClaimModeration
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
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isAdmin) {
                historyStrings.historyEmptyTitleAdmin
            } else {
                historyStrings.historyEmptyTitleBusiness
            },
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isAdmin) {
                historyStrings.historyEmptyBodyAdmin
            } else {
                historyStrings.historyEmptyBodyBusiness
            },
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HistoryFilteredEmptyState(
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val historyStrings = LocalAppStrings.current.businessClaimModeration
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(HomeBlue.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = historyStrings.historyFilteredEmptyTitle,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = historyStrings.historyFilteredEmptyBody,
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onResetFilter,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HomeOrange),
        ) {
            Text(
                text = historyStrings.historyResetFilterButton,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun HistoryErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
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
                text = strings.common.retry,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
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
        venueName = "BolaKuy Arena",
        sportCategory = "Sepak Bola",
        ownerUid = "preview_business_uid",
        action = VenueHistoryAction.EDITED,
        actorUid = "admin_uid",
        actorName = "Admin OlahragaKuy",
        note = ADMIN_DIRECT_EDIT_HISTORY_NOTE,
        createdAtMillis = 1_795_100_000_000L,
    ),
) + SampleVenueHistories

@Preview(name = "History Pengajuan - List (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessHistoryScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessHistoryScreen(
            histories = SampleVenueHistories,
            onBack = {},
        )
    }
}

@Preview(name = "Submission History - List (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessHistoryScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessHistoryScreen(
            histories = SampleVenueHistories,
            onBack = {},
        )
    }
}

@Preview(name = "History Pengajuan - Kosong (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessHistoryScreenEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessHistoryScreen(
            histories = emptyList(),
            onBack = {},
        )
    }
}

@Preview(name = "History Moderasi - Admin (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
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

@Preview(name = "Moderation History - Admin (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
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
