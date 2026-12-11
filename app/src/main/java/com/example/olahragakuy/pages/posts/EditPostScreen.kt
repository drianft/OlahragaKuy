package com.example.olahragakuy.pages.posts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuySuccessPopupOverlay
import com.example.olahragakuy.ui.components.PostComposerAuthorCaptionBlock
import com.example.olahragakuy.ui.components.PostComposerBottomActionBar
import com.example.olahragakuy.ui.components.PostComposerPrimaryButton
import com.example.olahragakuy.ui.components.PostComposerTaggedFriendsStrip
import com.example.olahragakuy.ui.components.PostComposerTopicsStrip
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

const val MAX_POST_CAPTION_LENGTH = POST_CAPTION_MAX_LENGTH

private val EditPostSuccessIllustration = R.drawable.amico_home

/** Data postingan yang sedang diedit pada halaman [EditPostScreen]. */
data class EditPostTarget(
    val postId: String,
    val authorId: String = "",
    val authorName: String,
    val caption: String,
    val imageUrl: String? = null,
    val category: String = "",
    val taggedFriends: List<FollowingFriend> = emptyList(),
    val taggedNames: List<String> = taggedFriends.map { it.displayName },
    val imageUrls: List<String> = emptyList(),
    val authorUsername: String = "",
    val authorPhotoUrl: String? = null,
) {
    val effectiveImageUrls: List<String>
        get() = resolvePostImageUrls(imageUrl = imageUrl, imageUrls = imageUrls)
}

/** Bridge ringan untuk mengirim target postingan ke rute navigasi `edit_post`. */
object EditPostBridge {
    @Volatile
    private var pendingTarget: EditPostTarget? = null

    fun setPendingTarget(target: EditPostTarget?) {
        pendingTarget = target
    }

    fun peekTarget(): EditPostTarget? = pendingTarget

    fun clear() {
        pendingTarget = null
    }
}

/** Memeriksa apakah caption hasil edit valid sesuai batas maksimal caption (`0..500` bila bergambar, `1..500` bila teks saja). */
fun isValidEditedCaption(
    caption: String,
    hasPhoto: Boolean = false,
): Boolean {
    val trimmedLength = caption.trim().length
    return if (hasPhoto) {
        trimmedLength <= MAX_POST_CAPTION_LENGTH
    } else {
        isValidPostCaption(caption, maxLength = MAX_POST_CAPTION_LENGTH)
    }
}

/** Memvalidasi caption edit dan mengembalikan pesan error terlokalisasi bila kosong (khusus post teks) atau melebihi batas. */
fun validateEditedPostCaption(
    caption: String,
    language: AppLanguage = AppLanguage.ID,
    hasPhoto: Boolean = false,
): String? {
    val trimmedLength = caption.trim().length
    val feed = AppStringsProvider.get(language).feed
    return when {
        trimmedLength == 0 && !hasPhoto -> feed.editPostCaptionEmptyError
        trimmedLength > MAX_POST_CAPTION_LENGTH ->
            feed.formatPostCaptionTooLong(MAX_POST_CAPTION_LENGTH)
        else -> null
    }
}

/** Memeriksa apakah caption berubah dibandingkan caption awal setelah trim. */
fun hasCaptionChanged(originalCaption: String, editedCaption: String): Boolean =
    editedCaption.trim() != originalCaption.trim()

/** Memeriksa apakah daftar teman yang ditandai berubah dibandingkan kondisi awal. */
fun hasTaggedFriendsChanged(
    original: List<FollowingFriend>,
    edited: List<FollowingFriend>,
): Boolean = original.map { it.uid }.toSet() != edited.map { it.uid }.toSet()

/** Mengembalikan teman yang baru ditandai pada sesi edit ini (untuk dikirimkan notifikasi tag). */
fun newlyAddedTaggedFriends(
    original: List<FollowingFriend>,
    edited: List<FollowingFriend>,
): List<FollowingFriend> {
    val existingIds = original.map { it.uid }.toSet()
    return edited.distinctBy { it.uid }.filter { it.uid.isNotBlank() && it.uid !in existingIds }
}

