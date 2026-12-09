package com.example.olahragakuy.pages.profile.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.ui.components.KuyPostSearchBar
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.adminReport
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyBlue
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

enum class AdminReportType(val label: String) {
    POST("Post"),
    COMMENT("Comment"),
    LOCATION("Location"),
    ACCOUNT("Account"),
}

fun AdminReportType.localizedLabel(strings: AppStrings): String = when (this) {
    AdminReportType.POST -> strings.adminReport.typePost
    AdminReportType.COMMENT -> strings.adminReport.typeComment
    AdminReportType.LOCATION -> strings.adminReport.typeLocation
    AdminReportType.ACCOUNT -> strings.adminReport.typeAccount
}

data class AdminReportItem(
    val id: String,
    val reportedUsername: String,
    val reporterUsername: String,
    val reportCategory: String,
    val reportDate: String,
    val type: AdminReportType = AdminReportType.POST,
    val withinLastHour: Boolean = false,
    val thumbnailUrl: String? = null,
    val contentPreview: String = "",
    val postTime: String = "2 jam lalu",
    val likesCount: Int = 57,
    val commentsCount: Int = 4,
    val sharesCount: Int = 8,
    val reportDescription: String = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis...",
    val postDocumentId: String? = null,
    val reportedUserId: String = "",
    val createdAtMillis: Long = 0L,
)

data class AdminReportFilterState(
    val selectedTypes: Set<AdminReportType> = AdminReportType.entries.toSet(),
    val selectedCategories: Set<String> = DefaultAdminReportCategories.toSet(),
    val onlyLastHour: Boolean = false,
)

const val ALL_REPORT_CATEGORIES = "Semua Kategori"

val DefaultAdminReportCategories = listOf(
    "Kekerasan, kebencian atau eksploitasi",
    "Aktivitas ilegal",
    "Hoax atau informasi palsu",
    "Penipuan, penggelapan atau spam",
    "Pelanggaran hak cipta",
)

private const val SAMPLE_REPORT_OCT_30_2026_MILLIS = 1_793_361_600_000L

val SampleAdminReports = listOf(
    AdminReportItem(
        id = "report-1",
        reportedUsername = "BibiOlahraga",
        reporterUsername = "PecintaJogging",
        reportCategory = "Kekerasan, kebencian atau eksploitasi",
        reportDate = "30 Oktober 2026",
        type = AdminReportType.POST,
        withinLastHour = true,
        contentPreview = "Always on Proces",
        createdAtMillis = SAMPLE_REPORT_OCT_30_2026_MILLIS,
    ),
    AdminReportItem(
        id = "report-2",
        reportedUsername = "BibiOlahraga",
        reporterUsername = "PecintaJogging",
        reportCategory = "Kekerasan, kebencian atau eksploitasi",
        reportDate = "30 Oktober 2026",
        type = AdminReportType.COMMENT,
        withinLastHour = true,
        contentPreview = "Komentar pada postingan latihan pagi",
        createdAtMillis = SAMPLE_REPORT_OCT_30_2026_MILLIS,
    ),
    AdminReportItem(
        id = "report-3",
        reportedUsername = "PelariSantai",
        reporterUsername = "PecintaJogging",
        reportCategory = "Penipuan, penggelapan atau spam",
        reportDate = "30 Oktober 2026",
        type = AdminReportType.POST,
        withinLastHour = false,
        contentPreview = "Promo suplemen tidak resmi",
        createdAtMillis = SAMPLE_REPORT_OCT_30_2026_MILLIS,
    ),
    AdminReportItem(
        id = "report-4",
        reportedUsername = "GorMerdeka",
        reporterUsername = "RunnerBandung",
        reportCategory = "Hoax atau informasi palsu",
        reportDate = "30 Oktober 2026",
        type = AdminReportType.LOCATION,
        withinLastHour = false,
        contentPreview = "Lokasi venue tidak sesuai alamat asli",
        createdAtMillis = SAMPLE_REPORT_OCT_30_2026_MILLIS,
    ),
    AdminReportItem(
        id = "report-5",
        reportedUsername = "AkunPalsu99",
        reporterUsername = "BibiOlahraga",
        reportCategory = "Pelanggaran hak cipta",
        reportDate = "30 Oktober 2026",
        type = AdminReportType.ACCOUNT,
        withinLastHour = true,
        contentPreview = "Menggunakan foto profil milik pengguna lain",
        createdAtMillis = SAMPLE_REPORT_OCT_30_2026_MILLIS,
    ),
)

