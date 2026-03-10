package com.comacomltd.laughatthenews.data.mapper

import com.comacomltd.laughatthenews.data.remote.dto.NetworkArticle
import com.comacomltd.laughatthenews.domain.model.Article
import java.text.SimpleDateFormat
import java.util.*

object ArticleMapper {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun mapToDomain(network: NetworkArticle): Article {
        return Article(
            id = network.url ?: UUID.randomUUID().toString(),
            url = network.url.orEmpty(),
            title = network.title.orEmpty(),
            description = network.description.orEmpty(),
            content = network.content.orEmpty(),
            sourceName = network.source?.name.orEmpty(),
            imageUrl = network.urlToImage,
            publishedAt = parseDate(network.publishedAt)
        )
    }

    private fun parseDate(dateString: String?): Date {
        return try {
            if (dateString != null) {
                dateFormat.parse(dateString) ?: Date()
            } else {
                Date()
            }
        } catch (e: Exception) {
            Date()
        }
    }
}