/** Menentukan apakah tombol Simpan pada halaman edit dapat ditekan. */
fun canSaveEditedPost(
    originalCaption: String,
    editedCaption: String,
    originalTaggedFriends: List<FollowingFriend> = emptyList(),
    editedTaggedFriends: List<FollowingFriend> = originalTaggedFriends,
    isSaving: Boolean,
    hasPhoto: Boolean = false,
): Boolean = !isSaving &&
    isValidEditedCaption(editedCaption, hasPhoto = hasPhoto) &&
    (
        hasCaptionChanged(originalCaption, editedCaption) ||
            hasTaggedFriendsChanged(originalTaggedFriends, editedTaggedFriends)
        )

/** Kompatibilitas pemeriksaan simpan khusus perubahan caption. */
fun canSaveEditedCaption(
    originalCaption: String,
    editedCaption: String,
    isSaving: Boolean,
): Boolean = canSaveEditedPost(
    originalCaption = originalCaption,
    editedCaption = editedCaption,
    isSaving = isSaving,
)

/**
 * Membentuk payload update Firestore untuk edit postingan.
 * Field `taggedFriendIds` dan `taggedFriends` hanya disertakan bila daftar teman berubah,
 * sedangkan `updatedAt` ditambahkan saat dikirim ke Firestore.
 */
fun buildEditPostUpdatePayload(
    caption: String,
    category: String,
    authorName: String,
    taggedFriends: List<FollowingFriend> = emptyList(),
    includeTaggedFriends: Boolean = false,
    fallbackTaggedNames: List<String> = emptyList(),
    hasPhoto: Boolean = false,
): Map<String, Any>? {
    val trimmed = caption.trim()
    if (!isValidEditedCaption(trimmed, hasPhoto = hasPhoto)) return null
    val normalizedFriends = taggedFriends.distinctBy { it.uid }.take(50)
    val friendsForKeywords = if (normalizedFriends.isNotEmpty() || includeTaggedFriends) {
        normalizedFriends
    } else {
        fallbackTaggedNames.map { FollowingFriend(uid = "", displayName = it) }
    }
    val keywords = buildSearchKeywords(
        caption = trimmed,
        category = category,
        authorName = authorName,
        taggedFriends = friendsForKeywords,
        hasPhoto = hasPhoto,
    ).take(100)
    val payload = linkedMapOf<String, Any>(
        "caption" to trimmed,
        "searchKeywords" to keywords,
    )
    if (includeTaggedFriends) {
        payload["taggedFriendIds"] = normalizedFriends.map { it.uid }
        payload["taggedFriends"] = normalizedFriends.map {
            mapOf("uid" to it.uid, "displayName" to it.displayName)
        }
    }
    return payload
}

