package com.example.olahragakuy.pages.posts

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.example.olahragakuy.ui.components.RefreshRegistry
import com.example.olahragakuy.ui.components.addRefreshableSnapshotListener
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.notification
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Date

private const val TAG_REALTIME_BADGE = "RealtimeBadgeTracker"
private const val BADGE_PREFS_NAME = "olahragakuy_realtime_badges_prefs"
private const val KEY_PREFIX_NOTIF_SEEN = "notif_seen_"
private const val KEY_PREFIX_CHAT_READ = "chat_read_"
private const val KEY_NOTIF_PERMISSION_PROMPTED = "notif_permission_prompted"
private const val MAX_OBSERVED_CHAT_ROOMS = 30
private const val MAX_OBSERVED_MESSAGES_PER_ROOM = 50L
private const val MAX_OBSERVED_NOTIFICATIONS = 50L

data class BadgeChatMessageMeta(
    val id: String,
    val senderId: String,
    val createdAtMillis: Long,
    val senderName: String = "",
    val text: String = "",
    val venueInviteTitle: String? = null,
)

data class BadgeNotificationMeta(
    val id: String,
    val actorId: String,
    val createdAtMillis: Long,
    val actorName: String = "",
    val postId: String = "",
    val type: NotificationType = NotificationType.LIKE,
)

private data class ObservedChatRoomMeta(
    val roomId: String,
    val rawName: String,
    val participantNames: List<String>,
    val isGroup: Boolean,
)

private data class RoomHistoryCutoffState(
    val serverSeconds: Long = 0L,
    val serverNanoseconds: Int = 0,
    val estimatedMillis: Long = 0L,
    val hasHistoryFullReset: Boolean = false,
    val isPendingServerCommit: Boolean = false,
) {
    val hasActiveServerCutoff: Boolean
        get() = hasActiveHistoryCutoff(serverSeconds, serverNanoseconds)

    val signature: String
        get() = "$serverSeconds:$serverNanoseconds:$hasHistoryFullReset:$isPendingServerCommit"
}

/**
 * Memformat angka badge untuk UI: mengembalikan `null` jika `<= 0`, angka langsung untuk `1..99`,
 * dan `"99+"` jika lebih dari 99.
 */
fun formatBadgeCount(count: Int): String? = when {
    count <= 0 -> null
    count > 99 -> "99+"
    else -> count.toString()
}

/**
 * Menghitung jumlah pesan belum dibaca pada satu ruang chat.
 *
 * - Pesan milik diri sendiri (`senderId == currentUserId`) tidak dihitung sebagai belum dibaca.
 * - Jika pengguna sudah pernah membalas di ruang tersebut (termasuk dari perangkat lain),
 *   pesan yang muncul sebelum atau bersamaan dengan balasan terakhir pengguna dianggap sudah dibaca.
 * - Jika pengguna pernah menghapus riwayat DM/arsip untuk diri sendiri ([deletedAtMillis] > 0),
 *   pesan sebelum atau tepat saat waktu hapus tidak dihitung sebagai belum dibaca — kecuali
 *   [hasHistoryFullReset] bernilai `true` (sentinel `Timestamp(0, 0)` saat re-add ON).
 * - Jika [historyVisibleFromMillis] > 0 (cutoff OFF aktif), pesan dengan `createdAtMillis < historyVisibleFromMillis`
 *   diabaikan dari hitungan belum dibaca.
 */
fun countUnreadChatMessages(
    messages: List<BadgeChatMessageMeta>,
    currentUserId: String,
    persistedLastReadMillis: Long,
    deletedAtMillis: Long = 0L,
    historyVisibleFromMillis: Long = 0L,
    hasHistoryFullReset: Boolean = false,
): Int {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty() || messages.isEmpty()) return 0

    val safeHistoryCutoffMillis = historyVisibleFromMillis.coerceAtLeast(0L)
    val latestMyMessageMillis = messages
        .asSequence()
        .filter { it.senderId.trim() == cleanUid }
        .maxOfOrNull { it.createdAtMillis }
        ?: 0L

    val effectiveLastReadMillis = if (hasHistoryFullReset) {
        maxOf(
            persistedLastReadMillis.coerceAtLeast(0L),
            latestMyMessageMillis.coerceAtLeast(0L),
        )
    } else {
        maxOf(
            persistedLastReadMillis.coerceAtLeast(0L),
            latestMyMessageMillis.coerceAtLeast(0L),
            deletedAtMillis.coerceAtLeast(0L),
        )
    }

    return messages.count { msg ->
        val sender = msg.senderId.trim()
        sender.isNotEmpty() &&
            sender != cleanUid &&
            (safeHistoryCutoffMillis <= 0L || msg.createdAtMillis >= safeHistoryCutoffMillis) &&
            msg.createdAtMillis > effectiveLastReadMillis
    }
}

private fun isDirectRoomIdBelongingToUser(roomId: String, currentUserId: String): Boolean {
    val cleanCurrent = currentUserId.trim()
    val cleanId = roomId.trim()
    if (!isValidChatUserUid(cleanCurrent) || !cleanId.startsWith("dm_")) return false
    val body = cleanId.removePrefix("dm_")
    val otherCandidate = when {
        body.startsWith("${cleanCurrent}_") -> body.removePrefix("${cleanCurrent}_").trim()
        body.endsWith("_$cleanCurrent") -> body.removeSuffix("_$cleanCurrent").trim()
        else -> ""
    }
    return isValidChatUserUid(otherCandidate) && otherCandidate != cleanCurrent
}

/**
 * Menentukan apakah [currentUserId] masih berhak memantau badge/notifikasi pada ruang chat ini.
 *
 * - Jika [participantIds] tidak kosong:
 *   - Untuk Komunitas (`isGroup == true`): ketat hanya berdasarkan `currentUserId in participantIds`
 *     (tanpa fallback nama, sehingga user yang keluar atau di-kick langsung berhenti dipantau).
 *   - Untuk DM (`!isGroup`): `currentUserId in participantIds` atau format ID kanonis `dm_<uidA>_<uidB>`.
 * - Fallback [participantNames] hanya digunakan pada dokumen legacy dengan [participantIds] kosong.
 */
