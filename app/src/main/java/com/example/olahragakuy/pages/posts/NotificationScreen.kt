package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedDialog
import com.example.olahragakuy.pages.profile.admin.ReportSubmittedFeedback
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.deleteUserPostFromFirestore
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.HomePostCard
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.ReportPostDialog
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.i18n.notification
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyBlue
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

private const val MINUTE_MS = 60L * 1000
private const val HOUR_MS = 60L * MINUTE_MS
private const val DAY_MS = 24L * HOUR_MS
private const val PREVIEW_NOW_MS = 1_760_000_000_000L

private val NotifMutedText = Color(0xFF8FA6C0)
private val NotifHairlineDivider = Color.White.copy(alpha = 0.08f)
private val NotifLikeBadgeBg = Color(0xFFE0245E)
private val NotifWarningBadgeBg = Color(0xFFEF4444)
private val NotifReportBadgeBg = Color(0xFFF59E0B)
private val NotifThumbSurface = Color(0xFF16324F)

private data class NotificationPostPreview(
    val imageUrl: String?,
    val caption: String,
)

/**
 * Menyaring daftar notifikasi yang tampil untuk [currentUid]:
 * - Notifikasi sosial (`LIKE`, `COMMENT`, `TAG`) yang dipicu oleh [currentUid] sendiri diblokir.
 * - Notifikasi sistem/admin (`WARNING`, `REPORT_SENT`) tetap diloloskan.
 */
fun filterVisibleNotificationsForUser(
    notifications: List<NotificationUiModel>,
    currentUid: String,
): List<NotificationUiModel> {
    val cleanUid = currentUid.trim()
    if (cleanUid.isEmpty()) return notifications
    return notifications.filter { item ->
        shouldSendOrShowSocialNotification(
            type = item.type,
            actorId = item.actorId,
            recipientUid = cleanUid,
        )
    }
}

private val PreviewNotifications = listOf(
    NotificationUiModel(
        id = "n1",
        actorId = "u1",
        actorName = "Monster Basket",
        type = NotificationType.LIKE,
        postId = "post-text",
        createdAtMillis = PREVIEW_NOW_MS - 9 * MINUTE_MS,
    ),
    NotificationUiModel(
        id = "n2",
        actorId = "u3",
        actorName = "KenanganTerindah",
        type = NotificationType.TAG,
        postId = "post-tagged",
        createdAtMillis = PREVIEW_NOW_MS - 2 * HOUR_MS,
    ),
    NotificationUiModel(
        id = "n3",
        actorId = "u2",
        actorName = "Siti Rahma",
        type = NotificationType.COMMENT,
        postId = "post-liked",
        createdAtMillis = PREVIEW_NOW_MS - 3 * DAY_MS,
    ),
    NotificationUiModel(
        id = "n4",
        actorId = "admin-1",
        actorName = "Admin OlahragaKuy",
        type = NotificationType.WARNING,
        postId = "post-text",
        createdAtMillis = PREVIEW_NOW_MS - 4 * DAY_MS,
        title = "Peringatan Komunitas",
        description = "Mohon jaga bahasa agar komunitas tetap suportif untuk semua pemula.",
    ),
    NotificationUiModel(
        id = "n5",
        actorId = "u2",
        actorName = "BibiOlahraga",
        type = NotificationType.LIKE,
        postId = "post-liked",
        createdAtMillis = PREVIEW_NOW_MS - 12 * DAY_MS,
    ),
)

private val PreviewNotificationPosts = mapOf(
    "post-text" to PostUiModel(
        id = "post-text",
        authorId = "u-me",
        authorName = "Budi Siregar",
        time = "1 jam lalu",
        caption = "Baru selesai jalan santai 20 menit sore ini, badan langsung terasa lebih segar!",
        likesCount = 19L,
        commentsCount = 3L,
        sharesCount = 1L,
    ),
    "post-tagged" to PostUiModel(
        id = "post-tagged",
        authorId = "u3",
        authorName = "KenanganTerindah",
        time = "3 jam lalu",
        caption = "Jogging santuy lagi guys with my bestie di taman kota pagi ini",
        imageUrl = "https://example.com/preview-jogging-1.jpg",
        imageUrls = listOf(
            "https://example.com/preview-jogging-1.jpg",
            "https://example.com/preview-jogging-2.jpg",
            "https://example.com/preview-jogging-3.jpg",
        ),
        likesCount = 57L,
        commentsCount = 4L,
        sharesCount = 8L,
    ),
    "post-liked" to PostUiModel(
        id = "post-liked",
        authorId = "u2",
        authorName = "BibiOlahraga",
        time = "2 jam lalu",
        caption = "Always on Process, pelan-pelan yang penting konsisten setiap pekan",
        imageUrl = "https://example.com/preview-workout.jpg",
        likesCount = 57L,
        likedByNames = listOf("Siti Rahma", "Monster Basket"),
        commentsCount = 4L,
        sharesCount = 8L,
    ),
)

