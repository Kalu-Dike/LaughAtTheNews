package com.comacomltd.laughatthenews.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import android.content.SharedPreferences
import com.comacomltd.laughatthenews.model.User

class UserViewModel(private val sharedPrefs: SharedPreferences) : ViewModel() {

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    init {
        // Load user from SharedPreferences on initialization
        val username = sharedPrefs.getString("username", null)
        val phoneNumber = sharedPrefs.getString("phoneNumber", null)
        if (username != null && phoneNumber != null) {
            _currentUser.value = User(username, phoneNumber)
        }
    }

    /** Register a new user or overwrite existing user info */
    fun registerUser(username: String, phoneNumber: String) {
        val user = User(username, phoneNumber)
        saveUserToPrefs(user)
        _currentUser.value = user
    }

    /** Explicit helper for updating only the username */
    fun updateUsername(newUsername: String) {
        val current = _currentUser.value
        if (current != null) {
            val updatedUser = current.copy(username = newUsername)
            saveUserToPrefs(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    /** Optional: Update phone number separately */
    fun updatePhoneNumber(newPhoneNumber: String) {
        val current = _currentUser.value
        if (current != null) {
            val updatedUser = current.copy(phoneNumber = newPhoneNumber)
            saveUserToPrefs(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    private fun saveUserToPrefs(user: User) {
        with(sharedPrefs.edit()) {
            putString("username", user.username)
            putString("phoneNumber", user.phoneNumber)
            apply()
        }
    }
}