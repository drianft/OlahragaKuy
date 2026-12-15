package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.KuyAuthPrimaryButton
import com.example.olahragakuy.ui.components.KuyAuthTextField
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.accountSecurity
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val PasswordMutedText = Color.White.copy(alpha = 0.68f)
private val PasswordSuccessAccent = Color(0xFF66BB6A)

/**
 * Layar penuh Ganti Kata Sandi bergaya dark-navy X/IG dengan alur re-authentication,
 * `updatePassword`, validasi konsisten dengan RegisterScreen, serta panel info Google-only.
 */
@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onSessionExpiredReLogin: (prefilledEmail: String, message: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val snapshot = remember(isPreview) {
        if (isPreview) {
            AccountSecuritySnapshot(
                uid = "preview_uid",
                currentEmail = "budi@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            )
        } else {
            readCurrentAccountSecuritySnapshot(context)
        }
    }

    // Seluruh input sandi sengaja tetap di memori (bukan rememberSaveable).
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var currentPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var generalError by remember { mutableStateOf<String?>(null) }
    var showSuccessBanner by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val handleSubmit: () -> Unit = {
        if (!isSubmitting && !isPreview) {
            focusManager.clearFocus()
            currentPasswordVisible = false
            newPasswordVisible = false
            confirmPasswordVisible = false
            currentPasswordError = null
            newPasswordError = null
            confirmPasswordError = null
            generalError = null
            showSuccessBanner = false
            isSubmitting = true

            coroutineScope.launch {
                val result = submitChangePassword(
                    context = context,
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                    confirmNewPassword = confirmNewPassword,
                )
                isSubmitting = false
                when (result) {
                    ChangePasswordResult.Success -> {
                        currentPassword = ""
                        newPassword = ""
                        confirmNewPassword = ""
                        showSuccessBanner = true
                        Toast.makeText(
                            context,
                            AppStringsProvider.get(context).accountSecurity.passwordUpdatedTitle,
                            Toast.LENGTH_SHORT,
                        ).show()
                    }

                    is ChangePasswordResult.ValidationError -> {
                        currentPasswordError = result.validation.currentPasswordError
                        newPasswordError = result.validation.newPasswordError
                        confirmPasswordError = result.validation.confirmPasswordError
                    }

                    is ChangePasswordResult.AuthError -> {
                        val hasActiveUser = runCatching { FirebaseAuth.getInstance().currentUser }
                            .getOrNull() != null
                        if (result.requiresReLogin && !hasActiveUser) {
                            onSessionExpiredReLogin(snapshot.currentEmail, result.message)
                        } else {
                            when {
                                result.isCurrentPasswordError -> currentPasswordError = result.message
                                result.isNewPasswordError -> newPasswordError = result.message
                                else -> generalError = result.message
                            }
                        }
                    }
                }
            }
        }
    }

    ChangePasswordContent(
        snapshot = snapshot,
        currentPassword = currentPassword,
        onCurrentPasswordChange = {
            currentPassword = it
            currentPasswordError = null
            generalError = null
            showSuccessBanner = false
        },
        newPassword = newPassword,
        onNewPasswordChange = {
            newPassword = it
            newPasswordError = null
            generalError = null
            showSuccessBanner = false
        },
        confirmNewPassword = confirmNewPassword,
        onConfirmNewPasswordChange = {
            confirmNewPassword = it
            confirmPasswordError = null
            generalError = null
            showSuccessBanner = false
        },
        currentPasswordVisible = currentPasswordVisible,
        onToggleCurrentPasswordVisible = { currentPasswordVisible = !currentPasswordVisible },
        newPasswordVisible = newPasswordVisible,
        onToggleNewPasswordVisible = { newPasswordVisible = !newPasswordVisible },
        confirmPasswordVisible = confirmPasswordVisible,
        onToggleConfirmPasswordVisible = { confirmPasswordVisible = !confirmPasswordVisible },
        currentPasswordError = currentPasswordError,
        newPasswordError = newPasswordError,
        confirmPasswordError = confirmPasswordError,
        generalError = generalError,
        showSuccessBanner = showSuccessBanner,
        isSubmitting = isSubmitting,
        onBack = onBack,
        onSubmit = handleSubmit,
        modifier = modifier,
    )
}

@Composable
internal fun ChangePasswordContent(
    snapshot: AccountSecuritySnapshot,
    currentPassword: String,
    onCurrentPasswordChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmNewPassword: String,
    onConfirmNewPasswordChange: (String) -> Unit,
    currentPasswordVisible: Boolean,
    onToggleCurrentPasswordVisible: () -> Unit,
    newPasswordVisible: Boolean,
    onToggleNewPasswordVisible: () -> Unit,
    confirmPasswordVisible: Boolean,
    onToggleConfirmPasswordVisible: () -> Unit,
    currentPasswordError: String?,
    newPasswordError: String?,
    confirmPasswordError: String?,
    generalError: String?,
    showSuccessBanner: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val securityStrings = strings.accountSecurity
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = strings.profile.changePasswordTitle,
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
                    title = securityStrings.googlePasswordManagedTitle,
                    description = securityStrings.googlePasswordManagedDescription,
                    currentEmail = snapshot.currentEmail,
                )
            } else {
                Text(
                    text = securityStrings.changePasswordScreenSubtitle,
                    color = PasswordMutedText,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )

                if (showSuccessBanner) {
                    SecurityStatusBanner(
                        title = securityStrings.passwordUpdatedTitle,
                        message = securityStrings.passwordUpdatedMessage,
                        accentColor = PasswordSuccessAccent,
                        icon = Icons.Rounded.CheckCircle,
                    )
                }

                KuyAuthTextField(
                    value = currentPassword,
                    onValueChange = onCurrentPasswordChange,
                    label = securityStrings.currentPasswordLabel,
                    errorText = currentPasswordError,
                    enabled = !isSubmitting,
                    contentType = ContentType.Password,
                    visualTransformation = if (currentPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                    trailingContent = {
                        KuyPasswordVisibilityToggle(
                            visible = currentPasswordVisible,
                            onToggle = onToggleCurrentPasswordVisible,
                            enabled = !isSubmitting,
                        )
                    },
                )

                KuyAuthTextField(
                    value = newPassword,
                    onValueChange = onNewPasswordChange,
                    label = securityStrings.newPasswordLabel,
                    supportingText = strings.auth.passwordHelper,
                    errorText = newPasswordError,
                    enabled = !isSubmitting,
                    contentType = ContentType.NewPassword,
                    visualTransformation = if (newPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                    trailingContent = {
                        KuyPasswordVisibilityToggle(
                            visible = newPasswordVisible,
                            onToggle = onToggleNewPasswordVisible,
                            enabled = !isSubmitting,
                        )
                    },
                )

                KuyAuthTextField(
                    value = confirmNewPassword,
                    onValueChange = onConfirmNewPasswordChange,
                    label = securityStrings.confirmNewPasswordLabel,
                    errorText = confirmPasswordError,
                    enabled = !isSubmitting,
                    contentType = ContentType.NewPassword,
                    visualTransformation = if (confirmPasswordVisible) {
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
                            visible = confirmPasswordVisible,
                            onToggle = onToggleConfirmPasswordVisible,
                            enabled = !isSubmitting,
                        )
                    },
                )

                if (!generalError.isNullOrBlank()) {
                    SecurityErrorBanner(message = generalError)
                }

                Spacer(Modifier.height(4.dp))

                KuyAuthPrimaryButton(
                    text = securityStrings.saveNewPasswordButton,
                    onClick = onSubmit,
                    enabled = !isSubmitting,
                    isLoading = isSubmitting,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (ID, EN, Google-only)
// ---------------------------------------------------------------------------

@Preview(name = "Ganti Kata Sandi (ID)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangePasswordScreenIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChangePasswordContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_preview",
                currentEmail = "budi@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            currentPassword = "",
            onCurrentPasswordChange = {},
            newPassword = "",
            onNewPasswordChange = {},
            confirmNewPassword = "",
            onConfirmNewPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newPasswordVisible = false,
            onToggleNewPasswordVisible = {},
            confirmPasswordVisible = false,
            onToggleConfirmPasswordVisible = {},
            currentPasswordError = null,
            newPasswordError = null,
            confirmPasswordError = null,
            generalError = null,
            showSuccessBanner = false,
            isSubmitting = false,
            onBack = {},
            onSubmit = {},
        )
    }
}

@Preview(name = "Change Password (EN)", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangePasswordScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChangePasswordContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_preview",
                currentEmail = "alex@olahragakuy.id",
                signInMethod = AccountSignInMethod.EMAIL_PASSWORD,
            ),
            currentPassword = "",
            onCurrentPasswordChange = {},
            newPassword = "",
            onNewPasswordChange = {},
            confirmNewPassword = "",
            onConfirmNewPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newPasswordVisible = false,
            onToggleNewPasswordVisible = {},
            confirmPasswordVisible = false,
            onToggleConfirmPasswordVisible = {},
            currentPasswordError = null,
            newPasswordError = null,
            confirmPasswordError = null,
            generalError = null,
            showSuccessBanner = false,
            isSubmitting = false,
            onBack = {},
            onSubmit = {},
        )
    }
}

@Preview(name = "Ganti Kata Sandi - Akun Google", showBackground = true, widthDp = 393, heightDp = 851)
@Composable
private fun ChangePasswordGoogleOnlyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChangePasswordContent(
            snapshot = AccountSecuritySnapshot(
                uid = "uid_google",
                currentEmail = "sari.google@gmail.com",
                signInMethod = AccountSignInMethod.GOOGLE_ONLY,
            ),
            currentPassword = "",
            onCurrentPasswordChange = {},
            newPassword = "",
            onNewPasswordChange = {},
            confirmNewPassword = "",
            onConfirmNewPasswordChange = {},
            currentPasswordVisible = false,
            onToggleCurrentPasswordVisible = {},
            newPasswordVisible = false,
            onToggleNewPasswordVisible = {},
            confirmPasswordVisible = false,
            onToggleConfirmPasswordVisible = {},
            currentPasswordError = null,
            newPasswordError = null,
            confirmPasswordError = null,
            generalError = null,
            showSuccessBanner = false,
            isSubmitting = false,
            onBack = {},
            onSubmit = {},
        )
    }
}
