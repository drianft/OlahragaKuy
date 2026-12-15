package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.components.KuyAuthPrimaryButton
import com.example.olahragakuy.ui.components.KuyAuthTextField
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val SecuritySurfaceColor = Color(0xFF0F233A)
private val SecurityBorderSubtle = Color.White.copy(alpha = 0.14f)
private val SecurityMutedText = Color.White.copy(alpha = 0.68f)
private val SecurityAmberAccent = Color(0xFFFFB74D)
private val SecuritySuccessAccent = Color(0xFF66BB6A)

/**
 * Layar penuh Ganti Email bergaya dark-navy X/IG dengan alur re-authentication,
 * `verifyBeforeUpdateEmail`, pemantauan status pending verifikasi, serta panel info Google-only.
 */
@Composable
fun ChangeEmailScreen(
    onBack: () -> Unit,
    onSessionExpiredReLogin: (prefilledEmail: String, message: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    var snapshot by remember(isPreview) {
        mutableStateOf(
            if (isPreview) {
                AccountSecuritySnapshot(
                    uid = "preview_uid",
                    currentEmail = "budi@olahragakuy.id",
                    signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
                )
            } else {
                readCurrentAccountSecuritySnapshot(context)
            },
        )
    }

    var newEmail by rememberSaveable { mutableStateOf("") }
    // Kata sandi sengaja tidak disimpan di saved-instance-state.
    var currentPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }

    var newEmailError by remember { mutableStateOf<String?>(null) }
    var currentPasswordError by remember { mutableStateOf<String?>(null) }
    var generalError by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isCheckingStatus by remember { mutableStateOf(false) }

    val handleSubmit: () -> Unit = {
        if (!isSubmitting && !isCheckingStatus && !isPreview) {
            focusManager.clearFocus()
            currentPasswordVisible = false
            newEmailError = null
            currentPasswordError = null
            generalError = null
            infoMessage = null
            successMessage = null
            isSubmitting = true

            coroutineScope.launch {
                val result = submitChangeEmail(
                    context = context,
                    newEmail = newEmail,
                    currentPassword = currentPassword,
                )
                isSubmitting = false
                when (result) {
                    is ChangeEmailResult.Success -> {
                        currentPassword = ""
                        newEmail = ""
                        snapshot = snapshot.copy(pendingNewEmail = result.sentToEmail)
                    }

                    is ChangeEmailResult.ValidationError -> {
                        newEmailError = result.validation.newEmailError
                        currentPasswordError = result.validation.currentPasswordError
                    }

                    is ChangeEmailResult.AuthError -> {
                        val hasActiveUser = runCatching { FirebaseAuth.getInstance().currentUser }
                            .getOrNull() != null
                        if (result.requiresReLogin && !hasActiveUser) {
                            onSessionExpiredReLogin(
                                snapshot.pendingNewEmail ?: snapshot.currentEmail,
                                result.message,
                            )
                        } else {
                            when {
                                result.isCurrentPasswordError -> currentPasswordError = result.message
                                result.isNewEmailError -> newEmailError = result.message
                                else -> generalError = result.message
                            }
                        }
                    }
                }
            }
        }
    }

    val handleCheckStatus: () -> Unit = {
        if (!isCheckingStatus && !isSubmitting && !isPreview) {
            focusManager.clearFocus()
            generalError = null
            infoMessage = null
            successMessage = null
            isCheckingStatus = true

            coroutineScope.launch {
                val result = reloadAndSyncAccountEmail(
                    context = context,
                    signOutOnSessionRevoked = true,
                )
                isCheckingStatus = false
                when (result) {
                    is EmailSyncResult.Verified -> {
                        snapshot = readCurrentAccountSecuritySnapshot(context).copy(
                            currentEmail = result.activeEmail,
                            pendingNewEmail = null,
                        )
                        successMessage = result.message
                        infoMessage = null
                    }

                    is EmailSyncResult.StillPending -> {
                        snapshot = snapshot.copy(
                            currentEmail = result.activeEmail,
                            pendingNewEmail = result.pendingEmail,
                        )
                        infoMessage = result.message
                        Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                    }

                    is EmailSyncResult.Synced -> {
                        snapshot = readCurrentAccountSecuritySnapshot(context).copy(
                            currentEmail = result.activeEmail,
                        )
                    }

                    is EmailSyncResult.SessionExpiredReLoginRequired -> {
                        onSessionExpiredReLogin(result.prefilledEmail, result.message)
                    }

                    is EmailSyncResult.Error -> {
                        generalError = result.message
                    }
                }
            }
        }
    }

    ChangeEmailContent(
        snapshot = snapshot,
        newEmail = newEmail,
        onNewEmailChange = {
            newEmail = it
            newEmailError = null
            generalError = null
        },
        currentPassword = currentPassword,
        onCurrentPasswordChange = {
            currentPassword = it
            currentPasswordError = null
            generalError = null
        },
        currentPasswordVisible = currentPasswordVisible,
        onToggleCurrentPasswordVisible = { currentPasswordVisible = !currentPasswordVisible },
        newEmailError = newEmailError,
        currentPasswordError = currentPasswordError,
        generalError = generalError,
        infoMessage = infoMessage,
        successMessage = successMessage,
        isSubmitting = isSubmitting,
        isCheckingStatus = isCheckingStatus,
        onBack = onBack,
        onSubmit = handleSubmit,
        onCheckVerificationStatus = handleCheckStatus,
        modifier = modifier,
    )
}