fun isUserEligibleChatParticipant(
    roomId: String,
    isGroup: Boolean,
    currentUserId: String,
    userDisplayName: String,
    participantIds: List<String>,
    participantNames: List<String>,
): Boolean {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty()) return false

    val cleanParticipantIds = sanitizeChatParticipantIds(participantIds)
    if (cleanParticipantIds.isNotEmpty()) {
        return if (isGroup) {
            cleanUid in cleanParticipantIds
        } else {
            cleanUid in cleanParticipantIds || isDirectRoomIdBelongingToUser(roomId, cleanUid)
        }
    }

    if (!isGroup && isDirectRoomIdBelongingToUser(roomId, cleanUid)) {
        return true
    }

    val cleanDisplayName = userDisplayName.trim()
    if (cleanDisplayName.isNotEmpty()) {
        return participantNames.any { it.trim().equals(cleanDisplayName, ignoreCase = true) }
    }
    return false
}

/**
 * Menghitung jumlah notifikasi yang belum dilihat pengguna.
 * Notifikasi yang dipicu oleh diri sendiri (`actorId == currentUserId`) tidak dihitung.
 */
fun countUnreadNotifications(
    notifications: List<BadgeNotificationMeta>,
    currentUserId: String,
    lastSeenMillis: Long,
): Int {
    val cleanUid = currentUserId.trim()
    if (cleanUid.isEmpty() || notifications.isEmpty()) return 0

    val safeLastSeen = lastSeenMillis.coerceAtLeast(0L)
    return notifications.count { notif ->
        val actor = notif.actorId.trim()
        actor != cleanUid && notif.createdAtMillis > safeLastSeen
    }
}

fun serializeReadTimestamps(map: Map<String, Long>): String {
    return map.entries
        .asSequence()
        .mapNotNull { (roomId, millis) ->
            val cleanId = roomId.trim().replace("\n", "").replace("\r", "")
            if (cleanId.isNotEmpty() && millis > 0L) "$cleanId=$millis" else null
        }
        .joinToString(separator = "\n")
}

fun parseReadTimestamps(raw: String?): Map<String, Long> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = linkedMapOf<String, Long>()
    raw.lineSequence().forEach { line ->
        val sep = line.lastIndexOf('=')
        if (sep > 0) {
            val key = line.substring(0, sep).trim()
            val value = line.substring(sep + 1).trim().toLongOrNull() ?: 0L
            if (key.isNotEmpty() && value > 0L) {
                result[key] = value
            }
        }
    }
    return result
}

/**
 * Penyimpanan lokal status "sudah dibaca/dilihat" per akun (`uid`) menggunakan [SharedPreferences].
 */
object RealtimeBadgePrefs {
    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(BADGE_PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun loadLastSeenNotificationMillis(context: Context, userId: String): Long {
        val cleanUid = userId.trim()
        if (cleanUid.isEmpty()) return 0L
        return prefs(context).getLong(KEY_PREFIX_NOTIF_SEEN + cleanUid, 0L).coerceAtLeast(0L)
    }

    @Synchronized
    fun saveLastSeenNotificationMillis(context: Context, userId: String, millis: Long) {
        val cleanUid = userId.trim()
        if (cleanUid.isEmpty()) return
        val safeMillis = millis.coerceAtLeast(0L)
        val sp = prefs(context)
        val previous = sp.getLong(KEY_PREFIX_NOTIF_SEEN + cleanUid, 0L)
        if (safeMillis > previous) {
            sp.edit { putLong(KEY_PREFIX_NOTIF_SEEN + cleanUid, safeMillis) }
        }
    }

    @Synchronized
    fun loadChatReadMap(context: Context, userId: String): Map<String, Long> {
        val cleanUid = userId.trim()
        if (cleanUid.isEmpty()) return emptyMap()
        return parseReadTimestamps(prefs(context).getString(KEY_PREFIX_CHAT_READ + cleanUid, null))
    }

    @Synchronized
    fun saveChatReadMap(context: Context, userId: String, map: Map<String, Long>) {
        val cleanUid = userId.trim()
        if (cleanUid.isEmpty()) return
        prefs(context).edit {
            putString(KEY_PREFIX_CHAT_READ + cleanUid, serializeReadTimestamps(map))
        }
    }

    @Synchronized
    fun hasRequestedNotificationPermission(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_NOTIF_PERMISSION_PROMPTED, false)
    }

    @Synchronized
    fun markNotificationPermissionRequested(context: Context) {
        prefs(context).edit { putBoolean(KEY_NOTIF_PERMISSION_PROMPTED, true) }
    }
}

/**
 * Store reaktif untuk menghitung dan menyinkronkan jumlah badge belum dibaca
 * (Notifikasi & Chat) secara realtime khusus untuk akun yang sedang login.
 */
object RealtimeBadgeStore {
    var activeUserId by mutableStateOf<String?>(null)
        private set

    var unreadNotificationCount by mutableIntStateOf(0)
        private set

    var unreadChatCount by mutableIntStateOf(0)
        private set

    var unreadChatCountsByRoom by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    var lastSeenNotificationMillis by mutableLongStateOf(0L)
        private set

    private var chatReadMillisByRoom: Map<String, Long> = emptyMap()
    private var chatDeletedAtMillisByRoom: Map<String, Long> = emptyMap()
    private var chatHistoryVisibleFromMillisByRoom: Map<String, Long> = emptyMap()
    private var chatHistoryFullResetByRoom: Map<String, Boolean> = emptyMap()
    private var roomMessagesByRoom: Map<String, List<BadgeChatMessageMeta>> = emptyMap()
    private var cachedNotifications: List<BadgeNotificationMeta> = emptyList()
    private var activeOpenChatRoomId: String? = null
    private var isNotificationScreenOpen: Boolean = false

