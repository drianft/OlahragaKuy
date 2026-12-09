package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins as KuyPoppins
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun EditProfileScreen(
    currentUsername: String,
    currentBio: String,
    onBack: () -> Unit,
    onSave: (username: String, bio: String) -> Unit,
    currentDisplayName: String = currentUsername,
    currentPhotoUrl: String? = null,
    onSaveProfileWithResult: ((
        displayName: String,
        username: String,
        bio: String,
        onSuccess: (savedDisplayName: String, savedUsername: String) -> Unit,
        onError: (String) -> Unit,
    ) -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val language = LocalAppLanguage.current

    val initialSafeUsername = remember(currentUsername, currentDisplayName) {
        resolveSafeUsernameFallback(
            rawUsername = currentUsername,
            rawDisplayName = currentDisplayName,
        )
    }
    var displayNameInput by rememberSaveable {
        mutableStateOf(normalizeDisplayName(currentDisplayName).ifEmpty { currentUsername })
    }
    var usernameInput by rememberSaveable { mutableStateOf(initialSafeUsername) }
    var bioInput by rememberSaveable { mutableStateOf(currentBio) }
    var resolvedPhotoUrl by rememberSaveable { mutableStateOf(currentPhotoUrl) }
    var hasEditedDisplayName by rememberSaveable { mutableStateOf(false) }
    var hasEditedUsername by rememberSaveable { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var usernameServerError by remember { mutableStateOf<String?>(null) }
    var generalError by remember { mutableStateOf<String?>(null) }

    // Saat dipanggil melalui signature lama (sebelum caller meneruskan displayName terpisah),
    // sinkronkan displayName, usernameLower, dan photoUrl aktual dari users/{uid} bila user belum mengetik.
    LaunchedEffect(isPreview, onSaveProfileWithResult) {
        if (isPreview || onSaveProfileWithResult != null) return@LaunchedEffect
        val user = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        } ?: return@LaunchedEffect

        if (resolvedPhotoUrl.isNullOrBlank()) {
            resolvedPhotoUrl = user.photoUrl?.toString()
        }
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc == null || !doc.exists()) return@addOnSuccessListener
                val loadedDisplay = doc.getString("displayName")
                    ?.let(::normalizeDisplayName)
                    ?.takeIf { it.isNotEmpty() }
                    ?: doc.getString("name")
                        ?.let(::normalizeDisplayName)
                        ?.takeIf { it.isNotEmpty() }
                val loadedUsername = resolveSafeUsernameFallback(
                    rawUsername = doc.getString("usernameLower")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("username"),
                    rawDisplayName = loadedDisplay ?: displayNameInput,
                    rawEmail = user.email,
                )
                val loadedPhoto = doc.getString("photoUrl")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: doc.getString("avatarUrl")?.trim()?.takeIf { it.isNotEmpty() }
                if (!hasEditedDisplayName && !loadedDisplay.isNullOrBlank()) {
                    displayNameInput = loadedDisplay
                }
                if (!hasEditedUsername) {
                    usernameInput = loadedUsername
                }
                if (!loadedPhoto.isNullOrBlank()) {
                    resolvedPhotoUrl = loadedPhoto
                }
            }
    }

    val displayNameError = if (attempted || hasEditedDisplayName) {
        validateDisplayName(displayNameInput, language = language)
    } else {
        null
    }
    val usernameError = when {
        usernameServerError != null -> usernameServerError
        attempted || hasEditedUsername -> validateUsername(usernameInput, language = language)
        else -> null
    }

    val routeSaveError: (String) -> Unit = { message ->
        saving = false
        val isUsernameRelated = message.contains("username", ignoreCase = true) ||
            message.contains("@")
        if (isUsernameRelated) {
            usernameServerError = message
            generalError = null
        } else {
            generalError = message
        }
    }

    val submitSave: () -> Unit = {
        attempted = true
        usernameServerError = null
        generalError = null

        val localDisplayErr = validateDisplayName(displayNameInput, language = language)
        val localUsernameErr = validateUsername(usernameInput, language = language)
        if (localDisplayErr == null && localUsernameErr == null && !saving) {
            focus.clearFocus()
            val normalizedDisplayName = normalizeDisplayName(displayNameInput)
            val normalizedUsername = normalizeUsername(usernameInput)
            val trimmedBio = bioInput.trim()

            when {
                onSaveProfileWithResult != null -> {
                    saving = true
                    onSaveProfileWithResult(
                        normalizedDisplayName,
                        normalizedUsername,
                        trimmedBio,
                        { _, savedUsername ->
                            saving = false
                            Toast.makeText(
                                context,
                                AppStringsProvider.get(context).profile.profileUpdatedToast,
                                Toast.LENGTH_SHORT,
                            ).show()
                            onSave(savedUsername, trimmedBio)
                        },
                        routeSaveError,
                    )
                }
                !isPreview -> {
                    val user = try {
                        FirebaseAuth.getInstance().currentUser
                    } catch (_: Exception) {
                        null
                    }
                    if (user != null) {
                        saving = true
                        saveUserProfileWithUsernameTransaction(
                            user = user,
                            displayName = normalizedDisplayName,
                            username = normalizedUsername,
                            bio = trimmedBio,
                            onSuccess = { _, _ ->
                                saving = false
                                Toast.makeText(
                                    context,
                                    AppStringsProvider.get(context).profile.profileUpdatedToast,
                                    Toast.LENGTH_SHORT,
                                ).show()
                                onBack()
                            },
                            onError = routeSaveError,
                            language = AppLanguageHolder.resolve(context),
                        )
                    } else {
                        onSave(normalizedUsername, trimmedBio)
                    }
                }
                else -> {
                    onSave(normalizedUsername, trimmedBio)
                }
            }
        }
    }

    BackHandler(enabled = saving) { }

    Scaffold(
        containerColor = NavyDark,
        topBar = {
            KuySubScreenTopBar(
                title = profileStrings.editProfileTitle,
                onBackClick = { if (!saving) onBack() },
                containerColor = NavyDark,
                showDivider = true,
                backEnabled = !saving,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            // Avatar & Edit Foto
            if (!resolvedPhotoUrl.isNullOrBlank()) {
                ProfileAvatar(size = 112.dp, photoUrl = resolvedPhotoUrl)
            } else {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDF80)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = profileStrings.avatarDesc,
                        tint = OrangeDark,
                        modifier = Modifier.size(72.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !saving) { /* Ubah Foto */ }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = profileStrings.editPhotoButton,
                    color = TextWhite,
                    fontFamily = KuyPoppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = TextWhite,
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(Modifier.height(24.dp))

            // Field 1: Display Name (boleh kembar, bebas spasi & kapitalisasi)
            OutlinedTextField(
                value = displayNameInput,
                onValueChange = { next ->
                    if (!saving) {
                        displayNameInput = next.take(DISPLAY_NAME_MAX_LENGTH)
                        hasEditedDisplayName = true
                        generalError = null
                    }
                },
                enabled = !saving,
                isError = displayNameError != null,
                label = {
                    Text(
                        profileStrings.displayNameLabel,
                        fontFamily = KuyPoppins,
                        color = if (displayNameError != null) KuyError else TextWhite.copy(alpha = 0.7f),
                    )
                },
                supportingText = {
                    Text(
                        text = displayNameError ?: profileStrings.displayNameHelper,
                        fontFamily = KuyPoppins,
                        fontSize = 11.sp,
                        color = if (displayNameError != null) KuyError else TextWhite.copy(alpha = 0.6f),
                        modifier = Modifier.semantics {
                            if (displayNameError != null) liveRegion = LiveRegionMode.Polite
                        },
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeBright,
                    unfocusedBorderColor = OrangeBright.copy(alpha = 0.6f),
                    errorBorderColor = KuyError,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    disabledTextColor = TextWhite.copy(alpha = 0.6f),
                    focusedContainerColor = NavyDark,
                    unfocusedContainerColor = NavyDark,
                    cursorColor = OrangeBright,
                ),
                singleLine = true,
            )

            Spacer(Modifier.height(14.dp))

            // Field 2: Username unik global (@username)
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { next ->
                    if (!saving) {
                        hasEditedUsername = true
                        usernameServerError = null
                        generalError = null
                        usernameInput = next.removePrefix("@").lowercase().take(USERNAME_MAX_LENGTH)
                    }
                },
                enabled = !saving,
                isError = usernameError != null,
                prefix = {
                    Text(
                        text = "@",
                        fontFamily = KuyPoppins,
                        fontWeight = FontWeight.SemiBold,
                        color = if (usernameError != null) KuyError else OrangeBright,
                    )
                },
                label = {
                    Text(
                        profileStrings.usernameLabel,
                        fontFamily = KuyPoppins,
                        color = if (usernameError != null) KuyError else TextWhite.copy(alpha = 0.7f),
                    )
                },
                supportingText = {
                    Text(
                        text = usernameError ?: profileStrings.usernameHelper,
                        fontFamily = KuyPoppins,
                        fontSize = 11.sp,
                        color = if (usernameError != null) KuyError else TextWhite.copy(alpha = 0.6f),
                        modifier = Modifier.semantics {
                            if (usernameError != null) liveRegion = LiveRegionMode.Polite
                        },
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeBright,
                    unfocusedBorderColor = OrangeBright.copy(alpha = 0.6f),
                    errorBorderColor = KuyError,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    disabledTextColor = TextWhite.copy(alpha = 0.6f),
                    focusedContainerColor = NavyDark,
                    unfocusedContainerColor = NavyDark,
                    cursorColor = OrangeBright,
                ),
                singleLine = true,
            )

            Spacer(Modifier.height(14.dp))

            // Field 3: Bio profil
            OutlinedTextField(
                value = bioInput,
                onValueChange = { if (!saving) bioInput = it },
                enabled = !saving,
                label = {
                    Text(
                        profileStrings.bioLabel,
                        fontFamily = KuyPoppins,
                        color = TextWhite.copy(alpha = 0.7f),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeBright,
                    unfocusedBorderColor = OrangeBright.copy(alpha = 0.6f),
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    disabledTextColor = TextWhite.copy(alpha = 0.6f),
                    focusedContainerColor = NavyDark,
                    unfocusedContainerColor = NavyDark,
                    cursorColor = OrangeBright,
                ),
                maxLines = 5,
            )

            if (!generalError.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = KuyError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = generalError.orEmpty(),
                        color = KuyError,
                        fontFamily = KuyPoppins,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Tombol Simpan Perubahan
            Button(
                onClick = submitSave,
                enabled = !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeDark,
                    disabledContainerColor = OrangeDark.copy(alpha = 0.6f),
                ),
            ) {
                if (saving) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                        Text(
                            text = profileStrings.savingChangesLabel,
                            color = Color.White,
                            fontFamily = KuyPoppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }
                } else {
                    Text(
                        text = profileStrings.saveChangesButton,
                        color = Color.White,
                        fontFamily = KuyPoppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(name = "Edit Profil (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun EditProfileScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        EditProfileScreen(
            currentUsername = "bibiolahraga",
            currentDisplayName = "Bibi Olahraga",
            currentBio = "You Can Do it",
            onBack = {},
            onSave = { _, _ -> },
        )
    }
}

@Preview(name = "Edit Profile (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun EditProfileScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        EditProfileScreen(
            currentUsername = "bibiolahraga",
            currentDisplayName = "Bibi Olahraga",
            currentBio = "Keep moving forward!",
            onBack = {},
            onSave = { _, _ -> },
        )
    }
}
