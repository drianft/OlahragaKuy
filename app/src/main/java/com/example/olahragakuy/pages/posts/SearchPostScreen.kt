package com.example.olahragakuy.pages.posts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.HomePostCard
import com.example.olahragakuy.ui.components.KuyBackIconButton
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyBottomNavHeight
import com.example.olahragakuy.ui.components.KuyHomeTopBar
import com.example.olahragakuy.ui.components.KuyHomeTopBarHeight
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.RegisterKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.components.rememberHomeFeedScrollState
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch

private val SearchSubTabRowHeight = 44.dp
private val SuggestionCardColor = Color(0xFF0E2238)
private val SearchPillBgColor = Color(0xFF13263B)
private val SearchPillBorderColor = Color.White.copy(alpha = 0.12f)
private val MutedSearchTextColor = Color(0xFF9EB0C7)
private val SearchDividerColor = Color.White.copy(alpha = 0.10f)
private val AccountAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

enum class SearchSubTab(val label: String) {
    SEMUA("Semua"),
    TEKS("Teks"),
    FOTO("Foto"),
    AKUN("Akun"),
}

/**
 * Menyaring daftar postingan berdasarkan tab filter Search (`Semua`, `Teks`, `Foto`, `Akun`).
 */
fun filterSearchPostsByTab(
    posts: List<PostUiModel>,
    tab: SearchSubTab,
): List<PostUiModel> = when (tab) {
    SearchSubTab.SEMUA -> posts
    SearchSubTab.TEKS -> posts.filter { it.imageUrl.isNullOrBlank() }
    SearchSubTab.FOTO -> posts.filter { !it.imageUrl.isNullOrBlank() }
    SearchSubTab.AKUN -> emptyList()
}

/** Item akun ringkas untuk hasil pencarian pada sub-tab `Akun`. */
data class SearchAccountItem(
    val uid: String,
    val displayName: String,
    val username: String,
    val photoUrl: String? = null,
    val bio: String = "",
)

