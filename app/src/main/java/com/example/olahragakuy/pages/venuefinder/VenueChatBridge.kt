package com.example.olahragakuy.pages.venuefinder

import android.util.Log
import com.example.olahragakuy.pages.posts.CHAT_COLLECTION
import com.example.olahragakuy.pages.posts.CHAT_MESSAGES_SUBCOLLECTION
import com.example.olahragakuy.pages.posts.ChatMessageUiModel
import com.example.olahragakuy.pages.posts.ChatRoomUiModel
import com.example.olahragakuy.pages.posts.LocalChatMessages
import com.example.olahragakuy.pages.posts.LocalChatRooms
import com.example.olahragakuy.pages.posts.VenueInviteUiModel
import com.example.olahragakuy.pages.posts.buildChatMessageFirestorePayload
import com.example.olahragakuy.pages.posts.buildChatRoomFirestorePayload
import com.example.olahragakuy.pages.posts.buildVenueInvitePayload
import com.example.olahragakuy.pages.posts.canonicalChatRoomId
import com.example.olahragakuy.pages.posts.ensureDirectChatRoom
import com.example.olahragakuy.pages.posts.isLocalChatRoomEligibleForUser
import com.example.olahragakuy.pages.posts.isValidChatUserUid
import com.example.olahragakuy.pages.posts.parseVenueInvitePayload
import com.example.olahragakuy.pages.posts.sanitizeChatParticipantIds
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.VenueStrings
import com.example.olahragakuy.ui.i18n.venue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date

private const val TAG_VENUE_CHAT_BRIDGE = "VenueChatBridge"

/**
 * Representasi target obrolan hasil pengiriman ajakan venue dari fitur "Ajak Teman".
 *
 * Objek ini dapat diteruskan ke layer navigasi untuk membuka langsung ruang obrolan personal (DM)
 * maupun grup komunitas yang relevan tanpa mengubah struktur data `ChatScreen.kt`.
 */
data class VenueChatTarget(
    val roomId: String,
    val room: ChatRoomUiModel,
    val recipientId: String,
    val recipientName: String,
    val isGroup: Boolean,
    val messageId: String,
    val venue: VenueUiModel,
)

/**
 * Jembatan antara fitur Venue Finder ("Ajak Teman") dan alur obrolan proyek
 * (`LocalChatRooms`, `LocalChatMessages`, serta koleksi kanonis Firestore
 * [CHAT_COLLECTION]/[CHAT_MESSAGES_SUBCOLLECTION] yang bersumber tunggal di `ChatScreen.kt`).
 */
object VenueChatBridge {

    @Volatile
    private var pendingTarget: VenueChatTarget? = null

    /** Menyimpan target chat terbaru yang dipicu dari Venue Finder agar bisa dibaca alur navigasi. */
    fun setPendingTarget(target: VenueChatTarget?) {
        pendingTarget = target
    }

    /** Melihat target chat tertunda tanpa menghapusnya. */
    fun peekPendingTarget(): VenueChatTarget? = pendingTarget

    /** Mengambil sekaligus mengosongkan target chat tertunda. */
    fun consumePendingTarget(): VenueChatTarget? {
        val current = pendingTarget
        pendingTarget = null
        return current
    }

