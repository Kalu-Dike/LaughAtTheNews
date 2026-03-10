package com.comacomltd.laughatthenews.validation

/**
 * Represents the result of a validation check.
 */
data class ValidationResponse(
    val isValid: Boolean,
    val errorMessage: String? = null
)