    fun bindUser(
        userId: String?,
        persistedNotifSeenMillis: Long = 0L,
        persistedChatReadMap: Map<String, Long> = emptyMap(),
    ) {
        val cleanUid = userId?.trim()?.takeIf { it.isNotEmpty() }
        if (activeUserId != cleanUid) {
            activeUserId = cleanUid
            lastSeenNotificationMillis = persistedNotifSeenMillis.coerceAtLeast(0L)
            chatReadMillisByRoom = persistedChatReadMap
            chatDeletedAtMillisByRoom = emptyMap()
            chatHistoryVisibleFromMillisByRoom = emptyMap()
            chatHistoryFullResetByRoom = emptyMap()
            roomMessagesByRoom = emptyMap()
            cachedNotifications = emptyList()
            unreadChatCountsByRoom = emptyMap()
            unreadChatCount = 0
            unreadNotificationCount = 0
            activeOpenChatRoomId = null
            isNotificationScreenOpen = false
        }
    }

    fun updateNotifications(
        userId: String,
        notifications: List<BadgeNotificationMeta>,
        context: Context? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        val cleanUid = userId.trim()
        if (activeUserId != cleanUid) return
        cachedNotifications = notifications

        if (isNotificationScreenOpen) {
            val latestMillis = notifications.maxOfOrNull { it.createdAtMillis } ?: 0L
            advanceNotificationSeenLocked(cleanUid, maxOf(nowMillis, latestMillis), context)
        } else {
            recomputeNotificationBadgeLocked(cleanUid)
        }
    }

    fun setNotificationScreenOpen(
        isOpen: Boolean,
        userId: String?,
        context: Context? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        isNotificationScreenOpen = isOpen
        val cleanUid = userId?.trim().orEmpty()
        if (isOpen && cleanUid.isNotEmpty() && activeUserId == cleanUid) {
            val latestMillis = cachedNotifications.maxOfOrNull { it.createdAtMillis } ?: 0L
            advanceNotificationSeenLocked(cleanUid, maxOf(nowMillis, latestMillis), context)
            if (context != null) {
                RealtimeSystemNotifier.cancelAllSocialNotifications(context)
            }
        }
    }

    fun isNotificationScreenCurrentlyOpen(): Boolean = isNotificationScreenOpen

    fun currentOpenChatRoomId(): String? = activeOpenChatRoomId

    fun lastReadMillisForRoom(userId: String?, roomId: String): Long {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return 0L
        return chatReadMillisByRoom[roomId] ?: 0L
    }

    fun deletedAtMillisForRoom(userId: String?, roomId: String): Long {
        val cleanUid = userId?.trim().orEmpty()
        val cleanRoomId = roomId.trim()
        if (cleanUid.isEmpty() || cleanRoomId.isEmpty() || activeUserId != cleanUid) return 0L
        return chatDeletedAtMillisByRoom[cleanRoomId] ?: 0L
    }

    fun historyVisibleFromMillisForRoom(userId: String?, roomId: String): Long {
        val cleanUid = userId?.trim().orEmpty()
        val cleanRoomId = roomId.trim()
        if (cleanUid.isEmpty() || cleanRoomId.isEmpty() || activeUserId != cleanUid) return 0L
        return chatHistoryVisibleFromMillisByRoom[cleanRoomId] ?: 0L
    }

    fun hasHistoryFullResetForRoom(userId: String?, roomId: String): Boolean {
        val cleanUid = userId?.trim().orEmpty()
        val cleanRoomId = roomId.trim()
        if (cleanUid.isEmpty() || cleanRoomId.isEmpty() || activeUserId != cleanUid) return false
        return chatHistoryFullResetByRoom[cleanRoomId] ?: false
    }

    fun updateRoomHistoryVisibility(
        userId: String,
        roomId: String,
        historyVisibleFromMillis: Long,
        hasHistoryFullReset: Boolean,
        context: Context? = null,
    ) {
        val cleanUid = userId.trim()
        val cleanRoomId = roomId.trim()
        if (activeUserId != cleanUid || cleanRoomId.isEmpty()) return

        val safeCutoff = historyVisibleFromMillis.coerceAtLeast(0L)
        val previousCutoff = chatHistoryVisibleFromMillisByRoom[cleanRoomId] ?: 0L
        val previousFullReset = chatHistoryFullResetByRoom[cleanRoomId] ?: false
        if (safeCutoff == previousCutoff && hasHistoryFullReset == previousFullReset) return

        chatHistoryVisibleFromMillisByRoom = if (safeCutoff > 0L) {
            chatHistoryVisibleFromMillisByRoom + (cleanRoomId to safeCutoff)
        } else {
            chatHistoryVisibleFromMillisByRoom - cleanRoomId
        }
        chatHistoryFullResetByRoom = if (hasHistoryFullReset) {
            chatHistoryFullResetByRoom + (cleanRoomId to true)
        } else {
            chatHistoryFullResetByRoom - cleanRoomId
        }

        recomputeChatBadgesLocked(cleanUid)
        if (context != null && (unreadChatCountsByRoom[cleanRoomId] ?: 0) == 0) {
            RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
        }
    }

    fun updateRoomDeletedAt(
        userId: String,
        roomId: String,
        deletedAtMillis: Long,
        context: Context? = null,
    ) {
        val cleanUid = userId.trim()
        val cleanRoomId = roomId.trim()
        if (activeUserId != cleanUid || cleanRoomId.isEmpty()) return

        val safeDeletedAt = deletedAtMillis.coerceAtLeast(0L)
        val previous = chatDeletedAtMillisByRoom[cleanRoomId] ?: 0L
        if (safeDeletedAt == previous) return

        chatDeletedAtMillisByRoom = if (safeDeletedAt > 0L) {
            chatDeletedAtMillisByRoom + (cleanRoomId to safeDeletedAt)
        } else {
            chatDeletedAtMillisByRoom - cleanRoomId
        }

        recomputeChatBadgesLocked(cleanUid)
        if (context != null && (unreadChatCountsByRoom[cleanRoomId] ?: 0) == 0) {
            RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
        }
    }

