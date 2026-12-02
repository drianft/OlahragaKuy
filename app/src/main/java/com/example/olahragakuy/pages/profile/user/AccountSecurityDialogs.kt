package com.example.olahragakuy.pages.profile.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuyTextField
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.KuyNavy
import com.example.olahragakuy.ui.theme.KuyOrange
import com.example.olahragakuy.ui.theme.KuyText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

enum class AccountSecurityDialogType {
    CHANGE_EMAIL,
    CHANGE_PASSWORD,
}

@Composable
fun AccountSecurityDialogHost(
    activeDialog: AccountSecurityDialogType?,
    currentEmail: String,
    hasPasswordProvider: Boolean,
    onOpenDialog: (AccountSecurityDialogType?) -> Unit,
    onRefreshAuthInfo: () -> Unit = {},
) {
    var resultTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var resultMessage by rememberSaveable { mutableStateOf<String?>(null) }

    when (activeDialog) {
        AccountSecurityDialogType.CHANGE_EMAIL -> {
            ChangeEmailDialog(
                currentEmail = currentEmail,
                hasPasswordProvider = hasPasswordProvider,
                onDismiss = { onOpenDialog(null) },
            ) { title, message ->
                onOpenDialog(null)
                onRefreshAuthInfo()
                resultTitle = title
                resultMessage = message
            }
        }

        AccountSecurityDialogType.CHANGE_PASSWORD -> {
            ChangePasswordResetDialog(
                initialEmail = currentEmail,
                onDismiss = { onOpenDialog(null) },
            ) { title, message ->
                onOpenDialog(null)
                resultTitle = title
                resultMessage = message
            }
        }

        null -> Unit
    }

    val title = resultTitle
    val message = resultMessage
    if ((title != null) && (message != null)) {
        AlertDialog(
            onDismissRequest = {
                resultTitle = null
                resultMessage = null
            },
            containerColor = KuyNavy,
            titleContentColor = KuyOrange,
            textContentColor = KuyText,
            title = {
                Text(
                    text = title,
                    color = KuyOrange,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = message,
                    color = KuyText,
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        resultTitle = null
                        resultMessage = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = KuyOrange),
                ) {
                    Text("Mengerti")
                }
            },
        )
    }
}

