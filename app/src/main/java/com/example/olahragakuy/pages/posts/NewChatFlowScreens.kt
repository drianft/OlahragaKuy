package com.example.olahragakuy.pages.posts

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.profile.user.normalizeUsername
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.chat
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import java.util.Locale

/** Batas panjang nama komunitas sesuai aturan `name.size() <= 100` pada `firestore.rules`. */
const val COMMUNITY_NAME_MAX_LENGTH = 100

private val NewChatPillBg = Color(0xFF13263B)
private val NewChatPillBorder = Color.White.copy(alpha = 0.12f)
private val NewChatCancelColor = Color(0xFFCBD5E1)
private val NewChatMutedColor = Color(0xFF8FA6C0)
private val NewChatHairlineColor = Color.White.copy(alpha = 0.08f)
private val NewChatAvatarPalette = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF4FC3A1),
    Color(0xFFF2B84B),
    Color(0xFF7FA7E8),
)

/**
 * Menyiapkan daftar kontak chat yang bersih, bebas duplikat, terhidrasi profil live,
 * serta terurut alfabetis berdasarkan `displayName` secara *case-insensitive*.
 */
fun prepareChatContacts(
    friends: List<FollowingFriend>,
    currentUserId: String,
    liveProfiles: Map<String, LiveAuthorProfile>,
): List<FollowingFriend> {
    val cleanCurrentUid = currentUserId.trim()
    val byUid = LinkedHashMap<String, FollowingFriend>()

    friends.forEach { rawFriend ->
        val cleanUid = rawFriend.uid.trim()
        if (cleanUid.isEmpty() || cleanUid == cleanCurrentUid || !isValidChatUserUid(cleanUid)) {
            return@forEach
        }

        val live = liveProfiles[cleanUid]
        val resolvedName = live?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: rawFriend.displayName.trim().ifEmpty { "Pengguna" }
        val resolvedUsername = live?.username?.trim()?.takeIf { it.isNotEmpty() }
            ?: rawFriend.username.trim()
        val resolvedPhoto = live?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: rawFriend.photoUrl?.trim()?.takeIf { it.isNotEmpty() }

        val candidate = FollowingFriend(
            uid = cleanUid,
            displayName = resolvedName,
            photoUrl = resolvedPhoto,
            username = resolvedUsername,
        )

        val existing = byUid[cleanUid]
        if (existing == null) {
            byUid[cleanUid] = candidate
        } else {
            byUid[cleanUid] = existing.copy(
                displayName = existing.displayName.ifBlank { candidate.displayName },
                username = existing.username.ifBlank { candidate.username },
                photoUrl = existing.photoUrl?.takeIf { it.isNotBlank() } ?: candidate.photoUrl,
            )
        }
    }

    return byUid.values.sortedBy { it.displayName.lowercase(Locale.ROOT) }
}

/**
 * Menyaring daftar kontak secara *case-insensitive* terhadap `displayName` maupun `username`
 * (mendukung pencarian dengan atau tanpa awalan `@`).
 */
fun filterChatContacts(
    contacts: List<FollowingFriend>,
    query: String,
): List<FollowingFriend> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return contacts
    val lowerQuery = trimmed.lowercase(Locale.ROOT)
    val normalizedHandleQuery = normalizeUsername(trimmed)

    return contacts.filter { contact ->
        val matchesDisplayName = contact.displayName.lowercase(Locale.ROOT).contains(lowerQuery)
        val cleanUsername = normalizeUsername(contact.username)
        val matchesUsername = cleanUsername.isNotEmpty() && (
            (normalizedHandleQuery.isNotEmpty() && cleanUsername.contains(normalizedHandleQuery)) ||
                "@$cleanUsername".contains(lowerQuery)
            )
        matchesDisplayName || matchesUsername
    }
}

/** Memvalidasi apakah komunitas baru siap dibuat (nama 1..100 karakter & minimal 1 anggota). */
fun canSubmitNewCommunity(
    name: String,
    selectedMemberIds: Set<String>,
): Boolean {
    val trimmedLength = name.trim().length
    return trimmedLength in 1..COMMUNITY_NAME_MAX_LENGTH &&
        selectedMemberIds.any { it.isNotBlank() }
}

/**
 * Layar 1 alur pesan baru ala X (`Pesan baru`):
 * - Header `Batal` | `Pesan baru`.
 * - Input pencarian `Kepada: Nama atau @username`.
 * - Baris aksi paling atas `Buat komunitas >`.
 * - Daftar kontak (`Avatar` + `Display Name` + `@username`) yang langsung membuka DM saat diketuk.
 */
