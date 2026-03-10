package com.comacomltd.laughatthenews.data.remote.dto

data class NetworkArticle(
    val source: NetworkSource?,
    val author: String?,
    val title: String?,
    val description: String?,
    val url: String?,
    val urlToImage: String?,
    val publishedAt: String?,
    val content: String?
)