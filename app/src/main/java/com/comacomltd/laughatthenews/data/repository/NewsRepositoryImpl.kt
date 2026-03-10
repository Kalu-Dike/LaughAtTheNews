package com.comacomltd.laughatthenews.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.comacomltd.laughatthenews.BuildConfig
import com.comacomltd.laughatthenews.data.remote.NewsApiService
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NewsRepositoryImpl @Inject constructor(
    private val apiService: NewsApiService
) : NewsRepository {

    override fun getTopHeadlines(country: String): Flow<PagingData<Article>> {

        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),

            pagingSourceFactory = {
                NewsPagingSource(
                    apiService = apiService,
                    country = country,
                    apiKey = BuildConfig.GNEWS_API_KEY
                )
            }

        ).flow
    }
}