package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.venuefinder.VenueChatBridge
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBackIconButton
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyBottomNavHeight
import com.example.olahragakuy.ui.components.KuyFrostedHairlineColor
import com.example.olahragakuy.ui.components.KuyHomeTopBar
import com.example.olahragakuy.ui.components.KuyHomeTopBarHeight
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.components.rememberHomeFeedScrollState
import com.example.olahragakuy.ui.components.rememberKuyFrostedSurfaceColor
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStrings
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.LocalAppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.chat
import com.example.olahragakuy.ui.i18n.common
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ChatTab(val label: String) {
    ORANG("Orang"),
    KOMUNITAS("Komunitas"),
}

fun ChatTab.localizedLabel(strings: AppStrings): String = when (this) {
    ChatTab.ORANG -> strings.chat.filterPeople
    ChatTab.KOMUNITAS -> strings.chat.filterCommunity
}

enum class ChatInboxFilter(val label: String) {
    ALL("Semua"),
    UNREAD("Belum dibaca"),
    DIRECT("Orang"),
    GROUPS("Komunitas"),
    REQUESTS("Permintaan"),
}

fun ChatInboxFilter.localizedLabel(strings: AppStrings): String = when (this) {
    ChatInboxFilter.ALL -> strings.chat.filterAll
    ChatInboxFilter.UNREAD -> strings.chat.filterUnread
    ChatInboxFilter.DIRECT -> strings.chat.filterPeople
    ChatInboxFilter.GROUPS -> strings.chat.filterCommunity
    ChatInboxFilter.REQUESTS -> strings.chat.filterRequests
}

private enum class ChatComposeStage {
    NONE,
    NEW_CHAT,
    CREATE_COMMUNITY,
}

data class VenueInviteUiModel(
    val title: String,
    val sport: String,
    val description: String,
)

data class ChatMessageUiModel(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timeText: String,
    val isFromMe: Boolean,
    val venueInvite: VenueInviteUiModel? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class ChatRoomUiModel(
    val id: String,
    val name: String,
    val isGroup: Boolean,
    val statusOrMembers: String,
    val lastMessage: String,
    val dateLabel: String,
    val avatarColorHex: Long = 0xFF5B7CFAL,
    val participantIds: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val otherUserId: String = "",
    val username: String = "",
    val photoUrl: String = "",
    val createdBy: String = "",
    val adminIds: List<String> = emptyList(),
    val updatedAtMillis: Long = 0L,
    val myDeletedAtMillis: Long = 0L,
    val myRemovedAtMillis: Long = 0L,
    val myRemovedAtSeconds: Long = 0L,
    val myRemovedAtNanoseconds: Int = 0,
    val isArchivedMember: Boolean = false,
    val ownerId: String = "",
    val myHistoryVisibleFromMillis: Long = 0L,
    val myHistoryVisibleFromSeconds: Long = 0L,
    val myHistoryVisibleFromNanoseconds: Int = 0,
    val hasHistoryFullReset: Boolean = false,
)

internal const val ARCHIVED_COMMUNITY_INBOX_PREVIEW = "Kamu bukan lagi anggota komunitas ini"

private val OutgoingBubbleOrange = Color(0xFFD95500)
private val IncomingBubbleDarkSurface = Color(0xFF162B42)
private val IncomingBubbleDarkBorder = Color.White.copy(alpha = 0.08f)
private val ChatDetailHeaderHairline = Color.White.copy(alpha = 0.10f)
private val ChatInputPillBg = Color(0xFF13263B)
private val ChatInputPillBorder = Color.White.copy(alpha = 0.10f)
private val ChatPresenceOnlineGreen = Color(0xFF22C55E)
private val ChatSearchPillBg = Color(0xFF13263B)
private val ChatSearchPillBorder = Color.White.copy(alpha = 0.12f)
private val ChatMutedText = Color(0xFF8FA6C0)
private val ChatHairlineDivider = Color.White.copy(alpha = 0.08f)
private val ChatUnreadBadgeRed = Color(0xFFEF4444)

private val DefaultChatRooms = listOf(
    ChatRoomUiModel(
        id = "dm_kenangan",
        name = "KenanganTerindah",
        isGroup = false,
        statusOrMembers = "aktif 1 jam lalu",
        lastMessage = "Ayok olahraga bareng temannn",
        dateLabel = "4/11",
        avatarColorHex = 0xFF6B8FF7L,
        participantNames = listOf("KenanganTerindah"),
        otherUserId = "u_kenangan",
        username = "kenangan.lari",
    ),
    ChatRoomUiModel(
        id = "dm_monster",
        name = "Monster Basket",
        isGroup = false,
        statusOrMembers = "aktif 2 jam lalu",
        lastMessage = "Anda mengirim ajakan olahraga bersama",
        dateLabel = "4/11",
        avatarColorHex = 0xFF59C39CL,
        participantNames = listOf("Monster Basket"),
        otherUserId = "u_monster",
        username = "monster_basket",
    ),
    ChatRoomUiModel(
        id = "group_gymclub",
        name = "GymClub",
        isGroup = true,
        statusOrMembers = "Anda,Monster Basket,KenanganTerindah",
        lastMessage = "Monster Basket: Bosann",
        dateLabel = "4/11",
        avatarColorHex = 0xFFE05A47L,
        participantNames = listOf("Anda", "Monster Basket", "KenanganTerindah"),
    ),
)

private val DefaultRoomMessages: Map<String, List<ChatMessageUiModel>> = mapOf(
    "dm_monster" to listOf(
        ChatMessageUiModel(
            id = "m1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Bro nanti inali olahraga bareng dong , kepengen banget main basket gue",
            timeText = "11:20",
            isFromMe = false,
            createdAtMillis = 1_000L,
        ),
        ChatMessageUiModel(
            id = "m2",
            senderId = "me",
            senderName = "Anda",
            text = "Kapan kapan gas bro",
            timeText = "11:21",
            isFromMe = true,
            createdAtMillis = 2_000L,
        ),
        ChatMessageUiModel(
            id = "m3",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Oke broo",
            timeText = "11:22",
            isFromMe = false,
            createdAtMillis = 3_000L,
        ),
        ChatMessageUiModel(
            id = "m4",
            senderId = "me",
            senderName = "Anda",
            text = "Ayo bro",
            timeText = "11:23",
            isFromMe = true,
            createdAtMillis = 4_000L,
        ),
        ChatMessageUiModel(
            id = "m5",
            senderId = "me",
            senderName = "Anda",
            text = "",
            timeText = "11:24",
            isFromMe = true,
            venueInvite = VenueInviteUiModel(
                title = "GOR Cikal USU",
                sport = "Basket",
                description = "Lapangan Basket mahasiswa\nUniversitas Sumatera Utara",
            ),
            createdAtMillis = 5_000L,
        ),
    ),
    "dm_kenangan" to listOf(
        ChatMessageUiModel(
            id = "k1",
            senderId = "u_kenangan",
            senderName = "KenanganTerindah",
            text = "Temannn",
            timeText = "11:20",
            isFromMe = false,
            createdAtMillis = 1_000L,
        ),
        ChatMessageUiModel(
            id = "k2",
            senderId = "me",
            senderName = "Anda",
            text = "Kenapa bro kuuuuuu",
            timeText = "11:21",
            isFromMe = true,
            createdAtMillis = 2_000L,
        ),
        ChatMessageUiModel(
            id = "k3",
            senderId = "u_kenangan",
            senderName = "KenanganTerindah",
            text = "Ayok olahraga bareng temannn",
            timeText = "11:22",
            isFromMe = false,
            createdAtMillis = 3_000L,
        ),
    ),
    "group_gymclub" to listOf(
        ChatMessageUiModel(
            id = "g1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Siapa mau gym soree",
            timeText = "11:20",
            isFromMe = false,
            createdAtMillis = 1_000L,
        ),
        ChatMessageUiModel(
            id = "g2",
            senderId = "me",
            senderName = "Anda",
            text = "Aku Baju Gym",
            timeText = "11:21",
            isFromMe = true,
            createdAtMillis = 2_000L,
        ),
        ChatMessageUiModel(
            id = "g3",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Ayok la gym bareng plizzzzzzz",
            timeText = "11:22",
            isFromMe = false,
            createdAtMillis = 3_000L,
        ),
        ChatMessageUiModel(
            id = "g4",
            senderId = "u_kenangan",
            senderName = "KenanganTerindah",
            text = "Baskett ajaa la ayokkkk",
            timeText = "11:23",
            isFromMe = false,
            createdAtMillis = 4_000L,
        ),
        ChatMessageUiModel(
            id = "g5",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Bosann",
            timeText = "11:24",
            isFromMe = false,
            createdAtMillis = 5_000L,
        ),
    ),
)

private const val TAG_CHAT_SCREEN = "ChatScreen"

/** Nama koleksi & subkoleksi kanonis Firestore untuk obrolan (single source of truth). */
const val CHAT_COLLECTION = "chats"
const val CHAT_MESSAGES_SUBCOLLECTION = "messages"

/** Menyimpan ruang obrolan dan pesan sesi aktif (kosong saat runtime, hanya diisi otomatis oleh data Firebase / aksi pengguna). */
val LocalChatRooms = mutableStateListOf<ChatRoomUiModel>()
val LocalChatMessages = mutableStateMapOf<String, List<ChatMessageUiModel>>()

/** Cache in-memory ringan daftar `remoteRooms` terikat `ownerUid` agar kembali dari profil tidak berkedip ke Inbox. */
private var LocalRemoteChatRoomsOwnerUid: String? = null
private var LocalRemoteChatRoomsCache: List<ChatRoomUiModel> = emptyList()

/**
 * Mengosongkan seluruh cache ruang obrolan & pesan lokal di memori.
 * Dipanggil saat pengguna logout atau berganti akun agar data sesi sebelumnya tidak bocor ke akun lain.
 */
fun clearLocalChatSessionCache() {
    LocalChatRooms.clear()
    LocalChatMessages.clear()
    LocalRemoteChatRoomsCache = emptyList()
    LocalRemoteChatRoomsOwnerUid = null
}

/**
 * Memastikan ruang obrolan di cache lokal benar-benar dimiliki/diikuti oleh [currentUserId]:
 * - Jika [currentUserId] tidak valid -> `false`.
 * - Komunitas (`isGroup == true`): wajib `currentUserId in participantIds` (tanpa fallback nama / role admin).
 * - DM (`!isGroup`): wajib `currentUserId in participantIds` atau ID kanonis `dm_<uidA>_<uidB>` memuat `currentUserId`.
 */
fun isLocalChatRoomEligibleForUser(
    room: ChatRoomUiModel,
    currentUserId: String,
): Boolean {
    val cleanUid = currentUserId.trim()
    if (!isValidChatUserUid(cleanUid)) return false
    val memberIds = sanitizeChatParticipantIds(room.participantIds)
    return if (room.isGroup) {
        cleanUid in memberIds
    } else {
        cleanUid in memberIds || isDirectRoomIdForUser(room.id, cleanUid)
    }
}

/**
 * Menyaring entri [localRooms] agar hanya memuat ruang obrolan milik [currentUserId].
 * Jika [hasLoadedRemoteRooms] sudah `true`, setiap Komunitas (`isGroup == true`) hanya dipertahankan
 * bila `id`-nya masih ada di [remoteRooms] agar komunitas yang sudah ditinggalkan/di-kick/dihapus
 * tidak pernah hidup kembali dari RAM.
 */
fun filterLocalChatRoomsForUser(
    localRooms: List<ChatRoomUiModel>,
    currentUserId: String,
    remoteRooms: List<ChatRoomUiModel>,
    hasLoadedRemoteRooms: Boolean,
): List<ChatRoomUiModel> {
    val remoteGroupIds = if (hasLoadedRemoteRooms) {
        remoteRooms.asSequence()
            .filter { it.isGroup }
            .map { it.id }
            .toSet()
    } else {
        emptySet()
    }
    return localRooms.filter { room ->
        if (!isLocalChatRoomEligibleForUser(room, currentUserId)) return@filter false
        if (room.isGroup && hasLoadedRemoteRooms) {
            room.id in remoteGroupIds
        } else {
            true
        }
    }
}

/**
 * Memvalidasi bahwa [uid] adalah UID akun pengguna asli, bukan string kosong,
 * placeholder lokal (`me`/`anon`/`friend`), nama tampilan berspasi, ID room (`dm_...`/`group_...`),
 * atau ID sintetis penulis post (`author_...`).
 */
fun isValidChatUserUid(uid: String?): Boolean {
    val clean = uid?.trim().orEmpty()
    if (clean.isEmpty()) return false
    if (clean.any { it.isWhitespace() } || '/' in clean) return false
    val lower = clean.lowercase(Locale.ROOT)
    if (lower in setOf("me", "anon", "friend", "anda", "teman")) return false
    if (lower.startsWith("dm_") || lower.startsWith("group_") || lower.startsWith("author_")) {
        return false
    }
    return true
}

/** Menyaring daftar `participantIds` agar hanya berisi UID pengguna valid tanpa ID room/placeholder. */
fun sanitizeChatParticipantIds(ids: Iterable<String?>): List<String> =
    ids.mapNotNull { raw -> raw?.trim()?.takeIf { isValidChatUserUid(it) } }
        .distinct()

/** Membentuk ID ruang obrolan personal (DM) deterministik antara dua akun Firebase. */
fun directChatRoomId(uidA: String, uidB: String): String {
    val cleanA = uidA.trim().ifEmpty { "anon" }
    val cleanB = uidB.trim().ifEmpty { "friend" }
    val (first, second) = if (cleanA <= cleanB) cleanA to cleanB else cleanB to cleanA
    return "dm_${first}_$second"
}

/**
 * Membentuk ID dokumen kanonis pada koleksi [CHAT_COLLECTION]:
 * - Untuk grup komunitas (`isGroup == true`): menggunakan ID dokumen grup apa adanya.
 * - Untuk DM (`isGroup == false`): selalu menggunakan [directChatRoomId] saat kedua UID valid.
 */
fun canonicalChatRoomId(
    isGroup: Boolean,
    currentUserId: String,
    targetId: String,
    existingRoomId: String? = null,
): String {
    val cleanExisting = existingRoomId?.trim().orEmpty()
    if (isGroup) {
        return cleanExisting.ifEmpty {
            targetId.trim().ifEmpty { "group_${System.currentTimeMillis()}" }
        }
    }
    if (isValidChatUserUid(currentUserId) && isValidChatUserUid(targetId)) {
        return directChatRoomId(currentUserId, targetId)
    }
    return cleanExisting.ifEmpty { directChatRoomId(currentUserId, targetId) }
}

/**
 * Menyusun payload dokumen ruang obrolan pada koleksi [CHAT_COLLECTION] sesuai `firestore.rules`.
 *
 * - Hanya menyertakan `photoUrl` bila tidak kosong.
 * - Untuk Komunitas (`isGroup == true`): menyertakan `createdBy`, `ownerId`, dan `adminIds` bila valid.
 * - Untuk DM (`isGroup == false`): tidak pernah menyertakan `createdBy`, `ownerId`, `adminIds`, atau `deletedAtByUser`.
 */
fun buildChatRoomFirestorePayload(
    name: String,
    isGroup: Boolean,
    statusOrMembers: String,
    lastMessage: String,
    dateLabel: String,
    participantIds: List<String>,
    participantNames: List<String>,
    updatedAt: Any = FieldValue.serverTimestamp(),
    photoUrl: String? = null,
    createdBy: String? = null,
    adminIds: List<String>? = null,
    ownerId: String? = null,
): Map<String, Any> {
    val safeName = name.trim().ifEmpty { if (isGroup) "Grup Olahraga" else "Teman" }.take(100)
    val cleanParticipantIds = sanitizeChatParticipantIds(participantIds)
    val cleanParticipantNames = participantNames
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals("Anda", ignoreCase = true) }
        .distinct()
    return buildMap {
        put("name", safeName)
        put("isGroup", isGroup)
        put("statusOrMembers", statusOrMembers.trim())
        put("lastMessage", lastMessage.trim())
        put("dateLabel", dateLabel.trim())
        put("participantIds", cleanParticipantIds)
        put("participantNames", cleanParticipantNames)
        put("updatedAt", updatedAt)
        val cleanPhotoUrl = photoUrl?.trim().orEmpty()
        if (cleanPhotoUrl.isNotEmpty()) {
            put("photoUrl", cleanPhotoUrl.take(GROUP_PHOTO_URL_MAX_LENGTH))
        }
        if (isGroup) {
            val cleanCreatedBy = createdBy?.trim().orEmpty()
            if (isValidChatUserUid(cleanCreatedBy)) {
                put("createdBy", cleanCreatedBy)
            }
            val cleanOwnerId = ownerId?.trim().orEmpty().ifEmpty { cleanCreatedBy }
            if (isValidChatUserUid(cleanOwnerId)) {
                put("ownerId", cleanOwnerId)
            }
            val cleanAdminIds = sanitizeChatParticipantIds(adminIds.orEmpty()).let { sanitized ->
                if (cleanParticipantIds.isNotEmpty()) {
                    sanitized.filter { it in cleanParticipantIds }
                } else {
                    sanitized
                }
            }
            if (cleanAdminIds.isNotEmpty()) {
                put("adminIds", cleanAdminIds)
            }
        }
    }
}

/**
 * Menyusun map field opsional `venueInvite` untuk dokumen pesan Firestore sesuai `firestore.rules`.
 */
fun buildVenueInvitePayload(
    title: String,
    sport: String,
    description: String = "",
    venueId: String? = null,
    imageUrl: String? = null,
    latitude: Double? = null,
    longitude: Double? = null,
): Map<String, Any> {
    val cleanTitle = title.trim().ifEmpty { "Lokasi Olahraga" }.take(200)
    val cleanSport = sport.trim().ifEmpty { "Olahraga" }.take(100)
    val cleanDescription = description.trim().take(1000)
    return buildMap {
        venueId?.trim()?.takeIf { it.isNotEmpty() }?.let { put("venueId", it.take(128)) }
        put("title", cleanTitle)
        put("sport", cleanSport)
        put("description", cleanDescription)
        imageUrl?.trim()?.let { put("imageUrl", it.take(1000)) }
        if (latitude != null && latitude.isFinite() && latitude in -90.0..90.0) {
            put("latitude", latitude)
        }
        if (longitude != null && longitude.isFinite() && longitude in -180.0..180.0) {
            put("longitude", longitude)
        }
    }
}

/**
 * Menyusun payload dokumen pesan pada `chats/{chatId}/messages/{messageId}` sesuai `firestore.rules`,
 * mendukung pesan teks biasa (5 field) maupun pesan dengan field opsional `venueInvite` (6 field).
 */
fun buildChatMessageFirestorePayload(
    senderId: String,
    senderName: String,
    text: String,
    timeText: String,
    venueInvite: Map<String, Any>? = null,
    createdAt: Any = FieldValue.serverTimestamp(),
): Map<String, Any> {
    val safeSenderId = senderId.trim()
    val safeSenderName = senderName.trim().ifEmpty { "Pengguna" }.take(100)
    val inviteTitle = (venueInvite?.get("title") as? String)?.trim().orEmpty()
    val safeText = text.trim().ifEmpty {
        if (inviteTitle.isNotEmpty()) "Yuk olahraga bareng di $inviteTitle!" else "Pesan"
    }.take(2000)
    val safeTimeText = timeText.trim().take(32)

    return buildMap {
        put("senderId", safeSenderId)
        put("senderName", safeSenderName)
        put("text", safeText)
        put("timeText", safeTimeText)
        if (venueInvite != null && inviteTitle.isNotEmpty()) {
            put("venueInvite", venueInvite)
        }
        put("createdAt", createdAt)
    }
}

/**
 * Parser defensif untuk membaca field map `venueInvite` dari dokumen pesan Firestore menjadi
 * [VenueInviteUiModel].
 */
fun parseVenueInvitePayload(raw: Any?): VenueInviteUiModel? {
    val map = raw as? Map<*, *> ?: return null
    val title = (map["title"] as? String)?.trim().orEmpty()
    if (title.isEmpty()) return null
    val sport = (map["sport"] as? String)?.trim().orEmpty().ifEmpty { "Olahraga" }
    val description = (map["description"] as? String)?.trim().orEmpty()
    return VenueInviteUiModel(
        title = title,
        sport = sport,
        description = description,
    )
}

/**
 * Menggabungkan pesan lokal & remote berdasarkan `id` pesan agar field [ChatMessageUiModel.venueInvite]
 * tidak hilang saat sinkronisasi snapshot Firestore.
 */
fun mergeChatMessages(
    localMessages: List<ChatMessageUiModel>,
    remoteMessages: List<ChatMessageUiModel>,
): List<ChatMessageUiModel> {
    val mergedById = LinkedHashMap<String, ChatMessageUiModel>()

    localMessages.forEach { local ->
        if (local.id.isNotBlank()) {
            mergedById[local.id] = local
        }
    }

    remoteMessages.forEach { remote ->
        if (remote.id.isBlank()) return@forEach
        val existingLocal = mergedById[remote.id]
        mergedById[remote.id] = if (existingLocal == null) {
            remote
        } else {
            remote.copy(
                senderId = remote.senderId.ifBlank { existingLocal.senderId },
                senderName = remote.senderName.ifBlank { existingLocal.senderName },
                text = remote.text.ifBlank { existingLocal.text },
                timeText = remote.timeText.ifBlank { existingLocal.timeText },
                isFromMe = if (remote.senderId.isNotBlank()) remote.isFromMe else existingLocal.isFromMe,
                venueInvite = remote.venueInvite ?: existingLocal.venueInvite,
                createdAtMillis = if (remote.createdAtMillis > 0L) {
                    remote.createdAtMillis
                } else {
                    existingLocal.createdAtMillis
                },
            )
        }
    }

    return mergedById.values.sortedWith(
        compareBy<ChatMessageUiModel> { it.createdAtMillis }.thenBy { it.id },
    )
}

