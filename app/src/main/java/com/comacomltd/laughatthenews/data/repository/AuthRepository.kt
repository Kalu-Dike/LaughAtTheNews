package com.comacomltd.laughatthenews.data.repository

import javax.inject.Inject

class AuthRepository @Inject constructor() {

    suspend fun register(email: String, password: String) {
        // TODO implement later
    }

    suspend fun login(email: String, password: String) {
        // TODO implement later
    }

    suspend fun logout() {
        // TODO implement later
    }

    fun isUserLoggedIn(): Boolean {
        return false // replace later with real logic
    }
}