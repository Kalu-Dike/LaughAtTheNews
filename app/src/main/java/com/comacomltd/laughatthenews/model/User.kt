package com.comacomltd.laughatthenews.model

data class User(
    val id: String = "",              // Unique user ID
    val username: String = "",        // Chosen display name
    val phoneNumber: String = ""      // Phone used for registration
)