/** Menyimpan perubahan caption dan tag teman pada `posts/{postId}` serta mengirim notifikasi ke teman baru. */
fun submitEditedPost(
    db: FirebaseFirestore,
    auth: FirebaseAuth,
    target: EditPostTarget,
    newCaption: String,
    editedTaggedFriends: List<FollowingFriend>,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguage.ID,
) {
    val feed = AppStringsProvider.get(language).feed
    val cleanId = target.postId.trim()
    if (cleanId.isEmpty()) {
        onError(feed.editPostInvalidIdError)
        return
    }
    val trimmedCaption = newCaption.trim()
    val hasPhoto = target.effectiveImageUrls.isNotEmpty()
    val tagsChanged = hasTaggedFriendsChanged(target.taggedFriends, editedTaggedFriends)
    val basePayload = buildEditPostUpdatePayload(
        caption = trimmedCaption,
        category = target.category,
        authorName = target.authorName,
        taggedFriends = editedTaggedFriends,
        includeTaggedFriends = tagsChanged,
        fallbackTaggedNames = target.taggedNames,
        hasPhoto = hasPhoto,
    )
    if (basePayload == null) {
        val errorMessage = if (trimmedCaption.length > MAX_POST_CAPTION_LENGTH) {
            feed.formatPostCaptionTooLong(MAX_POST_CAPTION_LENGTH)
        } else {
            feed.editPostCaptionLengthError(MAX_POST_CAPTION_LENGTH)
        }
        onError(errorMessage)
        return
    }
    val postRef = db.collection("posts").document(cleanId)
    val payload = basePayload + ("updatedAt" to FieldValue.serverTimestamp())

    fun notifyNewTagsAndFinish() {
        val actorId = target.authorId.ifBlank { auth.currentUser?.uid.orEmpty() }
        if (actorId.isNotBlank() && tagsChanged) {
            newlyAddedTaggedFriends(target.taggedFriends, editedTaggedFriends).forEach { friend ->
                if (shouldSendOrShowSocialNotification(NotificationType.TAG, actorId, friend.uid)) {
                    sendPostNotification(
                        db = db,
                        recipientUid = friend.uid,
                        actorId = actorId,
                        actorName = target.authorName,
                        postId = cleanId,
                        type = NotificationType.TAG,
                        deterministicId = "tag_${cleanId}_${friend.uid}",
                    )
                }
            }
        }
        onSuccess()
    }

    postRef.update(payload)
        .addOnSuccessListener { notifyNewTagsAndFinish() }
        .addOnFailureListener { err ->
            val isPermissionDenied = err.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            if (isPermissionDenied && !tagsChanged) {
                // Fallback jika Firestore Rules di server hanya mengizinkan field caption.
                postRef.update(mapOf("caption" to trimmedCaption))
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(feed.editPostRulesDeniedError)
                    }
            } else {
                onError(
                    if (isPermissionDenied) {
                        feed.editPostTagsRulesDeniedError
                    } else {
                        err.localizedMessage ?: feed.editPostUpdateFailed
                    },
                )
            }
        }
}

