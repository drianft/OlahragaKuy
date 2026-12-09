package com.example.olahragakuy.pages.business

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.pages.venuefinder.approveVenueClaimRequest
import com.example.olahragakuy.pages.venuefinder.localizedVenueCategoryLabel
import com.example.olahragakuy.pages.venuefinder.rejectVenueClaimRequest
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
import com.example.olahragakuy.ui.i18n.venue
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

private val ClaimCardStart = Color(0xFF1E3B5C)
private val ClaimCardEnd = Color(0xFF122740)
private val ClaimDialogSurface = Color(0xFF162D48)
private val ClaimPendingAmber = Color(0xFFFBBF24)
private val ClaimApprovedGreen = Color(0xFF4ADE80)
private val ClaimRejectedRed = Color(0xFFF87171)
private val ClaimCancelledGray = Color(0xFF94A3B8)
private val ClaimActionRed = Color(0xFFE53935)
private val ClaimBadgeCyan = Color(0xFF38BDF8)

/**
 * Dialog formulir klaim kepemilikan venue buatan Admin (`Unclaimed` -> `Business`).
 * Digunakan dari pintu masuk peta (`VenueFinderScreen`) maupun tombol **`Ajukan Ulang`**
 * pada tab `Klaim Lokasi` di layar `Pengajuan Lokasi`.
 */