/** Menyiapkan ruang DM antara pengguna aktif dan target agar langsung terbuka dan masuk ke log chat. */
fun ensureDirectChatRoom(
    currentUserId: String,
    currentUserName: String,
    targetUid: String,
    targetName: String,
): ChatRoomUiModel {
    val cleanTargetName = targetName.trim().ifEmpty { "Teman" }
    val cleanTargetUid = targetUid.trim()
    val dmId = directChatRoomId(currentUserId, cleanTargetUid)
    val existing = LocalChatRooms.firstOrNull { !it.isGroup && it.id == dmId }
    if (existing != null) return existing
    val created = ChatRoomUiModel(
        id = dmId,
        name = cleanTargetName,
        isGroup = false,
        statusOrMembers = "Aktif",
        lastMessage = "Ketuk untuk mulai chat dengan $cleanTargetName",
        dateLabel = "",
        avatarColorHex = 0xFF5B7CFAL,
        participantIds = sanitizeChatParticipantIds(listOf(currentUserId, cleanTargetUid)),
        participantNames = listOf(currentUserName, cleanTargetName).filter { it.isNotBlank() }.distinct(),
        otherUserId = cleanTargetUid.takeIf(::isValidChatUserUid).orEmpty(),
    )
    LocalChatRooms.add(0, created)
    return created
}

private fun extractOtherUidFromDirectRoomId(roomId: String, currentUserId: String): String {
    val cleanId = roomId.trim()
    if (!cleanId.startsWith("dm_")) return ""
    val body = cleanId.removePrefix("dm_")
    val cleanCurrent = currentUserId.trim()
    if (cleanCurrent.isNotEmpty()) {
        val candidate = when {
            body.startsWith("${cleanCurrent}_") -> body.removePrefix("${cleanCurrent}_").trim()
            body.endsWith("_$cleanCurrent") -> body.removeSuffix("_$cleanCurrent").trim()
            else -> ""
        }
        if (isValidChatUserUid(candidate) && candidate != cleanCurrent) {
            return candidate
        }
    }
    return ""
}

private fun isDirectRoomIdForUser(roomId: String, currentUserId: String): Boolean {
    val cleanCurrent = currentUserId.trim()
    if (!isValidChatUserUid(cleanCurrent)) return false
    return extractOtherUidFromDirectRoomId(roomId, cleanCurrent).isNotEmpty()
}

/**
 * Mengekstrak UID lawan bicara pada ruang DM (`!room.isGroup`) dari `otherUserId`, `participantIds`,
 * atau format ID kanonis `dm_{uidA}_{uidB}`. Mengembalikan `""` untuk grup atau bila tidak valid.
 */
fun extractOtherDirectParticipantUid(
    room: ChatRoomUiModel,
    currentUserId: String,
): String {
    if (room.isGroup) return ""
    val cleanCurrent = currentUserId.trim()
    val explicitOther = room.otherUserId.trim()
    if (isValidChatUserUid(explicitOther) && explicitOther != cleanCurrent) {
        return explicitOther
    }
    val fromParticipants = room.participantIds
        .asSequence()
        .map { it.trim() }
        .firstOrNull { isValidChatUserUid(it) && it != cleanCurrent }
    if (fromParticipants != null) {
        return fromParticipants
    }
    return extractOtherUidFromDirectRoomId(room.id, cleanCurrent)
}

/**
 * Menghidrasi nama, `@username`, foto profil, dan `otherUserId` ruang DM dari cache profil live.
 */
fun hydrateChatRoomWithLiveProfiles(
    room: ChatRoomUiModel,
    currentUserId: String,
    profiles: Map<String, LiveAuthorProfile>,
): ChatRoomUiModel {
    if (room.isGroup) return room
    val otherUid = extractOtherDirectParticipantUid(room, currentUserId)
    val live = otherUid.takeIf { it.isNotEmpty() }?.let { profiles[it] }
    if (live == null) {
        return if (otherUid.isNotEmpty() && room.otherUserId != otherUid) {
            room.copy(otherUserId = otherUid)
        } else {
            room
        }
    }
    val liveDisplayName = live.displayName.trim().takeIf { it.isNotEmpty() }
    val liveUsername = live.username.trim().takeIf { it.isNotEmpty() }
    val livePhotoUrl = live.photoUrl.trim().takeIf { it.isNotEmpty() }
    return room.copy(
        name = liveDisplayName ?: room.name,
        otherUserId = otherUid,
        username = liveUsername ?: room.username,
        photoUrl = livePhotoUrl ?: room.photoUrl,
    )
}

private fun hasRealChatMessage(room: ChatRoomUiModel): Boolean {
    val msg = room.lastMessage.trim()
    return msg.isNotEmpty() && !msg.startsWith("Ketuk untuk mulai chat", ignoreCase = true)
}

private fun shouldPreferDirectRoom(
    candidate: ChatRoomUiModel,
    currentBest: ChatRoomUiModel,
    currentUserId: String,
    otherUid: String,
): Boolean {
    val candidateHasReal = hasRealChatMessage(candidate)
    val bestHasReal = hasRealChatMessage(currentBest)
    if (candidateHasReal != bestHasReal) {
        return candidateHasReal
    }
    if (otherUid.isNotEmpty() && currentUserId.isNotBlank()) {
        val canonicalId = directChatRoomId(currentUserId, otherUid)
        val candidateCanonical = candidate.id == canonicalId
        val bestCanonical = currentBest.id == canonicalId
        if (candidateCanonical != bestCanonical) {
            return candidateCanonical
        }
    }
    if (candidate.updatedAtMillis != currentBest.updatedAtMillis) {
        return candidate.updatedAtMillis > currentBest.updatedAtMillis
    }
    return false
}

/**
 * Menghilangkan duplikat ruang chat:
 * - Grup (`isGroup == true`): deduplikasi berdasarkan `room.id`.
 * - DM (`isGroup == false`): deduplikasi berdasarkan identitas lawan bicara (`otherUid` valid,
 *   atau fallback `name.trim().lowercase()`). Bila ada >1 DM untuk lawan bicara yang sama,
 *   prioritaskan room yang punya pesan nyata -> room ber-ID kanonis -> urutan lebih awal.
 */
fun deduplicateChatRooms(
    rooms: List<ChatRoomUiModel>,
    currentUserId: String,
): List<ChatRoomUiModel> {
    val cleanCurrent = currentUserId.trim()
    val uidsByLowerName = LinkedHashMap<String, MutableSet<String>>()
    rooms.forEach { room ->
        if (!room.isGroup) {
            val otherUid = extractOtherDirectParticipantUid(room, cleanCurrent)
            val lowerName = room.name.trim().lowercase(Locale.ROOT)
            if (otherUid.isNotEmpty() && lowerName.isNotEmpty()) {
                uidsByLowerName.getOrPut(lowerName) { linkedSetOf() }.add(otherUid)
            }
        }
    }

    val deduplicated = LinkedHashMap<String, ChatRoomUiModel>()
    rooms.forEach { rawRoom ->
        if (rawRoom.isGroup) {
            val key = "group:${rawRoom.id.trim()}"
            val existing = deduplicated[key]
            if (existing == null) {
                deduplicated[key] = rawRoom
            } else {
                val preferCandidate =
                    (rawRoom.isArchivedMember && !existing.isArchivedMember && rawRoom.myRemovedAtMillis > 0L) ||
                        (rawRoom.isArchivedMember == existing.isArchivedMember &&
                            rawRoom.myRemovedAtSeconds > 0L && existing.myRemovedAtSeconds == 0L)
                val winner = if (preferCandidate) rawRoom else existing
                val loser = if (preferCandidate) existing else rawRoom
                val keepArchivedMeta = winner.isArchivedMember
                val resolvedSeconds = if (keepArchivedMeta) {
                    if (winner.myRemovedAtSeconds > 0L) winner.myRemovedAtSeconds else loser.myRemovedAtSeconds
                } else {
                    0L
                }
                val resolvedNanos = if (keepArchivedMeta) {
                    if (winner.myRemovedAtSeconds > 0L) winner.myRemovedAtNanoseconds else loser.myRemovedAtNanoseconds
                } else {
                    0
                }
                val winnerHasHistoryMeta = winner.hasHistoryFullReset ||
                    winner.myHistoryVisibleFromMillis > 0L ||
                    hasActiveHistoryCutoff(winner.myHistoryVisibleFromSeconds, winner.myHistoryVisibleFromNanoseconds)
                val historySource = if (winnerHasHistoryMeta) winner else loser
                val fallbackHistorySeconds = if (historySource.myHistoryVisibleFromSeconds > 0L) {
                    historySource.myHistoryVisibleFromSeconds
                } else if (!historySource.hasHistoryFullReset && historySource.myHistoryVisibleFromMillis > 0L) {
                    loser.myHistoryVisibleFromSeconds.takeIf { it > 0L } ?: winner.myHistoryVisibleFromSeconds
                } else {
                    0L
                }
                val fallbackHistoryNanos = if (historySource.myHistoryVisibleFromSeconds > 0L) {
                    historySource.myHistoryVisibleFromNanoseconds
                } else if (!historySource.hasHistoryFullReset && historySource.myHistoryVisibleFromMillis > 0L) {
                    if (loser.myHistoryVisibleFromSeconds > 0L) loser.myHistoryVisibleFromNanoseconds else winner.myHistoryVisibleFromNanoseconds
                } else {
                    0
                }
                deduplicated[key] = winner.copy(
                    myDeletedAtMillis = maxOf(winner.myDeletedAtMillis, loser.myDeletedAtMillis),
                    myRemovedAtMillis = if (keepArchivedMeta) {
                        maxOf(winner.myRemovedAtMillis, loser.myRemovedAtMillis)
                    } else {
                        0L
                    },
                    myRemovedAtSeconds = resolvedSeconds,
                    myRemovedAtNanoseconds = resolvedNanos,
                    ownerId = winner.ownerId.ifBlank { loser.ownerId },
                    myHistoryVisibleFromMillis = if (historySource.hasHistoryFullReset) 0L else historySource.myHistoryVisibleFromMillis,
                    myHistoryVisibleFromSeconds = if (historySource.hasHistoryFullReset) 0L else fallbackHistorySeconds,
                    myHistoryVisibleFromNanoseconds = if (historySource.hasHistoryFullReset) 0 else fallbackHistoryNanos,
                    hasHistoryFullReset = historySource.hasHistoryFullReset,
                )
            }
            return@forEach
        }

        val extractedOtherUid = extractOtherDirectParticipantUid(rawRoom, cleanCurrent)
        val lowerName = rawRoom.name.trim().lowercase(Locale.ROOT)
        val resolvedOtherUid = extractedOtherUid.ifEmpty {
            uidsByLowerName[lowerName]?.singleOrNull().orEmpty()
        }
        val room = if (resolvedOtherUid.isNotEmpty() && rawRoom.otherUserId != resolvedOtherUid) {
            rawRoom.copy(otherUserId = resolvedOtherUid)
        } else {
            rawRoom
        }
        val key = if (resolvedOtherUid.isNotEmpty()) {
            "dm_uid:$resolvedOtherUid"
        } else {
            "dm_name:${lowerName.ifEmpty { room.id.trim() }}"
        }

        val existing = deduplicated[key]
        if (existing == null) {
            deduplicated[key] = room
        } else {
            val preferCandidate = shouldPreferDirectRoom(
                candidate = room,
                currentBest = existing,
                currentUserId = cleanCurrent,
                otherUid = resolvedOtherUid,
            )
            val winner = if (preferCandidate) room else existing
            val loser = if (preferCandidate) existing else room
            deduplicated[key] = winner.copy(
                otherUserId = winner.otherUserId.ifBlank { loser.otherUserId },
                username = winner.username.ifBlank { loser.username },
                photoUrl = winner.photoUrl.ifBlank { loser.photoUrl },
                updatedAtMillis = maxOf(winner.updatedAtMillis, loser.updatedAtMillis),
                myDeletedAtMillis = maxOf(winner.myDeletedAtMillis, loser.myDeletedAtMillis),
            )
        }
    }

    return deduplicated.values.toList()
}

/** Menentukan judul ruang obrolan dari sudut pandang akun yang sedang login. */
fun resolveChatRoomDisplayName(
    fallbackName: String,
    isGroup: Boolean,
    participantNames: List<String>,
    currentUserName: String,
): String {
    if (isGroup) return fallbackName
    return participantNames.firstOrNull { name ->
        name.isNotBlank() &&
            !name.equals(currentUserName, ignoreCase = true) &&
            !name.equals("Anda", ignoreCase = true)
    } ?: fallbackName
}

/** Menggabungkan daftar ruang obrolan dengan daftar akun Firebase yang di-follow agar setiap akun bisa langsung di-chat. */
fun mergeChatRoomsWithFollowing(
    existingRooms: List<ChatRoomUiModel>,
    followingFriends: List<FollowingFriend>,
    currentUserId: String = "me",
    currentUserName: String = "Anda",
): List<ChatRoomUiModel> {
    val result = existingRooms.toMutableList()
    val palette = listOf(0xFF5B7CFAL, 0xFF4FC3A1L, 0xFFF2B84BL, 0xFF7FA7E8L)
    followingFriends.forEachIndexed { index, friend ->
        val cleanFriendUid = friend.uid.trim()
        val dmId = directChatRoomId(currentUserId, cleanFriendUid)
        val alreadyExists = result.any { room ->
            if (room.isGroup) return@any false
            val roomOtherUid = extractOtherDirectParticipantUid(room, currentUserId)
            room.id == dmId ||
                (cleanFriendUid.isNotEmpty() && roomOtherUid == cleanFriendUid) ||
                (cleanFriendUid.isNotEmpty() && cleanFriendUid in room.participantIds) ||
                room.name.trim().equals(friend.displayName.trim(), ignoreCase = true)
        }
        if (!alreadyExists) {
            result.add(
                ChatRoomUiModel(
                    id = dmId,
                    name = friend.displayName,
                    isGroup = false,
                    statusOrMembers = "Akun diikuti",
                    lastMessage = "Ketuk untuk mulai chat dengan ${friend.displayName}",
                    dateLabel = "",
                    avatarColorHex = palette[index % palette.size],
                    participantIds = sanitizeChatParticipantIds(listOf(currentUserId, cleanFriendUid)),
                    participantNames = listOf(currentUserName, friend.displayName).distinct(),
                    otherUserId = cleanFriendUid.takeIf(::isValidChatUserUid).orEmpty(),
                    username = friend.username.trim(),
                    photoUrl = friend.photoUrl.orEmpty().trim(),
                ),
            )
        }
    }
    return result
}

/** Memfilter daftar ruang obrolan berdasarkan tab (`Orang` vs `Komunitas`) dan kata kunci pencarian. */
fun filterChatRooms(
    rooms: List<ChatRoomUiModel>,
    tab: ChatTab,
    query: String,
): List<ChatRoomUiModel> {
    val q = query.trim().lowercase()
    val qWithoutAt = q.removePrefix("@")
    return rooms.filter { room ->
        val matchesTab = if (tab == ChatTab.KOMUNITAS) room.isGroup else !room.isGroup
        val matchesQuery = q.isEmpty() ||
            room.name.lowercase().contains(q) ||
            (room.username.isNotBlank() && (
                room.username.lowercase().contains(qWithoutAt) ||
                    "@${room.username.lowercase()}".contains(q)
                )) ||
            room.lastMessage.lowercase().contains(q) ||
            room.statusOrMembers.lowercase().contains(q)
        matchesTab && matchesQuery
    }
}

/**
 * Mengembalikan `true` jika ruang DM masih berupa placeholder kosong tanpa riwayat pesan nyata
 * (mis. `"Ketuk untuk mulai chat..."` atau `lastMessage` kosong).
 */
fun isPlaceholderEmptyDirectRoom(room: ChatRoomUiModel): Boolean {
    if (room.isGroup) return false
    val trimmed = room.lastMessage.trim()
    return trimmed.isEmpty() || trimmed.startsWith("Ketuk untuk mulai chat", ignoreCase = true)
}

/**
 * Mengembalikan `true` jika [room] merupakan DM nyata dari pengguna yang belum diikuti
 * (`otherUid !in followedUserIds`).
 */
fun isMessageRequestRoom(
    room: ChatRoomUiModel,
    currentUserId: String,
    followedUserIds: Set<String>,
): Boolean {
    if (room.isGroup || isPlaceholderEmptyDirectRoom(room)) return false
    val cleanCurrentUid = currentUserId.trim()
    val otherUid = extractOtherDirectParticipantUid(room, cleanCurrentUid)
    if (!isValidChatUserUid(otherUid) || otherUid == cleanCurrentUid) return false
    return otherUid !in followedUserIds
}

/**
 * Menyaring daftar percakapan inbox utama berdasarkan [ChatInboxFilter] dan kata kunci [query].
 * Selalu menyingkirkan placeholder DM kosong tanpa riwayat pesan nyata.
 */
fun filterInboxChatRooms(
    rooms: List<ChatRoomUiModel>,
    filter: ChatInboxFilter,
    query: String,
    currentUserId: String,
    followedUserIds: Set<String>,
    unreadCountsByRoom: Map<String, Int>,
): List<ChatRoomUiModel> {
    val q = query.trim().lowercase(Locale.ROOT)
    val qWithoutAt = q.removePrefix("@")
    return rooms.filter { room ->
        if (isPlaceholderEmptyDirectRoom(room)) return@filter false
        if (!isChatRoomVisibleInInbox(
                isGroup = room.isGroup,
                isActiveMember = !room.isArchivedMember,
                updatedAtMillis = room.updatedAtMillis,
                myRemovedAtMillis = room.myRemovedAtMillis,
                myDeletedAtMillis = room.myDeletedAtMillis,
            )
        ) {
            return@filter false
        }
        val matchesFilter = when (filter) {
            ChatInboxFilter.ALL -> true
            ChatInboxFilter.UNREAD -> (unreadCountsByRoom[room.id] ?: 0) > 0
            ChatInboxFilter.DIRECT -> !room.isGroup
            ChatInboxFilter.GROUPS -> room.isGroup
            ChatInboxFilter.REQUESTS -> isMessageRequestRoom(
                room = room,
                currentUserId = currentUserId,
                followedUserIds = followedUserIds,
            )
        }
        if (!matchesFilter) return@filter false
        if (q.isEmpty()) return@filter true

        val cleanUsername = room.username.trim().removePrefix("@").lowercase(Locale.ROOT)
        val matchesUsername = cleanUsername.isNotEmpty() && (
            (qWithoutAt.isNotEmpty() && cleanUsername.contains(qWithoutAt)) ||
                "@$cleanUsername".contains(q)
            )
        room.name.lowercase(Locale.ROOT).contains(q) ||
            matchesUsername ||
            room.lastMessage.lowercase(Locale.ROOT).contains(q)
    }
}

/** Membuat objek grup komunitas baru bersama teman-teman Firebase yang dipilih. */
fun createGroupChatRoom(
    groupName: String,
    selectedFriends: List<FollowingFriend>,
    creatorId: String = "me",
    creatorName: String = "Anda",
    dateLabel: String = "Baru",
): ChatRoomUiModel {
    val cleanName = groupName.trim().ifEmpty { "Grup Olahraga" }
    val cleanCreatorId = creatorId.trim()
    val displayMembers = listOf("Anda") + selectedFriends.map { it.displayName }
    val storedMemberNames = (listOf(creatorName) + selectedFriends.map { it.displayName })
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
    val storedMemberIds = (listOf(cleanCreatorId) + selectedFriends.map { it.uid.trim() })
        .filter { it.isNotBlank() }
        .distinct()
    val nowMillis = System.currentTimeMillis()
    val roomId = "group_${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_$nowMillis"
    val resolvedCreatedBy = cleanCreatorId.takeIf(::isValidChatUserUid).orEmpty()
    val resolvedAdminIds = if (resolvedCreatedBy.isNotEmpty()) listOf(resolvedCreatedBy) else emptyList()
    return ChatRoomUiModel(
        id = roomId,
        name = cleanName,
        isGroup = true,
        statusOrMembers = displayMembers.joinToString(","),
        lastMessage = "$creatorName membuat grup $cleanName",
        dateLabel = dateLabel,
        avatarColorHex = 0xFFE05A47L,
        participantIds = storedMemberIds,
        participantNames = storedMemberNames,
        createdBy = resolvedCreatedBy,
        adminIds = resolvedAdminIds,
        updatedAtMillis = nowMillis,
        ownerId = resolvedCreatedBy,
    )
}

private fun extractSelfDeletedAtMillis(
    data: Map<String, Any>,
    currentUserId: String,
): Long {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty()) return 0L
    val deletedMap = data["deletedAtByUser"] as? Map<*, *> ?: return 0L
    return when (val raw = deletedMap[cleanUid]) {
        is Timestamp -> raw.toDate().time
        is Date -> raw.time
        is Number -> raw.toLong().coerceAtLeast(0L)
        else -> 0L
    }
}

private data class SelfRemovedAtInfo(
    val millis: Long,
    val serverSeconds: Long,
    val serverNanoseconds: Int,
)