    /**
     * Mengirim pesan ajakan venue ke target kontak (DM) atau grup komunitas:
     * 1. Memastikan keanggotaan & isolasi cache lokal untuk [currentUserId].
     * 2. Menyiapkan/memperbarui [ChatRoomUiModel] di [LocalChatRooms] dengan `roomId` kanonis.
     * 3. Menambahkan [ChatMessageUiModel] dengan [VenueInviteUiModel] ke [LocalChatMessages].
     * 4. Menyinkronkan dokumen ruang obrolan & pesan ke Firestore secara berurutan
     *    (dokumen induk terlebih dahulu, lalu subkoleksi `messages` pada `onSuccess`) dengan rollback bila gagal.
     */
    fun sendVenueInvite(
        venue: VenueUiModel,
        recipient: ShareRecipient,
        currentUserId: String,
        currentUserName: String,
        syncToFirestore: Boolean = true,
        nowMillis: Long = System.currentTimeMillis(),
        language: AppLanguage = AppLanguageHolder.currentLanguage,
    ): VenueChatTarget {
        val venueStrings = AppStringsProvider.get(language).venue
        val locale = language.toLocale()
        val activeAuthUid = resolveActiveFirebaseUid()
        val safeUserId: String = when {
            activeAuthUid != null && isValidChatUserUid(activeAuthUid) -> activeAuthUid
            isValidChatUserUid(currentUserId) -> currentUserId.trim()
            else -> currentUserId.trim().ifEmpty { "me" }
        }
        val safeUserName = currentUserName.trim().ifEmpty { venueStrings.defaultUserYouFormal }
        val safeRecipientName = recipient.name.trim().ifEmpty { venueStrings.defaultFriendName }
        val resolvedTargetUid = resolveDirectRecipientUid(recipient, safeUserId)

        val timeText = SimpleDateFormat("HH:mm", locale).format(Date(nowMillis))
        val dateLabel = SimpleDateFormat("d/M", locale).format(Date(nowMillis))

        val shortDesc = buildShortDescription(
            shortDescription = venue.shortDescription,
            description = venue.description,
        )
        val inviteUi = VenueInviteUiModel(
            title = venue.name,
            sport = venue.sportCategory,
            description = shortDesc,
        )
        val inviteText = buildVenueInviteFallbackText(venue, language = language)
        val messageId = "venue_invite_${nowMillis}_${venue.id.take(12)}"

        // Guard ketat keanggotaan Komunitas: jangan sisipkan pesan/room hantu atau menulis ke Firestore bila bukan anggota
        if (recipient.isGroup) {
            val canonicalGroupId = canonicalChatRoomId(
                isGroup = true,
                currentUserId = safeUserId,
                targetId = recipient.id,
                existingRoomId = recipient.roomId,
            )
            val recipientMembers = sanitizeChatParticipantIds(recipient.participantIds)
            val existingEligibleGroup = LocalChatRooms.firstOrNull { candidate ->
                candidate.isGroup &&
                    candidate.id == canonicalGroupId &&
                    isLocalChatRoomEligibleForUser(candidate, safeUserId)
            }
            val isAuthorizedGroupMember = isValidChatUserUid(safeUserId) && (
                (recipientMembers.isNotEmpty() && safeUserId in recipientMembers) ||
                    (recipientMembers.isEmpty() && existingEligibleGroup != null)
                )
            if (!isAuthorizedGroupMember) {
                try {
                    Log.w(
                        TAG_VENUE_CHAT_BRIDGE,
                        "Batal mengirim ajakan venue ke komunitas room=$canonicalGroupId: uid=$safeUserId bukan anggota sah.",
                    )
                } catch (_: Throwable) {
                    // Abaikan pada environment unit test JVM ketika android.util.Log tidak di-mock
                }
                val rejectedRoom = ChatRoomUiModel(
                    id = canonicalGroupId,
                    name = safeRecipientName,
                    isGroup = true,
                    statusOrMembers = "",
                    lastMessage = "",
                    dateLabel = "",
                    avatarColorHex = recipient.avatarColorHex,
                    participantIds = recipientMembers,
                    participantNames = recipient.participantNames,
                )
                return VenueChatTarget(
                    roomId = rejectedRoom.id,
                    room = rejectedRoom,
                    recipientId = rejectedRoom.id,
                    recipientName = safeRecipientName,
                    isGroup = true,
                    messageId = messageId,
                    venue = venue,
                )
            }
        }

        val canonicalRoomId = canonicalChatRoomId(
            isGroup = recipient.isGroup,
            currentUserId = safeUserId,
            targetId = resolvedTargetUid ?: recipient.id,
            existingRoomId = recipient.roomId,
        )
        val previousRoomSnapshot = LocalChatRooms.firstOrNull { candidate ->
            candidate.id == canonicalRoomId && isLocalChatRoomEligibleForUser(candidate, safeUserId)
        }

        val resolvedRoom = resolveOrCreateTargetRoom(
            recipient = recipient,
            resolvedTargetUid = resolvedTargetUid,
            recipientName = safeRecipientName,
            currentUserId = safeUserId,
            currentUserName = safeUserName,
            venueStrings = venueStrings,
        )

        val newMessage = ChatMessageUiModel(
            id = messageId,
            senderId = safeUserId,
            senderName = if (resolvedRoom.isGroup) venueStrings.defaultUserYouFormal else safeUserName,
            text = inviteText,
            timeText = timeText,
            isFromMe = true,
            venueInvite = inviteUi,
            createdAtMillis = nowMillis,
        )

        val existingMessages = LocalChatMessages[resolvedRoom.id].orEmpty()
        LocalChatMessages[resolvedRoom.id] = (existingMessages + newMessage).distinctBy { it.id }

        val previewText = if (resolvedRoom.isGroup) {
            venueStrings.formatInviteGroupPreview(safeUserName, venue.name)
        } else {
            venueStrings.inviteDirectPreview
        }

        val mergedParticipantIds = if (resolvedRoom.isGroup) {
            sanitizeChatParticipantIds(resolvedRoom.participantIds + recipient.participantIds)
        } else {
            sanitizeChatParticipantIds(
                resolvedRoom.participantIds +
                    recipient.participantIds +
                    listOfNotNull(safeUserId, resolvedTargetUid),
            )
        }

        val mergedParticipantNames = (
            resolvedRoom.participantNames +
                recipient.participantNames +
                listOf(safeUserName, safeRecipientName)
            )
            .map { it.trim() }
            .filter {
                it.isNotEmpty() &&
                    !it.equals("Anda", ignoreCase = true) &&
                    !it.equals("You", ignoreCase = true) &&
                    !it.equals(venueStrings.defaultUserYouFormal, ignoreCase = true)
            }
            .distinct()

        val updatedRoom = resolvedRoom.copy(
            lastMessage = previewText,
            dateLabel = dateLabel,
            participantIds = mergedParticipantIds,
            participantNames = mergedParticipantNames,
            updatedAtMillis = nowMillis,
        )

        val existingIndex = LocalChatRooms.indexOfFirst { candidate ->
            candidate.id == updatedRoom.id && isLocalChatRoomEligibleForUser(candidate, safeUserId)
        }
        if (existingIndex >= 0) {
            LocalChatRooms.removeAt(existingIndex)
        }
        LocalChatRooms.add(0, updatedRoom)

        val target = VenueChatTarget(
            roomId = updatedRoom.id,
            room = updatedRoom,
            recipientId = if (updatedRoom.isGroup) updatedRoom.id else (resolvedTargetUid ?: recipient.id),
            recipientName = safeRecipientName,
            isGroup = updatedRoom.isGroup,
            messageId = messageId,
            venue = venue,
        )
        pendingTarget = target

        if (syncToFirestore) {
            persistInviteToFirestore(
                room = updatedRoom,
                messageId = messageId,
                senderName = safeUserName,
                inviteText = inviteText,
                timeText = timeText,
                venue = venue,
                shortDescription = shortDesc,
                venueStrings = venueStrings,
                previousRoomSnapshot = previousRoomSnapshot,
            )
        }

        return target
    }

