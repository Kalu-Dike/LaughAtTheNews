package com.comacomltd.laughatthenews.domain.model

import java.util.Date

data class Comment(
    val id: String = "",
    val articleId: String = "",
    val userId: String = "",
    val username: String = "",
    val text: String = "",
    val likes: Int = 0,
    val emojiReactions: Map<String, Int> = emptyMap(),
    val createdAt: Date? = null,
    val parentCommentId: String? = null
)