@Composable
fun EditPostScreen(
    target: EditPostTarget?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    if (target == null) {
        LaunchedEffect(Unit) { onBack() }
        Box(Modifier.fillMaxSize().background(HomeNavy))
        return
    }

    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val feed = LocalAppStrings.current.feed
    val auth = remember(isPreview) { if (isPreview) null else FirebaseAuth.getInstance() }
    val db = remember(isPreview) { if (isPreview) null else FirebaseFirestore.getInstance() }
    var draft by rememberSaveable(target.postId) { mutableStateOf(target.caption) }
    var taggedFriends by rememberSaveable(target.postId, stateSaver = TaggedFriendsSaver) {
        mutableStateOf(target.taggedFriends)
    }
    var showTagFriends by rememberSaveable(target.postId) { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var notice by rememberSaveable(target.postId) { mutableStateOf<String?>(null) }
    var showSuccessPopup by rememberSaveable(target.postId) { mutableStateOf(false) }

    val authorUid = target.authorId.trim().ifEmpty { auth?.currentUser?.uid.orEmpty() }
    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    LaunchedEffect(isPreview, authorUid) {
        if (!isPreview && authorUid.isNotBlank() && db != null) {
            LiveUserProfileCache.ensureLoaded(uids = listOf(authorUid), db = db)
        }
    }

    val liveProfile = liveProfiles[authorUid]
    val effectiveAuthorDisplayName = liveProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: target.authorName.trim().ifBlank { feed.createPostDefaultFriendName }
    val effectiveAuthorUsername = liveProfile?.username?.takeIf { it.isNotBlank() }
        ?: target.authorUsername.trim().takeIf { it.isNotBlank() }
        ?: resolveSafeUsernameFallback(
            rawUsername = null,
            rawDisplayName = effectiveAuthorDisplayName,
            rawEmail = auth?.currentUser?.email,
        )
    val effectiveAuthorPhotoUrl = liveProfile?.photoUrl?.takeIf { it.isNotBlank() }
        ?: target.authorPhotoUrl?.trim()?.takeIf { it.isNotBlank() }
        ?: auth?.currentUser?.photoUrl?.toString()?.takeIf {
            authorUid.isNotBlank() && authorUid == auth.currentUser?.uid
        }

    BackHandler(enabled = isSaving) { }

    Box(Modifier.fillMaxSize()) {
        EditPostContent(
            target = target,
            draft = draft,
            taggedFriends = taggedFriends,
            isSaving = isSaving,
            notice = notice,
            showSuccessPopup = showSuccessPopup,
            authorDisplayName = effectiveAuthorDisplayName,
            authorUsername = effectiveAuthorUsername,
            authorPhotoUrl = effectiveAuthorPhotoUrl,
            onDraftChange = { next ->
                draft = clampPostCaptionInput(
                    previous = draft,
                    next = next,
                    maxLength = MAX_POST_CAPTION_LENGTH,
                )
                if (notice != null) notice = null
            },
            onOpenTagFriends = { showTagFriends = true },
            onRemoveTaggedFriend = { friend ->
                taggedFriends = toggleTaggedFriend(taggedFriends, friend)
                if (notice != null) notice = null
            },
            onBack = onBack,
            onSaveClick = {
                if (isPreview || db == null || auth == null) return@EditPostContent
                isSaving = true
                notice = null
                submitEditedPost(
                    db = db,
                    auth = auth,
                    target = target,
                    newCaption = draft,
                    editedTaggedFriends = taggedFriends,
                    onSuccess = {
                        isSaving = false
                        showSuccessPopup = true
                    },
                    onError = { message ->
                        isSaving = false
                        notice = message
                    },
                    language = AppLanguageHolder.resolve(context),
                )
            },
            onContinueAfterSuccess = {
                showSuccessPopup = false
                onSaved()
            },
        )

        if (showTagFriends) {
            TagFriendsScreen(
                selected = taggedFriends,
                onSelectedChange = {
                    taggedFriends = it
                    if (notice != null) notice = null
                },
                onBack = { showTagFriends = false },
            )
        }
    }
}

@Composable
internal fun EditPostContent(
    target: EditPostTarget,
    draft: String,
    taggedFriends: List<FollowingFriend>,
    isSaving: Boolean,
    notice: String?,
    showSuccessPopup: Boolean,
    onDraftChange: (String) -> Unit,
    onOpenTagFriends: () -> Unit,
    onRemoveTaggedFriend: (FollowingFriend) -> Unit,
    onBack: () -> Unit,
    onSaveClick: () -> Unit,
    onContinueAfterSuccess: () -> Unit,
    authorDisplayName: String = target.authorName,
    authorUsername: String = target.authorUsername.ifBlank {
        resolveSafeUsernameFallback(rawUsername = null, rawDisplayName = target.authorName)
    },
    authorPhotoUrl: String? = target.authorPhotoUrl,
) {
    val isPreview = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    val rawLength = draft.length
    val trimmedLength = draft.trim().length
    val isTooLong = trimmedLength > MAX_POST_CAPTION_LENGTH
    val effectiveImageUrls = remember(target.imageUrl, target.imageUrls) {
        target.effectiveImageUrls
    }
    val hasPhoto = effectiveImageUrls.isNotEmpty()
    val canSave = canSaveEditedPost(
        originalCaption = target.caption,
        editedCaption = draft,
        originalTaggedFriends = target.taggedFriends,
        editedTaggedFriends = taggedFriends,
        isSaving = isSaving,
        hasPhoto = hasPhoto,
    )
    val rawCategoryTags = remember(target.category) {
        target.category.split(",", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }
    val validationError = when {
        trimmedLength == 0 && !hasPhoto -> feed.editPostCaptionEmptyError
        isTooLong -> feed.formatPostCaptionTooLong(MAX_POST_CAPTION_LENGTH)
        else -> null
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = HomeNavy,
            contentColor = HomeText,
            topBar = {
                EditPostTopBar(
                    isSaving = isSaving,
                    canSave = canSave,
                    onBack = onBack,
                    onSaveClick = onSaveClick,
                )
            },
            bottomBar = {
                PostComposerBottomActionBar(
                    captionLength = rawLength,
                    maxCaptionLength = MAX_POST_CAPTION_LENGTH,
                    enabled = !isSaving,
                    showPhotoAction = false,
                    taggedCount = taggedFriends.size,
                    onTagFriendsClick = onOpenTagFriends,
                    showTopicAction = false,
                    modifier = if (isPreview) {
                        Modifier
                    } else {
                        Modifier
                            .navigationBarsPadding()
                            .imePadding()
                    },
                )
            },
        ) { insets ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(insets)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                notice?.let { message ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF4A1C24),
                        contentColor = Color(0xFFFFD6D6),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                PostComposerAuthorCaptionBlock(
                    authorDisplayName = authorDisplayName,
                    authorUsername = authorUsername,
                    authorPhotoUrl = authorPhotoUrl,
                    caption = draft,
                    onCaptionChange = onDraftChange,
                    placeholder = feed.createPostCaptionPlaceholder,
                    enabled = !isSaving,
                )

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError,
                        color = Color(0xFFFF6B6B),
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                    )
                }

                if (effectiveImageUrls.isNotEmpty()) {
                    LockedPostPhotoSection(imageUrls = effectiveImageUrls)
                }

                if (taggedFriends.isNotEmpty()) {
                    PostComposerTaggedFriendsStrip(
                        friends = taggedFriends,
                        enabled = !isSaving,
                        onRemove = onRemoveTaggedFriend,
                        onChipClick = onOpenTagFriends,
                    )
                }

                if (rawCategoryTags.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(0.82f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = feed.editPostReadOnlyTopicsTitle,
                            color = Color(0xFFA3B4C8),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                        PostComposerTopicsStrip(
                            topics = rawCategoryTags,
                            enabled = false,
                            onRemoveTopic = null,
                        )
                    }
                }
            }
        }

        KuySuccessPopupOverlay(
            visible = showSuccessPopup,
            illustrationRes = EditPostSuccessIllustration,
            subtitle = feed.editPostSuccessSubtitle,
            onContinue = onContinueAfterSuccess,
        )
    }
}

