package com.example.olahragakuy.pages.profile.user

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

private val FollowListSearchBg = Color(0xFF132941)
private val FollowListDivider = HomeBlue.copy(alpha = 0.58f)
private val FollowListMutedText = Color(0xFFA3B4C8)
private val FollowListFollowingBg = Color(0xFF17324E)
private val FollowListFollowingBorder = Color(0xFF395D82)
private val FollowListYouBadgeBg = Color(0xFF1A3754)
private val FollowListYouBadgeBorder = Color(0xFF3B6086)

/** Tab daftar hubungan sosial pada [FollowListScreen]. */
enum class FollowListTab(val routeArg: String) {
    FOLLOWERS("followers"),
    FOLLOWING("following"),
}

/** Mem-parsing argumen rute tab secara case-insensitive dengan fallback aman ke [FollowListTab.FOLLOWERS]. */
fun parseFollowListTab(raw: String?): FollowListTab {
    return when (raw?.trim()?.lowercase(Locale.ROOT)) {
        FollowListTab.FOLLOWING.routeArg -> FollowListTab.FOLLOWING
        else -> FollowListTab.FOLLOWERS
    }
}

/** Ringkasan akun untuk satu baris di daftar Pengikut / Mengikuti. */
data class FollowListAccount(
    val uid: String,
    val displayName: String,
    val username: String,
    val photoUrl: String? = null,
    val createdAtMillis: Long = 0L,
)

/**
 * Membangun [FollowListAccount] ternormalisasi dari field mentah dokumen subkoleksi
 * `users/{uid}/followers` atau `users/{uid}/following`.
 */
internal fun buildFollowListAccount(
    uid: String,
    rawDisplayName: String? = null,
    rawName: String? = null,
    rawUsername: String? = null,
    rawPhotoUrl: String? = null,
    createdAtMillis: Long = 0L,
    fallbackDisplayName: String = "Pengguna",
): FollowListAccount? {
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) return null
    val safeFallback = normalizeDisplayName(fallbackDisplayName).ifEmpty { "Pengguna" }
    val normalizedUsernameRaw = rawUsername?.trim().orEmpty()
    val resolvedDisplayName = normalizeDisplayName(rawDisplayName.orEmpty())
        .ifEmpty { normalizeDisplayName(rawName.orEmpty()) }
        .ifEmpty { normalizeDisplayName(normalizedUsernameRaw.removePrefix("@")) }
        .ifEmpty { safeFallback }
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = normalizedUsernameRaw.takeIf { it.isNotEmpty() },
        rawDisplayName = resolvedDisplayName,
    )
    val resolvedPhotoUrl = rawPhotoUrl?.trim()?.takeIf { it.isNotEmpty() }
    return FollowListAccount(
        uid = cleanUid,
        displayName = resolvedDisplayName,
        username = resolvedUsername,
        photoUrl = resolvedPhotoUrl,
        createdAtMillis = createdAtMillis.coerceAtLeast(0L),
    )
}

private fun DocumentSnapshot.toFollowListAccount(fallbackDisplayName: String): FollowListAccount? {
    val uid = getString("uid")?.trim()?.takeIf { it.isNotEmpty() } ?: id.trim()
    val rawPhoto = listOf("photoUrl", "avatarUrl")
        .firstNotNullOfOrNull { key -> getString(key)?.trim()?.takeIf { it.isNotEmpty() } }
    val createdAtMillis = getTimestamp("createdAt")?.toDate()?.time
        ?: getLong("createdAtMillis")
        ?: 0L
    return buildFollowListAccount(
        uid = uid,
        rawDisplayName = getString("displayName"),
        rawName = getString("name"),
        rawUsername = getString("usernameLower")?.takeIf { it.isNotBlank() } ?: getString("username"),
        rawPhotoUrl = rawPhoto,
        createdAtMillis = createdAtMillis,
        fallbackDisplayName = fallbackDisplayName,
    )
}

/**
 * Menormalkan dan menghidrasi daftar akun dengan profil terbaru dari [LiveUserProfileCache]
 * tanpa memicu query Firestore tambahan.
 */
