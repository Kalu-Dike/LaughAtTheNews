package com.comacomltd.laughatthenews.model

import com.google.firebase.Timestamp

data class Reply(
    val userName: String = "",
    val message: String = "",
    val timestamp: Timestamp? = null
)