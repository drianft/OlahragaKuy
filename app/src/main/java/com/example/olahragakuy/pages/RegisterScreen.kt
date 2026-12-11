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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.DISPLAY_NAME_MAX_LENGTH
import com.example.olahragakuy.pages.profile.user.USERNAME_MAX_LENGTH
import com.example.olahragakuy.pages.profile.user.UsernameTakenException
import com.example.olahragakuy.pages.profile.user.checkUsernameAvailability
import com.example.olahragakuy.pages.profile.user.ensureUserProfile
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.suggestUsernameBaseFromName
import com.example.olahragakuy.pages.profile.user.validateDisplayName
import com.example.olahragakuy.pages.profile.user.validateUsername
import com.example.olahragakuy.ui.components.KuyAuthBackButton
import com.example.olahragakuy.ui.components.KuyAuthGoogleButton
import com.example.olahragakuy.ui.components.KuyAuthOrDivider
import com.example.olahragakuy.ui.components.KuyAuthPrimaryButton
import com.example.olahragakuy.ui.components.KuyAuthTextField
import com.example.olahragakuy.ui.components.KuyAuthUsernameField
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.nav
import com.example.olahragakuy.ui.theme.*
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch

private val RegisterDialogSurfaceColor = Color(0xFF12263E)

/** Layar Daftar 1-layar langsung bergaya minimalis modern ala X di atas kanvas [HomeNavy]. */
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    onLogin: () -> Unit = onBack,
    onRegisteredWithEmail: (String) -> Unit = {},
    onGoogleSignedIn: (String) -> Unit = {},
) {
    var displayName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var hasManuallyEditedUsername by rememberSaveable { mutableStateOf(false) }
    var displayNameTouched by remember { mutableStateOf(false) }
    var usernameTouched by remember { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var registeredEmail by rememberSaveable { mutableStateOf("") }
    // Passwords deliberately stay out of saved instance state.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var googleLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var serverUsernameError by remember { mutableStateOf<String?>(null) }
    var serverEmailError by remember { mutableStateOf<String?>(null) }
    var serverPasswordError by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showSuccessPopup by rememberSaveable { mutableStateOf(false) }
    var showGoogleSuccessPopup by rememberSaveable { mutableStateOf(false) }
    var googleSignedInRole by rememberSaveable { mutableStateOf("member") }
    var googleIsNewUser by rememberSaveable { mutableStateOf(true) }
    val busy = loading || googleLoading
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val focus = LocalFocusManager.current

    val displayNameError = if (attempted || displayNameTouched) {
        validateDisplayName(displayName, language)
    } else {
        null
    }
    val usernameError = when {
        serverUsernameError != null -> serverUsernameError
        attempted || usernameTouched || username.isNotEmpty() -> validateUsername(username, language)
        else -> null
    }
    val emailError = when {
        serverEmailError != null -> serverEmailError
        !attempted -> null
        email.isBlank() -> strings.auth.errorEmailEmpty
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
            strings.auth.errorEmailInvalidForRegister
        else -> null
    }
    val passwordError = when {
        serverPasswordError != null -> serverPasswordError
        !attempted -> null
        password.isEmpty() -> strings.auth.errorPasswordEmpty
        password.length < 8 || !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
            strings.auth.errorPasswordRequirements
        else -> null
    }
    val confirmationError = when {
        !attempted -> null
        confirmation.isEmpty() -> strings.auth.errorConfirmPasswordEmpty
        password != confirmation -> strings.auth.errorPasswordsMismatch
        else -> null
    }

    val submit: () -> Unit = {
        attempted = true
        serverUsernameError = null
        serverEmailError = null
        serverPasswordError = null
        error = null

        val normalizedDisplayName = normalizeDisplayName(displayName)
        val normalizedUsername = normalizeUsername(username)
        val trimmedEmail = email.trim()
        val isDisplayNameValid = validateDisplayName(displayName, language) == null
        val isUsernameValid = validateUsername(username, language) == null
        val isEmailValid = trimmedEmail.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
        val isPasswordValid = password.length >= 8 &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() }
        val isFormValid = isDisplayNameValid &&
            isUsernameValid &&
            isEmailValid &&
            isPasswordValid &&
            password == confirmation

        if (isFormValid && !busy) {
            focus.clearFocus()
            passwordVisible = false
            confirmationVisible = false
            loading = true

            checkUsernameAvailability(
                rawUsername = normalizedUsername,
                onTaken = { taken ->
                    loading = false
                    serverUsernameError = AppStringsProvider.get(context).auth.usernameTakenError(taken)
                },
                onError = { errMsg ->
                    loading = false
                    error = errMsg
                },
                onAvailable = {
                    val auth = FirebaseAuth.getInstance()
                    auth.createUserWithEmailAndPassword(trimmedEmail, password)
                        .addOnCompleteListener { result ->
                            if (result.isSuccessful) {
                                val user = result.result.user
                                if (user != null) {
                                    user.updateProfile(
                                        UserProfileChangeRequest.Builder()
                                            .setDisplayName(normalizedDisplayName)
                                            .build(),
                                    ).addOnCompleteListener { profileResult ->
                                        ensureUserProfile(
                                            user = user,
                                            preferredUsername = normalizedUsername,
                                            preferredDisplayName = normalizedDisplayName,
                                            strictPreferredUsername = true,
                                        ).addOnCompleteListener { firestoreResult ->
                                            val takenError = findUsernameTakenException(firestoreResult.exception)
                                            if (takenError != null) {
                                                // Race condition: username baru saja diklaim akun lain.
                                                // Hapus akun Auth baru (best-effort) agar email tidak nyangkut.
                                                user.delete().addOnCompleteListener {
                                                    if (auth.currentUser?.uid == user.uid) {
                                                        auth.signOut()
                                                    }
                                                    loading = false
                                                    val takenHandle = takenError.attemptedUsername
                                                        .ifBlank { normalizedUsername }
                                                    serverUsernameError = AppStringsProvider.get(context)
                                                        .auth.usernameTakenError(takenHandle)
                                                }
                                                return@addOnCompleteListener
                                            }

                                            attempted = false
                                            password = ""
                                            confirmation = ""
                                            registeredEmail = trimmedEmail
                                            user.sendEmailVerification().addOnCompleteListener { verificationResult ->
                                                val callbackStrings = AppStringsProvider.get(context)
                                                auth.signOut()
                                                loading = false
                                                if (profileResult.isSuccessful && firestoreResult.isSuccessful &&
                                                    verificationResult.isSuccessful
                                                ) {
                                                    showSuccessPopup = true
                                                } else {
                                                    notice = buildString {
                                                        append(callbackStrings.auth.registerPartialCreatedPrefix)
                                                        if (!firestoreResult.isSuccessful) {
                                                            append(callbackStrings.auth.registerPartialFirestoreFailed)
                                                        }
                                                        if (!profileResult.isSuccessful) {
                                                            append(callbackStrings.auth.registerPartialProfileFailed)
                                                        }
                                                        if (!verificationResult.isSuccessful) {
                                                            append(callbackStrings.auth.registerPartialVerificationFailed)
                                                        } else {
                                                            append(callbackStrings.auth.registerPartialCheckEmail)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    attempted = false
                                    password = ""
                                    confirmation = ""
                                    registeredEmail = trimmedEmail
                                    auth.signOut()
                                    loading = false
                                    showSuccessPopup = true
                                }
                            } else {
                                val callbackStrings = AppStringsProvider.get(context)
                                loading = false
                                when (result.exception) {
                                    is FirebaseAuthUserCollisionException ->
                                        serverEmailError = callbackStrings.auth.errorEmailAlreadyRegistered
                                    is FirebaseAuthWeakPasswordException ->
                                        serverPasswordError = callbackStrings.auth.errorWeakPassword
                                    is FirebaseAuthInvalidCredentialsException ->
                                        serverEmailError = callbackStrings.auth.errorEmailInvalidForRegister
                                    is FirebaseNetworkException ->
                                        error = callbackStrings.common.networkError
                                    is FirebaseTooManyRequestsException ->
                                        error = callbackStrings.auth.errorTooManyRegisterAttempts
                                    else ->
                                        error = callbackStrings.auth.errorRegisterFailedGeneric
                                }
                            }
                        }
                },
            )
        }
    }

    val submitGoogleSignIn: () -> Unit = {
        if (!busy && !isPreview) {
            focus.clearFocus()
            passwordVisible = false
            confirmationVisible = false
            attempted = false
            serverUsernameError = null
            serverEmailError = null
            serverPasswordError = null
            error = null
            googleLoading = true
            coroutineScope.launch {
                try {
                    when (val result = signInWithGoogle(context)) {
                        is GoogleSignInResult.Success -> {
                            password = ""
                            confirmation = ""
                            googleSignedInRole = result.role
                            googleIsNewUser = result.isNewUser
                            showGoogleSuccessPopup = true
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeNavy)
            .testTag("register-screen")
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
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                KuyAuthBackButton(
                    onClick = onBack,
                    enabled = !busy,
                )
            }

            Spacer(Modifier.height(14.dp))
            Image(
                painter = painterResource(R.drawable.logo_olahragakuy_1),
                contentDescription = strings.nav.brandLogoDesc,
                modifier = Modifier.size(44.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.auth.registerHeading,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.auth.registerSubtitle,
                color = Color.White.copy(alpha = 0.65f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(22.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KuyAuthTextField(
                    value = displayName,
                    onValueChange = { next ->
                        if (!busy) {
                            val clipped = next.take(DISPLAY_NAME_MAX_LENGTH)
                            displayName = clipped
                            displayNameTouched = true
                            error = null
                            if (!hasManuallyEditedUsername) {
                                serverUsernameError = null
                                username = if (clipped.isBlank()) {
                                    ""
                                } else {
                                    suggestUsernameBaseFromName(clipped)
                                }
                            }
                        }
                    },
                    label = strings.auth.displayNameLabel,
                    modifier = Modifier.testTag("register-display-name"),
                    errorText = displayNameError,
                    supportingText = strings.auth.displayNameHelper,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                    contentType = ContentType.PersonFullName,
                )

                KuyAuthUsernameField(
                    value = username,
                    onValueChange = { next ->
                        if (!busy) {
                            hasManuallyEditedUsername = true
                            usernameTouched = true
                            serverUsernameError = null
                            error = null
                            username = next.removePrefix("@").lowercase().take(USERNAME_MAX_LENGTH)
                        }
                    },
                    label = strings.auth.usernameLabel,
                    modifier = Modifier.testTag("register-username"),
                    placeholder = strings.auth.usernamePlaceholder,
                    errorText = usernameError,
                    supportingText = strings.auth.usernameHelper,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                )

                KuyAuthTextField(
                    value = email,
                    onValueChange = {
                        if (!busy) {
                            email = it.take(254)
                            serverEmailError = null
                            error = null
                        }
                    },
                    label = strings.auth.emailLabel,
                    modifier = Modifier.testTag("register-email"),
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
                            serverPasswordError = null
                            error = null
                        }
                    },
                    label = strings.auth.passwordLabel,
                    modifier = Modifier.testTag("register-password"),
                    errorText = passwordError,
                    supportingText = strings.auth.passwordHelper,
                    enabled = !busy,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                    contentType = ContentType.NewPassword,
                    trailingContent = {
                        KuyPasswordVisibilityToggle(
                            visible = passwordVisible,
                            onToggle = { if (!busy) passwordVisible = !passwordVisible },
                            enabled = !busy,
                            modifier = Modifier.testTag("register-password-toggle"),
                        )
                    },
                )

                KuyAuthTextField(
                    value = confirmation,
                    onValueChange = {
                        if (!busy) {
                            confirmation = it.take(128)
                            error = null
                        }
                    },
                    label = strings.auth.confirmPasswordLabel,
                    modifier = Modifier.testTag("register-confirmation"),
                    errorText = confirmationError,
                    enabled = !busy,
                    visualTransformation = if (confirmationVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    contentType = ContentType.NewPassword,
                    trailingContent = {
                        KuyPasswordVisibilityToggle(
                            visible = confirmationVisible,
                            onToggle = { if (!busy) confirmationVisible = !confirmationVisible },
                            enabled = !busy,
                            modifier = Modifier.testTag("register-confirmation-toggle"),
                        )
                    },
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
                        .padding(top = 10.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            Spacer(Modifier.height(20.dp))
            KuyAuthPrimaryButton(
                text = if (loading) strings.common.processing else strings.auth.registerButton,
                onClick = submit,
                modifier = Modifier.testTag("register-submit"),
                enabled = !busy,
                isLoading = loading,
            )

            Spacer(Modifier.height(16.dp))
            KuyAuthOrDivider()
            Spacer(Modifier.height(16.dp))

            KuyAuthGoogleButton(
                onClick = submitGoogleSignIn,
                text = if (googleLoading) strings.common.processing else strings.auth.continueWithGoogle,
                modifier = Modifier.testTag("google-register"),
                enabled = !busy,
                isLoading = googleLoading,
            )

            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.auth.alreadyHaveAccountPrompt,
                    color = Color.White.copy(alpha = 0.68f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                )
                Text(
                    text = strings.auth.loginButton,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(enabled = !busy, onClick = onLogin)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            containerColor = RegisterDialogSurfaceColor,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.common.information,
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
        illustrationRes = R.drawable.daftar_amico,
        title = strings.auth.registerSuccessTitle,
        subtitle = strings.auth.registerSuccessSubtitle,
        onContinue = {
            onRegisteredWithEmail(registeredEmail)
            onRegistered()
        },
    )
    KuySuccessPopupOverlay(
        visible = showGoogleSuccessPopup,
        illustrationRes = if (googleIsNewUser) R.drawable.daftar_amico else R.drawable.masuk_amico,
        title = if (googleIsNewUser) strings.auth.registerSuccessTitle else strings.auth.loginSuccessTitle,
        subtitle = if (googleIsNewUser) {
            strings.auth.googleRegisterSuccessSubtitle
        } else {
            strings.auth.googleLoginSuccessSubtitle
        },
        onContinue = {
            showGoogleSuccessPopup = false
            onGoogleSignedIn(googleSignedInRole)
        },
    )
}

private fun findUsernameTakenException(error: Throwable?): UsernameTakenException? {
    var current: Throwable? = error
    while (current != null) {
        if (current is UsernameTakenException) return current
        current = current.cause
    }
    return null
}

@Preview(name = "Register reference (ID)", widthDp = 440, heightDp = 956, showBackground = true)
@Preview(name = "Register compact (ID)", widthDp = 360, heightDp = 740, showBackground = true)
@Composable
private fun RegisterPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) { RegisterScreen(onBack = {}, onRegistered = {}) }
}

@Preview(name = "Register reference (EN)", widthDp = 440, heightDp = 956, showBackground = true)
@Preview(name = "Register compact (EN)", widthDp = 360, heightDp = 740, showBackground = true)
@Composable
private fun RegisterEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) { RegisterScreen(onBack = {}, onRegistered = {}) }
}
