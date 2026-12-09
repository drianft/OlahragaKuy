package com.example.olahragakuy.pages.posts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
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

private val MutedHandleColor = Color(0xFF9EB0C7)

/** Akun yang diikuti pengguna dan dapat ditandai pada postingan. */
data class FollowingFriend(
    val uid: String,
    val displayName: String,
    val photoUrl: String? = null,
    val username: String = "",
)

/** Membaca dokumen `users/{uid}/following/{friendId}` atau `users/{uid}` secara toleran. */
fun followingFriendFrom(
    documentId: String,
    data: Map<String, Any?>,
    language: AppLanguage = AppLanguage.ID,
): FollowingFriend? {
    val uid = (data["uid"] as? String)?.takeIf { it.isNotBlank() } ?: documentId.takeIf { it.isNotBlank() }
    uid ?: return null
    val name = listOf("displayName", "name", "username")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
        ?: AppStringsProvider.get(language).commonDefaultUserName
    val photo = listOf("photoUrl", "avatarUrl")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.takeIf { it.isNotBlank() } }
    val rawUsername = listOf("usernameLower", "username")
        .firstNotNullOfOrNull { key -> (data[key] as? String)?.trim()?.takeIf { it.isNotEmpty() } }
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = rawUsername,
        rawDisplayName = name,
    )
    return FollowingFriend(
        uid = uid,
        displayName = name,
        photoUrl = photo,
        username = resolvedUsername,
    )
}

/** Mengurutkan teman berdasarkan nama dan membuang uid ganda. */
fun sortFollowingFriends(friends: List<FollowingFriend>): List<FollowingFriend> =
    friends.distinctBy { it.uid }.sortedBy { it.displayName.lowercase() }

/** Mencocokkan query pencarian terhadap Display Name atau @username secara case-insensitive. */
fun matchesTagFriendQuery(friend: FollowingFriend, query: String): Boolean {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return true
    val lowerQuery = trimmed.lowercase()
    val normalizedHandleQuery = normalizeUsername(trimmed)
    val effectiveUsername = resolveSafeUsernameFallback(
        rawUsername = friend.username.takeIf { it.isNotBlank() },
        rawDisplayName = friend.displayName,
    )
    val handleWithAt = "@$effectiveUsername"
    val matchesDisplayName = friend.displayName.lowercase().contains(lowerQuery)
    val matchesUsername =
        (normalizedHandleQuery.isNotEmpty() && effectiveUsername.contains(normalizedHandleQuery)) ||
            handleWithAt.contains(lowerQuery)
    return matchesDisplayName || matchesUsername
}

/** Memfilter daftar teman berdasarkan query Display Name atau @username. */
fun filterTagFriends(friends: List<FollowingFriend>, query: String): List<FollowingFriend> {
    if (query.isBlank()) return friends
    return friends.filter { matchesTagFriendQuery(it, query) }
}

/** Menambah atau menghapus teman dari daftar tanda. */
fun toggleTaggedFriend(selected: List<FollowingFriend>, friend: FollowingFriend): List<FollowingFriend> =
    if (selected.any { it.uid == friend.uid }) selected.filterNot { it.uid == friend.uid }
    else selected + friend

/** Field Firestore untuk postingan; kosong bila tidak ada teman yang ditandai. */
fun taggedFriendsFields(selected: List<FollowingFriend>): Map<String, Any> {
    if (selected.isEmpty()) return emptyMap()
    return mapOf(
        "taggedFriendIds" to selected.map { it.uid },
        "taggedFriends" to selected.map { mapOf("uid" to it.uid, "displayName" to it.displayName) },
    )
}

/** Membaca nama teman yang ditandai dari dokumen postingan (kompatibel dengan post lama). */
fun taggedFriendNamesFrom(raw: Any?): List<String> =
    (raw as? List<*>).orEmpty().mapNotNull { item ->
        ((item as? Map<*, *>)?.get("displayName") as? String)?.trim()?.takeIf { it.isNotEmpty() }
    }