internal fun hydrateFollowListAccounts(
    accounts: List<FollowListAccount>,
    liveProfiles: Map<String, LiveAuthorProfile>,
    fallbackDisplayName: String = "Pengguna",
): List<FollowListAccount> {
    val safeFallback = normalizeDisplayName(fallbackDisplayName).ifEmpty { "Pengguna" }
    return accounts.mapNotNull { account ->
        val cleanUid = account.uid.trim()
        if (cleanUid.isEmpty()) return@mapNotNull null
        val live = liveProfiles[cleanUid]
        val liveDisplay = live?.displayName?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        val baseDisplay = normalizeDisplayName(account.displayName)
            .ifEmpty { normalizeDisplayName(account.username.removePrefix("@")) }
            .ifEmpty { safeFallback }
        val resolvedDisplayName = liveDisplay ?: baseDisplay
        val liveUsername = live?.username?.trim()?.takeIf { it.isNotEmpty() }
        val resolvedUsername = resolveSafeUsernameFallback(
            rawUsername = liveUsername ?: account.username.trim().takeIf { it.isNotEmpty() },
            rawDisplayName = resolvedDisplayName,
        )
        val livePhoto = live?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
        val resolvedPhoto = livePhoto ?: account.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
        account.copy(
            uid = cleanUid,
            displayName = resolvedDisplayName,
            username = resolvedUsername,
            photoUrl = resolvedPhoto,
            createdAtMillis = account.createdAtMillis.coerceAtLeast(0L),
        )
    }
}

/**
 * Deduplikasi per UID dan pengurutan deterministik di klien:
 * `createdAtMillis` terbaru dulu, lalu alfabetis `displayName`, `username`, dan `uid`.
 */
internal fun sortFollowListAccounts(accounts: List<FollowListAccount>): List<FollowListAccount> {
    val dedupedByUid = LinkedHashMap<String, FollowListAccount>(accounts.size)
    accounts.forEach { raw ->
        val cleanUid = raw.uid.trim()
        if (cleanUid.isEmpty()) return@forEach
        val candidate = if (cleanUid == raw.uid) raw else raw.copy(uid = cleanUid)
        val existing = dedupedByUid[cleanUid]
        if (existing == null || candidate.createdAtMillis > existing.createdAtMillis) {
            dedupedByUid[cleanUid] = candidate
        }
    }
    return dedupedByUid.values.sortedWith(
        compareByDescending<FollowListAccount> { it.createdAtMillis }
            .thenBy { it.displayName.lowercase(Locale.ROOT) }
            .thenBy { normalizeUsername(it.username) }
            .thenBy { it.uid },
    )
}

/**
 * Filter pencarian lokal (0 query Firestore) yang mencocokkan `displayName` maupun `@username`
 * secara case-insensitive, mendukung query dengan atau tanpa awalan `@`.
 */
internal fun filterFollowAccounts(
    accounts: List<FollowListAccount>,
    query: String,
): List<FollowListAccount> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return accounts
    val normalizedQuery = trimmed.lowercase(Locale.ROOT)
    val handleQuery = normalizedQuery.removePrefix("@").trim()
    return accounts.filter { account ->
        val displayLower = account.displayName.lowercase(Locale.ROOT)
        val cleanUsername = account.username.trim().removePrefix("@").lowercase(Locale.ROOT)
        val formattedHandle = formatUsernameHandle(account.username, account.displayName)
            .lowercase(Locale.ROOT)
        displayLower.contains(normalizedQuery) ||
            cleanUsername.contains(normalizedQuery) ||
            (handleQuery.isNotEmpty() && cleanUsername.contains(handleQuery)) ||
            formattedHandle.contains(normalizedQuery)
    }
}

/** Menentukan judul Top Bar bersih: `@username` atau fallback Display Name pemilik profil. */
internal fun resolveFollowListTopBarTitle(
    profileUsername: String,
    profileDisplayName: String,
    fallbackDisplayName: String = "Pengguna",
): String {
    val cleanUsername = normalizeUsername(profileUsername)
    if (cleanUsername.isNotEmpty()) {
        return "@$cleanUsername"
    }
    return normalizeDisplayName(profileDisplayName)
        .ifEmpty { normalizeDisplayName(fallbackDisplayName).ifEmpty { "Pengguna" } }
}

/**
 * Layar Daftar Pengikut & Mengikuti ala Instagram (`follow_list/{userId}/{tab}`).
 * Membaca subkoleksi `users/{targetUserId}/followers` dan `users/{targetUserId}/following`
 * tanpa composite index baru, menghidrasi profil dari [LiveUserProfileCache], dan menyediakan
 * pencarian lokal serta tombol aksi `Ikuti` / `Mengikuti` inline berbasis 1 listener following user login.
 */
