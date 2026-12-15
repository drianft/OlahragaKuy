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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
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
import com.example.olahragakuy.ui.components.AdminBadgeTone
import com.example.olahragakuy.ui.components.AdminDangerAccent
import com.example.olahragakuy.ui.components.AdminDangerContent
import com.example.olahragakuy.ui.components.AdminDialogSurface
import com.example.olahragakuy.ui.components.AdminInfoAccent
import com.example.olahragakuy.ui.components.AdminMutedText
import com.example.olahragakuy.ui.components.AdminSubtleBorder
import com.example.olahragakuy.ui.components.AdminSuiteBadgePill
import com.example.olahragakuy.ui.components.AdminSuiteChevron
import com.example.olahragakuy.ui.components.AdminSuiteEmptyState
import com.example.olahragakuy.ui.components.AdminSuiteErrorState
import com.example.olahragakuy.ui.components.AdminSuiteFeedbackBanner
import com.example.olahragakuy.ui.components.AdminSuiteListItemContainer
import com.example.olahragakuy.ui.components.AdminSuiteLoadingState
import com.example.olahragakuy.ui.components.AdminSuiteSectionDivider
import com.example.olahragakuy.ui.components.AdminSurfaceTonal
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
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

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
                shape = RoundedCornerShape(20.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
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
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AdminSurfaceTonal)
                                    .border(0.8.dp, AdminSubtleBorder, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = HomeOrange,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = claimStrings.claimDialogTitle,
                                    color = HomeText,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                                Text(
                                    text = claimStrings.claimDialogSubtitle,
                                    color = AdminMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }

                        Surface(
                            onClick = { if (!isBusy) onDismiss() },
                            shape = CircleShape,
                            color = AdminSurfaceTonal,
                            border = BorderStroke(0.8.dp, AdminSubtleBorder),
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
                        color = AdminSurfaceTonal,
                        border = BorderStroke(0.8.dp, AdminSubtleBorder),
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
                        color = HomeText,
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
                                color = AdminMutedText.copy(alpha = 0.72f),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        },
                        isError = proofNoteError != null,
                        minLines = 3,
                        maxLines = 5,
                        textStyle = TextStyle(
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = AdminSubtleBorder,
                            errorBorderColor = AdminDangerAccent,
                            focusedContainerColor = HomeNavy.copy(alpha = 0.72f),
                            unfocusedContainerColor = HomeNavy.copy(alpha = 0.55f),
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
                            color = if (proofNoteError != null) AdminDangerContent else AdminMutedText,
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${proofNote.trim().length}/$VENUE_CLAIM_PROOF_MAX_LENGTH",
                            color = AdminMutedText,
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
                            color = HomeText,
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
                                    color = AdminDangerContent,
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
                            .background(AdminSurfaceTonal)
                            .border(
                                width = 0.8.dp,
                                color = if (uploadError != null) AdminDangerAccent else AdminSubtleBorder,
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
                                    color = Color.Black.copy(alpha = 0.65f),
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
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = claimStrings.claimAttachProofPhotoTitle,
                                        color = HomeText,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp,
                                    )
                                    Text(
                                        text = claimStrings.claimAttachProofPhotoSubtitle,
                                        color = AdminMutedText,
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
                            color = AdminDangerContent,
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                        )
                    }

                    if (!submitError.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AdminSuiteFeedbackBanner(
                            message = submitError.orEmpty(),
                            tone = AdminBadgeTone.REJECTED_DANGER,
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { if (!isBusy) onDismiss() },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AdminSubtleBorder),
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
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HomeOrange,
                                contentColor = Color.White,
                                disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                                disabledContentColor = Color.White.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(44.dp),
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
            color = AdminMutedText,
            fontFamily = Poppins,
            fontSize = 12.sp,
            modifier = Modifier.width(104.dp),
        )
        Text(
            text = ": ",
            color = AdminMutedText.copy(alpha = 0.7f),
            fontFamily = Poppins,
            fontSize = 12.sp,
        )
        Text(
            text = value,
            color = if (valueMuted) AdminMutedText else HomeText,
            fontFamily = Poppins,
            fontWeight = if (valueMuted) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Konten tab **`Klaim Lokasi`** pada layar `Pengajuan Lokasi` milik Akun Bisnis.
 * Menampilkan baris datar ala X beserta aksi **`Batalkan Klaim`** (untuk `PENDING`) dan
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
    val strings = LocalAppStrings.current
    val claimStrings = strings.businessClaimModeration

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
            AdminSuiteLoadingState(modifier = modifier.fillMaxWidth())
        }

        !errorMessage.isNullOrBlank() && claims.isEmpty() -> {
            AdminSuiteErrorState(
                title = strings.common.genericError,
                message = errorMessage,
                retryLabel = claimStrings.reloadButton,
                onRetry = onRetry,
                modifier = modifier.fillMaxWidth(),
            )
        }

        claims.isEmpty() -> {
            AdminSuiteEmptyState(
                icon = Icons.Rounded.Storefront,
                title = claimStrings.businessClaimEmptyTitle,
                body = claimStrings.businessClaimEmptyBody,
                modifier = modifier.fillMaxWidth(),
            )
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(
                    items = claims,
                    key = { it.id },
                ) { claim ->
                    BusinessVenueClaimRow(
                        claim = claim,
                        onCancelClick = {
                            cancelError = null
                            cancellingClaim = claim
                        },
                        onResubmitClick = {
                            resubmitClaim = claim
                        },
                    )
                    AdminSuiteSectionDivider()
                }
            }
        }
    }
}

