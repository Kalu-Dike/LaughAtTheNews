package com.comacomltd.laughatthenews.model

data class NewsArticle(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val source: String = "",
    val publishDate: String = "",
    val controllerComment: String? = null
)