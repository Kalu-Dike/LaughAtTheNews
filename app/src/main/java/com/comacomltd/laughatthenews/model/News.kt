package com.comacomltd.laughatthenews.model

import com.google.firebase.Timestamp
import com.comacomltd.laughatthenews.model.Reply

data class News(
    val title: String = "",
    val content: String = "",
    val sourceName: String = "",
    val controllerComment: String = "",
    val imageUrl: String = "",
    val publishedAt: Timestamp? = null,

    // Community replies
    val replies: List<Reply> = emptyList()
)