/** Mem-parsing dokumen `users/{uid}` menjadi [SearchAccountItem] secara aman untuk akun lama/baru. */
fun parseSearchAccountItem(
    documentId: String,
    data: Map<String, Any?>,
): SearchAccountItem? {
    val uid = (data["uid"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        ?: documentId.trim().takeIf { it.isNotEmpty() }
        ?: return null
    val displayName = listOf("displayName", "name", "username")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
        ?: "Pengguna"
    val rawUsername = listOf("usernameLower", "username")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = rawUsername,
        rawDisplayName = displayName,
    )
    val photoUrl = listOf("photoUrl", "avatarUrl")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
    val bio = (data["bio"] as? String)?.trim().orEmpty()
    return SearchAccountItem(
        uid = uid,
        displayName = displayName,
        username = resolvedUsername,
        photoUrl = photoUrl,
        bio = bio,
    )
}

/**
 * Mencocokkan query pencarian akun terhadap `displayName` maupun `username` secara case-insensitive.
 * Mendukung pencarian baik dengan maupun tanpa prefix `@`.
 */
fun matchesSearchAccountQuery(account: SearchAccountItem, query: String): Boolean {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return true
    val lowerQuery = trimmed.lowercase()
    val normalizedHandleQuery = normalizeUsername(trimmed)
    val effectiveUsername = resolveSafeUsernameFallback(
        rawUsername = account.username.takeIf { it.isNotBlank() },
        rawDisplayName = account.displayName,
    )
    val handleWithAt = "@$effectiveUsername"
    val matchesDisplayName = account.displayName.lowercase().contains(lowerQuery)
    val matchesUsername =
        (normalizedHandleQuery.isNotEmpty() && effectiveUsername.contains(normalizedHandleQuery)) ||
            handleWithAt.contains(lowerQuery)
    return matchesDisplayName || matchesUsername
}

/** Memfilter daftar akun berdasarkan [query]; bila query kosong menampilkan seluruh akun tersedia. */
fun filterSearchAccounts(
    accounts: List<SearchAccountItem>,
    query: String,
): List<SearchAccountItem> {
    if (query.isBlank()) return accounts
    return accounts.filter { matchesSearchAccountQuery(it, query) }
}

private val PreviewSearchPosts = listOf(
    PostUiModel(
        id = "preview-1",
        authorName = "SayurOlahraga",
        authorDisplayName = "Sayur Olahraga",
        authorUsername = "sayur_olahraga",
        time = "3 jam lalu",
        compactTimeLabel = "3j",
        caption = "Ayo mulai konsumsi sayur supaya harimu makin sehat!",
        category = "Makanan Sehat",
        searchKeywords = listOf("makanan sehat", "sayur", "sehat", "sayur_olahraga", "@sayur_olahraga"),
        likesCount = 57L,
        commentsCount = 4L,
        sharesCount = 8L,
    ),
    PostUiModel(
        id = "preview-2",
        authorName = "ManusiaBiasa",
        authorDisplayName = "Manusia Biasa",
        authorUsername = "manusia.biasa",
        time = "4 jam lalu",
        compactTimeLabel = "4j",
        caption = "Selesai jogging pagi 4 km bareng komunitas, segar banget rasanya.",
        imageUrl = "preview://local-photo",
        category = "Lari, Kardio",
        searchKeywords = listOf("lari", "kardio", "jogging", "manusia.biasa"),
        likesCount = 24L,
        commentsCount = 2L,
        sharesCount = 1L,
    ),
)

private val PreviewSearchAccounts = listOf(
    SearchAccountItem(
        uid = "preview-u1",
        displayName = "Budi Siregar",
        username = "budi_lari",
    ),
    SearchAccountItem(
        uid = "preview-u2",
        displayName = "Budi Siregar",
        username = "budi.basket",
    ),
    SearchAccountItem(
        uid = "preview-u3",
        displayName = "Sayur Olahraga",
        username = "sayur_olahraga",
    ),
)

/**
 * Halaman Pencarian (Tab ke-2 pada Bottom Navbar) bergaya Explore X:
 * - Top Bar seragam via [KuyHomeTopBar] (Avatar Profil kiri, pill pencarian tengah, Notifikasi kanan).
 * - 4 tab filter *underline* minimalis: `Semua`, `Teks`, `Foto`, `Akun`.
 * - FAB `+` Oranye untuk membuat postingan baru.
 */
@Composable
fun SearchPostScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialQuery: String = "",
    initialShowResults: Boolean = false,
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onTabSelected: (HomeNavTab) -> Unit = {},
    showBackButton: Boolean = false,
    unreadChatCount: Int = 0,
    unreadNotificationCount: Int = 0,
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onCreatePost: () -> Unit = {},
    onOpenAccountProfile: ((userId: String, displayName: String) -> Unit)? = null,
    initialSubTab: SearchSubTab = SearchSubTab.SEMUA,
) {
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var showResults by rememberSaveable { mutableStateOf(initialShowResults) }
    var selectedSubTab by rememberSaveable { mutableStateOf(initialSubTab) }

    var posts by remember { mutableStateOf(if (isPreview) PreviewSearchPosts else emptyList()) }
    var postsLoading by remember { mutableStateOf(!isPreview) }
    var postsError by remember { mutableStateOf<String?>(null) }
    var postsRetry by remember { mutableIntStateOf(0) }

    var accounts by remember { mutableStateOf(if (isPreview) PreviewSearchAccounts else emptyList()) }
    var accountsLoading by remember { mutableStateOf(!isPreview) }
    var accountsError by remember { mutableStateOf<String?>(null) }
    var accountsRetry by remember { mutableIntStateOf(0) }

    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(isPreview, postsRetry) {
        var listener: ListenerRegistration? = null
        if (!isPreview) {
            postsLoading = true
            postsError = null
            try {
                listener = FirebaseFirestore.getInstance()
                    .collection("posts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(50)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                        postsLoading = false
                        if (error != null) {
                            postsError = error.localizedMessage ?: "Gagal memuat postingan."
                        } else {
                            posts = snapshot?.documents?.map { it.toPostUiModel() }.orEmpty()
                            postsError = null
                        }
                    }
            } catch (e: Exception) {
                postsLoading = false
                postsError = e.localizedMessage ?: "Gagal menghubungkan Firebase."
            }
        }
        onDispose { listener?.remove() }
    }

    DisposableEffect(isPreview, accountsRetry) {
        var listener: ListenerRegistration? = null
        if (!isPreview) {
            accountsLoading = true
            accountsError = null
            try {
                listener = FirebaseFirestore.getInstance()
                    .collection("users")
                    .limit(100)
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                        accountsLoading = false
                        if (error != null) {
                            accountsError = error.localizedMessage ?: "Gagal memuat daftar akun."
                        } else {
                            accounts = snapshot?.documents
                                ?.mapNotNull { doc -> parseSearchAccountItem(doc.id, doc.data.orEmpty()) }
                                ?.distinctBy { it.uid }
                                ?.sortedBy { it.displayName.lowercase() }
                                .orEmpty()
                            accountsError = null
                        }
                    }
            } catch (e: Exception) {
                accountsLoading = false
                accountsError = e.localizedMessage ?: "Gagal menghubungkan Firebase."
            }
        }
        onDispose { listener?.remove() }
    }

    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val activeUid = currentUser?.uid.orEmpty()
    val openProfile = onOpenAccountProfile ?: onUserProfileClick
    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()

    val profileUidsToLoad = remember(posts, activeUid) {
        buildList {
            if (activeUid.isNotBlank()) add(activeUid)
            posts.forEach { post ->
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

    val currentUserLiveProfile = liveProfiles[activeUid]
    val currentUserDisplayName = if (isPreview) {
        "Budi Siregar"
    } else {
        currentUserLiveProfile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: currentUser?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: currentUser.resolveDisplayName("")
    }
    val currentUserPhotoUrl = if (isPreview) {
        null
    } else {
        currentUserLiveProfile?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: currentUser?.photoUrl?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    }

    val effectivePosts = posts.map {
        hydratePostWithLiveProfiles(it.withLocalState(), liveProfiles)
    }
    val suggestions = remember(effectivePosts, query) {
        suggestPostQueries(effectivePosts, query)
    }
    val filteredPosts = remember(effectivePosts, query, selectedSubTab) {
        val matchedByQuery = effectivePosts.filter { matchesPostQuery(it, query) }
        filterSearchPostsByTab(matchedByQuery, selectedSubTab)
    }
    val filteredAccounts = remember(accounts, query) {
        filterSearchAccounts(accounts, query)
    }

    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val searchScrollState = rememberHomeFeedScrollState()
    val listState = rememberLazyListState()
    val isAtTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }

    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            searchScrollState.reset()
        }
    }

    LaunchedEffect(query) {
        searchScrollState.reset()
    }

    LaunchedEffect(selectedSubTab) {
        searchScrollState.reset()
    }

    RegisterKuyRefresh {
        if (postsError != null) postsRetry++
        if (accountsError != null) accountsRetry++
        searchScrollState.reset()
    }

    val runSearch: (String) -> Unit = { selectedQuery ->
        query = selectedQuery.trim()
        showResults = true
        searchScrollState.reset()
        focusManager.clearFocus()
    }

    val statusBarTopPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    }
    val statusBarTopPx = with(density) { statusBarTopPadding.toPx() }
    val navBarBottomPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }
    val feedTopPadding = statusBarTopPadding + KuyHomeTopBarHeight + SearchSubTabRowHeight + 6.dp
    val feedBottomPadding = navBarBottomPadding + KuyBottomNavHeight + 88.dp

    val headerFrostedProgress by animateFloatAsState(
        targetValue = if (!isAtTop) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "searchHeaderFrostedProgress",
    )
    val statusBarScrimColor = HomeNavy.copy(alpha = 1f - (0.08f * headerFrostedProgress))
    val backTopBarBrush = Brush.verticalGradient(
        colors = listOf(
            HomeNavy.copy(alpha = 1f - (0.08f * headerFrostedProgress)),
            HomeNavy.copy(alpha = 1f - (0.20f * headerFrostedProgress)),
        ),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .nestedScroll(searchScrollState.nestedScrollConnection),
    ) {
        // Lapisan 1: Daftar hasil pencarian edge-to-edge (Semua / Teks / Foto / Akun)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = feedTopPadding,
                bottom = feedBottomPadding,
            ),
        ) {
            when (selectedSubTab) {
                SearchSubTab.SEMUA, SearchSubTab.TEKS, SearchSubTab.FOTO -> {
                    val showSuggestionBox = !showResults && query.isBlank() && suggestions.isNotEmpty()
                    if (showSuggestionBox) {
                        item(key = "search_suggestions") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = SuggestionCardColor,
                                contentColor = HomeText,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                ) {
                                    Text(
                                        text = "Saran pencarian",
                                        color = MutedSearchTextColor,
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                    )
                                    suggestions.forEach { item ->
                                        Text(
                                            text = item,
                                            color = HomeText,
                                            fontFamily = Poppins,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { runSearch(item) }
                                                .padding(horizontal = 16.dp, vertical = 9.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when {
                        postsLoading -> item(key = "posts_loading") {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = HomeOrange)
                            }
                        }
                        postsError != null -> item(key = "posts_error") {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Gagal memuat postingan: $postsError",
                                    color = HomeText,
                                    textAlign = TextAlign.Center,
                                )
                                TextButton(onClick = { postsRetry++ }) {
                                    Text("Coba lagi", color = HomeOrange)
                                }
                            }
                        }
                        filteredPosts.isEmpty() -> item(key = "posts_empty") {
                            val trimmedQuery = query.trim()
                            val emptyMessage = when (selectedSubTab) {
                                SearchSubTab.TEKS -> if (trimmedQuery.isEmpty()) {
                                    "Belum ada postingan teks untuk ditampilkan."
                                } else {
                                    "Tidak ada postingan teks yang cocok dengan \"$trimmedQuery\"."
                                }
                                SearchSubTab.FOTO -> if (trimmedQuery.isEmpty()) {
                                    "Belum ada postingan foto untuk ditampilkan."
                                } else {
                                    "Tidak ada postingan foto yang cocok dengan \"$trimmedQuery\"."
                                }
                                else -> if (trimmedQuery.isEmpty()) {
                                    "Belum ada postingan untuk ditampilkan."
                                } else {
                                    "Tidak ada postingan yang cocok dengan \"$trimmedQuery\"."
                                }
                            }
                            SearchEmptyState(
                                message = emptyMessage,
                                showReset = trimmedQuery.isNotEmpty(),
                                onReset = {
                                    query = ""
                                    showResults = false
                                    searchScrollState.reset()
                                },
                            )
                        }
                        else -> items(filteredPosts, key = { "search_post:${it.id}" }) { post ->
                            HomePostCard(
                                post = post,
                                isLiked = currentUser?.uid != null && currentUser.uid in post.likedByIds,
                                preparedImage = if (isPreview && !post.imageUrl.isNullOrBlank()) {
                                    ColorPainter(HomeBlue)
                                } else {
                                    null
                                },
                                onLikeClick = {
                                    togglePostLike(
                                        post = post,
                                        onAuthRequired = { notice = "Silakan masuk untuk menyukai postingan." },
                                        onError = { notice = it },
                                    )
                                },
                                onAction = { notice = it },
                                onCommentClick = { activeCommentPostId = post.id },
                                onAuthorClick = { openProfile(post.authorId, post.authorDisplayName) },
                                onTaggedFriendClick = { uid, name -> openProfile(uid, name) },
                            )
                        }
                    }
                }

                SearchSubTab.AKUN -> {
                    when {
                        accountsLoading -> item(key = "accounts_loading") {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = HomeOrange)
                            }
                        }
                        accountsError != null -> item(key = "accounts_error") {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Gagal memuat daftar akun: $accountsError",
                                    color = HomeText,
                                    textAlign = TextAlign.Center,
                                )
                                TextButton(onClick = { accountsRetry++ }) {
                                    Text("Coba lagi", color = HomeOrange)
                                }
                            }
                        }
                        filteredAccounts.isEmpty() -> item(key = "accounts_empty") {
                            SearchEmptyState(
                                message = if (query.isBlank()) {
                                    "Belum ada akun pengguna yang ditemukan."
                                } else {
                                    "Tidak ada akun dengan nama atau username \"${query.trim()}\"."
                                },
                                showReset = query.isNotBlank(),
                                onReset = {
                                    query = ""
                                    showResults = false
                                    searchScrollState.reset()
                                },
                            )
                        }
                        else -> itemsIndexed(
                            items = filteredAccounts,
                            key = { _, account -> "search_account:${account.uid}" },
                        ) { index, account ->
                            SearchAccountRow(
                                account = account,
                                avatarColor = AccountAvatarPalette[index.mod(AccountAvatarPalette.size)],
                                onClick = { openProfile(account.uid, account.displayName) },
                            )
                            HorizontalDivider(
                                thickness = 0.6.dp,
                                color = SearchDividerColor,
                                modifier = Modifier.padding(start = 74.dp),
                            )
                        }
                    }
                }
            }
        }

        // Lapisan 2A: Top Bar Pencarian yang ikut bersembunyi 1:1 saat scroll ke bawah
        if (showBackButton) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        searchScrollState.updateTopBarHeightPx(size.height.toFloat())
                        searchScrollState.updateTopBarContentHeightPx(
                            (size.height.toFloat() - statusBarTopPx).coerceAtLeast(1f),
                        )
                    }
                    .graphicsLayer {
                        translationY = searchScrollState.stickySubHeaderTranslationYPx
                        alpha = (1f - searchScrollState.hiddenProgress).coerceIn(0f, 1f)
                    }
                    .background(backTopBarBrush)
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(KuyHomeTopBarHeight)
                        .padding(start = 8.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KuyBackIconButton(onClick = onBack)
                    SearchTopBarPillInput(
                        query = query,
                        onQueryChange = { newValue ->
                            query = newValue
                            searchScrollState.reset()
                            if (newValue.isNotBlank()) {
                                showResults = true
                            }
                        },
                        onSearch = { runSearch(query) },
                        onFocused = { searchScrollState.reset() },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            KuyHomeTopBar(
                userAvatarUrl = currentUserPhotoUrl,
                userDisplayName = currentUserDisplayName,
                unreadNotificationCount = unreadNotificationCount,
                isScrolledOverFeed = !isAtTop,
                showStreak = false,
                showBottomDivider = false,
                expandCenterContent = true,
                onProfileClick = onProfileClick,
                onNotificationClick = onNotificationClick,
                centerContent = {
                    SearchTopBarPillInput(
                        query = query,
                        onQueryChange = { newValue ->
                            query = newValue
                            searchScrollState.reset()
                            if (newValue.isNotBlank()) {
                                showResults = true
                            }
                        },
                        onSearch = { runSearch(query) },
                        onFocused = { searchScrollState.reset() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { size ->
                        searchScrollState.updateTopBarHeightPx(size.height.toFloat())
                        searchScrollState.updateTopBarContentHeightPx(
                            (size.height.toFloat() - statusBarTopPx).coerceAtLeast(1f),
                        )
                    }
                    .graphicsLayer {
                        translationY = searchScrollState.stickySubHeaderTranslationYPx
                        alpha = (1f - searchScrollState.hiddenProgress).coerceIn(0f, 1f)
                    },
            )
        }

        // Lapisan 2B: Sub-Tab Pencarian Sticky dengan dark frosted glass saat melayang di atas hasil
        SearchSubTabRow(
            selectedSubTab = selectedSubTab,
            onSelectSubTab = { tab ->
                selectedSubTab = tab
                searchScrollState.reset()
                coroutineScope.launch { listState.scrollToItem(0) }
            },
            isScrolledOverFeed = !isAtTop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusBarTopPadding + KuyHomeTopBarHeight)
                .graphicsLayer {
                    translationY = searchScrollState.stickySubHeaderTranslationYPx
                },
        )

        // Lapisan 2C: Scrim status bar agar Top Bar yang bergeser tidak tumpang tindih dengan ikon sistem
        if (!isPreview) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(statusBarScrimColor),
            )
        }

        // Lapisan 3: FAB `+` Oranye melayang di kanan bawah, ikut turun 1:1 bersama Bottom Nav Bar
        if (!showBackButton) {
            Surface(
                onClick = onCreatePost,
                shape = CircleShape,
                color = HomeOrange,
                contentColor = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = KuyBottomNavHeight + 16.dp)
                    .graphicsLayer {
                        translationY = searchScrollState.fabTranslationYPx
                    }
                    .size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Buat Postingan",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        // Lapisan 4: Bottom Navigation Bar 5 tab dengan auto-hide 1:1 + dark frosted glass saat melayang
        KuyBottomNavBar(
            selectedTab = HomeNavTab.SEARCH,
            onSelectTab = onTabSelected,
            unreadChatCount = unreadChatCount,
            isScrolledOverFeed = !isAtTop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { size ->
                    searchScrollState.updateBottomBarHeightPx(size.height.toFloat())
                }
                .graphicsLayer {
                    translationY = searchScrollState.bottomBarTranslationYPx
                },
        )
    }

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("Informasi") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("Mengerti") } },
        )
    }

    CommentOverlay(
        visible = activeCommentPostId != null,
        postId = activeCommentPostId,
        onDismiss = { activeCommentPostId = null },
    )
}