@Composable
fun VenueClaimRequestDialog(
    venueId: String,
    venueName: String,
    sportCategory: String,
    currentBusinessName: String,
    onDismiss: () -> Unit,
    onSubmitted: () -> Unit,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration

    var proofNote by rememberSaveable(venueId) { mutableStateOf("") }
    var uploadedPhotoUrl by rememberSaveable(venueId) { mutableStateOf("") }
    var localPhotoUri by remember(venueId) { mutableStateOf<Uri?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var showValidationError by rememberSaveable(venueId) { mutableStateOf(false) }

    val validation = remember(proofNote, uploadedPhotoUrl, language) {
        validateVenueClaimInput(
            proofNote = proofNote,
            proofImageUrl = uploadedPhotoUrl,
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
            uploadedPhotoUrl = "https://images.unsplash.com/photo-1546519638-68e109498ffc"
            return@rememberLauncherForActivityResult
        }
        isUploadingPhoto = true
        val resolvedLanguage = AppLanguageHolder.resolve(context)
        val resolvedStrings = AppStringsProvider.get(resolvedLanguage)
        uploadBusinessVenuePhoto(
            context = context,
            uri = uri,
            language = resolvedLanguage,
            onSuccess = { url ->
                uploadedPhotoUrl = url
                isUploadingPhoto = false
                uploadError = null
                Toast.makeText(
                    context,
                    resolvedStrings.businessClaimModeration.toastClaimPhotoUploaded,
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
                    resolvedStrings.businessVenueUi.toastPhotoUploadWaiting,
                    Toast.LENGTH_SHORT,
                ).show()
            },
        )
    }

    val isBusy = isSubmitting || isUploadingPhoto
    val cleanBusinessName = currentBusinessName.trim()

    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ClaimDialogSurface,
                border = BorderStroke(1.2.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(HomeOrange.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = HomeOrange,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = claimStrings.claimDialogTitle,
                                    color = Color.White,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                )
                                Text(
                                    text = claimStrings.claimDialogSubtitle,
                                    color = HomeText.copy(alpha = 0.72f),
                                    fontFamily = Poppins,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }

                        Surface(
                            onClick = { if (!isBusy) onDismiss() },
                            shape = CircleShape,
                            color = HomeBlue.copy(alpha = 0.45f),
                            modifier = Modifier.size(30.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = claimStrings.claimDialogCloseContentDescription,
                                    tint = HomeText,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Info read-only venue & nama bisnis pengaju
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = KuyNavy.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, HomeBlue.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ClaimReadOnlyMetaRow(
                                label = claimStrings.claimMetaVenueLabel,
                                value = venueName.ifBlank { "-" },
                            )
                            ClaimReadOnlyMetaRow(
                                label = strings.businessVenueUi.detailLabelCategory,
                                value = if (sportCategory.isBlank()) {
                                    strings.venue.categoryDefaultSport
                                } else {
                                    localizedVenueCategoryLabel(sportCategory, strings)
                                },
                            )
                            ClaimReadOnlyMetaRow(
                                label = claimStrings.claimMetaBusinessNameLabel,
                                value = cleanBusinessName.ifEmpty {
                                    claimStrings.claimMetaBusinessNameFallback
                                },
                                valueMuted = cleanBusinessName.isEmpty(),
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Input wajib: Catatan Verifikasi & Kontak WhatsApp
                    Text(
                        text = "${strings.business.claimProofNoteLabel} *",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(6.dp))

                    val proofNoteError = if (showValidationError) validation.proofNoteError else null
                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { next ->
                            if (next.length <= VENUE_CLAIM_PROOF_MAX_LENGTH) {
                                proofNote = next
                                submitError = null
                            }
                        },
                        enabled = !isSubmitting,
                        placeholder = {
                            Text(
                                text = claimStrings.claimProofNotePlaceholder,
                                color = KuyText.copy(alpha = 0.5f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        },
                        isError = proofNoteError != null,
                        minLines = 3,
                        maxLines = 5,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = HomeBlue,
                            errorBorderColor = KuyError,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.7f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            cursorColor = HomeOrange,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = proofNoteError
                                ?: claimStrings.formatClaimProofNoteMinChars(VENUE_CLAIM_PROOF_MIN_LENGTH),
                            color = if (proofNoteError != null) KuyError else HomeText.copy(alpha = 0.6f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${proofNote.trim().length}/$VENUE_CLAIM_PROOF_MAX_LENGTH",
                            color = HomeText.copy(alpha = 0.65f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Input opsional: Foto Bukti Usaha / Plang
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = claimStrings.claimProofPhotoLabel,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if ((uploadedPhotoUrl.isNotBlank() || localPhotoUri != null) && !isBusy) {
                            TextButton(
                                onClick = {
                                    uploadedPhotoUrl = ""
                                    localPhotoUri = null
                                    uploadError = null
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = claimStrings.claimRemovePhotoButton,
                                    color = ClaimRejectedRed,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    val previewPhotoModel: Any? = localPhotoUri ?: uploadedPhotoUrl.takeIf { it.isNotBlank() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (previewPhotoModel != null) 150.dp else 92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KuyNavy.copy(alpha = 0.72f))
                            .border(
                                width = 1.dp,
                                color = if (uploadError != null) KuyError else HomeBlue,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable(enabled = !isBusy) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (previewPhotoModel != null) {
                            SubcomposeAsyncImage(
                                model = previewPhotoModel,
                                contentDescription = claimStrings.claimProofPhotoPreviewContentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            color = HomeOrange,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                },
                            )
                            if (isUploadingPhoto) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            color = HomeOrange,
                                            strokeWidth = 2.2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = strings.businessVenueUi.photoStatusUploading,
                                            color = Color.White,
                                            fontFamily = Poppins,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.Black.copy(alpha = 0.62f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp),
                                ) {
                                    Text(
                                        text = claimStrings.claimTapToChangePhoto,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = HomeOrange,
                                    modifier = Modifier.size(26.dp),
                                )
                                Column {
                                    Text(
                                        text = claimStrings.claimAttachProofPhotoTitle,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp,
                                    )
                                    Text(
                                        text = claimStrings.claimAttachProofPhotoSubtitle,
                                        color = HomeText.copy(alpha = 0.65f),
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                    }

                    if (!uploadError.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = uploadError.orEmpty(),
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

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { if (!isBusy) onDismiss() },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.2.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Text(
                                text = strings.common.cancel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                            )
                        }

                        Button(
                            onClick = {
                                if (isBusy) return@Button
                                showValidationError = true
                                submitError = null
                                if (!validation.isValid) {
                                    return@Button
                                }
                                if (isPreview) {
                                    onSubmitted()
                                    return@Button
                                }
                                isSubmitting = true
                                val resolvedLanguage = AppLanguageHolder.resolve(context)
                                submitVenueClaimRequest(
                                    venueId = venueId,
                                    venueName = venueName,
                                    sportCategory = sportCategory,
                                    proofNote = proofNote,
                                    proofImageUrl = uploadedPhotoUrl,
                                    language = resolvedLanguage,
                                    onSuccess = {
                                        isSubmitting = false
                                        Toast.makeText(
                                            context,
                                            AppStringsProvider.get(context).businessClaimModeration.toastClaimSubmitted,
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
                                        onDismiss()
                                    },
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                                disabledContentColor = Color.White.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(46.dp),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.common.sending,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            } else {
                                Text(
                                    text = claimStrings.claimSubmitButton,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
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
private fun ClaimReadOnlyMetaRow(
    label: String,
    value: String,
    valueMuted: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = HomeText.copy(alpha = 0.68f),
            fontFamily = Poppins,
            fontSize = 12.sp,
            modifier = Modifier.width(104.dp),
        )
        Text(
            text = ": ",
            color = HomeText.copy(alpha = 0.55f),
            fontFamily = Poppins,
            fontSize = 12.sp,
        )
        Text(
            text = value,
            color = if (valueMuted) HomeText.copy(alpha = 0.7f) else Color.White,
            fontFamily = Poppins,
            fontWeight = if (valueMuted) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Konten tab **`Klaim Lokasi`** pada layar `Pengajuan Lokasi` milik Akun Bisnis.
 * Menampilkan daftar klaim beserta aksi **`Batalkan Klaim`** (untuk `PENDING`) dan
 * **`Ajukan Ulang`** (untuk `REJECTED`).
 */
@Composable
fun BusinessVenueClaimsTabContent(
    claims: List<VenueClaimRequestItem>,
    currentBusinessName: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    var cancellingClaim by remember { mutableStateOf<VenueClaimRequestItem?>(null) }
    var isCancelling by remember { mutableStateOf(false) }
    var cancelError by remember { mutableStateOf<String?>(null) }
    var resubmitClaim by remember { mutableStateOf<VenueClaimRequestItem?>(null) }

    val activeCancelTarget = cancellingClaim
    if (activeCancelTarget != null) {
        ConfirmCancelClaimDialog(
            venueName = activeCancelTarget.venueName,
            isCancelling = isCancelling,
            errorMessage = cancelError,
            onDismiss = {
                if (!isCancelling) {
                    cancellingClaim = null
                    cancelError = null
                }
            },
            onConfirm = {
                if (isCancelling) return@ConfirmCancelClaimDialog
                cancelError = null
                if (isPreview) {
                    cancellingClaim = null
                    return@ConfirmCancelClaimDialog
                }
                isCancelling = true
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                cancelVenueClaimRequest(
                    claim = activeCancelTarget,
                    language = resolvedLanguage,
                    onSuccess = {
                        isCancelling = false
                        cancellingClaim = null
                        Toast.makeText(
                            context,
                            AppStringsProvider.get(context).businessClaimModeration.formatToastClaimCancelled(
                                activeCancelTarget.venueName,
                            ),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onError = { message ->
                        isCancelling = false
                        cancelError = message
                    },
                    onConflict = { conflictMessage ->
                        isCancelling = false
                        cancellingClaim = null
                        cancelError = null
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                    },
                )
            },
        )
    }

    val activeResubmitTarget = resubmitClaim
    if (activeResubmitTarget != null) {
        VenueClaimRequestDialog(
            venueId = activeResubmitTarget.venueId,
            venueName = activeResubmitTarget.venueName,
            sportCategory = activeResubmitTarget.sportCategory,
            currentBusinessName = currentBusinessName.ifBlank { activeResubmitTarget.claimantBusinessName },
            onDismiss = { resubmitClaim = null },
            onSubmitted = { resubmitClaim = null },
        )
    }

    when {
        isLoading && claims.isEmpty() -> {
            Box(
                modifier = modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = HomeOrange)
            }
        }

        !errorMessage.isNullOrBlank() && claims.isEmpty() -> {
            ClaimTabErrorState(
                message = errorMessage,
                onRetry = onRetry,
                modifier = modifier.fillMaxWidth(),
            )
        }

        claims.isEmpty() -> {
            BusinessClaimEmptyState(modifier = modifier.fillMaxWidth())
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(
                    items = claims,
                    key = { it.id },
                ) { claim ->
                    BusinessVenueClaimCard(
                        claim = claim,
                        onCancelClick = {
                            cancelError = null
                            cancellingClaim = claim
                        },
                        onResubmitClick = {
                            resubmitClaim = claim
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BusinessVenueClaimCard(
    claim: VenueClaimRequestItem,
    onCancelClick: () -> Unit,
    onResubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration
    val statusLabel = claim.status.localizedLabel(strings)
    val statusColor = when (claim.status) {
        VenueClaimRequestStatus.PENDING -> ClaimPendingAmber
        VenueClaimRequestStatus.APPROVED -> ClaimApprovedGreen
        VenueClaimRequestStatus.REJECTED -> ClaimRejectedRed
        VenueClaimRequestStatus.CANCELLED -> ClaimCancelledGray
    }
    val localizedCategory = localizedVenueCategoryLabel(claim.sportCategory, strings)
    val displayMillis = maxOf(claim.updatedAtMillis, claim.createdAtMillis)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(ClaimCardStart, ClaimCardEnd)))
            .border(1.1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = claim.venueName,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = localizedCategory,
                        color = KuyOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }

                Spacer(Modifier.width(8.dp))

                ClaimStatusPill(
                    label = statusLabel,
                    color = statusColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (claim.proofNote.isNotBlank()) {
                        Text(
                            text = claim.proofNote,
                            color = HomeText.copy(alpha = 0.88f),
                            fontFamily = Poppins,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = HomeText.copy(alpha = 0.65f),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = formatIndonesianDate(displayMillis, language = language),
                                color = HomeText.copy(alpha = 0.72f),
                                fontFamily = Poppins,
                                fontSize = 11.5.sp,
                            )
                        }

                        if (claim.proofImageUrl.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = ClaimBadgeCyan,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = claimStrings.claimProofPhotoTag,
                                    color = ClaimBadgeCyan,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }

                if (claim.proofImageUrl.isNotBlank()) {
                    SubcomposeAsyncImage(
                        model = claim.proofImageUrl,
                        contentDescription = claimStrings.claimProofThumbnailContentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, HomeBlue, RoundedCornerShape(10.dp)),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(KuyNavy),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = HomeOrange,
                                    strokeWidth = 1.8.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        },
                    )
                }
            }

            if (claim.status == VenueClaimRequestStatus.REJECTED && claim.rejectionReason.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ClaimRejectedRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ClaimRejectedRed.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ClaimRejectedRed,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(15.dp),
                        )
                        Text(
                            text = strings.businessVenueUi.formatRejectionReasonPrefix(claim.rejectionReason),
                            color = ClaimRejectedRed,
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
            }

            when (claim.status) {
                VenueClaimRequestStatus.PENDING -> {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.2.dp, ClaimActionRed.copy(alpha = 0.85f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ClaimActionRed),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.business.cancelClaimAction,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                    }
                }

                VenueClaimRequestStatus.REJECTED -> {
                    Button(
                        onClick = onResubmitClick,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.business.resubmitLocationButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                        )
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun ConfirmCancelClaimDialog(
    venueName: String,
    isCancelling: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val claimStrings = strings.businessClaimModeration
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
                color = ClaimDialogSurface,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ClaimActionRed.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = ClaimActionRed,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = claimStrings.confirmCancelClaimTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = claimStrings.formatConfirmCancelClaimMessage(venueName),
                        color = HomeText.copy(alpha = 0.82f),
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = errorMessage,
                            color = KuyError,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isCancelling,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.2.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                        ) {
                            Text(
                                text = strings.common.back,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }

                        Button(
                            onClick = onConfirm,
                            enabled = !isCancelling,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ClaimActionRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                        ) {
                            if (isCancelling) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Text(
                                    text = claimStrings.confirmCancelClaimConfirmButton,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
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

/**
 * Konten tab **`Klaim Lokasi`** pada layar `Permintaan Lokasi` khusus Admin.
 */
@Composable
fun AdminVenueClaimsTabContent(
    pendingClaims: List<VenueClaimRequestItem>,
    onSelectClaim: (VenueClaimRequestItem) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
) {
    when {
        isLoading && pendingClaims.isEmpty() -> {
            Box(
                modifier = modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = HomeOrange)
            }
        }

        !errorMessage.isNullOrBlank() && pendingClaims.isEmpty() -> {
            ClaimTabErrorState(
                message = errorMessage,
                onRetry = onRetry,
                modifier = modifier.fillMaxWidth(),
            )
        }

        pendingClaims.isEmpty() -> {
            AdminClaimEmptyState(modifier = modifier.fillMaxWidth())
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(
                    items = pendingClaims,
                    key = { it.id },
                ) { claim ->
                    AdminVenueClaimCard(
                        claim = claim,
                        onClick = { onSelectClaim(claim) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminVenueClaimCard(
    claim: VenueClaimRequestItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration
    val localizedCategory = localizedVenueCategoryLabel(claim.sportCategory, strings)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(ClaimCardStart, ClaimCardEnd)))
            .border(1.1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = claim.venueName,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = localizedCategory,
                        color = KuyOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }

                Spacer(Modifier.width(8.dp))

                ClaimStatusPill(
                    label = strings.business.claimVenueTitle,
                    color = ClaimBadgeCyan,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = claim.claimantBusinessName,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = HomeText.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = claimStrings.formatAdminClaimAccountPrefix(claim.claimantName),
                    color = HomeText.copy(alpha = 0.8f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (claim.proofNote.isNotBlank()) {
                Text(
                    text = claim.proofNote,
                    color = HomeText.copy(alpha = 0.86f),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = HomeText.copy(alpha = 0.65f),
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = formatIndonesianDate(claim.createdAtMillis, language = language),
                        color = HomeText.copy(alpha = 0.72f),
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                    )
                }

                if (claim.proofImageUrl.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = ClaimBadgeCyan,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = claimStrings.adminClaimHasProofPhoto,
                            color = ClaimBadgeCyan,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Layar **`Tinjau Klaim Lokasi`** khusus Admin untuk memverifikasi bukti klaim venue
 * *unclaimed* lalu memilih **`Setujui (ACC)`** atau **`Tolak`** (alasan wajib).
 */
@Composable
fun AdminVenueClaimDetailScreen(
    claim: VenueClaimRequestItem,
    onBack: () -> Unit,
    onModerationCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration
    val localizedCategory = localizedVenueCategoryLabel(claim.sportCategory, strings)

    var isApproving by rememberSaveable(claim.id) { mutableStateOf(false) }
    var isRejecting by rememberSaveable(claim.id) { mutableStateOf(false) }
    var showRejectDialog by rememberSaveable(claim.id) { mutableStateOf(false) }
    var actionError by rememberSaveable(claim.id) { mutableStateOf<String?>(null) }
    var rejectDialogError by rememberSaveable(claim.id) { mutableStateOf<String?>(null) }

    val isProcessing = isApproving || isRejecting

    BackHandler(enabled = !isProcessing) {
        onBack()
    }

    if (showRejectDialog) {
        AdminRejectVenueClaimDialog(
            venueName = claim.venueName,
            businessName = claim.claimantBusinessName,
            isSubmitting = isRejecting,
            serverError = rejectDialogError,
            onDismiss = {
                if (!isRejecting) {
                    showRejectDialog = false
                    rejectDialogError = null
                }
            },
            onConfirmReject = { reason ->
                if (isRejecting) return@AdminRejectVenueClaimDialog
                rejectDialogError = null
                if (isPreview) {
                    showRejectDialog = false
                    onModerationCompleted()
                    return@AdminRejectVenueClaimDialog
                }
                isRejecting = true
                val resolvedLanguage = AppLanguageHolder.resolve(context)
                rejectVenueClaimRequest(
                    claim = claim,
                    rejectionReason = reason,
                    language = resolvedLanguage,
                    onSuccess = {
                        isRejecting = false
                        showRejectDialog = false
                        Toast.makeText(
                            context,
                            AppStringsProvider.get(context).businessClaimModeration.formatToastClaimRejected(
                                claim.venueName,
                            ),
                            Toast.LENGTH_SHORT,
                        ).show()
                        onModerationCompleted()
                    },
                    onError = { message ->
                        isRejecting = false
                        rejectDialogError = message
                    },
                    onConflict = { conflictMessage ->
                        isRejecting = false
                        showRejectDialog = false
                        rejectDialogError = null
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                        onBack()
                    },
                )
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
            title = claimStrings.adminClaimReviewTitle,
            onBackClick = { if (!isProcessing) onBack() },
            backEnabled = !isProcessing,
            containerColor = HomeNavy,
            showDivider = true,
            actions = {
                ClaimStatusPill(
                    label = strings.business.claimVenueTitle,
                    color = ClaimBadgeCyan,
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
            Spacer(Modifier.height(16.dp))

            Text(
                text = claimStrings.adminClaimReviewSubtitle,
                color = HomeText.copy(alpha = 0.76f),
                fontFamily = Poppins,
                fontSize = 12.5.sp,
            )

            Spacer(Modifier.height(18.dp))

            // Kartu informasi lengkap klaim
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = KuyNavy,
                border = BorderStroke(1.1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ClaimDetailInfoRow(label = strings.businessVenueUi.detailLabelVenueName, value = claim.venueName)
                    ClaimDetailInfoRow(label = strings.businessVenueUi.detailLabelCategory, value = localizedCategory)
                    HorizontalDivider(color = HomeBlue.copy(alpha = 0.45f))
                    ClaimDetailInfoRow(
                        label = claimStrings.claimMetaBusinessNameLabel,
                        value = claim.claimantBusinessName,
                    )
                    ClaimDetailInfoRow(
                        label = claimStrings.adminClaimDetailAccountNameLabel,
                        value = claim.claimantName,
                    )
                    ClaimDetailInfoRow(
                        label = strings.businessVenueUi.detailLabelSubmittedAt,
                        value = formatIndonesianDateTime(claim.createdAtMillis, language = language),
                    )
                    HorizontalDivider(color = HomeBlue.copy(alpha = 0.45f))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = claimStrings.adminClaimDetailNoteLabel,
                            color = HomeText.copy(alpha = 0.7f),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = claim.proofNote.ifBlank { "-" },
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        )
                    }
                }
            }

            if (claim.proofImageUrl.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = claimStrings.adminClaimDetailPhotoHeader,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))
                SubcomposeAsyncImage(
                    model = claim.proofImageUrl,
                    contentDescription = claimStrings.formatAdminClaimDetailPhotoContentDescription(claim.venueName),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, HomeBlue, RoundedCornerShape(16.dp)),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(KuyNavy),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = HomeOrange)
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(KuyNavy),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = claimStrings.adminClaimDetailPhotoLoadError,
                                color = HomeText.copy(alpha = 0.7f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        }
                    },
                )
            }

            if (!actionError.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = KuyError.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, KuyError.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = actionError.orEmpty(),
                        color = KuyError,
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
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
                    approveVenueClaimRequest(
                        claim = claim,
                        language = resolvedLanguage,
                        onSuccess = {
                            isApproving = false
                            Toast.makeText(
                                context,
                                AppStringsProvider.get(context).businessClaimModeration.formatToastClaimApproved(
                                    venueName = claim.venueName,
                                    businessName = claim.claimantBusinessName,
                                ),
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
                            Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                            onBack()
                        },
                    )
                },
                enabled = !isProcessing,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                    disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f),
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (isApproving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = claimStrings.adminApprovingLabel,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.business.approveActionButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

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
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.4.dp, ClaimActionRed.copy(alpha = 0.85f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ClaimActionRed),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.business.rejectActionButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                )
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun AdminRejectVenueClaimDialog(
    venueName: String,
    businessName: String,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onConfirmReject: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val claimStrings = strings.businessClaimModeration
    var reason by rememberSaveable(venueName, businessName) { mutableStateOf("") }
    var localError by rememberSaveable(venueName, businessName) { mutableStateOf<String?>(null) }
    val displayError = localError ?: serverError

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ClaimDialogSurface,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = claimStrings.adminRejectClaimDialogTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = claimStrings.formatAdminRejectClaimDialogMessage(
                            venueName = venueName,
                            businessName = businessName,
                        ),
                        color = HomeText.copy(alpha = 0.8f),
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { next ->
                            if (next.length <= VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH) {
                                reason = next
                                localError = null
                            }
                        },
                        enabled = !isSubmitting,
                        placeholder = {
                            Text(
                                text = claimStrings.adminRejectClaimPlaceholder,
                                color = KuyText.copy(alpha = 0.5f),
                                fontFamily = Poppins,
                                fontSize = 12.5.sp,
                            )
                        },
                        isError = displayError != null,
                        minLines = 3,
                        maxLines = 5,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = HomeBlue,
                            errorBorderColor = KuyError,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.7f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            cursorColor = HomeOrange,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = displayError ?: claimStrings.adminRejectReasonRequiredHint,
                            color = if (displayError != null) KuyError else HomeText.copy(alpha = 0.6f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${reason.trim().length}/$VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH",
                            color = HomeText.copy(alpha = 0.65f),
                            fontFamily = Poppins,
                            fontSize = 11.sp,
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
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.2.dp, HomeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeText),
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
                                val clean = reason.trim()
                                if (clean.isEmpty()) {
                                    localError = strings.business.errRejectionReasonRequired
                                    return@Button
                                }
                                onConfirmReject(clean)
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ClaimActionRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(44.dp),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Text(
                                    text = claimStrings.adminSendRejectionButton,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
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

@Composable
private fun ClaimStatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Text(
            text = label,
            color = color,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun ClaimDetailInfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = HomeText.copy(alpha = 0.7f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            modifier = Modifier.width(122.dp),
        )
        Text(
            text = ":",
            color = HomeText.copy(alpha = 0.55f),
            fontFamily = Poppins,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = value.ifBlank { "-" },
            color = Color.White,
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BusinessClaimEmptyState(
    modifier: Modifier = Modifier,
) {
    val claimStrings = LocalAppStrings.current.businessClaimModeration
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(HomeOrange.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = claimStrings.businessClaimEmptyTitle,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = claimStrings.businessClaimEmptyBody,
                color = HomeText.copy(alpha = 0.76f),
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AdminClaimEmptyState(
    modifier: Modifier = Modifier,
) {
    val claimStrings = LocalAppStrings.current.businessClaimModeration
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ClaimBadgeCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = ClaimBadgeCyan,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = claimStrings.adminClaimEmptyTitle,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = claimStrings.adminClaimEmptyBody,
                color = HomeText.copy(alpha = 0.76f),
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClaimTabErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val claimStrings = LocalAppStrings.current.businessClaimModeration
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Text(
                text = message,
                color = KuyError,
                fontFamily = Poppins,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, HomeOrange),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeOrange),
            ) {
                Text(
                    text = claimStrings.reloadButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Preview(name = "Dialog Klaim Lokasi (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueClaimRequestDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            VenueClaimRequestDialog(
                venueId = "venue_gor_cikal_usu",
                venueName = "GOR Cikal USU",
                sportCategory = "Basket",
                currentBusinessName = "Cikal Sport Management",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(name = "Claim Venue Dialog (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun VenueClaimRequestDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            VenueClaimRequestDialog(
                venueId = "venue_gor_cikal_usu",
                venueName = "GOR Cikal USU",
                sportCategory = "Basket",
                currentBusinessName = "Cikal Sport Management",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(name = "Detail Review Klaim - Admin (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueClaimDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueClaimDetailScreen(
            claim = SampleVenueClaimRequests.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(name = "Review Venue Claim - Admin (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminVenueClaimDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminVenueClaimDetailScreen(
            claim = SampleVenueClaimRequests.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(name = "Tab Klaim Lokasi - Business (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueClaimsTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(20.dp),
        ) {
            BusinessVenueClaimsTabContent(
                claims = SampleVenueClaimRequests,
                currentBusinessName = "Cikal Sport Management",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(name = "Venue Claims Tab - Business (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun BusinessVenueClaimsTabEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(20.dp),
        ) {
            BusinessVenueClaimsTabContent(
                claims = SampleVenueClaimRequests,
                currentBusinessName = "Cikal Sport Management",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
