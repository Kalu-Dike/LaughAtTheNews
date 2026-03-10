package com.comacomltd.laughatthenews.data.repository

import javax.inject.Inject

class ControllerRepository @Inject constructor() {

    // Dummy login function
    suspend fun login(email: String, password: String) {
        // TODO: Implement login logic later
    }

    // Dummy add comment function
    suspend fun addComment(newsId: String, comment: String) {
        // TODO: Implement comment logic later
    }
}