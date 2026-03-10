package com.comacomltd.laughatthenews.data.repository

import javax.inject.Inject

class RepliesRepository @Inject constructor() {

    suspend fun addReply(parentId: String, replyText: String) {
        // TODO implement later (Firestore or API)
    }

    suspend fun fetchReplies(parentId: String) {
        // TODO implement later
    }
}