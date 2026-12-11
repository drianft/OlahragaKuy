package com.example.olahragakuy.pages

import android.util.Patterns
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import com.example.olahragakuy.ui.components.KuyAuthBackButton
import com.example.olahragakuy.ui.components.KuyAuthGoogleButton
import com.example.olahragakuy.ui.components.KuyAuthOrDivider
import com.example.olahragakuy.ui.components.KuyAuthPrimaryButton
import com.example.olahragakuy.ui.components.KuyAuthTextField
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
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
import kotlinx.coroutines.launch

private val LoginDialogSurfaceColor = Color(0xFF12263E)

/** Layar Masuk 1-layar langsung bergaya minimalis modern ala X di atas kanvas [HomeNavy]. */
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
    val isPreview = LocalInspectionMode.current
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
        if (!busy && !isPreview) {
            focus.clearFocus()
            passwordVisible = false
            attempted = false
            serverEmailError = null
            credentialsError = false
            error = null
            googleLoading = true
            coroutineScope.launch {
                try {
                    when (val result = signInWithGoogle(context)) {
                        is GoogleSignInResult.Success -> {
                            loggedInRole = result.role
                            showSuccessPopup = true
                        }
                        GoogleSignInResult.Cancelled -> Unit
                        is GoogleSignInResult.Error -> {
                            error = result.message
                            if (result.message.isNotBlank()) {
                                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                } finally {
                    googleLoading = false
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
        modifier = Modifier
            .fillMaxSize()
            .background(HomeNavy)
            .testTag("login-screen")
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KuyAuthBackButton(
                    onClick = onBack,
                    enabled = !busy,
                )
                KuyLanguagePillSwitcher()
            }

            Spacer(Modifier.height(24.dp))
            Image(
                painter = painterResource(R.drawable.logo_olahragakuy_1),
                contentDescription = strings.nav.brandLogoDesc,
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.auth.loginHeading,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.auth.loginSubtitle,
                color = Color.White.copy(alpha = 0.65f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KuyAuthTextField(
                    value = email,
                    onValueChange = {
                        if (!busy) {
                            email = it.take(254)
                            serverEmailError = null
                            credentialsError = false
                            error = null
                        }
                    },
                    label = strings.auth.emailLabel,
                    modifier = Modifier.testTag("username"),
                    isError = emailError != null || credentialsError,
                    errorText = emailError,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                    contentType = ContentType.EmailAddress,
                )
                KuyAuthTextField(
                    value = password,
                    onValueChange = {
                        if (!busy) {
                            password = it.take(128)
                            credentialsError = false
                            error = null
                        }
                    },
                    label = strings.auth.passwordLabel,
                    modifier = Modifier.testTag("password"),
                    isError = passwordError != null || credentialsError,
                    errorText = passwordError,
                    enabled = !busy,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = strings.auth.forgotPasswordLink,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .testTag("forgot-password")
                        .clickable(enabled = !busy) {
                            resetEmail = email.trim()
                            resetEmailError = null
                            showForgotPasswordDialog = true
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                )
            }

            error?.let { errMsg ->
                Text(
                    text = errMsg,
                    color = KuyError,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            Spacer(Modifier.height(22.dp))
            KuyAuthPrimaryButton(
                text = if (loading) strings.common.processing else strings.auth.loginButton,
                onClick = submit,
                modifier = Modifier.testTag("login-submit"),
                enabled = !busy,
                isLoading = loading,
            )

            Spacer(Modifier.height(20.dp))
            KuyAuthOrDivider()
            Spacer(Modifier.height(20.dp))

            KuyAuthGoogleButton(
                onClick = submitGoogleSignIn,
                text = if (googleLoading) strings.common.processing else strings.auth.continueWithGoogle,
                modifier = Modifier.testTag("google-login"),
                enabled = !busy,
                isLoading = googleLoading,
            )

            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.auth.noAccountPrompt,
                    color = Color.White.copy(alpha = 0.68f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                )
                Text(
                    text = strings.auth.registerButton,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(enabled = !busy, onClick = onRegistered)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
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
            containerColor = LoginDialogSurfaceColor,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.auth.forgotPasswordDialogTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.auth.forgotPasswordDialogMessage,
                        color = Color.White.copy(alpha = 0.75f),
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                    KuyAuthTextField(
                        value = resetEmail,
                        onValueChange = {
                            if (!resetLoading) {
                                resetEmail = it.take(254)
                                resetEmailError = null
                            }
                        },
                        label = strings.auth.emailLabel,
                        modifier = Modifier.testTag("reset-email"),
                        errorText = resetEmailError,
                        enabled = !resetLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitResetPassword() }),
                        contentType = ContentType.EmailAddress,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = submitResetPassword,
                    enabled = !resetLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeOrange,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("reset-submit"),
                ) {
                    Text(
                        text = if (resetLoading) strings.common.sending else strings.common.send,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        resetEmailError = null
                    },
                    enabled = !resetLoading,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.78f)),
                ) {
                    Text(strings.common.cancel, fontFamily = Poppins)
                }
            },
        )
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            containerColor = LoginDialogSurfaceColor,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = noticeTitle ?: strings.common.information,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            },
            text = {
                Text(
                    text = message,
                    color = Color.White.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { notice = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = HomeOrange),
                ) {
                    Text(
                        text = strings.common.gotIt,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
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
