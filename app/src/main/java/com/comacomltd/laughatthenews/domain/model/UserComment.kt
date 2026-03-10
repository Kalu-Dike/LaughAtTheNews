package com.comacomltd.laughatthenews.domain.model

/**
 * Represents a user comment on a news article.
 * Can include nested replies.
 */
data class UserComment(
    val username: String,
    val text: String,
    val score: Int = 0,
    val replies: List<UserComment> = emptyList()
)