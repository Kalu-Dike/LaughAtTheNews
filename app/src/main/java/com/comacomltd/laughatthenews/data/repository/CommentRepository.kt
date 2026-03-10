package com.comacomltd.laughatthenews.data.repository

import com.comacomltd.laughatthenews.domain.model.Comment
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

class CommentRepository {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Post a new comment
     */
    suspend fun postComment(comment: Comment) {
        val commentId = firestore.collection("temp").document().id

        val newComment = comment.copy(
            id = commentId,
            createdAt = Date()
        )

        firestore
            .collection("articles")
            .document(comment.articleId)
            .collection("comments")
            .document(commentId)
            .set(newComment)
            .await()
    }

    /**
     * Fetch comments for an article
     */
    suspend fun getComments(articleId: String): List<Comment> {

        val snapshot = firestore
            .collection("articles")
            .document(articleId)
            .collection("comments")
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            it.toObject(Comment::class.java)
        }
    }

    /**
     * Get Top Reactions (Top 3 by likes)
     */
    suspend fun getTopReactions(articleId: String): List<Comment> {

        val snapshot = firestore
            .collection("articles")
            .document(articleId)
            .collection("comments")
            .orderBy("likes", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(3)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            it.toObject(Comment::class.java)
        }
    }

    /**
     * Like a comment
     */
    suspend fun likeComment(articleId: String, commentId: String) {

        val commentRef = firestore
            .collection("articles")
            .document(articleId)
            .collection("comments")
            .document(commentId)

        firestore.runTransaction { transaction ->

            val snapshot = transaction.get(commentRef)
            val currentLikes = snapshot.getLong("likes") ?: 0

            transaction.update(commentRef, "likes", currentLikes + 1)
        }.await()
    }
}