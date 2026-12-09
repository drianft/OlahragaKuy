package com.example.olahragakuy.pages.posts

import com.example.olahragakuy.pages.profile.user.resolveSafeUsernameFallback
import com.example.olahragakuy.ui.components.awaitRefresh
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

/** Reload the same friend sources used by loadFirebaseFriends, with one final result. */
suspend fun refreshFirebaseFriends(uid: String?, currentUserName: String): List<FollowingFriend> {
    val db = FirebaseFirestore.getInstance()
    val collected = mutableListOf<FollowingFriend>()
    val canonicalUsersByUid = LinkedHashMap<String, FollowingFriend>()

    if (uid != null) {
        val userRef = db.collection("users").document(uid)
        userRef.collection("following").get(Source.SERVER).awaitRefresh().documents.forEach { doc ->
            followingFriendFrom(doc.id, doc.data.orEmpty())?.let(collected::add)
        }
        val user = userRef.get(Source.SERVER).awaitRefresh()
        (user.get("following") as? List<*>).orEmpty().forEachIndexed { index, entry ->
            when (entry) {
                is String -> {
                    val trimmed = entry.trim()
                    if (trimmed.isNotBlank()) {
                        collected.add(
                            FollowingFriend(
                                uid = trimmed,
                                displayName = trimmed,
                                username = resolveSafeUsernameFallback(
                                    rawUsername = null,
                                    rawDisplayName = trimmed,
                                ),
                            ),
                        )
                    }
                }
                is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    followingFriendFrom(
                        (entry["uid"] as? String) ?: "follow_$index",
                        entry as Map<String, Any?>,
                    )?.let(collected::add)
                }
            }
        }
    }
    db.collection("users").limit(50).get(Source.SERVER).awaitRefresh().documents.forEach { doc ->
        followingFriendFrom(doc.id, doc.data.orEmpty())?.let { friend ->
            canonicalUsersByUid[friend.uid] = friend
            collected.add(friend)
        }
    }
    db.collection("posts").limit(50).get(Source.SERVER).awaitRefresh().documents.forEach { doc ->
        val name = listOf("authorDisplayName", "authorName")
            .firstNotNullOfOrNull { key -> doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() } }
            .orEmpty()
        val id = doc.getString("authorId")?.trim().orEmpty().ifEmpty { "author_${name.lowercase()}" }
        if (name.isNotEmpty()) {
            val authorUsername = resolveSafeUsernameFallback(
                rawUsername = doc.getString("authorUsername"),
                rawDisplayName = name,
            )
            collected.add(
                FollowingFriend(
                    uid = id,
                    displayName = name,
                    username = authorUsername,
                ),
            )
        }
        (doc.get("taggedFriends") as? List<*>).orEmpty().forEach { entry ->
            val data = entry as? Map<*, *> ?: return@forEach
            val friendId = (data["uid"] as? String)?.trim().orEmpty()
            val friendName = (data["displayName"] as? String)?.trim().orEmpty()
            if (friendId.isNotEmpty() && friendName.isNotEmpty()) {
                val friendUsername = resolveSafeUsernameFallback(
                    rawUsername = data["username"] as? String,
                    rawDisplayName = friendName,
                )
                collected.add(
                    FollowingFriend(
                        uid = friendId,
                        displayName = friendName,
                        username = friendUsername,
                    ),
                )
            }
        }
    }

    // Utamakan profil kanonis dari `users/{uid}` bila tersedia agar `usernameLower` dan foto selalu akurat.
    val enriched = collected.map { friend -> canonicalUsersByUid[friend.uid] ?: friend }

    return sortFollowingFriends(enriched.filterNot {
        it.uid == uid || (currentUserName.isNotBlank() && it.displayName.equals(currentUserName, true))
    })
}
