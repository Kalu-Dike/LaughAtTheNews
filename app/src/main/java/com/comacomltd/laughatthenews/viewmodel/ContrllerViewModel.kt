package com.comacomltd.laughatthenews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.comacomltd.laughatthenews.data.repository.ControllerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ControllerViewModel @Inject constructor(
    private val controllerRepository: ControllerRepository
) : ViewModel() {

    // Example: Login controller
    fun loginController(email: String, password: String) {
        viewModelScope.launch {
            controllerRepository.login(email, password)
            // Handle result safely
        }
    }

    // Example: Post a comment
    fun postComment(newsId: String, comment: String) {
        viewModelScope.launch {
            controllerRepository.addComment(newsId, comment)
        }
    }

    // Add other controller-specific actions here
}