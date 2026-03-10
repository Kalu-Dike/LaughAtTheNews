package com.comacomltd.laughatthenews.ui.controller

import androidx.lifecycle.ViewModel
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.domain.model.UserComment
import com.comacomltd.laughatthenews.model.ControllerComment
import com.google.firebase.firestore.FirebaseFirestore

class ControllerCommentManager : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val commentsCollection = firestore.collection("controller_comments")

    // --- Post a comment for a specific article ---
    fun postComment(article: Article, commentText: String, username: String = "Controller", onComplete: (Boolean) -> Unit) {
        if (commentText.isBlank()) {
            onComplete(false)
            return
        }

        val commentData = ControllerComment(
            id = article.id,
            text = commentText,
            username = username
        )

        commentsCollection.document(article.id)
            .set(commentData)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // --- Fetch a comment for a specific article ---
    fun fetchComment(article: Article, onResult: (ControllerComment?) -> Unit) {
        commentsCollection.document(article.id)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val comment = ControllerComment(
                        id = doc.id,
                        text = doc.getString("text") ?: "",
                        username = doc.getString("username") ?: "Controller"
                    )
                    onResult(comment)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener { onResult(null) }
    }

    // --- Fetch top comments (mocked for now) ---
    fun fetchTopComments(article: Article): List<UserComment> {
        // Replace with real Firestore query if needed
        return listOf(
            UserComment(username = "Alice", text = "Hilarious!", score = 10, replies = emptyList()),
            UserComment(username = "Bob", text = "😂😂😂", score = 8, replies = emptyList())
        )
    }

    // --- Fetch other comments (mocked for now) ---
    fun fetchOtherComments(article: Article): List<UserComment> {
        // Replace with real Firestore query if needed
        return listOf(
            UserComment(
                username = "Charlie",
                text = "I enjoyed this article",
                score = 3,
                replies = listOf(
                    UserComment(username = "Dana", text = "Me too!", score = 1, replies = emptyList())
                )
            )
        )
    }

    // --- Get daily leaderboard (mocked for now) ---
    fun getDailyLeaderboard(): List<String> {
        // Replace with real logic to compute daily leaderboard
        return listOf("Alice", "Bob", "Charlie")
    }
}