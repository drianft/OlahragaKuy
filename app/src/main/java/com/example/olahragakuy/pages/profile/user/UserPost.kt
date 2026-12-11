package com.example.olahragakuy.pages.profile.user

import com.example.olahragakuy.pages.posts.FollowingFriend
import com.example.olahragakuy.pages.posts.resolvePostImageUrls

data class UserPost(
    val id: Int,
    val caption: String,
    val time: String,
    val imageUrl: String? = null,
    val documentId: String = id.toString(),
    val category: String = "",
    val taggedNames: List<String> = emptyList(),
    val taggedFriends: List<FollowingFriend> = emptyList(),
    val createdAtMillis: Long = 0L,
    val compactTimeLabel: String = "",
    val authorId: String = "",
    val authorDisplayName: String = "",
    val authorUsername: String = "",
    val authorPhotoUrl: String? = null,
    val likesCount: Int = 0,
    val likedByIds: List<String> = emptyList(),
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val imageUrls: List<String> = emptyList(),
) {
    val effectiveImageUrls: List<String>
        get() = resolvePostImageUrls(imageUrl = imageUrl, imageUrls = imageUrls)
}
