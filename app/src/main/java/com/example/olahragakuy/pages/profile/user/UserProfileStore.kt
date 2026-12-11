package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.pages.posts.formatCompactPostTime
import com.example.olahragakuy.pages.posts.formatCompactPostTimeFromRawLabel
import com.example.olahragakuy.pages.posts.parsePostImageUrlsFromRaw
import com.example.olahragakuy.pages.posts.taggedFriendNamesFrom
import com.example.olahragakuy.pages.posts.taggedFriendsFrom
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.AppLanguageHolder
import com.example.olahragakuy.ui.i18n.AppStringsProvider
import com.example.olahragakuy.ui.i18n.profile

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.security.SecureRandom
import java.text.DateFormat
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val MAX_AUTO_USERNAME_ATTEMPTS = 8
private const val POST_PROFILE_SYNC_BATCH_SIZE = 400
private val autoUsernameRandom = SecureRandom()

/** Ringkasan profil penulis terkini untuk live hydration di feed, komentar, notifikasi, dan chat. */
data class LiveAuthorProfile(
    val uid: String,
    val displayName: String,
    val username: String = "",
    val photoUrl: String = "",
)

/**
 * Cache in-memory reaktif profil pengguna (`users/{uid}`) berbasis [StateFlow] agar perubahan
 * Display Name, `@username`, dan foto profil langsung ter-refleksi di seluruh layar tanpa restart.
 */
object LiveUserProfileCache {
    private val lock = Any()
    private val inFlightUids = mutableSetOf<String>()
    private val _profiles = MutableStateFlow<Map<String, LiveAuthorProfile>>(emptyMap())

    val profiles: StateFlow<Map<String, LiveAuthorProfile>> = _profiles.asStateFlow()

    private fun isValidCacheUid(uid: String): Boolean {
        val clean = uid.trim()
        if (clean.isEmpty()) return false
        if (clean.any { it.isWhitespace() } || '/' in clean) return false
        val lower = clean.lowercase(Locale.ROOT)
        if (lower == "me") return false
        if (lower.startsWith("author_") || lower.startsWith("user_")) return false
        return true
    }

    fun put(profile: LiveAuthorProfile) {
        val cleanUid = profile.uid.trim()
        if (cleanUid.isEmpty()) return
        val normalized = profile.copy(
            uid = cleanUid,
            displayName = profile.displayName.trim(),
            username = profile.username.trim(),
            photoUrl = profile.photoUrl.trim(),
        )
        synchronized(lock) {
            _profiles.value = _profiles.value + (cleanUid to normalized)
        }
    }

    fun ensureLoaded(
        uids: Collection<String>,
        db: FirebaseFirestore = FirebaseFirestore.getInstance(),
        forceRefresh: Boolean = false,
    ) {
        val targetUids = uids.asSequence()
            .map { it.trim() }
            .filter(::isValidCacheUid)
            .distinct()
            .toList()
        if (targetUids.isEmpty()) return

        val toFetch = synchronized(lock) {
            val current = _profiles.value
            targetUids.filter { uid ->
                val alreadyCached = !forceRefresh && uid in current
                if (alreadyCached || uid in inFlightUids) {
                    false
                } else {
                    inFlightUids += uid
                    true
                }
            }
        }
        if (toFetch.isEmpty()) return

        toFetch.forEach { uid ->
            val started = runCatching {
                db.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        if (doc != null && doc.exists()) {
                            val resolvedDisplayName = doc.getString("displayName")
                                ?.let(::normalizeDisplayName)
                                ?.takeIf { it.isNotEmpty() }
                                ?: doc.getString("name")
                                    ?.let(::normalizeDisplayName)
                                    ?.takeIf { it.isNotEmpty() }
                                ?: ""
                            val resolvedUsername = doc.getString("usernameLower")
                                ?.trim()
                                ?.takeIf { it.isNotEmpty() }
                                ?: doc.getString("username")?.trim().orEmpty()
                            val resolvedPhotoUrl = doc.getString("photoUrl")
                                ?.trim()
                                ?.takeIf { it.isNotEmpty() }
                                ?: doc.getString("avatarUrl")?.trim().orEmpty()
                            put(
                                LiveAuthorProfile(
                                    uid = uid,
                                    displayName = resolvedDisplayName,
                                    username = resolvedUsername,
                                    photoUrl = resolvedPhotoUrl,
                                ),
                            )
                        }
                    }
                    .addOnCompleteListener {
                        synchronized(lock) {
                            inFlightUids.remove(uid)
                        }
                    }
            }
            if (started.isFailure) {
                synchronized(lock) {
                    inFlightUids.remove(uid)
                }
            }
        }
    }

    fun clear() {
        synchronized(lock) {
            inFlightUids.clear()
            _profiles.value = emptyMap()
        }
    }
}

internal data class UserProfileSummary(
    val username: String,
    val displayName: String,
    val bio: String,
    val photoUrl: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
)

