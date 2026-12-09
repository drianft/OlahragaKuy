package com.example.olahragakuy.pages.business

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.pages.venuefinder.DefaultUsuCoordinate
import com.example.olahragakuy.pages.venuefinder.GeoCoordinate
import com.example.olahragakuy.pages.venuefinder.VENUE_DESCRIPTION_MAX_CHARS
import com.example.olahragakuy.pages.venuefinder.VENUE_DESCRIPTION_MAX_WORDS
import com.example.olahragakuy.pages.venuefinder.VenueOperatingHoursPresets
import com.example.olahragakuy.pages.venuefinder.countVenueDescriptionWords
import com.example.olahragakuy.pages.venuefinder.createAdminVenueDirect
import com.example.olahragakuy.pages.venuefinder.formatOperatingHoursRange
import com.example.olahragakuy.pages.venuefinder.isValidOperatingHoursRange
import com.example.olahragakuy.pages.venuefinder.isVenueDescriptionWithinLimit
import com.example.olahragakuy.pages.venuefinder.localizedOperatingHoursLabel
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.pages.venuefinder.normalizeOperatingHours
import com.example.olahragakuy.pages.venuefinder.parseOperatingHoursRange
import com.example.olahragakuy.pages.venuefinder.updateAdminVenueDirect
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.business
import com.example.olahragakuy.ui.i18n.businessVenueUi
import com.example.olahragakuy.ui.i18n.common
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

private val SubmissionCardStart = Color(0xFF1E3B5C)
private val SubmissionCardEnd = Color(0xFF122740)
private val PendingStatusAmber = Color(0xFFFBBF24)
private val RejectedStatusRed = Color(0xFFF87171)
private val CancelRequestRed = Color(0xFFE53935)
private val DialogSurfaceNavy = Color(0xFF162D48)

/**
 * Layar **`Pengajuan Lokasi`**:
 * menampilkan 2 tab simetris:
 * 1. **`Lokasi & Edit`** — daftar pengajuan venue berstatus `PENDING`/`REJECTED` serta draft
 *    `pendingEdit` beserta kartu penuh berborder oranye **`+ Tambah Lokasi`**.
 * 2. **`Klaim Lokasi`** — daftar pengajuan klaim kepemilikan venue oleh akun bisnis.
 */
@Composable
fun BusinessSubmissionListScreen(
    venues: List<BusinessVenueItem>,
    onBack: () -> Unit,
    onAddNewLocation: () -> Unit,
    onSelectSubmission: (BusinessVenueItem) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    claims: List<VenueClaimRequestItem> = emptyList(),
    isClaimsLoading: Boolean = false,
    claimsErrorMessage: String? = null,
    onRetryClaims: () -> Unit = {},
    currentBusinessName: String = "",
    initialSelectedTab: Int = 0,
) {
    val strings = LocalAppStrings.current
    val submissions = remember(venues) { filterPendingOrRejectedVenues(venues) }
    val pendingClaimsCount = remember(claims) { countPendingVenueClaims(claims) }
    var selectedTab by rememberSaveable { mutableIntStateOf(initialSelectedTab.coerceIn(0, 1)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = strings.business.hubSubmissionsTitle,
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
                text = if (selectedTab == 0) {
                    if (submissions.isEmpty()) {
                        strings.businessVenueUi.submissionSubtitleEmpty
                    } else {
                        strings.businessVenueUi.formatSubmissionCount(submissions.size)
                    }
                } else {
                    if (pendingClaimsCount == 0) {
                        strings.businessVenueUi.claimSubtitleEmpty
                    } else {
                        strings.businessVenueUi.formatClaimPendingCount(pendingClaimsCount)
                    }
                },
                color = HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 13.sp,
            )

        Spacer(Modifier.height(14.dp))

        BusinessSubmissionTwoTabBar(
            selectedTab = selectedTab,
            venueSubmissionCount = submissions.size,
            pendingClaimCount = pendingClaimsCount,
            onSelectTab = { selectedTab = it },
        )

        Spacer(Modifier.height(16.dp))

        if (selectedTab == 0) {
            // Kartu penuh bergaris tepi oranye "+ Tambah Lokasi" sesuai desain Figma
            AddLocationBannerButton(onClick = onAddNewLocation)

            Spacer(Modifier.height(16.dp))

            when {
                isLoading && submissions.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }

                !errorMessage.isNullOrBlank() && submissions.isEmpty() -> {
                    SubmissionErrorState(
                        message = errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }

                submissions.isEmpty() -> {
                    SubmissionEmptyState(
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
                            items = submissions,
                            key = { it.id },
                        ) { submission ->
                            SubmissionItemCard(
                                venue = submission,
                                onClick = { onSelectSubmission(submission) },
                            )
                        }
                    }
                }
            }
        } else {
            BusinessVenueClaimsTabContent(
                claims = claims,
                currentBusinessName = currentBusinessName,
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
private fun BusinessSubmissionTwoTabBar(
    selectedTab: Int,
    venueSubmissionCount: Int,
    pendingClaimCount: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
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
            BusinessSubmissionTabPill(
                title = strings.business.tabVenuesAndEdits,
                count = venueSubmissionCount,
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f),
            )
            BusinessSubmissionTabPill(
                title = strings.business.tabVenueClaims,
                count = pendingClaimCount,
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BusinessSubmissionTabPill(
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
                        HomeOrange.copy(alpha = 0.22f)
                    },
                ) {
                    Text(
                        text = if (count > 99) "99+" else count.toString(),
                        color = if (selected) Color.White else HomeOrange,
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
internal fun AddLocationBannerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = HomeOrange.copy(alpha = 0.12f),
        border = BorderStroke(1.6.dp, HomeOrange),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.businessVenueUi.addLocationButton,
                color = HomeOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
            )
        }
    }
}

@Composable
private fun SubmissionItemCard(
    venue: BusinessVenueItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val isActiveEdit = venue.isActiveWithPendingEdit || venue.isActiveWithRejectedEdit
    val draft = if (isActiveEdit) venue.pendingEdit else null
    val isRejected = if (isActiveEdit) {
        venue.isActiveWithRejectedEdit
    } else {
        venue.approvalStatus == BusinessVenueApprovalStatus.REJECTED
    }
    val statusLabel = when {
        isActiveEdit && isRejected -> strings.businessVenueUi.rejectedEditBadge
        isActiveEdit -> strings.business.editRequestBadge
        isRejected -> strings.businessVenueUi.statusRejectedByAdmin
        else -> strings.business.statusPending
    }
    val statusColor = when {
        isRejected -> RejectedStatusRed
        isActiveEdit -> HomeOrange
        else -> PendingStatusAmber
    }
    val displayName = draft?.name?.ifBlank { venue.name } ?: venue.name
    val displayCategory = draft?.sportCategory?.ifBlank { venue.sportCategory } ?: venue.sportCategory
    val displayDescription = draft?.shortDescription?.ifBlank { draft.description }
        ?: venue.shortDescription.ifBlank { venue.description }
    val displayImageUrl = draft?.imageUrl ?: venue.imageUrl
    val displayRejectionReason = if (isActiveEdit) {
        venue.pendingEditRejectionReason
    } else {
        venue.rejectionReason
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(SubmissionCardStart, SubmissionCardEnd),
                ),
            )
            .border(
                width = 1.dp,
                color = if (isRejected) RejectedStatusRed.copy(alpha = 0.55f) else HomeBlue,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BusinessVenueThumbnail(
                imageUrl = displayImageUrl,
                contentDescription = displayName,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )

            Spacer(Modifier.width(12.dp))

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
                        text = displayName,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    SubmissionStatusPill(label = statusLabel, accentColor = statusColor)
                }

                Text(
                    text = localizedVenueCategoryLabel(displayCategory, strings),
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = displayDescription,
                    color = KuyText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isRejected && displayRejectionReason.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RejectedStatusRed.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, RejectedStatusRed.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = RejectedStatusRed,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(15.dp),
                    )
                    Text(
                        text = strings.businessVenueUi.formatRejectionReasonPrefix(displayRejectionReason),
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmissionStatusPill(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.75f)),
    ) {
        Text(
            text = label,
            color = accentColor,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
        )
    }
}