    fun markNotificationsSeen(
        userId: String?,
        latestTimestampMillis: Long = System.currentTimeMillis(),
        context: Context? = null,
    ) {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return
        val cachedLatest = cachedNotifications.maxOfOrNull { it.createdAtMillis } ?: 0L
        advanceNotificationSeenLocked(cleanUid, maxOf(latestTimestampMillis, cachedLatest), context)
        if (context != null) {
            RealtimeSystemNotifier.cancelAllSocialNotifications(context)
        }
    }

    fun updateRoomMessages(
        userId: String,
        roomId: String,
        messages: List<BadgeChatMessageMeta>,
        context: Context? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        val cleanUid = userId.trim()
        val cleanRoomId = roomId.trim()
        if (activeUserId != cleanUid || cleanRoomId.isEmpty()) return

        roomMessagesByRoom = roomMessagesByRoom + (cleanRoomId to messages)

        if (activeOpenChatRoomId == cleanRoomId) {
            val latestMillis = messages.maxOfOrNull { it.createdAtMillis } ?: 0L
            advanceChatRoomReadLocked(cleanUid, cleanRoomId, maxOf(nowMillis, latestMillis), context)
            if (context != null) {
                RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
            }
        } else {
            recomputeChatBadgesLocked(cleanUid)
        }
    }

    fun removeRoom(userId: String, roomId: String) {
        val cleanUid = userId.trim()
        val cleanRoomId = roomId.trim()
        if (activeUserId != cleanUid || cleanRoomId.isEmpty()) return
        val hadTrackedState = cleanRoomId in roomMessagesByRoom ||
            cleanRoomId in chatDeletedAtMillisByRoom ||
            cleanRoomId in chatHistoryVisibleFromMillisByRoom ||
            cleanRoomId in chatHistoryFullResetByRoom ||
            cleanRoomId in unreadChatCountsByRoom
        if (!hadTrackedState) return
        roomMessagesByRoom = roomMessagesByRoom - cleanRoomId
        chatDeletedAtMillisByRoom = chatDeletedAtMillisByRoom - cleanRoomId
        chatHistoryVisibleFromMillisByRoom = chatHistoryVisibleFromMillisByRoom - cleanRoomId
        chatHistoryFullResetByRoom = chatHistoryFullResetByRoom - cleanRoomId
        recomputeChatBadgesLocked(cleanUid)
    }

    /**
     * Membersihkan badge unread & notifikasi sistem untuk [roomId] segera setelah pengguna
     * menghapus riwayat DM untuk diri sendiri, keluar dari komunitas, di-kick, atau menghapus komunitas.
     */
    fun clearChatRoomAfterDeleteOrLeave(
        userId: String?,
        roomId: String,
        clearedAtMillis: Long = System.currentTimeMillis(),
        context: Context? = null,
    ) {
        val cleanUid = userId?.trim().orEmpty()
        val cleanRoomId = roomId.trim()
        if (cleanUid.isEmpty() || cleanRoomId.isEmpty() || activeUserId != cleanUid) return

        val safeClearedAt = clearedAtMillis.coerceAtLeast(0L)
        val previousRead = chatReadMillisByRoom[cleanRoomId] ?: 0L
        val targetReadMillis = maxOf(previousRead, safeClearedAt)
        if (targetReadMillis > previousRead) {
            chatReadMillisByRoom = chatReadMillisByRoom + (cleanRoomId to targetReadMillis)
            if (context != null) {
                RealtimeBadgePrefs.saveChatReadMap(context, cleanUid, chatReadMillisByRoom)
            }
        }

        val previousDeleted = chatDeletedAtMillisByRoom[cleanRoomId] ?: 0L
        if (safeClearedAt > previousDeleted) {
            chatDeletedAtMillisByRoom = chatDeletedAtMillisByRoom + (cleanRoomId to safeClearedAt)
        }

        chatHistoryVisibleFromMillisByRoom = chatHistoryVisibleFromMillisByRoom - cleanRoomId
        chatHistoryFullResetByRoom = chatHistoryFullResetByRoom - cleanRoomId
        roomMessagesByRoom = roomMessagesByRoom - cleanRoomId
        if (activeOpenChatRoomId == cleanRoomId) {
            activeOpenChatRoomId = null
        }
        unreadChatCountsByRoom = unreadChatCountsByRoom - cleanRoomId
        recomputeChatBadgesLocked(cleanUid)

        if (context != null) {
            RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
        }
    }

    fun setActiveOpenChatRoom(
        userId: String?,
        roomId: String?,
        context: Context? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        val cleanRoomId = roomId?.trim()?.takeIf { it.isNotEmpty() }
        activeOpenChatRoomId = cleanRoomId
        val cleanUid = userId?.trim().orEmpty()
        if (cleanRoomId != null && cleanUid.isNotEmpty() && activeUserId == cleanUid) {
            val cachedLatest = roomMessagesByRoom[cleanRoomId]?.maxOfOrNull { it.createdAtMillis } ?: 0L
            advanceChatRoomReadLocked(cleanUid, cleanRoomId, maxOf(nowMillis, cachedLatest), context)
            if (context != null) {
                RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
            }
        }
    }

    fun clearActiveOpenChatRoom(roomId: String?) {
        if (roomId == null || activeOpenChatRoomId == roomId.trim()) {
            activeOpenChatRoomId = null
        }
    }

    fun markChatRoomRead(
        userId: String?,
        roomId: String,
        latestMessageMillis: Long = System.currentTimeMillis(),
        context: Context? = null,
    ) {
        val cleanUid = userId?.trim().orEmpty()
        val cleanRoomId = roomId.trim()
        if (cleanUid.isEmpty() || cleanRoomId.isEmpty() || activeUserId != cleanUid) return
        val cachedLatest = roomMessagesByRoom[cleanRoomId]?.maxOfOrNull { it.createdAtMillis } ?: 0L
        advanceChatRoomReadLocked(cleanUid, cleanRoomId, maxOf(latestMessageMillis, cachedLatest), context)
        if (context != null) {
            RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
        }
    }

