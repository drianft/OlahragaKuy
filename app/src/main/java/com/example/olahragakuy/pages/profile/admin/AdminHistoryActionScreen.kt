package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteChevron
import com.example.olahragakuy.ui.components.AdminSuiteDarkAlertDialog
import com.example.olahragakuy.ui.components.AdminSuiteEmptyState
import com.example.olahragakuy.ui.components.AdminSuiteErrorState
import com.example.olahragakuy.ui.components.AdminSuiteFeedbackBanner
import com.example.olahragakuy.ui.components.AdminSuiteFilterChip
import com.example.olahragakuy.ui.components.AdminSuiteListItemContainer
import com.example.olahragakuy.ui.components.AdminSuiteLoadingState
import com.example.olahragakuy.ui.components.AdminSuiteSearchBar
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.admin
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import kotlinx.coroutines.delay

private enum class HistoryActionFilter(val label: String) {
    ALL("Semua"),
    DELETED("Dihapus"),
    WARNED("Peringatan"),
    IGNORED("Diabaikan"),
}

private fun HistoryActionFilter.localizedLabel(strings: AppStrings): String = when (this) {
    HistoryActionFilter.ALL -> strings.adminReport.historyFilterAll
    HistoryActionFilter.DELETED -> strings.adminReport.historyFilterDeleted
    HistoryActionFilter.WARNED -> strings.adminReport.historyFilterWarned
    HistoryActionFilter.IGNORED -> strings.adminReport.historyFilterIgnored
}

internal fun adminHistoryActionBadgeTone(actionStatus: String): AdminBadgeTone = when (actionStatus.trim().lowercase()) {
    REPORT_STATUS_RESOLVED_DELETED -> AdminBadgeTone.REJECTED_DANGER
    REPORT_STATUS_RESOLVED_WARNED -> AdminBadgeTone.PENDING_WARNING
    REPORT_STATUS_IGNORED -> AdminBadgeTone.NEUTRAL_INFO
    "restored", "approved" -> AdminBadgeTone.APPROVED_SUCCESS
    else -> AdminBadgeTone.NEUTRAL_INFO
}

internal fun filterAdminHistoryItems(
    items: List<AdminActionHistoryItem>,
    query: String,
    statusFilter: String? = null,
    strings: AppStrings? = null,
    language: AppLanguage? = null,
): List<AdminActionHistoryItem> {
    val cleanQuery = query.trim().lowercase()
    return items.filter { item ->
        val matchesStatus = statusFilter == null || item.actionStatus == statusFilter
        val localizedCategory = strings?.adminReport?.localizeReportCategory(item.report.reportCategory)
        val localizedAction = language?.let { formatAdminActionLabel(item.actionStatus, item.report.type, it) }
        val localizedDateLong = if (language != null && item.actionTimestampMillis > 0L) {
            formatReportDateIndonesian(item.actionTimestampMillis, language)
        } else {
            null
        }
        val matchesQuery = cleanQuery.isEmpty() ||
            item.report.reportedUsername.lowercase().contains(cleanQuery) ||
            item.report.reporterUsername.lowercase().contains(cleanQuery) ||
            item.report.reportCategory.lowercase().contains(cleanQuery) ||
            localizedCategory?.lowercase()?.contains(cleanQuery) == true ||
            item.report.contentPreview.lowercase().contains(cleanQuery) ||
            item.actionLabel.lowercase().contains(cleanQuery) ||
            localizedAction?.lowercase()?.contains(cleanQuery) == true ||
            item.resolvedByName.lowercase().contains(cleanQuery) ||
            item.actionDateShort.lowercase().contains(cleanQuery) ||
            item.actionDateLong.lowercase().contains(cleanQuery) ||
            localizedDateLong?.lowercase()?.contains(cleanQuery) == true
        matchesStatus && matchesQuery
    }
}

/**
 * Halaman History Action khusus Admin yang menampilkan riwayat seluruh tindakan moderasi
 * (hapus konten, kirim peringatan, abaikan laporan) beserta akses ke [AdminHistoryActionDetailScreen].
 */
