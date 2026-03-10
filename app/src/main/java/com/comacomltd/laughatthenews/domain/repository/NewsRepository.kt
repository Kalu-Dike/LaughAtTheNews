package com.comacomltd.laughatthenews.domain.repository

import androidx.paging.PagingData
import com.comacomltd.laughatthenews.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface NewsRepository {

    fun getTopHeadlines(country: String): Flow<PagingData<Article>>

}