    /**
     * Menandai seluruh ruang chat yang tergabung (parameter [roomIds], room dengan badge unread,
     * serta room yang terlacak pada store) sebagai sudah dibaca secara lokal (0 write Firestore).
     */
    fun markAllChatRoomsRead(
        userId: String?,
        roomIds: Collection<String> = emptyList(),
        nowMillis: Long = System.currentTimeMillis(),
        context: Context? = null,
    ) {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return

        val targetRoomIds = linkedSetOf<String>()
        roomIds.forEach { rawId ->
            val cleanId = rawId.trim()
            if (cleanId.isNotEmpty()) targetRoomIds += cleanId
        }
        unreadChatCountsByRoom.keys.forEach { rawId ->
            val cleanId = rawId.trim()
            if (cleanId.isNotEmpty()) targetRoomIds += cleanId
        }
        roomMessagesByRoom.keys.forEach { rawId ->
            val cleanId = rawId.trim()
            if (cleanId.isNotEmpty()) targetRoomIds += cleanId
        }
        chatReadMillisByRoom.keys.forEach { rawId ->
            val cleanId = rawId.trim()
            if (cleanId.isNotEmpty()) targetRoomIds += cleanId
        }

        val safeNowMillis = nowMillis.coerceAtLeast(0L)
        if (targetRoomIds.isNotEmpty()) {
            val updatedMap = chatReadMillisByRoom.toMutableMap()
            var changed = false
            targetRoomIds.forEach { cleanRoomId ->
                val previous = updatedMap[cleanRoomId] ?: 0L
                val cachedLatest = roomMessagesByRoom[cleanRoomId]
                    ?.maxOfOrNull { it.createdAtMillis }
                    ?.coerceAtLeast(0L)
                    ?: 0L
                val targetMillis = maxOf(previous, safeNowMillis, cachedLatest)
                if (targetMillis > previous) {
                    updatedMap[cleanRoomId] = targetMillis
                    changed = true
                }
            }
            if (changed) {
                chatReadMillisByRoom = updatedMap
                if (context != null) {
                    RealtimeBadgePrefs.saveChatReadMap(context, cleanUid, chatReadMillisByRoom)
                }
            }
            if (context != null) {
                targetRoomIds.forEach { cleanRoomId ->
                    RealtimeSystemNotifier.cancelChatNotification(context, cleanRoomId)
                }
            }
        }

        unreadChatCountsByRoom = emptyMap()
        unreadChatCount = 0
        recomputeChatBadgesLocked(cleanUid)
    }

    fun unreadCountForRoom(userId: String?, roomId: String): Int {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return 0
        return unreadChatCountsByRoom[roomId] ?: 0
    }

    fun unreadChatTotalFor(userId: String?): Int {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return 0
        return unreadChatCount
    }

    fun unreadNotificationTotalFor(userId: String?): Int {
        val cleanUid = userId?.trim().orEmpty()
        if (cleanUid.isEmpty() || activeUserId != cleanUid) return 0
        return unreadNotificationCount
    }

    fun reset() {
        activeUserId = null
        unreadNotificationCount = 0
        unreadChatCount = 0
        unreadChatCountsByRoom = emptyMap()
        lastSeenNotificationMillis = 0L
        chatReadMillisByRoom = emptyMap()
        chatDeletedAtMillisByRoom = emptyMap()
        chatHistoryVisibleFromMillisByRoom = emptyMap()
        chatHistoryFullResetByRoom = emptyMap()
        roomMessagesByRoom = emptyMap()
        cachedNotifications = emptyList()
        activeOpenChatRoomId = null
        isNotificationScreenOpen = false
    }

    private fun advanceNotificationSeenLocked(
        cleanUid: String,
        targetMillis: Long,
        context: Context?,
    ) {
        val updated = maxOf(lastSeenNotificationMillis, targetMillis.coerceAtLeast(0L))
        lastSeenNotificationMillis = updated
        if (context != null) {
            RealtimeBadgePrefs.saveLastSeenNotificationMillis(context, cleanUid, updated)
        }
        recomputeNotificationBadgeLocked(cleanUid)
    }

    private fun advanceChatRoomReadLocked(
        cleanUid: String,
        cleanRoomId: String,
        targetMillis: Long,
        context: Context?,
    ) {
        val previous = chatReadMillisByRoom[cleanRoomId] ?: 0L
        val updated = maxOf(previous, targetMillis.coerceAtLeast(0L))
        if (updated > previous) {
            chatReadMillisByRoom = chatReadMillisByRoom + (cleanRoomId to updated)
            if (context != null) {
                RealtimeBadgePrefs.saveChatReadMap(context, cleanUid, chatReadMillisByRoom)
            }
        }
        recomputeChatBadgesLocked(cleanUid)
    }

    private fun recomputeNotificationBadgeLocked(cleanUid: String) {
        unreadNotificationCount = countUnreadNotifications(
            notifications = cachedNotifications,
            currentUserId = cleanUid,
            lastSeenMillis = lastSeenNotificationMillis,
        )
    }

    private fun recomputeChatBadgesLocked(cleanUid: String) {
        val perRoom = linkedMapOf<String, Int>()
        var total = 0
        roomMessagesByRoom.forEach { (roomId, messages) ->
            val unread = countUnreadChatMessages(
                messages = messages,
                currentUserId = cleanUid,
                persistedLastReadMillis = chatReadMillisByRoom[roomId] ?: 0L,
                deletedAtMillis = chatDeletedAtMillisByRoom[roomId] ?: 0L,
                historyVisibleFromMillis = chatHistoryVisibleFromMillisByRoom[roomId] ?: 0L,
                hasHistoryFullReset = chatHistoryFullResetByRoom[roomId] ?: false,
            )
            if (unread > 0) {
                perRoom[roomId] = unread
                total += unread
            }
        }
        unreadChatCountsByRoom = perRoom
        unreadChatCount = total
    }
}

