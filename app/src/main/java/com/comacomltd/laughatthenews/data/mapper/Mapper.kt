package com.comacomltd.laughatthenews.data.mapper

import com.comacomltd.laughatthenews.data.remote.dto.NetworkArticle
import com.comacomltd.laughatthenews.domain.model.Article
import java.text.SimpleDateFormat
import java.util.*

/**
 * Extension function to convert a NetworkArticle (DTO from API) to the app's domain Article model.
 * Fully compatible with Paging 3.
 */
fun NetworkArticle.toArticle(): Article {
    return Article(
        id = this.url ?: UUID.randomUUID().toString(),
        url = this.url.orEmpty(),
        title = this.title.orEmpty(),
        description = this.description.orEmpty(),
        content = this.content.orEmpty(),
        sourceName = this.source?.name.orEmpty(),
        imageUrl = this.urlToImage,
        publishedAt = parseDate(this.publishedAt),
        controllerComment = null // default null, updated by Controller later
    )
}

/**
 * Parses the API's publishedAt string into a Date object.
 * Falls back to current date if parsing fails.
 */
private fun parseDate(dateString: String?): Date {
    return try {
        if (!dateString.isNullOrEmpty()) {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            dateFormat.parse(dateString) ?: Date()
        } else {
            Date()
        }
    } catch (e: Exception) {
        Date()
    }
}