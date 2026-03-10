package com.comacomltd.laughatthenews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.domain.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    /**
     * Expose a Flow of PagingData<Article> for the Fragment/Adapter.
     * Default country = "us"
     */
    fun getPagedNews(country: String = "us"): Flow<PagingData<Article>> {
        return repository.getTopHeadlines(country)
            .cachedIn(viewModelScope) // Caches paging data in ViewModel scope
    }

    /**
     * Optional: Log fetch events for debug purposes.
     * collectLatest ensures we always handle the newest PagingData
     */
    fun logFetchedArticles(country: String = "us") {
        viewModelScope.launch {
            repository.getTopHeadlines(country)
                .collectLatest { pagingData ->
                    // You cannot use .size directly on PagingData
                    // But you can log whenever a new page is received
                    println("Received new page of articles for country: $country")
                }
        }
    }
}