/**
 * Memasang listener Firestore realtime untuk badge Notifikasi (`users/{uid}/notifications`)
 * dan badge Chat (`chats` + subkoleksi `messages` pada room tempat akun berpartisipasi).
 */
fun observeRealtimeBadges(
    context: Context,
    userId: String,
    userDisplayName: String,
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    refreshRegistry: RefreshRegistry? = null,
): ListenerRegistration {
    val cleanUid = userId.trim()
    if (cleanUid.isEmpty()) {
        RealtimeBadgeStore.reset()
        return ListenerRegistration { }
    }

    val appContext = context.applicationContext
    AppLanguageHolder.ensureInitialized(appContext)
    RealtimeSystemNotifier.ensureChannels(appContext)
    RealtimeBadgeStore.bindUser(
        userId = cleanUid,
        persistedNotifSeenMillis = RealtimeBadgePrefs.loadLastSeenNotificationMillis(appContext, cleanUid),
        persistedChatReadMap = RealtimeBadgePrefs.loadChatReadMap(appContext, cleanUid),
    )

    val registrations = mutableListOf<ListenerRegistration>()
    val roomMessageListeners = linkedMapOf<String, ListenerRegistration>()
    val roomCutoffSignatures = linkedMapOf<String, String>()
    val roomMetaById = linkedMapOf<String, ObservedChatRoomMeta>()
    val notifiedSocialIds = mutableSetOf<String>()
    val notifiedMessageIds = mutableSetOf<String>()
    val initializedRoomIds = mutableSetOf<String>()
    var isInitialNotifSnapshot = true
    var isInitialChatsSnapshot = true
    var disposed = false

    // 1. Listener realtime untuk notifikasi akun (users/{uid}/notifications)
    try {
        val notifReg = firestore.collection("users")
            .document(cleanUid)
            .collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(MAX_OBSERVED_NOTIFICATIONS)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (disposed || error != null) return@addRefreshableSnapshotListener
                val parsed = snapshot?.documents.orEmpty().map { doc ->
                    val createdAtMillis = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )?.toDate()?.time ?: 0L
                    BadgeNotificationMeta(
                        id = doc.id,
                        actorId = doc.getString("actorId").orEmpty(),
                        createdAtMillis = createdAtMillis,
                        actorName = doc.getString("actorName").orEmpty(),
                        postId = doc.getString("postId").orEmpty(),
                        type = NotificationType.fromCode(doc.getString("type")),
                    )
                }

                if (isInitialNotifSnapshot) {
                    parsed.forEach { notifiedSocialIds += it.id }
                    isInitialNotifSnapshot = false
                } else if (!RealtimeBadgeStore.isNotificationScreenCurrentlyOpen()) {
                    val lastSeen = RealtimeBadgeStore.lastSeenNotificationMillis
                    parsed
                        .filter { notif ->
                            notif.id !in notifiedSocialIds &&
                                notif.actorId.trim() != cleanUid &&
                                notif.createdAtMillis > lastSeen
                        }
                        .sortedBy { it.createdAtMillis }
                        .forEach { freshNotif ->
                            notifiedSocialIds += freshNotif.id
                            RealtimeSystemNotifier.showSocialNotification(
                                context = appContext,
                                notificationDocId = freshNotif.id,
                                actorName = freshNotif.actorName,
                                type = freshNotif.type,
                                postId = freshNotif.postId,
                            )
                        }
                } else {
                    parsed.forEach { notifiedSocialIds += it.id }
                }

                RealtimeBadgeStore.updateNotifications(
                    userId = cleanUid,
                    notifications = parsed,
                    context = appContext,
                )
            }
        registrations += notifReg
    } catch (e: Exception) {
        Log.e(TAG_REALTIME_BADGE, "Gagal memasang listener badge notifikasi: ${e.message}", e)
    }

    // 2. Listener realtime untuk ruang chat yang diikuti akun
    try {
        val chatsReg = firestore.collection(CHAT_COLLECTION)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(50)
            .addRefreshableSnapshotListener(refreshRegistry) { snapshot, error ->
                if (disposed || error != null) return@addRefreshableSnapshotListener

                val wasInitialChatsSnapshot = isInitialChatsSnapshot
                isInitialChatsSnapshot = false

                val activeRoomIds = linkedSetOf<String>()
                val activeRoomCutoffs = linkedMapOf<String, RoomHistoryCutoffState>()
                snapshot?.documents.orEmpty().forEach { doc ->
                    if (activeRoomIds.size >= MAX_OBSERVED_CHAT_ROOMS) return@forEach
                    val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
                    val rawName = (data["name"] as? String).orEmpty()
                    val isGroup = (data["isGroup"] as? Boolean) ?: false
                    val memberIds = sanitizeChatParticipantIds(
                        (data["participantIds"] as? List<*>)
                            .orEmpty()
                            .filterIsInstance<String>(),
                    )
                    val memberNames = (data["participantNames"] as? List<*>)
                        .orEmpty()
                        .filterIsInstance<String>()
                    val isParticipant = isUserEligibleChatParticipant(
                        roomId = doc.id,
                        isGroup = isGroup,
                        currentUserId = cleanUid,
                        userDisplayName = userDisplayName,
                        participantIds = memberIds,
                        participantNames = memberNames,
                    )
                    if (isParticipant) {
                        activeRoomIds += doc.id
                        roomMetaById[doc.id] = ObservedChatRoomMeta(
                            roomId = doc.id,
                            rawName = rawName,
                            participantNames = memberNames,
                            isGroup = isGroup,
                        )
                        val cutoffState = if (isGroup) {
                            extractRoomHistoryCutoffState(doc, data, cleanUid)
                        } else {
                            RoomHistoryCutoffState()
                        }
                        activeRoomCutoffs[doc.id] = cutoffState

                        val deletedAtMillis = extractDeletedAtMillisFromChatData(data, cleanUid)
                        RealtimeBadgeStore.updateRoomDeletedAt(
                            userId = cleanUid,
                            roomId = doc.id,
                            deletedAtMillis = deletedAtMillis,
                            context = appContext,
                        )
                        RealtimeBadgeStore.updateRoomHistoryVisibility(
                            userId = cleanUid,
                            roomId = doc.id,
                            historyVisibleFromMillis = if (cutoffState.hasActiveServerCutoff) {
                                cutoffState.estimatedMillis
                            } else {
                                0L
                            },
                            hasHistoryFullReset = cutoffState.hasHistoryFullReset,
                            context = appContext,
                        )
                    }
                }

                // Lepas listener untuk room yang sudah tidak masuk daftar aktif
                val trackedRoomIds = linkedSetOf<String>().apply {
                    addAll(roomMessageListeners.keys)
                    addAll(roomCutoffSignatures.keys)
                    addAll(roomMetaById.keys)
                }
                val removedIds = trackedRoomIds.filter { it !in activeRoomIds }
                removedIds.forEach { removedId ->
                    runCatching { roomMessageListeners.remove(removedId)?.remove() }
                    roomCutoffSignatures.remove(removedId)
                    roomMetaById.remove(removedId)
                    initializedRoomIds.remove(removedId)
                    RealtimeBadgeStore.removeRoom(cleanUid, removedId)
                    RealtimeSystemNotifier.cancelChatNotification(appContext, removedId)
                }

                // Pasang (atau re-attach saat cutoff berubah) listener pesan untuk room aktif
                activeRoomIds.forEach { roomId ->
                    val meta = roomMetaById[roomId]
                    val cutoffState = activeRoomCutoffs[roomId] ?: RoomHistoryCutoffState()

                    // Tahan pemasangan listener saat cutoff non-zero masih pending server commit
                    // agar query tidak dikirim tanpa filter dan terkena PERMISSION_DENIED.
                    if (meta?.isGroup == true && cutoffState.isPendingServerCommit) {
                        runCatching { roomMessageListeners.remove(roomId)?.remove() }
                        roomCutoffSignatures[roomId] = cutoffState.signature
                        return@forEach
                    }

                    val nextSignature = cutoffState.signature
                    val existingSignature = roomCutoffSignatures[roomId]
                    if (roomId in roomMessageListeners && existingSignature == nextSignature) {
                        return@forEach
                    }

                    val hadExistingListener = roomMessageListeners.remove(roomId)?.also { oldReg ->
                        runCatching { oldReg.remove() }
                    } != null
                    roomCutoffSignatures[roomId] = nextSignature
                    if (hadExistingListener) {
                        initializedRoomIds.remove(roomId)
                    }

                    val isNewRoomAfterAppStart = !wasInitialChatsSnapshot && !hadExistingListener
                    try {
                        val messagesCollection = firestore.collection(CHAT_COLLECTION)
                            .document(roomId)
                            .collection(CHAT_MESSAGES_SUBCOLLECTION)
                        val messageQuery: Query = if (meta?.isGroup == true && cutoffState.hasActiveServerCutoff) {
                            messagesCollection
                                .whereGreaterThanOrEqualTo(
                                    "createdAt",
                                    Timestamp(cutoffState.serverSeconds, cutoffState.serverNanoseconds),
                                )
                                .orderBy("createdAt", Query.Direction.ASCENDING)
                                .limitToLast(MAX_OBSERVED_MESSAGES_PER_ROOM)
                        } else {
                            messagesCollection
                                .orderBy("createdAt", Query.Direction.DESCENDING)
                                .limit(MAX_OBSERVED_MESSAGES_PER_ROOM)
                        }

                        val msgReg = messageQuery
                            .addRefreshableSnapshotListener(refreshRegistry) { msgSnap, msgErr ->
                                if (disposed || msgErr != null) return@addRefreshableSnapshotListener
                                val parsedMsgs = msgSnap?.documents.orEmpty().map { msgDoc ->
                                    val tsMillis = msgDoc.getTimestamp(
                                        "createdAt",
                                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                                    )?.toDate()?.time ?: 0L
                                    val venueTitle = parseVenueInvitePayload(msgDoc.get("venueInvite"))?.title
                                    BadgeChatMessageMeta(
                                        id = msgDoc.id,
                                        senderId = msgDoc.getString("senderId").orEmpty(),
                                        createdAtMillis = tsMillis,
                                        senderName = msgDoc.getString("senderName").orEmpty(),
                                        text = msgDoc.getString("text").orEmpty(),
                                        venueInviteTitle = venueTitle,
                                    )
                                }

                                val isFirstRoomSnapshot = initializedRoomIds.add(roomId)
                                val shouldSuppressInitialBaseline = isFirstRoomSnapshot && !isNewRoomAfterAppStart
                                val isRoomCurrentlyOpen = RealtimeBadgeStore.currentOpenChatRoomId() == roomId

                                if (shouldSuppressInitialBaseline || isRoomCurrentlyOpen) {
                                    parsedMsgs.forEach { notifiedMessageIds += it.id }
                                } else {
                                    val lastRead = RealtimeBadgeStore.lastReadMillisForRoom(cleanUid, roomId)
                                    val deletedAt = RealtimeBadgeStore.deletedAtMillisForRoom(cleanUid, roomId)
                                    val historyCutoffMillis = RealtimeBadgeStore.historyVisibleFromMillisForRoom(cleanUid, roomId)
                                    val hasFullReset = RealtimeBadgeStore.hasHistoryFullResetForRoom(cleanUid, roomId)
                                    val latestMyMsgMillis = parsedMsgs
                                        .asSequence()
                                        .filter { it.senderId.trim() == cleanUid }
                                        .maxOfOrNull { it.createdAtMillis }
                                        ?: 0L
                                    val effectiveLastRead = if (hasFullReset) {
                                        maxOf(lastRead, latestMyMsgMillis)
                                    } else {
                                        maxOf(lastRead, latestMyMsgMillis, deletedAt)
                                    }
                                    val freshIncoming = parsedMsgs
                                        .filter { msg ->
                                            val sender = msg.senderId.trim()
                                            msg.id !in notifiedMessageIds &&
                                                sender.isNotEmpty() &&
                                                sender != cleanUid &&
                                                (historyCutoffMillis <= 0L || msg.createdAtMillis >= historyCutoffMillis) &&
                                                msg.createdAtMillis > effectiveLastRead
                                        }
                                        .maxByOrNull { it.createdAtMillis }

                                    parsedMsgs.forEach { notifiedMessageIds += it.id }
                                    if (freshIncoming != null) {
                                        val currentMeta = roomMetaById[roomId]
                                        val activeNotifStrings = AppStringsProvider.get(appContext).notification
                                        val resolvedRoomName = if (currentMeta != null) {
                                            resolveChatRoomDisplayName(
                                                fallbackName = currentMeta.rawName.ifBlank {
                                                    if (currentMeta.isGroup) {
                                                        activeNotifStrings.fallbackGroupName
                                                    } else {
                                                        activeNotifStrings.fallbackFriendName
                                                    }
                                                },
                                                isGroup = currentMeta.isGroup,
                                                participantNames = currentMeta.participantNames,
                                                currentUserName = userDisplayName,
                                            )
                                        } else {
                                            freshIncoming.senderName
                                        }
                                        RealtimeSystemNotifier.showChatNotification(
                                            context = appContext,
                                            roomId = roomId,
                                            roomName = resolvedRoomName,
                                            isGroup = currentMeta?.isGroup ?: false,
                                            senderName = freshIncoming.senderName,
                                            messageText = freshIncoming.text,
                                            venueInviteTitle = freshIncoming.venueInviteTitle,
                                        )
                                    }
                                }

                                RealtimeBadgeStore.updateRoomMessages(
                                    userId = cleanUid,
                                    roomId = roomId,
                                    messages = parsedMsgs,
                                    context = appContext,
                                )
                            }
                        roomMessageListeners[roomId] = msgReg
                    } catch (e: Exception) {
                        Log.e(
                            TAG_REALTIME_BADGE,
                            "Gagal memasang listener pesan room=$roomId: ${e.message}",
                            e,
                        )
                    }
                }
            }
        registrations += chatsReg
    } catch (e: Exception) {
        Log.e(TAG_REALTIME_BADGE, "Gagal memasang listener badge chat: ${e.message}", e)
    }

    return ListenerRegistration {
        disposed = true
        registrations.forEach { reg -> runCatching { reg.remove() } }
        roomMessageListeners.values.forEach { reg -> runCatching { reg.remove() } }
        roomMessageListeners.clear()
        roomCutoffSignatures.clear()
        roomMetaById.clear()
    }
}