@Composable
fun NewChatScreen(
    contacts: List<FollowingFriend>,
    isLoadingContacts: Boolean = false,
    onCancel: () -> Unit,
    onOpenCreateCommunity: () -> Unit,
    onSelectContact: (FollowingFriend) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    var query by rememberSaveable { mutableStateOf("") }
    val filteredContacts = remember(contacts, query) {
        filterChatContacts(contacts, query)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header Top Bar: Batal (kiri) | Pesan baru (tengah absolut)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onCancel)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = NewChatCancelColor,
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }

            Text(
                text = chatStrings.newChatTitle,
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        HorizontalDivider(thickness = 0.6.dp, color = NewChatHairlineColor)

        // Input pencarian kontak: Kepada: Nama atau @username
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(42.dp)
                .clip(CircleShape)
                .background(NewChatPillBg)
                .border(0.8.dp, NewChatPillBorder, CircleShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = chatStrings.newChatToLabel,
                color = NewChatMutedColor,
                fontFamily = Poppins,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 13.5.sp,
                ),
                cursorBrush = SolidColor(HomeOrange),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = chatStrings.newChatSearchPlaceholder,
                                color = NewChatMutedColor.copy(alpha = 0.75f),
                                fontFamily = Poppins,
                                fontSize = 13.5.sp,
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
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = chatStrings.clearSearchDesc,
                            onClick = { query = "" },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = chatStrings.clearSearchDesc,
                        tint = NewChatMutedColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Baris aksi paling atas: Buat komunitas >
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpenCreateCommunity)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(HomeOrange.copy(alpha = 0.16f))
                    .border(0.8.dp, HomeOrange.copy(alpha = 0.32f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = HomeOrange,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = chatStrings.createCommunityTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = chatStrings.createCommunityRowSubtitle,
                    color = NewChatMutedColor,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = NewChatMutedColor,
                modifier = Modifier.size(22.dp),
            )
        }
        HorizontalDivider(thickness = 0.6.dp, color = NewChatHairlineColor)

        // Daftar kontak DM
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            when {
                isLoadingContacts -> item(key = "contacts_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp,
                        )
                    }
                }

                filteredContacts.isEmpty() -> item(key = "contacts_empty") {
                    NewChatEmptyState(
                        hasQuery = query.isNotBlank(),
                        query = query,
                        emptyTitle = chatStrings.contactsEmptyTitle,
                        emptySubtitle = chatStrings.contactsEmptySubtitle,
                        onResetQuery = { query = "" },
                    )
                }

                else -> itemsIndexed(
                    items = filteredContacts,
                    key = { _, contact -> "new_chat_contact:${contact.uid}" },
                ) { index, contact ->
                    ChatContactRow(
                        contact = contact,
                        avatarColor = NewChatAvatarPalette[index.mod(NewChatAvatarPalette.size)],
                        onClick = { onSelectContact(contact) },
                    )
                }
            }
        }
    }
}

/**
 * Layar 2 alur pesan baru ala X (`Buat komunitas`):
 * - Header `Batal` | `Buat komunitas` (`Tambah anggota`) | `Selesai`.
 * - Input `Nama komunitas` (maks 100 karakter) + input `Cari anggota`.
 * - Chip anggota terpilih (`LazyRow`) & daftar anggota bisa dicentang (`LazyColumn`).
 */
@Composable
fun CreateCommunityScreen(
    contacts: List<FollowingFriend>,
    isLoadingContacts: Boolean = false,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onCancel: () -> Unit,
    onCreateCommunity: (communityName: String, selectedMembers: List<FollowingFriend>) -> Unit,
    modifier: Modifier = Modifier,
) {
    CreateCommunityScreenContent(
        contacts = contacts,
        isLoadingContacts = isLoadingContacts,
        isSubmitting = isSubmitting,
        errorMessage = errorMessage,
        onCancel = onCancel,
        onCreateCommunity = onCreateCommunity,
        modifier = modifier,
    )
}

