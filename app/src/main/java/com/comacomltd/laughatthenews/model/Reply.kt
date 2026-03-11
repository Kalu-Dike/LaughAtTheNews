package com.comacomltd.laughatthenews.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Reply(
    val replyId: String = "",          // Firestore document ID
    val username: String = "",         // consistent naming for Adapter & ReplyView
    val message: String = "",
    val timestamp: Timestamp? = null,
    val isController: Boolean = false  // true if from Controller
) {
    companion object {
        /** Convert Firestore document to Reply instance safely */
        fun fromSnapshot(snapshot: DocumentSnapshot): Reply {
            return Reply(
                replyId = snapshot.id,
                username = snapshot.getString("username") ?: "",
                message = snapshot.getString("message") ?: "",
                timestamp = snapshot.getTimestamp("timestamp"),
                isController = snapshot.getBoolean("isController") ?: false
            )
        }
    }
}