@Composable
internal fun ChangeEmailContent(
    snapshot: AccountSecuritySnapshot,
    newEmail: String,
    onNewEmailChange: (String) -> Unit,
    currentPassword: String,
    onCurrentPasswordChange: (String) -> Unit,
    currentPasswordVisible: Boolean,
    onToggleCurrentPasswordVisible: () -> Unit,
    newEmailError: String?,
    currentPasswordError: String?,
    generalError: String?,
    infoMessage: String?,
    successMessage: String?,
    isSubmitting: Boolean,
    isCheckingStatus: Boolean,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    onCheckVerificationStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val securityStrings = strings.accountSecurity
    val focusManager = LocalFocusManager.current
    val busy = isSubmitting || isCheckingStatus

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = strings.profile.changeEmailTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
                backEnabled = !isSubmitting,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!snapshot.canUsePasswordReauth) {
                GoogleManagedSecurityInfoCard(
                    title = securityStrings.googleEmailManagedTitle,
                    description = securityStrings.googleEmailManagedDescription,
                    currentEmail = snapshot.currentEmail,
                )
            } else {
                Text(
                    text = securityStrings.changeEmailScreenSubtitle,
                    color = SecurityMutedText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )

                CurrentEmailSummaryCard(
                    label = securityStrings.currentEmailLabel,
                    email = snapshot.currentEmail.ifBlank { securityStrings.emailNotAvailable },
                )

                if (!successMessage.isNullOrBlank()) {
                    SecurityStatusBanner(
                        title = null,
                        message = successMessage,
                        accentColor = SecuritySuccessAccent,
                        icon = Icons.Rounded.CheckCircle,
                    )
                }

                val pendingEmail = snapshot.pendingNewEmail?.trim().orEmpty()
                if (pendingEmail.isNotEmpty()) {
                    PendingEmailVerificationCard(
                        title = securityStrings.verificationSentTitle,
                        message = securityStrings.verificationSentMessage(pendingEmail),
                        statusNote = infoMessage,
                        buttonLabel = securityStrings.checkVerificationStatusButton,
                        isChecking = isCheckingStatus,
                        enabled = !busy,
                        onCheckStatus = onCheckVerificationStatus,
                    )
                }

                KuyAuthTextField(
                    value = newEmail,
                    onValueChange = onNewEmailChange,
                    label = securityStrings.newEmailLabel,
                    placeholder = securityStrings.newEmailPlaceholder,
                    errorText = newEmailError,
                    enabled = !busy,
                    contentType = ContentType.EmailAddress,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                KuyAuthTextField(
                    value = currentPassword,
                    onValueChange = onCurrentPasswordChange,
                    label = securityStrings.currentPasswordLabel,
                    errorText = currentPasswordError,
                    enabled = !busy,
                    contentType = ContentType.Password,
                    visualTransformation = if (currentPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmit() },
                    ),
                    trailingContent = {
                        KuyPasswordVisibilityToggle(
                            visible = currentPasswordVisible,
                            onToggle = onToggleCurrentPasswordVisible,
                            enabled = !busy,
                        )
                    },
                )

                if (!generalError.isNullOrBlank()) {
                    SecurityErrorBanner(message = generalError)
                }

                Spacer(Modifier.height(4.dp))

                KuyAuthPrimaryButton(
                    text = securityStrings.sendVerificationLinkButton,
                    onClick = onSubmit,
                    enabled = !busy,
                    isLoading = isSubmitting,
                )
            }
        }
    }
}