private val NotificationAvatarColors = listOf(
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF5B7CFA),
    Color(0xFF7FA7E8),
)

/**
 * Halaman Notifikasi (`Notifikasi`, `Postinganditandai`, & `Postingandisukai`):
 * - Menampilkan daftar aktivitas (suka, komentar, dan tandai teman) yang dikelompokkan
 *   menjadi "7 hari terakhir" dan "30 hari terakhir".
 * - Mengetuk salah satu notifikasi akan menampilkan detail postingan terkait.
 */
@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedPostId: String? = null,
    onEditPost: (EditPostTarget) -> Unit = {},
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onTabSelected: (HomeNavTab) -> Unit = {},
    unreadChatCount: Int = 0,
) {
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    var remoteNotifications by remember {
        mutableStateOf(if (isPreview) PreviewNotifications else emptyList())
    }
    var derivedNotifications by remember {
        mutableStateOf<List<NotificationUiModel>>(emptyList())
    }
    var postPreviewById by remember {
        mutableStateOf<Map<String, NotificationPostPreview>>(
            if (isPreview) {
                PreviewNotificationPosts.mapValues { (_, post) ->
                    NotificationPostPreview(
                        imageUrl = post.primaryImageUrl,
                        caption = post.caption,
                    )
                }
            } else {
                emptyMap()
            },
        )
    }
    var selectedPostId by rememberSaveable { mutableStateOf(initialSelectedPostId) }
    var selectedPost by remember(selectedPostId, isPreview) {
        mutableStateOf(if (isPreview) PreviewNotificationPosts[selectedPostId] else null)
    }
    var isImageViewerOpen by remember(selectedPostId) { mutableStateOf(false) }
    var activeImageViewerInitialPage by remember(selectedPostId) { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(!isPreview) }
    var detailLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedWarning by remember { mutableStateOf<NotificationUiModel?>(null) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var postPendingDelete by remember { mutableStateOf<PostUiModel?>(null) }
    var postPendingReport by remember { mutableStateOf<PostUiModel?>(null) }
    var reportSubmitting by remember { mutableStateOf(false) }
    var reportError by remember { mutableStateOf<String?>(null) }
    var reportFeedback by remember { mutableStateOf<ReportSubmittedFeedback?>(null) }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val notifStrings = strings.notification
    val feedStrings = strings.feed
    val commonStrings = strings.common
    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val userDisplayName = remember(currentUser, strings) {
        currentUser.resolveDisplayName(strings.commonDefaultUserName)
    }
    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    val selfLiveProfile = currentUser?.uid?.let { liveProfiles[it] }
    val selfNameCandidates = remember(
        userDisplayName,
        currentUser?.displayName,
        currentUser?.email,
        selfLiveProfile?.displayName,
        selfLiveProfile?.username,
    ) {
        listOfNotNull(
            userDisplayName,
            currentUser?.displayName,
            currentUser?.email?.substringBefore("@"),
            selfLiveProfile?.displayName,
            selfLiveProfile?.username,
        )
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    if (!isPreview) {
        DisposableEffect(currentUser?.uid) {
            RealtimeBadgeStore.setNotificationScreenOpen(
                isOpen = true,
                userId = currentUser?.uid,
                context = context,
            )
            onDispose {
                RealtimeBadgeStore.setNotificationScreenOpen(
                    isOpen = false,
                    userId = currentUser?.uid,
                    context = context,
                )
            }
        }
    }

    DisposableEffect(isPreview, currentUser?.uid, retry) {
        var notifListener: ListenerRegistration? = null
        var postsListener: ListenerRegistration? = null
        val commentListeners = mutableListOf<ListenerRegistration>()

        if (!isPreview) {
            val uid = currentUser?.uid
            val db = FirebaseFirestore.getInstance()
            loading = true
            loadError = null

            // 1. Dengarkan koleksi posts & comments (selalu diizinkan oleh aturan Firestore yang ada)
            try {
                postsListener = db.collection("posts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(30)
                    .addRefreshableSnapshotListener(refreshRegistry) { postSnap, postErr ->
                        loading = false
                        if (postErr != null && remoteNotifications.isEmpty()) {
                            val isDenied = postErr.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
                            if (!isDenied) {
                                loadError = postErr.localizedMessage
                                    ?: AppStringsProvider.get(context).notification.loadErrorGeneric
                            }
                            return@addRefreshableSnapshotListener
                        }
                        val docs = postSnap?.documents.orEmpty()
                        val fromPosts = mutableListOf<NotificationUiModel>()
                        val previews = LinkedHashMap<String, NotificationPostPreview>()

                        commentListeners.forEach { it.remove() }
                        commentListeners.clear()

                        docs.forEach { doc ->
                            val data = doc.data.orEmpty()
                            val postModel = parsePostUiModel(doc.id, data).withLocalState()
                            previews[doc.id] = NotificationPostPreview(
                                imageUrl = postModel.primaryImageUrl,
                                caption = postModel.caption,
                            )
                            val postMillis = doc.getTimestamp("createdAt")?.toDate()?.time
                                ?: System.currentTimeMillis()
                            val cleanPostAuthorId = postModel.authorId.trim()
                            val isMyPost = (uid != null && cleanPostAuthorId.isNotEmpty() && cleanPostAuthorId == uid) ||
                                (cleanPostAuthorId.isEmpty() && selfNameCandidates.any {
                                    postModel.authorName.equals(it, ignoreCase = true)
                                })

                            // Notifikasi Suka dari field likedByIds / likedByNames pada postingan milik pengguna (blokir like sendiri)
                            if (isMyPost) {
                                val hasAlignedIds = postModel.likedByIds.size == postModel.likedByNames.size
                                postModel.likedByNames.forEachIndexed { idx, likerName ->
                                    val likerId = if (hasAlignedIds) postModel.likedByIds[idx].trim() else ""
                                    val isSelfById = uid != null && likerId.isNotEmpty() && likerId == uid
                                    val isSelfByName = likerId.isEmpty() && selfNameCandidates.any { selfName ->
                                        likerName.trim().equals(selfName, ignoreCase = true)
                                    }
                                    if (!isSelfById && !isSelfByName) {
                                        fromPosts.add(
                                            NotificationUiModel(
                                                id = "derived_like_${doc.id}_$idx",
                                                actorId = likerId,
                                                actorName = likerName,
                                                type = NotificationType.LIKE,
                                                postId = doc.id,
                                                createdAtMillis = postMillis,
                                            ),
                                        )
                                    }
                                }
                            }

                            // Notifikasi Tandai Teman HANYA bila pengguna ditandai oleh orang lain (bukan pemilik post sendiri)
                            val taggedIds = (data["taggedFriendIds"] as? List<*>)
                                .orEmpty()
                                .mapNotNull { (it as? String)?.trim()?.takeIf { id -> id.isNotEmpty() } }
                            val isTagged = uid != null && (
                                uid in taggedIds ||
                                    postModel.taggedFriends.any { it.uid.trim() == uid }
                                )
                            val isAuthoredByOther = uid != null && cleanPostAuthorId != uid
                            if (isTagged && isAuthoredByOther) {
                                fromPosts.add(
                                    NotificationUiModel(
                                        id = "derived_tag_${doc.id}",
                                        actorId = cleanPostAuthorId,
                                        actorName = postModel.authorDisplayName,
                                        type = NotificationType.TAG,
                                        postId = doc.id,
                                        createdAtMillis = postMillis,
                                    ),
                                )
                            }

                            // Notifikasi Komentar dari sub-koleksi comments pada postingan milik pengguna (blokir komentar sendiri)
                            if (isMyPost) {
                                val cReg = doc.reference.collection("comments")
                                    .orderBy("createdAt", Query.Direction.DESCENDING)
                                    .limit(10)
                                    .addRefreshableSnapshotListener(refreshRegistry) { cSnap, _ ->
                                        val commentNotifs = cSnap?.documents?.mapNotNull { cDoc ->
                                            val cAuthorId = cDoc.getString("authorId")?.trim().orEmpty()
                                            if (uid != null && cAuthorId == uid) {
                                                return@mapNotNull null
                                            }
                                            val cAuthor = cDoc.getString("authorDisplayName")?.trim()?.takeIf { it.isNotEmpty() }
                                                ?: cDoc.getString("authorName")?.trim()?.takeIf { it.isNotEmpty() }
                                                ?: AppStringsProvider.get(context).commonDefaultUserName
                                            val cMillis = cDoc.getTimestamp("createdAt")?.toDate()?.time
                                                ?: postMillis
                                            NotificationUiModel(
                                                id = "derived_comment_${doc.id}_${cDoc.id}",
                                                actorId = cAuthorId,
                                                actorName = cAuthor,
                                                type = NotificationType.COMMENT,
                                                postId = doc.id,
                                                createdAtMillis = cMillis,
                                            )
                                        }.orEmpty()
                                        derivedNotifications = (
                                            derivedNotifications.filterNot {
                                                it.id.startsWith("derived_comment_${doc.id}_")
                                            } + commentNotifs
                                        )
                                    }
                                commentListeners.add(cReg)
                            }
                        }

                        if (previews.isNotEmpty()) {
                            postPreviewById = postPreviewById + previews
                        }
                        val existingComments = derivedNotifications.filter {
                            it.id.startsWith("derived_comment_")
                        }
                        derivedNotifications = fromPosts + existingComments
                    }
            } catch (_: Exception) {
                loading = false
            }

            // 2. Dengarkan sub-koleksi users/{uid}/notifications bila sudah diizinkan di Firestore Rules
            if (uid != null) {
                try {
                    notifListener = db.collection("users")
                        .document(uid)
                        .collection("notifications")
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .limit(50)
                        .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                            loading = false
                            if (error == null) {
                                remoteNotifications = snapshot?.documents?.mapNotNull { doc ->
                                    parseNotificationUiModel(doc.id, doc.data.orEmpty())
                                }.orEmpty()
                                loadError = null
                            }
                            // Jika PERMISSION_DENIED pada sub-koleksi notifications, abaikan error
                            // dan gunakan derivedNotifications + LocalNotifications.
                        }
                } catch (_: Exception) {
                    loading = false
                }
            }
        }
        onDispose {
            notifListener?.remove()
            postsListener?.remove()
            commentListeners.forEach { it.remove() }
        }
    }

    DisposableEffect(isPreview, selectedPostId) {
        var postListener: ListenerRegistration? = null
        val postId = selectedPostId
        if (!isPreview && postId != null) {
            detailLoading = true
            try {
                postListener = FirebaseFirestore.getInstance()
                    .collection("posts")
                    .document(postId)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        detailLoading = false
                        val loadedPost = snapshot?.takeIf { it.exists() }?.toPostUiModel()
                        selectedPost = loadedPost
                        if (loadedPost != null) {
                            postPreviewById = postPreviewById + (
                                loadedPost.id to NotificationPostPreview(
                                    imageUrl = loadedPost.primaryImageUrl,
                                    caption = loadedPost.caption,
                                )
                            )
                        }
                    }
            } catch (_: Exception) {
                detailLoading = false
            }
        }
        onDispose { postListener?.remove() }
    }

    BackHandler(enabled = selectedPostId != null) {
        selectedPostId = null
    }

    val localSnapshot = LocalNotifications.filter { item ->
        item.type != NotificationType.REPORT_SENT ||
            currentUser?.uid == null ||
            item.actorId == currentUser.uid
    }
    val allNotifications = if (isPreview) {
        PreviewNotifications
    } else {
        val merged = (localSnapshot + remoteNotifications + derivedNotifications)
            .distinctBy { item ->
                when (item.type) {
                    NotificationType.WARNING,
                    NotificationType.REPORT_SENT,
                    -> "${item.type.code}:${item.id}"
                    else -> "${item.type.code}:${item.postId}:${item.actorName.lowercase()}"
                }
            }
        filterVisibleNotificationsForUser(
            notifications = merged,
            currentUid = currentUser?.uid.orEmpty(),
        )
    }

    val profileUidsToLoad = remember(allNotifications, selectedPost, currentUser?.uid) {
        buildList {
            currentUser?.uid?.takeIf { it.isNotBlank() }?.let(::add)
            allNotifications.forEach { item ->
                if (item.actorId.isNotBlank()) add(item.actorId)
            }
            selectedPost?.let { post ->
                if (post.authorId.isNotBlank()) add(post.authorId)
                post.taggedFriends.forEach { friend ->
                    if (friend.uid.isNotBlank()) add(friend.uid)
                }
            }
        }.distinct()
    }
    LaunchedEffect(isPreview, profileUidsToLoad) {
        if (!isPreview && profileUidsToLoad.isNotEmpty()) {
            LiveUserProfileCache.ensureLoaded(profileUidsToLoad)
        }
    }

    if (!isPreview) {
        val latestNotifMillis = allNotifications.maxOfOrNull { it.createdAtMillis } ?: 0L
        LaunchedEffect(currentUser?.uid, latestNotifMillis) {
            RealtimeBadgeStore.markNotificationsSeen(
                userId = currentUser?.uid,
                latestTimestampMillis = maxOf(System.currentTimeMillis(), latestNotifMillis),
                context = context,
            )
        }
    }

    val referenceNowMillis = if (isPreview) PREVIEW_NOW_MS else System.currentTimeMillis()
    val groupedNotifications = remember(allNotifications, isPreview, language) {
        groupNotificationsByPeriod(
            notifications = allNotifications,
            nowMillis = referenceNowMillis,
            language = language,
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            if (selectedPostId == null) {
                KuySubScreenTopBar(
                    title = notifStrings.title,
                    onBackClick = onBack,
                    showDivider = true,
                )
            } else {
                KuySubScreenTopBar(
                    title = notifStrings.postDetailTitle,
                    onBackClick = {
                        isImageViewerOpen = false
                        activeImageViewerInitialPage = 0
                        selectedPostId = null
                    },
                    showDivider = true,
                )
            }
        },
        bottomBar = {
            KuyBottomNavBar(
                selectedTab = null,
                onSelectTab = onTabSelected,
                unreadChatCount = unreadChatCount,
            )
        },
    ) { insets ->
        if (selectedPostId != null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(insets),
            ) {
                when {
                    detailLoading -> Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                    selectedPost == null -> Text(
                        notifStrings.postNotFoundOrDeleted,
                        modifier = Modifier.padding(20.dp),
                        color = HomeText,
                    )
                    else -> {
                        val post = hydratePostWithLiveProfiles(
                            post = selectedPost!!.withLocalState(),
                            profiles = liveProfiles,
                        )
                        val ownPost = isOwnPost(post, currentUser?.uid)
                        val alreadyReported = post.id in LocalReportedPostIds
                        HomePostCard(
                            post = post,
                            isLiked = currentUser?.uid != null && currentUser.uid in post.likedByIds,
                            isOwnPost = ownPost,
                            isReported = alreadyReported,
                            onLikeClick = {
                                togglePostLike(
                                    post = post,
                                    onAuthRequired = { notice = feedStrings.homeSignInToLike },
                                    onError = { notice = it },
                                )
                            },
                            onEditClick = {
                                onEditPost(
                                    EditPostTarget(
                                        postId = post.id,
                                        authorId = post.authorId,
                                        authorName = post.authorDisplayName,
                                        caption = post.caption,
                                        imageUrl = post.primaryImageUrl,
                                        category = post.category,
                                        taggedFriends = post.taggedFriends,
                                        taggedNames = post.taggedNames,
                                        imageUrls = post.effectiveImageUrls,
                                    ),
                                )
                            },
                            onCopyClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Caption", post.caption))
                                Toast.makeText(context, feedStrings.toastCaptionCopied, Toast.LENGTH_SHORT).show()
                            },
                            onShareClick = {
                                val primaryImageUrl = post.primaryImageUrl
                                val shareText = buildString {
                                    append("${post.authorDisplayName}: ${post.caption}")
                                    if (!primaryImageUrl.isNullOrBlank()) {
                                        append("\n$primaryImageUrl")
                                    }
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, feedStrings.sharePostChooserTitle),
                                )
                            },
                            onDeleteClick = {
                                postPendingDelete = post
                            },
                            onReportClick = {
                                when {
                                    currentUser == null -> {
                                        notice = feedStrings.reportErrorSignInRequired
                                    }
                                    alreadyReported -> {
                                        notice = feedStrings.reportErrorAlreadyReported
                                    }
                                    else -> {
                                        reportError = null
                                        postPendingReport = post
                                    }
                                }
                            },
                            onAction = { notice = it },
                            onCommentClick = { activeCommentPostId = post.id },
                            onAuthorClick = { onUserProfileClick(post.authorId, post.authorDisplayName) },
                            onTaggedFriendClick = onUserProfileClick,
                            onPostClick = null,
                            maxCaptionLines = Int.MAX_VALUE,
                            onImageClickAt = { pageIndex ->
                                activeImageViewerInitialPage = pageIndex.coerceAtLeast(0)
                                isImageViewerOpen = true
                            },
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HomeNavy)
                    .padding(insets),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                when {
                    loading -> item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = HomeOrange)
                        }
                    }
                    loadError != null -> item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = notifStrings.loadError(loadError.orEmpty()),
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                            TextButton(onClick = { retry++ }) {
                                Text(commonStrings.retry, color = HomeOrange, fontFamily = Poppins)
                            }
                        }
                    }
                    groupedNotifications.isEmpty() -> item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = NotifMutedText.copy(alpha = 0.7f),
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = notifStrings.emptyTitle,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            Text(
                                text = notifStrings.emptySubtitle,
                                color = NotifMutedText,
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp,
                            )
                        }
                    }
                    else -> {
                        groupedNotifications.forEach { (sectionTitle, sectionItems) ->
                            item(key = "header:$sectionTitle") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(HomeNavy),
                                ) {
                                    Text(
                                        text = sectionTitle,
                                        color = NotifMutedText,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(
                                            start = 16.dp,
                                            end = 16.dp,
                                            top = 14.dp,
                                            bottom = 6.dp,
                                        ),
                                    )
                                    HorizontalDivider(
                                        thickness = 0.6.dp,
                                        color = NotifHairlineDivider,
                                    )
                                }
                            }
                            itemsIndexed(
                                items = sectionItems,
                                key = { _, item -> "notif:${item.id}" },
                            ) { index, item ->
                                val isSystemNotice = item.type == NotificationType.WARNING ||
                                    item.type == NotificationType.REPORT_SENT
                                val liveActor = item.actorId.trim().takeIf { it.isNotEmpty() }
                                    ?.let { liveProfiles[it] }
                                val resolvedActorName = liveActor?.displayName
                                    ?.takeIf { it.isNotBlank() }
                                    ?: item.actorName
                                val resolvedActorPhotoUrl = liveActor?.photoUrl
                                    ?.takeIf { it.isNotBlank() }
                                val preview = postPreviewById[item.postId]
                                val compactTime = formatCompactPostTime(
                                    timestampMillis = item.createdAtMillis,
                                    nowMillis = referenceNowMillis,
                                    language = language,
                                )
                                NotificationRow(
                                    item = item,
                                    actorName = resolvedActorName,
                                    actorPhotoUrl = resolvedActorPhotoUrl,
                                    compactTime = compactTime,
                                    postCaptionSnippet = preview?.caption,
                                    postThumbnailUrl = if (isSystemNotice) null else preview?.imageUrl,
                                    avatarColor = when (item.type) {
                                        NotificationType.WARNING -> NotifWarningBadgeBg
                                        NotificationType.REPORT_SENT -> NotifReportBadgeBg
                                        else -> NotificationAvatarColors[
                                            index % NotificationAvatarColors.size
                                        ]
                                    },
                                    isPreviewMode = isPreview,
                                    onAvatarClick = {
                                        if (isSystemNotice) {
                                            selectedWarning = item
                                        } else {
                                            onUserProfileClick(item.actorId, resolvedActorName)
                                        }
                                    },
                                    onClick = {
                                        if (isSystemNotice) {
                                            selectedWarning = item
                                        } else if (item.postId.isNotBlank()) {
                                            selectedPostId = item.postId
                                        } else {
                                            onUserProfileClick(item.actorId, resolvedActorName)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedWarning?.let { infoNotif ->
        val defaultTitle = if (infoNotif.type == NotificationType.REPORT_SENT) {
            notifStrings.reportSentTitle
        } else {
            notifStrings.warningDialogTitle
        }
        val defaultDesc = if (infoNotif.type == NotificationType.REPORT_SENT) {
            notifStrings.reportSentDefaultBody
        } else {
            notifStrings.warningDefaultBody
        }
        AlertDialog(
            onDismissRequest = { selectedWarning = null },
            title = {
                Text(infoNotif.title.ifBlank { defaultTitle })
            },
            text = {
                Text(infoNotif.description.ifBlank { defaultDesc })
            },
            confirmButton = {
                TextButton(onClick = { selectedWarning = null }) { Text(commonStrings.gotIt) }
            },
            dismissButton = if (infoNotif.postId.isNotBlank()) {
                {
                    TextButton(
                        onClick = {
                            val targetPostId = infoNotif.postId
                            selectedWarning = null
                            selectedPostId = targetPostId
                        },
                    ) { Text(notifStrings.viewPostButton) }
                }
            } else {
                null
            },
        )
    }

    postPendingDelete?.let { target ->
        val deleteRed = Color(0xFFE53935)
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            containerColor = Color(0xFF16324F),
            titleContentColor = HomeText,
            textContentColor = HomeText,
            title = {
                Text(
                    text = feedStrings.deletePostDialogTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = feedStrings.deletePostDialogMessage,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val user = currentUser
                        postPendingDelete = null
                        if (user == null) {
                            notice = feedStrings.homeSignInToDelete
                            return@TextButton
                        }
                        val previousPost = selectedPost
                        val previousPostId = selectedPostId
                        selectedPost = null
                        selectedPostId = null
                        deleteUserPostFromFirestore(
                            user = user,
                            documentId = target.id,
                            onSuccess = {
                                val activeNotif = AppStringsProvider.get(context).notification
                                Toast.makeText(context, activeNotif.postDeletedToast, Toast.LENGTH_SHORT).show()
                            },
                            onError = { err ->
                                selectedPost = previousPost
                                selectedPostId = previousPostId
                                notice = err
                            },
                        )
                    },
                ) {
                    Text(
                        text = commonStrings.delete,
                        color = deleteRed,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text(commonStrings.cancel, color = HomeText.copy(alpha = 0.8f), fontFamily = Poppins)
                }
            },
        )
    }

    postPendingReport?.let { targetPost ->
        ReportPostDialog(
            authorName = targetPost.authorName,
            submitting = reportSubmitting,
            errorMessage = reportError,
            onDismiss = {
                if (!reportSubmitting) {
                    postPendingReport = null
                    reportError = null
                }
            },
            onSubmit = { reason, detail ->
                if (reportSubmitting) return@ReportPostDialog
                reportSubmitting = true
                reportError = null
                val activeLanguage = AppLanguageHolder.resolve(context)
                submitPostReport(
                    post = targetPost,
                    reason = reason,
                    detail = detail,
                    onSuccess = { _ ->
                        reportSubmitting = false
                        postPendingReport = null
                        reportError = null
                        val activeStrings = AppStringsProvider.get(context)
                        reportFeedback = ReportSubmittedFeedback(
                            reportedUsername = targetPost.authorName,
                            reportCategory = reason.localizedLabel(activeStrings),
                        )
                    },
                    onError = { err ->
                        reportSubmitting = false
                        reportError = err
                    },
                    language = activeLanguage,
                )
            },
        )
    }

    reportFeedback?.let { feedback ->
        ReportSubmittedDialog(
            reportedUsername = feedback.reportedUsername,
            reportCategory = feedback.reportCategory,
            onDismiss = { reportFeedback = null },
        )
    }

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text(commonStrings.information) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text(commonStrings.gotIt) } },
        )
    }

    val viewerPost = selectedPost?.let {
        hydratePostWithLiveProfiles(it.withLocalState(), liveProfiles)
    }
    val viewerImages = viewerPost?.effectiveImageUrls.orEmpty()
    if (isImageViewerOpen && viewerPost != null && viewerImages.isNotEmpty()) {
        KuyFullscreenImageViewer(
            imageUrls = viewerImages,
            initialPage = activeImageViewerInitialPage,
            caption = viewerPost.caption,
            isLiked = currentUser?.uid != null && currentUser.uid in viewerPost.likedByIds,
            likesCount = viewerPost.likesCount.toInt(),
            commentsCount = viewerPost.commentsCount.toInt(),
            sharesCount = viewerPost.sharesCount.toInt(),
            onDismiss = {
                isImageViewerOpen = false
                activeImageViewerInitialPage = 0
            },
            onLikeClick = {
                togglePostLike(
                    post = viewerPost,
                    onAuthRequired = { notice = feedStrings.homeSignInToLike },
                    onError = { notice = it },
                )
            },
            onCommentClick = {
                isImageViewerOpen = false
                activeImageViewerInitialPage = 0
                activeCommentPostId = viewerPost.id
            },
            onShareClick = {
                val primaryImageUrl = viewerPost.primaryImageUrl
                val shareText = buildString {
                    append("${viewerPost.authorDisplayName}: ${viewerPost.caption}")
                    if (!primaryImageUrl.isNullOrBlank()) {
                        append("\n$primaryImageUrl")
                    }
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(
                    Intent.createChooser(shareIntent, feedStrings.sharePostChooserTitle),
                )
            },
        )
    }

    CommentOverlay(
        visible = activeCommentPostId != null,
        postId = activeCommentPostId,
        onDismiss = { activeCommentPostId = null },
    )
    }
}

