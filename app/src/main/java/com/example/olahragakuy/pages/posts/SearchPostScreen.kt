package com.example.olahragakuy.pages.posts

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.NorthWest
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyBottomNavHeight
import com.example.olahragakuy.ui.components.KuyFrostedHairlineColor
import com.example.olahragakuy.ui.components.KuyFullscreenImageViewer
import com.example.olahragakuy.ui.components.KuyHomeTopBar
import com.example.olahragakuy.ui.components.KuyHomeTopBarHeight
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.RegisterKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.components.isListScrollable
import com.example.olahragakuy.ui.components.rememberHomeFeedScrollState
import com.example.olahragakuy.ui.components.rememberKuyFrostedSurfaceColor
import com.example.olahragakuy.ui.components.shouldEnableFeedScrollHide
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.feed
import com.example.olahragakuy.ui.i18n.search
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
private val SearchPillBgColor = Color(0xFF13263B)
private val SearchPillBorderColor = Color.White.copy(alpha = 0.14f)
private val MutedSearchTextColor = Color(0xFF8FA6C0)
private val SearchDividerColor = Color.White.copy(alpha = 0.10f)
private val SearchSuggestionHairlineColor = Color.White.copy(alpha = 0.06f)
private val AccountAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

private const val ExploreAccountLimit = 3
private const val ExploreTextPostLimit = 3

enum class SearchSubTab(val label: String) {
    SEMUA("Semua"),
    TEKS("Teks"),
    FOTO("Foto"),
    AKUN("Akun"),
}

/** Mengembalikan label tampilan terlokalisasi untuk [SearchSubTab] sesuai bahasa aktif. */
fun SearchSubTab.localizedLabel(strings: AppStrings): String = when (this) {
    SearchSubTab.SEMUA -> strings.search.tabAll
    SearchSubTab.TEKS -> strings.search.tabText
    SearchSubTab.FOTO -> strings.search.tabPhoto
    SearchSubTab.AKUN -> strings.search.tabAccounts
}

private fun canonicalCategoryQueryOrSelf(rawQuery: String, strings: AppStrings): String {
    val trimmed = rawQuery.trim()
    if (trimmed.isEmpty()) return trimmed
    return DefaultPostCategories.firstOrNull { canonical ->
        localizedPostCategoryLabel(canonical, strings).equals(trimmed, ignoreCase = true)
    } ?: trimmed
}

/**
 * Menyaring daftar postingan berdasarkan tab filter Search (`Semua`, `Teks`, `Foto`, `Akun`).
 */
fun filterSearchPostsByTab(
    posts: List<PostUiModel>,
    tab: SearchSubTab,
): List<PostUiModel> = when (tab) {
    SearchSubTab.SEMUA -> posts
    SearchSubTab.TEKS -> posts.filter { it.effectiveImageUrls.isEmpty() }
    SearchSubTab.FOTO -> posts.filter { it.effectiveImageUrls.isNotEmpty() }
    SearchSubTab.AKUN -> emptyList()
}

/** Item akun ringkas untuk hasil pencarian pada sub-tab `Akun` dan seksi Explore. */
data class SearchAccountItem(
    val uid: String,
    val displayName: String,
    val username: String,
    val photoUrl: String? = null,
    val bio: String = "",
)

/**
 * Representasi 3 seksi terpisah ala X pada tab `Semua` di mode Explore:
 * 1. [accounts] (maks. 3 akun + penanda [hasMoreAccounts]),
 * 2. [textPosts] (maks. 3 postingan *text-only* + penanda [hasMoreTextPosts]),
 * 3. [photoPosts] (seluruh postingan bergambar/foto saja, tanpa batas).
 */
data class SearchExploreAllSections(
    val accounts: List<SearchAccountItem>,
    val hasMoreAccounts: Boolean,
    val textPosts: List<PostUiModel>,
    val hasMoreTextPosts: Boolean,
    val photoPosts: List<PostUiModel>,
)

/**
 * Membentuk struktur 3 seksi terpisah untuk tab `Semua` pada mode Explore:
 * - Seksi 1: akun hingga [accountLimit], `hasMoreAccounts = accounts.size > accountLimit`.
 * - Seksi 2: postingan *text-only* (`effectiveImageUrls.isEmpty()`) hingga [textPostLimit],
 *   `hasMoreTextPosts = allTextPosts.size > textPostLimit`.
 * - Seksi 3: seluruh postingan bergambar (`effectiveImageUrls.isNotEmpty()`) tanpa batas.
 */
fun buildSearchExploreAllSections(
    accounts: List<SearchAccountItem>,
    posts: List<PostUiModel>,
    accountLimit: Int = ExploreAccountLimit,
    textPostLimit: Int = ExploreTextPostLimit,
): SearchExploreAllSections {
    val safeAccountLimit = accountLimit.coerceAtLeast(0)
    val safeTextLimit = textPostLimit.coerceAtLeast(0)
    val topAccounts = accounts.take(safeAccountLimit)
    val allTextPosts = posts.filter { it.effectiveImageUrls.isEmpty() }
    val topTextPosts = allTextPosts.take(safeTextLimit)
    val allPhotoPosts = posts.filter { it.effectiveImageUrls.isNotEmpty() }
    return SearchExploreAllSections(
        accounts = topAccounts,
        hasMoreAccounts = accounts.size > safeAccountLimit,
        textPosts = topTextPosts,
        hasMoreTextPosts = allTextPosts.size > safeTextLimit,
        photoPosts = allPhotoPosts,
    )
}

