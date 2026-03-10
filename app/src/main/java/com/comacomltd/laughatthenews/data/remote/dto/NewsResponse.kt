package com.comacomltd.laughatthenews.data.remote.dto

// Explicit import for NetworkArticle
import com.comacomltd.laughatthenews.data.remote.dto.NetworkArticle

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<NetworkArticle>
)