/** Membaca daftar teman yang ditandai beserta UID dari dokumen postingan. */
fun taggedFriendsFrom(raw: Any?): List<FollowingFriend> =
    (raw as? List<*>).orEmpty().mapNotNull { item ->
        val map = item as? Map<*, *> ?: return@mapNotNull null
        val uid = (map["uid"] as? String)?.trim().orEmpty()
        val name = (map["displayName"] as? String)?.trim().orEmpty()
        if (uid.isNotEmpty() && name.isNotEmpty()) {
            val rawUsername = (map["username"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            FollowingFriend(
                uid = uid,
                displayName = name,
                username = rawUsername?.let { resolveSafeUsernameFallback(it, name) }.orEmpty(),
            )
        } else {
            null
        }
    }.distinctBy { it.uid }

val TaggedFriendsSaver: Saver<List<FollowingFriend>, Any> = listSaver(
    save = { friends ->
        friends.flatMap { listOf(it.uid, it.displayName, it.photoUrl.orEmpty(), it.username) }
    },
    restore = { values ->
        values.chunked(4).mapNotNull { chunk ->
            if (chunk.size < 4) null
            else FollowingFriend(
                uid = chunk[0],
                displayName = chunk[1],
                photoUrl = chunk[2].takeIf { it.isNotEmpty() },
                username = chunk[3],
            )
        }
    },
)

private val SampleFriends = listOf(
    FollowingFriend("sample-1", "Budi Siregar", username = "budi_lari"),
    FollowingFriend("sample-2", "Budi Siregar", username = "budi.basket"),
    FollowingFriend("sample-3", "Kucing padel", username = "kucing_padel"),
    FollowingFriend("sample-4", "Kenanganindah", username = "kenanganindah"),
)

private val AvatarColors = listOf(
    Color(0xFF5B7CFA), Color(0xFF4FC3A1), Color(0xFFF2B84B), Color(0xFF7FA7E8),
)

/**
 * Layar "Tandai Teman": menampilkan akun yang diikuti pengguna dari
 * Firestore `users/{uid}/following`. Tombol kembali menyimpan pilihan.
 */
@Composable
fun TagFriendsScreen(
    selected: List<FollowingFriend>,
    onSelectedChange: (List<FollowingFriend>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inPreview = LocalInspectionMode.current
    var friends by remember { mutableStateOf(if (inPreview) SampleFriends else emptyList()) }
    var loading by remember { mutableStateOf(!inPreview) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    com.example.olahragakuy.ui.components.RegisterKuyRefresh {
        if (!inPreview) {
            val user = currentUserOrNull()
            friends = refreshFirebaseFriends(user?.uid, user.resolveDisplayName(""))
            error = null
            loading = false
        }
    }

    if (!inPreview) {
        LaunchedEffect(reloadKey) {
            val currentUser = currentUserOrNull()
            loading = true
            error = null
            loadFirebaseFriends(
                uid = currentUser?.uid,
                currentUserName = currentUser.resolveDisplayName(""),
                onResult = { loaded ->
                    friends = loaded
                    loading = false
                },
                onError = { msg ->
                    error = msg
                    loading = false
                },
            )
        }
    }

    BackHandler(onBack = onBack)

    TagFriendsContent(
        friends = friends,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        selectedIds = selected.map { it.uid }.toSet(),
        loading = loading,
        error = error,
        onToggle = { onSelectedChange(toggleTaggedFriend(selected, it)) },
        onBack = onBack,
        onRetry = { reloadKey++ },
        modifier = modifier,
    )
}

@Composable
private fun TagFriendsContent(
    friends: List<FollowingFriend>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedIds: Set<String>,
    loading: Boolean,
    error: String?,
    onToggle: (FollowingFriend) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common
    val filteredFriends = remember(friends, searchQuery) {
        filterTagFriends(friends, searchQuery)
    }

    Surface(modifier = modifier.fillMaxSize(), color = HomeBlue, contentColor = HomeText) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            KuySubScreenTopBar(
                title = feed.tagFriendsTitle,
                onBackClick = onBack,
                showDivider = true,
                actions = {
                    if (selectedIds.isNotEmpty()) {
                        Text(
                            text = feed.tagFriendsSelectedCount(selectedIds.size),
                            color = HomeOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
            )

            if (!loading && error == null && friends.isNotEmpty()) {
                TagFriendsSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }

            when {
                loading -> CenterMessage {
                    CircularProgressIndicator(color = HomeOrange)
                }
                error != null -> CenterMessage {
                    Text(error, color = HomeText, textAlign = TextAlign.Center)
                    TextButton(onClick = onRetry) { Text(common.retry, color = HomeOrange) }
                }
                friends.isEmpty() -> CenterMessage {
                    Text(
                        feed.tagFriendsEmptyFollowing,
                        color = HomeText,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                    )
                }
                filteredFriends.isEmpty() -> CenterMessage {
                    Text(
                        feed.tagFriendsNotFound(searchQuery.trim()),
                        color = HomeText,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                    )
                    TextButton(onClick = { onSearchQueryChange("") }) {
                        Text(feed.tagFriendsResetSearch, color = HomeOrange)
                    }
                }
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    itemsIndexed(filteredFriends, key = { _, friend -> friend.uid }) { index, friend ->
                        FriendRow(
                            friend = friend,
                            index = index,
                            checked = friend.uid in selectedIds,
                            onToggle = { onToggle(friend) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagFriendsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val feed = strings.feed
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        textStyle = TextStyle(color = HomeText, fontSize = 13.sp),
        placeholder = {
            Text(
                text = feed.tagFriendsSearchPlaceholder,
                color = MutedHandleColor,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = feed.tagFriendsSearchDesc,
                tint = MutedHandleColor,
                modifier = Modifier.size(18.dp),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.search.clearSearchDesc,
                        tint = MutedHandleColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = HomeNavy,
            unfocusedContainerColor = HomeNavy,
            focusedBorderColor = HomeOrange,
            unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
            cursorColor = HomeOrange,
            focusedTextColor = HomeText,
            unfocusedTextColor = HomeText,
        ),
    )
}

@Composable
private fun CenterMessage(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) { content() }
}

@Composable
private fun FriendRow(
    friend: FollowingFriend,
    index: Int,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val handleText = remember(friend.username, friend.displayName) {
        formatUsernameHandle(
            rawUsername = friend.username.takeIf { it.isNotBlank() },
            fallbackDisplayName = friend.displayName,
        )
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KuyUserAvatar(
            name = friend.displayName,
            size = 38.dp,
            fontSize = 15.sp,
            photoUrl = friend.photoUrl,
            backgroundColor = AvatarColors[index.mod(AvatarColors.size)],
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = friend.displayName,
                color = HomeText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = handleText,
                color = MutedHandleColor,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TagCheckbox(checked)
    }
}

@Composable
private fun TagCheckbox(checked: Boolean) {
    Surface(
        modifier = Modifier.size(20.dp),
        shape = RoundedCornerShape(6.dp),
        color = if (checked) HomeOrange else Color.White,
        border = BorderStroke(1.5.dp, HomeOrange),
    ) {
        if (checked) {
            Box(contentAlignment = Alignment.Center) {
                Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(name = "Tag Friends (ID)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun TagFriendsScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        TagFriendsScreen(
            selected = listOf(SampleFriends[1]),
            onSelectedChange = {},
            onBack = {},
        )
    }
}

@Preview(name = "Tag Friends (EN)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun TagFriendsScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        TagFriendsScreen(
            selected = listOf(SampleFriends[1]),
            onSelectedChange = {},
            onBack = {},
        )
    }
}