/** Mem-parsing dokumen `users/{uid}` menjadi [SearchAccountItem] secara aman untuk akun lama/baru. */
fun parseSearchAccountItem(
    documentId: String,
    data: Map<String, Any?>,
    language: AppLanguage = AppLanguage.ID,
): SearchAccountItem? {
    val uid = (data["uid"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        ?: documentId.trim().takeIf { it.isNotEmpty() }
        ?: return null
    val displayName = listOf("displayName", "name", "username")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
        ?: AppStringsProvider.get(language).commonDefaultUserName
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
        id = "preview-text-1",
        authorName = "SayurOlahraga",
        authorDisplayName = "Sayur Olahraga",
        authorUsername = "sayur_olahraga",
        time = "1 jam lalu",
        compactTimeLabel = "1j",
        caption = "Ayo mulai konsumsi sayur dan air putih cukup supaya lari pagi makin bertenaga!",
        category = "Makanan Sehat",
        searchKeywords = listOf("makanan sehat", "sayur", "sehat", "sayur_olahraga", "@sayur_olahraga"),
        likesCount = 57L,
        commentsCount = 4L,
        sharesCount = 8L,
    ),
    PostUiModel(
        id = "preview-text-2",
        authorName = "Budi Siregar",
        authorDisplayName = "Budi Siregar",
        authorUsername = "budi_lari",
        time = "2 jam lalu",
        compactTimeLabel = "2j",
        caption = "Tips pemula: jalan cepat 20 menit dulu sebelum lari 3K supaya napas stabil.",
        category = "Lari",
        searchKeywords = listOf("lari", "pemula", "jalan cepat", "budi_lari"),
        likesCount = 31L,
        commentsCount = 5L,
        sharesCount = 3L,
    ),
    PostUiModel(
        id = "preview-text-3",
        authorName = "Nadia Kusuma",
        authorDisplayName = "Nadia Kusuma",
        authorUsername = "nadia_yoga",
        time = "3 jam lalu",
        compactTimeLabel = "3j",
        caption = "Peregangan bahu 10 menit setelah kerja bikin tidur jauh lebih nyenyak.",
        category = "Yoga",
        searchKeywords = listOf("yoga", "peregangan", "stretching", "nadia_yoga"),
        likesCount = 19L,
        commentsCount = 2L,
        sharesCount = 1L,
    ),
    PostUiModel(
        id = "preview-text-4",
        authorName = "Raka Pratama",
        authorDisplayName = "Raka Pratama",
        authorUsername = "raka.fit",
        time = "5 jam lalu",
        compactTimeLabel = "5j",
        caption = "Target minggu ini konsisten latihan 3x tanpa memaksakan diri.",
        category = "Workout Rumahan",
        searchKeywords = listOf("workout", "pemula", "raka.fit"),
        likesCount = 12L,
        commentsCount = 1L,
        sharesCount = 0L,
    ),
    PostUiModel(
        id = "preview-photo-1",
        authorName = "ManusiaBiasa",
        authorDisplayName = "Manusia Biasa",
        authorUsername = "manusia.biasa",
        time = "4 jam lalu",
        compactTimeLabel = "4j",
        caption = "Selesai jogging pagi 4 km bareng komunitas, segar banget rasanya.",
        imageUrl = "preview://local-photo-1",
        imageUrls = listOf(
            "preview://local-photo-1",
            "preview://local-photo-2",
            "preview://local-photo-3",
        ),
        category = "Lari, Kardio",
        searchKeywords = listOf("lari", "kardio", "jogging", "manusia.biasa"),
        likesCount = 24L,
        commentsCount = 2L,
        sharesCount = 1L,
    ),
    PostUiModel(
        id = "preview-photo-2",
        authorName = "Budi Siregar",
        authorDisplayName = "Budi Siregar",
        authorUsername = "budi.basket",
        time = "6 jam lalu",
        compactTimeLabel = "6j",
        caption = "Latihan shooting santai sore hari di lapangan komplek.",
        imageUrl = "preview://local-photo-2",
        category = "Basket",
        searchKeywords = listOf("basket", "sore", "budi.basket"),
        likesCount = 42L,
        commentsCount = 7L,
        sharesCount = 4L,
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
    SearchAccountItem(
        uid = "preview-u4",
        displayName = "Nadia Kusuma",
        username = "nadia_yoga",
    ),
)

/**
 * Halaman Pencarian (Tab ke-2 pada Bottom Navbar) bergaya Explore X:
 * - Mode Explore: Top Bar seragam via [KuyHomeTopBar] (Avatar Profil kiri, pill klik-able tengah,
 *   Notifikasi kanan) + sticky 4 sub-tab (`Semua`, `Teks`, `Foto`, `Akun`) dengan permukaan
 *   *dark frosted* flat seragam (`0.85f`) & auto-snap hide/show + FAB `+` Oranye.
 * - Tab `Semua` pada mode Explore memisahkan 3 seksi: `"Siapa yang diikuti"` (maks. 3 akun),
 *   `"Sedang hangat"` (maks. 3 post teks), dan `"Postingan untukmu"` (khusus post foto tanpa batas).
 * - Mode Pencarian Aktif: layar penuh tersendiri dengan input auto-focus + tombol `Batal`,
 *   saran pencarian minimalis datar ala X saat query kosong, serta hasil lintas 4 tab saat query aktif.
 */
@Composable
fun SearchPostScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialQuery: String = "",
    @Suppress("UNUSED_PARAMETER") initialShowResults: Boolean = false,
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
    initialSearchActive: Boolean = showBackButton || initialQuery.isNotBlank(),
    onOpenPostDetail: (String) -> Unit = {},
) {
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val searchStrings = strings.search
    val feedStrings = strings.feed
    val commonStrings = strings.common
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var isSearchActive by rememberSaveable { mutableStateOf(initialSearchActive) }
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
    var activeImageViewerPostId by remember { mutableStateOf<String?>(null) }
    var activeImageViewerInitialPage by remember { mutableIntStateOf(0) }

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
                            postsError = error.localizedMessage
                                ?: AppStringsProvider.get(context).feed.homeFetchPostsError
                        } else {
                            posts = snapshot?.documents?.map { it.toPostUiModel() }.orEmpty()
                            postsError = null
                        }
                    }
            } catch (e: Exception) {
                postsLoading = false
                postsError = e.localizedMessage
                    ?: AppStringsProvider.get(context).feed.homeConnectFirebaseError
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
                            accountsError = error.localizedMessage
                                ?: AppStringsProvider.get(context).feed.errorLoadAccountsFailed
                        } else {
                            val activeLanguage = AppLanguageHolder.resolve(context)
                            accounts = snapshot?.documents
                                ?.mapNotNull { doc ->
                                    parseSearchAccountItem(
                                        documentId = doc.id,
                                        data = doc.data.orEmpty(),
                                        language = activeLanguage,
                                    )
                                }
                                ?.distinctBy { it.uid }
                                ?.sortedBy { it.displayName.lowercase() }
                                .orEmpty()
                            accountsError = null
                        }
                    }
            } catch (e: Exception) {
                accountsLoading = false
                accountsError = e.localizedMessage
                    ?: AppStringsProvider.get(context).feed.homeConnectFirebaseError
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
    val exploreSections = remember(accounts, effectivePosts) {
        buildSearchExploreAllSections(
            accounts = accounts,
            posts = effectivePosts,
        )
    }
    val explorePostsByTab = remember(effectivePosts, selectedSubTab) {
        filterSearchPostsByTab(effectivePosts, selectedSubTab)
    }
    val suggestions = remember(effectivePosts) {
        suggestPostQueries(effectivePosts, "")
    }
    val activeQueryMatchedPosts = remember(effectivePosts, query, strings) {
        val canonicalQuery = canonicalCategoryQueryOrSelf(query, strings)
        val trimmedQuery = query.trim()
        effectivePosts.filter { post ->
            matchesPostQuery(post, query) ||
                (canonicalQuery != trimmedQuery && matchesPostQuery(post, canonicalQuery))
        }
    }
    val activeFilteredPosts = remember(activeQueryMatchedPosts, selectedSubTab) {
        filterSearchPostsByTab(activeQueryMatchedPosts, selectedSubTab)
    }
    val activeFilteredAccounts = remember(accounts, query) {
        filterSearchAccounts(accounts, query)
    }

    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val isAtTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    val canExploreScroll by remember(listState) {
        derivedStateOf {
            isListScrollable(
                canScrollForward = listState.canScrollForward,
                canScrollBackward = listState.canScrollBackward,
            )
        }
    }
    val scrollState = rememberHomeFeedScrollState(
        isAtTop = { isAtTop },
        isScrollHideEnabled = {
            shouldEnableFeedScrollHide(
                canScrollForward = listState.canScrollForward,
                canScrollBackward = listState.canScrollBackward,
                isLocked = isSearchActive,
            )
        },
    )

    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            scrollState.reset()
        }
    }
    LaunchedEffect(canExploreScroll) {
        if (!canExploreScroll) {
            scrollState.reset()
        }
    }
    LaunchedEffect(selectedSubTab) {
        scrollState.reset()
    }
    LaunchedEffect(isSearchActive) {
        scrollState.reset()
    }

    RegisterKuyRefresh {
        if (postsError != null) postsRetry++
        if (accountsError != null) accountsRetry++
        scrollState.reset()
    }

    val exitActiveSearch: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        query = ""
        scrollState.reset()
        if (showBackButton) {
            onBack()
        } else {
            isSearchActive = false
        }
    }

    BackHandler(enabled = isSearchActive && !showBackButton) {
        exitActiveSearch()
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
    val feedTopPadding = statusBarTopPadding + KuyHomeTopBarHeight + SearchSubTabRowHeight
    val feedBottomPadding = navBarBottomPadding + KuyBottomNavHeight + 88.dp

    val isScrolledOverFeed = !isAtTop
    val frostedSurfaceColor = rememberKuyFrostedSurfaceColor(isScrolledOverFeed)

    val handleLikePost: (PostUiModel) -> Unit = { targetPost ->
        togglePostLike(
            post = targetPost,
            onAuthRequired = {
                notice = AppStringsProvider.get(context).feed.homeSignInToLike
            },
            onError = { notice = it },
        )
    }

    val handleSharePost: (PostUiModel) -> Unit = { targetPost ->
        val shareText = buildString {
            append("${targetPost.authorDisplayName}: ${targetPost.caption}")
            val shareImageUrl = targetPost.primaryImageUrl
            if (!shareImageUrl.isNullOrBlank()) {
                append("\n$shareImageUrl")
            }
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(
            Intent.createChooser(
                shareIntent,
                AppStringsProvider.get(context).feed.sharePostChooserTitle,
            ),
        )
    }

    val activeViewerPost = activeImageViewerPostId?.let { targetId ->
        effectivePosts.firstOrNull { it.id == targetId }
            ?.takeIf { it.effectiveImageUrls.isNotEmpty() }
    }

    val renderPostCard: @Composable (PostUiModel) -> Unit = { post ->
        HomePostCard(
            post = post,
            isLiked = currentUser?.uid != null && currentUser.uid in post.likedByIds,
            preparedImage = if (isPreview && post.effectiveImageUrls.size == 1) {
                ColorPainter(HomeBlue)
            } else {
                null
            },
            onLikeClick = { handleLikePost(post) },
            onShareClick = { handleSharePost(post) },
            onAction = { notice = it },
            onCommentClick = { activeCommentPostId = post.id },
            onAuthorClick = { openProfile(post.authorId, post.authorDisplayName) },
            onTaggedFriendClick = { uid, name -> openProfile(uid, name) },
            onImageClickAt = { pageIndex ->
                activeImageViewerPostId = post.id
                activeImageViewerInitialPage = pageIndex
            },
            onPostClick = { onOpenPostDetail(post.id) },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy),
    ) {
        if (!isSearchActive) {
            // =================================================================
            // MODE EXPLORE (Edge-to-Edge + Frosted Seragam 0.85f + Auto-Snap)
            // =================================================================
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HomeNavy)
                    .nestedScroll(scrollState.nestedScrollConnection),
            ) {
                // Lapisan 1: Feed Explore (Semua / Teks / Foto / Akun) — bersih tanpa blok saran
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = feedTopPadding,
                        bottom = feedBottomPadding,
                    ),
                ) {
                    when (selectedSubTab) {
                        SearchSubTab.SEMUA -> {
                            val bothLoading = postsLoading && accountsLoading &&
                                effectivePosts.isEmpty() && accounts.isEmpty()
                            val bothErrored = postsError != null && accountsError != null &&
                                effectivePosts.isEmpty() && accounts.isEmpty()
                            val allEmpty = exploreSections.accounts.isEmpty() &&
                                exploreSections.textPosts.isEmpty() &&
                                exploreSections.photoPosts.isEmpty()

                            when {
                                bothLoading -> item(key = "explore_all_loading") {
                                    SearchLoadingBox()
                                }
                                bothErrored -> item(key = "explore_all_error") {
                                    SearchErrorState(
                                        message = searchStrings.exploreLoadFailed,
                                        onRetry = {
                                            postsRetry++
                                            accountsRetry++
                                        },
                                    )
                                }
                                allEmpty -> item(key = "explore_all_empty") {
                                    SearchEmptyState(
                                        message = searchStrings.exploreEmpty,
                                        showReset = false,
                                        onReset = {},
                                    )
                                }
                                else -> {
                                    // Seksi 1 — Akun ("Siapa yang diikuti"), maks. 3 akun
                                    if (exploreSections.accounts.isNotEmpty()) {
                                        item(key = "explore_section_accounts_header") {
                                            SearchSectionHeader(title = searchStrings.sectionWhoToFollow)
                                        }
                                        itemsIndexed(
                                            items = exploreSections.accounts,
                                            key = { _, account -> "explore_account:${account.uid}" },
                                        ) { index, account ->
                                            SearchAccountRow(
                                                account = account,
                                                avatarColor = AccountAvatarPalette[index.mod(AccountAvatarPalette.size)],
                                                onClick = { openProfile(account.uid, account.displayName) },
                                            )
                                            if (index < exploreSections.accounts.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = 0.6.dp,
                                                    color = SearchDividerColor,
                                                    modifier = Modifier.padding(start = 74.dp),
                                                )
                                            }
                                        }
                                        if (exploreSections.hasMoreAccounts) {
                                            item(key = "explore_section_accounts_more") {
                                                SearchShowMoreRow(
                                                    onClick = {
                                                        selectedSubTab = SearchSubTab.AKUN
                                                        scrollState.reset()
                                                        coroutineScope.launch { listState.scrollToItem(0) }
                                                    },
                                                )
                                            }
                                        }
                                        item(key = "explore_section_accounts_divider") {
                                            HorizontalDivider(
                                                thickness = 0.8.dp,
                                                color = SearchDividerColor,
                                            )
                                        }
                                    }

                                    // Seksi 2 — Postingan Teks ("Sedang hangat"), maks. 3 text-only
                                    if (exploreSections.textPosts.isNotEmpty()) {
                                        item(key = "explore_section_text_header") {
                                            SearchSectionHeader(title = searchStrings.sectionWhatsHappening)
                                        }
                                        items(
                                            items = exploreSections.textPosts,
                                            key = { "explore_text_post:${it.id}" },
                                        ) { post ->
                                            renderPostCard(post)
                                        }
                                        if (exploreSections.hasMoreTextPosts) {
                                            item(key = "explore_section_text_more") {
                                                SearchShowMoreRow(
                                                    onClick = {
                                                        selectedSubTab = SearchSubTab.TEKS
                                                        scrollState.reset()
                                                        coroutineScope.launch { listState.scrollToItem(0) }
                                                    },
                                                )
                                            }
                                        }
                                        item(key = "explore_section_text_divider") {
                                            HorizontalDivider(
                                                thickness = 0.8.dp,
                                                color = SearchDividerColor,
                                            )
                                        }
                                    }

                                    // Seksi 3 — Postingan Foto ("Postingan untukmu"), khusus foto tanpa batas
                                    if (exploreSections.photoPosts.isNotEmpty()) {
                                        item(key = "explore_section_photo_header") {
                                            SearchSectionHeader(title = searchStrings.sectionPostsForYou)
                                        }
                                        items(
                                            items = exploreSections.photoPosts,
                                            key = { "explore_photo_post:${it.id}" },
                                        ) { post ->
                                            renderPostCard(post)
                                        }
                                    }
                                }
                            }
                        }

                        SearchSubTab.TEKS, SearchSubTab.FOTO -> {
                            when {
                                postsLoading && effectivePosts.isEmpty() -> item(key = "explore_posts_loading") {
                                    SearchLoadingBox()
                                }
                                postsError != null && effectivePosts.isEmpty() -> item(key = "explore_posts_error") {
                                    SearchErrorState(
                                        message = feedStrings.homeLoadPostsFailed(postsError.orEmpty()),
                                        onRetry = { postsRetry++ },
                                    )
                                }
                                explorePostsByTab.isEmpty() -> item(key = "explore_posts_empty") {
                                    SearchEmptyState(
                                        message = if (selectedSubTab == SearchSubTab.TEKS) {
                                            searchStrings.exploreTextEmpty
                                        } else {
                                            searchStrings.explorePhotoEmpty
                                        },
                                        showReset = false,
                                        onReset = {},
                                    )
                                }
                                else -> items(
                                    items = explorePostsByTab,
                                    key = { "explore_post:${it.id}" },
                                ) { post ->
                                    renderPostCard(post)
                                }
                            }
                        }

                        SearchSubTab.AKUN -> {
                            when {
                                accountsLoading && accounts.isEmpty() -> item(key = "explore_accounts_loading") {
                                    SearchLoadingBox()
                                }
                                accountsError != null && accounts.isEmpty() -> item(key = "explore_accounts_error") {
                                    SearchErrorState(
                                        message = searchStrings.loadAccountsFailed(accountsError.orEmpty()),
                                        onRetry = { accountsRetry++ },
                                    )
                                }
                                accounts.isEmpty() -> item(key = "explore_accounts_empty") {
                                    SearchEmptyState(
                                        message = searchStrings.exploreAccountsEmpty,
                                        showReset = false,
                                        onReset = {},
                                    )
                                }
                                else -> itemsIndexed(
                                    items = accounts,
                                    key = { _, account -> "explore_tab_account:${account.uid}" },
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

                // Lapisan 2: Header Atas Frosted Flat Seragam (Zero Double-Alpha & Zero Garis Belang)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                ) {
                    if (statusBarTopPadding > 0.dp) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(statusBarTopPadding)
                                .background(frostedSurfaceColor),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipToBounds(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationY = scrollState.stickySubHeaderTranslationYPx
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onSizeChanged { size ->
                                        val contentHeightPx = size.height.toFloat()
                                        if (contentHeightPx > 0f) {
                                            scrollState.updateTopBarContentHeightPx(contentHeightPx)
                                            scrollState.updateTopBarHeightPx(contentHeightPx + statusBarTopPx)
                                        }
                                    },
                            ) {
                                KuyHomeTopBar(
                                    userAvatarUrl = currentUserPhotoUrl,
                                    userDisplayName = currentUserDisplayName,
                                    unreadNotificationCount = unreadNotificationCount,
                                    isScrolledOverFeed = isScrolledOverFeed,
                                    showStreak = false,
                                    showBottomDivider = false,
                                    applyStatusBarsPadding = false,
                                    expandCenterContent = true,
                                    onProfileClick = onProfileClick,
                                    onNotificationClick = onNotificationClick,
                                    centerContent = {
                                        SearchExploreTopBarPill(
                                            onClick = {
                                                isSearchActive = true
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    },
                                )
                            }

                            SearchSubTabRow(
                                selectedSubTab = selectedSubTab,
                                onSelectSubTab = { tab ->
                                    selectedSubTab = tab
                                    scrollState.reset()
                                    coroutineScope.launch { listState.scrollToItem(0) }
                                },
                                containerColor = frostedSurfaceColor,
                                bottomDividerColor = if (isScrolledOverFeed) {
                                    KuyFrostedHairlineColor
                                } else {
                                    HomeBlue.copy(alpha = 0.5f)
                                },
                            )
                        }
                    }
                }

                // Lapisan 3: FAB `+` Oranye melayang di kanan bawah, ikut turun sinkron bersama Bottom Nav Bar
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
                                translationY = scrollState.fabTranslationYPx
                            }
                            .size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = feedStrings.createPostFabDesc,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                // Lapisan 4: Bottom Navigation Bar 5 tab dengan auto-hide + auto-snap & dark frosted seragam
                KuyBottomNavBar(
                    selectedTab = HomeNavTab.SEARCH,
                    onSelectTab = onTabSelected,
                    unreadChatCount = unreadChatCount,
                    isScrolledOverFeed = isScrolledOverFeed,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { size ->
                            scrollState.updateBottomBarHeightPx(size.height.toFloat())
                        }
                        .graphicsLayer {
                            translationY = scrollState.bottomBarTranslationYPx
                        },
                )
            }
        } else {
            // =================================================================
            // MODE PENCARIAN AKTIF ALA X (Layar Penuh: Input Auto-Focus + Batal)
            // =================================================================
            ActiveSearchOverlayContent(
                query = query,
                onQueryChange = { query = it },
                selectedSubTab = selectedSubTab,
                onSelectSubTab = { selectedSubTab = it },
                suggestions = suggestions,
                filteredPosts = activeFilteredPosts,
                filteredAccounts = activeFilteredAccounts,
                postsLoading = postsLoading,
                postsError = postsError,
                onRetryPosts = { postsRetry++ },
                accountsLoading = accountsLoading,
                accountsError = accountsError,
                onRetryAccounts = { accountsRetry++ },
                onCancel = exitActiveSearch,
                onOpenProfile = openProfile,
                renderPostCard = renderPostCard,
            )
        }

        // Overlay penampil gambar layar penuh di lapisan teratas (di luar nestedScroll & setelah BackHandler pencarian aktif)
        activeViewerPost?.let { viewerPost ->
            KuyFullscreenImageViewer(
                imageUrls = viewerPost.effectiveImageUrls,
                initialPage = activeImageViewerInitialPage,
                caption = viewerPost.caption,
                isLiked = currentUser?.uid != null && currentUser.uid in viewerPost.likedByIds,
                likesCount = viewerPost.likesCount.toInt(),
                commentsCount = viewerPost.commentsCount.toInt(),
                sharesCount = viewerPost.sharesCount.toInt(),
                onDismiss = {
                    activeImageViewerPostId = null
                    activeImageViewerInitialPage = 0
                },
                onLikeClick = { handleLikePost(viewerPost) },
                onCommentClick = {
                    activeImageViewerPostId = null
                    activeImageViewerInitialPage = 0
                    activeCommentPostId = viewerPost.id
                },
                onShareClick = { handleSharePost(viewerPost) },
            )
        }
    }

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text(commonStrings.information) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text(commonStrings.gotIt) } },
        )
    }

    CommentOverlay(
        visible = activeCommentPostId != null,
        postId = activeCommentPostId,
        onDismiss = { activeCommentPostId = null },
    )
}