private fun extractSelfRemovedAtInfo(
    doc: DocumentSnapshot,
    estimatedData: Map<String, Any>,
    currentUserId: String,
): SelfRemovedAtInfo {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty()) return SelfRemovedAtInfo(0L, 0L, 0)

    // Timestamp server asli (tanpa estimasi lokal) khusus untuk query Firestore `<= removedAt`
    val committedRemovedMap = doc.get(
        "removedAtByUser",
        DocumentSnapshot.ServerTimestampBehavior.NONE,
    ) as? Map<*, *>
    val committedTs = committedRemovedMap?.get(cleanUid) as? Timestamp
    val serverSeconds = committedTs?.seconds ?: 0L
    val serverNanoseconds = committedTs?.nanoseconds ?: 0

    // Millis estimasi untuk UI, label tanggal, dan visibilitas arsip secara instan
    val estimatedRemovedMap = estimatedData["removedAtByUser"] as? Map<*, *>
    val estimatedMillis = when (val raw = estimatedRemovedMap?.get(cleanUid)) {
        is Timestamp -> raw.toDate().time.coerceAtLeast(0L)
        is Date -> raw.time.coerceAtLeast(0L)
        is Number -> raw.toLong().coerceAtLeast(0L)
        else -> 0L
    }
    val fallbackMillis = if (serverSeconds > 0L) {
        serverSeconds * 1_000L + serverNanoseconds / 1_000_000L
    } else {
        0L
    }

    return SelfRemovedAtInfo(
        millis = if (estimatedMillis > 0L) estimatedMillis else fallbackMillis,
        serverSeconds = serverSeconds,
        serverNanoseconds = serverNanoseconds,
    )
}

private data class SelfHistoryVisibleFromInfo(
    val millis: Long,
    val serverSeconds: Long,
    val serverNanoseconds: Int,
    val hasFullReset: Boolean,
)

private fun extractSelfHistoryVisibleFromInfo(
    doc: DocumentSnapshot,
    estimatedData: Map<String, Any>,
    currentUserId: String,
): SelfHistoryVisibleFromInfo {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty()) return SelfHistoryVisibleFromInfo(0L, 0L, 0, false)

    val committedMap = doc.get(
        "historyVisibleFromByUser",
        DocumentSnapshot.ServerTimestampBehavior.NONE,
    ) as? Map<*, *>
    val committedTs = committedMap?.get(cleanUid) as? Timestamp

    val estimatedMap = estimatedData["historyVisibleFromByUser"] as? Map<*, *>
    val estimatedRaw = estimatedMap?.get(cleanUid)

    val isFullResetSentinel =
        (committedTs != null &&
            committedTs.seconds == HISTORY_FULL_RESET_SENTINEL_SECONDS &&
            committedTs.nanoseconds == 0) ||
            (committedTs == null &&
                estimatedRaw is Timestamp &&
                estimatedRaw.seconds == HISTORY_FULL_RESET_SENTINEL_SECONDS &&
                estimatedRaw.nanoseconds == 0)

    if (isFullResetSentinel) {
        return SelfHistoryVisibleFromInfo(
            millis = 0L,
            serverSeconds = 0L,
            serverNanoseconds = 0,
            hasFullReset = true,
        )
    }

    val serverSeconds = committedTs?.seconds?.coerceAtLeast(0L) ?: 0L
    val serverNanoseconds = committedTs?.nanoseconds?.coerceAtLeast(0) ?: 0

    val estimatedMillis = when (estimatedRaw) {
        is Timestamp -> estimatedRaw.toDate().time.coerceAtLeast(0L)
        is Date -> estimatedRaw.time.coerceAtLeast(0L)
        is Number -> estimatedRaw.toLong().coerceAtLeast(0L)
        else -> 0L
    }
    val fallbackMillis = if (hasActiveHistoryCutoff(serverSeconds, serverNanoseconds)) {
        serverSeconds * 1_000L + serverNanoseconds / 1_000_000L
    } else {
        0L
    }

    return SelfHistoryVisibleFromInfo(
        millis = if (estimatedMillis > 0L) estimatedMillis else fallbackMillis,
        serverSeconds = serverSeconds,
        serverNanoseconds = serverNanoseconds,
        hasFullReset = false,
    )
}

private const val CHAT_MESSAGE_GROUP_WINDOW_MS: Long = 3 * 60_000L

/**
 * Menentukan apakah daftar pesan perlu melakukan auto-scroll halus saat pesan baru masuk:
 * - Mengembalikan `true` jika daftar sebelumnya kosong/pendek atau user sedang berada
 *   di area bawah (dalam rentang [thresholdItems] item dari pesan terakhir).
 * - Mengembalikan `false` jika user sedang scroll jauh ke atas membaca pesan lama.
 */
fun shouldAutoScrollOnIncomingMessage(
    lastVisibleIndex: Int?,
    totalItemsCount: Int,
    thresholdItems: Int = 2,
): Boolean {
    if (totalItemsCount <= 1) return true
    if (lastVisibleIndex == null) return true
    val safeThreshold = thresholdItems.coerceAtLeast(0)
    return lastVisibleIndex >= (totalItemsCount - 1 - safeThreshold)
}

/** Item timeline deterministik untuk daftar pesan ruang chat (pemisah tanggal + gelembung terkelompok). */
sealed interface ChatTimelineItem {
    val key: String

    data class DateSeparator(
        override val key: String,
        val label: String,
    ) : ChatTimelineItem

    data class MessageEntry(
        val message: ChatMessageUiModel,
        val isFirstInGroup: Boolean,
        val isLastInGroup: Boolean,
    ) : ChatTimelineItem {
        override val key: String get() = "msg:${message.id}"
    }
}

/**
 * Memformat label pemisah tanggal di ruang chat sesuai [language]:
 * `"Hari ini"`/`"Today"`, `"Kemarin"`/`"Yesterday"`, atau tanggal ringkas (`"d MMM yyyy"`).
 */
fun formatChatDateSeparatorLabel(
    messageMillis: Long,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
    language: AppLanguage = AppLanguage.ID,
): String {
    val chatStrings = AppStringsProvider.get(language).chat
    val safeMsgMillis = messageMillis.coerceAtLeast(0L)
    val safeNowMillis = nowMillis.coerceAtLeast(0L)
    val msgCal = Calendar.getInstance(timeZone).apply { timeInMillis = safeMsgMillis }
    val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = safeNowMillis }

    val isSameDay = msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
        msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
    if (isSameDay) return chatStrings.dateToday

    val yesterdayCal = (nowCal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val isYesterday = msgCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
        msgCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR)
    if (isYesterday) return chatStrings.dateYesterday

    return SimpleDateFormat("d MMM yyyy", language.toLocale()).apply {
        this.timeZone = timeZone
    }.format(Date(safeMsgMillis))
}

/**
 * Menyusun daftar [ChatTimelineItem] dari [messages] dengan menyisipkan pemisah tanggal
 * saat hari berganti serta mengelompokkan pesan beruntun dari pengirim yang sama dalam
 * jendela waktu ~3 menit agar spasi & sudut gelembung tampil modern ala X DM.
 */
fun buildChatTimelineItems(
    messages: List<ChatMessageUiModel>,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
    language: AppLanguage = AppLanguage.ID,
): List<ChatTimelineItem> {
    if (messages.isEmpty()) return emptyList()

    val cal = Calendar.getInstance(timeZone)
    val dayKeys = messages.map { msg ->
        cal.timeInMillis = msg.createdAtMillis.coerceAtLeast(0L)
        "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    fun canGroupTogether(prevIndex: Int, currIndex: Int): Boolean {
        if (dayKeys[prevIndex] != dayKeys[currIndex]) return false
        val prev = messages[prevIndex]
        val curr = messages[currIndex]
        if (prev.venueInvite != null || curr.venueInvite != null) return false
        if (prev.isFromMe != curr.isFromMe) return false
        val prevSenderKey = prev.senderId.trim().ifEmpty { prev.senderName.trim() }
        val currSenderKey = curr.senderId.trim().ifEmpty { curr.senderName.trim() }
        if (prevSenderKey != currSenderKey) return false
        return abs(curr.createdAtMillis - prev.createdAtMillis) <= CHAT_MESSAGE_GROUP_WINDOW_MS
    }

    val result = ArrayList<ChatTimelineItem>(messages.size + 4)
    var lastDayKey: String? = null

    for (index in messages.indices) {
        val msg = messages[index]
        val dayKey = dayKeys[index]
        if (dayKey != lastDayKey) {
            result.add(
                ChatTimelineItem.DateSeparator(
                    key = "sep:$dayKey:$index",
                    label = formatChatDateSeparatorLabel(
                        messageMillis = msg.createdAtMillis,
                        nowMillis = nowMillis,
                        timeZone = timeZone,
                        language = language,
                    ),
                ),
            )
            lastDayKey = dayKey
        }
        val isFirstInGroup = index == 0 || !canGroupTogether(index - 1, index)
        val isLastInGroup = index == messages.lastIndex || !canGroupTogether(index, index + 1)
        result.add(
            ChatTimelineItem.MessageEntry(
                message = msg,
                isFirstInGroup = isFirstInGroup,
                isLastInGroup = isLastInGroup,
            ),
        )
    }

    return result
}