@Composable
fun FollowListScreen(
    targetUserId: String,
    profileDisplayName: String,
    profileUsername: String,
    initialTab: FollowListTab = FollowListTab.FOLLOWERS,
    onBack: () -> Unit,
    onUserClick: (uid: String, displayName: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val currentLanguage by rememberUpdatedState(language)
    val profileStrings = LocalAppStrings.current.profile
    val currentDefaultName by rememberUpdatedState(profileStrings.defaultUserName)
    val refreshRegistry = LocalKuyRefresh.current

    val cleanTargetUid = targetUserId.trim()
    val currentUser = remember(isPreview) {
        if (isPreview) {
            null
        } else {
            runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        }
    }

    var selectedTab by rememberSaveable(cleanTargetUid, initialTab) { mutableStateOf(initialTab) }
    var searchQuery by rememberSaveable(cleanTargetUid) { mutableStateOf("") }
    var rawFollowers by remember(cleanTargetUid) { mutableStateOf<List<FollowListAccount>>(emptyList()) }
    var rawFollowing by remember(cleanTargetUid) { mutableStateOf<List<FollowListAccount>>(emptyList()) }
    var followersLoading by remember(cleanTargetUid, isPreview) { mutableStateOf(!isPreview && cleanTargetUid.isNotEmpty()) }
    var followingLoading by remember(cleanTargetUid, isPreview) { mutableStateOf(!isPreview && cleanTargetUid.isNotEmpty()) }
    var followersError by remember(cleanTargetUid) { mutableStateOf(false) }
    var followingError by remember(cleanTargetUid) { mutableStateOf(false) }
    var currentUserFollowingUids by remember(currentUser?.uid) { mutableStateOf<Set<String>>(emptySet()) }
    var inFlightFollowUids by remember(currentUser?.uid) { mutableStateOf<Set<String>>(emptySet()) }
    var retryTick by remember(cleanTargetUid) { mutableIntStateOf(0) }

    DisposableEffect(cleanTargetUid, currentUser?.uid, retryTick, isPreview) {
        if (isPreview) {
            followersLoading = false
            followingLoading = false
            onDispose { }
        } else if (cleanTargetUid.isEmpty()) {
            followersLoading = false
            followingLoading = false
            followersError = true
            followingError = true
            onDispose { }
        } else {
            val db = FirebaseFirestore.getInstance()
            val registrations = mutableListOf<ListenerRegistration>()
            followersLoading = rawFollowers.isEmpty()
            followingLoading = rawFollowing.isEmpty()
            followersError = false
            followingError = false

            registrations += db.collection("users")
                .document(cleanTargetUid)
                .collection("followers")
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                    followersLoading = false
                    if (error != null) {
                        followersError = true
                    } else if (snapshot != null) {
                        followersError = false
                        val parsed = snapshot.documents.mapNotNull { doc ->
                            doc.toFollowListAccount(currentDefaultName)
                        }
                        rawFollowers = parsed
                        val uids = parsed.map { it.uid }
                        if (uids.isNotEmpty()) {
                            LiveUserProfileCache.ensureLoaded(uids, db = db)
                        }
                    }
                }

            registrations += db.collection("users")
                .document(cleanTargetUid)
                .collection("following")
                .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                    followingLoading = false
                    if (error != null) {
                        followingError = true
                    } else if (snapshot != null) {
                        followingError = false
                        val parsed = snapshot.documents.mapNotNull { doc ->
                            doc.toFollowListAccount(currentDefaultName)
                        }
                        rawFollowing = parsed
                        val uids = parsed.map { it.uid }
                        if (uids.isNotEmpty()) {
                            LiveUserProfileCache.ensureLoaded(uids, db = db)
                        }
                    }
                }

            val loggedInUid = currentUser?.uid?.trim().orEmpty()
            if (loggedInUid.isNotEmpty()) {
                registrations += db.collection("users")
                    .document(loggedInUid)
                    .collection("following")
                    .addRefreshableSnapshotListener(refreshRegistry) { snapshot, _ ->
                        if (snapshot != null) {
                            currentUserFollowingUids = snapshot.documents
                                .mapNotNull { doc ->
                                    doc.getString("uid")?.trim()?.takeIf { it.isNotEmpty() }
                                        ?: doc.id.trim().takeIf { it.isNotEmpty() }
                                }
                                .toSet()
                        }
                    }
            }

            onDispose {
                registrations.forEach { it.remove() }
            }
        }
    }

    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()
    val followers = remember(rawFollowers, liveProfiles, profileStrings.defaultUserName) {
        sortFollowListAccounts(
            hydrateFollowListAccounts(
                accounts = rawFollowers,
                liveProfiles = liveProfiles,
                fallbackDisplayName = profileStrings.defaultUserName,
            ),
        )
    }
    val following = remember(rawFollowing, liveProfiles, profileStrings.defaultUserName) {
        sortFollowListAccounts(
            hydrateFollowListAccounts(
                accounts = rawFollowing,
                liveProfiles = liveProfiles,
                fallbackDisplayName = profileStrings.defaultUserName,
            ),
        )
    }

    val topBarTitle = remember(profileUsername, profileDisplayName, profileStrings.defaultUserName) {
        resolveFollowListTopBarTitle(
            profileUsername = profileUsername,
            profileDisplayName = profileDisplayName,
            fallbackDisplayName = profileStrings.defaultUserName,
        )
    }

    val handleToggleFollowAccount: (FollowListAccount) -> Unit = { account ->
        if (!isPreview) {
            val user = currentUser
            if (user == null) {
                Toast.makeText(
                    context,
                    AppStringsProvider.get(context).profile.signInToFollowError,
                    Toast.LENGTH_SHORT,
                ).show()
            } else if (account.uid != user.uid && account.uid !in inFlightFollowUids) {
                val currentlyFollowing = account.uid in currentUserFollowingUids
                inFlightFollowUids = inFlightFollowUids + account.uid
                toggleFollowUser(
                    currentUser = user,
                    targetUid = account.uid,
                    targetUsername = account.username,
                    targetDisplayName = account.displayName,
                    targetPhotoUrl = account.photoUrl,
                    currentlyFollowing = currentlyFollowing,
                    language = currentLanguage,
                    onSuccess = { isNowFollowing ->
                        inFlightFollowUids = inFlightFollowUids - account.uid
                        currentUserFollowingUids = if (isNowFollowing) {
                            currentUserFollowingUids + account.uid
                        } else {
                            currentUserFollowingUids - account.uid
                        }
                    },
                    onError = { errorMessage ->
                        inFlightFollowUids = inFlightFollowUids - account.uid
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }
    }

    FollowListContent(
        topBarTitle = topBarTitle,
        selectedTab = selectedTab,
        onSelectTab = { selectedTab = it },
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        followers = followers,
        following = following,
        followersLoading = followersLoading,
        followingLoading = followingLoading,
        followersError = followersError,
        followingError = followingError,
        currentUserUid = currentUser?.uid,
        currentUserFollowingUids = currentUserFollowingUids,
        inFlightFollowUids = inFlightFollowUids,
        onBack = onBack,
        onRetry = { retryTick++ },
        onUserClick = onUserClick,
        onToggleFollowAccount = handleToggleFollowAccount,
        modifier = modifier,
    )
}

@Composable
internal fun FollowListContent(
    topBarTitle: String,
    selectedTab: FollowListTab,
    onSelectTab: (FollowListTab) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    followers: List<FollowListAccount>,
    following: List<FollowListAccount>,
    followersLoading: Boolean = false,
    followingLoading: Boolean = false,
    followersError: Boolean = false,
    followingError: Boolean = false,
    currentUserUid: String? = null,
    currentUserFollowingUids: Set<String> = emptySet(),
    inFlightFollowUids: Set<String> = emptySet(),
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {},
    onUserClick: (uid: String, displayName: String) -> Unit = { _, _ -> },
    onToggleFollowAccount: (FollowListAccount) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val profileStrings = strings.profile
    val commonStrings = strings.common

    val followersListState = rememberLazyListState()
    val followingListState = rememberLazyListState()
    val activeListState = if (selectedTab == FollowListTab.FOLLOWERS) {
        followersListState
    } else {
        followingListState
    }

    val activeRawList = if (selectedTab == FollowListTab.FOLLOWERS) followers else following
    val activeLoading = if (selectedTab == FollowListTab.FOLLOWERS) followersLoading else followingLoading
    val activeError = if (selectedTab == FollowListTab.FOLLOWERS) followersError else followingError
    val filteredAccounts = remember(activeRawList, searchQuery) {
        filterFollowAccounts(activeRawList, searchQuery)
    }

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            KuySubScreenTopBar(
                title = topBarTitle,
                onBackClick = onBack,
                showDivider = false,
                applyStatusBarsPadding = !isPreview,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (isPreview) Modifier else Modifier.navigationBarsPadding()),
        ) {
            // 2 Tab: Pengikut | Mengikuti
            FollowListTabRow(
                selectedTab = selectedTab,
                followersLabel = profileStrings.statFollowersLabel,
                followingLabel = profileStrings.statFollowingLabel,
                followersCount = followers.size.takeIf { !followersLoading && !followersError },
                followingCount = following.size.takeIf { !followingLoading && !followingError },
                onSelectTab = onSelectTab,
            )

            // Kolom Pencarian Lokal (0 query Firestore)
            FollowListSearchBar(
                query = searchQuery,
                placeholder = profileStrings.followListSearchPlaceholder,
                searchDesc = profileStrings.followListSearchDesc,
                clearDesc = profileStrings.followListResetSearch,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )

            when {
                activeLoading && activeRawList.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HomeOrange)
                    }
                }
                activeError && activeRawList.isEmpty() -> {
                    FollowListStatusState(
                        icon = Icons.Rounded.Groups,
                        message = profileStrings.followListLoadError,
                        actionLabel = commonStrings.retry,
                        onAction = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
                activeRawList.isEmpty() -> {
                    val emptyMessage = if (selectedTab == FollowListTab.FOLLOWERS) {
                        profileStrings.emptyFollowersMessage
                    } else {
                        profileStrings.emptyFollowingMessage
                    }
                    FollowListStatusState(
                        icon = Icons.Rounded.Groups,
                        message = emptyMessage,
                        actionLabel = null,
                        onAction = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
                filteredAccounts.isEmpty() && searchQuery.isNotBlank() -> {
                    FollowListStatusState(
                        icon = Icons.Rounded.SearchOff,
                        message = profileStrings.followListEmptySearch(searchQuery),
                        actionLabel = profileStrings.followListResetSearch,
                        onAction = { onSearchQueryChange("") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
                else -> {
                    LazyColumn(
                        state = activeListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                    ) {
                        items(
                            items = filteredAccounts,
                            key = { account -> "${selectedTab.routeArg}:${account.uid}" },
                        ) { account ->
                            val isSelf = currentUserUid != null && account.uid == currentUserUid
                            val isFollowingAccount = account.uid in currentUserFollowingUids
                            val isBusy = account.uid in inFlightFollowUids
                            FollowAccountRow(
                                account = account,
                                isSelf = isSelf,
                                showFollowAction = currentUserUid != null && !isSelf,
                                isFollowing = isFollowingAccount,
                                isBusy = isBusy,
                                youBadgeLabel = profileStrings.followListYouBadge,
                                followLabel = profileStrings.followButton,
                                followingLabel = profileStrings.followingButton,
                                onRowClick = { onUserClick(account.uid, account.displayName) },
                                onToggleFollow = { onToggleFollowAccount(account) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowListTabRow(
    selectedTab: FollowListTab,
    followersLabel: String,
    followingLabel: String,
    followersCount: Int?,
    followingCount: Int?,
    onSelectTab: (FollowListTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            FollowListTabItem(
                label = followersLabel,
                count = followersCount,
                selected = selectedTab == FollowListTab.FOLLOWERS,
                onClick = { onSelectTab(FollowListTab.FOLLOWERS) },
                modifier = Modifier.weight(1f),
            )
            FollowListTabItem(
                label = followingLabel,
                count = followingCount,
                selected = selectedTab == FollowListTab.FOLLOWING,
                onClick = { onSelectTab(FollowListTab.FOLLOWING) },
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(
            thickness = 0.8.dp,
            color = FollowListDivider,
        )
    }
}

@Composable
private fun FollowListTabItem(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else FollowListMutedText,
                fontFamily = Poppins,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (count != null) {
                Text(
                    text = count.toString(),
                    color = if (selected) HomeOrange else FollowListMutedText.copy(alpha = 0.82f),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(2.5.dp)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                .background(if (selected) HomeOrange else Color.Transparent),
        )
    }
}

@Composable
private fun FollowListSearchBar(
    query: String,
    placeholder: String,
    searchDesc: String,
    clearDesc: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FollowListSearchBg)
            .border(1.dp, FollowListDivider, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = searchDesc,
            tint = FollowListMutedText,
            modifier = Modifier.size(19.dp),
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = FollowListMutedText.copy(alpha = 0.78f),
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(HomeOrange),
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(HomeBlue.copy(alpha = 0.55f))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = clearDesc,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = clearDesc,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun FollowAccountRow(
    account: FollowListAccount,
    isSelf: Boolean,
    showFollowAction: Boolean,
    isFollowing: Boolean,
    isBusy: Boolean,
    youBadgeLabel: String,
    followLabel: String,
    followingLabel: String,
    onRowClick: () -> Unit,
    onToggleFollow: () -> Unit,
) {
    val handle = remember(account.username, account.displayName) {
        formatUsernameHandle(account.username, account.displayName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KuyUserAvatar(
            name = account.displayName,
            size = 46.dp,
            fontSize = 16.sp,
            photoUrl = account.photoUrl,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = account.displayName,
                color = Color.White,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                lineHeight = 19.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = handle,
                color = FollowListMutedText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isSelf) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = FollowListYouBadgeBg,
                border = BorderStroke(1.dp, FollowListYouBadgeBorder),
            ) {
                Text(
                    text = youBadgeLabel,
                    color = Color(0xFFD6E3F0),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        } else if (showFollowAction) {
            if (isFollowing) {
                OutlinedButton(
                    onClick = onToggleFollow,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, FollowListFollowingBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = FollowListFollowingBg,
                        contentColor = Color.White,
                        disabledContainerColor = FollowListFollowingBg.copy(alpha = 0.65f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f),
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .widthIn(min = 96.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = followingLabel,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onToggleFollow,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeOrange,
                        contentColor = Color.White,
                        disabledContainerColor = HomeOrange.copy(alpha = 0.6f),
                        disabledContentColor = Color.White.copy(alpha = 0.85f),
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .widthIn(min = 96.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = followLabel,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowListStatusState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = FollowListMutedText.copy(alpha = 0.72f),
            modifier = Modifier.size(44.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            color = FollowListMutedText,
            fontFamily = Poppins,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.85f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = HomeOrange,
                ),
            ) {
                Text(
                    text = actionLabel,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

private val SampleFollowAccounts = listOf(
    FollowListAccount(
        uid = "uid_me",
        displayName = "Raka Pratama",
        username = "raka.lari",
        createdAtMillis = 4000L,
    ),
    FollowListAccount(
        uid = "uid_sinta",
        displayName = "Sinta Dewi",
        username = "sintadewi.fit",
        createdAtMillis = 3000L,
    ),
    FollowListAccount(
        uid = "uid_budi",
        displayName = "Budi Santoso",
        username = "budi_jogging",
        createdAtMillis = 2000L,
    ),
    FollowListAccount(
        uid = "uid_nadia",
        displayName = "Nadia Putri",
        username = "nadia.yoga",
        createdAtMillis = 1000L,
    ),
)

@Preview(name = "Follow List (ID)", showBackground = true, showSystemUi = true)
@Composable
private fun FollowListScreenIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        FollowListContent(
            topBarTitle = "@pecinta.jogging",
            selectedTab = FollowListTab.FOLLOWERS,
            onSelectTab = {},
            searchQuery = "",
            onSearchQueryChange = {},
            followers = SampleFollowAccounts,
            following = SampleFollowAccounts.drop(1),
            currentUserUid = "uid_me",
            currentUserFollowingUids = setOf("uid_sinta", "uid_nadia"),
        )
    }
}

@Preview(name = "Follow List (EN)", showBackground = true, showSystemUi = true)
@Composable
private fun FollowListScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        FollowListContent(
            topBarTitle = "@morning.runner",
            selectedTab = FollowListTab.FOLLOWING,
            onSelectTab = {},
            searchQuery = "",
            onSearchQueryChange = {},
            followers = SampleFollowAccounts,
            following = SampleFollowAccounts,
            currentUserUid = "uid_me",
            currentUserFollowingUids = setOf("uid_sinta"),
        )
    }
}
