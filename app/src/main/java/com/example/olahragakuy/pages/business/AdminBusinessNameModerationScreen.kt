package com.example.olahragakuy.pages.business

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.olahragakuy.pages.venuefinder.approveBusinessNameChangeRequest
import com.example.olahragakuy.pages.venuefinder.observeAllBusinessNameRequests
import com.example.olahragakuy.pages.venuefinder.rejectBusinessNameChangeRequest
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminDialogSurface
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
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessClaimModeration
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import kotlinx.coroutines.delay

/**
 * Filter status untuk layar moderasi pengajuan ubah nama bisnis.
 * Urutan entri mengikuti tampilan chip: `PENDING` (default aktif), `ALL`, `APPROVED`, `REJECTED`.
 */
enum class BusinessNameFilterStatus {
    PENDING,
    ALL,
    APPROVED,
    REJECTED,
}

/** Label terlokalisasi untuk [BusinessNameFilterStatus] (ID ↔ EN). */
fun BusinessNameFilterStatus.localizedLabel(strings: AppStrings): String = when (this) {
    BusinessNameFilterStatus.PENDING -> BusinessNameRequestStatus.PENDING.localizedLabel(strings)
    BusinessNameFilterStatus.ALL -> strings.common.all
    BusinessNameFilterStatus.APPROVED -> BusinessNameRequestStatus.APPROVED.localizedLabel(strings)
    BusinessNameFilterStatus.REJECTED -> BusinessNameRequestStatus.REJECTED.localizedLabel(strings)
}

/** Ringkasan jumlah pengajuan per status untuk badge angka pada filter chip. */
data class BusinessNameRequestCounts(
    val all: Int,
    val pending: Int,
    val approved: Int,
    val rejected: Int,
) {
    fun forFilter(filter: BusinessNameFilterStatus): Int = when (filter) {
        BusinessNameFilterStatus.ALL -> all
        BusinessNameFilterStatus.PENDING -> pending
        BusinessNameFilterStatus.APPROVED -> approved
        BusinessNameFilterStatus.REJECTED -> rejected
    }
}

/** Menghitung jumlah pengajuan per status secara deterministik di sisi klien. */
internal fun countBusinessNameRequestsByStatus(
    requests: List<BusinessNameChangeRequest>,
): BusinessNameRequestCounts {
    var pending = 0
    var approved = 0
    var rejected = 0
    requests.forEach { item ->
        when (item.status) {
            BusinessNameRequestStatus.PENDING -> pending++
            BusinessNameRequestStatus.APPROVED -> approved++
            BusinessNameRequestStatus.REJECTED -> rejected++
        }
    }
    return BusinessNameRequestCounts(
        all = requests.size,
        pending = pending,
        approved = approved,
        rejected = rejected,
    )
}

/**
 * Menyaring daftar [BusinessNameChangeRequest] berdasarkan [statusFilter] dan kata kunci [query]
 * (case-insensitive pada nama lama, nama baru, pemohon, alasan pengajuan, alasan penolakan, dan peninjau).
 */
internal fun filterBusinessNameRequests(
    requests: List<BusinessNameChangeRequest>,
    statusFilter: BusinessNameFilterStatus = BusinessNameFilterStatus.PENDING,
    query: String = "",
): List<BusinessNameChangeRequest> {
    val cleanQuery = query.trim().lowercase()
    return requests.filter { item ->
        val matchesStatus = when (statusFilter) {
            BusinessNameFilterStatus.ALL -> true
            BusinessNameFilterStatus.PENDING -> item.status == BusinessNameRequestStatus.PENDING
            BusinessNameFilterStatus.APPROVED -> item.status == BusinessNameRequestStatus.APPROVED
            BusinessNameFilterStatus.REJECTED -> item.status == BusinessNameRequestStatus.REJECTED
        }
        val matchesQuery = cleanQuery.isEmpty() ||
            item.currentBusinessName.lowercase().contains(cleanQuery) ||
            item.requestedBusinessName.lowercase().contains(cleanQuery) ||
            item.userDisplayName.lowercase().contains(cleanQuery) ||
            item.reason.lowercase().contains(cleanQuery) ||
            item.rejectionReason.lowercase().contains(cleanQuery) ||
            item.reviewedByName.lowercase().contains(cleanQuery)
        matchesStatus && matchesQuery
    }
}