@Composable
private fun ActiveSearchOverlayContent(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedSubTab: SearchSubTab,
    onSelectSubTab: (SearchSubTab) -> Unit,
    suggestions: List<String>,
    filteredPosts: List<PostUiModel>,
    filteredAccounts: List<SearchAccountItem>,
    postsLoading: Boolean,
    postsError: String?,
    onRetryPosts: () -> Unit,
    accountsLoading: Boolean,
    accountsError: String?,
    onRetryAccounts: () -> Unit,
    onCancel: () -> Unit,
    onOpenProfile: (userId: String, displayName: String) -> Unit,
    renderPostCard: @Composable (PostUiModel) -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val searchStrings = strings.search
    val feedStrings = strings.feed
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val resultListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!isPreview && query.isBlank()) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeNavy),
    ) {
        // Header bersih: Input pill auto-focus + tombol Batal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeNavy)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KuyHomeTopBarHeight)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActiveSearchPillInput(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    },
                    focusRequester = focusRequester,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onCancel)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = searchStrings.cancelButton,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
            if (query.isBlank()) {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = HomeBlue.copy(alpha = 0.5f),
                )
            }
        }

        if (query.isBlank()) {
            // Halaman Saran Pencarian Minimalis Ala X (tanpa kartu kotak biru tebal)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item(key = "active_search_prompt_hint") {
                    Text(
                        text = searchStrings.promptHint,
                        color = MutedSearchTextColor,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                items(
                    items = suggestions,
                    key = { "active_suggestion:$it" },
                ) { suggestion ->
                    val displaySuggestion = localizedPostCategoryLabel(suggestion, strings)
                    SearchMinimalSuggestionRow(
                        text = displaySuggestion,
                        onRowClick = {
                            onQueryChange(displaySuggestion)
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        onQuickFillClick = {
                            onQueryChange(displaySuggestion)
                            if (!isPreview) {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            }
                        },
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = SearchSuggestionHairlineColor,
                    )
                }
            }
        } else {
            // Hasil Pencarian Lintas 4 Tab (Semua | Teks | Foto | Akun)
            SearchSubTabRow(
                selectedSubTab = selectedSubTab,
                onSelectSubTab = { tab ->
                    onSelectSubTab(tab)
                    coroutineScope.launch { resultListState.scrollToItem(0) }
                },
                containerColor = HomeNavy,
                bottomDividerColor = HomeBlue.copy(alpha = 0.5f),
            )

            LazyColumn(
                state = resultListState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
                when (selectedSubTab) {
                    SearchSubTab.SEMUA -> {
                        val topMatchedAccounts = filteredAccounts.take(ExploreAccountLimit)
                        val hasMoreMatchedAccounts = filteredAccounts.size > ExploreAccountLimit
                        val bothLoading = postsLoading && accountsLoading &&
                            filteredPosts.isEmpty() && filteredAccounts.isEmpty()
                        val bothErrored = postsError != null && accountsError != null &&
                            filteredPosts.isEmpty() && filteredAccounts.isEmpty()
                        val nothingMatched = filteredAccounts.isEmpty() && filteredPosts.isEmpty()

                        when {
                            bothLoading -> item(key = "active_all_loading") {
                                SearchLoadingBox()
                            }
                            bothErrored -> item(key = "active_all_error") {
                                SearchErrorState(
                                    message = searchStrings.activeResultsLoadFailed,
                                    onRetry = {
                                        onRetryPosts()
                                        onRetryAccounts()
                                    },
                                )
                            }
                            nothingMatched -> item(key = "active_all_empty") {
                                SearchEmptyState(
                                    message = searchStrings.activeAllNoMatch(query.trim()),
                                    showReset = true,
                                    onReset = { onQueryChange("") },
                                )
                            }
                            else -> {
                                // Akun cocok maks. 3 + "Tampilkan lainnya" hanya bila > 3
                                if (topMatchedAccounts.isNotEmpty()) {
                                    item(key = "active_accounts_header") {
                                        SearchSectionHeader(title = searchStrings.tabAccounts)
                                    }
                                    itemsIndexed(
                                        items = topMatchedAccounts,
                                        key = { _, account -> "active_all_account:${account.uid}" },
                                    ) { index, account ->
                                        SearchAccountRow(
                                            account = account,
                                            avatarColor = AccountAvatarPalette[index.mod(AccountAvatarPalette.size)],
                                            onClick = { onOpenProfile(account.uid, account.displayName) },
                                        )
                                        if (index < topMatchedAccounts.lastIndex) {
                                            HorizontalDivider(
                                                thickness = 0.6.dp,
                                                color = SearchDividerColor,
                                                modifier = Modifier.padding(start = 74.dp),
                                            )
                                        }
                                    }
                                    if (hasMoreMatchedAccounts) {
                                        item(key = "active_accounts_more") {
                                            SearchShowMoreRow(
                                                onClick = {
                                                    onSelectSubTab(SearchSubTab.AKUN)
                                                    coroutineScope.launch { resultListState.scrollToItem(0) }
                                                },
                                            )
                                        }
                                    }
                                    if (filteredPosts.isNotEmpty()) {
                                        item(key = "active_accounts_divider") {
                                            HorizontalDivider(
                                                thickness = 0.8.dp,
                                                color = SearchDividerColor,
                                            )
                                        }
                                    }
                                }

                                // Seluruh postingan cocok (campuran teks & foto tanpa batas 3)
                                items(
                                    items = filteredPosts,
                                    key = { "active_all_post:${it.id}" },
                                ) { post ->
                                    renderPostCard(post)
                                }
                            }
                        }
                    }

                    SearchSubTab.TEKS, SearchSubTab.FOTO -> {
                        when {
                            postsLoading && filteredPosts.isEmpty() -> item(key = "active_posts_loading") {
                                SearchLoadingBox()
                            }
                            postsError != null && filteredPosts.isEmpty() -> item(key = "active_posts_error") {
                                SearchErrorState(
                                    message = feedStrings.homeLoadPostsFailed(postsError),
                                    onRetry = onRetryPosts,
                                )
                            }
                            filteredPosts.isEmpty() -> item(key = "active_posts_empty") {
                                val trimmedQuery = query.trim()
                                SearchEmptyState(
                                    message = if (selectedSubTab == SearchSubTab.TEKS) {
                                        searchStrings.activeTextNoMatch(trimmedQuery)
                                    } else {
                                        searchStrings.activePhotoNoMatch(trimmedQuery)
                                    },
                                    showReset = true,
                                    onReset = { onQueryChange("") },
                                )
                            }
                            else -> items(
                                items = filteredPosts,
                                key = { "active_tab_post:${it.id}" },
                            ) { post ->
                                renderPostCard(post)
                            }
                        }
                    }

                    SearchSubTab.AKUN -> {
                        when {
                            accountsLoading && filteredAccounts.isEmpty() -> item(key = "active_accounts_loading") {
                                SearchLoadingBox()
                            }
                            accountsError != null && filteredAccounts.isEmpty() -> item(key = "active_accounts_error") {
                                SearchErrorState(
                                    message = searchStrings.loadAccountsFailed(accountsError),
                                    onRetry = onRetryAccounts,
                                )
                            }
                            filteredAccounts.isEmpty() -> item(key = "active_accounts_empty") {
                                SearchEmptyState(
                                    message = searchStrings.activeAccountsNoMatch(query.trim()),
                                    showReset = true,
                                    onReset = { onQueryChange("") },
                                )
                            }
                            else -> itemsIndexed(
                                items = filteredAccounts,
                                key = { _, account -> "active_tab_account:${account.uid}" },
                            ) { index, account ->
                                SearchAccountRow(
                                    account = account,
                                    avatarColor = AccountAvatarPalette[index.mod(AccountAvatarPalette.size)],
                                    onClick = { onOpenProfile(account.uid, account.displayName) },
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
        }
    }
}

@Composable
private fun SearchExploreTopBarPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchStrings = LocalAppStrings.current.search
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(SearchPillBgColor)
            .border(0.8.dp, SearchPillBorderColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = searchStrings.searchIconDesc,
            tint = MutedSearchTextColor,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = searchStrings.placeholder,
            color = MutedSearchTextColor,
            fontFamily = Poppins,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ActiveSearchPillInput(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val searchStrings = LocalAppStrings.current.search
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
            contentDescription = searchStrings.searchIconDesc,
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
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = searchStrings.placeholder,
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
                        onClickLabel = searchStrings.clearSearchDesc,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = searchStrings.clearSearchDesc,
                    tint = MutedSearchTextColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchMinimalSuggestionRow(
    text: String,
    onRowClick: () -> Unit,
    onQuickFillClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchStrings = LocalAppStrings.current.search
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onRowClick)
            .padding(start = 16.dp, end = 8.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MutedSearchTextColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = text,
            color = Color.White,
            fontFamily = Poppins,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = searchStrings.quickFillSuggestionLabel(text),
                    onClick = onQuickFillClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.NorthWest,
                contentDescription = searchStrings.quickFillSuggestionDesc,
                tint = MutedSearchTextColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SearchSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        color = Color.White,
        fontFamily = Poppins,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun SearchShowMoreRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchStrings = LocalAppStrings.current.search
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = searchStrings.showMore,
            color = HomeOrange,
            fontFamily = Poppins,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun SearchSubTabRow(
    selectedSubTab: SearchSubTab,
    onSelectSubTab: (SearchSubTab) -> Unit,
    containerColor: Color,
    bottomDividerColor: Color,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(SearchSubTabRowHeight)
            .background(containerColor),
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
                        text = tab.localizedLabel(strings),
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
        HorizontalDivider(thickness = 0.8.dp, color = bottomDividerColor)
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
private fun SearchLoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = HomeOrange)
    }
}

@Composable
private fun SearchErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val commonStrings = LocalAppStrings.current.common
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = HomeText,
            fontFamily = Poppins,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        TextButton(onClick = onRetry) {
            Text(commonStrings.retry, color = HomeOrange, fontFamily = Poppins)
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
    val searchStrings = LocalAppStrings.current.search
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
                Text(searchStrings.resetSearchButton, color = HomeOrange, fontFamily = Poppins)
            }
        }
    }
}

@Preview(name = "Search Explore Ala X - Semua (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchSemuaTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        SearchPostScreen(
            onBack = {},
            initialSubTab = SearchSubTab.SEMUA,
            initialSearchActive = false,
            unreadNotificationCount = 3,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Search Explore - All 3 Sections (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchSemuaTabEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        SearchPostScreen(
            onBack = {},
            initialSubTab = SearchSubTab.SEMUA,
            initialSearchActive = false,
            unreadNotificationCount = 3,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "Search Ala X - Akun (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchAkunTabPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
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

@Preview(name = "Search Ala X - Layar Pencarian Aktif (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchActiveOverlayPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        SearchPostScreen(
            onBack = {},
            initialQuery = "",
            initialSearchActive = true,
            unreadNotificationCount = 2,
            unreadChatCount = 1,
        )
    }
}

@Preview(name = "Search Active Overlay (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchActiveOverlayEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        SearchPostScreen(
            onBack = {},
            initialQuery = "",
            initialSearchActive = true,
            unreadNotificationCount = 2,
            unreadChatCount = 1,
        )
    }
}
