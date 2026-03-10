package com.comacomltd.laughatthenews.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.comacomltd.laughatthenews.data.mapper.toArticle
import com.comacomltd.laughatthenews.data.remote.NewsApiService
import com.comacomltd.laughatthenews.domain.model.Article

class NewsPagingSource(
    private val apiService: NewsApiService,
    private val country: String,
    private val apiKey: String
) : PagingSource<Int, Article>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getTopHeadlines(
                country = country,
                apiKey = apiKey,
                page = page,
                pageSize = params.loadSize
            )

            val articles = response.articles.map { it.toArticle() }

            LoadResult.Page(
                data = articles,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (articles.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Article>): Int? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }
}