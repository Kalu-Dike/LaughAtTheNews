package com.comacomltd.laughatthenews.domain.model

import java.util.Date

/**
 * Domain model representing a news article in Laugh@TheNews.
 * Includes controllerComment which can be updated by the Controller.
 */
data class Article(
    val id: String,
    val url: String? = null,
    val title: String,
    val description: String,
    val content: String,
    val sourceName: String,
    val imageUrl: String? = null,
    val publishedAt: Date,
    var controllerComment: String? = null // default null, updated by Controller later
)