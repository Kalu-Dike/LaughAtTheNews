package com.comacomltd.laughatthenews.data.firestore

import android.util.Log
import com.comacomltd.laughatthenews.model.Reply
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*

class FirestoreHelper {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /** ------------------------------
     *  Likes
     * ------------------------------ */
    fun addLike(newsId: String) {
        val uid = auth.currentUser?.uid ?: return
        val likeRef = firestore.collection("news").document(newsId)
            .collection("likes").document(uid)
        val newsRef = firestore.collection("news").document(newsId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(likeRef)
            if (!snapshot.exists()) {
                transaction.set(likeRef, mapOf("userId" to uid))
                transaction.update(newsRef, "likeCount", FieldValue.increment(1))
            } else {
                transaction.delete(likeRef)
                transaction.update(newsRef, "likeCount", FieldValue.increment(-1))
            }
        }.addOnFailureListener { e ->
            Log.e("FirestoreHelper", "addLike failed: ${e.message}")
        }
    }

    /** ------------------------------
     *  Emoji reactions
     * ------------------------------ */
    fun addEmoji(newsId: String, emoji: String) {
        val uid = auth.currentUser?.uid ?: return
        val emojiRef = firestore.collection("news").document(newsId)
            .collection("emojis").document(uid)
        val newsRef = firestore.collection("news").document(newsId)
        val emojiField = "emojiCounts.$emoji"

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(emojiRef)
            if (!snapshot.exists()) {
                transaction.set(emojiRef, mapOf("userId" to uid, emoji to 1))
                transaction.update(newsRef, emojiField, FieldValue.increment(1))
            } else {
                val currentCount = snapshot.getLong(emoji) ?: 0
                transaction.update(emojiRef, emoji, currentCount + 1)
                transaction.update(newsRef, emojiField, FieldValue.increment(1))
            }
        }.addOnFailureListener { e ->
            Log.e("FirestoreHelper", "addEmoji failed: ${e.message}")
        }
    }

    /** ------------------------------
     *  Add reply
     * ------------------------------ */
    fun addReply(newsId: String, reply: Reply) {
        val repliesRef = firestore.collection("news").document(newsId)
            .collection("replies").document()
        val newsRef = firestore.collection("news").document(newsId)

        firestore.runTransaction { transaction ->
            transaction.set(repliesRef, reply)
            transaction.update(newsRef, "replyCount", FieldValue.increment(1))
        }.addOnFailureListener { e ->
            Log.e("FirestoreHelper", "addReply failed: ${e.message}")
        }
    }

    /** ------------------------------
     *  Listen to replies dynamically
     * ------------------------------ */
    fun listenReplies(newsId: String, callback: (List<Reply>) -> Unit): ListenerRegistration {
        return firestore.collection("news").document(newsId)
            .collection("replies")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("FirestoreHelper", "listenReplies failed: ${e.message}")
                    return@addSnapshotListener
                }
                val replies = snapshot?.documents?.mapNotNull { it.toObject(Reply::class.java) } ?: emptyList()
                callback(replies)
            }
    }
}