/**
 * Halaman Pesan & Detail Pesan bergaya X:
 * - Top Bar simetris via [KuyHomeTopBar] (Avatar Profil kiri, `"Pesan"` tengah, dropdown kategori kanan).
 * - Inbox utama bersih hanya menampilkan percakapan nyata (DM & Komunitas).
 * - FAB Chat `+` membuka alur 2 layar [NewChatScreen] -> [CreateCommunityScreen].
 * - [ChatDetailContent]: ruang obrolan personal maupun grup secara *real-time* di Firestore.
 */
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: ChatTab = ChatTab.ORANG,
    initialSelectedRoomId: String? = null,
    initialDirectRoom: ChatRoomUiModel? = null,
    exitOnDetailBack: Boolean = false,
    returnDirectlyOnBack: Boolean = false,
    onOpenVenueFinder: ((String) -> Unit)? = null,
    showBottomBar: Boolean = false,
    showBackButton: Boolean = true,
    unreadChatCount: Int = 0,
    onSelectTab: (HomeNavTab) -> Unit = {},
    userDisplayName: String = "",
    userPhotoUrl: String? = null,
    onProfileClick: () -> Unit = {},
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val initialPendingTarget = remember(isPreview, initialSelectedRoomId, initialDirectRoom) {
        if (isPreview || initialSelectedRoomId != null || initialDirectRoom != null) {
            null
        } else {
            VenueChatBridge.peekPendingTarget()
        }
    }
    var pendingVenueRoom by remember { mutableStateOf(initialPendingTarget?.room) }
    var selectedFilter by rememberSaveable {
        mutableStateOf(
            when {
                initialPendingTarget != null -> ChatInboxFilter.ALL
                initialTab == ChatTab.KOMUNITAS -> ChatInboxFilter.GROUPS
                else -> ChatInboxFilter.ALL
            },
        )
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedRoomId by rememberSaveable {
        mutableStateOf(initialPendingTarget?.roomId ?: initialSelectedRoomId ?: initialDirectRoom?.id)
    }
    var showGroupInfo by rememberSaveable(selectedRoomId) { mutableStateOf(false) }
    var showAllMembers by rememberSaveable(selectedRoomId, showGroupInfo) { mutableStateOf(false) }
    var deleteDmTarget by remember { mutableStateOf<ChatRoomUiModel?>(null) }
    var isDeletingDm by remember { mutableStateOf(false) }
    var selectedRoomIdsForBatch by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var showBatchDeleteDialog by remember { mutableStateOf(false) }
    var isBatchProcessing by remember { mutableStateOf(false) }
    var composeStage by rememberSaveable { mutableStateOf(ChatComposeStage.NONE) }
    var isCreatingCommunity by remember { mutableStateOf(false) }
    var createCommunityError by remember { mutableStateOf<String?>(null) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }

    val previewContacts = remember {
        listOf(
            FollowingFriend("u_kenangan", "KenanganTerindah", username = "kenangan.lari"),
            FollowingFriend("u_monster", "Monster Basket", username = "monster_basket"),
        )
    }
    var followingFriends by remember {
        mutableStateOf(if (isPreview) previewContacts else emptyList())
    }
    var isLoadingContacts by remember { mutableStateOf(!isPreview) }
    var followedUserIds by remember {
        mutableStateOf(if (isPreview) setOf("u_kenangan") else emptySet())
    }
    val currentUser = if (isPreview) null else currentUserOrNull()
    val currentUserId = currentUser?.uid ?: "me"
    val currentUserName = remember(currentUser?.uid, currentUser?.displayName) {
        currentUser.resolveDisplayName("Anda")
    }

    val currentAuthUid = currentUser?.uid?.trim().orEmpty()
    var remoteRooms by remember(isPreview, currentAuthUid) {
        val cachedRooms = if (
            !isPreview &&
            currentAuthUid.isNotEmpty() &&
            LocalRemoteChatRoomsOwnerUid == currentAuthUid
        ) {
            LocalRemoteChatRoomsCache
        } else {
            emptyList()
        }
        mutableStateOf(if (isPreview) DefaultChatRooms else cachedRooms)
    }
    var hasLoadedRemoteRooms by remember(currentAuthUid) {
        val hasCached = !isPreview &&
            currentAuthUid.isNotEmpty() &&
            LocalRemoteChatRoomsOwnerUid == currentAuthUid &&
            LocalRemoteChatRoomsCache.isNotEmpty()
        mutableStateOf(hasCached)
    }
    var seenRemoteGroupIds by remember(currentUser?.uid) { mutableStateOf<Set<String>>(emptySet()) }
    var clearedArchivedGroupIds by remember(currentUser?.uid) { mutableStateOf<Set<String>>(emptySet()) }
    var locallyDeletedAtByRoom by remember(currentUser?.uid) {
        mutableStateOf<Map<String, Long>>(emptyMap())
    }
    var lastObservedUserId by remember { mutableStateOf(currentUserId) }

    if (!isPreview) {
        // Isolasi lintas akun: saat currentUserId aktif atau berganti, buang seluruh cache lokal bukan milik akun ini
        LaunchedEffect(currentUserId) {
            val ineligibleRoomIds = LocalChatRooms
                .filterNot { isLocalChatRoomEligibleForUser(it, currentUserId) }
                .map { it.id }
                .toSet()
            if (ineligibleRoomIds.isNotEmpty()) {
                LocalChatRooms.removeAll { it.id in ineligibleRoomIds }
                ineligibleRoomIds.forEach { LocalChatMessages.remove(it) }
            }
            val orphanMessageRoomIds = LocalChatMessages.keys.filter { msgRoomId ->
                val matchesLocal = LocalChatRooms.any { it.id == msgRoomId }
                val matchesDirect = isDirectRoomIdForUser(msgRoomId, currentUserId)
                !matchesLocal && !matchesDirect
            }
            orphanMessageRoomIds.forEach { LocalChatMessages.remove(it) }

            if (pendingVenueRoom != null && !isLocalChatRoomEligibleForUser(pendingVenueRoom!!, currentUserId)) {
                pendingVenueRoom = null
            }

            if (lastObservedUserId != currentUserId) {
                lastObservedUserId = currentUserId
                if (LocalRemoteChatRoomsOwnerUid != currentUserId) {
                    LocalRemoteChatRoomsCache = emptyList()
                    LocalRemoteChatRoomsOwnerUid = null
                }
                remoteRooms = if (LocalRemoteChatRoomsOwnerUid == currentUserId) {
                    LocalRemoteChatRoomsCache
                } else {
                    emptyList()
                }
                hasLoadedRemoteRooms = LocalRemoteChatRoomsOwnerUid == currentUserId && LocalRemoteChatRoomsCache.isNotEmpty()
                seenRemoteGroupIds = emptySet()
                clearedArchivedGroupIds = emptySet()
                showGroupInfo = false
                showAllMembers = false
                composeStage = ChatComposeStage.NONE
                deleteDmTarget = null
                isDeletingDm = false
                selectedRoomIdsForBatch = emptyList()
                showBatchDeleteDialog = false
                isBatchProcessing = false
                locallyDeletedAtByRoom = emptyMap()
                selectedRoomId = initialSelectedRoomId?.trim()?.takeIf { it.isNotEmpty() }
                    ?: initialDirectRoom?.id
            }
        }

        LaunchedEffect(initialSelectedRoomId) {
            val targetId = initialSelectedRoomId?.trim().orEmpty()
            if (targetId.isNotEmpty()) {
                selectedRoomId = targetId
            }
        }

        LaunchedEffect(initialSelectedRoomId, initialDirectRoom) {
            if (initialSelectedRoomId == null && initialDirectRoom == null) {
                VenueChatBridge.consumePendingTarget()?.let { target ->
                    if (isLocalChatRoomEligibleForUser(target.room, currentUserId)) {
                        pendingVenueRoom = target.room
                        selectedFilter = ChatInboxFilter.ALL
                        selectedRoomId = target.roomId
                    }
                }
            }
        }

        LaunchedEffect(currentUser?.uid) {
            isLoadingContacts = true
            syncCurrentUserToFirestore()
            seedInitialFirestoreCollectionsIfNeeded {
                loadFirebaseFriends(
                    uid = currentUser?.uid,
                    currentUserName = currentUserName,
                    onResult = { loaded ->
                        followingFriends = loaded
                        isLoadingContacts = false
                    },
                    onError = {
                        isLoadingContacts = false
                    },
                )
            }
            loadFirebaseFriends(
                uid = currentUser?.uid,
                currentUserName = currentUserName,
                onResult = { loaded ->
                    followingFriends = loaded
                    isLoadingContacts = false
                },
                onError = {
                    isLoadingContacts = false
                },
            )
        }

        // Dengarkan sub-koleksi murni `users/{currentUserId}/following` khusus filter Permintaan
        DisposableEffect(currentUser?.uid) {
            var followingReg: ListenerRegistration? = null
            val uid = currentUser?.uid?.trim().orEmpty()
            if (uid.isNotEmpty()) {
                try {
                    followingReg = FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(uid)
                        .collection("following")
                        .addRefreshableSnapshotListener(refreshRegistry) { snap, error ->
                            if (error != null) {
                                Log.e(
                                    TAG_CHAT_SCREEN,
                                    "Gagal mendengarkan daftar following: ${error.message}",
                                    error,
                                )
                                return@addRefreshableSnapshotListener
                            }
                            followedUserIds = snap?.documents.orEmpty()
                                .mapNotNull { doc ->
                                    val explicitUid = (doc.getString("uid") ?: "").trim()
                                    val resolved = explicitUid.ifEmpty { doc.id.trim() }
                                    resolved.takeIf(::isValidChatUserUid)
                                }
                                .toSet()
                        }
                } catch (e: Exception) {
                    Log.e(TAG_CHAT_SCREEN, "Exception saat pasang listener following: ${e.message}", e)
                }
            } else {
                followedUserIds = emptySet()
            }
            onDispose { followingReg?.remove() }
        }

        // Dengarkan koleksi chats di Firestore untuk akun yang sedang login
        DisposableEffect(currentUser?.uid, currentUserName) {
            var registration: ListenerRegistration? = null
            try {
                registration = FirebaseFirestore.getInstance()
                    .collection(CHAT_COLLECTION)
                    .orderBy("updatedAt", Query.Direction.DESCENDING)
                    .limit(50)
                    .addRefreshableSnapshotListener(refreshRegistry) { snap, error ->
                        if (error != null) {
                            Log.e(
                                TAG_CHAT_SCREEN,
                                "Gagal mendengarkan daftar chat: ${error.message}",
                                error,
                            )
                            return@addRefreshableSnapshotListener
                        }
                        if (snap != null) {
                            val dateFmt = SimpleDateFormat("d/M", Locale.getDefault())
                            val parsedRooms = snap.documents.mapNotNull { doc ->
                                val data = doc.getData(
                                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                                ).orEmpty()
                                val rawName = (data["name"] as? String)?.takeIf { it.isNotBlank() }
                                    ?: return@mapNotNull null
                                val isGroup = (data["isGroup"] as? Boolean) ?: false
                                val memberIds = sanitizeChatParticipantIds(
                                    (data["participantIds"] as? List<*>)
                                        .orEmpty()
                                        .filterIsInstance<String>(),
                                )
                                val memberNames = (data["participantNames"] as? List<*>)
                                    .orEmpty()
                                    .filterIsInstance<String>()

                                val removedInfo = if (isGroup) {
                                    extractSelfRemovedAtInfo(doc, data, currentUserId)
                                } else {
                                    SelfRemovedAtInfo(0L, 0L, 0)
                                }
                                val isActiveGroupMember = isGroup &&
                                    isValidChatUserUid(currentUserId) &&
                                    currentUserId in memberIds
                                val isArchivedGroupMember = isGroup &&
                                    isValidChatUserUid(currentUserId) &&
                                    !isActiveGroupMember &&
                                    removedInfo.millis > 0L

                                // Tampilkan room yang diikuti aktif ATAU komunitas arsip mantan anggota
                                val isEligible = if (isGroup) {
                                    isActiveGroupMember || isArchivedGroupMember
                                } else {
                                    (isValidChatUserUid(currentUserId) && currentUserId in memberIds) ||
                                        isDirectRoomIdForUser(doc.id, currentUserId)
                                }
                                if (!isEligible) return@mapNotNull null

                                val displayName = resolveChatRoomDisplayName(
                                    fallbackName = rawName,
                                    isGroup = isGroup,
                                    participantNames = memberNames,
                                    currentUserName = currentUserName,
                                )
                                val statusOrMembers = when {
                                    isArchivedGroupMember -> "${memberIds.size.coerceAtLeast(0)} anggota"
                                    isGroup -> {
                                        val others = memberNames.filterNot {
                                            it.equals(currentUserName, ignoreCase = true) ||
                                                it.equals("Anda", ignoreCase = true)
                                        }
                                        if (others.isNotEmpty()) {
                                            (listOf("Anda") + others).joinToString(",")
                                        } else {
                                            (data["statusOrMembers"] as? String)?.takeIf { it.isNotBlank() }
                                                ?: "${memberIds.size.coerceAtLeast(1)} anggota"
                                        }
                                    }
                                    else -> (data["statusOrMembers"] as? String) ?: "Akun diikuti"
                                }
                                // Anti-bocor: mantan anggota tidak pernah menerima lastMessage/dateLabel live dari server
                                val lastMsg = if (isArchivedGroupMember) {
                                    ARCHIVED_COMMUNITY_INBOX_PREVIEW
                                } else {
                                    (data["lastMessage"] as? String).orEmpty()
                                }
                                val dateStr = if (isArchivedGroupMember) {
                                    if (removedInfo.millis > 0L) {
                                        dateFmt.format(Date(removedInfo.millis))
                                    } else {
                                        ""
                                    }
                                } else {
                                    (data["dateLabel"] as? String).orEmpty()
                                }
                                val photoUrl = (data["photoUrl"] as? String)?.trim().orEmpty()
                                val createdBy = (data["createdBy"] as? String)?.trim().orEmpty()
                                val ownerId = (data["ownerId"] as? String)?.trim().orEmpty()
                                val adminIds = sanitizeChatParticipantIds(
                                    (data["adminIds"] as? List<*>)
                                        .orEmpty()
                                        .filterIsInstance<String>(),
                                )
                                val historyInfo = if (isGroup) {
                                    extractSelfHistoryVisibleFromInfo(doc, data, currentUserId)
                                } else {
                                    SelfHistoryVisibleFromInfo(0L, 0L, 0, false)
                                }
                                val updatedAtMillis = doc.getTimestamp(
                                    "updatedAt",
                                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                                )?.toDate()?.time ?: 0L
                                val myDeletedAtMillis = extractSelfDeletedAtMillis(data, currentUserId)
                                val parsedRoom = ChatRoomUiModel(
                                    id = doc.id,
                                    name = displayName,
                                    isGroup = isGroup,
                                    statusOrMembers = statusOrMembers,
                                    lastMessage = lastMsg,
                                    dateLabel = dateStr,
                                    avatarColorHex = if (isGroup) 0xFFE05A47L else 0xFF5B7CFAL,
                                    participantIds = memberIds,
                                    participantNames = memberNames,
                                    photoUrl = photoUrl,
                                    createdBy = createdBy,
                                    adminIds = adminIds,
                                    updatedAtMillis = updatedAtMillis,
                                    myDeletedAtMillis = myDeletedAtMillis,
                                    myRemovedAtMillis = if (isArchivedGroupMember) removedInfo.millis else 0L,
                                    myRemovedAtSeconds = if (isArchivedGroupMember) removedInfo.serverSeconds else 0L,
                                    myRemovedAtNanoseconds = if (isArchivedGroupMember) removedInfo.serverNanoseconds else 0,
                                    isArchivedMember = isArchivedGroupMember,
                                    ownerId = ownerId,
                                    myHistoryVisibleFromMillis = historyInfo.millis,
                                    myHistoryVisibleFromSeconds = historyInfo.serverSeconds,
                                    myHistoryVisibleFromNanoseconds = historyInfo.serverNanoseconds,
                                    hasHistoryFullReset = historyInfo.hasFullReset,
                                )
                                if (isGroup) {
                                    parsedRoom
                                } else {
                                    parsedRoom.copy(
                                        otherUserId = extractOtherDirectParticipantUid(parsedRoom, currentUserId),
                                    )
                                }
                            }
                            remoteRooms = parsedRooms
                            hasLoadedRemoteRooms = true
                            if (isValidChatUserUid(currentUserId)) {
                                LocalRemoteChatRoomsOwnerUid = currentUserId
                                LocalRemoteChatRoomsCache = parsedRooms
                            }
                            val allRemoteGroupIds = parsedRooms
                                .asSequence()
                                .filter { it.isGroup }
                                .map { it.id }
                                .toSet()
                            val activeGroupIds = parsedRooms
                                .asSequence()
                                .filter { it.isGroup && !it.isArchivedMember }
                                .map { it.id }
                                .toSet()
                            val archivedGroupsById = parsedRooms
                                .asSequence()
                                .filter { it.isGroup && it.isArchivedMember }
                                .associateBy { it.id }
                            if (allRemoteGroupIds.isNotEmpty()) {
                                seenRemoteGroupIds += allRemoteGroupIds
                            }

                            // Jaga LocalChatRooms bersih hanya untuk room aktif milik user (VenueRepository aman)
                            val staleLocalIds = LocalChatRooms
                                .filter { localRoom ->
                                    !isLocalChatRoomEligibleForUser(localRoom, currentUserId) ||
                                        (localRoom.isGroup && localRoom.id !in activeGroupIds)
                                }
                                .map { it.id }
                                .toSet()
                            if (staleLocalIds.isNotEmpty()) {
                                LocalChatRooms.removeAll { it.id in staleLocalIds }
                                staleLocalIds.forEach { staleId ->
                                    val archivedRoom = archivedGroupsById[staleId]
                                    if (archivedRoom != null) {
                                        val existingLocalMsgs = LocalChatMessages[staleId]
                                        if (existingLocalMsgs != null) {
                                            val trimmedMsgs = existingLocalMsgs.filter {
                                                it.createdAtMillis <= archivedRoom.myRemovedAtMillis
                                            }
                                            if (trimmedMsgs.isEmpty()) {
                                                LocalChatMessages.remove(staleId)
                                            } else {
                                                LocalChatMessages[staleId] = trimmedMsgs
                                            }
                                        }
                                    } else {
                                        LocalChatMessages.remove(staleId)
                                    }
                                    if (pendingVenueRoom?.id == staleId) {
                                        pendingVenueRoom = null
                                    }
                                }
                            }
                        }
                    }
            } catch (e: Exception) {
                Log.e(TAG_CHAT_SCREEN, "Exception saat pasang listener daftar chat: ${e.message}", e)
            }
            onDispose { registration?.remove() }
        }
    }

    val liveProfiles by LiveUserProfileCache.profiles.collectAsState()

    val eligibleLocalRooms = remember(
        isPreview,
        LocalChatRooms.toList(),
        currentUserId,
        remoteRooms,
        hasLoadedRemoteRooms,
    ) {
        if (isPreview) {
            emptyList()
        } else {
            filterLocalChatRoomsForUser(
                localRooms = LocalChatRooms.toList(),
                currentUserId = currentUserId,
                remoteRooms = remoteRooms,
                hasLoadedRemoteRooms = hasLoadedRemoteRooms,
            )
        }
    }

    val eligiblePendingVenueRoom = remember(
        isPreview,
        pendingVenueRoom,
        currentUserId,
        remoteRooms,
        hasLoadedRemoteRooms,
    ) {
        val candidate = pendingVenueRoom ?: return@remember null
        if (isPreview) {
            candidate
        } else {
            filterLocalChatRoomsForUser(
                localRooms = listOf(candidate),
                currentUserId = currentUserId,
                remoteRooms = remoteRooms,
                hasLoadedRemoteRooms = hasLoadedRemoteRooms,
            ).firstOrNull()
        }
    }

    val selectedGroupParticipantIds = remember(
        remoteRooms,
        eligibleLocalRooms,
        eligiblePendingVenueRoom,
        selectedRoomId,
    ) {
        val roomId = selectedRoomId?.trim().orEmpty()
        if (roomId.isEmpty()) {
            emptyList()
        } else {
            val room = remoteRooms.firstOrNull { it.id == roomId }
                ?: eligibleLocalRooms.firstOrNull { it.id == roomId }
                ?: eligiblePendingVenueRoom?.takeIf { it.id == roomId }
            if (room?.isGroup == true) {
                sanitizeChatParticipantIds(room.participantIds)
            } else {
                emptyList()
            }
        }
    }

    val profileUidsToLoad = remember(
        remoteRooms,
        eligibleLocalRooms,
        eligiblePendingVenueRoom,
        initialDirectRoom,
        followingFriends,
        selectedGroupParticipantIds,
        currentUserId,
    ) {
        buildList {
            if (isValidChatUserUid(currentUserId)) add(currentUserId)
            addAll(selectedGroupParticipantIds)
            (remoteRooms + eligibleLocalRooms + listOfNotNull(eligiblePendingVenueRoom, initialDirectRoom))
                .forEach { room ->
                    val otherUid = extractOtherDirectParticipantUid(room, currentUserId)
                    if (otherUid.isNotEmpty()) add(otherUid)
                }
            followingFriends.forEach { friend ->
                val uid = friend.uid.trim()
                if (isValidChatUserUid(uid)) add(uid)
            }
        }.distinct()
    }

    LaunchedEffect(isPreview, profileUidsToLoad) {
        if (!isPreview && profileUidsToLoad.isNotEmpty()) {
            LiveUserProfileCache.ensureLoaded(profileUidsToLoad)
        }
    }

    val liveOwnProfile = if (isValidChatUserUid(currentUserId)) liveProfiles[currentUserId] else null
    val resolvedTopBarDisplayName = if (isPreview) {
        userDisplayName.trim().ifEmpty { "Budi Siregar" }
    } else {
        liveOwnProfile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: userDisplayName.trim().takeIf { it.isNotEmpty() }
            ?: currentUser?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: currentUserName
    }
    val resolvedTopBarPhotoUrl = if (isPreview) {
        userPhotoUrl?.trim()?.takeIf { it.isNotEmpty() }
    } else {
        liveOwnProfile?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: userPhotoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: currentUser?.photoUrl?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    }

    val preparedContacts = remember(followingFriends, currentUserId, liveProfiles) {
        prepareChatContacts(
            friends = followingFriends,
            currentUserId = currentUserId,
            liveProfiles = liveProfiles,
        )
    }

    com.example.olahragakuy.ui.components.RegisterKuyRefresh {
        if (!isPreview) followingFriends = refreshFirebaseFriends(currentUser?.uid, currentUserName)
    }

    val allRooms = remember(
        isPreview,
        eligibleLocalRooms,
        remoteRooms,
        liveProfiles,
        currentUserId,
        initialDirectRoom,
        eligiblePendingVenueRoom,
        locallyDeletedAtByRoom,
    ) {
        if (isPreview) {
            remoteRooms.map { room ->
                val localDeletedAt = locallyDeletedAtByRoom[room.id] ?: 0L
                if (localDeletedAt > room.myDeletedAtMillis) {
                    room.copy(myDeletedAtMillis = localDeletedAt)
                } else {
                    room
                }
            }
        } else {
            val combinedHydrated = (
                remoteRooms +
                    eligibleLocalRooms +
                    listOfNotNull(eligiblePendingVenueRoom, initialDirectRoom)
                ).map { rawRoom ->
                    val hydrated = hydrateChatRoomWithLiveProfiles(rawRoom, currentUserId, liveProfiles)
                    val localDeletedAt = locallyDeletedAtByRoom[hydrated.id] ?: 0L
                    if (localDeletedAt > hydrated.myDeletedAtMillis) {
                        hydrated.copy(myDeletedAtMillis = localDeletedAt)
                    } else {
                        hydrated
                    }
                }
            deduplicateChatRooms(
                rooms = combinedHydrated,
                currentUserId = currentUserId,
            )
        }
    }

    val unreadCountsByRoom = if (isPreview) emptyMap() else RealtimeBadgeStore.unreadChatCountsByRoom

    val visibleInboxRooms = remember(
        allRooms,
        selectedFilter,
        searchQuery,
        currentUserId,
        followedUserIds,
        unreadCountsByRoom,
    ) {
        filterInboxChatRooms(
            rooms = allRooms,
            filter = selectedFilter,
            query = searchQuery,
            currentUserId = currentUserId,
            followedUserIds = followedUserIds,
            unreadCountsByRoom = unreadCountsByRoom,
        )
    }

    val selectedRoomIdSet = remember(selectedRoomIdsForBatch) { selectedRoomIdsForBatch.toSet() }
    val isSelectionMode = selectedRoomIdsForBatch.isNotEmpty()
    val selectedBatchRooms = remember(visibleInboxRooms, selectedRoomIdSet) {
        visibleInboxRooms.filter { it.id in selectedRoomIdSet }
    }
    val batchSelectionSummary = remember(selectedBatchRooms) {
        classifyInboxSelection(
            selectedBatchRooms.map { room ->
                InboxSelectableRoomMeta(
                    roomId = room.id,
                    isGroup = room.isGroup,
                    isArchivedMember = room.isArchivedMember,
                )
            },
        )
    }

    LaunchedEffect(visibleInboxRooms, selectedRoomIdsForBatch) {
        if (selectedRoomIdsForBatch.isNotEmpty()) {
            val visibleIds = visibleInboxRooms.asSequence().map { it.id }.toSet()
            val pruned = selectedRoomIdsForBatch.filter { it in visibleIds }
            if (pruned.size != selectedRoomIdsForBatch.size) {
                selectedRoomIdsForBatch = pruned
                if (pruned.isEmpty()) {
                    showBatchDeleteDialog = false
                }
            }
        }
    }

    val activeRoom = remember(
        allRooms,
        selectedRoomId,
        initialDirectRoom,
        eligiblePendingVenueRoom,
        liveProfiles,
        currentUserId,
        locallyDeletedAtByRoom,
    ) {
        val found = allRooms.firstOrNull { it.id == selectedRoomId }
            ?: eligiblePendingVenueRoom?.takeIf { it.id == selectedRoomId }
            ?: initialDirectRoom?.takeIf { it.id == selectedRoomId }
        found?.let { room ->
            val hydrated = hydrateChatRoomWithLiveProfiles(room, currentUserId, liveProfiles)
            val localDeletedAt = locallyDeletedAtByRoom[hydrated.id] ?: 0L
            if (localDeletedAt > hydrated.myDeletedAtMillis) {
                hydrated.copy(myDeletedAtMillis = localDeletedAt)
            } else {
                hydrated
            }
        }
    }

    val shouldReturnDirectlyOnBack = exitOnDetailBack || returnDirectlyOnBack

    // Deteksi real-time transisi ke mode arsip (keluar/di-kick) vs penghapusan permanen komunitas
    if (!isPreview) {
        LaunchedEffect(hasLoadedRemoteRooms, remoteRooms, selectedRoomId, seenRemoteGroupIds) {
            if (!hasLoadedRemoteRooms) return@LaunchedEffect
            val remoteAllGroupIds = remoteRooms.asSequence()
                .filter { it.isGroup }
                .map { it.id }
                .toSet()
            val remoteActiveGroupIds = remoteRooms.asSequence()
                .filter { it.isGroup && !it.isArchivedMember }
                .map { it.id }
                .toSet()
            val archivedGroups = remoteRooms.filter { it.isGroup && it.isArchivedMember }
            val archivedGroupIds = archivedGroups.asSequence().map { it.id }.toSet()

            // Jika user di-re-add ke grup tertentu, reset penanda arsip & hapus lokal lama yang sudah dibersihkan
            if (clearedArchivedGroupIds.any { it in remoteActiveGroupIds }) {
                clearedArchivedGroupIds = clearedArchivedGroupIds - remoteActiveGroupIds
            }
            if (locallyDeletedAtByRoom.keys.any { it in remoteActiveGroupIds }) {
                locallyDeletedAtByRoom = locallyDeletedAtByRoom - remoteActiveGroupIds
            }

            // Transisi halus untuk komunitas yang kini berstatus mantan anggota (arsip read-only):
            // JANGAN mengusir user dari ChatDetailContent; cukup bersihkan badge & pangkas pesan lokal pasca-removedAt
            val newlyArchivedGroups = archivedGroups.filter { it.id !in clearedArchivedGroupIds }
            if (newlyArchivedGroups.isNotEmpty()) {
                newlyArchivedGroups.forEach { archivedRoom ->
                    LocalChatRooms.removeAll { it.id == archivedRoom.id }
                    if (pendingVenueRoom?.id == archivedRoom.id) {
                        pendingVenueRoom = null
                    }
                    val existingLocalMsgs = LocalChatMessages[archivedRoom.id]
                    if (existingLocalMsgs != null) {
                        val trimmed = existingLocalMsgs.filter {
                            it.createdAtMillis <= archivedRoom.myRemovedAtMillis
                        }
                        if (trimmed.isEmpty()) {
                            LocalChatMessages.remove(archivedRoom.id)
                        } else {
                            LocalChatMessages[archivedRoom.id] = trimmed
                        }
                    }
                    RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
                        userId = currentUserId,
                        roomId = archivedRoom.id,
                        clearedAtMillis = archivedRoom.myRemovedAtMillis.takeIf { it > 0L }
                            ?: System.currentTimeMillis(),
                        context = context,
                    )
                }
                clearedArchivedGroupIds = clearedArchivedGroupIds + newlyArchivedGroups.map { it.id }
            }

            // Grup yang benar-benar hilang permanen dari server (dihapus Admin atau 0 anggota tersisa)
            val vanishedSeenGroupIds = seenRemoteGroupIds - remoteAllGroupIds
            val staleLocalGroupIds = LocalChatRooms.asSequence()
                .filter { it.isGroup && it.id !in remoteAllGroupIds }
                .map { it.id }
                .toSet()
            val permanentlyRemovedGroupIds = (vanishedSeenGroupIds + staleLocalGroupIds) - archivedGroupIds

            if (permanentlyRemovedGroupIds.isNotEmpty()) {
                LocalChatRooms.removeAll { it.isGroup && it.id in permanentlyRemovedGroupIds }
                permanentlyRemovedGroupIds.forEach { vanishedId ->
                    LocalChatMessages.remove(vanishedId)
                    if (pendingVenueRoom?.id == vanishedId) {
                        pendingVenueRoom = null
                    }
                    RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
                        userId = currentUserId,
                        roomId = vanishedId,
                        context = context,
                    )
                }
                seenRemoteGroupIds = seenRemoteGroupIds - permanentlyRemovedGroupIds
                clearedArchivedGroupIds = clearedArchivedGroupIds - permanentlyRemovedGroupIds
            }

            val activeId = selectedRoomId?.trim().orEmpty()
            val isActivePermanentlyDeletedGroup = activeId.isNotEmpty() && (
                activeId in permanentlyRemovedGroupIds ||
                    (activeId.startsWith("group_") && activeId !in remoteAllGroupIds)
                )
            if (isActivePermanentlyDeletedGroup) {
                RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
                    userId = currentUserId,
                    roomId = activeId,
                    context = context,
                )
                showGroupInfo = false
                val feedback = AppStringsProvider.get(context).chat.communityDeletedFeedback
                if (shouldReturnDirectlyOnBack) {
                    Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                    onBack()
                } else {
                    selectedRoomId = null
                    snackbarHostState.showSnackbar(feedback)
                }
            }
        }
    }

    val markCommunityArchivedLocally: (ChatRoomUiModel, Long, Boolean) -> Unit = { room, nowMillis, alsoDeleteForSelf ->
        val dateStr = SimpleDateFormat("d/M", Locale.getDefault()).format(Date(nowMillis))
        val remainingIds = sanitizeChatParticipantIds(room.participantIds).filterNot { it == currentUserId }
        val nextDeletedAt = if (alsoDeleteForSelf) maxOf(nowMillis, room.updatedAtMillis) else room.myDeletedAtMillis
        val updatedRemote = remoteRooms.map { existing ->
            if (existing.id == room.id) {
                existing.copy(
                    participantIds = remainingIds,
                    statusOrMembers = "${remainingIds.size.coerceAtLeast(0)} anggota",
                    lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
                    dateLabel = dateStr,
                    myRemovedAtMillis = maxOf(existing.myRemovedAtMillis, nowMillis),
                    myDeletedAtMillis = nextDeletedAt,
                    isArchivedMember = true,
                )
            } else {
                existing
            }
        }
        remoteRooms = updatedRemote
        if (!isPreview && isValidChatUserUid(currentUserId)) {
            LocalRemoteChatRoomsOwnerUid = currentUserId
            LocalRemoteChatRoomsCache = updatedRemote
        }
        LocalChatRooms.removeAll { it.id == room.id }
        if (alsoDeleteForSelf) {
            locallyDeletedAtByRoom = locallyDeletedAtByRoom + (room.id to nextDeletedAt)
            LocalChatMessages.remove(room.id)
        } else {
            val existingLocalMsgs = LocalChatMessages[room.id]
            if (existingLocalMsgs != null) {
                val trimmed = existingLocalMsgs.filter { it.createdAtMillis <= nowMillis }
                if (trimmed.isEmpty()) {
                    LocalChatMessages.remove(room.id)
                } else {
                    LocalChatMessages[room.id] = trimmed
                }
            }
        }
        if (pendingVenueRoom?.id == room.id) {
            pendingVenueRoom = null
        }
        if (!isPreview) {
            RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
                userId = currentUserId,
                roomId = room.id,
                clearedAtMillis = nowMillis,
                context = context,
            )
        }
    }

    val markRoomSelfDeletedLocally: (ChatRoomUiModel, Long) -> Unit = { room, nowMillis ->
        val deletedAtMillis = maxOf(nowMillis, room.updatedAtMillis, room.myRemovedAtMillis)
        locallyDeletedAtByRoom = locallyDeletedAtByRoom + (room.id to deletedAtMillis)
        LocalChatRooms.removeAll { it.id == room.id }
        LocalChatMessages.remove(room.id)
        if (pendingVenueRoom?.id == room.id) {
            pendingVenueRoom = null
        }
        if (!isPreview) {
            RealtimeBadgeStore.clearChatRoomAfterDeleteOrLeave(
                userId = currentUserId,
                roomId = room.id,
                clearedAtMillis = deletedAtMillis,
                context = context,
            )
        }
    }

    val toggleBatchRoomSelection: (ChatRoomUiModel) -> Unit = { room ->
        if (!isBatchProcessing) {
            selectedRoomIdsForBatch = if (room.id in selectedRoomIdSet) {
                selectedRoomIdsForBatch.filterNot { it == room.id }
            } else {
                selectedRoomIdsForBatch + room.id
            }
        }
    }

    val executeBatchAction: (exitOnlyForActiveCommunities: Boolean) -> Unit = { exitOnly ->
        val targets = selectedBatchRooms.toList()
        if (targets.isEmpty() || isBatchProcessing) {
            showBatchDeleteDialog = false
            selectedRoomIdsForBatch = emptyList()
        } else {
            val finishBatchUi: (successCount: Int, failureCount: Int, lastError: String?) -> Unit =
                { successCount, failureCount, lastError ->
                    isBatchProcessing = false
                    showBatchDeleteDialog = false
                    selectedRoomIdsForBatch = emptyList()
                    val latestChatStrings = if (isPreview) chatStrings else AppStringsProvider.get(context).chat
                    val summaryMessage = when {
                        failureCount == 0 && exitOnly ->
                            if (successCount == 1) latestChatStrings.batchExitedSingleFeedback
                            else latestChatStrings.batchExitedMultiFeedback(successCount)
                        failureCount == 0 ->
                            if (successCount == 1) latestChatStrings.batchDeletedSingleFeedback
                            else latestChatStrings.batchDeletedMultiFeedback(successCount)
                        successCount > 0 ->
                            latestChatStrings.batchPartialFailure(successCount, failureCount, lastError.orEmpty())
                        else ->
                            lastError ?: latestChatStrings.batchProcessFailedFallback
                    }
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(summaryMessage)
                    }
                }

            if (isPreview) {
                val nowMillis = System.currentTimeMillis()
                targets.forEach { room ->
                    when {
                        !room.isGroup || room.isArchivedMember ->
                            markRoomSelfDeletedLocally(room, nowMillis)
                        exitOnly ->
                            markCommunityArchivedLocally(room, nowMillis, false)
                        else ->
                            markCommunityArchivedLocally(room, nowMillis, true)
                    }
                }
                finishBatchUi(targets.size, 0, null)
            } else {
                isBatchProcessing = true
                val activeLanguage = AppLanguageHolder.resolve(context)
                var remaining = targets.size
                var successCount = 0
                var failureCount = 0
                var lastError: String? = null

                fun onItemSettled(success: Boolean, errorMsg: String? = null) {
                    if (success) {
                        successCount++
                    } else {
                        failureCount++
                        if (!errorMsg.isNullOrBlank()) lastError = errorMsg
                    }
                    remaining--
                    if (remaining <= 0) {
                        finishBatchUi(successCount, failureCount, lastError)
                    }
                }

                targets.forEach { room ->
                    val actionNowMillis = System.currentTimeMillis()
                    when {
                        !room.isGroup -> {
                            GroupManagementRepository.deleteDirectChatForSelf(
                                roomId = room.id,
                                currentUserId = currentUserId,
                                onSuccess = {
                                    markRoomSelfDeletedLocally(room, actionNowMillis)
                                    onItemSettled(true)
                                },
                                onError = { err -> onItemSettled(false, err) },
                                language = activeLanguage,
                            )
                        }
                        room.isArchivedMember -> {
                            GroupManagementRepository.deleteCommunityForSelf(
                                roomId = room.id,
                                currentUserId = currentUserId,
                                onSuccess = {
                                    markRoomSelfDeletedLocally(room, actionNowMillis)
                                    onItemSettled(true)
                                },
                                onError = { err -> onItemSettled(false, err) },
                                language = activeLanguage,
                            )
                        }
                        exitOnly -> {
                            GroupManagementRepository.exitCommunity(
                                roomId = room.id,
                                actorUid = currentUserId,
                                onSuccess = { plan ->
                                    when (plan) {
                                        GroupExitPlan.DeleteGroup -> {
                                            seenRemoteGroupIds = seenRemoteGroupIds - room.id
                                            markRoomSelfDeletedLocally(room, actionNowMillis)
                                        }
                                        is GroupExitPlan.UpdateRemaining -> {
                                            markCommunityArchivedLocally(room, actionNowMillis, false)
                                        }
                                    }
                                    onItemSettled(true)
                                },
                                onError = { err -> onItemSettled(false, err) },
                                language = activeLanguage,
                            )
                        }
                        else -> {
                            GroupManagementRepository.exitAndDeleteCommunityForSelf(
                                roomId = room.id,
                                actorUid = currentUserId,
                                onSuccess = { plan ->
                                    when (plan) {
                                        GroupExitPlan.DeleteGroup -> {
                                            seenRemoteGroupIds = seenRemoteGroupIds - room.id
                                            markRoomSelfDeletedLocally(room, actionNowMillis)
                                        }
                                        is GroupExitPlan.UpdateRemaining -> {
                                            markCommunityArchivedLocally(room, actionNowMillis, true)
                                        }
                                    }
                                    onItemSettled(true)
                                },
                                onError = { err -> onItemSettled(false, err) },
                                language = activeLanguage,
                            )
                        }
                    }
                }
            }
        }
    }

    val handleDetailBack: () -> Unit = {
        showAllMembers = false
        showGroupInfo = false
        if (shouldReturnDirectlyOnBack) onBack() else selectedRoomId = null
    }

    BackHandler(enabled = selectedRoomId != null && showGroupInfo && !showAllMembers) {
        showGroupInfo = false
    }

    BackHandler(enabled = selectedRoomId != null && !showGroupInfo) {
        handleDetailBack()
    }

    BackHandler(enabled = selectedRoomId == null && composeStage != ChatComposeStage.NONE) {
        when (composeStage) {
            ChatComposeStage.NEW_CHAT -> composeStage = ChatComposeStage.NONE
            ChatComposeStage.CREATE_COMMUNITY -> if (!isCreatingCommunity) {
                createCommunityError = null
                composeStage = ChatComposeStage.NEW_CHAT
            }
            ChatComposeStage.NONE -> Unit
        }
    }

    BackHandler(enabled = selectedRoomId == null && composeStage == ChatComposeStage.NONE && isSelectionMode) {
        if (!isBatchProcessing) {
            showBatchDeleteDialog = false
            selectedRoomIdsForBatch = emptyList()
        }
    }

    when {
        activeRoom != null && activeRoom.isGroup && showGroupInfo -> {
            GroupInfoScreen(
                roomId = activeRoom.id,
                communityName = activeRoom.name,
                communityPhotoUrl = activeRoom.photoUrl,
                participantIds = activeRoom.participantIds,
                participantNames = activeRoom.participantNames,
                adminIds = activeRoom.adminIds,
                createdBy = activeRoom.createdBy,
                currentUserId = currentUserId,
                liveProfiles = liveProfiles,
                availableContacts = preparedContacts,
                onBack = {
                    showAllMembers = false
                    showGroupInfo = false
                },
                onCommunityMutated = { feedbackMessage ->
                    if (!isPreview) {
                        Toast.makeText(context, feedbackMessage, Toast.LENGTH_SHORT).show()
                    }
                },
                onExitedToArchive = { feedbackMessage ->
                    val nowMillis = System.currentTimeMillis()
                    markCommunityArchivedLocally(activeRoom, nowMillis, false)
                    showAllMembers = false
                    showGroupInfo = false
                    if (!isPreview) {
                        Toast.makeText(context, feedbackMessage, Toast.LENGTH_SHORT).show()
                    }
                },
                onExitedOrDeleted = { feedbackMessage ->
                    val closedId = activeRoom.id
                    val nowMillis = System.currentTimeMillis()
                    if (!activeRoom.isArchivedMember) {
                        seenRemoteGroupIds = seenRemoteGroupIds - closedId
                    }
                    markRoomSelfDeletedLocally(activeRoom, nowMillis)
                    showAllMembers = false
                    showGroupInfo = false
                    if (shouldReturnDirectlyOnBack) {
                        if (!isPreview) {
                            Toast.makeText(context, feedbackMessage, Toast.LENGTH_SHORT).show()
                        }
                        onBack()
                    } else {
                        selectedRoomId = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(feedbackMessage)
                        }
                    }
                },
                modifier = modifier,
                ownerId = activeRoom.ownerId,
                showAllMembers = showAllMembers,
                onShowAllMembersChange = { showAllMembers = it },
                onMemberProfileClick = onUserProfileClick,
            )
        }

        activeRoom != null -> {
            ChatDetailContent(
                room = activeRoom,
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                onBack = handleDetailBack,
                onOpenGroupInfo = {
                    if (activeRoom.isGroup) {
                        showGroupInfo = true
                    }
                },
                onRequestDeleteDirectChat = {
                    if (!activeRoom.isGroup) {
                        deleteDmTarget = activeRoom
                    }
                },
                onVenueDetailClick = { venueTitle ->
                    if (onOpenVenueFinder != null) {
                        onOpenVenueFinder(venueTitle)
                    } else {
                        notice = chatStrings.openingVenueDetail(venueTitle)
                    }
                },
                liveProfiles = liveProfiles,
                onUserProfileClick = onUserProfileClick,
                modifier = modifier,
            )
        }

        composeStage == ChatComposeStage.NEW_CHAT -> {
            NewChatScreen(
                contacts = preparedContacts,
                isLoadingContacts = isLoadingContacts,
                onCancel = { composeStage = ChatComposeStage.NONE },
                onOpenCreateCommunity = {
                    createCommunityError = null
                    composeStage = ChatComposeStage.CREATE_COMMUNITY
                },
                onSelectContact = { contact ->
                    composeStage = ChatComposeStage.NONE
                    val dmId = directChatRoomId(currentUserId, contact.uid)
                    val existing = allRooms.firstOrNull {
                        !it.isGroup && (
                            it.id == dmId ||
                                extractOtherDirectParticipantUid(it, currentUserId) == contact.uid.trim()
                            )
                    }
                    if (existing != null) {
                        selectedRoomId = existing.id
                    } else {
                        val newRoom = ChatRoomUiModel(
                            id = dmId,
                            name = contact.displayName,
                            isGroup = false,
                            statusOrMembers = if (contact.uid in followedUserIds) "Akun diikuti" else "Pesan langsung",
                            lastMessage = "Ketuk untuk mulai chat dengan ${contact.displayName}",
                            dateLabel = "",
                            participantIds = sanitizeChatParticipantIds(listOf(currentUserId, contact.uid)),
                            participantNames = listOf(currentUserName, contact.displayName).distinct(),
                            otherUserId = contact.uid.trim().takeIf(::isValidChatUserUid).orEmpty(),
                            username = contact.username.trim(),
                            photoUrl = contact.photoUrl.orEmpty().trim(),
                        )
                        LocalChatRooms.removeAll { it.id == newRoom.id }
                        LocalChatRooms.add(0, newRoom)
                        selectedRoomId = newRoom.id
                    }
                },
                modifier = modifier,
            )
        }

        composeStage == ChatComposeStage.CREATE_COMMUNITY -> {
            CreateCommunityScreen(
                contacts = preparedContacts,
                isLoadingContacts = isLoadingContacts,
                isSubmitting = isCreatingCommunity,
                errorMessage = createCommunityError,
                onCancel = {
                    if (!isCreatingCommunity) {
                        createCommunityError = null
                        composeStage = ChatComposeStage.NEW_CHAT
                    }
                },
                onCreateCommunity = { communityName, chosenMembers ->
                    if (isCreatingCommunity) return@CreateCommunityScreen
                    val todayLabel = SimpleDateFormat("d/M", Locale.getDefault()).format(Date())
                    val newGroup = createGroupChatRoom(
                        groupName = communityName,
                        selectedFriends = chosenMembers,
                        creatorId = currentUserId,
                        creatorName = currentUserName,
                        dateLabel = todayLabel,
                    )
                    if (isPreview) {
                        LocalChatRooms.removeAll { it.id == newGroup.id }
                        LocalChatRooms.add(0, newGroup)
                        composeStage = ChatComposeStage.NONE
                        selectedFilter = ChatInboxFilter.ALL
                        selectedRoomId = newGroup.id
                        return@CreateCommunityScreen
                    }
                    isCreatingCommunity = true
                    createCommunityError = null
                    try {
                        FirebaseFirestore.getInstance()
                            .collection(CHAT_COLLECTION)
                            .document(newGroup.id)
                            .set(
                                buildChatRoomFirestorePayload(
                                    name = newGroup.name,
                                    isGroup = true,
                                    statusOrMembers = newGroup.statusOrMembers,
                                    lastMessage = newGroup.lastMessage,
                                    dateLabel = newGroup.dateLabel,
                                    participantIds = newGroup.participantIds,
                                    participantNames = newGroup.participantNames,
                                    photoUrl = newGroup.photoUrl.ifBlank { null },
                                    createdBy = newGroup.createdBy.ifBlank { null },
                                    adminIds = newGroup.adminIds.ifEmpty { null },
                                    ownerId = newGroup.ownerId.ifBlank { newGroup.createdBy }.ifBlank { null },
                                ),
                                SetOptions.merge(),
                            )
                            .addOnSuccessListener {
                                isCreatingCommunity = false
                                LocalChatRooms.removeAll { it.id == newGroup.id }
                                LocalChatRooms.add(0, newGroup)
                                if (remoteRooms.none { it.id == newGroup.id }) {
                                    val updatedRemote = listOf(newGroup) + remoteRooms
                                    remoteRooms = updatedRemote
                                    if (isValidChatUserUid(currentUserId)) {
                                        LocalRemoteChatRoomsOwnerUid = currentUserId
                                        LocalRemoteChatRoomsCache = updatedRemote
                                    }
                                }
                                seenRemoteGroupIds += newGroup.id
                                composeStage = ChatComposeStage.NONE
                                selectedFilter = ChatInboxFilter.ALL
                                selectedRoomId = newGroup.id
                            }
                            .addOnFailureListener { err ->
                                isCreatingCommunity = false
                                createCommunityError = err.localizedMessage
                                    ?: AppStringsProvider.get(context).chat.createCommunityNetworkError
                                Log.e(
                                    TAG_CHAT_SCREEN,
                                    "Gagal menyimpan grup baru room=${newGroup.id}: ${err.message}",
                                    err,
                                )
                            }
                    } catch (e: Exception) {
                        isCreatingCommunity = false
                        createCommunityError = e.localizedMessage
                            ?: AppStringsProvider.get(context).chat.createCommunityGenericError
                        Log.e(TAG_CHAT_SCREEN, "Exception saat menyimpan grup baru: ${e.message}", e)
                    }
                },
                modifier = modifier,
            )
        }

        else -> {
            ChatListContent(
                rooms = visibleInboxRooms,
                unreadCountsByRoom = unreadCountsByRoom,
                selectedFilter = selectedFilter,
                onFilterChange = { selectedFilter = it },
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onRoomClick = { room ->
                    if (isSelectionMode) {
                        toggleBatchRoomSelection(room)
                    } else {
                        selectedRoomId = room.id
                    }
                },
                onRoomLongClick = { room ->
                    toggleBatchRoomSelection(room)
                },
                selectedRoomIds = selectedRoomIdSet,
                isBatchProcessing = isBatchProcessing,
                onExitSelectionMode = {
                    if (!isBatchProcessing) {
                        showBatchDeleteDialog = false
                        selectedRoomIdsForBatch = emptyList()
                    }
                },
                onRequestBatchDelete = {
                    if (!isBatchProcessing && selectedBatchRooms.isNotEmpty()) {
                        showBatchDeleteDialog = true
                    }
                },
                onOpenNewChat = {
                    createCommunityError = null
                    composeStage = ChatComposeStage.NEW_CHAT
                },
                onOpenSettings = { showSettingsDialog = true },
                onMarkAllRead = {
                    if (!isPreview) {
                        RealtimeBadgeStore.markAllChatRoomsRead(
                            userId = currentUserId,
                            roomIds = allRooms.filterNot { it.isArchivedMember }.map { it.id },
                            context = context,
                        )
                    }
                    val feedback = if (isPreview) {
                        chatStrings.allMarkedReadSnackbar
                    } else {
                        AppStringsProvider.get(context).chat.allMarkedReadSnackbar
                    }
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(feedback)
                    }
                },
                onBack = onBack,
                onProfileClick = onProfileClick,
                userDisplayName = resolvedTopBarDisplayName,
                userPhotoUrl = resolvedTopBarPhotoUrl,
                snackbarHostState = snackbarHostState,
                showBottomBar = showBottomBar,
                showBackButton = showBackButton,
                unreadChatCount = unreadChatCount,
                onSelectTab = onSelectTab,
                modifier = modifier,
            )
        }
    }

    if (showBatchDeleteDialog && batchSelectionSummary.mode != InboxBatchDeleteMode.NONE) {
        ChatBatchDeleteDialog(
            summary = batchSelectionSummary,
            selectedRooms = selectedBatchRooms,
            isProcessing = isBatchProcessing,
            onDismiss = {
                if (!isBatchProcessing) {
                    showBatchDeleteDialog = false
                }
            },
            onConfirmDeleteForSelf = { executeBatchAction(false) },
            onConfirmExitOnly = { executeBatchAction(true) },
            onConfirmExitAndDelete = { executeBatchAction(false) },
        )
    }

    deleteDmTarget?.let { target ->
        AlertDialog(
            onDismissRequest = {
                if (!isDeletingDm) {
                    deleteDmTarget = null
                }
            },
            containerColor = ChatSearchPillBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = chatStrings.deleteDmTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = chatStrings.deleteDmBody(target.name),
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingDm,
                    onClick = { deleteDmTarget = null },
                ) {
                    Text(
                        text = strings.common.cancel,
                        color = ChatMutedText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingDm,
                    onClick = {
                        val finishDeleteLocally: () -> Unit = {
                            markRoomSelfDeletedLocally(target, System.currentTimeMillis())
                            val wasOpenInDetail = selectedRoomId == target.id
                            deleteDmTarget = null
                            isDeletingDm = false
                            val feedback = if (isPreview) {
                                chatStrings.dmHistoryDeletedFeedback
                            } else {
                                AppStringsProvider.get(context).chat.dmHistoryDeletedFeedback
                            }
                            if (wasOpenInDetail) {
                                if (shouldReturnDirectlyOnBack) {
                                    if (!isPreview) {
                                        Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                                    }
                                    onBack()
                                } else {
                                    selectedRoomId = null
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(feedback)
                                    }
                                }
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(feedback)
                                }
                            }
                        }

                        if (isPreview) {
                            finishDeleteLocally()
                        } else {
                            isDeletingDm = true
                            GroupManagementRepository.deleteDirectChatForSelf(
                                roomId = target.id,
                                currentUserId = currentUserId,
                                onSuccess = {
                                    finishDeleteLocally()
                                },
                                onError = { errorMsg ->
                                    isDeletingDm = false
                                    deleteDmTarget = null
                                    if (selectedRoomId != null) {
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                                    } else {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(errorMsg)
                                        }
                                    }
                                },
                                language = AppLanguageHolder.resolve(context),
                            )
                        }
                    },
                ) {
                    if (isDeletingDm) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFF87171),
                        )
                    } else {
                        Text(
                            text = strings.common.delete,
                            color = Color(0xFFF87171),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = ChatSearchPillBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = chatStrings.settingsDialogTitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = chatStrings.settingsDialogBody,
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text(
                        text = strings.common.close,
                        color = HomeOrange,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
    }

    notice?.let { msg ->
        AlertDialog(
            onDismissRequest = { notice = null },
            containerColor = ChatSearchPillBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = { Text(strings.common.information, fontFamily = Poppins, fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontFamily = Poppins) },
            confirmButton = {
                TextButton(onClick = { notice = null }) {
                    Text(strings.common.gotIt, color = HomeOrange, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@Composable
private fun ChatBatchDeleteDialog(
    summary: InboxSelectionSummary,
    selectedRooms: List<ChatRoomUiModel>,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onConfirmDeleteForSelf: () -> Unit,
    onConfirmExitOnly: () -> Unit,
    onConfirmExitAndDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val deleteRed = Color(0xFFF87171)
    when (summary.mode) {
        InboxBatchDeleteMode.NONE -> Unit

        InboxBatchDeleteMode.ONLY_SELF_DELETABLE -> {
            val singleRoomName = selectedRooms.singleOrNull()?.name?.trim().orEmpty()
            val titleText = if (summary.totalCount == 1 && singleRoomName.isNotEmpty()) {
                chatStrings.batchDeleteSingleTitle(singleRoomName)
            } else {
                chatStrings.batchDeleteMultiChatsTitle(summary.totalCount)
            }
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ChatSearchPillBg,
                titleContentColor = Color.White,
                textContentColor = HomeText,
                title = {
                    Text(
                        text = titleText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                },
                text = {
                    Text(
                        text = chatStrings.batchDeleteSelfBody,
                        fontFamily = Poppins,
                        color = HomeText.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                },
                dismissButton = {
                    TextButton(
                        enabled = !isProcessing,
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = strings.common.cancel,
                            color = ChatMutedText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !isProcessing,
                        onClick = onConfirmDeleteForSelf,
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = deleteRed,
                            )
                        } else {
                            Text(
                                text = strings.common.delete,
                                color = deleteRed,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                },
            )
        }

        InboxBatchDeleteMode.ONLY_ACTIVE_COMMUNITIES -> {
            val singleName = selectedRooms.singleOrNull()?.name?.trim().orEmpty()
            val titleText = if (summary.activeCommunityCount == 1 && singleName.isNotEmpty()) {
                chatStrings.batchExitSingleCommunityTitle(singleName)
            } else {
                chatStrings.batchExitMultiCommunitiesTitle(summary.activeCommunityCount)
            }
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ChatSearchPillBg,
                titleContentColor = Color.White,
                textContentColor = HomeText,
                title = {
                    Text(
                        text = titleText,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                },
                text = {
                    Text(
                        text = chatStrings.batchExitCommunitiesBody,
                        fontFamily = Poppins,
                        color = HomeText.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                    ) {
                        TextButton(
                            enabled = !isProcessing,
                            onClick = onConfirmExitOnly,
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = HomeOrange,
                                )
                            } else {
                                Text(
                                    text = chatStrings.actionExitCommunity,
                                    color = HomeOrange,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        TextButton(
                            enabled = !isProcessing,
                            onClick = onConfirmExitAndDelete,
                        ) {
                            Text(
                                text = chatStrings.actionExitAndDeleteFromChat,
                                color = deleteRed,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        TextButton(
                            enabled = !isProcessing,
                            onClick = onDismiss,
                        ) {
                            Text(
                                text = strings.common.cancel,
                                color = ChatMutedText,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                },
            )
        }

        InboxBatchDeleteMode.MIXED -> {
            val selfDeletableCount = summary.directCount + summary.archivedCommunityCount
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ChatSearchPillBg,
                titleContentColor = Color.White,
                textContentColor = HomeText,
                title = {
                    Text(
                        text = chatStrings.batchMixedTitle(summary.totalCount),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                },
                text = {
                    Text(
                        text = chatStrings.batchMixedBody(selfDeletableCount, summary.activeCommunityCount),
                        fontFamily = Poppins,
                        color = HomeText.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                },
                dismissButton = {
                    TextButton(
                        enabled = !isProcessing,
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = strings.common.cancel,
                            color = ChatMutedText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !isProcessing,
                        onClick = onConfirmExitAndDelete,
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = deleteRed,
                            )
                        } else {
                            Text(
                                text = chatStrings.actionExitAndDeleteFromChat,
                                color = deleteRed,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                },
            )
        }
    }
}

private val ChatSearchBarHeight = 62.dp

/**
 * Menentukan apakah bar atas & bawah pada layar Daftar Chat harus dikunci tetap tampil penuh:
 * - User fokus atau sedang mengetik di Search Inbox,
 * - Dropdown kategori (`"Semua ▾"`) sedang terbuka, atau
 * - Mode Multi-Select (`"X dipilih"`) sedang aktif.
 */
fun shouldLockChatBarsExpanded(
    isSearchFocused: Boolean,
    searchQuery: String,
    isFilterMenuExpanded: Boolean,
    isSelectionMode: Boolean,
): Boolean = isSearchFocused || searchQuery.isNotBlank() || isFilterMenuExpanded || isSelectionMode

@Composable
private fun ChatListContent(
    rooms: List<ChatRoomUiModel>,
    unreadCountsByRoom: Map<String, Int>,
    selectedFilter: ChatInboxFilter,
    onFilterChange: (ChatInboxFilter) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRoomClick: (ChatRoomUiModel) -> Unit,
    onOpenNewChat: () -> Unit,
    onOpenSettings: () -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    userDisplayName: String,
    userPhotoUrl: String?,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onRoomLongClick: (ChatRoomUiModel) -> Unit = {},
    selectedRoomIds: Set<String> = emptySet(),
    isBatchProcessing: Boolean = false,
    onExitSelectionMode: () -> Unit = {},
    onRequestBatchDelete: () -> Unit = {},
    showBottomBar: Boolean = false,
    showBackButton: Boolean = true,
    unreadChatCount: Int = 0,
    onSelectTab: (HomeNavTab) -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val density = LocalDensity.current
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var isSearchFocused by remember { mutableStateOf(false) }
    val isSelectionMode = selectedRoomIds.isNotEmpty()

    val listState = rememberLazyListState()
    val isAtTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    val barsLocked = shouldLockChatBarsExpanded(
        isSearchFocused = isSearchFocused,
        searchQuery = searchQuery,
        isFilterMenuExpanded = filterMenuExpanded,
        isSelectionMode = isSelectionMode,
    )
    val chatScrollState = rememberHomeFeedScrollState(
        isAtTop = { isAtTop },
        isScrollHideEnabled = { !barsLocked },
    )

    LaunchedEffect(barsLocked) {
        if (barsLocked) {
            chatScrollState.reset()
        }
    }
    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            chatScrollState.reset()
        }
    }
    LaunchedEffect(selectedFilter) {
        chatScrollState.reset()
    }
    com.example.olahragakuy.ui.components.RegisterKuyRefresh {
        chatScrollState.reset()
    }

    val isScrolledOverFeed = !isAtTop
    val frostedSurfaceColor = rememberKuyFrostedSurfaceColor(isScrolledOverFeed)

    val statusBarTopPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    }
    val navBarBottomPadding = if (isPreview) {
        0.dp
    } else {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }
    val statusBarTopPx = with(density) { statusBarTopPadding.toPx() }
    val listTopPadding = statusBarTopPadding + KuyHomeTopBarHeight + ChatSearchBarHeight
    val listBottomPadding = navBarBottomPadding + (if (showBottomBar) KuyBottomNavHeight else 0.dp) + 88.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeNavy)
            .nestedScroll(chatScrollState.nestedScrollConnection),
    ) {
        // Lapisan 1: Daftar percakapan edge-to-edge di atas kanvas gelap bersih
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy),
            contentPadding = PaddingValues(
                top = listTopPadding,
                bottom = listBottomPadding,
            ),
        ) {
            if (rooms.isEmpty()) {
                item(key = "chat_empty_state") {
                    ChatListEmptyState(
                        selectedFilter = selectedFilter,
                        hasQuery = searchQuery.isNotBlank(),
                        query = searchQuery,
                        onComposeClick = onOpenNewChat,
                    )
                }
            } else {
                items(rooms, key = { it.id }) { room ->
                    ChatRoomRow(
                        room = room,
                        unreadCount = unreadCountsByRoom[room.id] ?: 0,
                        isSelected = room.id in selectedRoomIds,
                        onClick = { onRoomClick(room) },
                        onLongClick = { onRoomLongClick(room) },
                    )
                }
            }
        }

        // Lapisan 2: Header atas seragam frosted + Sticky Search Inbox (zero double-alpha & zero garis belang)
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
                            translationY = chatScrollState.stickySubHeaderTranslationYPx
                        },
                ) {
                    // Baris 1: TopBar Chat (tanpa statusBarsPadding ganda & tanpa divider tengah)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { size ->
                                val contentHeightPx = size.height.toFloat()
                                if (contentHeightPx > 0f) {
                                    chatScrollState.updateTopBarContentHeightPx(contentHeightPx)
                                    chatScrollState.updateTopBarHeightPx(contentHeightPx + statusBarTopPx)
                                }
                            },
                    ) {
                        if (isSelectionMode) {
                            ChatSelectionTopBar(
                                selectedCount = selectedRoomIds.size,
                                deleteEnabled = !isBatchProcessing,
                                onCloseClick = onExitSelectionMode,
                                onDeleteClick = onRequestBatchDelete,
                                containerColor = frostedSurfaceColor,
                                applyStatusBarsPadding = false,
                                showBottomDivider = false,
                            )
                        } else if (showBackButton) {
                            KuySubScreenTopBar(
                                title = chatStrings.inboxTitle,
                                onBackClick = onBack,
                                containerColor = frostedSurfaceColor,
                                showDivider = false,
                                applyStatusBarsPadding = false,
                            )
                        } else {
                            KuyHomeTopBar(
                                userAvatarUrl = userPhotoUrl,
                                userDisplayName = userDisplayName,
                                isScrolledOverFeed = isScrolledOverFeed,
                                showStreak = false,
                                showBottomDivider = false,
                                applyStatusBarsPadding = false,
                                expandCenterContent = false,
                                onProfileClick = onProfileClick,
                                centerContent = {
                                    Text(
                                        text = chatStrings.inboxTitle,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                },
                                trailingContent = {
                                    Box {
                                        Surface(
                                            onClick = { filterMenuExpanded = true },
                                            shape = CircleShape,
                                            color = ChatSearchPillBg,
                                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = selectedFilter.localizedLabel(strings),
                                                    color = Color.White,
                                                    fontFamily = Poppins,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = chatStrings.selectCategoryDesc,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }

                                        ChatCategoryDropdownMenu(
                                            expanded = filterMenuExpanded,
                                            selectedFilter = selectedFilter,
                                            onDismiss = { filterMenuExpanded = false },
                                            onSelectFilter = { filter ->
                                                filterMenuExpanded = false
                                                onFilterChange(filter)
                                            },
                                            onOpenSettings = {
                                                filterMenuExpanded = false
                                                onOpenSettings()
                                            },
                                            onMarkAllRead = {
                                                filterMenuExpanded = false
                                                onMarkAllRead()
                                            },
                                        )
                                    }
                                },
                            )
                        }
                    }

                    // Baris 2: Sticky Search Inbox Container (menyatu mulus + hairline hanya di tepi bawah)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ChatSearchBarHeight)
                            .background(frostedSurfaceColor),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ChatSearchPillField(
                                query = searchQuery,
                                onQueryChange = onSearchQueryChange,
                                onFocusChanged = { isSearchFocused = it },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = if (isScrolledOverFeed) {
                                KuyFrostedHairlineColor
                            } else {
                                HomeBlue.copy(alpha = 0.5f)
                            },
                        )
                    }
                }
            }
        }

        // Lapisan 3: FAB Chat `+` melayang di kanan bawah, ikut turun sinkron bersama Bottom Nav Bar
        if (!isSelectionMode) {
            FloatingActionButton(
                onClick = onOpenNewChat,
                shape = CircleShape,
                containerColor = HomeOrange,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(
                        end = 16.dp,
                        bottom = (if (showBottomBar) KuyBottomNavHeight else 0.dp) + 16.dp,
                    )
                    .graphicsLayer {
                        translationY = if (showBottomBar) chatScrollState.fabTranslationYPx else 0f
                    }
                    .size(56.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddComment,
                    contentDescription = chatStrings.newChatTitle,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        // Lapisan 4: Bottom Navigation Bar 5 tab dengan auto-hide + auto-snap & dark frosted seragam
        if (showBottomBar) {
            KuyBottomNavBar(
                selectedTab = HomeNavTab.CHAT,
                onSelectTab = onSelectTab,
                unreadChatCount = unreadChatCount,
                isScrolledOverFeed = isScrolledOverFeed,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        chatScrollState.updateBottomBarHeightPx(size.height.toFloat())
                    }
                    .graphicsLayer {
                        translationY = chatScrollState.bottomBarTranslationYPx
                    },
            )
        }

        // Lapisan 5: SnackbarHost feedback aman di atas navbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    bottom = if (showBottomBar) KuyBottomNavHeight + 8.dp else 12.dp,
                ),
        )
    }
}

@Composable
private fun ChatSelectionTopBar(
    selectedCount: Int,
    deleteEnabled: Boolean,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    containerColor: Color = ChatSearchPillBg,
    applyStatusBarsPadding: Boolean = true,
    showBottomDivider: Boolean = true,
) {
    val chatStrings = LocalAppStrings.current.chat
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
            .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(KuyHomeTopBarHeight)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onCloseClick,
                    enabled = deleteEnabled,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = chatStrings.cancelSelectionDesc,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = chatStrings.selectedCount(selectedCount),
                    color = Color.White,
                    fontFamily = Poppins,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            IconButton(
                onClick = onDeleteClick,
                enabled = deleteEnabled,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = chatStrings.deleteSelectedDesc,
                    tint = if (deleteEnabled) Color(0xFFF87171) else ChatMutedText.copy(alpha = 0.5f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (showBottomDivider) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = ChatHairlineDivider,
            )
        }
    }
}

@Composable
private fun ChatCategoryDropdownMenu(
    expanded: Boolean,
    selectedFilter: ChatInboxFilter,
    onDismiss: () -> Unit,
    onSelectFilter: (ChatInboxFilter) -> Unit,
    onOpenSettings: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = ChatSearchPillBg,
        shape = RoundedCornerShape(16.dp),
    ) {
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.ALL.localizedLabel(strings),
            icon = Icons.Rounded.ChatBubbleOutline,
            selected = selectedFilter == ChatInboxFilter.ALL,
            onClick = { onSelectFilter(ChatInboxFilter.ALL) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.UNREAD.localizedLabel(strings),
            icon = Icons.Rounded.MarkChatUnread,
            selected = selectedFilter == ChatInboxFilter.UNREAD,
            onClick = { onSelectFilter(ChatInboxFilter.UNREAD) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.DIRECT.localizedLabel(strings),
            icon = Icons.Rounded.PersonOutline,
            selected = selectedFilter == ChatInboxFilter.DIRECT,
            onClick = { onSelectFilter(ChatInboxFilter.DIRECT) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.GROUPS.localizedLabel(strings),
            icon = Icons.Rounded.Groups,
            selected = selectedFilter == ChatInboxFilter.GROUPS,
            onClick = { onSelectFilter(ChatInboxFilter.GROUPS) },
        )

        HorizontalDivider(
            thickness = 0.6.dp,
            color = ChatHairlineDivider,
            modifier = Modifier.padding(vertical = 4.dp),
        )

        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.REQUESTS.localizedLabel(strings),
            icon = Icons.Rounded.MoveToInbox,
            selected = selectedFilter == ChatInboxFilter.REQUESTS,
            onClick = { onSelectFilter(ChatInboxFilter.REQUESTS) },
        )
        ChatCategoryFilterMenuItem(
            label = chatStrings.menuSettings,
            icon = Icons.Rounded.Settings,
            selected = false,
            onClick = onOpenSettings,
        )

        HorizontalDivider(
            thickness = 0.6.dp,
            color = ChatHairlineDivider,
            modifier = Modifier.padding(vertical = 4.dp),
        )

        ChatCategoryFilterMenuItem(
            label = chatStrings.menuMarkAllRead,
            icon = Icons.Rounded.DoneAll,
            selected = false,
            onClick = onMarkAllRead,
        )
    }
}

@Composable
private fun ChatCategoryFilterMenuItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val chatStrings = LocalAppStrings.current.chat
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                color = if (selected) Color.White else HomeText,
                fontFamily = Poppins,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) HomeOrange else ChatMutedText,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = chatStrings.activeFilterDesc,
                    tint = HomeOrange,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        onClick = onClick,
    )
}