@Composable
private fun NotificationRow(
    item: NotificationUiModel,
    actorName: String,
    actorPhotoUrl: String?,
    compactTime: String,
    postCaptionSnippet: String?,
    postThumbnailUrl: String?,
    avatarColor: Color,
    isPreviewMode: Boolean,
    onAvatarClick: () -> Unit,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val notifStrings = strings.notification
    val feedStrings = strings.feed
    val isSystemNotice = item.type == NotificationType.WARNING ||
        item.type == NotificationType.REPORT_SENT
    val badgeIcon = when (item.type) {
        NotificationType.LIKE -> Icons.Rounded.Favorite
        NotificationType.COMMENT -> Icons.Rounded.ChatBubble
        NotificationType.TAG -> Icons.Rounded.Person
        NotificationType.WARNING -> Icons.Rounded.WarningAmber
        NotificationType.REPORT_SENT -> Icons.Rounded.Info
    }
    val badgeBg = when (item.type) {
        NotificationType.LIKE -> NotifLikeBadgeBg
        NotificationType.COMMENT -> KuyBlue
        NotificationType.TAG -> HomeOrange
        NotificationType.WARNING -> NotifWarningBadgeBg
        NotificationType.REPORT_SENT -> NotifReportBadgeBg
    }
    val snippetText = if (isSystemNotice) {
        item.description.trim()
    } else {
        postCaptionSnippet?.trim().orEmpty()
    }
    val cleanThumbnail = postThumbnailUrl?.trim()?.takeIf { it.isNotEmpty() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeNavy),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = feedStrings.openProfileClickLabel(actorName),
                        onClick = onAvatarClick,
                    ),
            ) {
                KuyUserAvatar(
                    name = actorName,
                    size = 42.dp,
                    fontSize = 16.sp,
                    photoUrl = actorPhotoUrl,
                    backgroundColor = avatarColor,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(badgeBg)
                        .border(1.5.dp, HomeNavy, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        when (item.type) {
                            NotificationType.WARNING -> {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(item.title.ifBlank { notifStrings.warningDefaultTitle })
                                }
                            }
                            NotificationType.REPORT_SENT -> {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(item.title.ifBlank { notifStrings.reportSentTitle })
                                }
                            }
                            else -> {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(actorName)
                                }
                                withStyle(
                                    SpanStyle(
                                        color = HomeText.copy(alpha = 0.92f),
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                    ),
                                ) {
                                    append(" ")
                                    append(item.type.localizedMessage(strings))
                                }
                            }
                        }
                        if (compactTime.isNotBlank()) {
                            withStyle(
                                SpanStyle(
                                    color = NotifMutedText,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                ),
                            ) {
                                append(" · ")
                                append(compactTime)
                            }
                        }
                    },
                    fontFamily = Poppins,
                    lineHeight = 19.sp,
                )

                if (snippetText.isNotEmpty()) {
                    Text(
                        text = snippetText,
                        color = NotifMutedText,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (cleanThumbnail != null) {
                val thumbShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(thumbShape)
                        .background(NotifThumbSurface)
                        .border(0.6.dp, Color.White.copy(alpha = 0.12f), thumbShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isPreviewMode) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = notifStrings.postPhotoPreviewDesc,
                            tint = NotifMutedText,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        AsyncImage(
                            model = cleanThumbnail,
                            contentDescription = notifStrings.postPhotoDesc,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = NotifHairlineDivider,
        )
    }
}

@Preview(name = "Notifikasi (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NotifikasiPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        NotificationScreen(onBack = {})
    }
}

@Preview(name = "Notifications (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NotificationScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        NotificationScreen(onBack = {})
    }
}

@Preview(name = "Detail Postingan Ditandai (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PostinganDitandaiPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        NotificationScreen(
            onBack = {},
            initialSelectedPostId = "post-tagged",
        )
    }
}

@Preview(name = "Detail Postingan Disukai (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PostinganDisukaiPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        NotificationScreen(
            onBack = {},
            initialSelectedPostId = "post-liked",
        )
    }
}