@Composable
private fun SearchTopBarPillInput(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(SearchPillBgColor)
            .border(0.8.dp, SearchPillBorderColor, CircleShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Cari",
            tint = MutedSearchTextColor,
            modifier = Modifier.size(18.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = HomeText,
                fontFamily = Poppins,
                fontSize = 13.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        onFocused()
                    }
                },
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Cari di OlahragaKuy",
                            color = MutedSearchTextColor,
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Hapus pencarian",
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus pencarian",
                    tint = MutedSearchTextColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchSubTabRow(
    selectedSubTab: SearchSubTab,
    onSelectSubTab: (SearchSubTab) -> Unit,
    modifier: Modifier = Modifier,
    isScrolledOverFeed: Boolean = false,
) {
    val frostedProgress by animateFloatAsState(
        targetValue = if (isScrolledOverFeed) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "searchSubTabFrostedProgress",
    )
    val subTabBrush = Brush.verticalGradient(
        colors = listOf(
            HomeNavy.copy(alpha = 1f - (0.14f * frostedProgress)),
            HomeNavy.copy(alpha = 1f - (0.20f * frostedProgress)),
        ),
    )
    val dividerColor = lerp(
        start = SearchDividerColor,
        stop = Color.White.copy(alpha = 0.14f),
        fraction = frostedProgress,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(SearchSubTabRowHeight)
            .background(subTabBrush),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            SearchSubTab.entries.forEach { tab ->
                val selected = tab == selectedSubTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(role = Role.Tab) { onSelectSubTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else MutedSearchTextColor,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) HomeOrange else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
    }
}

@Composable
private fun SearchAccountRow(
    account: SearchAccountItem,
    avatarColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val handleText = remember(account.username, account.displayName) {
        formatUsernameHandle(
            rawUsername = account.username.takeIf { it.isNotBlank() },
            fallbackDisplayName = account.displayName,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KuyUserAvatar(
            name = account.displayName,
            size = 44.dp,
            fontSize = 16.sp,
            photoUrl = account.photoUrl,
            backgroundColor = avatarColor,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = account.displayName,
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = handleText,
                color = MutedSearchTextColor,
                fontFamily = Poppins,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SearchEmptyState(
    message: String,
    showReset: Boolean,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = message,
            color = MutedSearchTextColor,
            fontFamily = Poppins,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        if (showReset) {
            TextButton(onClick = onReset) {
                Text("Reset pencarian", color = HomeOrange, fontFamily = Poppins)
            }
        }
    }
}

@Preview(name = "Search Ala X - Semua", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchExploreAllTabPreview() {
    OlahragaKuyTheme {
        SearchPostScreen(
            onBack = {},
            initialShowResults = true,
            initialSubTab = SearchSubTab.SEMUA,
            unreadNotificationCount = 3,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Search Ala X - Akun", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchAkunTabPreview() {
    OlahragaKuyTheme {
        SearchPostScreen(
            onBack = {},
            initialQuery = "Budi",
            initialShowResults = true,
            initialSubTab = SearchSubTab.AKUN,
            unreadNotificationCount = 1,
            unreadChatCount = 2,
        )
    }
}
