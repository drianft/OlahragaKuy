package com.example.olahragakuy.pages.business

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.olahragakuy.pages.venuefinder.approveBusinessNameChangeRequest
import com.example.olahragakuy.pages.venuefinder.observePendingBusinessNameRequests
import com.example.olahragakuy.pages.venuefinder.rejectBusinessNameChangeRequest
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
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
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val NameModCardStart = Color(0xFF1E3B5C)
private val NameModCardEnd = Color(0xFF122740)
private val NameModBadgeRed = Color(0xFFEF4444)
private val NameModRejectRed = Color(0xFFE53935)
private val NameModDialogNavy = Color(0xFF162D48)

/**
 * Layar moderasi **`Ubah Nama Bisnis`** khusus Admin untuk meninjau, menyetujui (ACC),
 * atau menolak pengajuan perubahan nama bisnis dari akun bisnis secara real-time.
 */
@Composable
fun AdminBusinessNameModerationScreen(
    onBack: () -> Unit,
    previewRequests: List<BusinessNameChangeRequest>? = null,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val moderationStrings = strings.businessClaimModeration

    var requests by remember(previewRequests) {
        mutableStateOf(previewRequests.orEmpty())
    }
    var isLoading by remember { mutableStateOf(!isPreview && previewRequests == null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryKey by rememberSaveable { mutableIntStateOf(0) }

    var approvingRequestId by remember { mutableStateOf<String?>(null) }
    var rejectingTarget by remember { mutableStateOf<BusinessNameChangeRequest?>(null) }
    var isSubmittingReject by remember { mutableStateOf(false) }
    var rejectDialogError by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    DisposableEffect(isPreview, previewRequests, retryKey) {
        if (isPreview || previewRequests != null) {
            requests = previewRequests.orEmpty()
            isLoading = false
            errorMessage = null
            return@DisposableEffect onDispose {}
        }

        isLoading = true
        errorMessage = null
        val registration = observePendingBusinessNameRequests(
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
                    requests = requests.filterNot { it.id == activeRejectTarget.id }
                    rejectingTarget = null
                    rejectDialogError = null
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
                        rejectingTarget = null
                        rejectDialogError = null
                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                    },
                    language = resolvedLanguage,
                )
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeNavy)
            .navigationBarsPadding(),
    ) {
        KuySubScreenTopBar(
            title = moderationStrings.adminBusinessNameTitle,
            onBackClick = onBack,
            containerColor = HomeNavy,
            showDivider = true,
            actions = {
                if (requests.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = NameModBadgeRed,
                    ) {
                        Text(
                            text = if (requests.size > 99) "99+" else requests.size.toString(),
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = if (requests.isEmpty()) {
                    moderationStrings.adminBusinessNameSubtitleEmpty
                } else {
                    moderationStrings.formatAdminBusinessNamePendingCount(requests.size)
                },
                color = HomeText.copy(alpha = 0.78f),
                fontFamily = Poppins,
                fontSize = 13.sp,
            )

        Spacer(Modifier.height(18.dp))

        when {
            isLoading && requests.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HomeOrange)
                }
            }

            !errorMessage.isNullOrBlank() && requests.isEmpty() -> {
                BusinessNameModerationErrorState(
                    message = errorMessage.orEmpty(),
                    onRetry = { retryKey += 1 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            requests.isEmpty() -> {
                BusinessNameModerationEmptyState(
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
                        items = requests,
                        key = { item -> item.id },
                    ) { request ->
                        val isApprovingThis = approvingRequestId == request.id
                        val isBusy = approvingRequestId != null || isSubmittingReject
                        AdminBusinessNameRequestCard(
                            request = request,
                            isApproving = isApprovingThis,
                            actionsEnabled = !isBusy,
                            onApprove = {
                                if (isBusy) return@AdminBusinessNameRequestCard
                                if (isPreview || previewRequests != null) {
                                    requests = requests.filterNot { it.id == request.id }
                                    return@AdminBusinessNameRequestCard
                                }
                                approvingRequestId = request.id
                                val resolvedLanguage = AppLanguageHolder.resolve(context)
                                val toastStrings = AppStringsProvider.get(resolvedLanguage).businessClaimModeration
                                approveBusinessNameChangeRequest(
                                    request = request,
                                    onSuccess = {
                                        approvingRequestId = null
                                        Toast.makeText(
                                            context,
                                            toastStrings.toastBusinessNameApproved,
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    },
                                    onError = { message ->
                                        approvingRequestId = null
                                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    },
                                    onConflict = { conflictMessage ->
                                        approvingRequestId = null
                                        rejectingTarget = null
                                        rejectDialogError = null
                                        Toast.makeText(context, conflictMessage, Toast.LENGTH_LONG).show()
                                    },
                                    language = resolvedLanguage,
                                )
                            },
                            onReject = {
                                if (isBusy) return@AdminBusinessNameRequestCard
                                rejectDialogError = null
                                rejectingTarget = request
                            },
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun AdminBusinessNameRequestCard(
    request: BusinessNameChangeRequest,
    isApproving: Boolean,
    actionsEnabled: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val businessStrings = strings.business
    val moderationStrings = strings.businessClaimModeration
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(NameModCardStart, NameModCardEnd),
                ),
            )
            .border(1.dp, HomeBlue, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = request.userDisplayName.ifBlank { businessStrings.businessAccountBadge },
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = KuyText.copy(alpha = 0.65f),
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = formatIndonesianDate(request.createdAtMillis, language = language),
                    color = KuyText.copy(alpha = 0.72f),
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = KuyNavy.copy(alpha = 0.68f),
            border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.45f)),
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
                        color = KuyText.copy(alpha = 0.62f),
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = request.currentBusinessName,
                        color = HomeText.copy(alpha = 0.88f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = HomeOrange,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = moderationStrings.adminBusinessNameNewLabel,
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                    )
                }

                Text(
                    text = request.requestedBusinessName,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }

        if (request.reason.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = moderationStrings.adminBusinessNameReasonLabel,
                    color = KuyText.copy(alpha = 0.68f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                )
                Text(
                    text = request.reason,
                    color = HomeText.copy(alpha = 0.9f),
                    fontFamily = Poppins,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        HorizontalDivider(color = HomeBlue.copy(alpha = 0.6f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onReject,
                enabled = actionsEnabled,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, NameModRejectRed.copy(alpha = 0.85f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFCA5A5),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = businessStrings.rejectActionButton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }

            Button(
                onClick = onApprove,
                enabled = actionsEnabled,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                    disabledContainerColor = KuyButton.copy(alpha = 0.55f),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .height(44.dp),
            ) {
                if (isApproving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = businessStrings.approveActionButton,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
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
                shape = RoundedCornerShape(24.dp),
                color = NameModDialogNavy,
                border = BorderStroke(1.dp, HomeBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = moderationStrings.adminRejectBusinessNameTitle,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = moderationStrings.formatAdminRejectBusinessNameMessage(
                            currentName = request.currentBusinessName,
                            requestedName = request.requestedBusinessName,
                        ),
                        color = HomeText.copy(alpha = 0.84f),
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
                                color = KuyText.copy(alpha = 0.45f),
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
                                    color = KuyText.copy(alpha = 0.6f),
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
                            focusedBorderColor = HomeOrange,
                            unfocusedBorderColor = HomeBlue,
                            errorBorderColor = KuyError,
                            focusedContainerColor = KuyNavy.copy(alpha = 0.72f),
                            unfocusedContainerColor = KuyNavy.copy(alpha = 0.55f),
                            errorContainerColor = KuyNavy.copy(alpha = 0.65f),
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

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.4.dp, HomeBlue),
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
                                if (trimmedReason.isEmpty()) {
                                    showEmptyReasonError = true
                                } else {
                                    onConfirmReject(trimmedReason)
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NameModRejectRed,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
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
private fun BusinessNameModerationEmptyState(
    modifier: Modifier = Modifier,
) {
    val moderationStrings = LocalAppStrings.current.businessClaimModeration
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(HomeBlue.copy(alpha = 0.42f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Badge,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(34.dp),
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = moderationStrings.adminBusinessNameEmptyTitle,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = moderationStrings.adminBusinessNameEmptyBody,
            color = HomeText.copy(alpha = 0.78f),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BusinessNameModerationErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val commonStrings = LocalAppStrings.current.common
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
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
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeOrange,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = commonStrings.retry,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
            )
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
)

@Preview(name = "Admin Ubah Nama Bisnis - Berisi (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminBusinessNameModerationScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = SampleBusinessNameModerationRequests,
        )
    }
}

@Preview(name = "Business Name Requests - Filled (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminBusinessNameModerationScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = SampleBusinessNameModerationRequests,
        )
    }
}

@Preview(name = "Admin Ubah Nama Bisnis - Kosong (ID)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminBusinessNameModerationEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = emptyList(),
        )
    }
}

@Preview(name = "Business Name Requests - Empty (EN)", showBackground = true, backgroundColor = 0xFF0A1A2C)
@Composable
private fun AdminBusinessNameModerationEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AdminBusinessNameModerationScreen(
            onBack = {},
            previewRequests = emptyList(),
        )
    }
}