    private fun resolveActiveFirebaseUid(): String? = try {
        FirebaseAuth.getInstance().currentUser?.uid?.trim()?.takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
        null
    }

    private fun resolveDirectRecipientUid(
        recipient: ShareRecipient,
        currentUserId: String,
    ): String? {
        if (recipient.isGroup) return null
        val directId = recipient.id.trim()
        if (isValidChatUserUid(directId) && directId != currentUserId) {
            return directId
        }
        return sanitizeChatParticipantIds(recipient.participantIds)
            .firstOrNull { it != currentUserId }
    }

    private fun resolveOrCreateTargetRoom(
        recipient: ShareRecipient,
        resolvedTargetUid: String?,
        recipientName: String,
        currentUserId: String,
        currentUserName: String,
        venueStrings: VenueStrings,
    ): ChatRoomUiModel {
        val roomId = canonicalChatRoomId(
            isGroup = recipient.isGroup,
            currentUserId = currentUserId,
            targetId = resolvedTargetUid ?: recipient.id,
            existingRoomId = recipient.roomId,
        )

        // Hanya gunakan room di LocalChatRooms jika benar-benar dimiliki/diikuti oleh currentUserId
        val existing = LocalChatRooms.firstOrNull { candidate ->
            candidate.id == roomId && isLocalChatRoomEligibleForUser(candidate, currentUserId)
        }
        if (existing != null) return existing

        if (!recipient.isGroup && resolvedTargetUid != null) {
            return ensureDirectChatRoom(
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                targetUid = resolvedTargetUid,
                targetName = recipientName,
            )
        }

        val statusOrMembers = if (recipient.isGroup) {
            val others = recipient.participantNames.filterNot {
                it.equals(currentUserName, ignoreCase = true) ||
                    it.equals("Anda", ignoreCase = true) ||
                    it.equals("You", ignoreCase = true) ||
                    it.equals(venueStrings.defaultUserYouFormal, ignoreCase = true)
            }
            (listOf(venueStrings.defaultUserYouFormal) + others).distinct().joinToString(",")
        } else {
            venueStrings.chatStatusActive
        }

        val cleanParticipants = if (recipient.isGroup) {
            sanitizeChatParticipantIds(recipient.participantIds)
        } else {
            sanitizeChatParticipantIds(recipient.participantIds + currentUserId)
        }

        return ChatRoomUiModel(
            id = roomId,
            name = recipientName,
            isGroup = recipient.isGroup,
            statusOrMembers = statusOrMembers,
            lastMessage = "",
            dateLabel = "",
            avatarColorHex = recipient.avatarColorHex,
            participantIds = cleanParticipants,
            participantNames = recipient.participantNames,
        )
    }