private fun extractRoomHistoryCutoffState(
    doc: DocumentSnapshot,
    estimatedData: Map<String, Any>,
    uid: String,
): RoomHistoryCutoffState {
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) return RoomHistoryCutoffState()

    val rawNoneMap = doc.getData(DocumentSnapshot.ServerTimestampBehavior.NONE)
        ?.get("historyVisibleFromByUser") as? Map<*, *>
    val rawEstimateMap = estimatedData["historyVisibleFromByUser"] as? Map<*, *>

    val hasEntry = (rawNoneMap != null && rawNoneMap.containsKey(cleanUid)) ||
        (rawEstimateMap != null && rawEstimateMap.containsKey(cleanUid))
    if (!hasEntry) return RoomHistoryCutoffState()

    val serverValue = rawNoneMap?.get(cleanUid)
    if (serverValue is Timestamp) {
        if (serverValue.seconds == HISTORY_FULL_RESET_SENTINEL_SECONDS && serverValue.nanoseconds == 0) {
            return RoomHistoryCutoffState(
                serverSeconds = 0L,
                serverNanoseconds = 0,
                estimatedMillis = 0L,
                hasHistoryFullReset = true,
                isPendingServerCommit = false,
            )
        }
        if (hasActiveHistoryCutoff(serverValue.seconds, serverValue.nanoseconds)) {
            return RoomHistoryCutoffState(
                serverSeconds = serverValue.seconds,
                serverNanoseconds = serverValue.nanoseconds,
                estimatedMillis = serverValue.toDate().time.coerceAtLeast(1L),
                hasHistoryFullReset = false,
                isPendingServerCommit = false,
            )
        }
        return RoomHistoryCutoffState()
    }

    val estimatedValue = rawEstimateMap?.get(cleanUid)
    if (
        estimatedValue is Timestamp &&
        estimatedValue.seconds == HISTORY_FULL_RESET_SENTINEL_SECONDS &&
        estimatedValue.nanoseconds == 0
    ) {
        return RoomHistoryCutoffState(
            serverSeconds = 0L,
            serverNanoseconds = 0,
            estimatedMillis = 0L,
            hasHistoryFullReset = true,
            isPendingServerCommit = false,
        )
    }

    val estimatedMillis = when (estimatedValue) {
        is Timestamp -> estimatedValue.toDate().time.coerceAtLeast(0L)
        is Date -> estimatedValue.time.coerceAtLeast(0L)
        is Number -> estimatedValue.toLong().coerceAtLeast(0L)
        else -> 0L
    }
    return RoomHistoryCutoffState(
        serverSeconds = 0L,
        serverNanoseconds = 0,
        estimatedMillis = estimatedMillis,
        hasHistoryFullReset = false,
        isPendingServerCommit = estimatedMillis > 0L || (rawNoneMap != null && rawNoneMap.containsKey(cleanUid)),
    )
}

private fun extractDeletedAtMillisFromChatData(data: Map<String, Any>, uid: String): Long {
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) return 0L
    val deletedMap = data["deletedAtByUser"] as? Map<*, *> ?: return 0L
    return when (val raw = deletedMap[cleanUid]) {
        is Timestamp -> raw.toDate().time.coerceAtLeast(0L)
        is Date -> raw.time.coerceAtLeast(0L)
        is Number -> raw.toLong().coerceAtLeast(0L)
        else -> 0L
    }
}