/** Uses only fields permitted by the current users rules. Identity is the document ID. */
internal fun initialProfileFields(
    preferredUsername: String?,
    displayName: String?,
    email: String?,
    photoUrl: String?,
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> {
    val defaultUserName = AppStringsProvider.get(language).profile.defaultUserName
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = preferredUsername,
        rawDisplayName = displayName,
        rawEmail = email,
    )
    val resolvedDisplayName = listOf(
        displayName,
        preferredUsername,
        email?.substringBefore("@"),
    )
        .firstNotNullOfOrNull { raw -> raw?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() } }
        ?.take(DISPLAY_NAME_MAX_LENGTH)
        ?: defaultUserName
    return buildMap {
        put("username", resolvedUsername)
        put("usernameLower", resolvedUsername)
        put("displayName", resolvedDisplayName)
        put("name", resolvedDisplayName)
        put("followersCount", 0)
        put("followingCount", 0)
        put("postsCount", 0)
        photoUrl?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it) }
    }
}

/** Builds the Firestore update map when the user saves profile changes. */
internal fun updatedProfileFields(
    username: String,
    bio: String,
    fallbackUsername: String = AppStringsProvider.get(AppLanguage.ID).profile.defaultUserName,
    displayName: String? = null,
    fallbackDisplayName: String = fallbackUsername,
    language: AppLanguage = AppLanguage.ID,
): Map<String, Any> {
    val defaultUserName = AppStringsProvider.get(language).profile.defaultUserName
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = username,
        rawDisplayName = fallbackUsername,
    )
    val resolvedDisplayName = listOf(
        displayName,
        if (displayName == null) username else null,
        fallbackDisplayName,
        fallbackUsername,
    )
        .firstNotNullOfOrNull { raw -> raw?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() } }
        ?.take(DISPLAY_NAME_MAX_LENGTH)
        ?: defaultUserName
    return mapOf(
        "username" to resolvedUsername,
        "usernameLower" to resolvedUsername,
        "displayName" to resolvedDisplayName,
        "name" to resolvedDisplayName,
        "bio" to bio.trim(),
    )
}

