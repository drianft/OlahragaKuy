package com.example.olahragakuy.pages.venuefinder

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

private val AdminSheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val AdminFieldShape = RoundedCornerShape(14.dp)
private val AdminDeclineButtonColor = Color(0xFF7D340A)
private val AdminInactiveTabColor = KuyButton
private val AdminActiveTabColor = HomeOrange
private val AdminDividerColor = Color(0xFF3E5E82)
private val AdminHandleColor = Color(0xFF233F5E)

/**
 * Tombol bulat melayang `+` berbingkai oranye khusus Admin pada layar `Admin-Map`.
 * Menampilkan lencana jumlah pengajuan jika terdapat pengajuan lokasi bisnis yang menunggu.
 */
@Composable
fun AdminAddLocationFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pendingRequestCount: Int = 0,
) {
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("admin-map-add-button"),
            shape = CircleShape,
            color = HomeNavy.copy(alpha = 0.94f),
            border = BorderStroke(1.5.dp, HomeOrange),
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Kelola lokasi olahraga",
                    tint = HomeOrange,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        if (pendingRequestCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(HomeOrange)
                    .border(1.5.dp, HomeNavy, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (pendingRequestCount > 9) "9+" else pendingRequestCount.toString(),
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Overlay Admin-Dashboard Lokasi dengan 2 tab bawah (`Add Location` & `Requested`):
 * - `Add Location`: form penambahan lokasi langsung oleh Admin (Nama, Kategori, Deskripsi, Foto, Pin Peta).
 * - `Requested`: daftar pengajuan lokasi dari akun bisnis yang dapat di-expand untuk `Accept` atau `Decline`.
 */
@Composable
fun AdminLocationDashboardOverlay(
    userLocation: GeoCoordinate,
    pendingRequests: List<VenueLocationRequestUiModel>,
    isLoadingRequests: Boolean,
    requestsError: String?,
    onRetryLoadRequests: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitNewVenue: (
        name: String,
        category: String,
        description: String,
        address: String,
        coordinate: GeoCoordinate,
        photoUri: Uri?,
        onDone: (success: Boolean, errorMessage: String?) -> Unit,
    ) -> Unit,
    onAcceptRequest: (
        request: VenueLocationRequestUiModel,
        onDone: (success: Boolean, errorMessage: String?) -> Unit,
    ) -> Unit,
    onDeclineRequest: (
        request: VenueLocationRequestUiModel,
        onDone: (success: Boolean, errorMessage: String?) -> Unit,
    ) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: AdminLocationDashboardTab = AdminLocationDashboardTab.ADD_LOCATION,
    initialExpandedRequestId: String? = null,
) {
    var activeTab by rememberSaveable { mutableStateOf(initialTab) }

    // State form Add Location
    var venueName by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var selectedPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var pickedLatitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var pickedLongitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var hasAttemptedSave by remember { mutableStateOf(false) }
    var isSavingVenue by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showCoordinatePicker by remember { mutableStateOf(false) }

    // State tab Requested
    var expandedRequestId by rememberSaveable { mutableStateOf(initialExpandedRequestId) }
    var processingRequestId by remember { mutableStateOf<String?>(null) }
    var requestActionError by remember { mutableStateOf<String?>(null) }
    var requestPendingDecline by remember { mutableStateOf<VenueLocationRequestUiModel?>(null) }
    var previewingRequestMap by remember { mutableStateOf<VenueLocationRequestUiModel?>(null) }

    val selectedCoordinate = remember(pickedLatitude, pickedLongitude) {
        val lat = pickedLatitude
        val lon = pickedLongitude
        if (lat != null && lon != null) GeoCoordinate(lat, lon) else null
    }

    val validationResult = remember(venueName, selectedCategory, description, selectedCoordinate, hasAttemptedSave) {
        if (!hasAttemptedSave) {
            AdminVenueFormValidationResult()
        } else {
            validateAdminVenueForm(
                name = venueName,
                sportCategory = selectedCategory,
                description = description,
                coordinate = selectedCoordinate,
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            saveError = null
        }
    }

    val handleSaveClick: () -> Unit = {
        if (!isSavingVenue) {
            hasAttemptedSave = true
            saveError = null
            val currentValidation = validateAdminVenueForm(
                name = venueName,
                sportCategory = selectedCategory,
                description = description,
                coordinate = selectedCoordinate,
            )
            if (currentValidation.isValid && selectedCoordinate != null) {
                isSavingVenue = true
                onSubmitNewVenue(
                    venueName.trim(),
                    selectedCategory.trim(),
                    description.trim(),
                    address.trim(),
                    selectedCoordinate,
                    selectedPhotoUri,
                ) { success, errorMessage ->
                    isSavingVenue = false
                    if (success) {
                        venueName = ""
                        selectedCategory = ""
                        description = ""
                        address = ""
                        selectedPhotoUri = null
                        pickedLatitude = null
                        pickedLongitude = null
                        hasAttemptedSave = false
                        saveError = null
                        onDismiss()
                    } else {
                        saveError = errorMessage ?: "Gagal menyimpan lokasi baru."
                    }
                }
            }
        }
    }

    val canCloseDashboard = !isSavingVenue && processingRequestId == null

    BackHandler(enabled = true) {
        when {
            showCoordinatePicker -> showCoordinatePicker = false
            previewingRequestMap != null -> previewingRequestMap = null
            requestPendingDecline != null -> requestPendingDecline = null
            canCloseDashboard -> onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (canCloseDashboard) onDismiss() },
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .testTag("admin-location-dashboard-sheet"),
            shape = AdminSheetTopShape,
            color = HomeNavy,
            border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.65f)),
            shadowElevation = 14.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Drag Handle Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AdminHandleColor),
                    )
                }

                // Header Row (Back Arrow + Save button on Add Location tab)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { if (canCloseDashboard) onDismiss() },
                        enabled = canCloseDashboard,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("admin-dashboard-back"),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.login_back),
                            contentDescription = "Kembali",
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    if (activeTab == AdminLocationDashboardTab.ADD_LOCATION) {
                        Button(
                            onClick = handleSaveClick,
                            enabled = !isSavingVenue,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                                disabledContainerColor = HomeOrange.copy(alpha = 0.55f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f),
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("admin-add-location-save"),
                        ) {
                            if (isSavingVenue) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Text(
                                    text = "Save",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.size(40.dp))
                    }
                }

                // Tab Body
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "AdminLocationDashboardTabTransition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) { tab ->
                    when (tab) {
                        AdminLocationDashboardTab.ADD_LOCATION -> {
                            AdminAddLocationFormContent(
                                venueName = venueName,
                                onVenueNameChange = {
                                    venueName = it
                                    saveError = null
                                },
                                selectedCategory = selectedCategory,
                                showCategoryDropdown = showCategoryDropdown,
                                onToggleCategoryDropdown = { showCategoryDropdown = it },
                                onSelectCategory = {
                                    selectedCategory = it
                                    showCategoryDropdown = false
                                    saveError = null
                                },
                                description = description,
                                onDescriptionChange = {
                                    description = it
                                    saveError = null
                                },
                                selectedPhotoUri = selectedPhotoUri,
                                onPickPhotoClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                onClearPhotoClick = { selectedPhotoUri = null },
                                selectedCoordinate = selectedCoordinate,
                                fallbackCoordinate = userLocation,
                                address = address,
                                onOpenMapPickerClick = { showCoordinatePicker = true },
                                validationResult = validationResult,
                                submissionError = saveError,
                                enabled = !isSavingVenue,
                            )
                        }

                        AdminLocationDashboardTab.REQUESTED -> {
                            AdminRequestedLocationsContent(
                                requests = pendingRequests,
                                isLoading = isLoadingRequests,
                                errorMessage = requestsError,
                                actionError = requestActionError,
                                expandedRequestId = expandedRequestId,
                                processingRequestId = processingRequestId,
                                onRetry = onRetryLoadRequests,
                                onToggleExpand = { reqId ->
                                    expandedRequestId = if (expandedRequestId == reqId) null else reqId
                                },
                                onInspectMap = { req -> previewingRequestMap = req },
                                onAcceptClick = { req ->
                                    if (processingRequestId == null) {
                                        processingRequestId = req.id
                                        requestActionError = null
                                        onAcceptRequest(req) { success, errMsg ->
                                            processingRequestId = null
                                            if (success) {
                                                if (expandedRequestId == req.id) {
                                                    expandedRequestId = null
                                                }
                                            } else {
                                                requestActionError = errMsg
                                            }
                                        }
                                    }
                                },
                                onDeclineClick = { req ->
                                    if (processingRequestId == null) {
                                        requestPendingDecline = req
                                    }
                                },
                            )
                        }
                    }
                }

                // Bottom Split Orange Tab Bar ("Add Location" | "Requested")
                AdminDashboardBottomTabs(
                    activeTab = activeTab,
                    pendingRequestCount = pendingRequests.size,
                    enabled = canCloseDashboard,
                    onSelectTab = { newTab ->
                        activeTab = newTab
                        requestActionError = null
                    },
                )
            }
        }
    }

    if (showCoordinatePicker) {
        AdminCoordinatePickerDialog(
            initialCoordinate = selectedCoordinate ?: userLocation,
            userLocation = userLocation,
            initialAddress = address,
            onDismiss = { showCoordinatePicker = false },
            onConfirm = { pickedCoord, updatedAddress ->
                pickedLatitude = pickedCoord.latitude
                pickedLongitude = pickedCoord.longitude
                address = updatedAddress
                saveError = null
                showCoordinatePicker = false
            },
        )
    }

    previewingRequestMap?.let { req ->
        AdminReadOnlyMapPreviewDialog(
            title = req.name,
            subtitle = req.address.ifBlank { formatCoordinateLabel(req.coordinate) },
            coordinate = req.coordinate,
            onDismiss = { previewingRequestMap = null },
        )
    }

    requestPendingDecline?.let { target ->
        AlertDialog(
            onDismissRequest = { requestPendingDecline = null },
            containerColor = Color(0xFF16324F),
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = "Tolak Pengajuan Lokasi?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = "Pengajuan \"${target.name}\" dari ${target.requestedByName} akan ditolak dan tidak didaftarkan ke peta OlahragaKuy.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = HomeText.copy(alpha = 0.9f),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val reqToDecline = target
                        requestPendingDecline = null
                        processingRequestId = reqToDecline.id
                        requestActionError = null
                        onDeclineRequest(reqToDecline) { success, errMsg ->
                            processingRequestId = null
                            if (success) {
                                if (expandedRequestId == reqToDecline.id) {
                                    expandedRequestId = null
                                }
                            } else {
                                requestActionError = errMsg
                            }
                        }
                    },
                ) {
                    Text(
                        text = "Tolak",
                        color = KuyError,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { requestPendingDecline = null }) {
                    Text(
                        text = "Batal",
                        color = HomeText,
                        fontFamily = Poppins,
                    )
                }
            },
        )
    }
}