@Composable
fun ChangeEmailDialog(
    currentEmail: String,
    hasPasswordProvider: Boolean,
    onDismiss: () -> Unit,
    onSuccess: (title: String, message: String) -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val focus = LocalFocusManager.current

    var newEmail by rememberSaveable { mutableStateOf("") }
    // Kata sandi sengaja tidak disimpan di saved instance state.
    var currentPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var newEmailError by remember { mutableStateOf<String?>(null) }
    var currentPasswordError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val submit: () -> Unit = {
        val validation = validateChangeEmailInput(
            currentEmail = currentEmail,
            newEmail = newEmail,
            currentPassword = currentPassword,
        )
        newEmailError = validation.newEmailError
        currentPasswordError = validation.currentPasswordError
        submitError = null

        if (validation.isValid && !loading) {
            focus.clearFocus()
            passwordVisible = false
            if (isPreview) {
                onSuccess(
                    "Email Terkirim",
                    "Tautan verifikasi telah dikirim ke ${newEmail.trim()}.",
                )
            } else {
                loading = true
                requestAccountEmailChange(
                    newEmail = newEmail,
                    currentPassword = currentPassword,
                ) { result ->
                    loading = false
                    when (result) {
                        is AccountSecurityResult.Success -> {
                            currentPassword = ""
                            onSuccess(result.title, result.message)
                        }
                        is AccountSecurityResult.Failure -> {
                            submitError = result.message
                        }
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!loading) {
                onDismiss()
            }
        },
        containerColor = KuyNavy,
        titleContentColor = Color.White,
        textContentColor = KuyText,
        title = {
            Text(
                text = "Ganti Email",
                color = KuyOrange,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            if (!hasPasswordProvider) {
                Text(
                    text = "Akun ini masuk menggunakan Google. Pengelolaan atau perubahan alamat email dilakukan melalui akun Google Anda.",
                    color = KuyText,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (currentEmail.isNotBlank()) {
                            "Email saat ini: $currentEmail.\nMasukkan email baru dan kata sandi Anda untuk menerima tautan verifikasi."
                        } else {
                            "Masukkan email baru dan kata sandi Anda untuk menerima tautan verifikasi."
                        },
                        color = KuyText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    KuyTextField(
                        value = newEmail,
                        onValueChange = {
                            if (!loading) {
                                newEmail = it.take(254)
                                newEmailError = null
                                submitError = null
                            }
                        },
                        label = "Email Baru",
                        errorMessage = newEmailError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focus.moveFocus(FocusDirection.Down) },
                        ),
                        contentType = ContentType.EmailAddress,
                    )
                    newEmailError?.let { errMsg ->
                        Text(
                            text = errMsg,
                            color = KuyError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                    KuyTextField(
                        value = currentPassword,
                        onValueChange = {
                            if (!loading) {
                                currentPassword = it
                                currentPasswordError = null
                                submitError = null
                            }
                        },
                        label = "Kata Sandi Saat Ini",
                        errorMessage = currentPasswordError,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        contentType = ContentType.Password,
                        trailingContent = {
                            KuyPasswordVisibilityToggle(
                                visible = passwordVisible,
                                onToggle = { passwordVisible = !passwordVisible },
                                enabled = !loading,
                            )
                        },
                    )
                    currentPasswordError?.let { errMsg ->
                        Text(
                            text = errMsg,
                            color = KuyError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                    submitError?.let { errMsg ->
                        Text(
                            text = errMsg,
                            color = KuyError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!hasPasswordProvider) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = KuyOrange),
                ) {
                    Text("Mengerti")
                }
            } else {
                Button(
                    onClick = submit,
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KuyButton,
                        contentColor = KuyText,
                    ),
                ) {
                    Text(if (loading) "Mengirim..." else "Kirim")
                }
            }
        },
        dismissButton = if (hasPasswordProvider) {
            {
                TextButton(
                    onClick = onDismiss,
                    enabled = !loading,
                    colors = ButtonDefaults.textButtonColors(contentColor = KuyText),
                ) {
                    Text("Batal")
                }
            }
        } else {
            null
        },
    )
}

@Composable
fun ChangePasswordResetDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSuccess: (title: String, message: String) -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val focus = LocalFocusManager.current

    var resetEmail by rememberSaveable(initialEmail) { mutableStateOf(initialEmail.trim().take(254)) }
    var resetEmailError by remember { mutableStateOf<String?>(null) }
    var resetLoading by remember { mutableStateOf(false) }

    val submitResetPassword: () -> Unit = {
        val trimmedResetEmail = resetEmail.trim()
        resetEmailError = validatePasswordResetEmail(trimmedResetEmail)
        if (resetEmailError == null && !resetLoading) {
            focus.clearFocus()
            if (isPreview) {
                onSuccess(
                    "Email Terkirim",
                    "Jika email terdaftar, tautan pemulihan kata sandi telah dikirim ke $trimmedResetEmail. Silakan periksa kotak masuk atau folder spam Anda.",
                )
            } else {
                resetLoading = true
                requestAccountPasswordReset(email = trimmedResetEmail) { result ->
                    resetLoading = false
                    when (result) {
                        is AccountSecurityResult.Success -> onSuccess(result.title, result.message)
                        is AccountSecurityResult.Failure -> resetEmailError = result.message
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!resetLoading) {
                resetEmailError = null
                onDismiss()
            }
        },
        containerColor = KuyNavy,
        titleContentColor = Color.White,
        textContentColor = KuyText,
        title = {
            Text(
                text = "Ganti Kata Sandi",
                color = KuyOrange,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Masukkan email akun Anda untuk menerima kode/tautan pemulihan kata sandi.",
                    color = KuyText,
                    style = MaterialTheme.typography.bodySmall,
                )
                KuyTextField(
                    value = resetEmail,
                    onValueChange = {
                        if (!resetLoading) {
                            resetEmail = it.take(254)
                            resetEmailError = null
                        }
                    },
                    label = "Email",
                    errorMessage = resetEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitResetPassword() }),
                    contentType = ContentType.EmailAddress,
                )
                resetEmailError?.let { errMsg ->
                    Text(
                        text = errMsg,
                        color = KuyError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = submitResetPassword,
                enabled = !resetLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KuyButton,
                    contentColor = KuyText,
                ),
            ) {
                Text(if (resetLoading) "Mengirim..." else "Kirim")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    resetEmailError = null
                    onDismiss()
                },
                enabled = !resetLoading,
                colors = ButtonDefaults.textButtonColors(contentColor = KuyText),
            ) {
                Text("Batal")
            }
        },
    )
}

@Preview(name = "Dialog Ganti Email", showBackground = true)
@Composable
private fun ChangeEmailDialogPreview() {
    OlahragaKuyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyDark),
        ) {
            ChangeEmailDialog(
                currentEmail = "bibi@olahragakuy.id",
                hasPasswordProvider = true,
                onDismiss = {},
                onSuccess = { _, _ -> },
            )
        }
    }
}

@Preview(name = "Dialog Ganti Kata Sandi", showBackground = true)
@Composable
private fun ChangePasswordResetDialogPreview() {
    OlahragaKuyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyDark),
        ) {
            ChangePasswordResetDialog(
                initialEmail = "bibi@olahragakuy.id",
                onDismiss = {},
                onSuccess = { _, _ -> },
            )
        }
    }
}