@Composable
private fun EditPostTopBar(
    isSaving: Boolean,
    canSave: Boolean,
    onBack: () -> Unit,
    onSaveClick: () -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    KuySubScreenTopBar(
        title = feed.editPostTitle,
        onBackClick = onBack,
        backEnabled = !isSaving,
        containerColor = HomeNavy,
        showDivider = true,
        applyStatusBarsPadding = !isPreview,
        actions = {
            PostComposerPrimaryButton(
                label = if (isSaving) feed.editPostSavingButton else feed.editPostSaveButton,
                enabled = canSave,
                isLoading = isSaving,
                onClick = onSaveClick,
            )
        },
    )
}

private val LockedMultiPhotoPreviewGradients = listOf(
    Color(0xFF193759) to Color(0xFF0E233A),
    Color(0xFF1D415A) to Color(0xFF10273B),
    Color(0xFF243B5C) to Color(0xFF122338),
    Color(0xFF1A3E4E) to Color(0xFF0D2532),
    Color(0xFF283A56) to Color(0xFF142133),
)

@Composable
private fun LockedPostPhotoSection(
    imageUrls: List<String>,
    modifier: Modifier = Modifier,
) {
    if (imageUrls.isEmpty()) return
    val isInspection = LocalInspectionMode.current
    val feed = LocalAppStrings.current.feed
    val lockedBorderColor = HomeBlue.copy(alpha = 0.72f)
    val lockedLabelColor = Color(0xFFA3B4C8)

    if (imageUrls.size == 1) {
        val singleImageUrl = imageUrls.first()
        val frameShape = RoundedCornerShape(16.dp)
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = feed.editPostPhotoSectionTitle,
                color = lockedLabelColor,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(frameShape)
                    .background(HomeBlue.copy(alpha = 0.45f))
                    .border(1.dp, lockedBorderColor, frameShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isInspection) {
                    Text(
                        text = feed.editPostPhotoLockedPreview,
                        color = HomeText.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = singleImageUrl,
                        contentDescription = feed.editPostPhotoLockedDesc,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    color = HomeOrange,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        },
                        error = {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = feed.editPostPhotoLoadFailed,
                                    color = HomeText.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        },
                    )
                }
            }
        }
        return
    }

    val total = imageUrls.size
    val tileShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = feed.formatLockedPhotosCount(total),
            color = lockedLabelColor,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(
                items = imageUrls,
                key = { index, url -> "locked_${index}_$url" },
            ) { index, url ->
                val photoDesc = feed.formatPhotoPosition(index + 1, total)
                val (startColor, endColor) = LockedMultiPhotoPreviewGradients[
                    index % LockedMultiPhotoPreviewGradients.size
                ]
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(tileShape)
                        .background(HomeBlue.copy(alpha = 0.45f))
                        .border(1.dp, lockedBorderColor, tileShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isInspection) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(startColor, endColor),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = photoDesc,
                                tint = HomeText.copy(alpha = 0.55f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    } else {
                        SubcomposeAsyncImage(
                            model = url,
                            contentDescription = photoDesc,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        color = HomeOrange,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            },
                            error = {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = feed.editPostPhotoLoadFailed,
                                        tint = HomeText.copy(alpha = 0.55f),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            },
                        )
                    }

                    // Badge nomor urut 1..N (read-only tanpa tombol hapus)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = Color.White,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Edit Postingan Multi-Foto (ID)", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun EditPostScreenIdPreview() {
    val initialFriends = listOf(FollowingFriend("u1", "Raka Pratama"))
    OlahragaKuyTheme(language = AppLanguage.ID) {
        EditPostContent(
            target = EditPostTarget(
                postId = "post-multi-id",
                authorId = "me",
                authorName = "Bibi Olahraga",
                authorUsername = "bibiolahraga",
                caption = "Lari pagi 5 km santai bareng teman komunitas!",
                imageUrl = "https://example.com/multi-1.jpg",
                imageUrls = listOf(
                    "https://example.com/multi-1.jpg",
                    "https://example.com/multi-2.jpg",
                    "https://example.com/multi-3.jpg",
                ),
                category = "Olahraga Pagi, Kardio",
                taggedFriends = initialFriends,
            ),
            draft = "Lari pagi 5 km santai bareng teman komunitas! Tetap konsisten.",
            taggedFriends = initialFriends + FollowingFriend("u2", "Dina Kartika"),
            isSaving = false,
            notice = null,
            showSuccessPopup = false,
            onDraftChange = {},
            onOpenTagFriends = {},
            onRemoveTaggedFriend = {},
            onBack = {},
            onSaveClick = {},
            onContinueAfterSuccess = {},
        )
    }
}

