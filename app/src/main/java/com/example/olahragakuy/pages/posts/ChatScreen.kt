package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.ui.components.LocalKuyRefresh
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.platform.LocalContext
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
import android.util.Log
import com.example.olahragakuy.R
import com.example.olahragakuy.pages.profile.user.LiveAuthorProfile
import com.example.olahragakuy.pages.profile.user.LiveUserProfileCache
import com.example.olahragakuy.pages.profile.user.formatUsernameHandle
import com.example.olahragakuy.pages.venuefinder.VenueChatBridge
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.olahragakuy.ui.components.HomeNavTab
import com.example.olahragakuy.ui.components.KuyBackIconButton
import com.example.olahragakuy.ui.components.KuyBottomNavBar
import com.example.olahragakuy.ui.components.KuyHomeTopBar
import com.example.olahragakuy.ui.components.KuySubScreenTopBar
import com.example.olahragakuy.ui.components.KuyUserAvatar
import com.example.olahragakuy.ui.theme.HomeBlue
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyButton
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

enum class ChatTab(val label: String) {
    ORANG("Orang"),
    KOMUNITAS("Komunitas"),
}

enum class ChatInboxFilter(val label: String) {
    ALL("Semua"),
    UNREAD("Belum dibaca"),
    DIRECT("Orang"),
    GROUPS("Komunitas"),
    REQUESTS("Permintaan"),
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
)