@Composable
fun AdminHistoryActionScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    historyItems: List<AdminActionHistoryItem>? = null,
    onItemClick: ((AdminActionHistoryItem) -> Unit)? = null,
    onPermanentDelete: ((AdminActionHistoryItem) -> Unit)? = null,
    onRestore: ((AdminActionHistoryItem) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val useFirestoreBackend = !isPreview && historyItems == null
    val focusManager = LocalFocusManager.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val currentLanguage by rememberUpdatedState(language)
    val reportStrings = strings.adminReport

    var remoteHistory by remember { mutableStateOf<List<AdminActionHistoryItem>>(emptyList()) }
    var loadingHistory by remember { mutableStateOf(useFirestoreBackend) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var actionBusy by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(useFirestoreBackend, retryCount) {
        if (!useFirestoreBackend) {
            loadingHistory = false
            loadError = null
            onDispose {}
        } else {
            loadingHistory = true
            loadError = null
            val registration = observeAdminActionHistory(
                onHistoryChanged = { items ->
                    remoteHistory = items
                    loadingHistory = false
                    loadError = null
                },
                onError = { message ->
                    loadingHistory = false
                    loadError = message
                },
                language = AppLanguageHolder.resolve(context),
            )
            onDispose { registration.remove() }
        }
    }

    val sourceHistory = when {
        historyItems != null -> historyItems
        isPreview -> SampleAdminHistoryItems
        else -> remoteHistory
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(HistoryActionFilter.ALL) }
    var selectedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var removedIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val activeHistory = remember(sourceHistory, removedIds) {
        val removedSet = removedIds.toSet()
        sourceHistory.filterNot { it.id in removedSet }
    }

    val selectedItem = remember(activeHistory, selectedItemId) {
        selectedItemId?.let { id -> activeHistory.firstOrNull { it.id == id } }
    }

    if (selectedItem != null) {
        AdminHistoryActionDetailScreen(
            item = selectedItem,
            actionBusy = actionBusy,
            onBack = { if (!actionBusy) selectedItemId = null },
            onPermanentDelete = { item ->
                if (useFirestoreBackend) {
                    actionBusy = true
                    permanentlyDeleteAdminHistoryItem(
                        item = item,
                        onSuccess = {
                            actionBusy = false
                            removedIds = removedIds + item.id
                            selectedItemId = null
                            feedbackMessage = AppStringsProvider.get(currentLanguage)
                                .adminReport
                                .formatFeedbackHistoryDeleted(item.report.reportedUsername)
                            onPermanentDelete?.invoke(item)
                        },
                        onError = { err ->
                            actionBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                } else {
                    removedIds = removedIds + item.id
                    selectedItemId = null
                    feedbackMessage = AppStringsProvider.get(currentLanguage)
                        .adminReport
                        .formatFeedbackHistoryDeleted(item.report.reportedUsername)
                    onPermanentDelete?.invoke(item)
                }
            },
            onRestore = { item ->
                if (useFirestoreBackend) {
                    actionBusy = true
                    restoreAdminHistoryItem(
                        item = item,
                        onSuccess = {
                            actionBusy = false
                            removedIds = removedIds + item.id
                            selectedItemId = null
                            feedbackMessage = AppStringsProvider.get(currentLanguage)
                                .adminReport
                                .formatFeedbackHistoryRestored(item.report.reportedUsername)
                            onRestore?.invoke(item)
                        },
                        onError = { err ->
                            actionBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                } else {
                    removedIds = removedIds + item.id
                    selectedItemId = null
                    feedbackMessage = AppStringsProvider.get(currentLanguage)
                        .adminReport
                        .formatFeedbackHistoryRestored(item.report.reportedUsername)
                    onRestore?.invoke(item)
                }
            },
            modifier = modifier,
        )

        actionError?.let { msg ->
            AdminSuiteDarkAlertDialog(
                title = reportStrings.actionErrorDialogTitle,
                message = msg,
                confirmLabel = strings.common.gotIt,
                onConfirm = { actionError = null },
                onDismiss = { actionError = null },
                icon = Icons.Rounded.ErrorOutline,
                iconTint = AdminDangerContent,
            )
        }
        return
    }

    BackHandler {
        onBack()
    }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2500L)
            feedbackMessage = null
        }
    }

    val statusFilterCode = when (selectedFilter) {
        HistoryActionFilter.ALL -> null
        HistoryActionFilter.DELETED -> REPORT_STATUS_RESOLVED_DELETED
        HistoryActionFilter.WARNED -> REPORT_STATUS_RESOLVED_WARNED
        HistoryActionFilter.IGNORED -> REPORT_STATUS_IGNORED
    }

    val countsByFilter = remember(activeHistory) {
        mapOf(
            HistoryActionFilter.ALL to activeHistory.size,
            HistoryActionFilter.DELETED to activeHistory.count { it.actionStatus == REPORT_STATUS_RESOLVED_DELETED },
            HistoryActionFilter.WARNED to activeHistory.count { it.actionStatus == REPORT_STATUS_RESOLVED_WARNED },
            HistoryActionFilter.IGNORED to activeHistory.count { it.actionStatus == REPORT_STATUS_IGNORED },
        )
    }

    val filteredHistory = remember(activeHistory, searchQuery, statusFilterCode, strings, language) {
        filterAdminHistoryItems(
            items = activeHistory,
            query = searchQuery,
            statusFilter = statusFilterCode,
            strings = strings,
            language = language,
        )
    }

    val hasActiveFilter = searchQuery.isNotBlank() || selectedFilter != HistoryActionFilter.ALL

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = strings.admin.historyActionTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
                actions = {
                    if (activeHistory.isNotEmpty()) {
                        AdminSuiteBadgePill(
                            text = if (activeHistory.size > 99) "99+" else activeHistory.size.toString(),
                            tone = AdminBadgeTone.NEUTRAL_INFO,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                Spacer(Modifier.height(14.dp))

                AdminSuiteSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { focusManager.clearFocus() },
                    placeholder = reportStrings.searchHistoryPlaceholder,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )

                Spacer(Modifier.height(12.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(
                        items = HistoryActionFilter.entries,
                        key = { it.name },
                    ) { filter ->
                        AdminSuiteFilterChip(
                            label = filter.localizedLabel(strings),
                            selected = selectedFilter == filter,
                            count = countsByFilter[filter] ?: 0,
                            onClick = { selectedFilter = filter },
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                when {
                    loadingHistory -> {
                        AdminSuiteLoadingState(
                            modifier = Modifier.weight(1f),
                        )
                    }

                    loadError != null -> {
                        AdminSuiteErrorState(
                            title = reportStrings.loadHistoryErrorTitle,
                            message = loadError.orEmpty(),
                            retryLabel = strings.common.retry,
                            onRetry = { retryCount++ },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    filteredHistory.isEmpty() -> {
                        val isFilteredEmpty = activeHistory.isNotEmpty() && hasActiveFilter
                        AdminSuiteEmptyState(
                            icon = Icons.Rounded.History,
                            title = if (isFilteredEmpty) {
                                reportStrings.emptyFilteredHistoryTitle
                            } else {
                                reportStrings.emptyHistoryTitle
                            },
                            body = if (isFilteredEmpty) {
                                reportStrings.emptyFilteredHistoryBody
                            } else {
                                reportStrings.emptyHistoryBody
                            },
                            actionLabel = if (isFilteredEmpty) {
                                strings.businessClaimModeration.historyResetFilterButton
                            } else {
                                null
                            },
                            onAction = if (isFilteredEmpty) {
                                {
                                    searchQuery = ""
                                    selectedFilter = HistoryActionFilter.ALL
                                }
                            } else {
                                null
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .navigationBarsPadding(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        ) {
                            items(filteredHistory, key = { it.id }) { item ->
                                AdminHistoryActionCard(
                                    item = item,
                                    onClick = {
                                        if (onItemClick != null) {
                                            onItemClick(item)
                                        } else {
                                            selectedItemId = item.id
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = feedbackMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                AdminSuiteFeedbackBanner(
                    message = feedbackMessage.orEmpty(),
                    tone = AdminBadgeTone.APPROVED_SUCCESS,
                )
            }
        }
    }
}

@Composable
private fun AdminHistoryActionCard(
    item: AdminActionHistoryItem,
    onClick: () -> Unit,
) {
    val reportStrings = LocalAppStrings.current.adminReport
    val language = LocalAppLanguage.current
    val localizedActionLabel = formatAdminActionLabel(item.actionStatus, item.report.type, language)
    val localizedCategory = reportStrings.localizeReportCategory(item.report.reportCategory)
    val displayDateShort = if (item.actionTimestampMillis > 0L) {
        formatReportDateShort(item.actionTimestampMillis, language)
    } else {
        item.actionDateShort
    }

    AdminSuiteListItemContainer(
        onClick = onClick,
        containerColor = AdminSurfaceTonal,
        borderColor = AdminSubtleBorder,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HistoryThumbnail(
                thumbnailUrl = item.report.thumbnailUrl,
                type = item.report.type,
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "@${item.report.reportedUsername}",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = displayDateShort,
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminSuiteBadgePill(
                        text = localizedActionLabel,
                        tone = adminHistoryActionBadgeTone(item.actionStatus),
                    )
                    Text(
                        text = reportStrings.formatHistoryByAdmin(item.resolvedByName),
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.height(9.dp))
                AdminSuiteSectionDivider()
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (item.report.contentPreview.isNotBlank()) {
                            Text(
                                text = item.report.contentPreview,
                                color = HomeText.copy(alpha = 0.9f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(
                            text = reportStrings.formatReportCategoryPrefix(localizedCategory),
                            color = AdminMutedText,
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    AdminSuiteChevron(
                        contentDescription = reportStrings.viewHistoryDetailDesc,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryThumbnail(
    thumbnailUrl: String?,
    type: AdminReportType,
) {
    val reportStrings = LocalAppStrings.current.adminReport
    val thumbShape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(thumbShape)
            .background(HomeNavy)
            .border(0.8.dp, AdminSubtleBorder, thumbShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = thumbnailUrl,
                contentDescription = reportStrings.historyThumbnailDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    ReportThumbnailFallback(type)
                },
            )
        } else {
            ReportThumbnailFallback(type)
        }
    }
}

@Preview(name = "Riwayat Aksi Admin (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminHistoryActionScreen(onBack = {})
    }
}

@Preview(name = "Admin Action History (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminHistoryActionScreen(onBack = {})
    }
}

@Preview(name = "Riwayat Aksi Kosong (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminHistoryActionScreen(
            onBack = {},
            historyItems = emptyList(),
        )
    }
}

@Preview(name = "Admin Action History Empty (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminHistoryActionEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminHistoryActionScreen(
            onBack = {},
            historyItems = emptyList(),
        )
    }
}
