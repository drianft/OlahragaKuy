package com.example.olahragakuy.pages.posts

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.normalizeDisplayName
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.PostActionCard
import com.example.olahragakuy.ui.components.PostCategoryInputSection
import com.example.olahragakuy.ui.components.SelectedPhotosStripSection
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
import java.io.File

// TODO: ganti ke R.drawable.post_amico setelah amico1.svg diimpor via Vector Asset Studio.
private val PostSuccessIllustration = R.drawable.amico_home

private val SelectedPhotoUrisSaver: Saver<List<Uri>, ArrayList<String>> = Saver(
    save = { uris -> ArrayList(uris.map { it.toString() }) },
    restore = { saved ->
        saved.mapNotNull { raw -> runCatching { Uri.parse(raw) }.getOrNull() }
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    onBack: () -> Unit,
    onPosted: () -> Unit,
    initialSelectedPhotos: List<Uri> = emptyList(),
    initialDraft: String = "",
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var selectedPhotos by rememberSaveable(stateSaver = SelectedPhotoUrisSaver) {
        mutableStateOf(initialSelectedPhotos.take(POST_MAX_IMAGES))
    }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf(initialDraft) }
    var category by rememberSaveable { mutableStateOf("") }
    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val uiContext = LocalContext.current
    val context = uiContext.applicationContext
    var menyimpan by remember { mutableStateOf(false) }
    var uploadProgressText by remember { mutableStateOf<String?>(null) }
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

    fun appendSelectedPhotos(incoming: List<Uri>) {
        if (incoming.isEmpty()) return
        val merged = mergeSelectedPostPhotos(
            existing = selectedPhotos,
            incoming = incoming,
            maxImages = POST_MAX_IMAGES,
        )
        selectedPhotos = merged.items
        if (merged.droppedCount > 0) {
            val trimmedMsg = AppStringsProvider.get(uiContext).feed.formatPhotosTrimmedToLimit(POST_MAX_IMAGES)
            notice = trimmedMsg
            if (!isPreview) {
                Toast.makeText(uiContext, trimmedMsg, Toast.LENGTH_SHORT).show()
            }
        } else {
            notice = null
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(POST_MAX_IMAGES),
    ) { uris ->
        appendSelectedPhotos(uris)
    }
    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) appendSelectedPhotos(listOf(uri))
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val capturedUri = pendingCameraUriString?.let { raw ->
            runCatching { Uri.parse(raw) }.getOrNull()
        }
        pendingCameraUriString = null
        if (success && capturedUri != null) {
            appendSelectedPhotos(listOf(capturedUri))
        }
    }

    val openPhotoSourceSheet: () -> Unit = {
        if (selectedPhotos.size >= POST_MAX_IMAGES) {
            val maxMsg = AppStringsProvider.get(uiContext).feed.formatMaxPhotosReached(POST_MAX_IMAGES)
            notice = maxMsg
            if (!isPreview) {
                Toast.makeText(uiContext, maxMsg, Toast.LENGTH_SHORT).show()
            }
        } else {
            showPhotoSheet = true
        }
    }

    val launchGalleryPicker: () -> Unit = {
        val remainingSlots = (POST_MAX_IMAGES - selectedPhotos.size).coerceAtLeast(0)
        when {
            remainingSlots <= 0 -> {
                val maxMsg = AppStringsProvider.get(uiContext).feed.formatMaxPhotosReached(POST_MAX_IMAGES)
                notice = maxMsg
                if (!isPreview) {
                    Toast.makeText(uiContext, maxMsg, Toast.LENGTH_SHORT).show()
                }
            }
            remainingSlots == 1 -> {
                singlePhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            }
            else -> {
                multiPhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            }
        }
    }

    val launchCameraCapture: () -> Unit = {
        if (selectedPhotos.size >= POST_MAX_IMAGES) {
            val maxMsg = AppStringsProvider.get(uiContext).feed.formatMaxPhotosReached(POST_MAX_IMAGES)
            notice = maxMsg
            if (!isPreview) {
                Toast.makeText(uiContext, maxMsg, Toast.LENGTH_SHORT).show()
            }
        } else {
            runCatching {
                val photoDir = File(context.cacheDir, "post_photos").apply { mkdirs() }
                val tempFile = File(photoDir, "post_cam_${System.currentTimeMillis()}.jpg")
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    tempFile,
                )
                pendingCameraUriString = contentUri.toString()
                cameraLauncher.launch(contentUri)
            }.onFailure {
                pendingCameraUriString = null
                val errorMsg = AppStringsProvider.get(uiContext).feed.createPostCameraOpenError
                notice = errorMsg
                if (!isPreview) {
                    Toast.makeText(uiContext, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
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
                        uploadProgressText = null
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
                            photoUri = null,
                            photoUris = selectedPhotos,
                            taggedFriends = safeTaggedFriends,
                            onUploadProgress = { current, total ->
                                uploadProgressText = if (total > 1) {
                                    AppStringsProvider.get(context).feed.formatUploadingPhotoProgress(current, total)
                                } else {
                                    null
                                }
                            },
                            onWaitingUpload = {
                                notice = AppStringsProvider.get(context).feed.createPostUploadWaitingNotice
                            },
                            onSuccess = {
                                draft = ""
                                category = ""
                                selectedPhotos = emptyList()
                                taggedFriends = emptyList()
                                uploadProgressText = null
                                menyimpan = false
                                showSuccessPopup = true
                            },
                            onError = { message ->
                                uploadProgressText = null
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
                    SelectedPhotosStripSection(
                        photoUris = selectedPhotos,
                        maxPhotos = POST_MAX_IMAGES,
                        onRemoveAt = { idx ->
                            selectedPhotos = removeSelectedPostPhotoAt(selectedPhotos, idx)
                        },
                        onAddClick = openPhotoSourceSheet,
                        enabled = !menyimpan,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PostActionCard(
                            label = feed.formatAddPhotoWithCount(selectedPhotos.size, POST_MAX_IMAGES),
                            photo = true,
                            enabled = !menyimpan,
                            modifier = Modifier.weight(1f),
                            onClick = openPhotoSourceSheet,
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
                    if (menyimpan && !uploadProgressText.isNullOrBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                color = HomeOrange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = uploadProgressText.orEmpty(),
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                            )
                        }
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
                containerColor = HomeNavy,
                contentColor = HomeText,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = feed.createPostPhotoSheetTitle,
                        color = HomeText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                    PhotoSourceOptionRow(
                        label = feed.createPostPhotoSheetGallery,
                        icon = Icons.Rounded.PhotoLibrary,
                        onClick = {
                            showPhotoSheet = false
                            launchGalleryPicker()
                        },
                    )
                    PhotoSourceOptionRow(
                        label = feed.createPostPhotoSheetCamera,
                        icon = Icons.Rounded.CameraAlt,
                        onClick = {
                            showPhotoSheet = false
                            launchCameraCapture()
                        },
                    )
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showPhotoSheet = false },
                    ) {
                        Text(common.cancel, color = HomeText.copy(alpha = 0.8f), fontFamily = Poppins)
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
private fun PhotoSourceOptionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = HomeBlue.copy(alpha = 0.65f),
        contentColor = HomeText,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HomeOrange,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                color = HomeText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            )
        }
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

@Preview(name = "Create Post Multi-Foto 3/5 (ID)", showBackground = true, widthDp = 393, heightDp = 920)
@Composable
private fun CreatePostMultiPhotoPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        CreatePostScreen(
            onBack = {},
            onPosted = {},
            initialDraft = "Selesai jogging santai 5K bareng komunitas pagi ini!",
            initialSelectedPhotos = listOf(
                Uri.parse("https://example.com/1.jpg"),
                Uri.parse("https://example.com/2.jpg"),
                Uri.parse("https://example.com/3.jpg"),
            ),
        )
    }
}

@Preview(name = "Create Post Multi-Photo 3/5 (EN)", showBackground = true, widthDp = 393, heightDp = 920)
@Composable
private fun CreatePostMultiPhotoEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        CreatePostScreen(
            onBack = {},
            onPosted = {},
            initialDraft = "Finished an easy 5K morning jog with the beginner crew!",
            initialSelectedPhotos = listOf(
                Uri.parse("https://example.com/1.jpg"),
                Uri.parse("https://example.com/2.jpg"),
                Uri.parse("https://example.com/3.jpg"),
            ),
        )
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