private val IncomingBubbleBlue = Color(0xFF4C8EDA)
private val OutgoingBubbleOrange = Color(0xFFC44D00)
private val InputBarNavy = Color(0xFF0B1F35)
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
): Map<String, Any> {
    val safeName = name.trim().ifEmpty { if (isGroup) "Grup Olahraga" else "Teman" }.take(100)
    val cleanParticipantIds = sanitizeChatParticipantIds(participantIds)
    val cleanParticipantNames = participantNames
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals("Anda", ignoreCase = true) }
        .distinct()
    return mapOf(
        "name" to safeName,
        "isGroup" to isGroup,
        "statusOrMembers" to statusOrMembers.trim(),
        "lastMessage" to lastMessage.trim(),
        "dateLabel" to dateLabel.trim(),
        "participantIds" to cleanParticipantIds,
        "participantNames" to cleanParticipantNames,
        "updatedAt" to updatedAt,
    )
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
            if (key !in deduplicated) {
                deduplicated[key] = rawRoom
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
    val displayMembers = listOf("Anda") + selectedFriends.map { it.displayName }
    val storedMemberNames = (listOf(creatorName) + selectedFriends.map { it.displayName }).distinct()
    val storedMemberIds = (listOf(creatorId) + selectedFriends.map { it.uid }).filter { it.isNotBlank() }.distinct()
    val roomId = "group_${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis()}"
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
    )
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
) {
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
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
    var remoteRooms by remember {
        mutableStateOf(if (isPreview) DefaultChatRooms else emptyList())
    }

    val currentUser = remember(isPreview) { if (isPreview) null else currentUserOrNull() }
    val currentUserId = currentUser?.uid ?: "me"
    val currentUserName = remember(currentUser) { currentUser.resolveDisplayName("Anda") }

    if (!isPreview) {
        LaunchedEffect(initialSelectedRoomId) {
            val targetId = initialSelectedRoomId?.trim().orEmpty()
            if (targetId.isNotEmpty()) {
                selectedRoomId = targetId
            }
        }

        LaunchedEffect(initialSelectedRoomId, initialDirectRoom) {
            if (initialSelectedRoomId == null && initialDirectRoom == null) {
                VenueChatBridge.consumePendingTarget()?.let { target ->
                    pendingVenueRoom = target.room
                    selectedFilter = ChatInboxFilter.ALL
                    selectedRoomId = target.roomId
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
                            remoteRooms = snap.documents.mapNotNull { doc ->
                                val data = doc.data.orEmpty()
                                val rawName = (data["name"] as? String)?.takeIf { it.isNotBlank() }
                                    ?: return@mapNotNull null
                                val isGroup = (data["isGroup"] as? Boolean) ?: false
                                val memberIds = sanitizeChatParticipantIds(
                                    (data["participantIds"] as? List<*>)
                                        .orEmpty()
                                        .mapNotNull { it as? String },
                                )
                                val memberNames = (data["participantNames"] as? List<*>)
                                    .orEmpty()
                                    .mapNotNull { it as? String }

                                // Hanya tampilkan room di mana akun aktif benar-benar menjadi peserta
                                val isParticipant = (isValidChatUserUid(currentUserId) && currentUserId in memberIds) ||
                                    (!isGroup && isDirectRoomIdForUser(doc.id, currentUserId))
                                if (!isParticipant) return@mapNotNull null

                                val displayName = resolveChatRoomDisplayName(
                                    fallbackName = rawName,
                                    isGroup = isGroup,
                                    participantNames = memberNames,
                                    currentUserName = currentUserName,
                                )
                                val statusOrMembers = if (isGroup) {
                                    val others = memberNames.filterNot {
                                        it.equals(currentUserName, ignoreCase = true) ||
                                            it.equals("Anda", ignoreCase = true)
                                    }
                                    (listOf("Anda") + others).joinToString(",")
                                } else {
                                    (data["statusOrMembers"] as? String) ?: "Akun diikuti"
                                }
                                val lastMsg = (data["lastMessage"] as? String).orEmpty()
                                val dateStr = (data["dateLabel"] as? String).orEmpty()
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
                                )
                                if (isGroup) {
                                    parsedRoom
                                } else {
                                    parsedRoom.copy(
                                        otherUserId = extractOtherDirectParticipantUid(parsedRoom, currentUserId),
                                    )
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

    val profileUidsToLoad = remember(
        remoteRooms,
        LocalChatRooms.toList(),
        pendingVenueRoom,
        initialDirectRoom,
        followingFriends,
        currentUserId,
    ) {
        buildList {
            if (isValidChatUserUid(currentUserId)) add(currentUserId)
            (remoteRooms + LocalChatRooms.toList() + listOfNotNull(pendingVenueRoom, initialDirectRoom))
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
        LocalChatRooms.toList(),
        remoteRooms,
        liveProfiles,
        currentUserId,
        initialDirectRoom,
        pendingVenueRoom,
    ) {
        if (isPreview) {
            DefaultChatRooms
        } else {
            val combinedHydrated = (
                remoteRooms +
                    LocalChatRooms.toList() +
                    listOfNotNull(pendingVenueRoom, initialDirectRoom)
                ).map { hydrateChatRoomWithLiveProfiles(it, currentUserId, liveProfiles) }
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

    val activeRoom = remember(allRooms, selectedRoomId, initialDirectRoom, pendingVenueRoom, liveProfiles, currentUserId) {
        val found = allRooms.firstOrNull { it.id == selectedRoomId }
            ?: pendingVenueRoom?.takeIf { it.id == selectedRoomId }
            ?: initialDirectRoom?.takeIf { it.id == selectedRoomId }
        found?.let { hydrateChatRoomWithLiveProfiles(it, currentUserId, liveProfiles) }
    }

    val shouldReturnDirectlyOnBack = exitOnDetailBack || returnDirectlyOnBack

    val handleDetailBack: () -> Unit = {
        if (shouldReturnDirectlyOnBack) onBack() else selectedRoomId = null
    }

    BackHandler(enabled = selectedRoomId != null) {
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

    when {
        activeRoom != null -> {
            ChatDetailContent(
                room = activeRoom,
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                onBack = handleDetailBack,
                onCallClick = { notice = "Fitur panggilan suara segera hadir." },
                onVenueDetailClick = { venueTitle ->
                    if (onOpenVenueFinder != null) {
                        onOpenVenueFinder(venueTitle)
                    } else {
                        notice = "Membuka detail lokasi $venueTitle."
                    }
                },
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
                                ),
                                SetOptions.merge(),
                            )
                            .addOnSuccessListener {
                                isCreatingCommunity = false
                                LocalChatRooms.removeAll { it.id == newGroup.id }
                                LocalChatRooms.add(0, newGroup)
                                composeStage = ChatComposeStage.NONE
                                selectedFilter = ChatInboxFilter.ALL
                                selectedRoomId = newGroup.id
                            }
                            .addOnFailureListener { err ->
                                isCreatingCommunity = false
                                createCommunityError = err.localizedMessage
                                    ?: "Gagal membuat komunitas. Periksa koneksi lalu coba lagi."
                                Log.e(
                                    TAG_CHAT_SCREEN,
                                    "Gagal menyimpan grup baru room=${newGroup.id}: ${err.message}",
                                    err,
                                )
                            }
                    } catch (e: Exception) {
                        isCreatingCommunity = false
                        createCommunityError = e.localizedMessage
                            ?: "Gagal membuat komunitas. Coba lagi."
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
                onRoomClick = { room -> selectedRoomId = room.id },
                onOpenNewChat = {
                    createCommunityError = null
                    composeStage = ChatComposeStage.NEW_CHAT
                },
                onOpenSettings = { showSettingsDialog = true },
                onMarkAllRead = {
                    if (!isPreview) {
                        RealtimeBadgeStore.markAllChatRoomsRead(
                            userId = currentUserId,
                            roomIds = allRooms.map { it.id },
                            context = context,
                        )
                    }
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Semua pesan ditandai telah dibaca")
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

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = ChatSearchPillBg,
            titleContentColor = Color.White,
            textContentColor = HomeText,
            title = {
                Text(
                    text = "Pengaturan Pesan",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = "Fitur pengaturan pesan masih dalam tahap pengembangan.",
                    fontFamily = Poppins,
                    color = HomeText.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text(
                        text = "Tutup",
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
            title = { Text("Informasi", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontFamily = Poppins) },
            confirmButton = {
                TextButton(onClick = { notice = null }) {
                    Text("Mengerti", color = HomeOrange, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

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
    showBottomBar: Boolean = false,
    showBackButton: Boolean = true,
    unreadChatCount: Int = 0,
    onSelectTab: (HomeNavTab) -> Unit = {},
) {
    var filterMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = HomeNavy,
        contentColor = HomeText,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (showBackButton) {
                KuySubScreenTopBar(
                    title = "Pesan",
                    onBackClick = onBack,
                    showDivider = true,
                )
            } else {
                KuyHomeTopBar(
                    userAvatarUrl = userPhotoUrl,
                    userDisplayName = userDisplayName,
                    showStreak = false,
                    showBottomDivider = true,
                    expandCenterContent = false,
                    onProfileClick = onProfileClick,
                    centerContent = {
                        Text(
                            text = "Pesan",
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
                                        text = selectedFilter.label,
                                        color = Color.White,
                                        fontFamily = Poppins,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Pilih kategori pesan",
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewChat,
                shape = CircleShape,
                containerColor = HomeOrange,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier.size(56.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddComment,
                    contentDescription = "Pesan baru",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                KuyBottomNavBar(
                    selectedTab = HomeNavTab.CHAT,
                    onSelectTab = onSelectTab,
                    unreadChatCount = unreadChatCount,
                )
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeNavy)
                .padding(insets),
        ) {
            // Search bar pill gelap ramping ala X DM
            ChatSearchPillField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )

            // Daftar percakapan nyata di atas kanvas gelap bersih
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(HomeNavy),
                contentPadding = PaddingValues(bottom = 88.dp),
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
                            onClick = { onRoomClick(room) },
                        )
                    }
                }
            }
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
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = ChatSearchPillBg,
        shape = RoundedCornerShape(16.dp),
    ) {
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.ALL.label,
            icon = Icons.Rounded.ChatBubbleOutline,
            selected = selectedFilter == ChatInboxFilter.ALL,
            onClick = { onSelectFilter(ChatInboxFilter.ALL) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.UNREAD.label,
            icon = Icons.Rounded.MarkChatUnread,
            selected = selectedFilter == ChatInboxFilter.UNREAD,
            onClick = { onSelectFilter(ChatInboxFilter.UNREAD) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.DIRECT.label,
            icon = Icons.Rounded.PersonOutline,
            selected = selectedFilter == ChatInboxFilter.DIRECT,
            onClick = { onSelectFilter(ChatInboxFilter.DIRECT) },
        )
        ChatCategoryFilterMenuItem(
            label = ChatInboxFilter.GROUPS.label,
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
            label = ChatInboxFilter.REQUESTS.label,
            icon = Icons.Rounded.MoveToInbox,
            selected = selectedFilter == ChatInboxFilter.REQUESTS,
            onClick = { onSelectFilter(ChatInboxFilter.REQUESTS) },
        )
        ChatCategoryFilterMenuItem(
            label = "Pengaturan",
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
            label = "Tandai semua dibaca",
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
                    contentDescription = "Aktif",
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
) {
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
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Cari pesan",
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
                        onClickLabel = "Hapus pencarian",
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus pencarian",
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
                hasQuery -> "Tidak ditemukan"
                isWelcomeInboxEmpty -> "Selamat datang di kotak masuk!"
                selectedFilter == ChatInboxFilter.UNREAD -> "Semua pesan sudah dibaca"
                selectedFilter == ChatInboxFilter.DIRECT -> "Belum ada percakapan personal"
                selectedFilter == ChatInboxFilter.GROUPS -> "Belum ada komunitas"
                selectedFilter == ChatInboxFilter.REQUESTS -> "Belum ada permintaan pesan"
                else -> "Belum ada percakapan"
            },
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = if (isWelcomeInboxEmpty) 20.sp else 16.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            text = when {
                hasQuery -> "Tidak ada obrolan yang cocok dengan \"${query.trim()}\"."
                isWelcomeInboxEmpty -> "Mulai percakapan, bagikan lokasi olahraga, atau buat komunitas baru dengan temanmu."
                selectedFilter == ChatInboxFilter.UNREAD -> "Kamu tidak memiliki pesan yang belum dibaca saat ini."
                selectedFilter == ChatInboxFilter.DIRECT -> "Ketuk tombol pesan baru di kanan bawah untuk mulai chat dengan temanmu."
                selectedFilter == ChatInboxFilter.GROUPS -> "Buat komunitas baru untuk olahraga bareng temanmu."
                selectedFilter == ChatInboxFilter.REQUESTS -> "Pesan masuk dari pengguna yang belum kamu ikuti akan tampil di sini."
                else -> "Mulai percakapan baru dengan teman olahragamu."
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
                    text = "Tulis pesan",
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
    onClick: () -> Unit,
) {
    val badgeText = formatBadgeCount(unreadCount)
    val hasUnread = badgeText != null
    val handleText = if (!room.isGroup && room.username.isNotBlank()) {
        formatUsernameHandle(room.username, room.name)
    } else {
        ""
    }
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KuyUserAvatar(
                name = room.name,
                size = 46.dp,
                fontSize = 18.sp,
                photoUrl = if (room.isGroup) null else room.photoUrl.ifBlank { null },
                backgroundColor = Color(room.avatarColorHex),
            )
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
                    if (room.dateLabel.isNotBlank()) {
                        Text(
                            text = room.dateLabel,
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
                        text = room.lastMessage,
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
    onCallClick: () -> Unit,
    onVenueDetailClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val refreshRegistry = LocalKuyRefresh.current
    val isPreview = LocalInspectionMode.current
    var messageInput by rememberSaveable(room.id) { mutableStateOf("") }
    var remoteMessages by remember(room.id) { mutableStateOf<List<ChatMessageUiModel>>(emptyList()) }

    if (!isPreview) {
        DisposableEffect(room.id, currentUserId) {
            RealtimeBadgeStore.setActiveOpenChatRoom(
                userId = currentUserId,
                roomId = room.id,
                context = context,
            )
            onDispose {
                RealtimeBadgeStore.clearActiveOpenChatRoom(room.id)
            }
        }
    }

    if (!isPreview) {
        DisposableEffect(room.id, currentUserId) {
            var listener: ListenerRegistration? = null
            try {
                listener = FirebaseFirestore.getInstance()
                    .collection(CHAT_COLLECTION)
                    .document(room.id)
                    .collection(CHAT_MESSAGES_SUBCOLLECTION)
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .limitToLast(100)
                    .addRefreshableSnapshotListener(refreshRegistry) { snap, error ->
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
        DefaultRoomMessages[room.id].orEmpty()
    } else {
        LocalChatMessages[room.id].orEmpty()
    }
    val messages = remember(localMessages, remoteMessages) {
        mergeChatMessages(
            localMessages = localMessages,
            remoteMessages = remoteMessages,
        )
    }

    if (!isPreview) {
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
        val trimmed = messageInput.trim()
        if (trimmed.isNotEmpty()) {
            val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val dateNow = SimpleDateFormat("d/M", Locale.getDefault()).format(Date())
            val msgId = "msg_${System.currentTimeMillis()}"
            val activeSenderId = currentUserOrNull()?.uid?.trim()
                ?.takeIf { isValidChatUserUid(it) }
                ?: currentUserId
            val newMsg = ChatMessageUiModel(
                id = msgId,
                senderId = activeSenderId,
                senderName = if (room.isGroup) "Anda" else currentUserName,
                text = trimmed,
                timeText = timeNow,
                isFromMe = true,
                createdAtMillis = System.currentTimeMillis(),
            )
            LocalChatMessages[room.id] = messages + newMsg

            // Perbarui preview pesan terakhir pada daftar ruang obrolan dan naikkan ke urutan teratas
            val roomIdx = LocalChatRooms.indexOfFirst { it.id == room.id }
            val updatedPreview = if (room.isGroup) "$currentUserName: $trimmed" else trimmed
            val updatedRoom = (if (roomIdx >= 0) LocalChatRooms[roomIdx] else room).copy(
                lastMessage = updatedPreview,
                dateLabel = dateNow,
            )
            if (roomIdx >= 0) {
                LocalChatRooms.removeAt(roomIdx)
            }
            LocalChatRooms.add(0, updatedRoom)
            messageInput = ""

            if (!isPreview) {
                try {
                    val db = FirebaseFirestore.getInstance()
                    val chatRef = db.collection(CHAT_COLLECTION).document(room.id)
                    val roomPayload = buildChatRoomFirestorePayload(
                        name = room.name,
                        isGroup = room.isGroup,
                        statusOrMembers = room.statusOrMembers,
                        lastMessage = updatedPreview,
                        dateLabel = dateNow,
                        participantIds = room.participantIds + activeSenderId,
                        participantNames = room.participantNames + currentUserName + room.name,
                    )
                    chatRef.set(roomPayload, SetOptions.merge())
                        .addOnFailureListener { err ->
                            Log.e(TAG_CHAT_SCREEN, "Gagal menyimpan chat ke Firestore: ${err.message}", err)
                        }
                    val messagePayload = buildChatMessageFirestorePayload(
                        senderId = activeSenderId,
                        senderName = currentUserName,
                        text = trimmed,
                        timeText = timeNow,
                    )
                    chatRef.collection(CHAT_MESSAGES_SUBCOLLECTION)
                        .document(msgId)
                        .set(messagePayload)
                        .addOnFailureListener { err ->
                            Log.e(TAG_CHAT_SCREEN, "Gagal mengirim pesan ke Firestore: ${err.message}", err)
                        }
                } catch (e: Exception) {
                    Log.e(TAG_CHAT_SCREEN, "Exception saat kirim pesan: ${e.message}", e)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = HomeNavy,
        contentColor = HomeText,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HomeBlue)
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KuyBackIconButton(
                    onClick = onBack,
                    contentDescription = "Kembali",
                )
                KuyUserAvatar(
                    name = room.name,
                    size = 42.dp,
                    fontSize = 17.sp,
                    photoUrl = if (room.isGroup) null else room.photoUrl.ifBlank { null },
                    backgroundColor = Color(room.avatarColorHex),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.name,
                        color = HomeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = room.statusOrMembers,
                        color = HomeText.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onCallClick) {
                    PhoneCallIcon(modifier = Modifier.size(24.dp))
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InputBarNavy)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BasicTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = HomeText,
                        fontSize = 12.sp,
                    ),
                    cursorBrush = SolidColor(HomeOrange),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    decorationBox = { innerTextField ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = HomeNavy,
                            border = BorderStroke(1.dp, KuyButton),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (messageInput.isEmpty()) {
                                    Text(
                                        text = "Apa yang anda pikirkan",
                                        color = HomeText.copy(alpha = 0.7f),
                                        fontSize = 11.sp,
                                    )
                                }
                                innerTextField()
                            }
                        }
                    },
                )
                IconButton(
                    onClick = sendMessage,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_send),
                        contentDescription = "Kirim pesan",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubbleRow(
                    message = msg,
                    isGroup = room.isGroup,
                    onVenueDetailClick = onVenueDetailClick,
                )
            }
        }
    }
}

@Composable
private fun ChatMessageBubbleRow(
    message: ChatMessageUiModel,
    isGroup: Boolean,
    onVenueDetailClick: (String) -> Unit,
) {
    val senderPalette = listOf(
        Color(0xFF59C39C),
        Color(0xFF6B8FF7),
        Color(0xFFF2B84B),
    )
    val senderColor = if (message.senderName.contains("Monster", ignoreCase = true)) {
        Color(0xFF59C39C)
    } else if (message.senderName.contains("Kenangan", ignoreCase = true)) {
        Color(0xFF6B8FF7)
    } else {
        senderPalette[message.senderName.hashCode().mod(senderPalette.size)]
    }

    if (message.venueInvite != null) {
        if (message.isFromMe) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Top,
            ) {
                VenueInviteCard(
                    invite = message.venueInvite,
                    timeText = message.timeText,
                    onClick = { onVenueDetailClick(message.venueInvite.title) },
                )
                Spacer(Modifier.width(8.dp))
                KuyUserAvatar(
                    name = message.senderName,
                    size = 26.dp,
                    fontSize = 11.sp,
                    backgroundColor = Color(0xFFFFE35B),
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top,
            ) {
                KuyUserAvatar(
                    name = message.senderName,
                    size = 26.dp,
                    fontSize = 11.sp,
                    backgroundColor = senderColor,
                )
                Spacer(Modifier.width(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isGroup) {
                        Text(
                            text = message.senderName,
                            color = HomeText.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                    VenueInviteCard(
                        invite = message.venueInvite,
                        timeText = message.timeText,
                        onClick = { onVenueDetailClick(message.venueInvite.title) },
                    )
                }
            }
        }
        return
    }

    if (message.isFromMe) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = OutgoingBubbleOrange,
                contentColor = HomeText,
                modifier = Modifier.widthIn(min = 96.dp, max = 250.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    if (isGroup) {
                        Text(
                            text = "Anda",
                            color = HomeText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                    Text(
                        text = message.text,
                        color = HomeText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.End,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = message.timeText,
                        color = HomeText.copy(alpha = 0.8f),
                        fontSize = 8.sp,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            KuyUserAvatar(
                name = message.senderName,
                size = 26.dp,
                fontSize = 11.sp,
                backgroundColor = Color(0xFFFFE35B),
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            KuyUserAvatar(
                name = message.senderName,
                size = 26.dp,
                fontSize = 11.sp,
                backgroundColor = senderColor,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = IncomingBubbleBlue,
                contentColor = HomeText,
                modifier = Modifier.widthIn(min = 96.dp, max = 250.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    if (isGroup) {
                        Text(
                            text = message.senderName,
                            color = HomeText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                    Text(
                        text = message.text,
                        color = HomeText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = message.timeText,
                        color = HomeText.copy(alpha = 0.8f),
                        fontSize = 8.sp,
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
                    Text("Lihat", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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

@Composable
private fun PhoneCallIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.16f)
            lineTo(size.width * 0.38f, size.height * 0.16f)
            lineTo(size.width * 0.45f, size.height * 0.34f)
            lineTo(size.width * 0.34f, size.height * 0.44f)
            quadraticTo(
                size.width * 0.44f,
                size.height * 0.62f,
                size.width * 0.58f,
                size.height * 0.68f,
            )
            lineTo(size.width * 0.68f, size.height * 0.57f)
            lineTo(size.width * 0.86f, size.height * 0.64f)
            lineTo(size.width * 0.86f, size.height * 0.78f)
            quadraticTo(
                size.width * 0.84f,
                size.height * 0.90f,
                size.width * 0.68f,
                size.height * 0.88f,
            )
            quadraticTo(
                size.width * 0.22f,
                size.height * 0.78f,
                size.width * 0.14f,
                size.height * 0.32f,
            )
            quadraticTo(
                size.width * 0.12f,
                size.height * 0.18f,
                size.width * 0.24f,
                size.height * 0.16f,
            )
            close()
        }
        drawPath(path = path, color = HomeOrange)
        drawArc(
            color = HomeOrange,
            startAngle = -65f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(size.width * 0.35f, size.height * 0.15f),
            size = size * 0.5f,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Preview(name = "PagePesan", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanPreview() {
    OlahragaKuyTheme {
        ChatScreen(
            onBack = {},
            showBottomBar = true,
            showBackButton = false,
            unreadChatCount = 2,
            userDisplayName = "Budi Siregar",
        )
    }
}

@Preview(name = "PagePesan Empty", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PagePesanEmptyPreview() {
    OlahragaKuyTheme {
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
    OlahragaKuyTheme {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "dm_monster",
        )
    }
}

@Preview(name = "PageDetailPesan Kenangan", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailPesanKenanganPreview() {
    OlahragaKuyTheme {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "dm_kenangan",
        )
    }
}

@Preview(name = "PageDetailPesan GymClub", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PageDetailPesanGymClubPreview() {
    OlahragaKuyTheme {
        ChatScreen(
            onBack = {},
            initialSelectedRoomId = "group_gymclub",
        )
    }
}
