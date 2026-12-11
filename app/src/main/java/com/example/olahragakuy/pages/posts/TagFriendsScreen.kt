package com.example.olahragakuy.pages.posts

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.olahragakuy.ui.theme.Poppins

private val MutedHandleColor = Color(0xFF9EB0C7)
private val TagSearchSurface = Color(0xFF132941)
private val TagChipSurface = Color(0xFF17324E)
private val TagDividerColor = HomeBlue.copy(alpha = 0.55f)
private val TagUncheckedRing = Color(0xFF4D6B8B)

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
        selectedFriends = selected,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        loading = loading,
        error = error,
        onToggle = { onSelectedChange(toggleTaggedFriend(selected, it)) },
        onDone = onBack,
        onBack = onBack,
        onRetry = { reloadKey++ },
        modifier = modifier,
    )
}

@Composable
private fun TagFriendsContent(
    friends: List<FollowingFriend>,
    selectedFriends: List<FollowingFriend>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    loading: Boolean,
    error: String?,
    onToggle: (FollowingFriend) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val feed = strings.feed
    val common = strings.common
    val selectedIds = remember(selectedFriends) { selectedFriends.map { it.uid }.toSet() }
    val filteredFriends = remember(friends, searchQuery) {
        filterTagFriends(friends, searchQuery)
    }

    Surface(modifier = modifier.fillMaxSize(), color = HomeNavy, contentColor = HomeText) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (inPreview) Modifier else Modifier.navigationBarsPadding()),
        ) {
            KuySubScreenTopBar(
                title = feed.tagFriendsTitle,
                onBackClick = onBack,
                containerColor = HomeNavy,
                showDivider = true,
                applyStatusBarsPadding = !inPreview,
                actions = {
                    Button(
                        onClick = onDone,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HomeOrange,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(
                            text = feed.tagFriendsDoneLabel(selectedFriends.size),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            if (selectedFriends.isNotEmpty()) {
                SelectedFriendsChipStrip(
                    selectedFriends = selectedFriends,
                    onRemove = onToggle,
                )
                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = TagDividerColor.copy(alpha = 0.7f),
                )
            }

            when {
                loading -> TagFriendsStatusMessage(
                    icon = null,
                    message = null,
                    actionLabel = null,
                    onAction = null,
                ) {
                    CircularProgressIndicator(color = HomeOrange)
                }
                error != null -> TagFriendsStatusMessage(
                    icon = Icons.Rounded.Groups,
                    message = error,
                    actionLabel = common.retry,
                    onAction = onRetry,
                )
                friends.isEmpty() -> TagFriendsStatusMessage(
                    icon = Icons.Rounded.Groups,
                    message = feed.tagFriendsEmptyFollowing,
                    actionLabel = null,
                    onAction = null,
                )
                filteredFriends.isEmpty() -> TagFriendsStatusMessage(
                    icon = Icons.Rounded.SearchOff,
                    message = feed.tagFriendsNotFound(searchQuery.trim()),
                    actionLabel = feed.tagFriendsResetSearch,
                    onAction = { onSearchQueryChange("") },
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    itemsIndexed(filteredFriends, key = { _, friend -> friend.uid }) { index, friend ->
                        FriendRow(
                            friend = friend,
                            index = index,
                            checked = friend.uid in selectedIds,
                            onToggle = { onToggle(friend) },
                        )
                        if (index < filteredFriends.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.6.dp,
                                color = TagDividerColor.copy(alpha = 0.42f),
                                modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                            )
                        }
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
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(TagSearchSurface)
            .border(1.dp, TagDividerColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = feed.tagFriendsSearchDesc,
            tint = MutedHandleColor,
            modifier = Modifier.size(19.dp),
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = feed.tagFriendsSearchPlaceholder,
                    color = MutedHandleColor.copy(alpha = 0.8f),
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
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(HomeBlue.copy(alpha = 0.6f))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = strings.search.clearSearchDesc,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.search.clearSearchDesc,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun SelectedFriendsChipStrip(
    selectedFriends: List<FollowingFriend>,
    onRemove: (FollowingFriend) -> Unit,
) {
    val feed = LocalAppStrings.current.feed
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(selectedFriends, key = { "selected:${it.uid}" }) { friend ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = TagChipSurface,
                border = BorderStroke(1.dp, HomeOrange.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KuyUserAvatar(
                        name = friend.displayName,
                        size = 22.dp,
                        fontSize = 10.sp,
                        photoUrl = friend.photoUrl,
                    )
                    Text(
                        text = friend.displayName,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 132.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(
                                role = Role.Button,
                                onClickLabel = feed.tagFriendsRemoveChipDesc(friend.displayName),
                                onClick = { onRemove(friend) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = feed.tagFriendsRemoveChipDesc(friend.displayName),
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagFriendsStatusMessage(
    icon: ImageVector?,
    message: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    customContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (customContent != null) {
            customContent()
        } else {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MutedHandleColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    color = MutedHandleColor,
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                )
            }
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KuyUserAvatar(
            name = friend.displayName,
            size = 44.dp,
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
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 19.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = handleText,
                color = MutedHandleColor,
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TagCheckCircle(checked = checked)
    }
}

@Composable
private fun TagCheckCircle(checked: Boolean) {
    Surface(
        modifier = Modifier.size(24.dp),
        shape = CircleShape,
        color = if (checked) HomeOrange else Color.Transparent,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (checked) HomeOrange else TagUncheckedRing,
        ),
    ) {
        if (checked) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Preview(name = "Tag Friends (ID)", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun TagFriendsScreenIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        TagFriendsScreen(
            selected = listOf(SampleFriends[0], SampleFriends[2]),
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
            selected = listOf(SampleFriends[0], SampleFriends[2]),
            onSelectedChange = {},
            onBack = {},
        )
    }
}
