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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.olahragakuy.pages.venuefinder.VENUE_OPERATING_HOURS_MAX_LENGTH
import com.example.olahragakuy.pages.venuefinder.VenueOperatingHoursPresets
import com.example.olahragakuy.pages.venuefinder.countVenueDescriptionWords
import com.example.olahragakuy.pages.venuefinder.createAdminVenueDirect
import com.example.olahragakuy.pages.venuefinder.isVenueDescriptionWithinLimit
import com.example.olahragakuy.pages.venuefinder.normalizeOperatingHours
import com.example.olahragakuy.pages.venuefinder.updateAdminVenueDirect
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

private val SubmissionCardStart = Color(0xFF1E3B5C)
private val SubmissionCardEnd = Color(0xFF122740)
private val PendingStatusAmber = Color(0xFFFBBF24)
private val RejectedStatusRed = Color(0xFFF87171)
private val CancelRequestRed = Color(0xFFE53935)
private val DialogSurfaceNavy = Color(0xFF162D48)

/**
 * Layar **`Pengajuan Lokasi`**:
 * menampilkan daftar pengajuan berstatus `PENDING` atau `REJECTED` milik akun bisnis
 * beserta kartu penuh berborder oranye **`+ Tambah Lokasi`**.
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
) {
    val submissions = remember(venues) { filterPendingOrRejectedVenues(venues) }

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

        Text(
            text = "Pengajuan Lokasi",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )
        Text(
            text = if (submissions.isEmpty()) {
                "Ajukan lokasi olahraga baru untuk ditinjau Admin."
            } else {
                "${submissions.size} pengajuan menunggu persetujuan atau perlu perbaikan"
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        Spacer(Modifier.height(16.dp))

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
    }
}

@Composable
internal fun AddLocationBannerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                text = "Tambah Lokasi",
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
    val isRejected = venue.approvalStatus == BusinessVenueApprovalStatus.REJECTED
    val statusLabel = if (isRejected) "Ditolak Admin" else "Menunggu ACC"
    val statusColor = if (isRejected) RejectedStatusRed else PendingStatusAmber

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
                imageUrl = venue.imageUrl,
                contentDescription = venue.name,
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
                        text = venue.name,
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
                    text = venue.sportCategory,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = venue.shortDescription.ifBlank { venue.description },
                    color = KuyText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isRejected && venue.rejectionReason.isNotBlank()) {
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
                        text = "Alasan penolakan: ${venue.rejectionReason}",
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

/**
 * Form **`Tambah Lokasi`** (`editingVenue == null`) dan **`Edit Lokasi`** (`editingVenue != null`)
 * yang digunakan bersama oleh Akun Bisnis (pengajuan moderasi) dan Admin (`isAdmin = true`,
 * langsung aktif tanpa antrean pending):
 * - Validasi penuh melalui [validateBusinessVenueForm] (termasuk jam operasional wajib &
 *   batas deskripsi 50 kata / 300 karakter dengan live counter).
 * - Upload foto via `ActivityResultContracts.PickVisualMedia` → [uploadBusinessVenuePhoto].
 * - Pilih koordinat presisi melalui [BusinessMapPinPickerDialog].
 * - Banner info re-approval hanya tampil saat Akun Bisnis mengedit venue aktif.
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
    val isEditMode = editingVenue != null
    val isEditingActiveVenue = editingVenue?.approvalStatus == BusinessVenueApprovalStatus.APPROVED &&
        editingVenue.isActive

    var name by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.name.orEmpty())
    }
    var sportCategory by rememberSaveable(editingVenue?.id) {
        mutableStateOf(
            editingVenue?.sportCategory?.let { raw ->
                if (isSupportedBusinessCategory(raw)) canonicalBusinessCategory(raw) else ""
            }.orEmpty(),
        )
    }
    var operatingHours by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.operatingHours.orEmpty())
    }
    var description by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.description.orEmpty())
    }
    var address by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.address.orEmpty())
    }
    var selectedLat by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.latitude)
    }
    var selectedLng by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.longitude)
    }
    var uploadedPhotoUrl by rememberSaveable(editingVenue?.id) {
        mutableStateOf(editingVenue?.imageUrl.orEmpty())
    }
    var localPhotoUri by remember(editingVenue?.id) { mutableStateOf<Uri?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var showValidationErrors by rememberSaveable(editingVenue?.id) { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showMapPicker by remember { mutableStateOf(false) }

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
        operatingHours = operatingHours,
    )
    val validation = remember(formInput) {
        validateBusinessVenueForm(input = formInput, allowPendingLocalPhoto = false)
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
        uploadBusinessVenuePhoto(
            context = context,
            uri = uri,
            onSuccess = { url ->
                uploadedPhotoUrl = url
                isUploadingPhoto = false
                uploadError = null
                Toast.makeText(context, "Foto lokasi berhasil diunggah", Toast.LENGTH_SHORT).show()
            },
            onError = { message ->
                isUploadingPhoto = false
                uploadError = message
            },
            onWaiting = {
                Toast.makeText(
                    context,
                    "Upload foto tertunda. Menunggu koneksi jaringan...",
                    Toast.LENGTH_SHORT,
                ).show()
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        KuyBackButton(
            onClick = { if (!isSubmitting) onBack() },
            enabled = !isSubmitting,
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = if (isEditMode) "Edit Lokasi" else "Tambah Lokasi",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
        )
        Text(
            text = when {
                isAdmin && isEditMode ->
                    "Perbarui detail lokasi olahraga. Perubahan akan langsung aktif di peta."
                isAdmin ->
                    "Tambahkan lokasi olahraga baru agar langsung aktif tampil di peta OlahragaKuy."
                isEditMode ->
                    "Perbarui detail lokasi olahraga Anda lalu kirim untuk ditinjau Admin."
                else ->
                    "Lengkapi informasi lokasi olahraga untuk ditampilkan di peta OlahragaKuy."
            },
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
        )

        if (!isAdmin && isEditingActiveVenue) {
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
                        text = "Menyimpan perubahan pada lokasi aktif akan memindahkan statusnya ke Menunggu ACC dan menyembunyikannya sementara dari peta umum hingga disetujui ulang oleh Admin.",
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
        BusinessFormFieldLabel(text = "Nama Lokasi *")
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
                    text = "Contoh: BolaKuy Arena",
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

        // Dropdown Kategori
        BusinessFormFieldLabel(text = "Kategori Olahraga *")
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
                        text = sportCategory.ifBlank { "Pilih kategori olahraga" },
                        color = if (sportCategory.isNotBlank()) Color.White else KuyText.copy(alpha = 0.48f),
                        fontFamily = Poppins,
                        fontSize = 14.sp,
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
                onDismissRequest = { showCategoryDropdown = false },
                modifier = Modifier.background(DialogSurfaceNavy),
            ) {
                BusinessVenueCategories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category,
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

        // Jam Operasional (preset cepat 1-tap + input custom)
        BusinessFormFieldLabel(text = "Jam Operasional *")
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val normalizedCurrentHours = normalizeOperatingHours(operatingHours)
            VenueOperatingHoursPresets.forEach { preset ->
                val isSelected = normalizedCurrentHours.equals(preset, ignoreCase = true)
                Surface(
                    onClick = {
                        if (!isSubmitting) {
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
                        text = preset,
                        color = if (isSelected) HomeOrange else HomeText.copy(alpha = 0.88f),
                        fontFamily = Poppins,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        OutlinedTextField(
            value = operatingHours,
            onValueChange = { next ->
                if (next.length <= VENUE_OPERATING_HOURS_MAX_LENGTH) {
                    operatingHours = next
                    submitError = null
                }
            },
            enabled = !isSubmitting,
            singleLine = true,
            isError = showValidationErrors && validation.operatingHoursError != null,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(18.dp),
                )
            },
            placeholder = {
                Text(
                    text = "Contoh: 06:00 - 22:00 WIB atau 24 Jam",
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    color = KuyText.copy(alpha = 0.45f),
                )
            },
            supportingText = {
                val err = if (showValidationErrors) validation.operatingHoursError else null
                Text(
                    text = err ?: "${operatingHours.trim().length}/$VENUE_OPERATING_HOURS_MAX_LENGTH",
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

        Spacer(Modifier.height(10.dp))

        // Deskripsi (maks 50 kata / 300 karakter + live counter)
        val descWordCount = countVenueDescriptionWords(description)
        val isDescOverLimit = !isVenueDescriptionWithinLimit(description)
        BusinessFormFieldLabel(text = "Deskripsi Lokasi *")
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
                    text = "Jelaskan fasilitas dan suasana tempat olahraga (maks. 50 kata)...",
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    color = KuyText.copy(alpha = 0.45f),
                )
            },
            supportingText = {
                val err = if (showValidationErrors) validation.descriptionError else null
                val counterText = "$descWordCount/$VENUE_DESCRIPTION_MAX_WORDS kata • " +
                    "${description.length}/$VENUE_DESCRIPTION_MAX_CHARS"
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
        BusinessFormFieldLabel(text = "Alamat / Patokan (Opsional)")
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
                    text = "Contoh: Jl. Dr. Mansyur No. 18, Medan",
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
        BusinessFormFieldLabel(text = "Foto & Titik Lokasi *")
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
                        isUploadingPhoto -> "Mengunggah foto..."
                        uploadedPhotoUrl.isNotBlank() -> "Foto siap diunggah"
                        else -> "Ketuk untuk pilih foto"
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
                        overlayHint = "Ubah Titik",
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
                        ?: "Ketuk untuk pilih pin peta",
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
                if (!validation.isValid) {
                    submitError = validation.firstError
                    return@Button
                }
                if (isPreview) {
                    onSubmitted()
                    return@Button
                }
                isSubmitting = true
                if (isAdmin) {
                    if (editingVenue == null) {
                        createAdminVenueDirect(
                            input = formInput,
                            onSuccess = {
                                isSubmitting = false
                                Toast.makeText(
                                    context,
                                    "Lokasi berhasil disimpan dan langsung aktif di peta.",
                                    Toast.LENGTH_SHORT,
                                ).show()
                                onSubmitted()
                            },
                            onError = { message ->
                                isSubmitting = false
                                submitError = message
                            },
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
                                    "Perubahan lokasi berhasil disimpan.",
                                    Toast.LENGTH_SHORT,
                                ).show()
                                onSubmitted()
                            },
                            onError = { message ->
                                isSubmitting = false
                                submitError = message
                            },
                        )
                    }
                } else if (editingVenue == null) {
                    submitBusinessVenue(
                        input = formInput,
                        onSuccess = {
                            isSubmitting = false
                            Toast.makeText(
                                context,
                                "Pengajuan lokasi berhasil dikirim untuk ditinjau Admin",
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSubmitted()
                        },
                        onError = { message ->
                            isSubmitting = false
                            submitError = message
                        },
                    )
                } else {
                    val noteText = if (isEditingActiveVenue) {
                        "Lokasi aktif diperbarui dan diajukan ulang untuk verifikasi Admin."
                    } else {
                        "Pengajuan lokasi diperbarui dan diajukan ulang ke Admin."
                    }
                    editAndResubmitBusinessVenue(
                        venueId = editingVenue.id,
                        input = formInput,
                        ownerName = editingVenue.ownerName,
                        note = noteText,
                        onSuccess = {
                            isSubmitting = false
                            Toast.makeText(
                                context,
                                "Perubahan lokasi berhasil diajukan ulang ke Admin",
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSubmitted()
                        },
                        onError = { message ->
                            isSubmitting = false
                            submitError = message
                        },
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
                        isAdmin && isEditMode -> "Simpan Perubahan"
                        isAdmin -> "Simpan & Aktifkan"
                        isEditMode -> "Simpan & Ajukan Ulang"
                        else -> "Request"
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

@Composable
private fun BusinessPhotoPickerBox(
    localUri: Uri?,
    uploadedUrl: String,
    isUploading: Boolean,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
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
                contentDescription = "Foto lokasi terpilih",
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
                    text = "Mengunggah...",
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
                    contentDescription = "Pilih Foto",
                    tint = HomeOrange,
                    modifier = Modifier.size(34.dp),
                )
                Text(
                    text = "Photo",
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
                    text = "Ganti Foto",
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
                contentDescription = "Pilih Titik Peta",
                tint = HomeOrange,
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = "Pilih Peta",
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
 * Layar **`Detail Pengajuan Lokasi`** untuk pengajuan berstatus `PENDING` atau `REJECTED`:
 * - Jika `PENDING`: tombol merah penuh **`Cancel Request`** → dialog konfirmasi → Hard Delete.
 * - Jika `REJECTED`: tampilkan alasan penolakan (`rejectionReason`) + tombol oranye penuh
 *   **`Edit & Ajukan Ulang`**.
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
    val isRejected = venue.approvalStatus == BusinessVenueApprovalStatus.REJECTED

    var showCancelDialog by rememberSaveable { mutableStateOf(false) }
    var isCancelling by rememberSaveable { mutableStateOf(false) }
    var cancelError by rememberSaveable { mutableStateOf<String?>(null) }

    if (showCancelDialog) {
        ConfirmCancelSubmissionDialog(
            venueName = venue.name,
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
                cancelPendingBusinessVenue(
                    venue = venue,
                    onSuccess = {
                        isCancelling = false
                        showCancelDialog = false
                        Toast.makeText(
                            context,
                            "Pengajuan \"${venue.name}\" berhasil dibatalkan",
                            Toast.LENGTH_SHORT,
                        ).show()
                        onCancelled()
                    },
                    onError = { message ->
                        isCancelling = false
                        cancelError = message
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

        KuyBackButton(onClick = onBack)

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Detail Pengajuan",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
            )
            SubmissionStatusPill(
                label = if (isRejected) "Ditolak Admin" else "Menunggu ACC",
                accentColor = if (isRejected) RejectedStatusRed else PendingStatusAmber,
            )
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
                            text = "Catatan Penolakan Admin",
                            color = RejectedStatusRed,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = venue.rejectionReason.ifBlank {
                                "Pengajuan belum dapat disetujui. Silakan perbarui informasi lokasi lalu ajukan ulang."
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
            imageUrl = venue.imageUrl,
            contentDescription = venue.name,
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
                    text = "Informasi Lokasi Diajukan",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                HorizontalDivider(color = HomeBlue.copy(alpha = 0.75f))
                SubmissionDetailRow(label = "Nama Lokasi", value = venue.name)
                SubmissionDetailRow(label = "Kategori", value = venue.sportCategory)
                SubmissionDetailRow(
                    label = "Jam Operasional",
                    value = venue.operatingHours.ifBlank { "-" },
                )
                if (venue.address.isNotBlank()) {
                    SubmissionDetailRow(label = "Alamat", value = venue.address)
                }
                SubmissionDetailRow(label = "Deskripsi", value = venue.description)
                SubmissionDetailRow(
                    label = "Diajukan pada",
                    value = formatIndonesianDate(venue.createdAtMillis),
                )
                SubmissionDetailRow(
                    label = "Update terakhir",
                    value = formatIndonesianDate(venue.updatedAtMillis),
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
                text = "Titik Peta",
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
            )
            Text(
                text = formatBusinessCoordinate(venue.coordinate),
                color = KuyOrange,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
            )
        }

        Spacer(Modifier.height(8.dp))

        BusinessVenueMiniMap(
            coordinate = venue.coordinate,
            height = 158.dp,
        )

        Spacer(Modifier.height(24.dp))

        if (isRejected) {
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
                    text = "Edit & Ajukan Ulang",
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
                    text = "Cancel Request",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                )
            }
        }

        Spacer(Modifier.height(28.dp))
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
    isCancelling: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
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
                        text = "Batalkan Pengajuan?",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Pengajuan lokasi \"$venueName\" akan dihapus permanen dari antrean persetujuan Admin dan tercatat sebagai dibatalkan di History Pengajuan.",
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
                                text = "Kembali",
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
                                    text = "Batalkan",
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
            text = "Belum Ada Pengajuan Berjalan",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tekan tombol + Tambah Lokasi di atas untuk mengajukan tempat olahraga baru ke peta OlahragaKuy.",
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

@Preview(name = "Pengajuan Lokasi - List", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionListScreenPreview() {
    OlahragaKuyTheme {
        BusinessSubmissionListScreen(
            venues = SampleBusinessVenues,
            onBack = {},
            onAddNewLocation = {},
            onSelectSubmission = {},
        )
    }
}

@Preview(name = "Form Tambah Lokasi - Business", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenCreatePreview() {
    OlahragaKuyTheme {
        BusinessVenueFormScreen(
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Form Tambah Lokasi - Admin", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenAdminCreatePreview() {
    OlahragaKuyTheme {
        BusinessVenueFormScreen(
            onBack = {},
            onSubmitted = {},
            isAdmin = true,
        )
    }
}

@Preview(name = "Form Edit Lokasi Aktif", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueFormScreenEditActivePreview() {
    OlahragaKuyTheme {
        BusinessVenueFormScreen(
            editingVenue = SampleBusinessVenues.first(),
            onBack = {},
            onSubmitted = {},
        )
    }
}

@Preview(name = "Detail Pengajuan - Pending", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailPendingPreview() {
    OlahragaKuyTheme {
        BusinessSubmissionDetailScreen(
            venue = SampleBusinessVenues[1],
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}

@Preview(name = "Detail Pengajuan - Rejected", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessSubmissionDetailRejectedPreview() {
    OlahragaKuyTheme {
        BusinessSubmissionDetailScreen(
            venue = SampleBusinessVenues[2],
            onBack = {},
            onEditAndResubmit = {},
            onCancelled = {},
        )
    }
}
