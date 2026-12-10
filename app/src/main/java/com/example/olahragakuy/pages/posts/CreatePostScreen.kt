package com.example.olahragakuy.pages.posts

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.PostActionCard
import com.example.olahragakuy.ui.components.PostCategoryInputSection
import com.example.olahragakuy.ui.components.SelectedPhotoSection
import com.example.olahragakuy.ui.components.TaggedFriendsRow
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// TODO: ganti ke R.drawable.post_amico setelah amico1.svg diimpor via Vector Asset Studio.
private val PostSuccessIllustration = R.drawable.amico_home

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onBack: () -> Unit, onPosted: () -> Unit) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common
    var showPhotoSheet by remember { mutableStateOf(false) }
    var selectedPhoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val context = LocalContext.current.applicationContext
    var menyimpan by remember { mutableStateOf(false) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    var showTagFriends by rememberSaveable { mutableStateOf(false) }
    var taggedFriends by rememberSaveable(stateSaver = TaggedFriendsSaver) {
        mutableStateOf(emptyList<FollowingFriend>())
    }
    var showSuccessPopup by rememberSaveable { mutableStateOf(false) }

    val fallbackDisplayName = remember(currentUser) {
        currentUser.resolveDisplayName("")
    }
    var authorDisplayName by remember(fallbackDisplayName) { mutableStateOf(fallbackDisplayName) }
    var authorUsername by remember(currentUser, fallbackDisplayName) {
        mutableStateOf(
            if (fallbackDisplayName.isNotBlank() || !currentUser?.email.isNullOrBlank()) {
                resolveSafeUsernameFallback(
                    rawUsername = null,
                    rawDisplayName = fallbackDisplayName,
                    rawEmail = currentUser?.email,
                )
            } else {
                ""
            },
        )
    }
    var authorPhotoUrl by remember(currentUser) { mutableStateOf(currentUser?.photoUrl?.toString()) }
    val effectiveAuthorDisplayName = authorDisplayName.ifBlank { feed.createPostDefaultFriendName }
    val effectiveAuthorUsername = authorUsername.ifBlank {
        resolveSafeUsernameFallback(
            rawUsername = null,
            rawDisplayName = effectiveAuthorDisplayName,
            rawEmail = currentUser?.email,
        )
    }

    LaunchedEffect(isPreview, currentUser?.uid) {
        if (isPreview) return@LaunchedEffect
        val user = currentUser ?: return@LaunchedEffect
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
                    ?: fallbackDisplayName
                val loadedUsername = resolveSafeUsernameFallback(
                    rawUsername = doc.getString("usernameLower")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("username"),
                    rawDisplayName = loadedDisplay,
                    rawEmail = user.email,
                )
                val loadedPhoto = doc.getString("photoUrl")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: doc.getString("avatarUrl")?.trim()?.takeIf { it.isNotEmpty() }
                authorDisplayName = loadedDisplay
                authorUsername = loadedUsername
                if (!loadedPhoto.isNullOrBlank()) authorPhotoUrl = loadedPhoto
            }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhoto = uri
    }
    val launchPhotoPicker = {
        photoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    BackHandler(enabled = menyimpan) { }
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = HomeNavy,
            contentColor = HomeText,
            topBar = {
                CreatePostTopBar(
                    isSaving = menyimpan,
                    canPost = !menyimpan && isValidPostCaption(draft),
                    onBack = onBack,
                    onPostClick = {
                        if (isPreview) return@CreatePostTopBar
                        menyimpan = true
                        notice = null
                        val auth = FirebaseAuth.getInstance()
                        val activeUid = auth.currentUser?.uid.orEmpty()
                        val safeTaggedFriends = taggedFriends.filter { friend ->
                            activeUid.isBlank() ||
                                shouldSendOrShowSocialNotification(
                                    type = NotificationType.TAG,
                                    actorId = activeUid,
                                    recipientUid = friend.uid,
                                )
                        }
                        submitNewPost(
                            context = context,
                            auth = auth,
                            db = FirebaseFirestore.getInstance(),
                            authorName = effectiveAuthorDisplayName,
                            authorUsername = effectiveAuthorUsername,
                            caption = draft.trim(),
                            category = category,
                            photoUri = selectedPhoto,
                            taggedFriends = safeTaggedFriends,
                            onWaitingUpload = {
                                notice = AppStringsProvider.get(context).feed.createPostUploadWaitingNotice
                            },
                            onSuccess = {
                                draft = ""
                                category = ""
                                selectedPhoto = null
                                taggedFriends = emptyList()
                                menyimpan = false
                                showSuccessPopup = true
                            },
                            onError = { message ->
                                menyimpan = false
                                notice = message
                            },
                        )
                    },
                )
            },
        ) { insets ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(insets)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KuyUserAvatar(name = effectiveAuthorDisplayName, photoUrl = authorPhotoUrl)
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = effectiveAuthorDisplayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HomeText,
                            )
                            Text(
                                text = formatUsernameHandle(effectiveAuthorUsername, effectiveAuthorDisplayName),
                                fontSize = 12.sp,
                                color = HomeText.copy(alpha = 0.65f),
                            )
                        }
                    }
                    val counterSeverity = resolveCaptionCounterSeverity(draft.length)
                    val counterColor = when (counterSeverity) {
                        CaptionCounterSeverity.NORMAL -> Color.White.copy(alpha = 0.55f)
                        CaptionCounterSeverity.NEAR_LIMIT -> HomeOrange
                        CaptionCounterSeverity.AT_OR_OVER_LIMIT -> Color(0xFFFF6B6B)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { next ->
                                draft = clampPostCaptionInput(previous = draft, next = next)
                            },
                            enabled = !menyimpan,
                            placeholder = {
                                Text(feed.createPostCaptionPlaceholder, fontSize = 11.sp)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            shape = RoundedCornerShape(14.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = HomeText),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HomeOrange,
                                unfocusedBorderColor = HomeOrange,
                                focusedTextColor = HomeText,
                                unfocusedTextColor = HomeText,
                                focusedPlaceholderColor = HomeText.copy(alpha = 0.75f),
                                unfocusedPlaceholderColor = HomeText.copy(alpha = 0.75f),
                                cursorColor = HomeOrange,
                            ),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${draft.length}/$POST_CAPTION_MAX_LENGTH",
                                color = counterColor,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                fontWeight = if (counterSeverity == CaptionCounterSeverity.NORMAL) {
                                    FontWeight.Normal
                                } else {
                                    FontWeight.SemiBold
                                },
                            )
                        }
                    }
                    PostCategoryInputSection(
                        category = category,
                        enabled = !menyimpan,
                        onCategoryChange = { category = it },
                        onToggleQuickTag = { tag -> category = toggleCategoryTag(category, tag) },
                    )
                    selectedPhoto?.let { uri ->
                        SelectedPhotoSection(
                            uri = uri,
                            enabled = !menyimpan,
                            onChangePhoto = launchPhotoPicker,
                            onRemovePhoto = { selectedPhoto = null },
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PostActionCard(
                            label = feed.createPostAddPhotoCardLabel,
                            photo = true,
                            enabled = !menyimpan,
                            modifier = Modifier.weight(1f),
                            onClick = launchPhotoPicker,
                        )
                        PostActionCard(
                            label = feed.createPostTagFriendsCardLabel,
                            photo = false,
                            enabled = !menyimpan,
                            modifier = Modifier.weight(1f),
                            onClick = { showTagFriends = true },
                        )
                    }
                    if (taggedFriends.isNotEmpty()) {
                        TaggedFriendsRow(
                            friends = taggedFriends,
                            enabled = !menyimpan,
                            onRemove = { taggedFriends = toggleTaggedFriend(taggedFriends, it) },
                        )
                    }
                    notice?.let {
                        Text(it, color = HomeText, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (showPhotoSheet) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoSheet = false },
                containerColor = HomeBlue,
                contentColor = HomeText,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        feed.createPostPhotoSheetTitle,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showPhotoSheet = false
                            launchPhotoPicker()
                        },
                    ) {
                        Text(feed.createPostChooseFromGallery)
                    }
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showPhotoSheet = false },
                    ) {
                        Text(common.cancel, color = HomeText)
                    }
                }
            }
        }

        if (showTagFriends) {
            TagFriendsScreen(
                selected = taggedFriends,
                onSelectedChange = { taggedFriends = it },
                onBack = { showTagFriends = false },
            )
        }

        KuySuccessPopupOverlay(
            visible = showSuccessPopup,
            illustrationRes = PostSuccessIllustration,
            subtitle = feed.createPostSuccessSubtitle,
            onContinue = {
                showSuccessPopup = false
                onPosted()
            },
        )
    }
}

