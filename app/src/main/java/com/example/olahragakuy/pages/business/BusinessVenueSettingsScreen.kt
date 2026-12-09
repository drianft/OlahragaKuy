package com.example.olahragakuy.pages.business

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.posts.currentUserOrNull
import com.example.olahragakuy.pages.venuefinder.SampleVenueLocationRequests
import com.example.olahragakuy.pages.venuefinder.VenueLocationRequestUiModel
import com.example.olahragakuy.pages.venuefinder.observeAllActiveVenuesForAdmin
import com.example.olahragakuy.pages.venuefinder.observeAllVenueHistoriesForAdmin
import com.example.olahragakuy.pages.venuefinder.observePendingVenueClaims
import com.example.olahragakuy.pages.venuefinder.observePendingVenueRequests
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.FirebaseFirestore

private val HubCardStart = Color(0xFF244872)
private val HubCardEnd = Color(0xFF142B45)
private val AdminPendingBadgeRed = Color(0xFFEF4444)

/** Sub-layar internal di dalam hub `Venue Settings` / `Kelola Venue` agar navigasi cukup 1 route. */
enum class BusinessSettingsSubScreen {
    HUB,
    MANAGED_LIST,
    MANAGED_DETAIL,
    SUBMISSION_LIST,
    SUBMISSION_FORM,
    SUBMISSION_DETAIL,
    ADMIN_MODERATION_LIST,
    ADMIN_MODERATION_DETAIL,
    ADMIN_CLAIM_DETAIL,
    HISTORY,
}

/**
 * Hub terpadu **`Venue Settings`** (Akun Bisnis) / **`Kelola Venue`** (Admin).
 * - Mode Bisnis (`isAdmin == false`): mengamati `venues` milik sendiri, `venue_claim_requests`
 *   milik sendiri, & `venue_histories` milik sendiri.
 * - Mode Admin (`isAdmin == true`): mengamati seluruh venue aktif, antrean `Permintaan Lokasi`
 *   (lokasi/edit & klaim lokasi), dan seluruh `venue_histories` moderasi secara real-time,
 *   serta mengelola navigasi internal & [BackHandler].
 */
