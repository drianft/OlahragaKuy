package com.example.olahragakuy.pages

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.components.KuyGoogleAuthButton
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuyPrimaryButton
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.components.KuyTextField
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.KuyLanguagePillSwitcher
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.nav
import com.example.olahragakuy.ui.theme.*
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import kotlinx.coroutines.launch

/** Figma Login 5:2002. Android supplies its own status and navigation bars. */
@Composable
fun LoginScreen(
    onBack: () -> Unit = {},
    onRegistered: () -> Unit = {},
    onLoggedIn: (String) -> Unit = {},
    initialEmail: String = "",
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    LaunchedEffect(initialEmail) {
        if (initialEmail.isNotBlank() && email.isBlank()) {
            email = initialEmail
        }
    }
    // Password stays in memory; never serialize it to saved-instance-state.
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var googleLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var credentialsError by remember { mutableStateOf(false) }
    var serverEmailError by remember { mutableStateOf<String?>(null) }
    var noticeTitle by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showSuccessPopup by rememberSaveable { mutableStateOf(false) }
    var loggedInRole by rememberSaveable { mutableStateOf("member") }
    val busy = loading || googleLoading

    var showForgotPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var resetEmail by rememberSaveable { mutableStateOf("") }
    var resetLoading by remember { mutableStateOf(false) }
    var resetEmailError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val focus = LocalFocusManager.current

    val emailError = when {
        serverEmailError != null -> serverEmailError
        !attempted -> null
        email.isBlank() -> strings.auth.errorEmailEmpty
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
            strings.auth.errorEmailInvalidForLogin
        else -> null
    }
    val passwordError = if (attempted && password.isEmpty()) strings.auth.errorPasswordEmpty else null

    val submit = {
        attempted = true
        serverEmailError = null
        credentialsError = false
        error = null
        val trimmedEmail = email.trim()
        val isEmailValid = trimmedEmail.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
        if (isEmailValid && password.isNotEmpty() && !busy) {
            focus.clearFocus()
            passwordVisible = false
            loading = true

            FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(trimmedEmail, password)
                .addOnCompleteListener { task ->
                    val currentStrings = AppStringsProvider.get(context)
                    val user = if (task.isSuccessful) task.result?.user else null
                    if (user != null) {
                        ensureUserProfile(user)
                            .addOnSuccessListener { role ->
                                if (FirebaseAuth.getInstance().currentUser?.uid != user.uid) {
                                    loading = false
                                    return@addOnSuccessListener
                                }
                                if (role != "admin" && !user.isEmailVerified) {
                                    user.sendEmailVerification().addOnCompleteListener { verification ->
                                        val verifyStrings = AppStringsProvider.get(context)
                                        FirebaseAuth.getInstance().signOut()
                                        loading = false
                                        noticeTitle = verifyStrings.auth.verifyEmailTitle
                                        notice = if (verification.isSuccessful) {
                                            verifyStrings.auth.verifyEmailSentMessage
                                        } else {
                                            verifyStrings.auth.verifyEmailSendFailedMessage
                                        }
                                    }
                                } else {
                                    loading = false
                                    attempted = false
                                    loggedInRole = role
                                    showSuccessPopup = true
                                }
                            }
                            .addOnFailureListener {
                                if (FirebaseAuth.getInstance().currentUser?.uid == user.uid) {
                                    FirebaseAuth.getInstance().signOut()
                                }
                                loading = false
                                error = AppStringsProvider.get(context).auth.errorProfileSetupFailed
                            }
                    } else {
                        loading = false
                        when (val exception = task.exception) {
                            is FirebaseAuthInvalidUserException -> {
                                if (exception.errorCode == "ERROR_USER_DISABLED") {
                                    serverEmailError = currentStrings.auth.errorAccountDisabled
                                } else {
                                    credentialsError = true
                                    error = currentStrings.auth.errorWrongCredentials
                                }
                            }
                            is FirebaseAuthInvalidCredentialsException -> {
                                when (exception.errorCode) {
                                    "ERROR_INVALID_EMAIL" ->
                                        serverEmailError = currentStrings.auth.errorEmailInvalidForLogin
                                    else -> {
                                        credentialsError = true
                                        error = currentStrings.auth.errorWrongCredentials
                                    }
                                }
                            }
                            is FirebaseNetworkException ->
                                error = currentStrings.common.networkError
                            is FirebaseTooManyRequestsException ->
                                error = currentStrings.auth.errorTooManyLoginAttempts
                            else ->
                                error = currentStrings.auth.errorLoginFailedGeneric
                        }
                    }
                }
        }
    }

    val submitGoogleSignIn: () -> Unit = {
        if (!busy) {
            focus.clearFocus()
            passwordVisible = false
            attempted = false
            serverEmailError = null
            credentialsError = false
            error = null
            googleLoading = true
            coroutineScope.launch {
                val result = signInWithGoogle(context)
                googleLoading = false
                when (result) {
                    is GoogleSignInResult.Success -> {
                        loggedInRole = result.role
                        showSuccessPopup = true
                    }
                    GoogleSignInResult.Cancelled -> Unit
                    is GoogleSignInResult.Error -> {
                        error = result.message
                    }
                }
            }
        }
    }

    val submitResetPassword = {
        val currentStrings = AppStringsProvider.get(context)
        val trimmedResetEmail = resetEmail.trim()
        resetEmailError = when {
            trimmedResetEmail.isEmpty() -> currentStrings.auth.errorEmailEmpty
            !Patterns.EMAIL_ADDRESS.matcher(trimmedResetEmail).matches() ->
                currentStrings.auth.errorEmailInvalid
            else -> null
        }
        if (resetEmailError == null && !resetLoading) {
            focus.clearFocus()
            resetLoading = true
            FirebaseAuth.getInstance()
                .sendPasswordResetEmail(trimmedResetEmail)
                .addOnCompleteListener { task ->
                    val callbackStrings = AppStringsProvider.get(context)
                    resetLoading = false
                    val exception = task.exception
                    if (task.isSuccessful || (exception is FirebaseAuthInvalidUserException && exception.errorCode != "ERROR_USER_DISABLED")) {
                        email = trimmedResetEmail
                        showForgotPasswordDialog = false
                        noticeTitle = callbackStrings.auth.resetEmailSentTitle
                        notice = callbackStrings.auth.resetEmailSentMessage(trimmedResetEmail)
                    } else {
                        resetEmailError = when (exception) {
                            is FirebaseAuthInvalidUserException ->
                                callbackStrings.auth.errorAccountDisabled
                            is FirebaseAuthInvalidCredentialsException ->
                                callbackStrings.auth.errorEmailInvalid
                            is FirebaseNetworkException ->
                                callbackStrings.common.networkError
                            is FirebaseTooManyRequestsException ->
                                callbackStrings.auth.errorTooManyRequests
                            else ->
                                callbackStrings.auth.errorResetPasswordFailedGeneric
                        }
                    }
                }
        }
    }

    Box(
        Modifier.fillMaxSize().background(KuyNavy).testTag("login-screen")
            .safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(Modifier.widthIn(max = 440.dp).fillMaxSize()) {
            val gapScale = ((maxHeight.value - 487f) / 419f).coerceIn(0.45f, 1.5f)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height((10 * gapScale).dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = KuyBlue, contentColor = KuyText, shadowElevation = 2.dp,
                        modifier = Modifier.widthIn(min = 128.dp).heightIn(min = 40.dp).clickable(enabled = !busy, onClick = onBack),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 17.5.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(painterResource(R.drawable.login_back), null, Modifier.size(18.dp))
                            Text(strings.common.back, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    KuyLanguagePillSwitcher()
                }
                Spacer(Modifier.height((22 * gapScale).dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height(23.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Image(
                            painterResource(R.drawable.login_wordmark), strings.nav.brandLogoDesc,
                            Modifier.size((379f / 3f).dp, 19.dp), contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(strings.auth.loginHeading, color = KuyOrange, style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        strings.auth.loginSubtitle,
                        style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height((43 * gapScale).dp))
                Column(verticalArrangement = Arrangement.spacedBy(21.dp)) {
                    KuyTextField(
                        email,
                        {
                            if (!busy) {
                                email = it.take(254)
                                serverEmailError = null
                                credentialsError = false
                                error = null
                            }
                        },
                        strings.auth.emailLabel,
                        modifier = Modifier.testTag("username"),
                        errorMessage = emailError ?: if (credentialsError) "" else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                        contentType = ContentType.EmailAddress,
                    )
                    KuyTextField(
                        password,
                        {
                            if (!busy) {
                                password = it.take(128)
                                credentialsError = false
                                error = null
                            }
                        },
                        strings.auth.passwordLabel,
                        modifier = Modifier.testTag("password"),
                        errorMessage = passwordError ?: if (credentialsError) "" else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        contentType = ContentType.Password,
                        trailingContent = {
                            KuyPasswordVisibilityToggle(
                                visible = passwordVisible,
                                onToggle = { if (!busy) passwordVisible = !passwordVisible },
                                enabled = !busy,
                                modifier = Modifier.testTag("password-toggle"),
                            )
                        },
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = strings.auth.forgotPasswordLink,
                        color = KuyOrange,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .testTag("forgot-password")
                            .clickable(enabled = !busy) {
                                resetEmail = email.trim()
                                resetEmailError = null
                                showForgotPasswordDialog = true
                            },
                    )
                }
                val validationMessage = emailError ?: passwordError ?: error
                if (validationMessage != null) {
                    Text(
                        validationMessage, color = KuyError, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                Spacer(Modifier.height((115 * gapScale).dp))
                KuyPrimaryButton(
                    if (loading) strings.common.processing else strings.auth.loginButton,
                    submit,
                    Modifier.testTag("login-submit"),
                    enabled = !busy
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.auth.noAccountPrompt, style = MaterialTheme.typography.bodySmall)
                    Text(
                        strings.auth.registerButton, color = KuyOrange, style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clickable(enabled = !busy, onClick = onRegistered)
                    )
                }
                Spacer(Modifier.height((69 * gapScale).dp))
                Text(strings.auth.orLoginWith, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                KuyGoogleAuthButton(
                    onClick = submitGoogleSignIn,
                    text = if (googleLoading) strings.common.processing else strings.auth.loginWithGoogle,
                    modifier = Modifier.testTag("google-login"),
                    enabled = !busy,
                )
                Spacer(Modifier.height((136 * gapScale).dp))
            }
        }
    }
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!resetLoading) {
                    showForgotPasswordDialog = false
                    resetEmailError = null
                }
            },
            containerColor = KuyNavy,
            titleContentColor = Color.White,
            textContentColor = KuyText,
            title = {
                Text(
                    text = strings.auth.forgotPasswordDialogTitle,
                    color = KuyOrange,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.auth.forgotPasswordDialogMessage,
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
                        label = strings.auth.emailLabel,
                        modifier = Modifier.testTag("reset-email"),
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
                    modifier = Modifier.testTag("reset-submit"),
                ) {
                    Text(if (resetLoading) strings.common.sending else strings.common.send)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        resetEmailError = null
                    },
                    enabled = !resetLoading,
                    colors = ButtonDefaults.textButtonColors(contentColor = KuyText),
                ) {
                    Text(strings.common.cancel)
                }
            },
        )
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            containerColor = KuyNavy,
            titleContentColor = KuyOrange,
            textContentColor = KuyText,
            title = { Text(noticeTitle ?: strings.common.information, color = KuyOrange, style = MaterialTheme.typography.titleLarge) },
            text = { Text(message, color = KuyText, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                TextButton(
                    onClick = { notice = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = KuyOrange),
                ) { Text(strings.common.gotIt) }
            },
        )
    }
    KuySuccessPopupOverlay(
        visible = showSuccessPopup,
        illustrationRes = R.drawable.masuk_amico,
        title = strings.auth.loginSuccessTitle,
        subtitle = strings.auth.loginSuccessSubtitle,
        onContinue = {
            password = ""
            onLoggedIn(loggedInRole)
        },
    )
}

@Preview(name = "Login reference (ID)", widthDp = 440, heightDp = 906, showBackground = true)
@Preview(name = "Login compact (ID)", widthDp = 360, heightDp = 740, showBackground = true)
@Preview(name = "Login large text (ID)", widthDp = 393, heightDp = 820, fontScale = 1.5f)
@Composable
private fun LoginPreview() { OlahragaKuyTheme(language = AppLanguage.ID) { LoginScreen() } }

@Preview(name = "Login reference (EN)", widthDp = 440, heightDp = 906, showBackground = true)
@Preview(name = "Login compact (EN)", widthDp = 360, heightDp = 740, showBackground = true)
@Composable
private fun LoginEnPreview() { OlahragaKuyTheme(language = AppLanguage.EN) { LoginScreen() } }