@Composable
private fun CurrentEmailSummaryCard(
    label: String,
    email: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SecuritySurfaceColor,
        border = BorderStroke(1.dp, SecurityBorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(HomeOrange.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MailOutline,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = label,
                    color = SecurityMutedText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                )
                Text(
                    text = email,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PendingEmailVerificationCard(
    title: String,
    message: String,
    statusNote: String?,
    buttonLabel: String,
    isChecking: Boolean,
    enabled: Boolean,
    onCheckStatus: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SecurityAmberAccent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, SecurityAmberAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailUnread,
                    contentDescription = null,
                    tint = SecurityAmberAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = title,
                        color = SecurityAmberAccent,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = message,
                        color = HomeText.copy(alpha = 0.90f),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )
                }
            }

            if (!statusNote.isNullOrBlank()) {
                Text(
                    text = statusNote,
                    color = SecurityAmberAccent.copy(alpha = 0.95f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            OutlinedButton(
                onClick = onCheckStatus,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, SecurityAmberAccent.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SecurityAmberAccent.copy(alpha = 0.08f),
                    contentColor = Color.White,
                    disabledContentColor = Color.White.copy(alpha = 0.55f),
                ),
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        color = SecurityAmberAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = SecurityAmberAccent,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = buttonLabel,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun GoogleManagedSecurityInfoCard(
    title: String,
    description: String,
    currentEmail: String = "",
    modifier: Modifier = Modifier,
) {
    val securityStrings = LocalAppStrings.current.accountSecurity
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SecuritySurfaceColor,
        border = BorderStroke(1.dp, SecurityBorderSubtle),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.login_google),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp,
                    )
                    Text(
                        text = securityStrings.signInMethodGoogle,
                        color = SecurityMutedText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                    )
                }
            }

            Text(
                text = description,
                color = HomeText.copy(alpha = 0.86f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
            )

            if (currentEmail.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HomeNavy.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, SecurityBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = securityStrings.activeEmailLabel,
                            color = SecurityMutedText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                        )
                        Text(
                            text = currentEmail,
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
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
internal fun SecurityErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = KuyError.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, KuyError.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = KuyError,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp),
            )
            Text(
                text = message,
                color = KuyError,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun SecurityStatusBanner(
    title: String?,
    message: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(20.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        color = accentColor,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
                Text(
                    text = message,
                    color = HomeText.copy(alpha = 0.92f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID, EN, Verification Sent, Google-only)
// ---------------------------------------------------------------------------

@Preview(name = "Ganti Email (ID)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangeEmailScreenIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChangeEmailContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_preview",
                currentEmail = "budi.lari@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            newEmail = "budi.baru@olahragakuy.id",
            onNewEmailChange = {},
            currentPassword = "••••••••",
            onCurrentPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newEmailError = null,
            currentPasswordError = null,
            generalError = null,
            infoMessage = null,
            successMessage = null,
            isSubmitting = false,
            isCheckingStatus = false,
            onBack = {},
            onSubmit = {},
            onCheckVerificationStatus = {},
        )
    }
}

@Preview(name = "Change Email (EN)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangeEmailScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChangeEmailContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_preview",
                currentEmail = "alex.runner@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            newEmail = "",
            onNewEmailChange = {},
            currentPassword = "",
            onCurrentPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newEmailError = null,
            currentPasswordError = null,
            generalError = null,
            infoMessage = null,
            successMessage = null,
            isSubmitting = false,
            isCheckingStatus = false,
            onBack = {},
            onSubmit = {},
            onCheckVerificationStatus = {},
        )
    }
}

@Preview(name = "Ganti Email - Verifikasi Terkirim", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangeEmailVerificationSentPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChangeEmailContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_preview",
                currentEmail = "budi.lama@olahragakuy.id",
                pendingNewEmail = "budi.baru@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            newEmail = "",
            onNewEmailChange = {},
            currentPassword = "",
            onCurrentPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newEmailError = null,
            currentPasswordError = null,
            generalError = null,
            infoMessage = null,
            successMessage = null,
            isSubmitting = false,
            isCheckingStatus = false,
            onBack = {},
            onSubmit = {},
            onCheckVerificationStatus = {},
        )
    }
}

@Preview(name = "Ganti Email - Akun Google", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangeEmailGoogleOnlyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChangeEmailContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_google",
                currentEmail = "sari.google@gmail.com",
                signInMethod = AccountSignInMethod.GOOGLE_ONLY,
            ),
            newEmail = "",
            onNewEmailChange = {},
            currentPassword = "",
            onCurrentPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newEmailError = null,
            currentPasswordError = null,
            generalError = null,
            infoMessage = null,
            successMessage = null,
            isSubmitting = false,
            isCheckingStatus = false,
            onBack = {},
            onSubmit = {},
            onCheckVerificationStatus = {},
        )
    }
}