@Composable
fun BusinessVenueSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    initialSubScreen: BusinessSettingsSubScreen = BusinessSettingsSubScreen.HUB,
    previewVenues: List<BusinessVenueItem>? = null,
    previewHistories: List<VenueHistoryItem>? = null,
    previewPendingRequests: List<VenueLocationRequestUiModel>? = null,
    previewPendingClaims: List<VenueClaimRequestItem>? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val currentUid = currentUser?.uid.orEmpty()

    var subScreen by rememberSaveable { mutableStateOf(initialSubScreen) }
    var selectedVenueId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingVenueId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedPendingRequestId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAdminClaimId by rememberSaveable { mutableStateOf<String?>(null) }
    var adminModerationTab by rememberSaveable { mutableIntStateOf(0) }
    var formReturnSubScreen by rememberSaveable {
        mutableStateOf(
            if (isAdmin) BusinessSettingsSubScreen.MANAGED_LIST else BusinessSettingsSubScreen.SUBMISSION_LIST,
        )
    }

    var ownedVenues by remember {
        mutableStateOf(if (isPreview) previewVenues ?: SampleBusinessVenues else emptyList())
    }
    var isLoadingVenues by remember { mutableStateOf(!isPreview) }
    var venuesError by remember { mutableStateOf<String?>(null) }
    var venuesRetryNonce by remember { mutableIntStateOf(0) }

    var pendingRequests by remember {
        mutableStateOf(
            if (isPreview && isAdmin) {
                previewPendingRequests ?: SampleVenueLocationRequests
            } else {
                emptyList()
            },
        )
    }
    var isLoadingPendingRequests by remember { mutableStateOf(!isPreview && isAdmin) }
    var pendingRequestsError by remember { mutableStateOf<String?>(null) }
    var pendingRequestsRetryNonce by remember { mutableIntStateOf(0) }

    var pendingAdminClaims by remember {
        mutableStateOf(
            if (isPreview && isAdmin) {
                previewPendingClaims ?: SampleVenueClaimRequests.filter {
                    it.status == VenueClaimRequestStatus.PENDING
                }
            } else {
                emptyList()
            },
        )
    }
    var myClaims by remember {
        mutableStateOf(
            if (isPreview && !isAdmin) {
                previewPendingClaims ?: SampleVenueClaimRequests
            } else {
                emptyList()
            },
        )
    }
    var currentBusinessName by remember {
        mutableStateOf(if (isPreview && !isAdmin) "Cikal Sport Management" else "")
    }
    var isLoadingClaims by remember { mutableStateOf(!isPreview) }
    var claimsError by remember { mutableStateOf<String?>(null) }
    var claimsRetryNonce by remember { mutableIntStateOf(0) }

    var histories by remember {
        mutableStateOf(if (isPreview) previewHistories ?: SampleVenueHistories else emptyList())
    }
    var isLoadingHistories by remember { mutableStateOf(!isPreview) }
    var historiesError by remember { mutableStateOf<String?>(null) }
    var historiesRetryNonce by remember { mutableIntStateOf(0) }

    DisposableEffect(
        currentUid,
        isAdmin,
        venuesRetryNonce,
        pendingRequestsRetryNonce,
        claimsRetryNonce,
        historiesRetryNonce,
        isPreview,
    ) {
        if (isPreview) {
            onDispose { }
        } else if (currentUid.isBlank()) {
            ownedVenues = emptyList()
            pendingRequests = emptyList()
            pendingAdminClaims = emptyList()
            myClaims = emptyList()
            currentBusinessName = ""
            histories = emptyList()
            isLoadingVenues = false
            isLoadingPendingRequests = false
            isLoadingClaims = false
            isLoadingHistories = false
            val sessionError = AppStringsProvider.get(context).business.repoSessionExpired
            venuesError = sessionError
            pendingRequestsError = if (isAdmin) sessionError else null
            claimsError = sessionError
            historiesError = sessionError
            onDispose { }
        } else if (isAdmin) {
            val resolvedLanguage = AppLanguageHolder.resolve(context)
            myClaims = emptyList()
            currentBusinessName = ""

            isLoadingVenues = true
            venuesError = null
            val activeVenuesReg = observeAllActiveVenuesForAdmin(
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    ownedVenues = items
                    isLoadingVenues = false
                    venuesError = null
                },
                onError = { message ->
                    isLoadingVenues = false
                    venuesError = message
                },
                language = resolvedLanguage,
            )

            isLoadingPendingRequests = true
            pendingRequestsError = null
            val pendingRequestsReg = observePendingVenueRequests(
                refreshRegistry = refreshRegistry,
                onResult = { items ->
                    pendingRequests = items
                    isLoadingPendingRequests = false
                    pendingRequestsError = null
                },
                onError = { message ->
                    isLoadingPendingRequests = false
                    pendingRequestsError = message
                },
                language = resolvedLanguage,
            )

            isLoadingClaims = true
            claimsError = null
            val pendingClaimsReg = observePendingVenueClaims(
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    pendingAdminClaims = items
                    isLoadingClaims = false
                    claimsError = null
                },
                onError = { message ->
                    isLoadingClaims = false
                    claimsError = message
                },
                language = resolvedLanguage,
            )

            isLoadingHistories = true
            historiesError = null
            val historiesReg = observeAllVenueHistoriesForAdmin(
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    histories = items
                    isLoadingHistories = false
                    historiesError = null
                },
                onError = { message ->
                    isLoadingHistories = false
                    historiesError = message
                },
                language = resolvedLanguage,
            )

            onDispose {
                activeVenuesReg?.remove()
                pendingRequestsReg?.remove()
                pendingClaimsReg?.remove()
                historiesReg?.remove()
            }
        } else {
            val resolvedLanguage = AppLanguageHolder.resolve(context)
            pendingRequests = emptyList()
            pendingAdminClaims = emptyList()
            isLoadingPendingRequests = false
            pendingRequestsError = null

            isLoadingVenues = true
            venuesError = null
            val ownedVenuesReg = observeOwnedBusinessVenues(
                ownerUid = currentUid,
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    ownedVenues = items
                    isLoadingVenues = false
                    venuesError = null
                },
                onError = { message ->
                    isLoadingVenues = false
                    venuesError = message
                },
                language = resolvedLanguage,
            )

            isLoadingClaims = true
            claimsError = null
            val myClaimsReg = observeMyVenueClaims(
                claimantUid = currentUid,
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    myClaims = items
                    isLoadingClaims = false
                    claimsError = null
                },
                onError = { message ->
                    isLoadingClaims = false
                    claimsError = message
                },
                language = resolvedLanguage,
            )

            val userProfileReg = FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUid)
                .addRefreshableSnapshotListener(refreshRegistry) { doc, error ->
                    if (error == null && doc != null && doc.exists()) {
                        currentBusinessName = doc.getString("businessName").orEmpty().trim()
                    }
                }

            isLoadingHistories = true
            historiesError = null
            val historiesReg = observeVenueHistories(
                ownerUid = currentUid,
                refreshRegistry = refreshRegistry,
                onUpdate = { items ->
                    histories = items
                    isLoadingHistories = false
                    historiesError = null
                },
                onError = { message ->
                    isLoadingHistories = false
                    historiesError = message
                },
                language = resolvedLanguage,
            )

            onDispose {
                ownedVenuesReg?.remove()
                myClaimsReg?.remove()
                userProfileReg.remove()
                historiesReg?.remove()
            }
        }
    }

    val activeVenues = remember(ownedVenues) { filterApprovedActiveVenues(ownedVenues) }
    val pendingOrRejectedVenues = remember(ownedVenues) { filterPendingOrRejectedVenues(ownedVenues) }
    val pendingMyClaimsCount = remember(myClaims) { countPendingVenueClaims(myClaims) }
    val selectedManagedVenue = remember(activeVenues, selectedVenueId) {
        activeVenues.firstOrNull { it.id == selectedVenueId }
    }
    val selectedSubmissionVenue = remember(pendingOrRejectedVenues, selectedVenueId) {
        pendingOrRejectedVenues.firstOrNull { it.id == selectedVenueId }
    }
    val selectedPendingRequest = remember(pendingRequests, selectedPendingRequestId) {
        pendingRequests.firstOrNull { it.id == selectedPendingRequestId }
    }
    val selectedAdminClaim = remember(pendingAdminClaims, selectedAdminClaimId) {
        pendingAdminClaims.firstOrNull { it.id == selectedAdminClaimId }
    }
    val editingVenue = remember(ownedVenues, editingVenueId) {
        ownedVenues.firstOrNull { it.id == editingVenueId }
    }

    // Jika item yang sedang dilihat di detail sudah tidak ada (misal dihapus/dipindah status),
    // kembalikan ke daftar terkait agar layar tidak kosong.
    LaunchedEffect(subScreen, selectedManagedVenue, isLoadingVenues) {
        if (!isLoadingVenues &&
            subScreen == BusinessSettingsSubScreen.MANAGED_DETAIL &&
            selectedManagedVenue == null
        ) {
            subScreen = BusinessSettingsSubScreen.MANAGED_LIST
        }
    }

    LaunchedEffect(subScreen, selectedSubmissionVenue, isLoadingVenues) {
        if (!isLoadingVenues &&
            subScreen == BusinessSettingsSubScreen.SUBMISSION_DETAIL &&
            selectedSubmissionVenue == null
        ) {
            subScreen = BusinessSettingsSubScreen.SUBMISSION_LIST
        }
    }

    LaunchedEffect(subScreen, selectedPendingRequest, isLoadingPendingRequests) {
        if (!isLoadingPendingRequests &&
            subScreen == BusinessSettingsSubScreen.ADMIN_MODERATION_DETAIL &&
            selectedPendingRequest == null
        ) {
            subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
        }
    }

    LaunchedEffect(subScreen, selectedAdminClaim, isLoadingClaims) {
        if (!isLoadingClaims &&
            subScreen == BusinessSettingsSubScreen.ADMIN_CLAIM_DETAIL &&
            selectedAdminClaim == null
        ) {
            adminModerationTab = 1
            subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
        }
    }

    val handleInternalBack: () -> Unit = {
        when (subScreen) {
            BusinessSettingsSubScreen.HUB -> onBack()
            BusinessSettingsSubScreen.MANAGED_LIST -> subScreen = BusinessSettingsSubScreen.HUB
            BusinessSettingsSubScreen.MANAGED_DETAIL -> {
                selectedVenueId = null
                subScreen = BusinessSettingsSubScreen.MANAGED_LIST
            }
            BusinessSettingsSubScreen.SUBMISSION_LIST -> subScreen = BusinessSettingsSubScreen.HUB
            BusinessSettingsSubScreen.SUBMISSION_DETAIL -> {
                selectedVenueId = null
                subScreen = BusinessSettingsSubScreen.SUBMISSION_LIST
            }
            BusinessSettingsSubScreen.SUBMISSION_FORM -> {
                editingVenueId = null
                subScreen = formReturnSubScreen
            }
            BusinessSettingsSubScreen.ADMIN_MODERATION_LIST -> {
                adminModerationTab = 0
                subScreen = BusinessSettingsSubScreen.HUB
            }
            BusinessSettingsSubScreen.ADMIN_MODERATION_DETAIL -> {
                selectedPendingRequestId = null
                adminModerationTab = 0
                subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
            }
            BusinessSettingsSubScreen.ADMIN_CLAIM_DETAIL -> {
                selectedAdminClaimId = null
                adminModerationTab = 1
                subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
            }
            BusinessSettingsSubScreen.HISTORY -> subScreen = BusinessSettingsSubScreen.HUB
        }
    }

    BackHandler(enabled = subScreen != BusinessSettingsSubScreen.HUB) {
        handleInternalBack()
    }

    when (subScreen) {
        BusinessSettingsSubScreen.HUB -> {
            BusinessVenueSettingsHubContent(
                isAdmin = isAdmin,
                submissionCount = pendingOrRejectedVenues.size + pendingMyClaimsCount,
                pendingModerationCount = pendingRequests.size + pendingAdminClaims.size,
                isLoading = isLoadingVenues ||
                    isLoadingHistories ||
                    isLoadingClaims ||
                    (isAdmin && isLoadingPendingRequests),
                errorMessage = venuesError ?: pendingRequestsError ?: claimsError ?: historiesError,
                onRetry = {
                    venuesRetryNonce++
                    pendingRequestsRetryNonce++
                    claimsRetryNonce++
                    historiesRetryNonce++
                },
                onBack = onBack,
                onOpenManagedLocations = { subScreen = BusinessSettingsSubScreen.MANAGED_LIST },
                onOpenSubmissions = {
                    subScreen = if (isAdmin) {
                        BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
                    } else {
                        BusinessSettingsSubScreen.SUBMISSION_LIST
                    }
                },
                onOpenHistory = { subScreen = BusinessSettingsSubScreen.HISTORY },
                modifier = modifier,
            )
        }

        BusinessSettingsSubScreen.MANAGED_LIST -> {
            BusinessManagedVenuesScreen(
                venues = ownedVenues,
                isLoading = isLoadingVenues,
                errorMessage = venuesError,
                onRetry = { venuesRetryNonce++ },
                onBack = handleInternalBack,
                onSelectVenue = { venue ->
                    selectedVenueId = venue.id
                    subScreen = BusinessSettingsSubScreen.MANAGED_DETAIL
                },
                isAdmin = isAdmin,
                onAddVenueClick = if (isAdmin) {
                    {
                        editingVenueId = null
                        formReturnSubScreen = BusinessSettingsSubScreen.MANAGED_LIST
                        subScreen = BusinessSettingsSubScreen.SUBMISSION_FORM
                    }
                } else {
                    null
                },
                modifier = modifier,
            )
        }

        BusinessSettingsSubScreen.MANAGED_DETAIL -> {
            val venue = selectedManagedVenue
            if (venue != null) {
                BusinessManagedVenueDetailScreen(
                    venue = venue,
                    isAdmin = isAdmin,
                    onBack = handleInternalBack,
                    onEditVenue = { target ->
                        editingVenueId = target.id
                        formReturnSubScreen = BusinessSettingsSubScreen.MANAGED_DETAIL
                        subScreen = BusinessSettingsSubScreen.SUBMISSION_FORM
                    },
                    onVenueDeleted = {
                        selectedVenueId = null
                        subScreen = BusinessSettingsSubScreen.MANAGED_LIST
                    },
                    modifier = modifier,
                )
            }
        }

        BusinessSettingsSubScreen.SUBMISSION_LIST -> {
            BusinessSubmissionListScreen(
                venues = ownedVenues,
                isLoading = isLoadingVenues,
                errorMessage = venuesError,
                onRetry = { venuesRetryNonce++ },
                onBack = handleInternalBack,
                onAddNewLocation = {
                    editingVenueId = null
                    formReturnSubScreen = BusinessSettingsSubScreen.SUBMISSION_LIST
                    subScreen = BusinessSettingsSubScreen.SUBMISSION_FORM
                },
                onSelectSubmission = { submission ->
                    selectedVenueId = submission.id
                    subScreen = BusinessSettingsSubScreen.SUBMISSION_DETAIL
                },
                claims = myClaims,
                isClaimsLoading = isLoadingClaims,
                claimsErrorMessage = claimsError,
                onRetryClaims = { claimsRetryNonce++ },
                currentBusinessName = currentBusinessName,
                modifier = modifier,
            )
        }

        BusinessSettingsSubScreen.SUBMISSION_FORM -> {
            BusinessVenueFormScreen(
                editingVenue = editingVenue,
                isAdmin = isAdmin,
                onBack = handleInternalBack,
                onSubmitted = {
                    editingVenueId = null
                    selectedVenueId = null
                    subScreen = if (isAdmin) {
                        BusinessSettingsSubScreen.MANAGED_LIST
                    } else {
                        BusinessSettingsSubScreen.SUBMISSION_LIST
                    }
                },
                modifier = modifier,
            )
        }

        BusinessSettingsSubScreen.SUBMISSION_DETAIL -> {
            val venue = selectedSubmissionVenue
            if (venue != null) {
                BusinessSubmissionDetailScreen(
                    venue = venue,
                    onBack = handleInternalBack,
                    onEditAndResubmit = { target ->
                        editingVenueId = target.id
                        formReturnSubScreen = BusinessSettingsSubScreen.SUBMISSION_DETAIL
                        subScreen = BusinessSettingsSubScreen.SUBMISSION_FORM
                    },
                    onCancelled = {
                        selectedVenueId = null
                        subScreen = BusinessSettingsSubScreen.SUBMISSION_LIST
                    },
                    modifier = modifier,
                )
            }
        }

        BusinessSettingsSubScreen.ADMIN_MODERATION_LIST -> {
            AdminVenueModerationListScreen(
                pendingRequests = pendingRequests,
                isLoading = isLoadingPendingRequests,
                errorMessage = pendingRequestsError,
                onRetry = { pendingRequestsRetryNonce++ },
                onBack = handleInternalBack,
                onSelectRequest = { request ->
                    adminModerationTab = 0
                    selectedPendingRequestId = request.id
                    subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_DETAIL
                },
                pendingClaims = pendingAdminClaims,
                isClaimsLoading = isLoadingClaims,
                claimsErrorMessage = claimsError,
                onRetryClaims = { claimsRetryNonce++ },
                onSelectClaim = { claim ->
                    adminModerationTab = 1
                    selectedAdminClaimId = claim.id
                    subScreen = BusinessSettingsSubScreen.ADMIN_CLAIM_DETAIL
                },
                initialSelectedTab = adminModerationTab,
                modifier = modifier,
            )
        }

        BusinessSettingsSubScreen.ADMIN_MODERATION_DETAIL -> {
            val request = selectedPendingRequest
            if (request != null) {
                AdminVenueModerationDetailScreen(
                    request = request,
                    onBack = handleInternalBack,
                    onModerationCompleted = {
                        selectedPendingRequestId = null
                        adminModerationTab = 0
                        subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
                    },
                    modifier = modifier,
                )
            }
        }

        BusinessSettingsSubScreen.ADMIN_CLAIM_DETAIL -> {
            val claim = selectedAdminClaim
            if (claim != null) {
                AdminVenueClaimDetailScreen(
                    claim = claim,
                    onBack = handleInternalBack,
                    onModerationCompleted = {
                        selectedAdminClaimId = null
                        adminModerationTab = 1
                        subScreen = BusinessSettingsSubScreen.ADMIN_MODERATION_LIST
                    },
                    modifier = modifier,
                )
            }
        }

        BusinessSettingsSubScreen.HISTORY -> {
            BusinessHistoryScreen(
                histories = histories,
                isLoading = isLoadingHistories,
                errorMessage = historiesError,
                onRetry = { historiesRetryNonce++ },
                onBack = handleInternalBack,
                isAdmin = isAdmin,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun BusinessVenueSettingsHubContent(
    isAdmin: Boolean,
    submissionCount: Int,
    pendingModerationCount: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenManagedLocations: () -> Unit,
    onOpenSubmissions: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = if (isAdmin) {
                strings.business.manageLocationsTitle
            } else {
                strings.business.venueSettingsTitle
            },
            onBackClick = onBack,
            containerColor = HomeNavy,
            showDivider = true,
            actions = {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = if (isAdmin) {
                    if (language == AppLanguage.EN) {
                        "Manage all active sports venues, review submissions, and track moderation history"
                    } else {
                        "Kelola seluruh lokasi olahraga aktif, tinjau pengajuan, dan pantau riwayat moderasi"
                    }
                } else {
                    if (language == AppLanguage.EN) {
                        "Manage your business sports venues on the OlahragaKuy map"
                    } else {
                        "Kelola lokasi olahraga bisnis Anda di peta OlahragaKuy"
                    }
                },
                color = HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 13.5.sp,
            )

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = KuyError.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, KuyError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = errorMessage,
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetry) {
                        Text(
                            text = strings.common.retry,
                            color = HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (isAdmin) {
                VenueSettingsMenuCard(
                    icon = Icons.Rounded.EditLocationAlt,
                    title = strings.business.hubManageAndAddVenuesTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "Manage all active venues on the map and publish new venues right away."
                    } else {
                        "Kelola seluruh lokasi aktif di peta & tambah lokasi baru langsung aktif."
                    },
                    badgeCount = null,
                    accentColor = HomeOrange,
                    onClick = onOpenManagedLocations,
                )

                VenueSettingsMenuCard(
                    icon = Icons.AutoMirrored.Rounded.FactCheck,
                    title = strings.business.hubAdminRequestsTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "Review, approve, or reject venue and claim requests from business accounts."
                    } else {
                        "Tinjau, setujui (ACC), atau tolak pengajuan lokasi dari akun bisnis."
                    },
                    badgeCount = pendingModerationCount.takeIf { it > 0 },
                    accentColor = HomeOrange,
                    activeBadgeColor = AdminPendingBadgeRed,
                    onClick = onOpenSubmissions,
                )

                VenueSettingsMenuCard(
                    icon = Icons.Rounded.History,
                    title = strings.business.hubModerationHistoryTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "Complete log of moderation actions, approvals, and venue updates."
                    } else {
                        "Riwayat seluruh aktivitas moderasi, persetujuan, dan CRUD lokasi."
                    },
                    badgeCount = null,
                    accentColor = Color.White,
                    onClick = onOpenHistory,
                )
            } else {
                VenueSettingsMenuCard(
                    icon = Icons.Rounded.EditLocationAlt,
                    title = strings.business.hubManageVenuesTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "View, edit, or deactivate venues currently active on the map."
                    } else {
                        "Lihat, ubah, atau nonaktifkan lokasi yang sudah aktif di peta."
                    },
                    badgeCount = null,
                    accentColor = HomeOrange,
                    onClick = onOpenManagedLocations,
                )

                VenueSettingsMenuCard(
                    icon = Icons.Rounded.AddLocationAlt,
                    title = strings.business.hubSubmissionsTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "Submit new sports venues or track Admin approval status."
                    } else {
                        "Ajukan lokasi olahraga baru atau pantau status persetujuan Admin."
                    },
                    badgeCount = submissionCount.takeIf { it > 0 },
                    accentColor = HomeOrange,
                    onClick = onOpenSubmissions,
                )

                VenueSettingsMenuCard(
                    icon = Icons.Rounded.History,
                    title = strings.business.hubSubmissionHistoryTitle,
                    subtitle = if (language == AppLanguage.EN) {
                        "Chronological record of all submissions, approvals, and updates."
                    } else {
                        "Catatan kronologis seluruh pengajuan, persetujuan, dan perubahan."
                    },
                    badgeCount = null,
                    accentColor = Color.White,
                    onClick = onOpenHistory,
                )
            }
        }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun VenueSettingsMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeCount: Int? = null,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeBadgeColor: Color = HomeOrange,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(HubCardStart, HubCardEnd),
                ),
            )
            .border(1.2.dp, HomeBlue, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                    if (badgeCount != null && badgeCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = activeBadgeColor,
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    text = subtitle,
                    color = KuyText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Preview(name = "Venue Settings Hub - Business (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueSettingsScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessVenueSettingsScreen(
            onBack = {},
            previewVenues = SampleBusinessVenues,
            previewHistories = SampleVenueHistories,
            previewPendingClaims = SampleVenueClaimRequests,
        )
    }
}

@Preview(name = "Venue Settings Hub - Business (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueSettingsScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessVenueSettingsScreen(
            onBack = {},
            previewVenues = SampleBusinessVenues,
            previewHistories = SampleVenueHistories,
            previewPendingClaims = SampleVenueClaimRequests,
        )
    }
}

@Preview(name = "Kelola Lokasi Hub - Admin (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueSettingsAdminPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessVenueSettingsScreen(
            onBack = {},
            isAdmin = true,
            previewVenues = SampleBusinessVenues,
            previewHistories = SampleVenueHistories,
            previewPendingRequests = SampleVenueLocationRequests,
            previewPendingClaims = SampleVenueClaimRequests.filter {
                it.status == VenueClaimRequestStatus.PENDING
            },
        )
    }
}

@Preview(name = "Manage Venues Hub - Admin (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueSettingsAdminEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessVenueSettingsScreen(
            onBack = {},
            isAdmin = true,
            previewVenues = SampleBusinessVenues,
            previewHistories = SampleVenueHistories,
            previewPendingRequests = SampleVenueLocationRequests,
            previewPendingClaims = SampleVenueClaimRequests.filter {
                it.status == VenueClaimRequestStatus.PENDING
            },
        )
    }
}
