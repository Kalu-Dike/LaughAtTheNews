package com.comacomltd.laughatthenews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.domain.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    // Expose PagingData Flow for Fragment
    fun getPagedNews(country: String = "us"): Flow<PagingData<Article>> {
        return repository.getTopHeadlines(country)
            .cachedIn(viewModelScope)
    }
}