@Preview(name = "Edit Multi-Photo Post (EN)", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun EditPostScreenEnPreview() {
    val initialFriends = listOf(FollowingFriend("u1", "Raka Pratama"))
    OlahragaKuyTheme(language = AppLanguage.EN) {
        EditPostContent(
            target = EditPostTarget(
                postId = "post-multi-en",
                authorId = "me",
                authorName = "Bibi Olahraga",
                authorUsername = "bibiolahraga",
                caption = "Easy 5K morning jog with community friends!",
                imageUrl = "https://example.com/multi-1.jpg",
                imageUrls = listOf(
                    "https://example.com/multi-1.jpg",
                    "https://example.com/multi-2.jpg",
                    "https://example.com/multi-3.jpg",
                ),
                category = "Olahraga Pagi, Kardio",
                taggedFriends = initialFriends,
            ),
            draft = "Easy 5K morning jog with community friends! Staying steady.",
            taggedFriends = initialFriends + FollowingFriend("u2", "Dina Kartika"),
            isSaving = false,
            notice = null,
            showSuccessPopup = false,
            onDraftChange = {},
            onOpenTagFriends = {},
            onRemoveTaggedFriend = {},
            onBack = {},
            onSaveClick = {},
            onContinueAfterSuccess = {},
        )
    }
}

@Preview(name = "Edit Postingan Teks Saja (ID)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun EditPostTextOnlyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        EditPostContent(
            target = EditPostTarget(
                postId = "post-2",
                authorId = "me",
                authorName = "Bibi Olahraga",
                authorUsername = "bibiolahraga",
                caption = "Stretching 10 menit sebelum tidur.",
                imageUrl = null,
            ),
            draft = "Stretching 10 menit sebelum tidur.",
            taggedFriends = emptyList(),
            isSaving = false,
            notice = null,
            showSuccessPopup = false,
            onDraftChange = {},
            onOpenTagFriends = {},
            onRemoveTaggedFriend = {},
            onBack = {},
            onSaveClick = {},
            onContinueAfterSuccess = {},
        )
    }
}
