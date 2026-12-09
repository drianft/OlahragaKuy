package com.example.olahragakuy.pages

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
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
import com.example.olahragakuy.ui.components.KuyGoogleAuthButton
import com.example.olahragakuy.ui.components.KuyPasswordVisibilityToggle
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.components.KuyTextField
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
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
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val focus = LocalFocusManager.current

    val displayNameError = if (attempted || displayNameTouched) {
        validateDisplayName(displayName)
    } else {
        null
    }
    val usernameError = when {
        serverUsernameError != null -> serverUsernameError
        attempted || usernameTouched || username.isNotEmpty() -> validateUsername(username)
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
        val isDisplayNameValid = validateDisplayName(displayName) == null
        val isUsernameValid = validateUsername(username) == null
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
        if (!busy) {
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
                val result = signInWithGoogle(context)
                googleLoading = false
                when (result) {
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
                    }
                }
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(KuyNavy).testTag("register-screen")
            .safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(Modifier.widthIn(max = 440.dp).fillMaxSize()) {
            val gapScale = ((maxHeight.value - 560f) / 396f).coerceIn(0.45f, 1.3f)
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height((10 * gapScale).dp))
                Box(Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = onBack, enabled = !busy,
                        modifier = Modifier.widthIn(min = 128.dp).heightIn(min = 40.dp),
                        shape = RoundedCornerShape(24.dp), color = KuyBlue, contentColor = KuyText,
                    ) {
                        Row(
                            Modifier.padding(horizontal = 17.5.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(painterResource(R.drawable.login_back), null, Modifier.size(18.dp))
                            Text(strings.common.back, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height((25 * gapScale).dp))
                Image(
                    painterResource(R.drawable.login_wordmark), strings.nav.brandLogoDesc,
                    Modifier.size((379f / 3f).dp, 19.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(strings.auth.registerHeading, color = KuyOrange, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(2.dp))
                Text(
                    strings.auth.registerSubtitle,
                    style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height((36 * gapScale).dp))
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(Modifier.fillMaxWidth()) {
                        KuyTextField(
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
                            errorMessage = displayNameError,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                autoCorrectEnabled = false,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                            contentType = ContentType.PersonFullName,
                        )
                        if (displayNameError != null) {
                            Text(
                                displayNameError,
                                color = KuyError,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        } else {
                            Text(
                                strings.auth.displayNameHelper,
                                color = KuyText.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp),
                            )
                        }
                    }
                    Column(Modifier.fillMaxWidth()) {
                        RegisterUsernameTextField(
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
                            errorMessage = usernameError,
                            modifier = Modifier.testTag("register-username"),
                            onNext = { focus.moveFocus(FocusDirection.Down) },
                        )
                        if (usernameError != null) {
                            Text(
                                usernameError,
                                color = KuyError,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        } else {
                            Text(
                                strings.auth.usernameHelper,
                                color = KuyText.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp),
                            )
                        }
                    }
                    Column(Modifier.fillMaxWidth()) {
                        KuyTextField(
                            email,
                            {
                                if (!busy) {
                                    email = it.take(254)
                                    serverEmailError = null
                                    error = null
                                }
                            },
                            strings.auth.emailLabel,
                            modifier = Modifier.testTag("register-email"),
                            errorMessage = emailError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email, autoCorrectEnabled = false, imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                            contentType = ContentType.EmailAddress,
                        )
                        emailError?.let { errMsg ->
                            Text(
                                errMsg,
                                color = KuyError,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                    Column(Modifier.fillMaxWidth()) {
                        KuyTextField(
                            password,
                            {
                                if (!busy) {
                                    password = it.take(128)
                                    serverPasswordError = null
                                    error = null
                                }
                            },
                            strings.auth.passwordLabel,
                            modifier = Modifier.testTag("register-password"),
                            errorMessage = passwordError,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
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
                        if (passwordError != null) {
                            Text(
                                passwordError,
                                color = KuyError,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        } else {
                            Text(
                                strings.auth.passwordHelper,
                                color = KuyText.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp),
                            )
                        }
                    }
                    Column(Modifier.fillMaxWidth()) {
                        KuyTextField(
                            confirmation,
                            {
                                if (!busy) {
                                    confirmation = it.take(128)
                                    error = null
                                }
                            },
                            strings.auth.confirmPasswordLabel,
                            modifier = Modifier.testTag("register-confirmation"),
                            errorMessage = confirmationError,
                            visualTransformation = if (confirmationVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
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
                        confirmationError?.let { errMsg ->
                            Text(
                                errMsg,
                                color = KuyError,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                }
                error?.let { errMsg ->
                    Text(
                        errMsg,
                        color = KuyError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Spacer(Modifier.height((48 * gapScale).dp))
                Button(
                    onClick = submit, enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(60.dp).testTag("register-submit"),
                    shape = RoundedCornerShape(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KuyButton, contentColor = KuyText),
                ) {
                    Text(
                        if (loading) strings.common.processing else strings.auth.registerButton,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.auth.alreadyHaveAccountPrompt, style = MaterialTheme.typography.bodySmall)
                    TextButton(
                        onClick = onLogin, enabled = !busy, contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = KuyOrange),
                    ) { Text(strings.auth.loginButton, style = MaterialTheme.typography.labelLarge) }
                }
                Spacer(Modifier.height((45 * gapScale).dp))
                Text(strings.auth.orLoginWith, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                KuyGoogleAuthButton(
                    onClick = submitGoogleSignIn,
                    text = if (googleLoading) strings.common.processing else strings.auth.loginWithGoogle,
                    modifier = Modifier.testTag("google-register"),
                    enabled = !busy,
                )
                Spacer(Modifier.height((100 * gapScale).dp))
            }
        }
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null }, title = { Text(strings.common.information) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text(strings.common.gotIt) } },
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

@Composable
private fun RegisterUsernameTextField(
    value: String,
    onValueChange: (String) -> Unit,
    errorMessage: String?,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .semantics {
                contentDescription = strings.auth.usernameLabel
                contentType = ContentType.Username
                errorMessage?.let { if (it.isNotEmpty()) error(it) }
            },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(color = KuyText),
        cursorBrush = SolidColor(KuyOrange),
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KuyNavy,
                border = BorderStroke(1.dp, if (errorMessage == null) KuyButton else KuyError),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = strings.auth.usernameLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                        ),
                        color = if (errorMessage == null) KuyOrange else KuyError,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "@",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (errorMessage == null) KuyOrange else KuyError,
                        )
                        Spacer(Modifier.width(2.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = strings.auth.usernamePlaceholder,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KuyText.copy(alpha = 0.45f),
                                )
                            }
                            innerTextField()
                        }
                    }
                }
            }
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

@Preview(name = "Register reference (ID)", widthDp = 440, heightDp = 956, showSystemUi = true)
@Preview(name = "Register compact (ID)", widthDp = 360, heightDp = 740)
@Composable
private fun RegisterPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) { RegisterScreen(onBack = {}, onRegistered = {}) }
}

@Preview(name = "Register reference (EN)", widthDp = 440, heightDp = 956, showSystemUi = true)
@Preview(name = "Register compact (EN)", widthDp = 360, heightDp = 740)
@Composable
private fun RegisterEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) { RegisterScreen(onBack = {}, onRegistered = {}) }
}