@Composable
private fun AdminAddLocationFormContent(
    venueName: String,
    onVenueNameChange: (String) -> Unit,
    selectedCategory: String,
    showCategoryDropdown: Boolean,
    onToggleCategoryDropdown: (Boolean) -> Unit,
    onSelectCategory: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    selectedPhotoUri: Uri?,
    onPickPhotoClick: () -> Unit,
    onClearPhotoClick: () -> Unit,
    selectedCoordinate: GeoCoordinate?,
    fallbackCoordinate: GeoCoordinate,
    address: String,
    onOpenMapPickerClick: () -> Unit,
    validationResult: AdminVenueFormValidationResult,
    submissionError: String?,
    enabled: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Nama Lokasi
        AdminOrangeBorderTextField(
            value = venueName,
            onValueChange = onVenueNameChange,
            placeholder = "Nama Lokasi",
            enabled = enabled,
            isError = validationResult.nameError != null,
            singleLine = true,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("admin-add-name"),
        )

        // 2. Kategori Dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { if (enabled) onToggleCategoryDropdown(true) },
                enabled = enabled,
                shape = AdminFieldShape,
                color = HomeNavy,
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (validationResult.categoryError != null) KuyError else HomeOrange,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin-add-category"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = selectedCategory.ifBlank { "Kategori" },
                        color = if (selectedCategory.isBlank()) HomeText.copy(alpha = 0.85f) else Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Pilih kategori",
                        tint = HomeOrange,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = showCategoryDropdown,
                onDismissRequest = { onToggleCategoryDropdown(false) },
                modifier = Modifier
                    .background(HomeBlue)
                    .width(240.dp),
            ) {
                AdminVenueCategories.forEach { category ->
                    val isSelected = category == selectedCategory
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category,
                                color = if (isSelected) HomeOrange else HomeText,
                                fontFamily = Poppins,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 13.sp,
                            )
                        },
                        onClick = { onSelectCategory(category) },
                    )
                }
            }
        }

        // 3. Description...
        AdminOrangeBorderTextField(
            value = description,
            onValueChange = onDescriptionChange,
            placeholder = "Description...",
            enabled = enabled,
            isError = validationResult.descriptionError != null,
            singleLine = false,
            imeAction = ImeAction.Default,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 126.dp)
                .testTag("admin-add-description"),
        )

        Spacer(Modifier.height(2.dp))

        // 4. Photo & Map Pin Picker Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Top,
        ) {
            // Photo Box + Label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(HomeNavy)
                        .border(1.2.dp, HomeOrange, RoundedCornerShape(16.dp))
                        .clickable(enabled = enabled, onClick = onPickPhotoClick)
                        .testTag("admin-add-photo"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selectedPhotoUri != null) {
                        SubcomposeAsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Foto lokasi terpilih",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(HomeNavy.copy(alpha = 0.85f))
                                .clickable(enabled = enabled, onClick = onClearPhotoClick),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus foto",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = "Pilih foto lokasi",
                            tint = Color(0xFFC5D0DE),
                            modifier = Modifier.size(46.dp),
                        )
                    }
                }
                Text(
                    text = "Photo",
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                )
            }

            // Map Pin Picker Preview Card
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.2.dp,
                            color = if (validationResult.coordinateError != null) KuyError else HomeOrange,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable(enabled = enabled, onClick = onOpenMapPickerClick)
                        .testTag("admin-add-map-picker"),
                ) {
                    AdminMiniMapPreview(
                        coordinate = selectedCoordinate ?: fallbackCoordinate,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Status pill di bagian bawah mini-map
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HomeNavy.copy(alpha = 0.86f))
                            .border(1.dp, HomeOrange.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (selectedCoordinate != null) {
                                formatCoordinateLabel(selectedCoordinate)
                            } else {
                                "Tap untuk pilih titik"
                            },
                            color = if (selectedCoordinate != null) HomeText else HomeOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (address.isNotBlank()) {
                    Text(
                        text = address,
                        color = HomeText.copy(alpha = 0.78f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Validation / Submission Error Message
        val displayedError = validationResult.firstError ?: submissionError
        if (displayedError != null) {
            Text(
                text = displayedError,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AdminOrangeBorderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean,
    isError: Boolean,
    singleLine: Boolean,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isError) KuyError else HomeOrange
    BasicTextField(
        value = value,
        onValueChange = { if (enabled) onValueChange(it) },
        enabled = enabled,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 6,
        textStyle = TextStyle(
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        cursorBrush = SolidColor(HomeOrange),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = modifier.semantics { contentDescription = placeholder },
        decorationBox = { innerTextField ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AdminFieldShape,
                color = HomeNavy,
                border = BorderStroke(1.2.dp, borderColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = if (singleLine) 14.dp else 14.dp,
                        ),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = HomeText.copy(alpha = 0.8f),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun AdminRequestedLocationsContent(
    requests: List<VenueLocationRequestUiModel>,
    isLoading: Boolean,
    errorMessage: String?,
    actionError: String?,
    expandedRequestId: String?,
    processingRequestId: String?,
    onRetry: () -> Unit,
    onToggleExpand: (String) -> Unit,
    onInspectMap: (VenueLocationRequestUiModel) -> Unit,
    onAcceptClick: (VenueLocationRequestUiModel) -> Unit,
    onDeclineClick: (VenueLocationRequestUiModel) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (!actionError.isNullOrBlank()) {
            Text(
                text = actionError,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = HomeOrange, strokeWidth = 2.5.dp)
                        Text(
                            text = "Memuat pengajuan lokasi...",
                            color = HomeText.copy(alpha = 0.85f),
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            !errorMessage.isNullOrBlank() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = errorMessage,
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = "Coba Lagi",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            requests.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = HomeOrange.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "Belum ada pengajuan lokasi",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Pengajuan pendaftaran tempat olahraga dari pemilik akun bisnis akan muncul di sini.",
                            color = HomeText.copy(alpha = 0.75f),
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = requests, key = { it.id }) { request ->
                        AdminLocationRequestCard(
                            request = request,
                            isExpanded = expandedRequestId == request.id,
                            isProcessing = processingRequestId == request.id,
                            isAnyProcessing = processingRequestId != null,
                            onToggleExpand = { onToggleExpand(request.id) },
                            onInspectMap = { onInspectMap(request) },
                            onAcceptClick = { onAcceptClick(request) },
                            onDeclineClick = { onDeclineClick(request) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu dropdown `Admin - Location Application` untuk tab `Requested`:
 * - Tertutup (default): foto berbingkai oranye, judul + kategori, garis pemisah tipis,
 *   cuplikan deskripsi 2 baris, dan ikon panah bawah oranye (`▼`).
 * - Terbuka (dropdown): membuka detail lengkap ke bawah dengan animasi halus (deskripsi penuh,
 *   `Requested by`, mini-map lokasi, tombol `Accept` & `Decline`, serta panah atas oranye `▲`).
 */
@Composable
fun AdminLocationRequestCard(
    request: VenueLocationRequestUiModel,
    isExpanded: Boolean,
    isProcessing: Boolean,
    isAnyProcessing: Boolean,
    onToggleExpand: () -> Unit,
    onInspectMap: () -> Unit,
    onAcceptClick: () -> Unit,
    onDeclineClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoSize by animateDpAsState(
        targetValue = if (isExpanded) 86.dp else 64.dp,
        label = "RequestPhotoSize",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("admin-request-card-${request.id}"),
        shape = RoundedCornerShape(if (isExpanded) 20.dp else 18.dp),
        color = HomeBlue,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            // Header kartu dropdown (selalu bisa diketuk untuk buka/tutup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isAnyProcessing, onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AdminRequestPhotoThumbnail(
                    imageUrl = request.imageUrl,
                    venueName = request.name,
                    modifier = Modifier.size(photoSize),
                    cornerRadius = 15.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (!isExpanded) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = request.name,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Text(
                                text = request.sportCategory,
                                color = HomeText.copy(alpha = 0.85f),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        HorizontalDivider(
                            color = HomeNavy.copy(alpha = 0.55f),
                            thickness = 1.dp,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = request.shortDescription.ifBlank { request.description },
                                color = HomeText.copy(alpha = 0.86f),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = "Buka detail pengajuan",
                                tint = HomeOrange,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    } else {
                        Text(
                            text = request.name,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 25.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        HorizontalDivider(
                            color = HomeNavy.copy(alpha = 0.55f),
                            thickness = 1.dp,
                        )
                        Text(
                            text = request.sportCategory,
                            color = HomeText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Isi dropdown saat dibuka
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = request.description.ifBlank { request.shortDescription },
                        color = HomeText.copy(alpha = 0.9f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )

                    if (request.address.isNotBlank()) {
                        Text(
                            text = request.address,
                            color = HomeText.copy(alpha = 0.72f),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                    }

                    Text(
                        text = "Requested by: ${request.requestedByName}",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Mini-map preview (tap untuk memperbesar)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(96.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, AdminDividerColor, RoundedCornerShape(14.dp))
                                .clickable(onClick = onInspectMap),
                        ) {
                            AdminMiniMapPreview(
                                coordinate = request.coordinate,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onAcceptClick,
                                enabled = !isAnyProcessing,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HomeOrange,
                                    contentColor = Color.White,
                                    disabledContainerColor = HomeOrange.copy(alpha = 0.5f),
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .width(114.dp)
                                    .height(36.dp)
                                    .testTag("admin-request-accept-${request.id}"),
                            ) {
                                if (isProcessing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp),
                                    )
                                } else {
                                    Text(
                                        text = "Accept",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                    )
                                }
                            }

                            Button(
                                onClick = onDeclineClick,
                                enabled = !isAnyProcessing,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminDeclineButtonColor,
                                    contentColor = Color.White,
                                    disabledContainerColor = AdminDeclineButtonColor.copy(alpha = 0.5f),
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .width(114.dp)
                                    .height(36.dp)
                                    .testTag("admin-request-decline-${request.id}"),
                            ) {
                                Text(
                                    text = "Decline",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.ArrowDropUp,
                                contentDescription = "Tutup detail pengajuan",
                                tint = HomeOrange,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable(enabled = !isAnyProcessing, onClick = onToggleExpand),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRequestPhotoThumbnail(
    imageUrl: String,
    venueName: String,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 15.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(HomeNavy.copy(alpha = 0.7f))
            .border(1.2.dp, HomeOrange.copy(alpha = 0.85f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isBlank()) {
            Icon(
                imageVector = Icons.Rounded.Image,
                contentDescription = "Foto $venueName belum tersedia",
                tint = HomeText.copy(alpha = 0.55f),
                modifier = Modifier.size(28.dp),
            )
        } else {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = "Foto $venueName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
                error = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = HomeText.copy(alpha = 0.55f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun AdminDashboardBottomTabs(
    activeTab: AdminLocationDashboardTab,
    pendingRequestCount: Int,
    enabled: Boolean,
    onSelectTab: (AdminLocationDashboardTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdminInactiveTabColor)
            .navigationBarsPadding()
            .height(54.dp),
    ) {
        val addSelected = activeTab == AdminLocationDashboardTab.ADD_LOCATION
        val reqSelected = activeTab == AdminLocationDashboardTab.REQUESTED

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (addSelected) AdminActiveTabColor else AdminInactiveTabColor)
                .clickable(enabled = enabled) {
                    onSelectTab(AdminLocationDashboardTab.ADD_LOCATION)
                }
                .testTag("admin-tab-add-location"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add Location",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = if (addSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (reqSelected) AdminActiveTabColor else AdminInactiveTabColor)
                .clickable(enabled = enabled) {
                    onSelectTab(AdminLocationDashboardTab.REQUESTED)
                }
                .testTag("admin-tab-requested"),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Requested",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = if (reqSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp,
                )
                if (pendingRequestCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(HomeNavy.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (pendingRequestCount > 99) "99+" else pendingRequestCount.toString(),
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pratinjau peta mini dark-navy dengan pin oranye di tengah.
 * Menggunakan MapLibre `textureMode(true)` saat runtime agar aman dirender di atas peta utama
 * tanpa konflik z-order SurfaceView, dan otomatis memakai placeholder vektor saat Preview.
 */
@Composable
fun AdminMiniMapPreview(
    coordinate: GeoCoordinate,
    modifier: Modifier = Modifier,
    zoom: Double = 15.2,
) {
    Box(
        modifier = modifier
            .background(MapBackgroundColor)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        if (LocalInspectionMode.current) {
            AdminMiniMapPlaceholderGrid(modifier = Modifier.fillMaxSize())
        } else {
            AdminTextureMapLibreView(
                initialCenter = coordinate,
                initialZoom = zoom,
                interactive = false,
                centerCoordinate = coordinate,
                onCameraIdle = null,
                modifier = Modifier.fillMaxSize(),
            )
        }

        AdminCenterLocationPin(
            modifier = Modifier.offset(y = (-8).dp),
        )
    }
}

@Composable
private fun AdminCenterLocationPin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = HomeOrange,
            modifier = Modifier.size(34.dp),
        )
        Box(
            modifier = Modifier
                .offset(y = (-4).dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

@Composable
private fun AdminMiniMapPlaceholderGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(MapBackgroundColor)) {
        val roadColor = Color(0xFF283F5D)
        val majorRoad = Color(0xFF355075)
        val step = 28.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(roadColor, Offset(x, 0f), Offset(x, size.height), 1.2.dp.toPx())
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(roadColor, Offset(0f, y), Offset(size.width, y), 1.2.dp.toPx())
            y += step
        }
        drawLine(
            color = majorRoad,
            start = Offset(0f, size.height * 0.28f),
            end = Offset(size.width, size.height * 0.72f),
            strokeWidth = 3.dp.toPx(),
        )
        drawLine(
            color = majorRoad,
            start = Offset(size.width * 0.65f, 0f),
            end = Offset(size.width * 0.25f, size.height),
            strokeWidth = 2.5.dp.toPx(),
        )
    }
}

/**
 * Dialog layar penuh bagi Admin untuk menggeser peta / mengetuk titik koordinat lokasi olahraga
 * baru (serta opsional mengisi alamat ringkas).
 */
@Composable
private fun AdminCoordinatePickerDialog(
    initialCoordinate: GeoCoordinate,
    userLocation: GeoCoordinate,
    initialAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (coordinate: GeoCoordinate, address: String) -> Unit,
) {
    var currentTarget by remember { mutableStateOf(initialCoordinate) }
    var addressDraft by remember { mutableStateOf(initialAddress) }
    var recenterCoordinate by remember { mutableStateOf<GeoCoordinate?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            if (LocalInspectionMode.current) {
                AdminMiniMapPlaceholderGrid(modifier = Modifier.fillMaxSize())
            } else {
                AdminTextureMapLibreView(
                    initialCenter = initialCoordinate,
                    initialZoom = 16.2,
                    interactive = true,
                    centerCoordinate = recenterCoordinate,
                    onCameraIdle = { coord ->
                        currentTarget = coord
                        recenterCoordinate = null
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Pin tetap di tengah peta (geser peta untuk menepatkan lokasi)
            AdminCenterLocationPin(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-12).dp),
            )

            // Header bar atas
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.login_back),
                            contentDescription = "Batal pilih titik",
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Geser atau ketuk peta untuk menepatkan pin",
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }

                Surface(
                    onClick = {
                        currentTarget = userLocation
                        recenterCoordinate = userLocation
                    },
                    shape = CircleShape,
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Ke posisi saya",
                            tint = HomeOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Panel bawah konfirmasi koordinat & alamat opsional
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding(),
                shape = AdminSheetTopShape,
                color = HomeNavy,
                border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.7f)),
                shadowElevation = 12.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Titik Lokasi Terpilih",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = formatCoordinateLabel(currentTarget),
                            color = KuyOrange,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }

                    AdminOrangeBorderTextField(
                        value = addressDraft,
                        onValueChange = { addressDraft = it },
                        placeholder = "Alamat singkat (opsional)",
                        enabled = true,
                        isError = false,
                        singleLine = true,
                        imeAction = ImeAction.Done,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    )

                    Button(
                        onClick = { onConfirm(currentTarget, addressDraft.trim()) },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin-confirm-coordinate"),
                    ) {
                        Text(
                            text = "Pilih Lokasi Ini",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReadOnlyMapPreviewDialog(
    title: String,
    subtitle: String,
    coordinate: GeoCoordinate,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            if (LocalInspectionMode.current) {
                AdminMiniMapPlaceholderGrid(modifier = Modifier.fillMaxSize())
            } else {
                AdminTextureMapLibreView(
                    initialCenter = coordinate,
                    initialZoom = 16.5,
                    interactive = true,
                    centerCoordinate = null,
                    onCameraIdle = null,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            AdminCenterLocationPin(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-12).dp),
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.login_back),
                            contentDescription = "Tutup pratinjau peta",
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HomeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HomeBlue),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            color = HomeText.copy(alpha = 0.78f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Wrapper `MapView` MapLibre dengan `textureMode(true)` untuk komponen overlay/mini-map
 * agar bebas dari konflik z-order terhadap peta utama di belakangnya.
 */
@Composable
private fun AdminTextureMapLibreView(
    initialCenter: GeoCoordinate,
    initialZoom: Double,
    interactive: Boolean,
    centerCoordinate: GeoCoordinate?,
    onCameraIdle: ((GeoCoordinate) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context.findLifecycleOwner() }

    val mapView = remember(context) {
        MapLibre.getInstance(context)
        createAdminTextureMapView(
            context = context,
            initialCenter = initialCenter,
            initialZoom = initialZoom,
            interactive = interactive,
        )
    }

    var mapLibreMap by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }

    DisposableEffect(mapView, lifecycleOwner) {
        var isCreated = false
        var isStarted = false
        var isResumed = false
        var isDestroyed = false

        fun moveToCreated() {
            if (!isCreated && !isDestroyed) {
                mapView.onCreate(null)
                isCreated = true
            }
        }

        fun moveToStarted() {
            moveToCreated()
            if (!isStarted && !isDestroyed) {
                mapView.onStart()
                isStarted = true
            }
        }

        fun moveToResumed() {
            moveToStarted()
            if (!isResumed && !isDestroyed) {
                mapView.onResume()
                isResumed = true
            }
        }

        fun moveToPaused() {
            if (isResumed) {
                mapView.onPause()
                isResumed = false
            }
        }

        fun moveToStopped() {
            moveToPaused()
            if (isStarted) {
                mapView.onStop()
                isStarted = false
            }
        }

        fun moveToDestroyed() {
            moveToStopped()
            if (isCreated && !isDestroyed) {
                mapView.onDestroy()
                isDestroyed = true
            }
        }

        val cameraIdleListener = MapLibreMap.OnCameraIdleListener {
            val target = mapLibreMap?.cameraPosition?.target ?: return@OnCameraIdleListener
            val coord = GeoCoordinate(target.latitude, target.longitude)
            if (isValidVenueCoordinate(coord)) {
                onCameraIdle?.invoke(coord)
            }
        }

        val mapClickListener = MapLibreMap.OnMapClickListener { latLng ->
            if (interactive) {
                mapLibreMap?.animateCamera(CameraUpdateFactory.newLatLng(latLng), 300)
                val coord = GeoCoordinate(latLng.latitude, latLng.longitude)
                if (isValidVenueCoordinate(coord)) {
                    onCameraIdle?.invoke(coord)
                }
                true
            } else {
                false
            }
        }

        val lifecycle = lifecycleOwner?.lifecycle
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> moveToCreated()
                Lifecycle.Event.ON_START -> moveToStarted()
                Lifecycle.Event.ON_RESUME -> moveToResumed()
                Lifecycle.Event.ON_PAUSE -> moveToPaused()
                Lifecycle.Event.ON_STOP -> moveToStopped()
                Lifecycle.Event.ON_DESTROY -> moveToDestroyed()
                else -> Unit
            }
        }

        val componentCallbacks = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit

            @Deprecated("Deprecated in Java")
            override fun onLowMemory() {
                if (!isDestroyed) mapView.onLowMemory()
            }

            override fun onTrimMemory(level: Int) {
                if (!isDestroyed && level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
                    mapView.onLowMemory()
                }
            }
        }

        val appContext = context.applicationContext
        appContext.registerComponentCallbacks(componentCallbacks)
        if (lifecycle != null) {
            lifecycle.addObserver(lifecycleObserver)
        } else {
            moveToResumed()
        }
        moveToCreated()

        mapView.getMapAsync { map ->
            if (isDestroyed) return@getMapAsync
            configureMapLibreMap(map)
            if (!interactive) {
                map.uiSettings.apply {
                    isScrollGesturesEnabled = false
                    isZoomGesturesEnabled = false
                    isRotateGesturesEnabled = false
                    isDoubleTapGesturesEnabled = false
                    isQuickZoomGesturesEnabled = false
                }
            } else {
                map.addOnCameraIdleListener(cameraIdleListener)
                map.addOnMapClickListener(mapClickListener)
            }
            mapLibreMap = map
            map.setStyle(Style.Builder().fromUri(OpenFreeMapFiordStyleUri)) { style ->
                if (isDestroyed) return@setStyle
                applyDarkNavyMapTheme(style)
            }
        }

        onDispose {
            mapLibreMap?.let { map ->
                if (interactive) {
                    map.removeOnCameraIdleListener(cameraIdleListener)
                    map.removeOnMapClickListener(mapClickListener)
                }
            }
            mapLibreMap = null
            lifecycle?.removeObserver(lifecycleObserver)
            appContext.unregisterComponentCallbacks(componentCallbacks)
            moveToDestroyed()
        }
    }

    LaunchedEffect(mapLibreMap, centerCoordinate) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val target = centerCoordinate ?: return@LaunchedEffect
        if (isValidVenueCoordinate(target)) {
            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(target.latitude, target.longitude),
                    initialZoom,
                ),
            )
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
    )
}

private fun createAdminTextureMapView(
    context: Context,
    initialCenter: GeoCoordinate,
    initialZoom: Double,
    interactive: Boolean,
): MapView {
    val options = MapLibreMapOptions.createFromAttributes(context)
        .textureMode(true)
        .foregroundLoadColor(MapBackgroundColor.toArgb())
        .compassEnabled(false)
        .logoEnabled(false)
        .attributionEnabled(false)
        .scrollGesturesEnabled(interactive)
        .zoomGesturesEnabled(interactive)
        .rotateGesturesEnabled(false)
        .tiltGesturesEnabled(false)
        .doubleTapGesturesEnabled(interactive)
        .quickZoomGesturesEnabled(interactive)
        .camera(
            CameraPosition.Builder()
                .target(LatLng(initialCenter.latitude, initialCenter.longitude))
                .zoom(initialZoom)
                .build(),
        )
    return MapView(context, options).apply {
        setBackgroundColor(MapBackgroundColor.toArgb())
    }
}

@Preview(name = "Admin Dashboard - Add Location", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminLocationDashboardAddPreview() {
    OlahragaKuyTheme {
        AdminLocationDashboardOverlay(
            userLocation = DefaultUsuCoordinate,
            pendingRequests = SampleVenueLocationRequests,
            isLoadingRequests = false,
            requestsError = null,
            onRetryLoadRequests = {},
            onDismiss = {},
            onSubmitNewVenue = { _, _, _, _, _, _, done -> done(true, null) },
            onAcceptRequest = { _, done -> done(true, null) },
            onDeclineRequest = { _, done -> done(true, null) },
            initialTab = AdminLocationDashboardTab.ADD_LOCATION,
        )
    }
}

@Preview(name = "Admin Dashboard - Requested (Dropdown)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminLocationDashboardRequestedPreview() {
    OlahragaKuyTheme {
        AdminLocationDashboardOverlay(
            userLocation = DefaultUsuCoordinate,
            pendingRequests = SampleVenueLocationRequests,
            isLoadingRequests = false,
            requestsError = null,
            onRetryLoadRequests = {},
            onDismiss = {},
            onSubmitNewVenue = { _, _, _, _, _, _, done -> done(true, null) },
            onAcceptRequest = { _, done -> done(true, null) },
            onDeclineRequest = { _, done -> done(true, null) },
            initialTab = AdminLocationDashboardTab.REQUESTED,
            initialExpandedRequestId = null,
        )
    }
}

@Preview(name = "Admin Dashboard - Requested (Expanded)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminLocationDashboardRequestedExpandedPreview() {
    OlahragaKuyTheme {
        AdminLocationDashboardOverlay(
            userLocation = DefaultUsuCoordinate,
            pendingRequests = SampleVenueLocationRequests,
            isLoadingRequests = false,
            requestsError = null,
            onRetryLoadRequests = {},
            onDismiss = {},
            onSubmitNewVenue = { _, _, _, _, _, _, done -> done(true, null) },
            onAcceptRequest = { _, done -> done(true, null) },
            onDeclineRequest = { _, done -> done(true, null) },
            initialTab = AdminLocationDashboardTab.REQUESTED,
            initialExpandedRequestId = SampleVenueLocationRequests.first().id,
        )
    }
}