/** Parses a Firestore `users/{uid}` map safely into [UserProfileSummary]. */
internal fun parseUserProfileSnapshot(
    data: Map<String, Any?>,
    fallbackName: String,
    language: AppLanguage = AppLanguage.ID,
): UserProfileSummary {
    val defaultUserName = AppStringsProvider.get(language).profile.defaultUserName
    val cleanFallback = normalizeDisplayName(fallbackName).ifEmpty { defaultUserName }
    val rawUsername = (data["usernameLower"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        ?: (data["username"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
    val rawDisplayName = (data["displayName"] as? String)?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: (data["name"] as? String)?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: (data["username"] as? String)?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: cleanFallback
    val resolvedUsername = resolveSafeUsernameFallback(
        rawUsername = rawUsername,
        rawDisplayName = rawDisplayName,
    )
    val bio = (data["bio"] as? String)?.trim().orEmpty()
    val photoUrl = (data["photoUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        ?: (data["avatarUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
    val followers = (data["followersCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
    val following = (data["followingCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
    val posts = (data["postsCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
    return UserProfileSummary(
        username = resolvedUsername,
        displayName = rawDisplayName,
        bio = bio,
        photoUrl = photoUrl,
        followersCount = followers,
        followingCount = following,
        postsCount = posts,
    )
}

/**
 * Cek cepat ketersediaan username pra-register dengan membaca 1 dokumen `usernames/{usernameLower}`
 * (0 composite index).
 */
internal fun checkUsernameAvailability(
    rawUsername: String,
    onAvailable: () -> Unit,
    onTaken: (String) -> Unit,
    onError: (String) -> Unit,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val profileStrings = AppStringsProvider.get(language).profile
    val validationError = validateUsername(rawUsername, language = language)
    if (validationError != null) {
        onError(validationError)
        return
    }
    val normalized = normalizeUsername(rawUsername)
    FirebaseFirestore.getInstance()
        .collection(USERNAMES_COLLECTION)
        .document(normalized)
        .get()
        .addOnSuccessListener { doc ->
            if (doc != null && doc.exists()) {
                onTaken(normalized)
            } else {
                onAvailable()
            }
        }
        .addOnFailureListener { err ->
            onError(err.localizedMessage ?: profileStrings.errorCheckUsernameFailed)
        }
}

/**
 * Returns whether a Firestore profile read error should surface a blocking retry dialog.
 * `PERMISSION_DENIED` falls back gracefully to post author info so the screen stays usable
 * while Firestore rules are being updated.
 */
internal fun shouldShowProfileLoadError(errorCodeName: String?): Boolean =
    !errorCodeName.isNullOrBlank() && errorCodeName != "PERMISSION_DENIED"

/** Adjusts displayed follower count optimistically when toggling follow on another user's profile. */
internal fun calculateFollowerDisplayCount(
    baseFollowers: Int,
    wasInitiallyFollowing: Boolean,
    isCurrentlyFollowing: Boolean,
): Int {
    val delta = when {
        !wasInitiallyFollowing && isCurrentlyFollowing -> 1
        wasInitiallyFollowing && !isCurrentlyFollowing -> -1
        else -> 0
    }
    val adjusted = (baseFollowers + delta).coerceAtLeast(0)
    return if (isCurrentlyFollowing) maxOf(adjusted, 1) else adjusted
}

/** Maps raw Firestore post records into [UserPost] sorted newest-first without needing a composite index. */
internal fun parseAndSortUserPosts(
    records: List<Pair<String, Map<String, Any?>>>,
    formatTime: (Long) -> String = { millis ->
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(millis)
    },
    nowMillis: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.ID,
): List<UserPost> {
    val profileStrings = AppStringsProvider.get(language).profile
    data class TimedPost(val createdAtMillis: Long, val post: UserPost)
    return records
        .map { (docId, data) ->
            val createdAtMillis = when (val raw = data["createdAt"]) {
                is Timestamp -> raw.toDate().time
                is Number -> raw.toLong()
                else -> 0L
            }
            val caption = (data["caption"] as? String)?.takeIf { it.isNotBlank() }
                ?: profileStrings.noCaptionFallback
            val resolvedImageUrls = parsePostImageUrlsFromRaw(
                rawImageUrl = data["imageUrl"],
                rawImageUrls = data["imageUrls"],
            )
            val imageUrl = resolvedImageUrls.firstOrNull()
            val category = (data["category"] as? String)?.trim().orEmpty()
            val taggedNames = taggedFriendNamesFrom(data["taggedFriends"])
            val taggedFriends = taggedFriendsFrom(data["taggedFriends"])
            val authorId = (data["authorId"] as? String)?.trim().orEmpty()
            val authorDisplayName = (data["authorDisplayName"] as? String)
                ?.let(::normalizeDisplayName)
                ?.takeIf { it.isNotEmpty() }
                ?: (data["authorName"] as? String)
                    ?.let(::normalizeDisplayName)
                    ?.takeIf { it.isNotEmpty() }
                ?: ""
            val rawAuthorUsername = (data["authorUsername"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            val authorUsername = if (rawAuthorUsername != null || authorDisplayName.isNotEmpty()) {
                resolveSafeUsernameFallback(
                    rawUsername = rawAuthorUsername,
                    rawDisplayName = authorDisplayName,
                )
            } else {
                ""
            }
            val authorPhotoUrl = (data["authorPhotoUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            val likedByIds = ((data["likedByIds"] as? List<*>) ?: (data["likedBy"] as? List<*>))
                .orEmpty()
                .mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
            val rawLikesCount = ((data["likes"] as? Number) ?: (data["likesCount"] as? Number))
                ?.toInt()
                ?.coerceAtLeast(0)
                ?: 0
            val likesCount = maxOf(rawLikesCount, likedByIds.size)
            val commentsCount = ((data["comment"] as? Number)
                ?: (data["commentsCount"] as? Number)
                ?: (data["comments"] as? Number))
                ?.toInt()
                ?.coerceAtLeast(0)
                ?: 0
            val sharesCount = ((data["Share"] as? Number)
                ?: (data["sharesCount"] as? Number)
                ?: (data["shares"] as? Number))
                ?.toInt()
                ?.coerceAtLeast(0)
                ?: 0
            val formattedTime = if (createdAtMillis > 0L) {
                formatTime(createdAtMillis)
            } else {
                profileStrings.timeJustNowFallback
            }
            val compactTime = if (createdAtMillis > 0L) {
                formatCompactPostTime(
                    timestampMillis = createdAtMillis,
                    nowMillis = nowMillis,
                    language = language,
                )
            } else {
                formatCompactPostTimeFromRawLabel(
                    rawLabel = formattedTime,
                    nowMillis = nowMillis,
                    language = language,
                )
            }
            TimedPost(
                createdAtMillis = createdAtMillis,
                post = UserPost(
                    id = docId.hashCode(),
                    caption = caption,
                    time = formattedTime,
                    imageUrl = imageUrl,
                    documentId = docId,
                    category = category,
                    taggedNames = taggedNames,
                    taggedFriends = taggedFriends,
                    createdAtMillis = createdAtMillis,
                    compactTimeLabel = compactTime,
                    authorId = authorId,
                    authorDisplayName = authorDisplayName,
                    authorUsername = authorUsername,
                    authorPhotoUrl = authorPhotoUrl,
                    likesCount = likesCount,
                    likedByIds = likedByIds,
                    commentsCount = commentsCount,
                    sharesCount = sharesCount,
                    imageUrls = resolvedImageUrls,
                ),
            )
        }
        .sortedByDescending { it.createdAtMillis }
        .map { it.post }
}

/**
 * Menimpa identitas pembuat asli & teman yang ditandai pada [post] dengan profil live terkini
 * dari [liveProfiles] (tanpa menimpa field yang kosong/blank).
 */
fun hydrateUserPostWithLiveProfiles(
    post: UserPost,
    liveProfiles: Map<String, LiveAuthorProfile>,
): UserPost {
    if (liveProfiles.isEmpty()) return post

    val authorLive = post.authorId.trim().takeIf { it.isNotEmpty() }?.let { liveProfiles[it] }
    val liveDisplayName = authorLive?.displayName?.trim()?.takeIf { it.isNotEmpty() }
    val liveUsername = authorLive?.username?.trim()?.takeIf { it.isNotEmpty() }
    val livePhotoUrl = authorLive?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }

    val updatedTaggedFriends = if (post.taggedFriends.isNotEmpty()) {
        post.taggedFriends.map { friend ->
            val friendLive = friend.uid.trim().takeIf { it.isNotEmpty() }?.let { liveProfiles[it] }
            if (friendLive == null) {
                friend
            } else {
                val nextDisplayName = friendLive.displayName.trim().ifEmpty { friend.displayName }
                val nextUsername = friendLive.username.trim().ifEmpty { friend.username }
                val nextPhotoUrl = friendLive.photoUrl.trim().takeIf { it.isNotEmpty() } ?: friend.photoUrl
                friend.copy(
                    displayName = nextDisplayName,
                    username = nextUsername,
                    photoUrl = nextPhotoUrl,
                )
            }
        }
    } else {
        post.taggedFriends
    }

    val taggedNamesChanged = post.taggedFriends.zip(updatedTaggedFriends).any { (old, updated) ->
        old.displayName != updated.displayName
    }
    val updatedTaggedNames = if (taggedNamesChanged) {
        if (post.taggedNames.size == updatedTaggedFriends.size || post.taggedNames.isEmpty()) {
            updatedTaggedFriends.map { it.displayName }
        } else {
            val renamedByOld = post.taggedFriends.zip(updatedTaggedFriends)
                .filter { (old, updated) -> old.displayName != updated.displayName }
                .associate { (old, updated) -> old.displayName to updated.displayName }
            post.taggedNames.map { renamedByOld[it] ?: it }
        }
    } else {
        post.taggedNames
    }

    return post.copy(
        authorDisplayName = liveDisplayName ?: post.authorDisplayName,
        authorUsername = liveUsername ?: post.authorUsername,
        authorPhotoUrl = livePhotoUrl ?: post.authorPhotoUrl,
        taggedFriends = updatedTaggedFriends,
        taggedNames = updatedTaggedNames,
    )
}

/**
 * Menyaring hanya postingan yang memiliki URL gambar valid untuk Tab 1 — Foto (Grid) ala Instagram.
 */
fun filterPhotoGridPosts(posts: List<UserPost>): List<UserPost> =
    posts.filter { it.effectiveImageUrls.isNotEmpty() }

internal fun List<DocumentSnapshot>.toSortedUserPosts(
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): List<UserPost> =
    parseAndSortUserPosts(
        records = map { it.id to it.data.orEmpty() },
        formatTime = { millis ->
            DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT,
                language.toLocale(),
            ).format(millis)
        },
        language = language,
    )

private data class EnsureProfileTransactionResult(
    val role: String,
    val displayNameToSync: String?,
)

private fun unwrapUsernameTakenException(error: Throwable?): UsernameTakenException? {
    var current: Throwable? = error
    while (current != null) {
        if (current is UsernameTakenException) return current
        current = current.cause
    }
    return null
}

private fun nextAutoUsernameSuffix(attemptIndex: Int): String = when (attemptIndex) {
    1 -> "2"
    2 -> "3"
    3 -> "4"
    else -> (1000 + autoUsernameRandom.nextInt(9000)).toString()
}

private fun runEnsureUserProfileAttempt(
    db: FirebaseFirestore,
    user: FirebaseUser,
    baseUsername: String,
    candidateUsername: String,
    defaults: Map<String, Any>,
    strictPreferredUsername: Boolean,
    attemptIndex: Int,
    language: AppLanguage,
): Task<String> {
    val profileStrings = AppStringsProvider.get(language).profile
    val userRef = db.collection("users").document(user.uid)
    val txTask: Task<EnsureProfileTransactionResult> = db.runTransaction { transaction ->
        // FASE READ: seluruh transaction.get() wajib dijalankan sebelum penulisan apa pun.
        val userDoc = transaction.get(userRef)

        val existingValidUsername = if (userDoc.exists()) {
            val rawExisting = userDoc.getString("usernameLower")?.takeIf { it.isNotBlank() }
                ?: userDoc.getString("username")
            rawExisting?.let(::normalizeUsername)?.takeIf(::isValidUsernameFormat)
        } else {
            null
        }

        // Pada percobaan pertama untuk akun eksisting, pertahankan username lama bila valid.
        // Bila ternyata bentrok dengan UID lain (migrasi akun lama kembar), percobaan berikutnya memakai kandidat baru.
        val targetUsername = if (existingValidUsername != null && attemptIndex == 0 && !strictPreferredUsername) {
            existingValidUsername
        } else {
            candidateUsername
        }

        val usernameRef = db.collection(USERNAMES_COLLECTION).document(targetUsername)
        val usernameDoc = transaction.get(usernameRef)

        val ownerUid = usernameDoc.getString("uid")?.trim().orEmpty()
        if (usernameDoc.exists() && ownerUid != user.uid) {
            throw UsernameTakenException(targetUsername, language = language)
        }

        // FASE WRITE: klaim usernames/{targetUsername} dan lengkapi/buat dokumen users/{uid}.
        if (!usernameDoc.exists()) {
            transaction.set(
                usernameRef,
                mapOf(
                    "uid" to user.uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }

        val displayNameToSync: String?
        if (!userDoc.exists()) {
            val createPayload = LinkedHashMap(defaults).apply {
                put("username", targetUsername)
                put("usernameLower", targetUsername)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            transaction.set(userRef, createPayload)
            displayNameToSync = (createPayload["displayName"] as? String)
                ?.takeIf { it.isNotBlank() && user.displayName != it }
        } else {
            val missingFields = mutableMapOf<String, Any>()
            for ((key, defaultVal) in defaults) {
                val existing = userDoc.get(key)
                val isMissing = when (existing) {
                    null -> true
                    is String -> existing.isBlank()
                    else -> false
                }
                if (isMissing) {
                    missingFields[key] = defaultVal
                }
            }
            val storedUsername = userDoc.getString("username")?.trim().orEmpty()
            val storedUsernameLower = userDoc.getString("usernameLower")?.trim().orEmpty()
            if (storedUsername != targetUsername && (!isValidUsernameFormat(storedUsername) || attemptIndex > 0)) {
                missingFields["username"] = targetUsername
            }
            if (storedUsernameLower != targetUsername) {
                missingFields["usernameLower"] = targetUsername
            }
            if (missingFields.isNotEmpty()) {
                missingFields["updatedAt"] = FieldValue.serverTimestamp()
                transaction.set(userRef, missingFields, SetOptions.merge())
            }
            val loadedName = userDoc.getString("displayName")?.takeIf { it.isNotBlank() }
                ?: userDoc.getString("name")?.takeIf { it.isNotBlank() }
                ?: userDoc.getString("username")?.takeIf { it.isNotBlank() }
            displayNameToSync = loadedName?.takeIf { user.displayName != it }
        }

        EnsureProfileTransactionResult(
            role = userDoc.getString("role")?.takeIf { it.isNotBlank() } ?: "member",
            displayNameToSync = displayNameToSync,
        )
    }

    return txTask.continueWithTask { completed ->
        if (completed.isSuccessful) {
            val result = completed.result
            val syncName = result.displayNameToSync
            if (!syncName.isNullOrBlank()) {
                user.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(syncName).build(),
                )
            }
            Tasks.forResult(result.role)
        } else {
            val err = completed.exception
            val taken = unwrapUsernameTakenException(err)
            if (taken != null && !strictPreferredUsername && attemptIndex + 1 < MAX_AUTO_USERNAME_ATTEMPTS) {
                val nextAttempt = attemptIndex + 1
                val nextCandidate = buildUsernameCandidateWithSuffix(
                    base = baseUsername,
                    suffix = nextAutoUsernameSuffix(nextAttempt),
                )
                runEnsureUserProfileAttempt(
                    db = db,
                    user = user,
                    baseUsername = baseUsername,
                    candidateUsername = nextCandidate,
                    defaults = defaults,
                    strictPreferredUsername = false,
                    attemptIndex = nextAttempt,
                    language = language,
                )
            } else {
                Tasks.forException(taken ?: err ?: IllegalStateException(profileStrings.errorSetupProfileFailed))
            }
        }
    }
}

/**
 * Memastikan dokumen `users/{uid}` dan klaim unik `usernames/{usernameLower}` tersedia secara atomik
 * melalui `db.runTransaction`.
 *
 * - Mode ketat (`strictPreferredUsername = true`, untuk Register): melempar [UsernameTakenException]
 *   bila [preferredUsername] sudah dimiliki UID lain.
 * - Mode auto-generate (`strictPreferredUsername = false`, untuk Google Sign-In / Login / migrasi akun lama):
 *   mencoba kandidat dasar lalu menambahkan akhiran angka secara atomik bila terjadi bentrok.
 */
internal fun ensureUserProfile(
    user: FirebaseUser,
    preferredUsername: String? = null,
    preferredDisplayName: String? = null,
    strictPreferredUsername: Boolean = false,
    language: AppLanguage = AppLanguageHolder.currentLanguage,
): Task<String> {
    if (strictPreferredUsername) {
        val rawUsername = preferredUsername.orEmpty()
        val usernameError = validateUsername(rawUsername, language = language)
        if (usernameError != null) {
            return Tasks.forException(IllegalArgumentException(usernameError))
        }
        val rawDisplayName = preferredDisplayName ?: rawUsername
        val displayNameError = validateDisplayName(rawDisplayName, language = language)
        if (displayNameError != null) {
            return Tasks.forException(IllegalArgumentException(displayNameError))
        }
    }

    val db = FirebaseFirestore.getInstance()
    val effectiveDisplayName = preferredDisplayName?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: user.displayName?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
    val defaults = initialProfileFields(
        preferredUsername = preferredUsername,
        displayName = effectiveDisplayName,
        email = user.email,
        photoUrl = user.photoUrl?.toString(),
        language = language,
    )
    val baseUsername = if (strictPreferredUsername && !preferredUsername.isNullOrBlank()) {
        normalizeUsername(preferredUsername)
    } else {
        defaults["usernameLower"] as String
    }

    return runEnsureUserProfileAttempt(
        db = db,
        user = user,
        baseUsername = baseUsername,
        candidateUsername = baseUsername,
        defaults = defaults,
        strictPreferredUsername = strictPreferredUsername,
        attemptIndex = 0,
        language = language,
    )
}

/**
 * Menyimpan perubahan profil (`displayName`, `name`, `username`, `usernameLower`, `bio`, `updatedAt`)
 * sekaligus mengklaim `usernames/{newUsernameLower}` dan melepas `usernames/{oldUsernameLower}`
 * secara atomik dalam satu `db.runTransaction`.
 */
internal fun saveUserProfileWithUsernameTransaction(
    user: FirebaseUser,
    displayName: String,
    username: String,
    bio: String,
    onSuccess: (savedDisplayName: String, savedUsername: String) -> Unit = { _, _ -> },
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val profileStrings = AppStringsProvider.get(language).profile
    val displayNameError = validateDisplayName(displayName, language = language)
    if (displayNameError != null) {
        onError(displayNameError)
        return
    }
    val usernameError = validateUsername(username, language = language)
    if (usernameError != null) {
        onError(usernameError)
        return
    }

    val normalizedDisplayName = normalizeDisplayName(displayName)
    val normalizedUsername = normalizeUsername(username)
    val trimmedBio = bio.trim()

    val db = FirebaseFirestore.getInstance()
    val userRef = db.collection("users").document(user.uid)
    val newUsernameRef = db.collection(USERNAMES_COLLECTION).document(normalizedUsername)

    db.runTransaction { transaction ->
        // FASE READ: seluruh transaction.get() sebelum penulisan.
        val userSnap = transaction.get(userRef)
        val rawOldUsername = userSnap.getString("usernameLower")?.takeIf { it.isNotBlank() }
            ?: userSnap.getString("username")
        val oldUsernameLower = rawOldUsername
            ?.let(::normalizeUsername)
            ?.takeIf(::isValidUsernameFormat)

        val isChangingUsername = oldUsernameLower != normalizedUsername
        val newUsernameSnap = transaction.get(newUsernameRef)
        val oldUsernameRef = if (isChangingUsername && oldUsernameLower != null) {
            db.collection(USERNAMES_COLLECTION).document(oldUsernameLower)
        } else {
            null
        }
        val oldUsernameSnap = oldUsernameRef?.let { transaction.get(it) }

        // Validasi keunikan global.
        val existingOwnerUid = newUsernameSnap.getString("uid")?.trim().orEmpty()
        if (newUsernameSnap.exists() && existingOwnerUid != user.uid) {
            throw UsernameTakenException(normalizedUsername, language = language)
        }

        // FASE WRITE: klaim username baru, hapus klaim lama (jika milik user ini), perbarui users/{uid}.
        if (!newUsernameSnap.exists()) {
            transaction.set(
                newUsernameRef,
                mapOf(
                    "uid" to user.uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        if (oldUsernameRef != null &&
            oldUsernameSnap != null &&
            oldUsernameSnap.exists() &&
            oldUsernameSnap.getString("uid")?.trim() == user.uid
        ) {
            transaction.delete(oldUsernameRef)
        }

        val payload = updatedProfileFields(
            username = normalizedUsername,
            bio = trimmedBio,
            fallbackUsername = normalizedUsername,
            displayName = normalizedDisplayName,
            fallbackDisplayName = normalizedDisplayName,
            language = language,
        ) + ("updatedAt" to FieldValue.serverTimestamp())
        transaction.set(userRef, payload, SetOptions.merge())

        userSnap.getString("photoUrl")?.trim()?.takeIf { it.isNotEmpty() }
            ?: userSnap.getString("avatarUrl")?.trim()?.takeIf { it.isNotEmpty() }
            ?: user.photoUrl?.toString()?.trim().orEmpty()
    }
        .addOnSuccessListener { resolvedPhotoUrl ->
            LiveUserProfileCache.put(
                LiveAuthorProfile(
                    uid = user.uid,
                    displayName = normalizedDisplayName,
                    username = normalizedUsername,
                    photoUrl = resolvedPhotoUrl,
                ),
            )
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(normalizedDisplayName).build(),
            )
            syncAuthoredPostsProfileBestEffort(
                db = db,
                authorUid = user.uid,
                displayName = normalizedDisplayName,
                username = normalizedUsername,
            )
            onSuccess(normalizedDisplayName, normalizedUsername)
        }
        .addOnFailureListener { err ->
            val taken = unwrapUsernameTakenException(err)
            if (taken != null) {
                onError(taken.message ?: profileStrings.usernameTakenError(normalizedUsername))
                return@addOnFailureListener
            }
            val isPermissionDenied = err.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            onError(
                if (isPermissionDenied) {
                    profileStrings.errorProfileRulesDenied
                } else {
                    err.localizedMessage ?: profileStrings.errorSaveProfileFailed
                },
            )
        }
}

private fun syncAuthoredPostsProfileBestEffort(
    db: FirebaseFirestore,
    authorUid: String,
    displayName: String,
    username: String,
) {
    val cleanUid = authorUid.trim()
    if (cleanUid.isEmpty()) return
    runCatching {
        db.collection("posts")
            .whereEqualTo("authorId", cleanUid)
            .get()
            .addOnSuccessListener { snapshot ->
                val docs = snapshot?.documents.orEmpty()
                if (docs.isEmpty()) return@addOnSuccessListener
                val updates = mapOf<String, Any>(
                    "authorDisplayName" to displayName,
                    "authorName" to displayName,
                    "authorUsername" to username,
                )
                docs.chunked(POST_PROFILE_SYNC_BATCH_SIZE).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc ->
                        batch.update(doc.reference, updates)
                    }
                    batch.commit().addOnFailureListener {
                        // Best-effort: abaikan kegagalan agar tidak menggagalkan simpan profil.
                    }
                }
            }
            .addOnFailureListener {
                // Best-effort: abaikan kegagalan agar tidak menggagalkan simpan profil.
            }
    }
}

/**
 * Wrapper kompatibel untuk menyimpan perubahan profil ke Firestore via transaksi atomik username.
 */
internal fun saveUserProfileToFirestore(
    user: FirebaseUser,
    username: String,
    bio: String,
    displayName: String? = null,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val defaultUserName = AppStringsProvider.get(language).profile.defaultUserName
    val fallbackDisplayName = user.displayName?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: user.email?.substringBefore("@")?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: defaultUserName
    val effectiveDisplayName = displayName?.let(::normalizeDisplayName)?.takeIf { it.isNotEmpty() }
        ?: normalizeDisplayName(username).ifEmpty { fallbackDisplayName }
    val effectiveUsername = if (displayName != null) {
        username
    } else {
        resolveSafeUsernameFallback(rawUsername = username, rawDisplayName = effectiveDisplayName)
    }

    saveUserProfileWithUsernameTransaction(
        user = user,
        displayName = effectiveDisplayName,
        username = effectiveUsername,
        bio = bio,
        onSuccess = { _, _ -> onSuccess() },
        onError = onError,
        language = language,
    )
}

/**
 * Follows or unfollows [targetUid] atomically in Firestore:
 * - updates `users/{currentUid}/following/{targetUid}` & `users/{currentUid}.followingCount`
 * - updates `users/{targetUid}/followers/{currentUid}` & `users/{targetUid}.followersCount`
 * so follower counts update live across all devices.
 */
internal fun toggleFollowUser(
    currentUser: FirebaseUser,
    targetUid: String,
    targetUsername: String,
    targetDisplayName: String,
    targetPhotoUrl: String?,
    currentlyFollowing: Boolean,
    onSuccess: (isNowFollowing: Boolean) -> Unit = {},
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val profileStrings = AppStringsProvider.get(language).profile
    if (targetUid.isBlank() || targetUid == currentUser.uid) {
        onError(profileStrings.errorCannotFollowAccount)
        return
    }
    val db = FirebaseFirestore.getInstance()
    val currentUserRef = db.collection("users").document(currentUser.uid)
    val followingDocRef = currentUserRef.collection("following").document(targetUid)
    val targetUserRef = db.collection("users").document(targetUid)
    val targetFollowerDocRef = targetUserRef.collection("followers").document(currentUser.uid)

    val currentName = currentUser.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: profileStrings.defaultUserName

    val followPayload = buildMap<String, Any> {
        put("uid", targetUid)
        put("username", targetUsername.ifBlank { targetDisplayName })
        put("displayName", targetDisplayName.ifBlank { targetUsername })
        put("name", targetDisplayName.ifBlank { targetUsername })
        targetPhotoUrl?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it) }
        put("createdAt", FieldValue.serverTimestamp())
    }

    val followerPayload = buildMap<String, Any> {
        put("uid", currentUser.uid)
        put("username", currentName)
        put("displayName", currentName)
        put("name", currentName)
        currentUser.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it) }
        put("createdAt", FieldValue.serverTimestamp())
    }

    db.runTransaction { transaction ->
        val followingSnap = transaction.get(followingDocRef)
        val currentUserSnap = transaction.get(currentUserRef)
        val targetUserSnap = transaction.get(targetUserRef)

        val actualFollowing = followingSnap.exists()
        val shouldFollow = if (currentlyFollowing == actualFollowing) !actualFollowing else !currentlyFollowing

        val currentFollowingCount = (currentUserSnap.getLong("followingCount") ?: 0L).coerceAtLeast(0L)
        val nextFollowingCount = if (shouldFollow) {
            currentFollowingCount + 1L
        } else {
            (currentFollowingCount - 1L).coerceAtLeast(0L)
        }

        val currentFollowersCount = (targetUserSnap.getLong("followersCount") ?: 0L).coerceAtLeast(0L)
        val nextFollowersCount = if (shouldFollow) {
            currentFollowersCount + 1L
        } else {
            (currentFollowersCount - 1L).coerceAtLeast(0L)
        }

        if (shouldFollow) {
            transaction.set(followingDocRef, followPayload, SetOptions.merge())
            transaction.set(targetFollowerDocRef, followerPayload, SetOptions.merge())
        } else {
            transaction.delete(followingDocRef)
            transaction.delete(targetFollowerDocRef)
        }

        if (currentUserSnap.exists()) {
            transaction.update(
                currentUserRef,
                mapOf(
                    "followingCount" to nextFollowingCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        } else {
            transaction.set(
                currentUserRef,
                mapOf(
                    "followingCount" to nextFollowingCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            )
        }

        if (targetUserSnap.exists()) {
            transaction.update(
                targetUserRef,
                mapOf(
                    "followersCount" to nextFollowersCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }

        shouldFollow
    }
        .addOnSuccessListener { isNowFollowing ->
            onSuccess(isNowFollowing)
        }
        .addOnFailureListener { err ->
            val isPermissionDenied = err.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            onError(
                if (isPermissionDenied) {
                    profileStrings.errorFollowRulesDenied
                } else {
                    err.localizedMessage ?: profileStrings.errorUpdateFollowFailed
                },
            )
        }
}

/** Validates and builds the Firestore update payload for editing a post caption. */
internal fun updatedPostCaptionFields(newCaption: String): Map<String, Any>? {
    val trimmed = newCaption.trim()
    if (trimmed.isEmpty()) return null
    return mapOf("caption" to trimmed)
}

/** Deletes the user's own post document from `posts/{documentId}` and syncs `postsCount`. */
internal fun deleteUserPostFromFirestore(
    user: FirebaseUser,
    documentId: String,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val profileStrings = AppStringsProvider.get(language).profile
    val cleanId = documentId.trim()
    if (cleanId.isEmpty()) {
        onError(profileStrings.errorInvalidPostId)
        return
    }
    val db = FirebaseFirestore.getInstance()
    db.collection("posts").document(cleanId)
        .delete()
        .addOnSuccessListener {
            db.collection("posts")
                .whereEqualTo("authorId", user.uid)
                .get()
                .addOnSuccessListener { snap ->
                    db.collection("users").document(user.uid).set(
                        mapOf(
                            "postsCount" to snap.size(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                        SetOptions.merge(),
                    )
                }
            onSuccess()
        }
        .addOnFailureListener { err ->
            val isPermissionDenied = err.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            onError(
                if (isPermissionDenied) {
                    profileStrings.errorDeletePostRulesDenied
                } else {
                    err.localizedMessage ?: profileStrings.errorDeletePostFailed
                },
            )
        }
}

/** Updates the caption of the user's own post in `posts/{documentId}`. */
internal fun updateUserPostCaptionInFirestore(
    documentId: String,
    newCaption: String,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {},
    language: AppLanguage = AppLanguageHolder.currentLanguage,
) {
    val profileStrings = AppStringsProvider.get(language).profile
    val cleanId = documentId.trim()
    val payload = updatedPostCaptionFields(newCaption)
    if (cleanId.isEmpty() || payload == null) {
        onError(profileStrings.errorPostCaptionEmpty)
        return
    }
    FirebaseFirestore.getInstance()
        .collection("posts")
        .document(cleanId)
        .update(payload)
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { err ->
            val isPermissionDenied = err.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
            onError(
                if (isPermissionDenied) {
                    profileStrings.errorEditPostRulesDenied
                } else {
                    err.localizedMessage ?: profileStrings.errorUpdatePostCaptionFailed
                },
            )
        }
}