@Composable
private fun ChatSearchPillField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    val chatStrings = LocalAppStrings.current.chat
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(ChatSearchPillBg)
            .border(0.8.dp, ChatSearchPillBorder, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = ChatMutedText,
            modifier = Modifier.size(18.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color.White,
                fontFamily = Poppins,
                fontSize = 13.5.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    onFocusChanged(focusState.isFocused)
                },
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = chatStrings.searchPlaceholder,
                            color = ChatMutedText,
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
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = chatStrings.clearSearchDesc,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = chatStrings.clearSearchDesc,
                    tint = ChatMutedText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatListEmptyState(
    selectedFilter: ChatInboxFilter,
    hasQuery: Boolean,
    query: String,
    onComposeClick: () -> Unit,
) {
    val chatStrings = LocalAppStrings.current.chat
    val isWelcomeInboxEmpty = selectedFilter == ChatInboxFilter.ALL && !hasQuery
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!isWelcomeInboxEmpty) {
            Icon(
                imageVector = if (hasQuery) Icons.Rounded.SearchOff else Icons.Rounded.ChatBubbleOutline,
                contentDescription = null,
                tint = ChatMutedText.copy(alpha = 0.7f),
                modifier = Modifier.size(42.dp),
            )
        }
        Text(
            text = when {
                hasQuery -> chatStrings.emptySearchTitle
                isWelcomeInboxEmpty -> chatStrings.emptyWelcomeTitle
                selectedFilter == ChatInboxFilter.UNREAD -> chatStrings.emptyUnreadTitle
                selectedFilter == ChatInboxFilter.DIRECT -> chatStrings.emptyDirectTitle
                selectedFilter == ChatInboxFilter.GROUPS -> chatStrings.emptyGroupsTitle
                selectedFilter == ChatInboxFilter.REQUESTS -> chatStrings.emptyRequestsTitle
                else -> chatStrings.emptyDefaultTitle
            },
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = if (isWelcomeInboxEmpty) 20.sp else 16.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            text = when {
                hasQuery -> chatStrings.emptySearchSubtitle(query.trim())
                isWelcomeInboxEmpty -> chatStrings.emptyWelcomeSubtitle
                selectedFilter == ChatInboxFilter.UNREAD -> chatStrings.emptyUnreadSubtitle
                selectedFilter == ChatInboxFilter.DIRECT -> chatStrings.emptyDirectSubtitle
                selectedFilter == ChatInboxFilter.GROUPS -> chatStrings.emptyGroupsSubtitle
                selectedFilter == ChatInboxFilter.REQUESTS -> chatStrings.emptyRequestsSubtitle
                else -> chatStrings.emptyDefaultSubtitle
            },
            color = ChatMutedText,
            fontFamily = Poppins,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )
        if (isWelcomeInboxEmpty) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onComposeClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeOrange,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Text(
                    text = chatStrings.writeMessageButton,
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ChatRoomRow(
    room: ChatRoomUiModel,
    unreadCount: Int = 0,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val chatStrings = LocalAppStrings.current.chat
    val language = LocalAppLanguage.current
    val badgeText = formatBadgeCount(unreadCount)
    val hasUnread = badgeText != null
    val handleText = if (!room.isGroup && room.username.isNotBlank()) {
        formatUsernameHandle(room.username, room.name)
    } else {
        ""
    }
    val effectiveDateMillis = if (room.isArchivedMember) room.myRemovedAtMillis else room.updatedAtMillis
    val displayDateLabel = when {
        effectiveDateMillis > 0L -> formatCompactPostTime(
            timestampMillis = effectiveDateMillis,
            language = language,
        )
        room.dateLabel.equals("Hari ini", ignoreCase = true) -> chatStrings.dateToday
        room.dateLabel.equals("Kemarin", ignoreCase = true) -> chatStrings.dateYesterday
        room.dateLabel.equals("Baru", ignoreCase = true) ||
            room.dateLabel.equals("Baru saja", ignoreCase = true) ->
            formatCompactPostTimeFromRawLabel(rawLabel = room.dateLabel, language = language)
        else -> room.dateLabel
    }
    val displayLastMessage = if (
        room.isArchivedMember ||
        room.lastMessage == ARCHIVED_COMMUNITY_INBOX_PREVIEW
    ) {
        chatStrings.archivedPreviewText
    } else {
        room.lastMessage
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) HomeOrange.copy(alpha = 0.14f) else HomeNavy),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.size(46.dp)) {
                KuyUserAvatar(
                    name = room.name,
                    size = 46.dp,
                    fontSize = 18.sp,
                    photoUrl = room.photoUrl.ifBlank { null },
                    backgroundColor = Color(room.avatarColorHex),
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(HomeOrange)
                            .border(2.dp, HomeNavy, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = chatStrings.selectedBadgeDesc,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                ),
                            ) {
                                append(room.name)
                            }
                            if (handleText.isNotEmpty()) {
                                withStyle(
                                    SpanStyle(
                                        color = ChatMutedText,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.sp,
                                    ),
                                ) {
                                    append(" ")
                                    append(handleText)
                                }
                            }
                        },
                        fontFamily = Poppins,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (displayDateLabel.isNotBlank()) {
                        Text(
                            text = displayDateLabel,
                            color = if (hasUnread) HomeOrange else ChatMutedText,
                            fontFamily = Poppins,
                            fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = displayLastMessage,
                        color = if (hasUnread) Color(0xFFE9EDF5) else ChatMutedText,
                        fontFamily = Poppins,
                        fontWeight = if (hasUnread) FontWeight.Medium else FontWeight.Normal,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (badgeText != null) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                                .clip(CircleShape)
                                .background(ChatUnreadBadgeRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = badgeText,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = ChatHairlineDivider,
        )
    }
}

@Composable
private fun ChatDetailContent(
    room: ChatRoomUiModel,
    currentUserId: String,
    currentUserName: String,
    onBack: () -> Unit,
    onOpenGroupInfo: () -> Unit,
    onRequestDeleteDirectChat: () -> Unit,
    onVenueDetailClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    liveProfiles: Map<String, LiveAuthorProfile> = emptyMap(),
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
    previewPeerOnline: Boolean? = null,
    previewMessagesOverride: List<ChatMessageUiModel>? = null,
) {
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    val density = LocalDensity.current
    val strings = LocalAppStrings.current
    val chatStrings = strings.chat
    val language = LocalAppLanguage.current
    val listState = rememberLazyListState()

    var messageInput by rememberSaveable(room.id) { mutableStateOf("") }
    var dmMenuExpanded by remember(room.id) { mutableStateOf(false) }
    var remoteMessages by remember(room.id) { mutableStateOf<List<ChatMessageUiModel>>(emptyList()) }
    var hasDoneInitialScroll by remember(room.id) { mutableStateOf(false) }
    var sendScrollNonce by remember(room.id) { mutableStateOf(0) }
    var lastObservedMessageId by remember(room.id) { mutableStateOf<String?>(null) }
    var previousImeBottomPx by remember(room.id) { mutableStateOf(0) }

    val isReadOnlyArchive = room.isGroup && room.isArchivedMember
    val otherUid = remember(room.id, room.otherUserId, room.participantIds, currentUserId) {
        if (room.isGroup) "" else extractOtherDirectParticipantUid(room, currentUserId)
    }

    var peerIsOnlineFlag by remember(otherUid) { mutableStateOf(false) }
    var peerLastActiveAtMillis by remember(otherUid) { mutableStateOf(0L) }
    var presenceNowMillis by remember(otherUid) { mutableStateOf(System.currentTimeMillis()) }

    if (!isPreview && !room.isGroup && isValidChatUserUid(otherUid)) {
        DisposableEffect(otherUid) {
            var presenceReg: ListenerRegistration? = null
            try {
                presenceReg = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(otherUid)
                    .addRefreshableSnapshotListener(refreshRegistry) { doc, error ->
                        if (error != null) {
                            Log.w(
                                TAG_CHAT_SCREEN,
                                "Gagal mendengarkan presence uid=$otherUid: ${error.message}",
                            )
                            return@addRefreshableSnapshotListener
                        }
                        if (doc != null && doc.exists()) {
                            peerIsOnlineFlag = doc.getBoolean("isOnline") == true
                            peerLastActiveAtMillis = doc.getTimestamp(
                                "lastActiveAt",
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                            )?.toDate()?.time ?: 0L
                            presenceNowMillis = System.currentTimeMillis()
                        } else {
                            peerIsOnlineFlag = false
                            peerLastActiveAtMillis = 0L
                        }
                    }
            } catch (e: Exception) {
                Log.w(TAG_CHAT_SCREEN, "Exception pasang listener presence uid=$otherUid: ${e.message}")
            }
            onDispose { presenceReg?.remove() }
        }

        LaunchedEffect(otherUid, peerIsOnlineFlag, peerLastActiveAtMillis) {
            while (peerIsOnlineFlag) {
                delay(15_000L)
                presenceNowMillis = System.currentTimeMillis()
            }
        }
    }

    val isPeerOnline = when {
        room.isGroup -> false
        isPreview && previewPeerOnline != null -> previewPeerOnline
        isPreview -> false
        else -> isUserPresenceOnline(
            isOnlineFlag = peerIsOnlineFlag,
            lastActiveAtMillis = peerLastActiveAtMillis,
            nowMillis = presenceNowMillis,
            ttlMillis = PRESENCE_ONLINE_TTL_MS,
        )
    }
    val dmPresenceLabel = formatDirectChatPresenceLabel(
        isOnline = isPeerOnline,
        language = language,
    )

    if (!isPreview) {
        DisposableEffect(room.id, currentUserId, isReadOnlyArchive) {
            if (!isReadOnlyArchive) {
                RealtimeBadgeStore.setActiveOpenChatRoom(
                    userId = currentUserId,
                    roomId = room.id,
                    context = context,
                )
            }
            onDispose {
                RealtimeBadgeStore.clearActiveOpenChatRoom(room.id)
            }
        }
    }

    if (!isPreview) {
        val isHistoryCutoffPending = room.isGroup &&
            room.myHistoryVisibleFromMillis > 0L &&
            !room.hasHistoryFullReset &&
            room.myHistoryVisibleFromSeconds == 0L &&
            room.myHistoryVisibleFromNanoseconds == 0

        DisposableEffect(
            room.id,
            currentUserId,
            room.isGroup,
            room.isArchivedMember,
            room.myRemovedAtSeconds,
            room.myRemovedAtNanoseconds,
            room.myHistoryVisibleFromSeconds,
            room.myHistoryVisibleFromNanoseconds,
            room.hasHistoryFullReset,
            isHistoryCutoffPending,
        ) {
            var listener: ListenerRegistration? = null
            try {
                val messagesCollection = FirebaseFirestore.getInstance()
                    .collection(CHAT_COLLECTION)
                    .document(room.id)
                    .collection(CHAT_MESSAGES_SUBCOLLECTION)

                val query: Query? = when {
                    isHistoryCutoffPending -> null
                    room.isGroup && room.isArchivedMember && room.myRemovedAtSeconds <= 0L -> null
                    else -> {
                        var builtQuery: Query = messagesCollection
                        if (
                            room.isGroup &&
                            hasActiveHistoryCutoff(
                                room.myHistoryVisibleFromSeconds,
                                room.myHistoryVisibleFromNanoseconds,
                            )
                        ) {
                            builtQuery = builtQuery.whereGreaterThanOrEqualTo(
                                "createdAt",
                                Timestamp(
                                    room.myHistoryVisibleFromSeconds,
                                    room.myHistoryVisibleFromNanoseconds,
                                ),
                            )
                        }
                        if (room.isGroup && room.isArchivedMember) {
                            builtQuery = builtQuery.whereLessThanOrEqualTo(
                                "createdAt",
                                Timestamp(room.myRemovedAtSeconds, room.myRemovedAtNanoseconds),
                            )
                        }
                        builtQuery
                            .orderBy("createdAt", Query.Direction.ASCENDING)
                            .limitToLast(100)
                    }
                }

                if (query != null) {
                    listener = query.addRefreshableSnapshotListener(refreshRegistry) { snap, error ->
                        if (error != null) {
                            Log.e(
                                TAG_CHAT_SCREEN,
                                "Gagal mendengarkan pesan room=${room.id}: ${error.message}",
                                error,
                            )
                            return@addRefreshableSnapshotListener
                        }
                        if (snap != null) {
                            val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                            remoteMessages = snap.documents.mapNotNull { doc ->
                                val senderId = doc.getString("senderId").orEmpty()
                                val senderName = doc.getString("senderName") ?: "Teman"
                                val text = doc.getString("text") ?: ""
                                val venueInvite = parseVenueInvitePayload(doc.get("venueInvite"))
                                val ts = doc.getTimestamp(
                                    "createdAt",
                                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                                )?.toDate()
                                val timeStr = doc.getString("timeText")
                                    ?: ts?.let { fmt.format(it) }
                                    ?: "Baru"
                                ChatMessageUiModel(
                                    id = doc.id,
                                    senderId = senderId,
                                    senderName = senderName,
                                    text = text,
                                    timeText = timeStr,
                                    isFromMe = senderId == currentUserId || senderName == "Anda",
                                    venueInvite = venueInvite,
                                    createdAtMillis = ts?.time ?: System.currentTimeMillis(),
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(
                    TAG_CHAT_SCREEN,
                    "Exception saat pasang listener pesan room=${room.id}: ${e.message}",
                    e,
                )
            }
            onDispose { listener?.remove() }
        }
    }

    val localMessages = if (isPreview) {
        previewMessagesOverride ?: DefaultRoomMessages[room.id].orEmpty()
    } else {
        LocalChatMessages[room.id].orEmpty()
    }
    val messages = remember(
        localMessages,
        remoteMessages,
        room.isGroup,
        room.isArchivedMember,
        room.myRemovedAtMillis,
        room.myDeletedAtMillis,
        room.myHistoryVisibleFromMillis,
        room.hasHistoryFullReset,
    ) {
        val merged = mergeChatMessages(
            localMessages = localMessages,
            remoteMessages = remoteMessages,
        )
        filterMessagesForRoom(
            messages = merged,
            isGroup = room.isGroup,
            isArchivedMember = room.isArchivedMember,
            myRemovedAtMillis = room.myRemovedAtMillis,
            myDeletedAtMillis = room.myDeletedAtMillis,
            myHistoryVisibleFromMillis = room.myHistoryVisibleFromMillis,
            hasHistoryFullReset = room.hasHistoryFullReset,
        )
    }

    val timelineNowMillis = remember(messages.lastOrNull()?.createdAtMillis, isPreview) {
        if (isPreview) {
            messages.maxOfOrNull { it.createdAtMillis }?.takeIf { it > 0L }
                ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }
    }
    val timelineItems = remember(messages, timelineNowMillis, language) {
        buildChatTimelineItems(
            messages = messages,
            nowMillis = timelineNowMillis,
            language = language,
        )
    }

    if (!isPreview && room.isGroup) {
        val senderUidsToHydrate = remember(messages) {
            messages.asSequence()
                .map { it.senderId.trim() }
                .filter(::isValidChatUserUid)
                .distinct()
                .toList()
        }
        LaunchedEffect(senderUidsToHydrate) {
            if (senderUidsToHydrate.isNotEmpty()) {
                LiveUserProfileCache.ensureLoaded(senderUidsToHydrate)
            }
        }
    }

    // 1. Auto-scroll awal: langsung buka di pesan paling bawah
    LaunchedEffect(room.id, timelineItems.size) {
        if (timelineItems.isNotEmpty() && !hasDoneInitialScroll) {
            listState.scrollToItem(timelineItems.lastIndex)
            hasDoneInitialScroll = true
            lastObservedMessageId = messages.lastOrNull()?.id
        }
    }

    // 2. Auto-scroll selalu berjalan ketika user mengirim pesan sendiri
    LaunchedEffect(room.id, sendScrollNonce) {
        if (sendScrollNonce > 0 && timelineItems.isNotEmpty()) {
            listState.animateScrollToItem(timelineItems.lastIndex)
            lastObservedMessageId = messages.lastOrNull()?.id
        }
    }

    // 3. Auto-scroll saat keyboard (IME) terbuka
    val imeBottomPx = if (isPreview) 0 else WindowInsets.ime.getBottom(density)
    LaunchedEffect(imeBottomPx) {
        if (imeBottomPx > previousImeBottomPx && timelineItems.isNotEmpty()) {
            listState.animateScrollToItem(timelineItems.lastIndex)
        }
        previousImeBottomPx = imeBottomPx
    }

    // 4. Auto-scroll pesan masuk hanya jika user sedang berada di area bawah
    val latestMessageId = messages.lastOrNull()?.id
    LaunchedEffect(room.id, latestMessageId, timelineItems.size) {
        if (!hasDoneInitialScroll || timelineItems.isEmpty() || latestMessageId == null) {
            return@LaunchedEffect
        }
        if (latestMessageId != lastObservedMessageId) {
            val isLatestMine = messages.lastOrNull()?.isFromMe == true
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val prevTotalCount = (timelineItems.size - 1).coerceAtLeast(0)
            if (
                isLatestMine ||
                shouldAutoScrollOnIncomingMessage(
                    lastVisibleIndex = lastVisibleIndex,
                    totalItemsCount = prevTotalCount,
                )
            ) {
                listState.animateScrollToItem(timelineItems.lastIndex)
            }
            lastObservedMessageId = latestMessageId
        }
    }

    if (!isPreview && !isReadOnlyArchive) {
        val latestMessageMillis = messages.maxOfOrNull { it.createdAtMillis } ?: 0L
        LaunchedEffect(room.id, currentUserId, latestMessageMillis) {
            RealtimeBadgeStore.markChatRoomRead(
                userId = currentUserId,
                roomId = room.id,
                latestMessageMillis = maxOf(System.currentTimeMillis(), latestMessageMillis),
                context = context,
            )
        }
    }

    val sendMessage: () -> Unit = {
        if (!isReadOnlyArchive) {
            val trimmed = messageInput.trim()
            if (trimmed.isNotEmpty()) {
                val activeSenderId = if (isPreview) {
                    currentUserId
                } else {
                    currentUserOrNull()?.uid?.trim()
                        ?.takeIf { isValidChatUserUid(it) }
                        ?: currentUserId
                }
                val currentGroupMembers = sanitizeChatParticipantIds(room.participantIds)
                if (!isPreview && room.isGroup && (!isValidChatUserUid(activeSenderId) || activeSenderId !in currentGroupMembers)) {
                    Toast.makeText(
                        context,
                        AppStringsProvider.get(context).chat.sendErrorNotMemberToast,
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    val nowMillis = maxOf(
                        System.currentTimeMillis(),
                        if (room.isGroup) 0L else room.myDeletedAtMillis + 1L,
                    )
                    val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
                    val dateNow = SimpleDateFormat("d/M", Locale.getDefault()).format(Date(nowMillis))
                    val msgId = "msg_$nowMillis"
                    val newMsg = ChatMessageUiModel(
                        id = msgId,
                        senderId = activeSenderId,
                        senderName = if (room.isGroup) "Anda" else currentUserName,
                        text = trimmed,
                        timeText = timeNow,
                        isFromMe = true,
                        createdAtMillis = nowMillis,
                    )

                    val previousRoomSnapshot = LocalChatRooms.firstOrNull { it.id == room.id }
                    val previousLocalMessages = LocalChatMessages[room.id].orEmpty()
                    LocalChatMessages[room.id] = (previousLocalMessages + newMsg).distinctBy { it.id }

                    // Perbarui preview pesan terakhir pada daftar ruang obrolan dan naikkan ke urutan teratas
                    val roomIdx = LocalChatRooms.indexOfFirst { it.id == room.id }
                    val updatedPreview = if (room.isGroup) "$currentUserName: $trimmed" else trimmed
                    val updatedRoom = (if (roomIdx >= 0) LocalChatRooms[roomIdx] else room).copy(
                        lastMessage = updatedPreview,
                        dateLabel = dateNow,
                        updatedAtMillis = nowMillis,
                    )
                    if (roomIdx >= 0) {
                        LocalChatRooms.removeAt(roomIdx)
                    }
                    LocalChatRooms.add(0, updatedRoom)
                    messageInput = ""
                    sendScrollNonce += 1

                    if (!isPreview) {
                        val rollbackOptimisticSend: (Exception) -> Unit = { err ->
                            val remainingLocal = LocalChatMessages[room.id]
                                .orEmpty()
                                .filterNot { it.id == msgId }
                            if (remainingLocal.isEmpty()) {
                                LocalChatMessages.remove(room.id)
                            } else {
                                LocalChatMessages[room.id] = remainingLocal
                            }

                            val isPermissionDenied =
                                (err as? FirebaseFirestoreException)?.code ==
                                    FirebaseFirestoreException.Code.PERMISSION_DENIED
                            LocalChatRooms.removeAll { it.id == room.id }
                            if (!isPermissionDenied || !room.isGroup) {
                                previousRoomSnapshot?.let { LocalChatRooms.add(0, it) }
                            }

                            if (messageInput.isBlank()) {
                                messageInput = trimmed
                            }
                            val latestChatStrings = AppStringsProvider.get(context).chat
                            val errorToast = if (room.isGroup && isPermissionDenied) {
                                latestChatStrings.sendErrorNotMemberDetailToast
                            } else {
                                latestChatStrings.sendErrorGenericToast
                            }
                            Toast.makeText(context, errorToast, Toast.LENGTH_SHORT).show()
                        }

                        try {
                            val db = FirebaseFirestore.getInstance()
                            val chatRef = db.collection(CHAT_COLLECTION).document(room.id)
                            val messagePayload = buildChatMessageFirestorePayload(
                                senderId = activeSenderId,
                                senderName = currentUserName,
                                text = trimmed,
                                timeText = timeNow,
                            )
                            val parentWriteTask = if (room.isGroup) {
                                // Untuk Komunitas, hanya perbarui 3 field pesan terakhir agar 100% sesuai firestore.rules
                                chatRef.update(
                                    mapOf(
                                        "lastMessage" to updatedPreview,
                                        "dateLabel" to dateNow,
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    ),
                                )
                            } else {
                                val roomPayload = buildChatRoomFirestorePayload(
                                    name = room.name,
                                    isGroup = false,
                                    statusOrMembers = room.statusOrMembers,
                                    lastMessage = updatedPreview,
                                    dateLabel = dateNow,
                                    participantIds = room.participantIds + activeSenderId,
                                    participantNames = room.participantNames + currentUserName + room.name,
                                )
                                chatRef.set(roomPayload, SetOptions.merge())
                            }

                            // Chained Sequential Write: tulis pesan ke subkoleksi HANYA setelah dokumen induk berhasil
                            parentWriteTask
                                .addOnSuccessListener {
                                    chatRef.collection(CHAT_MESSAGES_SUBCOLLECTION)
                                        .document(msgId)
                                        .set(messagePayload)
                                        .addOnFailureListener { msgErr ->
                                            Log.e(
                                                TAG_CHAT_SCREEN,
                                                "Gagal mengirim pesan ke Firestore room=${room.id}: ${msgErr.message}",
                                                msgErr,
                                            )
                                            rollbackOptimisticSend(msgErr)
                                        }
                                }
                                .addOnFailureListener { parentErr ->
                                    Log.e(
                                        TAG_CHAT_SCREEN,
                                        "Gagal memperbarui dokumen chat Firestore room=${room.id}: ${parentErr.message}",
                                        parentErr,
                                    )
                                    rollbackOptimisticSend(parentErr)
                                }
                        } catch (e: Exception) {
                            Log.e(TAG_CHAT_SCREEN, "Exception saat kirim pesan: ${e.message}", e)
                            rollbackOptimisticSend(e)
                        }
                    }
                }
            }
        }
    }

    val canOpenPeerProfile = !room.isGroup && isValidChatUserUid(otherUid)
    val groupMemberSubtitle = remember(room.isGroup, room.participantIds, room.statusOrMembers, language) {
        if (!room.isGroup) {
            ""
        } else {
            val count = sanitizeChatParticipantIds(room.participantIds).size
            if (count > 0) {
                formatCommunityMemberCountLabel(count, language = language)
            } else {
                room.statusOrMembers
            }
        }
    }

    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HomeNavy),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 6.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KuyBackIconButton(
                        onClick = onBack,
                        contentDescription = strings.common.back,
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                when {
                                    room.isGroup -> Modifier.clickable(
                                        role = Role.Button,
                                        onClickLabel = chatStrings.openCommunityInfoLabel,
                                        onClick = onOpenGroupInfo,
                                    )
                                    canOpenPeerProfile -> Modifier.clickable(
                                        role = Role.Button,
                                        onClickLabel = chatStrings.openProfileLabel(room.name),
                                        onClick = { onUserProfileClick(otherUid, room.name) },
                                    )
                                    else -> Modifier
                                },
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KuyUserAvatar(
                            name = room.name,
                            size = 36.dp,
                            fontSize = 15.sp,
                            photoUrl = room.photoUrl.ifBlank { null },
                            backgroundColor = Color(room.avatarColorHex),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = room.name,
                                color = Color.White,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (room.isGroup) {
                                Text(
                                    text = groupMemberSubtitle,
                                    color = ChatMutedText,
                                    fontFamily = Poppins,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (isPeerOnline) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(ChatPresenceOnlineGreen),
                                        )
                                    }
                                    Text(
                                        text = dmPresenceLabel,
                                        color = if (isPeerOnline) ChatPresenceOnlineGreen else ChatMutedText,
                                        fontFamily = Poppins,
                                        fontWeight = if (isPeerOnline) FontWeight.Medium else FontWeight.Normal,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    if (room.isGroup) {
                        IconButton(onClick = onOpenGroupInfo) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = chatStrings.communityInfoDesc,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    } else {
                        Box {
                            IconButton(onClick = { dmMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = chatStrings.chatOptionsDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = dmMenuExpanded,
                                onDismissRequest = { dmMenuExpanded = false },
                                containerColor = ChatSearchPillBg,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = chatStrings.menuDeleteChatHistory,
                                            color = Color(0xFFF87171),
                                            fontFamily = Poppins,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFF87171),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    onClick = {
                                        dmMenuExpanded = false
                                        onRequestDeleteDirectChat()
                                    },
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 0.7.dp,
                    color = ChatDetailHeaderHairline,
                )
            }
        },
        bottomBar = {
            if (isReadOnlyArchive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ChatSearchPillBg)
                        .navigationBarsPadding(),
                ) {
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = ChatHairlineDivider,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = ChatMutedText,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = chatStrings.archivedReadOnlyBanner,
                            color = ChatMutedText,
                            fontFamily = Poppins,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            } else {
                val canSend = messageInput.trim().isNotEmpty()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HomeNavy)
                        .navigationBarsPadding(),
                ) {
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = ChatHairlineDivider,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BasicTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            maxLines = 4,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = Poppins,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                            cursorBrush = SolidColor(HomeOrange),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 42.dp),
                            decorationBox = { innerTextField ->
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = ChatInputPillBg,
                                    border = BorderStroke(1.dp, ChatInputPillBorder),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 42.dp)
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (messageInput.isEmpty()) {
                                            Text(
                                                text = chatStrings.messageInputPlaceholder,
                                                color = ChatMutedText,
                                                fontFamily = Poppins,
                                                fontSize = 13.5.sp,
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            },
                        )
                        Surface(
                            onClick = sendMessage,
                            enabled = canSend,
                            shape = CircleShape,
                            color = if (canSend) HomeOrange else HomeOrange.copy(alpha = 0.35f),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = chatStrings.sendMessageDesc,
                                    tint = if (canSend) Color.White else Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { insets ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(insets),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) {
            itemsIndexed(
                items = timelineItems,
                key = { _, item -> item.key },
            ) { index, item ->
                when (item) {
                    is ChatTimelineItem.DateSeparator -> {
                        ChatDateSeparatorPill(
                            label = item.label,
                            modifier = Modifier.padding(
                                top = if (index == 0) 2.dp else 14.dp,
                                bottom = 10.dp,
                            ),
                        )
                    }

                    is ChatTimelineItem.MessageEntry -> {
                        val prevIsSeparator = index > 0 && timelineItems[index - 1] is ChatTimelineItem.DateSeparator
                        val topSpacing = when {
                            index == 0 || prevIsSeparator -> 2.dp
                            item.isFirstInGroup -> 10.dp
                            else -> 3.dp
                        }
                        Box(modifier = Modifier.padding(top = topSpacing)) {
                            ChatMessageBubbleRow(
                                message = item.message,
                                isGroup = room.isGroup,
                                isFirstInGroup = item.isFirstInGroup,
                                isLastInGroup = item.isLastInGroup,
                                liveProfiles = liveProfiles,
                                onVenueDetailClick = onVenueDetailClick,
                                onUserProfileClick = onUserProfileClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatDateSeparatorPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = ChatInputPillBg,
            border = BorderStroke(0.8.dp, IncomingBubbleDarkBorder),
        ) {
            Text(
                text = label,
                color = ChatMutedText,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ChatMessageBubbleRow(
    message: ChatMessageUiModel,
    isGroup: Boolean,
    isFirstInGroup: Boolean = true,
    isLastInGroup: Boolean = true,
    liveProfiles: Map<String, LiveAuthorProfile> = emptyMap(),
    onVenueDetailClick: (String) -> Unit,
    onUserProfileClick: (userId: String, displayName: String) -> Unit = { _, _ -> },
) {
    val chatStrings = LocalAppStrings.current.chat
    val language = LocalAppLanguage.current
    val senderPalette = listOf(
        Color(0xFF59C39C),
        Color(0xFF6B8FF7),
        Color(0xFFF2B84B),
        Color(0xFFF48FB1),
    )
    val liveSender = liveProfiles[message.senderId]
    val resolvedSenderName = liveSender?.displayName?.trim()?.takeIf { it.isNotEmpty() }
        ?: message.senderName.trim().ifEmpty { chatStrings.fallbackFriendName }
    val resolvedSenderPhoto = liveSender?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
    val canOpenSenderProfile = isGroup && !message.isFromMe && isValidChatUserUid(message.senderId)
    val displayTimeText = if (
        message.timeText.equals("Baru", ignoreCase = true) ||
        message.timeText.equals("Baru saja", ignoreCase = true)
    ) {
        formatCompactPostTimeFromRawLabel(rawLabel = message.timeText, language = language)
    } else {
        message.timeText
    }

    val senderColor = when {
        resolvedSenderName.contains("Monster", ignoreCase = true) -> Color(0xFF59C39C)
        resolvedSenderName.contains("Kenangan", ignoreCase = true) -> Color(0xFF6B8FF7)
        else -> senderPalette[resolvedSenderName.hashCode().mod(senderPalette.size)]
    }

    if (message.venueInvite != null) {
        if (message.isFromMe) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom,
            ) {
                VenueInviteCard(
                    invite = message.venueInvite,
                    timeText = displayTimeText,
                    onClick = { onVenueDetailClick(message.venueInvite.title) },
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top,
            ) {
                if (isGroup) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .then(
                                if (canOpenSenderProfile) {
                                    Modifier.clickable(
                                        role = Role.Button,
                                        onClickLabel = chatStrings.openSenderProfileLabel(resolvedSenderName),
                                        onClick = { onUserProfileClick(message.senderId, resolvedSenderName) },
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        KuyUserAvatar(
                            name = resolvedSenderName,
                            size = 28.dp,
                            fontSize = 11.sp,
                            photoUrl = resolvedSenderPhoto,
                            backgroundColor = senderColor,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isGroup) {
                        Text(
                            text = resolvedSenderName,
                            color = senderColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (canOpenSenderProfile) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            onClickLabel = chatStrings.openSenderProfileLabel(resolvedSenderName),
                                            onClick = { onUserProfileClick(message.senderId, resolvedSenderName) },
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(horizontal = 2.dp),
                        )
                    }
                    VenueInviteCard(
                        invite = message.venueInvite,
                        timeText = displayTimeText,
                        onClick = { onVenueDetailClick(message.venueInvite.title) },
                    )
                }
            }
        }
        return
    }

    if (message.isFromMe) {
        val outgoingShape = RoundedCornerShape(
            topStart = 18.dp,
            topEnd = if (isFirstInGroup) 18.dp else 6.dp,
            bottomStart = 18.dp,
            bottomEnd = if (isLastInGroup) 4.dp else 6.dp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom,
        ) {
            Surface(
                shape = outgoingShape,
                color = OutgoingBubbleOrange,
                contentColor = Color.White,
                modifier = Modifier.widthIn(min = 68.dp, max = 278.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = message.text,
                        color = Color.White,
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Start,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = displayTimeText,
                        color = Color.White.copy(alpha = 0.78f),
                        fontFamily = Poppins,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                    )
                }
            }
        }
    } else {
        val incomingShape = RoundedCornerShape(
            topStart = if (isFirstInGroup) 18.dp else 6.dp,
            topEnd = 18.dp,
            bottomStart = if (isLastInGroup) 4.dp else 6.dp,
            bottomEnd = 18.dp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            if (isGroup) {
                if (isFirstInGroup) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(CircleShape)
                            .then(
                                if (canOpenSenderProfile) {
                                    Modifier.clickable(
                                        role = Role.Button,
                                        onClickLabel = chatStrings.openSenderProfileLabel(resolvedSenderName),
                                        onClick = { onUserProfileClick(message.senderId, resolvedSenderName) },
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        KuyUserAvatar(
                            name = resolvedSenderName,
                            size = 28.dp,
                            fontSize = 11.sp,
                            photoUrl = resolvedSenderPhoto,
                            backgroundColor = senderColor,
                        )
                    }
                } else {
                    Spacer(Modifier.width(28.dp))
                }
                Spacer(Modifier.width(8.dp))
            }
            Surface(
                shape = incomingShape,
                color = IncomingBubbleDarkSurface,
                border = BorderStroke(1.dp, IncomingBubbleDarkBorder),
                contentColor = Color.White,
                modifier = Modifier.widthIn(min = 68.dp, max = if (isGroup) 256.dp else 278.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    if (isGroup && isFirstInGroup) {
                        Text(
                            text = resolvedSenderName,
                            color = senderColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .then(
                                    if (canOpenSenderProfile) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            onClickLabel = chatStrings.openSenderProfileLabel(resolvedSenderName),
                                            onClick = { onUserProfileClick(message.senderId, resolvedSenderName) },
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(bottom = 2.dp),
                        )
                    }
                    Text(
                        text = message.text,
                        color = Color.White.copy(alpha = 0.95f),
                        fontFamily = Poppins,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = displayTimeText,
                        color = ChatMutedText,
                        fontFamily = Poppins,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        modifier = Modifier.align(Alignment.End),
                    )
                }
            }
        }
    }
}

@Composable
private fun VenueInviteCard(
    invite: VenueInviteUiModel,
    timeText: String = "",
    onClick: () -> Unit,
) {
    val chatStrings = LocalAppStrings.current.chat
    val badgeIcon = if (invite.sport.contains("basket", ignoreCase = true)) "🏀" else "📍"
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = HomeBlue,
        contentColor = HomeText,
        modifier = Modifier.width(220.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = invite.title,
                color = HomeText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = invite.sport,
                color = HomeText.copy(alpha = 0.8f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2D5F8B), Color(0xFF4F87B8)),
                        ),
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$badgeIcon  ${invite.title}",
                    color = HomeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
            if (invite.description.isNotBlank()) {
                Text(
                    text = invite.description,
                    color = HomeText,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KuyButton,
                        contentColor = HomeText,
                    ),
                ) {
                    Text(chatStrings.venueInviteViewButton, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                if (timeText.isNotBlank()) {
                    Text(
                        text = timeText,
                        color = HomeText.copy(alpha = 0.75f),
                        fontSize = 9.sp,
                    )
                }
            }
        }
    }
}

@Preview(name = "PagePesan (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatScreen(
            onBack = {},
            showBottomBar = true,
            showBackButton = false,
            unreadChatCount = 2,
            userDisplayName = "Budi Siregar",
        )
    }
}

@Preview(name = "PagePesan (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChatScreen(
            onBack = {},
            showBottomBar = true,
            showBackButton = false,
            unreadChatCount = 2,
            userDisplayName = "Budi Siregar",
        )
    }
}

@Preview(name = "PagePesan Empty (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanEmptyPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatListContent(
            rooms = emptyList(),
            unreadCountsByRoom = emptyMap(),
            selectedFilter = ChatInboxFilter.ALL,
            onFilterChange = {},
            searchQuery = "",
            onSearchQueryChange = {},
            onRoomClick = {},
            onOpenNewChat = {},
            onOpenSettings = {},
            onMarkAllRead = {},
            onBack = {},
            onProfileClick = {},
            userDisplayName = "Budi Siregar",
            userPhotoUrl = null,
            snackbarHostState = remember { SnackbarHostState() },
            showBottomBar = true,
            showBackButton = false,
        )
    }
}

@Preview(name = "PagePesan Empty (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanEmptyEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChatListContent(
            rooms = emptyList(),
            unreadCountsByRoom = emptyMap(),
            selectedFilter = ChatInboxFilter.ALL,
            onFilterChange = {},
            searchQuery = "",
            onSearchQueryChange = {},
            onRoomClick = {},
            onOpenNewChat = {},
            onOpenSettings = {},
            onMarkAllRead = {},
            onBack = {},
            onProfileClick = {},
            userDisplayName = "Budi Siregar",
            userPhotoUrl = null,
            snackbarHostState = remember { SnackbarHostState() },
            showBottomBar = true,
            showBackButton = false,
        )
    }
}

@Preview(name = "PageDetailPesan Monster", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailPesanMonsterPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "dm_monster",
        )
    }
}

@Preview(name = "PageDetailPesan Kenangan", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailPesanKenanganPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "dm_kenangan",
        )
    }
}

@Preview(name = "PageDetailPesan GymClub", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailPesanGymClubPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "group_gymclub",
        )
    }
}

@Preview(name = "PagePesan Multi-Select", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanMultiSelectPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatListContent(
            rooms = DefaultChatRooms,
            unreadCountsByRoom = mapOf("dm_monster" to 2),
            selectedFilter = ChatInboxFilter.ALL,
            onFilterChange = {},
            searchQuery = "",
            onSearchQueryChange = {},
            onRoomClick = {},
            onRoomLongClick = {},
            selectedRoomIds = setOf("dm_kenangan", "group_gymclub"),
            onOpenNewChat = {},
            onOpenSettings = {},
            onMarkAllRead = {},
            onBack = {},
            onProfileClick = {},
            userDisplayName = "Budi Siregar",
            userPhotoUrl = null,
            snackbarHostState = remember { SnackbarHostState() },
            showBottomBar = true,
            showBackButton = false,
            unreadChatCount = 2,
        )
    }
}

@Preview(name = "PageDetail Komunitas Arsip", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailKomunitasArsipPreview() {
    val archivedGymRoom = DefaultChatRooms.last().copy(
        statusOrMembers = "2 anggota",
        lastMessage = ARCHIVED_COMMUNITY_INBOX_PREVIEW,
        participantIds = listOf("u_monster", "u_kenangan"),
        participantNames = listOf("Monster Basket", "KenanganTerindah"),
        myRemovedAtMillis = 4_000L,
        myRemovedAtSeconds = 4L,
        myRemovedAtNanoseconds = 0,
        isArchivedMember = true,
    )
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatDetailContent(
            room = archivedGymRoom,
            currentUserId = "me",
            currentUserName = "Budi Siregar",
            onBack = {},
            onOpenGroupInfo = {},
            onRequestDeleteDirectChat = {},
            onVenueDetailClick = {},
        )
    }
}

@Preview(name = "PageDetail DM Ala X (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailDmAlaXPreview() {
    val baseDayMillis = 1_733_700_000_000L
    val yesterdayMillis = baseDayMillis - 24 * 60 * 60_000L
    val dmRoom = ChatRoomUiModel(
        id = "dm_preview_x",
        name = "Monster Basket",
        isGroup = false,
        statusOrMembers = "",
        lastMessage = "Gas jam 5 sore di lapangan ya!",
        dateLabel = "Hari ini",
        avatarColorHex = 0xFF59C39CL,
        participantIds = listOf("uid_me", "u_monster"),
        participantNames = listOf("Budi Siregar", "Monster Basket"),
        otherUserId = "u_monster",
        username = "monster_basket",
    )
    val previewMessages = listOf(
        ChatMessageUiModel(
            id = "dm_x_1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Bro besok sore jadi latihan basket bareng?",
            timeText = "19:40",
            isFromMe = false,
            createdAtMillis = yesterdayMillis,
        ),
        ChatMessageUiModel(
            id = "dm_x_2",
            senderId = "uid_me",
            senderName = "Anda",
            text = "Jadi dong! Aku sekalian bawa bola baru.",
            timeText = "19:42",
            isFromMe = true,
            createdAtMillis = yesterdayMillis + 120_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_3",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Mantap, hari ini cuaca cerah nih.",
            timeText = "10:15",
            isFromMe = false,
            createdAtMillis = baseDayMillis,
        ),
        ChatMessageUiModel(
            id = "dm_x_4",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Ketemu jam 5 sore di lapangan ya!",
            timeText = "10:16",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 60_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_5",
            senderId = "uid_me",
            senderName = "Anda",
            text = "Siap, aku sudah tandai lokasinya biar gampang.",
            timeText = "10:18",
            isFromMe = true,
            createdAtMillis = baseDayMillis + 180_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_6",
            senderId = "uid_me",
            senderName = "Anda",
            text = "",
            timeText = "10:18",
            isFromMe = true,
            venueInvite = VenueInviteUiModel(
                title = "GOR Cikal USU",
                sport = "Basket",
                description = "Lapangan Basket mahasiswa\nUniversitas Sumatera Utara",
            ),
            createdAtMillis = baseDayMillis + 190_000L,
        ),
    )
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatDetailContent(
            room = dmRoom,
            currentUserId = "uid_me",
            currentUserName = "Budi Siregar",
            onBack = {},
            onOpenGroupInfo = {},
            onRequestDeleteDirectChat = {},
            onVenueDetailClick = {},
            previewPeerOnline = true,
            previewMessagesOverride = previewMessages,
        )
    }
}

@Preview(name = "PageDetail DM Ala X (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailDmAlaXEnPreview() {
    val baseDayMillis = 1_733_700_000_000L
    val yesterdayMillis = baseDayMillis - 24 * 60 * 60_000L
    val dmRoom = ChatRoomUiModel(
        id = "dm_preview_x_en",
        name = "Monster Basket",
        isGroup = false,
        statusOrMembers = "",
        lastMessage = "See you at 5 PM on the court!",
        dateLabel = "Hari ini",
        avatarColorHex = 0xFF59C39CL,
        participantIds = listOf("uid_me", "u_monster"),
        participantNames = listOf("Budi Siregar", "Monster Basket"),
        otherUserId = "u_monster",
        username = "monster_basket",
    )
    val previewMessages = listOf(
        ChatMessageUiModel(
            id = "dm_x_en_1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Are we still on for basketball practice tomorrow evening?",
            timeText = "19:40",
            isFromMe = false,
            createdAtMillis = yesterdayMillis,
        ),
        ChatMessageUiModel(
            id = "dm_x_en_2",
            senderId = "uid_me",
            senderName = "You",
            text = "Definitely! I'll bring the new ball too.",
            timeText = "19:42",
            isFromMe = true,
            createdAtMillis = yesterdayMillis + 120_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_en_3",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Awesome, weather looks great today.",
            timeText = "10:15",
            isFromMe = false,
            createdAtMillis = baseDayMillis,
        ),
        ChatMessageUiModel(
            id = "dm_x_en_4",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "See you at 5 PM on the court!",
            timeText = "10:16",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 60_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_en_5",
            senderId = "uid_me",
            senderName = "You",
            text = "Got it, I pinned the venue below.",
            timeText = "10:18",
            isFromMe = true,
            createdAtMillis = baseDayMillis + 180_000L,
        ),
        ChatMessageUiModel(
            id = "dm_x_en_6",
            senderId = "uid_me",
            senderName = "You",
            text = "",
            timeText = "10:18",
            isFromMe = true,
            venueInvite = VenueInviteUiModel(
                title = "GOR Cikal USU",
                sport = "Basketball",
                description = "Student basketball court\nUniversitas Sumatera Utara",
            ),
            createdAtMillis = baseDayMillis + 190_000L,
        ),
    )
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChatDetailContent(
            room = dmRoom,
            currentUserId = "uid_me",
            currentUserName = "Budi Siregar",
            onBack = {},
            onOpenGroupInfo = {},
            onRequestDeleteDirectChat = {},
            onVenueDetailClick = {},
            previewPeerOnline = true,
            previewMessagesOverride = previewMessages,
        )
    }
}

