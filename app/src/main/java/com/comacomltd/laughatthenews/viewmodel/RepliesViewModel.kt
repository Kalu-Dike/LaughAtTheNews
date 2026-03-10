package com.comacomltd.laughatthenews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.comacomltd.laughatthenews.data.repository.RepliesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepliesViewModel @Inject constructor(
    private val repliesRepository: RepliesRepository
) : ViewModel() {

    fun postReply(parentId: String, replyText: String) {
        viewModelScope.launch {
            repliesRepository.addReply(parentId, replyText)
        }
    }

    fun loadReplies(parentId: String) {
        viewModelScope.launch {
            repliesRepository.fetchReplies(parentId)
        }
    }
}