internal fun filterAdminReports(
    reports: List<AdminReportItem>,
    query: String,
    filter: AdminReportFilterState,
    strings: AppStrings? = null,
): List<AdminReportItem> {
    val cleanQuery = query.trim().lowercase()
    return reports.filter { report ->
        val matchesType = report.type in filter.selectedTypes
        val matchesCategory = filter.selectedCategories.any {
            it.equals(report.reportCategory, ignoreCase = true)
        }
        val matchesTime = !filter.onlyLastHour || report.withinLastHour
        val localizedCategory = strings?.adminReport?.localizeReportCategory(report.reportCategory)
        val localizedType = strings?.let { report.type.localizedLabel(it) }
        val matchesQuery = cleanQuery.isEmpty() ||
            report.reportedUsername.lowercase().contains(cleanQuery) ||
            report.reporterUsername.lowercase().contains(cleanQuery) ||
            report.reportCategory.lowercase().contains(cleanQuery) ||
            localizedCategory?.lowercase()?.contains(cleanQuery) == true ||
            localizedType?.lowercase()?.contains(cleanQuery) == true ||
            report.reportDate.lowercase().contains(cleanQuery) ||
            report.contentPreview.lowercase().contains(cleanQuery)
        matchesType && matchesCategory && matchesTime && matchesQuery
    }
}

private val ReportChipLightBg = Color(0xFFE6E8EC)
private val ReportDividerColor = Color(0xFF10243C)

/**
 * Halaman Dashboard Report khusus Admin (`admin-dashboardreport`).
 */