@Composable
private fun BusinessVenueClaimRow(
    claim: VenueClaimRequestItem,
    onCancelClick: () -> Unit,
    onResubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration
    val statusLabel = claim.status.localizedLabel(strings)
    val statusTone = when (claim.status) {
        VenueClaimRequestStatus.PENDING -> AdminBadgeTone.PENDING_WARNING
        VenueClaimRequestStatus.APPROVED -> AdminBadgeTone.APPROVED_SUCCESS
        VenueClaimRequestStatus.REJECTED -> AdminBadgeTone.REJECTED_DANGER
        VenueClaimRequestStatus.CANCELLED -> AdminBadgeTone.NEUTRAL_INFO
    }
    val localizedCategory = localizedVenueCategoryLabel(claim.sportCategory, strings)
    val displayMillis = maxOf(claim.updatedAtMillis, claim.createdAtMillis)
    val metaLine = remember(displayMillis, claim.proofImageUrl, language, claimStrings) {
        buildList {
            add(formatIndonesianDate(displayMillis, language = language))
            if (claim.proofImageUrl.isNotBlank()) {
                add(claimStrings.claimProofPhotoTag)
            }
        }.joinToString(" • ")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            ClaimProofThumbnailBox(
                imageUrl = claim.proofImageUrl,
                contentDescription = claimStrings.claimProofThumbnailContentDescription,
                fallbackTint = HomeOrange,
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Baris 1: Lebar penuh untuk nama venue agar tidak terpotong oleh badge status
                Text(
                    text = claim.venueName,
                    color = HomeText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Baris 2: Badge status klaim + kategori olahraga
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminSuiteBadgePill(
                        text = statusLabel,
                        tone = statusTone,
                    )
                    Text(
                        text = localizedCategory,
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Baris 3: Tanggal & indikator bukti foto
                Text(
                    text = metaLine,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Baris 4: Alasan penolakan (jika REJECTED) atau ringkasan catatan klaim
                if (claim.status == VenueClaimRequestStatus.REJECTED && claim.rejectionReason.isNotBlank()) {
                    Text(
                        text = strings.businessVenueUi.formatRejectionReasonPrefix(claim.rejectionReason),
                        color = AdminDangerContent,
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (claim.proofNote.isNotBlank()) {
                    Text(
                        text = claim.proofNote,
                        color = AdminMutedText.copy(alpha = 0.85f),
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        when (claim.status) {
            VenueClaimRequestStatus.PENDING -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 68.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminDangerContent),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.business.cancelClaimAction,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            VenueClaimRequestStatus.REJECTED -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 68.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onResubmitClick,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.business.resubmitLocationButton,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            else -> Unit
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
                shape = RoundedCornerShape(20.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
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
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(AdminDangerAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = AdminDangerContent,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = claimStrings.confirmCancelClaimTitle,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = claimStrings.formatConfirmCancelClaimMessage(venueName),
                        color = AdminMutedText,
                        fontFamily = Poppins,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AdminSuiteFeedbackBanner(
                            message = errorMessage,
                            tone = AdminBadgeTone.REJECTED_DANGER,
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
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AdminSubtleBorder),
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
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AdminDangerAccent,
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
    val strings = LocalAppStrings.current
    val claimStrings = strings.businessClaimModeration

    when {
        isLoading && pendingClaims.isEmpty() -> {
            AdminSuiteLoadingState(modifier = modifier.fillMaxWidth())
        }

        !errorMessage.isNullOrBlank() && pendingClaims.isEmpty() -> {
            AdminSuiteErrorState(
                title = strings.common.genericError,
                message = errorMessage,
                retryLabel = claimStrings.reloadButton,
                onRetry = onRetry,
                modifier = modifier.fillMaxWidth(),
            )
        }

        pendingClaims.isEmpty() -> {
            AdminSuiteEmptyState(
                icon = Icons.Rounded.Storefront,
                title = claimStrings.adminClaimEmptyTitle,
                body = claimStrings.adminClaimEmptyBody,
                modifier = modifier.fillMaxWidth(),
            )
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(
                    items = pendingClaims,
                    key = { it.id },
                ) { claim ->
                    AdminVenueClaimRow(
                        claim = claim,
                        onClick = { onSelectClaim(claim) },
                    )
                    AdminSuiteSectionDivider()
                }
            }
        }
    }
}

@Composable
private fun AdminVenueClaimRow(
    claim: VenueClaimRequestItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val claimStrings = strings.businessClaimModeration
    val localizedCategory = localizedVenueCategoryLabel(claim.sportCategory, strings)
    val metaLine = remember(
        claim.claimantBusinessName,
        claim.claimantName,
        claim.createdAtMillis,
        language,
    ) {
        buildList {
            val applicant = claim.claimantBusinessName.ifBlank { claim.claimantName }
            if (applicant.isNotBlank()) add(applicant)
            add(formatIndonesianDate(claim.createdAtMillis, language = language))
        }.joinToString(" • ")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClaimProofThumbnailBox(
            imageUrl = claim.proofImageUrl,
            contentDescription = claimStrings.claimProofThumbnailContentDescription,
            fallbackTint = AdminInfoAccent,
        )

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Baris 1: Lebar penuh untuk nama venue agar tidak terpotong oleh badge status
            Text(
                text = claim.venueName,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Baris 2: Badge klaim tonal + kategori olahraga
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdminSuiteBadgePill(
                    text = strings.business.claimVenueTitle,
                    tone = AdminBadgeTone.NEUTRAL_INFO,
                )
                Text(
                    text = localizedCategory,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            // Baris 3: Bisnis pemohon • tanggal pengajuan
            if (metaLine.isNotBlank()) {
                Text(
                    text = metaLine,
                    color = AdminMutedText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Baris 4: Ringkasan catatan bukti klaim (1 baris)
            if (claim.proofNote.isNotBlank()) {
                Text(
                    text = claim.proofNote,
                    color = AdminMutedText.copy(alpha = 0.85f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.width(8.dp))
        AdminSuiteChevron()
    }
}

@Composable
private fun ClaimProofThumbnailBox(
    imageUrl: String,
    contentDescription: String,
    fallbackTint: Color,
    modifier: Modifier = Modifier,
) {
    val thumbShape = RoundedCornerShape(12.dp)
    if (imageUrl.isNotBlank()) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(56.dp)
                .clip(thumbShape)
                .background(AdminSurfaceTonal)
                .border(0.8.dp, AdminSubtleBorder, thumbShape),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AdminSurfaceTonal),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        strokeWidth = 1.8.dp,
                        modifier = Modifier.size(16.dp),
                    )
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AdminSurfaceTonal),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = fallbackTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            },
        )
    } else {
        Box(
            modifier = modifier
                .size(56.dp)
                .clip(thumbShape)
                .background(AdminSurfaceTonal)
                .border(0.8.dp, AdminSubtleBorder, thumbShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                tint = fallbackTint,
                modifier = Modifier.size(22.dp),
            )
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        topBar = {
            KuySubScreenTopBar(
                title = claimStrings.adminClaimReviewTitle,
                onBackClick = { if (!isProcessing) onBack() },
                backEnabled = !isProcessing,
                containerColor = HomeNavy,
                showDivider = true,
                actions = {
                    AdminSuiteBadgePill(
                        text = strings.business.claimVenueTitle,
                        tone = AdminBadgeTone.NEUTRAL_INFO,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            // Kartu informasi lengkap klaim
            AdminSuiteListItemContainer(
                containerColor = AdminSurfaceTonal,
                borderColor = AdminSubtleBorder,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ClaimDetailInfoRow(label = strings.businessVenueUi.detailLabelVenueName, value = claim.venueName)
                    ClaimDetailInfoRow(label = strings.businessVenueUi.detailLabelCategory, value = localizedCategory)
                    AdminSuiteSectionDivider(modifier = Modifier.padding(vertical = 2.dp))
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
                    AdminSuiteSectionDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = claimStrings.adminClaimDetailNoteLabel,
                            color = AdminMutedText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = claim.proofNote.ifBlank { "-" },
                            color = HomeText,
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
                    color = HomeText,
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
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminSurfaceTonal)
                        .border(0.8.dp, AdminSubtleBorder, RoundedCornerShape(14.dp)),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AdminSurfaceTonal),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = HomeOrange)
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AdminSurfaceTonal),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = claimStrings.adminClaimDetailPhotoLoadError,
                                color = AdminMutedText,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                            )
                        }
                    },
                )
            }

            if (!actionError.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                AdminSuiteFeedbackBanner(
                    message = actionError.orEmpty(),
                    tone = AdminBadgeTone.REJECTED_DANGER,
                )
            }

            Spacer(Modifier.height(20.dp))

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
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                    disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f),
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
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
                        fontSize = 14.sp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.business.approveActionButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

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
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, AdminDangerAccent.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminDangerContent),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.business.rejectActionButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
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
                shape = RoundedCornerShape(20.dp),
                color = AdminDialogSurface,
                border = BorderStroke(1.dp, AdminSubtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = claimStrings.adminRejectClaimDialogTitle,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = claimStrings.formatAdminRejectClaimDialogMessage(
                            venueName = venueName,
                            businessName = businessName,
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
                            if (next.length <= VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH) {
                                reason = next
                                localError = null
                            }
                        },
                        enabled = !isSubmitting,
                        placeholder = {
                            Text(
                                text = claimStrings.adminRejectClaimPlaceholder,
                                color = AdminMutedText.copy(alpha = 0.72f),
                                fontFamily = Poppins,
                                fontSize = 12.5.sp,
                            )
                        },
                        isError = displayError != null,
                        minLines = 3,
                        maxLines = 5,
                        textStyle = TextStyle(
                            color = HomeText,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = AdminSubtleBorder,
                            errorBorderColor = AdminDangerAccent,
                            focusedContainerColor = HomeNavy.copy(alpha = 0.72f),
                            unfocusedContainerColor = HomeNavy.copy(alpha = 0.55f),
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
                            color = if (displayError != null) AdminDangerContent else AdminMutedText,
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${reason.trim().length}/$VENUE_CLAIM_REJECTION_REASON_MAX_LENGTH",
                            color = AdminMutedText,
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
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AdminSubtleBorder),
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
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AdminDangerAccent,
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
            color = AdminMutedText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            modifier = Modifier.width(122.dp),
        )
        Text(
            text = ":",
            color = AdminMutedText.copy(alpha = 0.7f),
            fontFamily = Poppins,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = value.ifBlank { "-" },
            color = HomeText,
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

private val PreviewVenueClaimsWithLongName = buildList {
    SampleVenueClaimRequests.firstOrNull()?.let { first ->
        add(first.copy(venueName = "BolaKuy Battle Royale"))
    }
    addAll(SampleVenueClaimRequests.drop(1))
}

@Preview(
    name = "Dialog Klaim Lokasi (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun VenueClaimRequestDialogPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            VenueClaimRequestDialog(
                venueId = "venue_bolakuy_battle_royale",
                venueName = "BolaKuy Battle Royale",
                sportCategory = "Futsal",
                currentBusinessName = "BolaKuy Sport Management",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(
    name = "Claim Venue Dialog (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun VenueClaimRequestDialogEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            VenueClaimRequestDialog(
                venueId = "venue_bolakuy_battle_royale",
                venueName = "BolaKuy Battle Royale",
                sportCategory = "Futsal",
                currentBusinessName = "BolaKuy Sport Management",
                onDismiss = {},
                onSubmitted = {},
            )
        }
    }
}

@Preview(
    name = "Detail Review Klaim - Admin (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueClaimDetailScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminVenueClaimDetailScreen(
            claim = PreviewVenueClaimsWithLongName.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(
    name = "Review Venue Claim - Admin (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueClaimDetailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminVenueClaimDetailScreen(
            claim = PreviewVenueClaimsWithLongName.first(),
            onBack = {},
            onModerationCompleted = {},
        )
    }
}

@Preview(
    name = "Tab Klaim Lokasi - Business (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessVenueClaimsTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            BusinessVenueClaimsTabContent(
                claims = PreviewVenueClaimsWithLongName,
                currentBusinessName = "Cikal Sport Management",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(
    name = "Venue Claims Tab - Business (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun BusinessVenueClaimsTabEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            BusinessVenueClaimsTabContent(
                claims = PreviewVenueClaimsWithLongName,
                currentBusinessName = "Cikal Sport Management",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(
    name = "Tab Klaim Lokasi - Admin (ID)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueClaimsTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            AdminVenueClaimsTabContent(
                pendingClaims = PreviewVenueClaimsWithLongName.filter {
                    it.status == VenueClaimRequestStatus.PENDING
                },
                onSelectClaim = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(
    name = "Venue Claims Tab - Admin (EN)",
    showBackground = true,
    backgroundColor = 0xFF0A1A2C,
    widthDp = 393,
    heightDp = 851,
)
@Composable
private fun AdminVenueClaimsTabEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
        ) {
            AdminVenueClaimsTabContent(
                pendingClaims = PreviewVenueClaimsWithLongName.filter {
                    it.status == VenueClaimRequestStatus.PENDING
                },
                onSelectClaim = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