private enum class OperatingHoursPickerTarget {
    OPEN,
    CLOSE,
}

/**
 * Form **`Tambah Lokasi`** (`editingVenue == null`) dan **`Edit Lokasi`** (`editingVenue != null`)
 * yang digunakan bersama oleh Akun Bisnis (pengajuan moderasi) dan Admin (`isAdmin = true`,
 * langsung aktif tanpa antrean pending):
 * - Jam operasional berbasis 3 preset cepat + chip `"Atur Jam"` (Material 3 TimePicker 24-jam).
 * - Edit venue aktif oleh Akun Bisnis memakai alur draft `pendingEdit` (venue asli tetap aktif).
 * - Validasi penuh melalui [validateBusinessVenueForm] dan upload foto via [uploadBusinessVenuePhoto].
 */
@Composable
fun BusinessVenueFormScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    editingVenue: BusinessVenueItem? = null,
    isAdmin: Boolean = false,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val isEditMode = editingVenue != null
    val isEditingActiveVenue = !isAdmin &&
        editingVenue != null &&
        editingVenue.isActive &&
        editingVenue.approvalStatus == BusinessVenueApprovalStatus.APPROVED
    val activeEditDraft = if (isEditingActiveVenue) editingVenue.pendingEdit else null

    val initialName = activeEditDraft?.name ?: editingVenue?.name.orEmpty()
    val initialRawCategory = activeEditDraft?.sportCategory ?: editingVenue?.sportCategory.orEmpty()
    val initialHoursRaw = activeEditDraft?.operatingHours ?: editingVenue?.operatingHours.orEmpty()
    val initialNormalizedHours = normalizeOperatingHours(initialHoursRaw)
    val matchedInitialPreset = VenueOperatingHoursPresets.firstOrNull {
        it.equals(initialNormalizedHours, ignoreCase = true)
    }
    val parsedInitialRange = if (matchedInitialPreset == null) {
        parseOperatingHoursRange(initialNormalizedHours)
    } else {
        null
    }
    val initialDescription = activeEditDraft?.description ?: editingVenue?.description.orEmpty()
    val initialAddress = activeEditDraft?.address ?: editingVenue?.address.orEmpty()
    val initialLat = activeEditDraft?.latitude ?: editingVenue?.latitude
    val initialLng = activeEditDraft?.longitude ?: editingVenue?.longitude
    val initialPhotoUrl = activeEditDraft?.imageUrl ?: editingVenue?.imageUrl.orEmpty()

    var name by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialName)
    }
    var sportCategory by rememberSaveable(editingVenue?.id) {
        mutableStateOf(
            if (isSupportedBusinessCategory(initialRawCategory)) {
                canonicalBusinessCategory(initialRawCategory)
            } else {
                ""
            },
        )
    }
    var isCustomHoursMode by rememberSaveable(editingVenue?.id) {
        mutableStateOf(parsedInitialRange != null)
    }
    var openHour by rememberSaveable(editingVenue?.id) {
        mutableIntStateOf(parsedInitialRange?.openHour ?: 8)
    }
    var openMinute by rememberSaveable(editingVenue?.id) {
        mutableIntStateOf(parsedInitialRange?.openMinute ?: 0)
    }
    var closeHour by rememberSaveable(editingVenue?.id) {
        mutableIntStateOf(parsedInitialRange?.closeHour ?: 22)
    }
    var closeMinute by rememberSaveable(editingVenue?.id) {
        mutableIntStateOf(parsedInitialRange?.closeMinute ?: 0)
    }
    var operatingHours by rememberSaveable(editingVenue?.id) {
        mutableStateOf(
            when {
                matchedInitialPreset != null -> matchedInitialPreset
                parsedInitialRange != null -> formatOperatingHoursRange(
                    parsedInitialRange.openHour,
                    parsedInitialRange.openMinute,
                    parsedInitialRange.closeHour,
                    parsedInitialRange.closeMinute,
                )
                else -> ""
            },
        )
    }
    var activeTimePickerTarget by remember { mutableStateOf<OperatingHoursPickerTarget?>(null) }

    var description by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialDescription)
    }
    var address by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialAddress)
    }
    var selectedLat by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialLat)
    }
    var selectedLng by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialLng)
    }
    var uploadedPhotoUrl by rememberSaveable(editingVenue?.id) {
        mutableStateOf(initialPhotoUrl)
    }
    var localPhotoUri by remember(editingVenue?.id) { mutableStateOf<Uri?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var showValidationErrors by rememberSaveable(editingVenue?.id) { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showMapPicker by remember { mutableStateOf(false) }

    val customHoursRangeError = remember(
        isCustomHoursMode,
        openHour,
        openMinute,
        closeHour,
        closeMinute,
        strings,
    ) {
        if (isCustomHoursMode && !isValidOperatingHoursRange(openHour, openMinute, closeHour, closeMinute)) {
            strings.businessVenueUi.errOperatingHoursSameOpenClose
        } else {
            null
        }
    }

    val effectiveOperatingHours = remember(
        isCustomHoursMode,
        operatingHours,
        openHour,
        openMinute,
        closeHour,
        closeMinute,
        customHoursRangeError,
    ) {
        if (isCustomHoursMode) {
            if (customHoursRangeError == null) {
                formatOperatingHoursRange(openHour, openMinute, closeHour, closeMinute)
            } else {
                ""
            }
        } else {
            operatingHours
        }
    }

    val selectedCoordinate = remember(selectedLat, selectedLng) {
        val lat = selectedLat
        val lng = selectedLng
        if (lat != null && lng != null) GeoCoordinate(lat, lng) else null
    }

    val formInput = BusinessVenueFormInput(
        name = name,
        sportCategory = sportCategory,
        description = description,
        address = address,
        coordinate = selectedCoordinate,
        imageUrl = uploadedPhotoUrl,
        hasPendingLocalPhoto = isUploadingPhoto,
        operatingHours = effectiveOperatingHours,
    )
    val validation = remember(formInput, language) {
        validateBusinessVenueForm(
            input = formInput,
            allowPendingLocalPhoto = false,
            language = language,
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        localPhotoUri = uri
        uploadError = null
        submitError = null
        if (isPreview) {
            uploadedPhotoUrl = "https://images.unsplash.com/photo-1575361204480-aadea25e6e68"
            return@rememberLauncherForActivityResult
        }
        isUploadingPhoto = true
        val resolvedLanguage = AppLanguageHolder.resolve(context)
        val resolvedBusinessStrings = AppStringsProvider.get(resolvedLanguage).businessVenueUi
        uploadBusinessVenuePhoto(
            context = context,
            uri = uri,
            onSuccess = { url ->
                uploadedPhotoUrl = url
                isUploadingPhoto = false
                uploadError = null
                Toast.makeText(
                    context,
                    resolvedBusinessStrings.toastPhotoUploaded,
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onError = { message ->
                isUploadingPhoto = false
                uploadError = message
            },
            onWaiting = {
                Toast.makeText(
                    context,
                    resolvedBusinessStrings.toastPhotoUploadWaiting,
                    Toast.LENGTH_SHORT,
                ).show()
            },
            language = resolvedLanguage,
        )
    }

    val pickerTarget = activeTimePickerTarget
    if (pickerTarget != null) {
        val initialHour = if (pickerTarget == OperatingHoursPickerTarget.OPEN) openHour else closeHour
        val initialMinute = if (pickerTarget == OperatingHoursPickerTarget.OPEN) openMinute else closeMinute
        OperatingHoursTimePickerDialog(
            title = if (pickerTarget == OperatingHoursPickerTarget.OPEN) {
                strings.businessVenueUi.timePickerSelectOpenTitle
            } else {
                strings.businessVenueUi.timePickerSelectCloseTitle
            },
            initialHour = initialHour,
            initialMinute = initialMinute,
            onDismiss = { activeTimePickerTarget = null },
            onConfirm = { pickedHour, pickedMinute ->
                if (pickerTarget == OperatingHoursPickerTarget.OPEN) {
                    openHour = pickedHour
                    openMinute = pickedMinute
                } else {
                    closeHour = pickedHour
                    closeMinute = pickedMinute
                }
                isCustomHoursMode = true
                operatingHours = if (isValidOperatingHoursRange(
                        openHour = if (pickerTarget == OperatingHoursPickerTarget.OPEN) pickedHour else openHour,
                        openMinute = if (pickerTarget == OperatingHoursPickerTarget.OPEN) pickedMinute else openMinute,
                        closeHour = if (pickerTarget == OperatingHoursPickerTarget.CLOSE) pickedHour else closeHour,
                        closeMinute = if (pickerTarget == OperatingHoursPickerTarget.CLOSE) pickedMinute else closeMinute,
                    )
                ) {
                    formatOperatingHoursRange(
                        openHour = if (pickerTarget == OperatingHoursPickerTarget.OPEN) pickedHour else openHour,
                        openMinute = if (pickerTarget == OperatingHoursPickerTarget.OPEN) pickedMinute else openMinute,
                        closeHour = if (pickerTarget == OperatingHoursPickerTarget.CLOSE) pickedHour else closeHour,
                        closeMinute = if (pickerTarget == OperatingHoursPickerTarget.CLOSE) pickedMinute else closeMinute,
                    )
                } else {
                    ""
                }
                submitError = null
                activeTimePickerTarget = null
            },
        )
    }

    if (showMapPicker) {
        BusinessMapPinPickerDialog(
            initialCoordinate = selectedCoordinate ?: DefaultUsuCoordinate,
            onDismiss = { showMapPicker = false },
            onConfirmCoordinate = { coord ->
                selectedLat = coord.latitude
                selectedLng = coord.longitude
                submitError = null
                showMapPicker = false
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        KuySubScreenTopBar(
            title = if (isEditMode) strings.businessVenueUi.formTitleEditVenue else strings.businessVenueUi.formTitleAddVenue,
            onBackClick = { if (!isSubmitting) onBack() },
            backEnabled = !isSubmitting,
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

            Text(
                text = when {
                    isAdmin && isEditMode -> strings.businessVenueUi.formSubtitleAdminEdit
                    isAdmin -> strings.businessVenueUi.formSubtitleAdminCreate
                    isEditingActiveVenue -> strings.businessVenueUi.formSubtitleBusinessEditActive
                    isEditMode -> strings.businessVenueUi.formSubtitleBusinessResubmit
                    else -> strings.businessVenueUi.formSubtitleBusinessCreate
                },
                color = HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 13.sp,
            )

            if (isEditingActiveVenue) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PendingStatusAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PendingStatusAmber.copy(alpha = 0.7f)),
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
                            tint = PendingStatusAmber,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = strings.businessVenueUi.formActiveEditInfoBanner,
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Nama Lokasi
            BusinessFormFieldLabel(text = "${strings.business.fieldVenueNameLabel} *")
            OutlinedTextField(
                value = name,
                onValueChange = { next ->
                    if (next.length <= BUSINESS_VENUE_NAME_MAX_LENGTH) {
                        name = next
                        submitError = null
                    }
                },
                enabled = !isSubmitting,
                singleLine = true,
                isError = showValidationErrors && validation.nameError != null,
                placeholder = {
                    Text(
                        text = strings.businessVenueUi.placeholderVenueName,
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                        color = KuyText.copy(alpha = 0.45f),
                    )
                },
                supportingText = {
                    val err = if (showValidationErrors) validation.nameError else null
                    Text(
                        text = err ?: "${name.trim().length}/$BUSINESS_VENUE_NAME_MAX_LENGTH",
                        color = if (err != null) KuyError else KuyText.copy(alpha = 0.55f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                    )
                },
                textStyle = TextStyle(color = Color.White, fontFamily = Poppins, fontSize = 14.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                colors = businessFormTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(8.dp))

            // Dropdown Kategori (menyimpan nilai kanonis Firestore, menampilkan label terlokalisasi)
            BusinessFormFieldLabel(text = "${strings.business.fieldSportCategoryLabel} *")
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { if (!isSubmitting) showCategoryDropdown = true },
                    shape = RoundedCornerShape(14.dp),
                    color = KuyNavy.copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (showValidationErrors && validation.categoryError != null) {
                            KuyError
                        } else if (sportCategory.isNotBlank()) {
                            HomeOrange
                        } else {
                            HomeBlue
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (sportCategory.isNotBlank()) {
                                localizedVenueCategoryLabel(sportCategory, strings)
                            } else {
                                strings.businessVenueUi.placeholderSelectCategory
                            },
                            color = if (sportCategory.isNotBlank()) Color.White else KuyText.copy(alpha = 0.48f),
                            fontFamily = Poppins,
                            fontSize = 14.sp,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = strings.businessVenueUi.selectCategoryContentDescription,
                            tint = HomeOrange,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                DropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false },
                    modifier = Modifier.background(DialogSurfaceNavy),
                ) {
                    BusinessVenueCategories.forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = localizedVenueCategoryLabel(category, strings),
                                    color = if (category == sportCategory) HomeOrange else Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = if (category == sportCategory) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp,
                                )
                            },
                            onClick = {
                                sportCategory = category
                                submitError = null
                                showCategoryDropdown = false
                            },
                        )
                    }
                }
            }
        if (showValidationErrors && validation.categoryError != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = validation.categoryError,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 12.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        // Jam Operasional (3 preset cepat + "Atur Jam" Time Picker 24-jam, tanpa ketik bebas)
        BusinessFormFieldLabel(text = "${strings.business.fieldOperatingHoursLabel} *")
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val normalizedCurrentHours = normalizeOperatingHours(effectiveOperatingHours)
            VenueOperatingHoursPresets.forEach { preset ->
                val isSelected = !isCustomHoursMode && normalizedCurrentHours.equals(preset, ignoreCase = true)
                Surface(
                    onClick = {
                        if (!isSubmitting) {
                            isCustomHoursMode = false
                            operatingHours = preset
                            submitError = null
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) {
                        HomeOrange.copy(alpha = 0.2f)
                    } else {
                        KuyNavy.copy(alpha = 0.7f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = if (isSelected) HomeOrange else HomeBlue,
                    ),
                ) {
                    Text(
                        text = localizedOperatingHoursLabel(preset, strings),
                        color = if (isSelected) HomeOrange else HomeText.copy(alpha = 0.88f),
                        fontFamily = Poppins,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }

            Surface(
                onClick = {
                    if (!isSubmitting) {
                        isCustomHoursMode = true
                        operatingHours = if (isValidOperatingHoursRange(openHour, openMinute, closeHour, closeMinute)) {
                            formatOperatingHoursRange(openHour, openMinute, closeHour, closeMinute)
                        } else {
                            ""
                        }
                        submitError = null
                    }
                },
                shape = RoundedCornerShape(50),
                color = if (isCustomHoursMode) {
                    HomeOrange.copy(alpha = 0.2f)
                } else {
                    KuyNavy.copy(alpha = 0.7f)
                },
                border = BorderStroke(
                    width = if (isCustomHoursMode) 1.4.dp else 1.dp,
                    color = if (isCustomHoursMode) HomeOrange else HomeBlue,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isCustomHoursMode) HomeOrange else HomeText.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = strings.business.customHoursChipLabel,
                        color = if (isCustomHoursMode) HomeOrange else HomeText.copy(alpha = 0.88f),
                        fontFamily = Poppins,
                        fontWeight = if (isCustomHoursMode) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        if (isCustomHoursMode) {
            val openLabel = "${openHour.toString().padStart(2, '0')}:${openMinute.toString().padStart(2, '0')}"
            val closeLabel = "${closeHour.toString().padStart(2, '0')}:${closeMinute.toString().padStart(2, '0')}"
            val isOvernightRange = customHoursRangeError == null &&
                (closeHour < openHour || (closeHour == openHour && closeMinute < openMinute))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OperatingHoursTimeBox(
                    label = strings.business.openTimeLabel,
                    timeValue = openLabel,
                    isError = customHoursRangeError != null,
                    enabled = !isSubmitting,
                    onClick = { activeTimePickerTarget = OperatingHoursPickerTarget.OPEN },
                    modifier = Modifier.weight(1f),
                )
                OperatingHoursTimeBox(
                    label = strings.business.closeTimeLabel,
                    timeValue = closeLabel,
                    isError = customHoursRangeError != null,
                    enabled = !isSubmitting,
                    onClick = { activeTimePickerTarget = OperatingHoursPickerTarget.CLOSE },
                    modifier = Modifier.weight(1f),
                )
            }

            if (customHoursRangeError == null) {
                Spacer(Modifier.height(6.dp))
                val rangeText = "$openLabel - $closeLabel"
                Text(
                    text = if (isOvernightRange) {
                        strings.businessVenueUi.formatSelectedHoursOvernight(rangeText)
                    } else {
                        strings.businessVenueUi.formatSelectedHours(rangeText)
                    },
                    color = HomeText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                )
            }
        } else if (effectiveOperatingHours.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = strings.businessVenueUi.formatSelectedHours(
                        localizedOperatingHoursLabel(effectiveOperatingHours, strings),
                    ),
                    color = HomeText.copy(alpha = 0.8f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                )
            }
        }

        val operatingHoursErrorText = customHoursRangeError
            ?: if (showValidationErrors) validation.operatingHoursError else null
        if (!operatingHoursErrorText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = operatingHoursErrorText,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 11.5.sp,
            )
        }

        Spacer(Modifier.height(10.dp))

        // Deskripsi (maks 50 kata / 300 karakter + live counter)
        val descWordCount = countVenueDescriptionWords(description)
        val isDescOverLimit = !isVenueDescriptionWithinLimit(description)
        BusinessFormFieldLabel(text = "${strings.business.fieldDescriptionLabel} *")
        OutlinedTextField(
            value = description,
            onValueChange = { next ->
                description = next
                submitError = null
            },
            enabled = !isSubmitting,
            minLines = 4,
            maxLines = 6,
            isError = isDescOverLimit || (showValidationErrors && validation.descriptionError != null),
            placeholder = {
                Text(
                    text = strings.businessVenueUi.placeholderVenueDescription,
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    color = KuyText.copy(alpha = 0.45f),
                )
            },
            supportingText = {
                val err = if (showValidationErrors) validation.descriptionError else null
                val counterText = strings.business.formatWordCharCounter(
                    words = descWordCount,
                    maxWords = VENUE_DESCRIPTION_MAX_WORDS,
                    chars = description.length,
                    maxChars = VENUE_DESCRIPTION_MAX_CHARS,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = err.orEmpty(),
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = counterText,
                        color = if (isDescOverLimit) KuyError else KuyText.copy(alpha = 0.6f),
                        fontFamily = Poppins,
                        fontWeight = if (isDescOverLimit) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp,
                    )
                }
            },
            textStyle = TextStyle(color = Color.White, fontFamily = Poppins, fontSize = 14.sp),
            shape = RoundedCornerShape(14.dp),
            colors = businessFormTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(8.dp))

        // Alamat / Patokan (Opsional)
        BusinessFormFieldLabel(text = strings.businessVenueUi.fieldAddressOptionalLabel)
        OutlinedTextField(
            value = address,
            onValueChange = { next ->
                if (next.length <= BUSINESS_VENUE_ADDRESS_MAX_LENGTH) {
                    address = next
                    submitError = null
                }
            },
            enabled = !isSubmitting,
            singleLine = true,
            isError = showValidationErrors && validation.addressError != null,
            placeholder = {
                Text(
                    text = strings.businessVenueUi.placeholderVenueAddress,
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    color = KuyText.copy(alpha = 0.45f),
                )
            },
            supportingText = {
                val err = if (showValidationErrors) validation.addressError else null
                Text(
                    text = err ?: "${address.trim().length}/$BUSINESS_VENUE_ADDRESS_MAX_LENGTH",
                    color = if (err != null) KuyError else KuyText.copy(alpha = 0.55f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                )
            },
            textStyle = TextStyle(color = Color.White, fontFamily = Poppins, fontSize = 14.sp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            shape = RoundedCornerShape(14.dp),
            colors = businessFormTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        // 2 Kotak Media Bersebelahan sesuai desain Figma: Photo & Lokasi Peta
        BusinessFormFieldLabel(text = strings.businessVenueUi.fieldPhotoAndMapLabel)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Kotak Photo
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BusinessPhotoPickerBox(
                    localUri = localPhotoUri,
                    uploadedUrl = uploadedPhotoUrl,
                    isUploading = isUploadingPhoto,
                    isError = (showValidationErrors && validation.photoError != null) || !uploadError.isNullOrBlank(),
                    enabled = !isSubmitting && !isUploadingPhoto,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
                Text(
                    text = when {
                        isUploadingPhoto -> strings.businessVenueUi.photoStatusUploading
                        uploadedPhotoUrl.isNotBlank() -> strings.businessVenueUi.photoStatusReady
                        else -> strings.businessVenueUi.photoStatusTapToPick
                    },
                    color = if (uploadedPhotoUrl.isNotBlank()) HomeOrange else KuyText.copy(alpha = 0.65f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Kotak Lokasi Peta
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (selectedCoordinate != null) {
                    BusinessVenueMiniMap(
                        coordinate = selectedCoordinate,
                        height = 148.dp,
                        overlayHint = strings.businessVenueUi.changePinHint,
                        onClick = { if (!isSubmitting) showMapPicker = true },
                    )
                } else {
                    BusinessEmptyMapPickerBox(
                        isError = showValidationErrors && validation.coordinateError != null,
                        enabled = !isSubmitting,
                        onClick = { showMapPicker = true },
                    )
                }
                Text(
                    text = selectedCoordinate?.let { formatBusinessCoordinate(it) }
                        ?: strings.businessVenueUi.mapStatusTapToPick,
                    color = if (selectedCoordinate != null) HomeOrange else KuyText.copy(alpha = 0.65f),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        val mediaErrorText = uploadError
            ?: if (showValidationErrors) validation.photoError ?: validation.coordinateError else null
        if (!mediaErrorText.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = mediaErrorText,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 11.5.sp,
            )
        }

        if (!submitError.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KuyError.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, KuyError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = submitError.orEmpty(),
                    color = KuyError,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Tombol Oranye Penuh: mode Admin (langsung aktif) vs Business (pengajuan moderasi)
        Button(
            onClick = {
                if (isSubmitting || isUploadingPhoto) return@Button
                showValidationErrors = true
                submitError = null
                if (customHoursRangeError != null) {
                    submitError = customHoursRangeError
                    return@Button
                }
                if (!validation.isValid) {
                    submitError = validation.firstError
                    return@Button
                }
                if (isPreview) {
                    onSubmitted()
                    return@Button
                }
                isSubmitting = true
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val resolvedBusinessStrings = AppStringsProvider.get(resolvedLanguage).businessVenueUi
                if (isAdmin) {
                    if (editingVenue == null) {
                        createAdminVenueDirect(
                            input = formInput,
                            onSuccess = {
                                isSubmitting = false
                                Toast.makeText(
                                    context,
                                    resolvedBusinessStrings.toastAdminVenueCreated,
                                    Toast.LENGTH_SHORT,
                                ).show()
                                onSubmitted()
                            },
                            onError = { message ->
                                isSubmitting = false
                                submitError = message
                            },
                            language = resolvedLanguage,
                        )
                    } else {
                        updateAdminVenueDirect(
                            venueId = editingVenue.id,
                            ownerUid = editingVenue.createdBy,
                            input = formInput,
                            onSuccess = {
                                isSubmitting = false
                                Toast.makeText(
                                    context,
                                    resolvedBusinessStrings.toastAdminVenueUpdated,
                                    Toast.LENGTH_SHORT,
                                ).show()
                                onSubmitted()
                            },
                            onError = { message ->
                                isSubmitting = false
                                submitError = message
                            },
                            language = resolvedLanguage,
                        )
                    }
                } else if (editingVenue == null) {
                    submitBusinessVenue(
                        input = formInput,
                        onSuccess = {
                            isSubmitting = false
                            Toast.makeText(
                                context,
                                resolvedBusinessStrings.toastBusinessVenueSubmitted,
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSubmitted()
                        },
                        onError = { message ->
                            isSubmitting = false
                            submitError = message
                        },
                        language = resolvedLanguage,
                    )
                } else if (isEditingActiveVenue) {
                    submitPendingEditForActiveVenue(
                        venue = editingVenue,
                        input = formInput,
                        actorName = editingVenue.ownerName,
                        onSuccess = {
                            isSubmitting = false
                            Toast.makeText(
                                context,
                                resolvedBusinessStrings.toastBusinessEditSubmitted,
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSubmitted()
                        },
                        onError = { message ->
                            isSubmitting = false
                            submitError = message
                        },
                        onConflict = { conflictMessage ->
                            isSubmitting = false
                            Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                            onSubmitted()
                        },
                        language = resolvedLanguage,
                    )
                } else {
                    editAndResubmitBusinessVenue(
                        venueId = editingVenue.id,
                        input = formInput,
                        ownerName = editingVenue.ownerName,
                        note = "Pengajuan lokasi diperbarui dan diajukan ulang ke Admin.",
                        onSuccess = {
                            isSubmitting = false
                            Toast.makeText(
                                context,
                                resolvedBusinessStrings.toastBusinessResubmitted,
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSubmitted()
                        },
                        onError = { message ->
                            isSubmitting = false
                            submitError = message
                        },
                        onConflict = { conflictMessage ->
                            isSubmitting = false
                            Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                            onSubmitted()
                        },
                        language = resolvedLanguage,
                    )
                }
            },
            enabled = !isSubmitting && !isUploadingPhoto,
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
            ),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.4.dp,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Text(
                    text = when {
                        isAdmin && isEditMode -> strings.business.saveChangesButton
                        isAdmin -> strings.business.saveAndActivateButton
                        isEditingActiveVenue -> strings.business.submitEditRequestButton
                        isEditMode -> strings.businessVenueUi.saveAndResubmitButton
                        else -> strings.business.submitLocationButton
                    },
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun BusinessPhotoPickerBox(
    localUri: Uri?,
    uploadedUrl: String,
    isUploading: Boolean,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val shape = RoundedCornerShape(16.dp)
    val previewModel: Any? = localUri ?: uploadedUrl.takeIf { it.isNotBlank() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(shape)
            .background(KuyNavy.copy(alpha = 0.72f))
            .border(
                width = 1.2.dp,
                color = when {
                    isError -> KuyError
                    uploadedUrl.isNotBlank() -> HomeOrange
                    else -> HomeBlue
                },
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (previewModel != null) {
            SubcomposeAsyncImage(
                model = previewModel,
                contentDescription = strings.businessVenueUi.selectedVenuePhotoContentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isUploading) 0.55f else 0.22f)),
            )
        }

        if (isUploading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularProgressIndicator(
                    color = HomeOrange,
                    strokeWidth = 2.4.dp,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = strings.businessVenueUi.uploadingPhotoLabel,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                )
            }
        } else if (previewModel == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = strings.businessVenueUi.pickPhotoAction,
                    tint = HomeOrange,
                    modifier = Modifier.size(34.dp),
                )
                Text(
                    text = strings.businessVenueUi.photoBoxLabel,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HomeNavy.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.8f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            ) {
                Text(
                    text = strings.businessVenueUi.changePhotoBadge,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun BusinessEmptyMapPickerBox(
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(shape)
            .background(KuyNavy.copy(alpha = 0.72f))
            .border(
                width = 1.2.dp,
                color = if (isError) KuyError else HomeBlue,
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = strings.businessVenueUi.pickMapPinLabel,
                tint = HomeOrange,
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = strings.businessVenueUi.pickMapPinLabel,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Layar **`Detail Pengajuan Lokasi`** untuk:
 * - Pengajuan venue baru (`PENDING` → `Cancel Request` hard delete; `REJECTED` → `Edit & Ajukan Ulang`).
 * - Draft pengajuan edit venue aktif (`hasPendingEdit` → `Batalkan Pengajuan Edit` non-destruktif;
 *   `pendingEditStatus == "rejected"` → `Revisi & Ajukan Ulang` + `Hapus Info Penolakan`).
 */
@Composable
fun BusinessSubmissionDetailScreen(
    venue: BusinessVenueItem,
    onBack: () -> Unit,
    onEditAndResubmit: (BusinessVenueItem) -> Unit,
    onCancelled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val isActiveVenueEdit = venue.isActive &&
        venue.approvalStatus == BusinessVenueApprovalStatus.APPROVED &&
        (venue.hasPendingEdit || venue.isActiveWithRejectedEdit)
    val draft = if (isActiveVenueEdit) venue.pendingEdit else null
    val isRejected = if (isActiveVenueEdit) {
        venue.isActiveWithRejectedEdit
    } else {
        venue.approvalStatus == BusinessVenueApprovalStatus.REJECTED
    }

    val displayName = draft?.name?.ifBlank { venue.name } ?: venue.name
    val displayCategory = draft?.sportCategory?.ifBlank { venue.sportCategory } ?: venue.sportCategory
    val displayHours = draft?.operatingHours ?: venue.operatingHours
    val displayAddress = draft?.address ?: venue.address
    val displayDescription = draft?.description?.ifBlank { draft.shortDescription } ?: venue.description
    val displayImageUrl = draft?.imageUrl ?: venue.imageUrl
    val displayCoordinate = draft?.coordinate ?: venue.coordinate
    val displayRejectionReason = if (isActiveVenueEdit) {
        venue.pendingEditRejectionReason
    } else {
        venue.rejectionReason
    }
    val localizedCategory = localizedVenueCategoryLabel(displayCategory, strings)
    val localizedHours = displayHours
        .takeIf { it.isNotBlank() }
        ?.let { localizedOperatingHoursLabel(it, strings) }
        ?: "-"

    var showCancelDialog by rememberSaveable { mutableStateOf(false) }
    var isCancelling by rememberSaveable { mutableStateOf(false) }
    var cancelError by rememberSaveable { mutableStateOf<String?>(null) }

    if (showCancelDialog) {
        ConfirmCancelSubmissionDialog(
            venueName = displayName,
            isActiveVenueEdit = isActiveVenueEdit,
            isDismissingRejectedEdit = isActiveVenueEdit && isRejected,
            isCancelling = isCancelling,
            errorMessage = cancelError,
            onDismiss = {
                if (!isCancelling) {
                    showCancelDialog = false
                    cancelError = null
                }
            },
            onConfirm = {
                if (isCancelling) return@ConfirmCancelSubmissionDialog
                cancelError = null
                if (isPreview) {
                    showCancelDialog = false
                    onCancelled()
                    return@ConfirmCancelSubmissionDialog
                }
                isCancelling = true
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                val resolvedBusinessStrings = AppStringsProvider.get(resolvedLanguage).businessVenueUi
                if (isActiveVenueEdit) {
                    cancelPendingEditForActiveVenue(
                        venue = venue,
                        note = if (isRejected) {
                            "Info penolakan edit lokasi dihapus oleh pemilik bisnis."
                        } else {
                            "Pengajuan edit lokasi dibatalkan oleh pemilik bisnis."
                        },
                        onSuccess = {
                            isCancelling = false
                            showCancelDialog = false
                            Toast.makeText(
                                context,
                                if (isRejected) {
                                    resolvedBusinessStrings.toastRejectedEditDismissed
                                } else {
                                    resolvedBusinessStrings.toastPendingEditCancelled
                                },
                                Toast.LENGTH_SHORT,
                            ).show()
                            onCancelled()
                        },
                        onError = { message ->
                            isCancelling = false
                            cancelError = message
                        },
                        onConflict = { conflictMessage ->
                            isCancelling = false
                            showCancelDialog = false
                            cancelError = null
                            Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                            onCancelled()
                        },
                        language = resolvedLanguage,
                    )
                } else {
                    cancelPendingBusinessVenue(
                        venue = venue,
                        onSuccess = {
                            isCancelling = false
                            showCancelDialog = false
                            Toast.makeText(
                                context,
                                resolvedBusinessStrings.formatToastSubmissionCancelled(venue.name),
                                Toast.LENGTH_SHORT,
                            ).show()
                            onCancelled()
                        },
                        onError = { message ->
                            isCancelling = false
                            cancelError = message
                        },
                        onConflict = { conflictMessage ->
                            isCancelling = false
                            showCancelDialog = false
                            cancelError = null
                            Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                            onCancelled()
                        },
                        language = resolvedLanguage,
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
            title = if (isActiveVenueEdit) {
                strings.businessVenueUi.submissionDetailEditTitle
            } else {
                strings.businessVenueUi.submissionDetailTitle
            },
            onBackClick = onBack,
            containerColor = HomeNavy,
            showDivider = true,
            actions = {
                SubmissionStatusPill(
                    label = when {
                        isActiveVenueEdit && isRejected -> strings.businessVenueUi.rejectedEditBadge
                        isActiveVenueEdit -> strings.business.editRequestBadge
                        isRejected -> strings.businessVenueUi.statusRejectedByAdmin
                        else -> strings.business.statusPending
                    },
                    accentColor = when {
                        isRejected -> RejectedStatusRed
                        isActiveVenueEdit -> HomeOrange
                        else -> PendingStatusAmber
                    },
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(6.dp))

            if (isActiveVenueEdit) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HomeOrange.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.55f)),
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
                            tint = HomeOrange,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = strings.businessVenueUi.formatActiveVenueRemainsLive(venue.name),
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            if (isRejected) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RejectedStatusRed.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, RejectedStatusRed.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = RejectedStatusRed,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.businessVenueUi.adminRejectionNoteTitle,
                                color = RejectedStatusRed,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = displayRejectionReason.ifBlank {
                                    strings.businessVenueUi.adminRejectionNoteFallback
                                },
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Preview Foto Venue
            BusinessVenueThumbnail(
                imageUrl = displayImageUrl,
                contentDescription = displayName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, HomeBlue, RoundedCornerShape(16.dp)),
            )

            Spacer(Modifier.height(16.dp))

            // Kartu Ringkasan Field Pengajuan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SubmissionCardEnd,
                border = BorderStroke(1.dp, HomeBlue),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (isActiveVenueEdit) {
                            strings.businessVenueUi.proposedVenueChangesHeader
                        } else {
                            strings.businessVenueUi.submittedVenueInfoHeader
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    HorizontalDivider(color = HomeBlue.copy(alpha = 0.75f))
                    SubmissionDetailRow(label = strings.business.fieldVenueNameLabel, value = displayName)
                    SubmissionDetailRow(label = strings.businessVenueUi.detailLabelCategory, value = localizedCategory)
                    SubmissionDetailRow(
                        label = strings.business.fieldOperatingHoursLabel,
                        value = localizedHours,
                    )
                    if (displayAddress.isNotBlank()) {
                        SubmissionDetailRow(label = strings.businessVenueUi.detailLabelAddress, value = displayAddress)
                    }
                    SubmissionDetailRow(label = strings.businessVenueUi.detailLabelDescription, value = displayDescription)
                    SubmissionDetailRow(
                        label = strings.businessVenueUi.detailLabelSubmittedAt,
                        value = formatIndonesianDate(
                            millis = if (isActiveVenueEdit) {
                                draft?.submittedAtMillis?.takeIf { it > 0L } ?: venue.updatedAtMillis
                            } else {
                                venue.createdAtMillis
                            },
                            language = language,
                        ),
                    )
                    SubmissionDetailRow(
                        label = strings.businessVenueUi.detailLabelUpdatedAt,
                        value = formatIndonesianDate(venue.updatedAtMillis, language = language),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.businessVenueUi.mapPinHeader,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                )
                Text(
                    text = formatBusinessCoordinate(displayCoordinate),
                    color = KuyOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                )
            }

            Spacer(Modifier.height(8.dp))

            BusinessVenueMiniMap(
                coordinate = displayCoordinate,
                height = 158.dp,
            )

            Spacer(Modifier.height(24.dp))

            if (isActiveVenueEdit && isRejected) {
                Button(
                    onClick = { onEditAndResubmit(venue) },
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeOrange,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.businessVenueUi.reviseAndResubmitButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        cancelError = null
                        showCancelDialog = true
                    },
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.3.dp, HomeBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.businessVenueUi.dismissRejectionInfoButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            } else if (isActiveVenueEdit) {
                Button(
                    onClick = {
                        cancelError = null
                        showCancelDialog = true
                    },
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CancelRequestRed,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.businessVenueUi.cancelEditRequestButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    )
                }
            } else if (isRejected) {
                Button(
                    onClick = { onEditAndResubmit(venue) },
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeOrange,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.businessVenueUi.editAndResubmitButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    )
                }
            } else {
                Button(
                    onClick = {
                        cancelError = null
                        showCancelDialog = true
                    },
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CancelRequestRed,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.business.cancelSubmissionAction,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SubmissionDetailRow(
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
            modifier = Modifier.width(114.dp),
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
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ConfirmCancelSubmissionDialog(
    venueName: String,
    isActiveVenueEdit: Boolean,
    isDismissingRejectedEdit: Boolean,
    isCancelling: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val strings = LocalAppStrings.current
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
                color = DialogSurfaceNavy,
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
                            .background(CancelRequestRed.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = CancelRequestRed,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = when {
                            isDismissingRejectedEdit -> strings.businessVenueUi.confirmDismissRejectionTitle
                            isActiveVenueEdit -> strings.businessVenueUi.confirmCancelEditTitle
                            else -> strings.business.confirmCancelSubmissionTitle
                        },
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = when {
                            isDismissingRejectedEdit ->
                                strings.businessVenueUi.formatConfirmDismissRejectionMessage(venueName)
                            isActiveVenueEdit ->
                                strings.businessVenueUi.formatConfirmCancelEditMessage(venueName)
                            else ->
                                strings.businessVenueUi.formatConfirmCancelSubmissionMessage(venueName)
                        },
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
                            enabled = !isCancelling,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text(
                                text = strings.common.back,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }

                        Button(
                            onClick = onConfirm,
                            enabled = !isCancelling,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CancelRequestRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (isCancelling) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text(
                                    text = if (isDismissingRejectedEdit) {
                                        strings.common.delete
                                    } else {
                                        strings.businessVenueUi.cancelActionShort
                                    },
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
private fun OperatingHoursTimeBox(
    label: String,
    timeValue: String,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = KuyNavy.copy(alpha = 0.7f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isError) KuyError else HomeOrange.copy(alpha = 0.8f),
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                color = HomeText.copy(alpha = 0.7f),
                fontFamily = Poppins,
                fontSize = 11.sp,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (isError) KuyError else HomeOrange,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = timeValue,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OperatingHoursTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val strings = LocalAppStrings.current
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = true,
    )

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
                color = DialogSurfaceNavy,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = KuyNavy,
                            selectorColor = HomeOrange,
                            containerColor = DialogSurfaceNavy,
                            periodSelectorBorderColor = HomeBlue,
                            clockDialSelectedContentColor = Color.White,
                            clockDialUnselectedContentColor = HomeText,
                            timeSelectorSelectedContainerColor = HomeOrange.copy(alpha = 0.22f),
                            timeSelectorUnselectedContainerColor = KuyNavy,
                            timeSelectorSelectedContentColor = HomeOrange,
                            timeSelectorUnselectedContentColor = Color.White,
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = strings.common.cancel,
                                color = HomeText,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = strings.businessVenueUi.timePickerSelectButton,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessFormFieldLabel(text: String) {
    Text(
        text = text,
        color = HomeText,
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun businessFormTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = HomeOrange,
    unfocusedBorderColor = HomeBlue,
    errorBorderColor = KuyError,
    cursorColor = HomeOrange,
    focusedContainerColor = KuyNavy.copy(alpha = 0.65f),
    unfocusedContainerColor = KuyNavy.copy(alpha = 0.55f),
    errorContainerColor = KuyNavy.copy(alpha = 0.55f),
)

@Composable
private fun SubmissionEmptyState(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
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
                imageVector = Icons.Rounded.AddLocationAlt,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = strings.businessVenueUi.emptySubmissionsTitle,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.businessVenueUi.emptySubmissionsBody,
            color = HomeText.copy(alpha = 0.72f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SubmissionErrorState(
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

@Preview(name = "Pengajuan Lokasi - Tab Lokasi & Edit (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionListScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessSubmissionListScreen(
            venues = SampleBusinessVenues,
            claims = SampleVenueClaimRequests,
            currentBusinessName = "Cikal Sport Management",
            onBack = {},
            onAddNewLocation = {},
            onSelectSubmission = {},
        )
    }
}

@Preview(name = "Venue Submissions - Venues & Edits (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionListScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessSubmissionListScreen(
            venues = SampleBusinessVenues,
            claims = SampleVenueClaimRequests,
            currentBusinessName = "Cikal Sport Management",
            onBack = {},
            onAddNewLocation = {},
            onSelectSubmission = {},
        )
    }
}

@Preview(name = "Pengajuan Lokasi - Tab Klaim Lokasi (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionListClaimsTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessSubmissionListScreen(
            venues = SampleBusinessVenues,
            claims = SampleVenueClaimRequests,
            currentBusinessName = "Cikal Sport Management",
            initialSelectedTab = 1,
            onBack = {},
            onAddNewLocation = {},
            onSelectSubmission = {},
        )
    }
}

@Preview(name = "Form Tambah Lokasi - Business (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenCreatePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessVenueFormScreen(
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Add Venue Form - Business (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenCreateEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessVenueFormScreen(
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Form Tambah Lokasi - Admin (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenAdminCreatePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessVenueFormScreen(
            onBack = {},
            onSubmitted = {},
            isAdmin = true,
        )
    }
}

@Preview(name = "Form Edit Lokasi Aktif - Atur Jam (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenEditActivePreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessVenueFormScreen(
            editingVenue = SampleBusinessVenues.first().copy(operatingHours = "18:00 - 02:00"),
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Edit Active Venue - Custom Hours (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenEditActiveEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessVenueFormScreen(
            editingVenue = SampleBusinessVenues.first().copy(operatingHours = "18:00 - 02:00"),
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Detail Pengajuan - Pending (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailPendingPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessSubmissionDetailScreen(
            venue = SampleBusinessVenues[1],
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}

@Preview(name = "Detail Pengajuan Edit - Draft (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailPendingEditPreview() {
    val base = SampleBusinessVenues.first()
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessSubmissionDetailScreen(
            venue = base.copy(
                hasPendingEdit = true,
                pendingEditStatus = PENDING_EDIT_STATUS_PENDING,
                pendingEdit = BusinessVenuePendingEdit(
                    name = "${base.name} (Baru)",
                    sportCategory = base.sportCategory,
                    shortDescription = base.shortDescription,
                    description = base.description,
                    imageUrl = base.imageUrl,
                    latitude = base.latitude,
                    longitude = base.longitude,
                    address = base.address,
                    operatingHours = "07:00 - 23:00",
                    submittedAtMillis = base.updatedAtMillis,
                ),
            ),
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}

@Preview(name = "Edit Request Details - Draft (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailPendingEditEnPreview() {
    val base = SampleBusinessVenues.first()
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessSubmissionDetailScreen(
            venue = base.copy(
                hasPendingEdit = true,
                pendingEditStatus = PENDING_EDIT_STATUS_PENDING,
                pendingEdit = BusinessVenuePendingEdit(
                    name = "${base.name} (Updated)",
                    sportCategory = base.sportCategory,
                    shortDescription = base.shortDescription,
                    description = base.description,
                    imageUrl = base.imageUrl,
                    latitude = base.latitude,
                    longitude = base.longitude,
                    address = base.address,
                    operatingHours = "24 Jam",
                    submittedAtMillis = base.updatedAtMillis,
                ),
            ),
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}

@Preview(name = "Detail Pengajuan - Rejected (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailRejectedPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        BusinessSubmissionDetailScreen(
            venue = SampleBusinessVenues[2],
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}

@Preview(name = "Submission Details - Rejected (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailRejectedEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        BusinessSubmissionDetailScreen(
            venue = SampleBusinessVenues[2],
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}