@Composable
fun AdminDashboardReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    reports: List<AdminReportItem>? = null,
    onReportClick: ((AdminReportItem) -> Unit)? = null,
    onIgnoreReport: ((AdminReportItem) -> Unit)? = null,
    onDeleteReportedPost: ((AdminReportItem) -> Unit)? = null,
    onSendWarning: ((report: AdminReportItem, title: String, description: String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val useFirestoreBackend = !isPreview && reports == null
    val focusManager = LocalFocusManager.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val currentLanguage by rememberUpdatedState(language)
    val reportStrings = strings.adminReport

    var remoteReports by remember { mutableStateOf<List<AdminReportItem>>(emptyList()) }
    var loadingReports by remember { mutableStateOf(useFirestoreBackend) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var actionBusy by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(useFirestoreBackend, retryCount) {
        if (!useFirestoreBackend) {
            loadingReports = false
            loadError = null
            onDispose {}
        } else {
            loadingReports = true
            loadError = null
            val registration = observePendingAdminReports(
                onReportsChanged = { items ->
                    remoteReports = items
                    loadingReports = false
                    loadError = null
                },
                onError = { message ->
                    loadingReports = false
                    loadError = message
                },
                language = AppLanguageHolder.resolve(context),
            )
            onDispose { registration.remove() }
        }
    }

    val sourceReports = when {
        reports != null -> reports
        isPreview -> SampleAdminReports
        else -> remoteReports
    }

    val availableCategories = remember(sourceReports) {
        (DefaultAdminReportCategories + sourceReports.map { it.reportCategory }).distinct()
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterState by remember(availableCategories) {
        mutableStateOf(
            AdminReportFilterState(
                selectedTypes = AdminReportType.entries.toSet(),
                selectedCategories = availableCategories.toSet(),
                onlyLastHour = false,
            ),
        )
    }
    var showFilterSheet by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var selectedReportId by rememberSaveable { mutableStateOf<String?>(null) }
    var dismissedReportIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val activeReports = remember(sourceReports, dismissedReportIds) {
        val dismissedSet = dismissedReportIds.toSet()
        sourceReports.filterNot { it.id in dismissedSet }
    }

    val selectedReport = remember(activeReports, selectedReportId) {
        selectedReportId?.let { id -> activeReports.firstOrNull { it.id == id } }
    }

    if (selectedReport != null) {
        AdminReportDetailScreen(
            report = selectedReport,
            actionBusy = actionBusy,
            onBack = { if (!actionBusy) selectedReportId = null },
            onIgnore = { report ->
                if (useFirestoreBackend) {
                    actionBusy = true
                    ignoreAdminReport(
                        report = report,
                        onSuccess = {
                            actionBusy = false
                            dismissedReportIds = dismissedReportIds + report.id
                            selectedReportId = null
                            feedbackMessage = AppStringsProvider.get(currentLanguage)
                                .adminReport
                                .formatFeedbackReportIgnored(report.reportedUsername)
                            onIgnoreReport?.invoke(report)
                        },
                        onError = { err ->
                            actionBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                } else {
                    dismissedReportIds = dismissedReportIds + report.id
                    selectedReportId = null
                    feedbackMessage = AppStringsProvider.get(currentLanguage)
                        .adminReport
                        .formatFeedbackReportIgnored(report.reportedUsername)
                    onIgnoreReport?.invoke(report)
                }
            },
            onDeletePost = { report ->
                if (useFirestoreBackend) {
                    actionBusy = true
                    deleteReportedPost(
                        report = report,
                        onSuccess = {
                            actionBusy = false
                            dismissedReportIds = dismissedReportIds + report.id
                            selectedReportId = null
                            feedbackMessage = AppStringsProvider.get(currentLanguage)
                                .adminReport
                                .formatFeedbackPostDeleted(report.reportedUsername)
                            onDeleteReportedPost?.invoke(report)
                        },
                        onError = { err ->
                            actionBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                } else {
                    dismissedReportIds = dismissedReportIds + report.id
                    selectedReportId = null
                    feedbackMessage = AppStringsProvider.get(currentLanguage)
                        .adminReport
                        .formatFeedbackPostDeleted(report.reportedUsername)
                    onDeleteReportedPost?.invoke(report)
                }
            },
            onSendWarning = { report, title, description ->
                if (useFirestoreBackend) {
                    actionBusy = true
                    sendAdminWarningNotification(
                        report = report,
                        title = title,
                        description = description,
                        onSuccess = {
                            actionBusy = false
                            dismissedReportIds = dismissedReportIds + report.id
                            selectedReportId = null
                            feedbackMessage = AppStringsProvider.get(currentLanguage)
                                .adminReport
                                .formatFeedbackWarningSent(title, report.reportedUsername)
                            onSendWarning?.invoke(report, title, description)
                        },
                        onError = { err ->
                            actionBusy = false
                            actionError = err
                        },
                        language = AppLanguageHolder.resolve(context),
                    )
                } else {
                    dismissedReportIds = dismissedReportIds + report.id
                    selectedReportId = null
                    feedbackMessage = AppStringsProvider.get(currentLanguage)
                        .adminReport
                        .formatFeedbackWarningSent(title, report.reportedUsername)
                    onSendWarning?.invoke(report, title, description)
                }
            },
            modifier = modifier,
        )

        actionError?.let { msg ->
            AlertDialog(
                onDismissRequest = { actionError = null },
                title = { Text(reportStrings.actionErrorDialogTitle) },
                text = { Text(msg) },
                confirmButton = {
                    TextButton(onClick = { actionError = null }) { Text(strings.common.gotIt) }
                },
            )
        }
        return
    }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            kotlinx.coroutines.delay(2500L)
            feedbackMessage = null
        }
    }

    val filteredReports = remember(activeReports, searchQuery, filterState, strings) {
        filterAdminReports(
            reports = activeReports,
            query = searchQuery,
            filter = filterState,
            strings = strings,
        )
    }

    val allCategoriesSelected = availableCategories.all { it in filterState.selectedCategories }
    val categoryChipLabel = when {
        allCategoriesSelected -> reportStrings.allCategoriesLabel
        filterState.selectedCategories.size == 1 ->
            reportStrings.localizeReportCategory(filterState.selectedCategories.first())
        else -> reportStrings.formatSelectedCategoriesCount(filterState.selectedCategories.size)
    }

    val toggleType: (AdminReportType) -> Unit = { type ->
        val nextTypes = if (type in filterState.selectedTypes) {
            filterState.selectedTypes - type
        } else {
            filterState.selectedTypes + type
        }
        filterState = filterState.copy(selectedTypes = nextTypes)
    }

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                KuySubScreenTopBar(
                    title = reportStrings.dashboardTitle,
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

                    KuyPostSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { focusManager.clearFocus() },
                placeholder = reportStrings.searchReportsPlaceholder,
            )

            Spacer(Modifier.height(14.dp))

            // Baris chip filter (Filter | Post x | Comment x | Semua Kategori | dst.)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterPillChip(
                    label = reportStrings.filterChipLabel,
                    onClick = { showFilterSheet = true },
                )

                ToggleFilterChip(
                    label = AdminReportType.POST.localizedLabel(strings),
                    selected = AdminReportType.POST in filterState.selectedTypes,
                    onClick = { toggleType(AdminReportType.POST) },
                )

                ToggleFilterChip(
                    label = AdminReportType.COMMENT.localizedLabel(strings),
                    selected = AdminReportType.COMMENT in filterState.selectedTypes,
                    onClick = { toggleType(AdminReportType.COMMENT) },
                )

                Box {
                    CategoryFilterChip(
                        label = categoryChipLabel,
                        onClick = { categoryMenuExpanded = true },
                    )
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false },
                        containerColor = HomeBlue,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = reportStrings.allCategoriesLabel,
                                    color = if (allCategoriesSelected) HomeOrange else HomeText,
                                    fontFamily = Poppins,
                                    fontWeight = if (allCategoriesSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                )
                            },
                            onClick = {
                                filterState = filterState.copy(
                                    selectedCategories = availableCategories.toSet(),
                                )
                                categoryMenuExpanded = false
                            },
                        )
                        availableCategories.forEach { category ->
                            val isOnlyThis = !allCategoriesSelected &&
                                filterState.selectedCategories.size == 1 &&
                                category in filterState.selectedCategories
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = reportStrings.localizeReportCategory(category),
                                        color = if (isOnlyThis) HomeOrange else HomeText,
                                        fontFamily = Poppins,
                                        fontWeight = if (isOnlyThis) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                    )
                                },
                                onClick = {
                                    filterState = filterState.copy(
                                        selectedCategories = setOf(category),
                                    )
                                    categoryMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                ToggleFilterChip(
                    label = AdminReportType.LOCATION.localizedLabel(strings),
                    selected = AdminReportType.LOCATION in filterState.selectedTypes,
                    onClick = { toggleType(AdminReportType.LOCATION) },
                )

                ToggleFilterChip(
                    label = AdminReportType.ACCOUNT.localizedLabel(strings),
                    selected = AdminReportType.ACCOUNT in filterState.selectedTypes,
                    onClick = { toggleType(AdminReportType.ACCOUNT) },
                )

                if (filterState.onlyLastHour) {
                    ToggleFilterChip(
                        label = reportStrings.lastHourLabel,
                        selected = true,
                        onClick = { filterState = filterState.copy(onlyLastHour = false) },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            when {
                loadingReports -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }
                loadError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Text(
                                text = reportStrings.loadReportsErrorTitle,
                                color = HomeText,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = loadError.orEmpty(),
                                color = HomeText.copy(alpha = 0.75f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { retryCount++ },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HomeOrange,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = strings.common.retry,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
                filteredReports.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (activeReports.isEmpty()) {
                                    reportStrings.emptyReportsTitle
                                } else {
                                    reportStrings.emptyFilteredReportsTitle
                                },
                                color = HomeText,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (activeReports.isEmpty()) {
                                    reportStrings.emptyReportsBody
                                } else {
                                    reportStrings.emptyFilteredReportsBody
                                },
                                color = HomeText.copy(alpha = 0.7f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(filteredReports, key = { it.id }) { report ->
                            AdminReportCard(
                                report = report,
                                onClick = {
                                    if (onReportClick != null) {
                                        onReportClick(report)
                                    } else {
                                        selectedReportId = report.id
                                    }
                                },
                            )
                        }
                    }
                }
                }
            }
        }

        // In-screen Filter Bottom Sheet Overlay (bekerja mulus di Interactive Preview & Device)
        if (showFilterSheet) {
            BackHandler { showFilterSheet = false }
        }

        AnimatedVisibility(
            visible = showFilterSheet,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showFilterSheet = false },
                    ),
            )
        }

        AnimatedVisibility(
            visible = showFilterSheet,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = HomeNavy,
                shadowElevation = 16.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    FilterSheetDragHandle()
                    AdminReportFilterSheetContent(
                        initialFilter = filterState,
                        categories = availableCategories,
                        onApply = { applied ->
                            filterState = applied
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }

        // Banner status singkat setelah tindakan (Abaikan / Hapus / Peringatan)
        AnimatedVisibility(
            visible = feedbackMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HomeBlue,
                border = BorderStroke(1.dp, HomeOrange),
                shadowElevation = 8.dp,
            ) {
                Text(
                    text = feedbackMessage.orEmpty(),
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}
}

@Composable
private fun FilterSheetDragHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(HomeBlue),
        )
    }
}

