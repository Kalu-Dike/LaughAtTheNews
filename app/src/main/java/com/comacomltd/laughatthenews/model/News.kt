package com.comacomltd.laughatthenews.model

import android.os.Parcelable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.parcelize.Parcelize

@Parcelize
data class Comment(
    val userName: String = "",
    val text: String = ""
) : Parcelable

@Parcelize
data class News(
    val id: String = "",                       // Firestore document ID
    val title: String = "",
    val content: String = "",
    val sourceName: String = "",
    val controllerComment: String = "",
    val imageUrl: String = "",
    val publishedAt: Timestamp? = null,

    // Community replies
    val replies: List<Reply> = emptyList(),    // list of Reply objects

    // Live counts for UI
    val likeCount: Int = 0,                    // number of likes
    val replyCount: Int = 0,                   // number of replies
    val emojiCounts: Map<String, Int> = emptyMap(),  // dynamic emoji counts

    // Optional: basic comments for NewsDetailActivity
    val comments: List<Comment> = emptyList()
) : Parcelable {
    companion object {
        /** Convert Firestore document to News instance safely */
        fun fromSnapshot(snapshot: DocumentSnapshot): News {
            return News(
                id = snapshot.id,
                title = snapshot.getString("title") ?: "",
                content = snapshot.getString("content") ?: "",
                sourceName = snapshot.getString("sourceName") ?: "",
                controllerComment = snapshot.getString("controllerComment") ?: "",
                imageUrl = snapshot.getString("imageUrl") ?: "",
                publishedAt = snapshot.getTimestamp("publishedAt"),
                likeCount = snapshot.getLong("likeCount")?.toInt() ?: 0,
                replyCount = snapshot.getLong("replyCount")?.toInt() ?: 0,
                emojiCounts = (snapshot.get("emojiCounts") as? Map<String, Long>)
                    ?.mapValues { it.value.toInt() } ?: emptyMap()
                // replies will be loaded dynamically via FirestoreHelper
                // comments can be added later if needed
            )
        }
    }
}