@Preview(name = "PageDetail Komunitas Ala X (ID)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailKomunitasAlaXPreview() {
    val baseDayMillis = 1_733_700_000_000L
    val communityRoom = ChatRoomUiModel(
        id = "group_preview_x",
        name = "GymClub Pagi",
        isGroup = true,
        statusOrMembers = "4 anggota",
        lastMessage = "KenanganTerindah: Aku ikut pemanasan jam 7!",
        dateLabel = "Hari ini",
        avatarColorHex = 0xFFE05A47L,
        participantIds = listOf("uid_me", "u_monster", "u_kenangan", "u_raka"),
        participantNames = listOf("Budi Siregar", "Monster Basket", "KenanganTerindah", "Raka Pratama"),
        createdBy = "uid_me",
        ownerId = "uid_me",
        adminIds = listOf("uid_me", "u_monster"),
    )
    val previewMessages = listOf(
        ChatMessageUiModel(
            id = "grp_x_1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Pagi semua! Siapa aja yang ikut sesi gym hari ini?",
            timeText = "06:30",
            isFromMe = false,
            createdAtMillis = baseDayMillis,
        ),
        ChatMessageUiModel(
            id = "grp_x_2",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Kita mulai pelan-pelan buat pemula juga ya.",
            timeText = "06:31",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 60_000L,
        ),
        ChatMessageUiModel(
            id = "grp_x_3",
            senderId = "uid_me",
            senderName = "Anda",
            text = "Aku berangkat 15 menit lagi!",
            timeText = "06:34",
            isFromMe = true,
            createdAtMillis = baseDayMillis + 240_000L,
        ),
        ChatMessageUiModel(
            id = "grp_x_4",
            senderId = "u_kenangan",
            senderName = "KenanganTerindah",
            text = "Aku ikut pemanasan jam 7 ya teman-teman 🙌",
            timeText = "06:35",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 300_000L,
        ),
    )
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ChatDetailContent(
            room = communityRoom,
            currentUserId = "uid_me",
            currentUserName = "Budi Siregar",
            onBack = {},
            onOpenGroupInfo = {},
            onRequestDeleteDirectChat = {},
            onVenueDetailClick = {},
            liveProfiles = mapOf(
                "u_monster" to LiveAuthorProfile(uid = "u_monster", displayName = "Monster Basket", username = "monster_basket"),
                "u_kenangan" to LiveAuthorProfile(uid = "u_kenangan", displayName = "KenanganTerindah", username = "kenangan.lari"),
            ),
            previewMessagesOverride = previewMessages,
        )
    }
}