/**
 * Konten pop-up filter laporan (Jenis Laporan, Kategori Laporan, Waktu Laporan, dan Apply Filter).
 */
@Composable
internal fun AdminReportFilterSheetContent(
    initialFilter: AdminReportFilterState,
    categories: List<String>,
    onApply: (AdminReportFilterState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val reportStrings = strings.adminReport
    var draftTypes by remember(initialFilter) { mutableStateOf(initialFilter.selectedTypes) }
    var draftCategories by remember(initialFilter) { mutableStateOf(initialFilter.selectedCategories) }
    var draftOnlyLastHour by remember(initialFilter) { mutableStateOf(initialFilter.onlyLastHour) }

    val allTypesChecked = AdminReportType.entries.all { it in draftTypes }
    val allCategoriesChecked = categories.isNotEmpty() && categories.all { it in draftCategories }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 6.dp),
    ) {
        // Bagian 1: Jenis Laporan
        FilterSectionHeader(title = reportStrings.filterSectionTypeTitle)
        FilterCheckboxRow(
            label = reportStrings.filterSelectAll,
            checked = allTypesChecked,
            onToggle = {
                draftTypes = if (allTypesChecked) emptySet() else AdminReportType.entries.toSet()
            },
        )
        AdminReportType.entries.forEach { type ->
            val isChecked = type in draftTypes
            FilterCheckboxRow(
                label = type.localizedLabel(strings),
                checked = isChecked,
                onToggle = {
                    draftTypes = if (isChecked) draftTypes - type else draftTypes + type
                },
            )
        }

        Spacer(Modifier.height(14.dp))

        // Bagian 2: Kategori Laporan
        FilterSectionHeader(title = reportStrings.filterSectionCategoryTitle)
        FilterCheckboxRow(
            label = reportStrings.filterSelectAll,
            checked = allCategoriesChecked,
            onToggle = {
                draftCategories = if (allCategoriesChecked) emptySet() else categories.toSet()
            },
        )
        categories.forEach { category ->
            val isChecked = category in draftCategories
            FilterCheckboxRow(
                label = reportStrings.localizeReportCategory(category),
                checked = isChecked,
                onToggle = {
                    draftCategories = if (isChecked) draftCategories - category else draftCategories + category
                },
            )
        }

        Spacer(Modifier.height(14.dp))

        // Bagian 3: Waktu Laporan
        FilterSectionHeader(title = reportStrings.filterSectionTimeTitle)
        FilterCheckboxRow(
            label = reportStrings.filterSelectAll,
            checked = !draftOnlyLastHour,
            onToggle = { draftOnlyLastHour = false },
        )
        FilterCheckboxRow(
            label = reportStrings.lastHourLabel,
            checked = draftOnlyLastHour,
            onToggle = { draftOnlyLastHour = !draftOnlyLastHour },
        )

        Spacer(Modifier.height(18.dp))

        // Tombol Apply Filter
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Button(
                onClick = {
                    onApply(
                        AdminReportFilterState(
                            selectedTypes = draftTypes,
                            selectedCategories = draftCategories,
                            onlyLastHour = draftOnlyLastHour,
                        ),
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .widthIn(min = 190.dp)
                    .height(48.dp),
            ) {
                Text(
                    text = reportStrings.applyFilterButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun FilterSectionHeader(title: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = HomeText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
        )
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(
            thickness = 1.2.dp,
            color = HomeOrange,
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun FilterCheckboxRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val boxShape = RoundedCornerShape(3.dp)
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(boxShape)
                .background(if (checked) HomeOrange else Color.Transparent)
                .border(
                    width = 1.6.dp,
                    color = if (checked) HomeOrange else Color.White,
                    shape = boxShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = HomeText.copy(alpha = 0.9f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = KuyBlue,
        border = BorderStroke(1.2.dp, ReportChipLightBg),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Default.FilterAlt,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun ToggleFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val reportStrings = LocalAppStrings.current.adminReport
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) ReportChipLightBg else HomeBlue,
        border = BorderStroke(1.2.dp, if (selected) KuyBlue else KuyBlue.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                color = if (selected) KuyBlue else HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Cancel,
                    contentDescription = reportStrings.formatRemoveFilterDesc(label),
                    tint = KuyBlue,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ReportChipLightBg,
        border = BorderStroke(1.2.dp, KuyBlue),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = KuyBlue,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminReportCard(
    report: AdminReportItem,
    onClick: () -> Unit,
) {
    val reportStrings = LocalAppStrings.current.adminReport
    val language = LocalAppLanguage.current
    val localizedCategory = reportStrings.localizeReportCategory(report.reportCategory)
    val displayDate = if (report.createdAtMillis > 0L) {
        formatReportDateIndonesian(report.createdAtMillis, language)
    } else {
        report.reportDate
    }
    val cardShape = RoundedCornerShape(20.dp)
    Surface(
        shape = cardShape,
        color = HomeBlue,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReportThumbnail(
                thumbnailUrl = report.thumbnailUrl,
                type = report.type,
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "@${report.reportedUsername}",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = reportStrings.formatReportedBy(report.reporterUsername),
                    color = HomeText.copy(alpha = 0.8f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 6.dp),
                    thickness = 1.dp,
                    color = ReportDividerColor,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reportStrings.formatCardReportCategory(localizedCategory),
                            color = HomeText.copy(alpha = 0.88f),
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = reportStrings.formatCardReportDate(displayDate),
                            color = HomeText.copy(alpha = 0.88f),
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = reportStrings.viewReportDetailDesc,
                        tint = HomeOrange,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportThumbnail(
    thumbnailUrl: String?,
    type: AdminReportType,
) {
    val reportStrings = LocalAppStrings.current.adminReport
    val thumbShape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(66.dp)
            .clip(thumbShape)
            .background(HomeNavy)
            .border(1.dp, HomeOrange.copy(alpha = 0.7f), thumbShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = thumbnailUrl,
                contentDescription = reportStrings.reportedContentThumbnailDesc,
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

@Composable
internal fun ReportThumbnailFallback(type: AdminReportType) {
    val icon = when (type) {
        AdminReportType.POST -> Icons.Default.FitnessCenter
        AdminReportType.COMMENT -> Icons.Default.ChatBubbleOutline
        AdminReportType.LOCATION -> Icons.Default.LocationOn
        AdminReportType.ACCOUNT -> Icons.Default.Person
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = HomeOrange,
        modifier = Modifier.size(30.dp),
    )
}

@Preview(name = "Admin Dashboard Report (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminDashboardReportPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        var showDashboard by remember { mutableStateOf(true) }
        if (showDashboard) {
            AdminDashboardReportScreen(
                onBack = { showDashboard = false },
            )
        } else {
            AdminProfileScreen(
                onOpenDashboardReport = { showDashboard = true },
            )
        }
    }
}

@Preview(name = "Admin Report Dashboard (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun AdminDashboardReportEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminDashboardReportScreen(
            onBack = {},
        )
    }
}

@Preview(name = "Filter Pop-up (ID)", showBackground = true)
@Composable
private fun AdminReportFilterSheetPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Surface(
            color = HomeNavy,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column {
                FilterSheetDragHandle()
                AdminReportFilterSheetContent(
                    initialFilter = AdminReportFilterState(
                        selectedTypes = emptySet(),
                        selectedCategories = emptySet(),
                        onlyLastHour = false,
                    ),
                    categories = DefaultAdminReportCategories,
                    onApply = {},
                )
            }
        }
    }
}

@Preview(name = "Filter Pop-up (EN)", showBackground = true)
@Composable
private fun AdminReportFilterSheetEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Surface(
            color = HomeNavy,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column {
                FilterSheetDragHandle()
                AdminReportFilterSheetContent(
                    initialFilter = AdminReportFilterState(
                        selectedTypes = setOf(AdminReportType.POST),
                        selectedCategories = setOf(DefaultAdminReportCategories.first()),
                        onlyLastHour = true,
                    ),
                    categories = DefaultAdminReportCategories,
                    onApply = {},
                )
            }
        }
    }
}