    private fun persistInviteToFirestore(
        room: ChatRoomUiModel,
        messageId: String,
        senderName: String,
        inviteText: String,
        timeText: String,
        venue: VenueUiModel,
        shortDescription: String,
        venueStrings: VenueStrings,
        previousRoomSnapshot: ChatRoomUiModel? = null,
    ) {
        val rollbackOptimisticInvite: (Exception) -> Unit = { error ->
            val remainingMessages = LocalChatMessages[room.id]
                .orEmpty()
                .filterNot { it.id == messageId }
            if (remainingMessages.isEmpty()) {
                LocalChatMessages.remove(room.id)
            } else {
                LocalChatMessages[room.id] = remainingMessages
            }

            val isPermissionDenied =
                (error as? FirebaseFirestoreException)?.code ==
                    FirebaseFirestoreException.Code.PERMISSION_DENIED
            LocalChatRooms.removeAll { it.id == room.id }
            if (!isPermissionDenied || !room.isGroup) {
                previousRoomSnapshot?.let { LocalChatRooms.add(0, it) }
            }
            if (pendingTarget?.roomId == room.id) {
                setPendingTarget(null)
            }
        }

        val authUid = try {
            FirebaseAuth.getInstance().currentUser?.uid?.trim().orEmpty()
        } catch (error: Exception) {
            Log.e(TAG_VENUE_CHAT_BRIDGE, "Gagal membaca FirebaseAuth currentUser: ${error.message}", error)
            ""
        }
        if (!isValidChatUserUid(authUid)) {
            Log.e(
                TAG_VENUE_CHAT_BRIDGE,
                "Batal mengirim ajakan venue ke Firestore: user FirebaseAuth belum login atau UID tidak valid.",
            )
            rollbackOptimisticInvite(IllegalStateException(venueStrings.errorUserNotLoggedIn))
            return
        }
        if (room.isGroup && authUid !in sanitizeChatParticipantIds(room.participantIds)) {
            Log.e(
                TAG_VENUE_CHAT_BRIDGE,
                "Batal mengirim ajakan venue ke komunitas room=${room.id}: uid=$authUid bukan anggota.",
            )
            rollbackOptimisticInvite(IllegalStateException(venueStrings.errorNotCommunityMember))
            return
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val chatRef = db.collection(CHAT_COLLECTION).document(room.id)
            val messagePayload = buildVenueInviteFirestorePayload(
                senderId = authUid,
                senderName = senderName,
                fallbackText = inviteText,
                timeText = timeText,
                venue = venue,
                shortDescription = shortDescription,
            )

            // Tahap 1: Tulis/perbarui dokumen induk chats/{roomId} terlebih dahulu
            val parentWriteTask = if (room.isGroup) {
                val groupMessageUpdates = mapOf(
                    "lastMessage" to room.lastMessage.trim(),
                    "dateLabel" to room.dateLabel.trim(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                chatRef.update(groupMessageUpdates)
            } else {
                val roomPayload = buildChatRoomFirestorePayload(
                    name = room.name,
                    isGroup = false,
                    statusOrMembers = room.statusOrMembers,
                    lastMessage = room.lastMessage,
                    dateLabel = room.dateLabel,
                    participantIds = room.participantIds + authUid,
                    participantNames = room.participantNames + senderName,
                )
                chatRef.set(roomPayload, SetOptions.merge())
            }

            // Tahap 2: HANYA setelah dokumen induk berhasil ditulis, kirim pesan ke subkoleksi `messages`
            parentWriteTask
                .addOnSuccessListener {
                    chatRef.collection(CHAT_MESSAGES_SUBCOLLECTION)
                        .document(messageId)
                        .set(messagePayload)
                        .addOnFailureListener { error ->
                            Log.e(
                                TAG_VENUE_CHAT_BRIDGE,
                                "Gagal mengirim pesan ajakan venue room=${room.id} msg=$messageId: ${error.message}",
                                error,
                            )
                            rollbackOptimisticInvite(error)
                        }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        TAG_VENUE_CHAT_BRIDGE,
                        "Gagal memperbarui metadata ruang chat room=${room.id}: ${error.message}",
                        error,
                    )
                    rollbackOptimisticInvite(error)
                }
        } catch (error: Exception) {
            Log.e(
                TAG_VENUE_CHAT_BRIDGE,
                "Exception saat sinkronisasi ajakan venue room=${room.id}: ${error.message}",
                error,
            )
            rollbackOptimisticInvite(error)
        }
    }
}

/**
 * Membentuk teks ajakan olahraga yang ringkas dan ramah untuk field `text` pesan Firestore.
 */
fun buildVenueInviteFallbackText(
    venue: VenueUiModel,
    language: AppLanguage = AppLanguage.ID,
): String {
    val strings = AppStringsProvider.get(language)
    val category = localizedVenueCategoryLabel(venue.sportCategory, strings)
    val shareLink = buildVenueShareLink(venue)
    return strings.venue.formatInviteFallbackMessage(
        venueName = venue.name,
        sportCategory = category,
        shareLink = shareLink,
    )
}

/**
 * Menyusun payload dokumen Firestore `chats/{roomId}/messages/{messageId}` memakai builder
 * tunggal dari `ChatScreen.kt` beserta field map `venueInvite` sesuai `firestore.rules`.
 */
fun buildVenueInviteFirestorePayload(
    senderId: String,
    senderName: String,
    fallbackText: String,
    timeText: String,
    venue: VenueUiModel,
    shortDescription: String = buildShortDescription(venue.shortDescription, venue.description),
    createdAt: Any = FieldValue.serverTimestamp(),
): Map<String, Any> = buildChatMessageFirestorePayload(
    senderId = senderId,
    senderName = senderName,
    text = fallbackText,
    timeText = timeText,
    venueInvite = buildVenueInvitePayload(
        venueId = venue.id,
        title = venue.name,
        sport = venue.sportCategory,
        description = shortDescription,
        imageUrl = venue.imageUrl,
        latitude = venue.latitude,
        longitude = venue.longitude,
    ),
    createdAt = createdAt,
)

/**
 * Parser defensif untuk membaca field map `venueInvite` dari dokumen pesan Firestore menjadi
 * [VenueInviteUiModel] dengan mendelegasikan ke [parseVenueInvitePayload].
 */
fun parseVenueInviteMap(raw: Any?): VenueInviteUiModel? = parseVenueInvitePayload(raw)