@Composable
private fun CreatePostTopBar(
    isSaving: Boolean,
    canPost: Boolean,
    onBack: () -> Unit,
    onPostClick: () -> Unit,
) {
    val feed = LocalAppStrings.current.feed
    KuySubScreenTopBar(
        title = feed.createPostTitle,
        onBackClick = onBack,
        backEnabled = !isSaving,
        showDivider = true,
        actions = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF54CC0C),
                    contentColor = HomeText,
                    disabledContainerColor = Color(0xFF54CC0C).copy(alpha = 0.55f),
                    disabledContentColor = HomeText.copy(alpha = 0.7f),
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                shape = RoundedCornerShape(24.dp),
                enabled = canPost,
                onClick = onPostClick,
            ) {
                Text(if (isSaving) feed.createPostSavingButton else feed.createPostButton)
            }
        },
    )
}

@Preview(name = "Create Post (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CreatePostScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        CreatePostScreen(onBack = {}, onPosted = {})
    }
}

@Preview(name = "Create Post (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CreatePostScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        CreatePostScreen(onBack = {}, onPosted = {})
    }
}

@Preview(name = "Post Success Popup (ID)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun BerhasilPostingPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        Box(Modifier.fillMaxSize().background(HomeNavy)) {
            KuySuccessPopupOverlay(
                visible = true,
                illustrationRes = PostSuccessIllustration,
                subtitle = LocalAppStrings.current.feed.createPostSuccessSubtitle,
                onContinue = {},
            )
        }
    }
}

@Preview(name = "Post Success Popup (EN)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun BerhasilPostingEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        Box(Modifier.fillMaxSize().background(HomeNavy)) {
            KuySuccessPopupOverlay(
                visible = true,
                illustrationRes = PostSuccessIllustration,
                subtitle = LocalAppStrings.current.feed.createPostSuccessSubtitle,
                onContinue = {},
            )
        }
    }
}