@Preview(name = "PageDetail Komunitas Ala X (EN)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailKomunitasAlaXEnPreview() {
    val baseDayMillis = 1_733_700_000_000L
    val communityRoom = ChatRoomUiModel(
        id = "group_preview_x_en",
        name = "Morning GymClub",
        isGroup = true,
        statusOrMembers = "4 members",
        lastMessage = "KenanganTerindah: I'll join the 7 AM warm-up!",
        dateLabel = "Hari ini",
        avatarColorHex = 0xFFE05A47L,
        participantIds = listOf("uid_me", "u_monster", "u_kenangan", "u_raka"),
        participantNames = listOf("Budi Siregar", "Monster Basket", "KenanganTerindah", "Raka Pratama"),
        createdBy = "uid_me",
        ownerId = "uid_me",
        adminIds = listOf("uid_me", "u_monster"),
    )
    val previewMessages = listOf(
        ChatMessageUiModel(
            id = "grp_x_en_1",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "Morning everyone! Who's joining today's gym session?",
            timeText = "06:30",
            isFromMe = false,
            createdAtMillis = baseDayMillis,
        ),
        ChatMessageUiModel(
            id = "grp_x_en_2",
            senderId = "u_monster",
            senderName = "Monster Basket",
            text = "We'll keep it beginner-friendly as usual.",
            timeText = "06:31",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 60_000L,
        ),
        ChatMessageUiModel(
            id = "grp_x_en_3",
            senderId = "uid_me",
            senderName = "You",
            text = "Heading out in 15 minutes!",
            timeText = "06:34",
            isFromMe = true,
            createdAtMillis = baseDayMillis + 240_000L,
        ),
        ChatMessageUiModel(
            id = "grp_x_en_4",
            senderId = "u_kenangan",
            senderName = "KenanganTerindah",
            text = "I'll join the 7 AM warm-up everyone 🙌",
            timeText = "06:35",
            isFromMe = false,
            createdAtMillis = baseDayMillis + 300_000L,
        ),
    )
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ChatDetailContent(
            room = communityRoom,
            currentUserId = "uid_me",
            currentUserName = "Budi Siregar",
            onBack = {},
            onOpenGroupInfo = {},
            onRequestDeleteDirectChat = {},
            onVenueDetailClick = {},
            liveProfiles = mapOf(
                "u_monster" to LiveAuthorProfile(uid = "u_monster", displayName = "Monster Basket", username = "monster_basket"),
                "u_kenangan" to LiveAuthorProfile(uid = "u_kenangan", displayName = "KenanganTerindah", username = "kenangan.lari"),
            ),
            previewMessagesOverride = previewMessages,
        )
    }
}
