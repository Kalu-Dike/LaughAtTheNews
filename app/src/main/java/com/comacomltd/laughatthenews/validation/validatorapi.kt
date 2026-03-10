package com.comacomltd.laughatthenews.validation

import android.util.Patterns

/**
 * Provides validation functions for user input.
 */
object ValidatorApi {

    fun validateUsername(username: String): ValidationResponse {
        if (username.isBlank()) {
            return ValidationResponse(false, "Username cannot be empty")
        }

        if (username.length < 3) {
            return ValidationResponse(false, "Username must be at least 3 characters")
        }

        return ValidationResponse(true)
    }

    fun validatePhoneNumber(phone: String): ValidationResponse {
        if (phone.isBlank()) {
            return ValidationResponse(false, "Phone number cannot be empty")
        }

        if (phone.length < 10) {
            return ValidationResponse(false, "Invalid phone number")
        }

        return ValidationResponse(true)
    }

    fun validateEmail(email: String): ValidationResponse {
        if (email.isBlank()) {
            return ValidationResponse(false, "Email cannot be empty")
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return ValidationResponse(false, "Invalid email format")
        }

        return ValidationResponse(true)
    }

    fun validatePassword(password: String): ValidationResponse {
        if (password.isBlank()) {
            return ValidationResponse(false, "Password cannot be empty")
        }

        if (password.length < 6) {
            return ValidationResponse(false, "Password must be at least 6 characters")
        }

        return ValidationResponse(true)
    }
}