package com.comacomltd.laughatthenews.model

data class NewsReply(
    val id: String = "",
    val content: String = "",
    val username: String = ""  // lowercase, matches adapter
)