@Composable
private fun CreateCommunityScreenContent(
    contacts: List<FollowingFriend>,
    isLoadingContacts: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onCreateCommunity: (communityName: String, selectedMembers: List<FollowingFriend>) -> Unit,
    modifier: Modifier = Modifier,
    initialCommunityName: String = "",
    initialSelectedIds: List<String> = emptyList(),
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    var communityName by rememberSaveable { mutableStateOf(initialCommunityName) }
    var memberQuery by rememberSaveable { mutableStateOf("") }
    var selectedIds by rememberSaveable { mutableStateOf(initialSelectedIds) }

    val selectedIdSet = remember(selectedIds) { selectedIds.toSet() }
    val selectedMembers = remember(contacts, selectedIds) {
        val byUid = contacts.associateBy { it.uid }
        selectedIds.mapNotNull { byUid[it] }
    }
    val filteredContacts = remember(contacts, memberQuery) {
        filterChatContacts(contacts, memberQuery)
    }
    val canSubmit = remember(communityName, selectedIdSet, isSubmitting) {
        !isSubmitting && canSubmitNewCommunity(communityName, selectedIdSet)
    }
    val toggleSelection: (FollowingFriend) -> Unit = { contact ->
        if (!isSubmitting) {
            selectedIds = if (contact.uid in selectedIdSet) {
                selectedIds.filterNot { it == contact.uid }
            } else {
                selectedIds + contact.uid
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header Top Bar: Batal (kiri) | Buat komunitas / Tambah anggota (tengah) | Selesai (kanan)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = !isSubmitting,
                        role = Role.Button,
                        onClick = onCancel,
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = strings.common.cancel,
                    color = if (isSubmitting) NewChatMutedColor.copy(alpha = 0.45f) else NewChatCancelColor,
                    fontFamily = Poppins,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 84.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = chatStrings.createCommunityTitle,
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (selectedMembers.isNotEmpty()) {
                        chatStrings.addMembersSelectedSubtitle(selectedMembers.size)
                    } else {
                        chatStrings.addMembersSubtitle
                    },
                    color = NewChatMutedColor,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        enabled = canSubmit,
                        role = Role.Button,
                        onClick = {
                            onCreateCommunity(communityName.trim(), selectedMembers)
                        },
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = HomeOrange,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = strings.common.done,
                        color = if (canSubmit) HomeOrange else NewChatMutedColor.copy(alpha = 0.45f),
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.6.dp, color = NewChatHairlineColor)

        // 2 Input Pill Gelap Bertumpuk: Nama komunitas + Cari anggota
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CommunityPillInputField(
                value = communityName,
                onValueChange = { next ->
                    communityName = if (next.length <= COMMUNITY_NAME_MAX_LENGTH) {
                        next
                    } else {
                        next.take(COMMUNITY_NAME_MAX_LENGTH)
                    }
                },
                placeholder = chatStrings.communityNamePlaceholder,
                leadingIcon = Icons.Rounded.Groups,
                imeAction = ImeAction.Next,
                enabled = !isSubmitting,
                trailingText = if (communityName.length >= 75) {
                    "${communityName.length}/$COMMUNITY_NAME_MAX_LENGTH"
                } else {
                    null
                },
                showClearButton = false,
            )

            CommunityPillInputField(
                value = memberQuery,
                onValueChange = { memberQuery = it },
                placeholder = chatStrings.searchMembersPlaceholder,
                leadingIcon = Icons.Rounded.Search,
                imeAction = ImeAction.Search,
                enabled = !isSubmitting,
                showClearButton = memberQuery.isNotEmpty(),
                onClear = { memberQuery = "" },
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = KuyError,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        // Baris Chip Anggota Terpilih
        if (selectedMembers.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(
                    items = selectedMembers,
                    key = { _, member -> "selected_chip:${member.uid}" },
                ) { index, member ->
                    val shortName = remember(member.displayName) {
                        member.displayName.trim().substringBefore(' ').ifEmpty { member.displayName }
                    }
                    Surface(
                        onClick = { toggleSelection(member) },
                        enabled = !isSubmitting,
                        shape = CircleShape,
                        color = NewChatPillBg,
                        border = BorderStroke(0.8.dp, HomeOrange.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            KuyUserAvatar(
                                name = member.displayName,
                                size = 22.dp,
                                fontSize = 10.sp,
                                photoUrl = member.photoUrl?.takeIf { it.isNotBlank() },
                                backgroundColor = NewChatAvatarPalette[index.mod(NewChatAvatarPalette.size)],
                            )
                            Text(
                                text = shortName,
                                color = HomeText,
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 120.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = chatStrings.removeSelectedMemberDesc(member.displayName),
                                tint = NewChatMutedColor,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.6.dp, color = NewChatHairlineColor)

        // Daftar Anggota Bisa Dicentang
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            when {
                isLoadingContacts -> item(key = "community_contacts_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = HomeOrange,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp,
                        )
                    }
                }

                filteredContacts.isEmpty() -> item(key = "community_contacts_empty") {
                    NewChatEmptyState(
                        hasQuery = memberQuery.isNotBlank(),
                        query = memberQuery,
                        emptyTitle = chatStrings.membersEmptyTitle,
                        emptySubtitle = chatStrings.membersEmptySubtitle,
                        onResetQuery = { memberQuery = "" },
                    )
                }

                else -> itemsIndexed(
                    items = filteredContacts,
                    key = { _, contact -> "community_member:${contact.uid}" },
                ) { index, contact ->
                    val isSelected = contact.uid in selectedIdSet
                    ChatContactRow(
                        contact = contact,
                        avatarColor = NewChatAvatarPalette[index.mod(NewChatAvatarPalette.size)],
                        onClick = { toggleSelection(contact) },
                        trailingContent = {
                            CommunitySelectionIndicator(selected = isSelected)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityPillInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    imeAction: ImeAction,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    showClearButton: Boolean = false,
    onClear: () -> Unit = {},
) {
    val chatStrings = LocalAppStrings.current.chat
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(CircleShape)
            .background(NewChatPillBg)
            .border(0.8.dp, NewChatPillBorder, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = NewChatMutedColor,
            modifier = Modifier.size(18.dp),
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 13.5.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = NewChatMutedColor.copy(alpha = 0.8f),
                            fontFamily = Poppins,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                color = NewChatMutedColor,
                fontFamily = Poppins,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
        if (showClearButton) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClickLabel = chatStrings.clearTextDesc,
                        onClick = onClear,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = chatStrings.clearTextDesc,
                    tint = NewChatMutedColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatContactRow(
    contact: FollowingFriend,
    avatarColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val handleText = remember(contact.username) {
        contact.username.trim().takeIf { it.isNotEmpty() }?.let { formatUsernameHandle(it) }.orEmpty()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KuyUserAvatar(
            name = contact.displayName,
            size = 44.dp,
            fontSize = 16.sp,
            photoUrl = contact.photoUrl?.takeIf { it.isNotBlank() },
            backgroundColor = avatarColor,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = contact.displayName,
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (handleText.isNotEmpty()) {
                Text(
                    text = handleText,
                    color = NewChatMutedColor,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
private fun CommunitySelectionIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val chatStrings = LocalAppStrings.current.chat
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) HomeOrange else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (selected) HomeOrange else NewChatMutedColor,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = chatStrings.selectedBadgeDesc,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun NewChatEmptyState(
    hasQuery: Boolean,
    query: String,
    emptyTitle: String,
    emptySubtitle: String,
    onResetQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chatStrings = LocalAppStrings.current.chat
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.PersonSearch,
            contentDescription = null,
            tint = NewChatMutedColor.copy(alpha = 0.7f),
            modifier = Modifier.size(38.dp),
        )
        Text(
            text = if (hasQuery) chatStrings.contactsNotFoundTitle else emptyTitle,
            color = Color.White,
            fontFamily = Poppins,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = if (hasQuery) {
                chatStrings.contactsNotFoundSubtitle(query.trim())
            } else {
                emptySubtitle
            },
            color = NewChatMutedColor,
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center,
        )
        if (hasQuery) {
            Spacer(modifier = Modifier.height(2.dp))
            TextButton(onClick = onResetQuery) {
                Text(
                    text = chatStrings.resetSearchButton,
                    color = HomeOrange,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private val PreviewNewChatContacts = listOf(
    FollowingFriend(
        uid = "u_budi",
        displayName = "Budi Siregar",
        username = "budi_lari",
    ),
    FollowingFriend(
        uid = "u_dina",
        displayName = "Dina Lestari",
        username = "dina.yoga",
    ),
    FollowingFriend(
        uid = "u_evan",
        displayName = "Evan Pratama",
        username = "evan_basket",
    ),
    FollowingFriend(
        uid = "u_nadia",
        displayName = "Nadia Kusuma",
        username = "nadia_fit",
    ),
)

@Preview(name = "Pesan Baru Ala X (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NewChatScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        NewChatScreen(
            contacts = PreviewNewChatContacts,
            onCancel = {},
            onOpenCreateCommunity = {},
            onSelectContact = {},
        )
    }
}

@Preview(name = "Pesan Baru Ala X (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NewChatScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        NewChatScreen(
            contacts = PreviewNewChatContacts,
            onCancel = {},
            onOpenCreateCommunity = {},
            onSelectContact = {},
        )
    }
}

@Preview(name = "Buat Komunitas Ala X (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CreateCommunityScreenPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        CreateCommunityScreenContent(
            contacts = PreviewNewChatContacts,
            isLoadingContacts = false,
            isSubmitting = false,
            errorMessage = null,
            onCancel = {},
            onCreateCommunity = { _, _ -> },
            initialCommunityName = "Lari Pagi Minggu",
            initialSelectedIds = listOf("u_budi", "u_nadia"),
        )
    }
}

@Preview(name = "Buat Komunitas Ala X (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CreateCommunityScreenEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        CreateCommunityScreenContent(
            contacts = PreviewNewChatContacts,
            isLoadingContacts = false,
            isSubmitting = false,
            errorMessage = null,
            onCancel = {},
            onCreateCommunity = { _, _ -> },
            initialCommunityName = "Sunday Morning Run",
            initialSelectedIds = listOf("u_budi", "u_nadia"),
        )
    }
}
