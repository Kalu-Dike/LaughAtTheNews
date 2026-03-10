package com.comacomltd.laughatthenews.data.local.entity

data class ArticleEntity(
    val firestoreId: String,
    val url: String,
    val title: String,
    val likesCount: Int,
    val emojiUsed: String,
    val controllerComment: String,
    val timestamp: Long
)