private fun BusinessNameRequestStatus.toBadgeTone(): AdminBadgeTone = when (this) {
    BusinessNameRequestStatus.PENDING -> AdminBadgeTone.PENDING_WARNING
    BusinessNameRequestStatus.APPROVED -> AdminBadgeTone.APPROVED_SUCCESS
    BusinessNameRequestStatus.REJECTED -> AdminBadgeTone.REJECTED_DANGER
}

private data class BusinessNameFeedbackState(
    val message: String,
    val tone: AdminBadgeTone,
)

/**
 * Layar moderasi **`Ubah Nama Bisnis`** khusus Admin untuk mencari, memfilter seluruh status
 * (`Menunggu` sebagai default, `Semua`, `Disetujui`, `Ditolak`), meninjau detail, serta
 * menyetujui (ACC) atau menolak pengajuan perubahan nama bisnis secara real-time.
 */
@Composable
fun AdminBusinessNameModerationScreen(
    onBack: () -> Unit,
    previewRequests: List<BusinessNameChangeRequest>? = null,
    initialStatusFilter: BusinessNameFilterStatus = BusinessNameFilterStatus.PENDING,
    initialSearchQuery: String = "",
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration

    var requests by remember(previewRequests) {
        mutableStateOf(previewRequests.orEmpty())
    }
    var isLoading by remember { mutableStateOf(!isPreview && previewRequests == null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryKey by rememberSaveable { mutableIntStateOf(0) }

    var searchQuery by rememberSaveable { mutableStateOf(initialSearchQuery) }
    var selectedStatus by rememberSaveable { mutableStateOf(initialStatusFilter) }

    var selectedDetailRequest by remember { mutableStateOf<BusinessNameChangeRequest?>(null) }
    var approvingConfirmTarget by remember { mutableStateOf<BusinessNameChangeRequest?>(null) }
    var approvingRequestId by remember { mutableStateOf<String?>(null) }
    var rejectingTarget by remember { mutableStateOf<BusinessNameChangeRequest?>(null) }
    var isSubmittingReject by remember { mutableStateOf(false) }
    var rejectDialogError by remember { mutableStateOf<String?>(null) }
    var feedbackState by remember { mutableStateOf<BusinessNameFeedbackState?>(null) }

    val isBusy = approvingRequestId != null || isSubmittingReject

    BackHandler {
        if (isBusy) return@BackHandler
        when {
            rejectingTarget != null -> {
                rejectingTarget = null
                rejectDialogError = null
            }

            approvingConfirmTarget != null -> {
                approvingConfirmTarget = null
            }

            selectedDetailRequest != null -> {
                selectedDetailRequest = null
            }

            else -> onBack()
        }
    }

    LaunchedEffect(feedbackState) {
        if (feedbackState != null) {
            delay(2600L)
            feedbackState = null
        }
    }

    DisposableEffect(isPreview, previewRequests, retryKey) {
        if (isPreview || previewRequests != null) {
            requests = previewRequests.orEmpty()
            isLoading = false
            errorMessage = null
            return@DisposableEffect onDispose {}
        }

        isLoading = true
        errorMessage = null
        val registration = observeAllBusinessNameRequests(
            onUpdate = { list ->
                requests = list
                isLoading = false
                errorMessage = null
            },
            onError = { message ->
                isLoading = false
                errorMessage = message
            },
            language = AppLanguageHolder.resolve(context),
        )
        onDispose {
            registration?.remove()
        }
    }

    val counts = remember(requests) { countBusinessNameRequestsByStatus(requests) }
    val filteredRequests = remember(requests, selectedStatus, searchQuery) {
        filterBusinessNameRequests(
            requests = requests,
            statusFilter = selectedStatus,
            query = searchQuery,
        )
    }

    // Dialog 1: Detail pengajuan nama bisnis
    val activeDetail = selectedDetailRequest
    if (activeDetail != null) {
        AdminBusinessNameDetailDialog(
            request = activeDetail,
            actionsEnabled = !isBusy,
            onDismiss = { if (!isBusy) selectedDetailRequest = null },
            onRequestApprove = {
                selectedDetailRequest = null
                approvingConfirmTarget = activeDetail
            },
            onRequestReject = {
                selectedDetailRequest = null
                rejectDialogError = null
                rejectingTarget = activeDetail
            },
        )
    }

    // Dialog 2: Konfirmasi persetujuan (ACC) seragam dark-navy
    val activeApproveTarget = approvingConfirmTarget
    if (activeApproveTarget != null) {
        AdminSuiteDarkAlertDialog(
            title = moderationStrings.adminBusinessNameConfirmApproveTitle,
            message = moderationStrings.formatAdminBusinessNameConfirmApproveMessage(
                currentName = activeApproveTarget.currentBusinessName,
                requestedName = activeApproveTarget.requestedBusinessName,
            ),
            confirmLabel = businessStrings.approveActionButton,
            dismissLabel = strings.common.cancel,
            confirmContainerColor = HomeOrange,
            isBusy = approvingRequestId == activeApproveTarget.id,
            icon = Icons.Rounded.CheckCircle,
            onDismiss = {
                if (!isBusy) approvingConfirmTarget = null
            },
            onConfirm = {
                if (isBusy) return@AdminSuiteDarkAlertDialog
                if (isPreview || previewRequests != null) {
                    requests = requests.map { item ->
                        if (item.id == activeApproveTarget.id) {
                            item.copy(
                                status = BusinessNameRequestStatus.APPROVED,
                                reviewedByName = businessStrings.defaultAdminLabel,
                            )
                        } else {
                            item
                        }
                    }
                    approvingConfirmTarget = null
                    feedbackState = BusinessNameFeedbackState(
                        message = moderationStrings.toastBusinessNameApproved,
                        tone = AdminBadgeTone.APPROVED_SUCCESS,
                    )
                    return@AdminSuiteDarkAlertDialog
                }

                approvingRequestId = activeApproveTarget.id
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val toastStrings = AppStringsProvider.get(resolvedLanguage).businessClaimModeration
                approveBusinessNameChangeRequest(
                    request = activeApproveTarget,
                    onSuccess = {
                        approvingRequestId = null
                        approvingConfirmTarget = null
                        feedbackState = BusinessNameFeedbackState(
                            message = toastStrings.toastBusinessNameApproved,
                            tone = AdminBadgeTone.APPROVED_SUCCESS,
                        )
                        Toast.makeText(
                            context,
                            toastStrings.toastBusinessNameApproved,
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onError = { message ->
                        approvingRequestId = null
                        approvingConfirmTarget = null
                        feedbackState = BusinessNameFeedbackState(
                            message = message,
                            tone = AdminBadgeTone.REJECTED_DANGER,
                        )
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    },
                    onConflict = { conflictMessage ->
                        approvingRequestId = null
                        approvingConfirmTarget = null
                        rejectingTarget = null
                        rejectDialogError = null
                        feedbackState = BusinessNameFeedbackState(
                            message = conflictMessage,
                            tone = AdminBadgeTone.PENDING_WARNING,
                        )
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                    },
                    language = resolvedLanguage,
                )
            },
        )
    }

    // Dialog 3: Tolak pengajuan nama bisnis (alasan wajib)
    val activeRejectTarget = rejectingTarget
    if (activeRejectTarget != null) {
        AdminRejectBusinessNameDialog(
            request = activeRejectTarget,
            isSubmitting = isSubmittingReject,
            serverError = rejectDialogError,
            onDismiss = {
                if (!isSubmittingReject) {
                    rejectingTarget = null
                    rejectDialogError = null
                }
            },
            onConfirmReject = { reason ->
                if (isSubmittingReject) return@AdminRejectBusinessNameDialog
                if (isPreview || previewRequests != null) {
                    requests = requests.map { item ->
                        if (item.id == activeRejectTarget.id) {
                            item.copy(
                                status = BusinessNameRequestStatus.REJECTED,
                                rejectionReason = reason,
                                reviewedByName = businessStrings.defaultAdminLabel,
                            )
                        } else {
                            item
                        }
                    }
                    rejectingTarget = null
                    rejectDialogError = null
                    feedbackState = BusinessNameFeedbackState(
                        message = moderationStrings.toastBusinessNameRejected,
                        tone = AdminBadgeTone.REJECTED_DANGER,
                    )
                    return@AdminRejectBusinessNameDialog
                }

                isSubmittingReject = true
                rejectDialogError = null
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val toastStrings = AppStringsProvider.get(resolvedLanguage).businessClaimModeration
                rejectBusinessNameChangeRequest(
                    request = activeRejectTarget,
                    rejectionReason = reason,
                    onSuccess = {
                        isSubmittingReject = false
                        rejectingTarget = null
                        rejectDialogError = null
                        feedbackState = BusinessNameFeedbackState(
                            message = toastStrings.toastBusinessNameRejected,
                            tone = AdminBadgeTone.NEUTRAL_INFO,
                        )
                        Toast.makeText(
                            context,
                            toastStrings.toastBusinessNameRejected,
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onError = { message ->
                        isSubmittingReject = false
                        rejectDialogError = message
                    },
                    onConflict = { conflictMessage ->
                        isSubmittingReject = false
                        approvingRequestId = null
                        approvingConfirmTarget = null
                        rejectingTarget = null
                        rejectDialogError = null
                        feedbackState = BusinessNameFeedbackState(
                            message = conflictMessage,
                            tone = AdminBadgeTone.PENDING_WARNING,
                        )
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                    },
                    language = resolvedLanguage,
                )
            },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = moderationStrings.adminBusinessNameTitle,
                onBackClick = onBack,
                backEnabled = !isBusy,
                containerColor = HomeNavy,
                showDivider = true,
                actions = {
                    if (counts.pending > 0) {
                        AdminSuiteBadgePill(
                            text = if (counts.pending > 99) "99+" else counts.pending.toString(),
                            tone = AdminBadgeTone.PENDING_WARNING,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                Spacer(Modifier.height(14.dp))

                AdminSuiteSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { focusManager.clearFocus() },
                    placeholder = moderationStrings.adminBusinessNameSearchPlaceholder,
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
                        items = BusinessNameFilterStatus.entries,
                        key = { it.name },
                    ) { statusOption ->
                        AdminSuiteFilterChip(
                            label = statusOption.localizedLabel(strings),
                            selected = selectedStatus == statusOption,
                            count = counts.forFilter(statusOption),
                            onClick = { selectedStatus = statusOption },
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                when {
                    isLoading && requests.isEmpty() -> {
                        AdminSuiteLoadingState(
                            modifier = Modifier.weight(1f),
                        )
                    }

                    !errorMessage.isNullOrBlank() && requests.isEmpty() -> {
                        AdminSuiteErrorState(
                            title = moderationStrings.adminBusinessNameTitle,
                            message = errorMessage.orEmpty(),
                            onRetry = { retryKey += 1 },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    requests.isEmpty() -> {
                        AdminSuiteEmptyState(
                            icon = Icons.Rounded.Badge,
                            title = moderationStrings.adminBusinessNameEmptyTitle,
                            body = moderationStrings.adminBusinessNameEmptyBody,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    filteredRequests.isEmpty() -> {
                        val canReset = searchQuery.isNotBlank() ||
                            selectedStatus != BusinessNameFilterStatus.ALL
                        AdminSuiteEmptyState(
                            icon = Icons.Rounded.Badge,
                            title = moderationStrings.adminBusinessNameFilteredEmptyTitle,
                            body = moderationStrings.adminBusinessNameFilteredEmptyBody,
                            actionLabel = if (canReset) {
                                moderationStrings.historyResetFilterButton
                            } else {
                                null
                            },
                            onAction = if (canReset) {
                                {
                                    searchQuery = ""
                                    selectedStatus = BusinessNameFilterStatus.ALL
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
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        ) {
                            items(
                                items = filteredRequests,
                                key = { item -> item.id },
                            ) { request ->
                                AdminBusinessNameRequestRow(
                                    request = request,
                                    isApproving = approvingRequestId == request.id,
                                    actionsEnabled = !isBusy,
                                    onClick = { selectedDetailRequest = request },
                                    onApprove = {
                                        if (!isBusy) {
                                            approvingConfirmTarget = request
                                        }
                                    },
                                    onReject = {
                                        if (!isBusy) {
                                            rejectDialogError = null
                                            rejectingTarget = request
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = feedbackState != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                feedbackState?.let { feedback ->
                    AdminSuiteFeedbackBanner(
                        message = feedback.message,
                        tone = feedback.tone,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminBusinessNameRequestRow(
    request: BusinessNameChangeRequest,
    isApproving: Boolean,
    actionsEnabled: Boolean,
    onClick: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration
    val isPending = request.status == BusinessNameRequestStatus.PENDING
    val displayTimestamp = maxOf(request.createdAtMillis, request.updatedAtMillis)

    AdminSuiteListItemContainer(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
    ) {
        // Baris 1: Pemohon + Status Badge + Chevron Standar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonOutline,
                contentDescription = null,
                tint = AdminMutedText,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = request.userDisplayName.ifBlank { businessStrings.businessAccountBadge },
                color = HomeText.copy(alpha = 0.88f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            AdminSuiteBadgePill(
                text = request.status.localizedLabel(strings),
                tone = request.status.toBadgeTone(),
            )
            Spacer(Modifier.width(4.dp))
            AdminSuiteChevron(
                contentDescription = moderationStrings.adminBusinessNameDetailTitle,
            )
        }

        Spacer(Modifier.height(10.dp))

        // Baris 2: Transisi Nama Lama -> Nama Baru (bersih & mudah dipindai)
        Text(
            text = request.currentBusinessName,
            color = AdminMutedText,
            fontFamily = Poppins,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = request.requestedBusinessName,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        // Baris 3: Ringkasan catatan / alasan penolakan (jika ada)
        when {
            request.status == BusinessNameRequestStatus.REJECTED && request.rejectionReason.isNotBlank() -> {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = moderationStrings.formatHistoryAdminReason(request.rejectionReason),
                    color = AdminDangerContent.copy(alpha = 0.9f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            request.reason.isNotBlank() -> {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = request.reason,
                    color = HomeText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AdminSuiteSectionDivider(modifier = Modifier.padding(vertical = 10.dp))

        // Baris 4: Metadata waktu / peninjau
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (!isPending && request.reviewedByName.isNotBlank()) {
                Text(
                    text = moderationStrings.formatAdminBusinessNameReviewedBy(request.reviewedByName),
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Spacer(Modifier.weight(1f))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = AdminMutedText,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = formatIndonesianDate(displayTimestamp, language = language),
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                )
            }
        }

        // Aksi cepat proporsional hanya untuk item PENDING (APPROVED/REJECTED murni read-only)
        if (isPending) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = actionsEnabled,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AdminDangerAccent.copy(alpha = 0.10f),
                        contentColor = AdminDangerContent,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = businessStrings.rejectActionButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = onApprove,
                    enabled = actionsEnabled,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeOrange,
                        contentColor = Color.White,
                        disabledContainerColor = HomeOrange.copy(alpha = 0.45f),
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(38.dp),
                ) {
                    if (isApproving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = businessStrings.approveActionButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBusinessNameDetailDialog(
    request: BusinessNameChangeRequest,
    actionsEnabled: Boolean,
    onDismiss: () -> Unit,
    onRequestApprove: () -> Unit,
    onRequestReject: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration
    val isPending = request.status == BusinessNameRequestStatus.PENDING
    val displayTimestamp = maxOf(request.createdAtMillis, request.updatedAtMillis)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = moderationStrings.adminBusinessNameDetailTitle,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.common.close,
                                tint = AdminMutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AdminSuiteBadgePill(
                            text = request.status.localizedLabel(strings),
                            tone = request.status.toBadgeTone(),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = AdminMutedText,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = formatIndonesianDate(displayTimestamp, language = language),
                                color = AdminMutedText,
                                fontFamily = Poppins,
                                fontSize = 11.5.sp,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Ringkasan perubahan nama di container gelap tonal
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AdminSurfaceTonal,
                        border = BorderStroke(0.8.dp, AdminSubtleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = moderationStrings.adminBusinessNameOldLabel,
                                    color = AdminMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                )
                                Text(
                                    text = request.currentBusinessName,
                                    color = HomeText.copy(alpha = 0.9f),
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                )
                            }

                            AdminSuiteSectionDivider()

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = HomeOrange,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = moderationStrings.adminBusinessNameNewLabel,
                                        color = HomeOrange,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    )
                                }
                                Text(
                                    text = request.requestedBusinessName,
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    DetailInfoBlock(
                        label = moderationStrings.adminDetailSubmittedByLabel,
                        value = request.userDisplayName.ifBlank { businessStrings.businessAccountBadge },
                    )

                    if (request.reason.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        DetailInfoBlock(
                            label = moderationStrings.adminBusinessNameReasonLabel,
                            value = request.reason,
                        )
                    }

                    if (!isPending && request.reviewedByName.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = moderationStrings.formatAdminBusinessNameReviewedBy(request.reviewedByName),
                            color = AdminMutedText,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                        )
                    }

                    if (request.status == BusinessNameRequestStatus.REJECTED && request.rejectionReason.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AdminDangerAccent.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, AdminDangerAccent.copy(alpha = 0.36f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = moderationStrings.formatHistoryAdminReason(request.rejectionReason),
                                color = AdminDangerContent,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    if (isPending) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onRequestReject,
                                enabled = actionsEnabled,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = AdminDangerAccent.copy(alpha = 0.12f),
                                    contentColor = AdminDangerContent,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                            ) {
                                Text(
                                    text = businessStrings.rejectActionButton,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Button(
                                onClick = onRequestApprove,
                                enabled = actionsEnabled,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HomeOrange,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(44.dp),
                            ) {
                                Text(
                                    text = businessStrings.approveActionButton,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AdminSubtleBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = AdminSurfaceTonal,
                                contentColor = HomeText,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                        ) {
                            Text(
                                text = strings.common.close,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoBlock(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = AdminMutedText,
            fontFamily = Poppins,
            fontSize = 11.5.sp,
        )
        Text(
            text = value,
            color = HomeText,
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun AdminRejectBusinessNameDialog(
    request: BusinessNameChangeRequest,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onConfirmReject: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val moderationStrings = strings.businessClaimModeration
    var reason by rememberSaveable(request.id) { mutableStateOf("") }
    var showEmptyReasonError by rememberSaveable(request.id) { mutableStateOf(false) }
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
                shape = RoundedCornerShape(22.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Text(
                        text = moderationStrings.adminRejectBusinessNameTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = moderationStrings.formatAdminRejectBusinessNameMessage(
                            currentName = request.currentBusinessName,
                            requestedName = request.requestedBusinessName,
                        ),
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { next ->
                            if (next.length <= BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH) {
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
                                text = moderationStrings.adminRejectBusinessNamePlaceholder,
                                color = AdminMutedText.copy(alpha = 0.75f),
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
                                    color = KuyError,
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${trimmedReason.length}/$BUSINESS_NAME_REJECTION_REASON_MAX_LENGTH",
                                    color = AdminMutedText,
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
                            focusedBorderColor = HomeOrange.copy(alpha = 0.72f),
                            unfocusedBorderColor = AdminSubtleBorder,
                            errorBorderColor = KuyError,
                            focusedContainerColor = AdminSurfaceTonal,
                            unfocusedContainerColor = AdminSurfaceTonal,
                            errorContainerColor = AdminSurfaceTonal,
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

                    Spacer(Modifier.height(16.dp))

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
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                        ) {
                            Text(
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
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
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SampleBusinessNameModerationRequests = listOf(
    BusinessNameChangeRequest(
        id = "bnr_1",
        userId = "uid_biz_1",
        userDisplayName = "Budi Santoso",
        currentBusinessName = "BolaKuy Sport Club",
        requestedBusinessName = "BolaKuy Arena Medan",
        reason = "Rebranding nama resmi arena setelah penambahan lapangan mini soccer.",
        status = BusinessNameRequestStatus.PENDING,
        createdAtMillis = 1_795_000_000_000L,
        updatedAtMillis = 1_795_000_000_000L,
    ),
    BusinessNameChangeRequest(
        id = "bnr_2",
        userId = "uid_biz_2",
        userDisplayName = "Siti Rahmawati",
        currentBusinessName = "Shuttle Hall USU",
        requestedBusinessName = "Medan Shuttle Center",
        reason = "",
        status = BusinessNameRequestStatus.PENDING,
        createdAtMillis = 1_794_800_000_000L,
        updatedAtMillis = 1_794_800_000_000L,
    ),
    BusinessNameChangeRequest(
        id = "bnr_3",
        userId = "uid_biz_3",
        userDisplayName = "Andi Pratama",
        currentBusinessName = "FitZone Studio",
        requestedBusinessName = "FitZone Wellness Hub",
        reason = "Penyesuaian nama resmi badan usaha.",
        status = BusinessNameRequestStatus.APPROVED,
        reviewedByUid = "uid_admin_1",
        reviewedByName = "Admin OlahragaKuy",
        createdAtMillis = 1_794_400_000_000L,
        updatedAtMillis = 1_794_500_000_000L,
    ),
    BusinessNameChangeRequest(
        id = "bnr_4",
        userId = "uid_biz_4",
        userDisplayName = "Rina Wijaya",
        currentBusinessName = "Court 88",
        requestedBusinessName = "Promo Gratis 100%",
        reason = "Ingin menarik lebih banyak pengunjung.",
        status = BusinessNameRequestStatus.REJECTED,
        rejectionReason = "Nama bisnis harus mencerminkan identitas usaha, bukan kalimat promosi.",
        reviewedByUid = "uid_admin_1",
        reviewedByName = "Admin OlahragaKuy",
        createdAtMillis = 1_794_100_000_000L,
        updatedAtMillis = 1_794_200_000_000L,
    ),
)

@Preview(
    name = "Admin Ubah Nama Bisnis - Berisi (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminBusinessNameModerationScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = SampleBusinessNameModerationRequests,
        )
    }
}

@Preview(
    name = "Business Name Requests - All Statuses (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminBusinessNameModerationScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = SampleBusinessNameModerationRequests,
            initialStatusFilter = BusinessNameFilterStatus.ALL,
        )
    }
}

@Preview(
    name = "Admin Ubah Nama Bisnis - Kosong Terfilter (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminBusinessNameModerationEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = SampleBusinessNameModerationRequests,
            initialSearchQuery = "tidak-ada",
        )
    }
}

@Preview(
    name = "Business Name Requests - Empty (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminBusinessNameModerationEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = emptyList(),
        )
    }
}
