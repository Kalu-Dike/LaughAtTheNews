package com.comacomltd.laughatthenews.model

import android.os.Parcelable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.parcelize.Parcelize

@Parcelize
data class Reply(
    var id: String = "",
    var newsId: String = "",                 // NEW: to link reply to news
    var username: String = "",
    var message: String = "",
    var timestamp: Timestamp? = null,
    var isController: Boolean = false,
    var parentReplyId: String? = null,
    var replies: MutableList<Reply> = mutableListOf(),
    var emojiCounts: MutableMap<String, Int> = mutableMapOf(),
    var depth: Int = 0,                      // for indentation
    var isExpanded: Boolean = true,          // for collapsible threads
    var voteCount: Int = 0                   // for top-voted highlighting
) : Parcelable {

    val isControllerParent: Boolean
        get() = isController && parentReplyId.isNullOrEmpty()

    companion object {
        fun fromSnapshot(snapshot: DocumentSnapshot): Reply {

            // Load emojiCounts safely
            val rawEmojiMap = snapshot.get("emojiCounts") as? Map<String, Long> ?: emptyMap()
            val emojiMap = rawEmojiMap.mapValues { it.value.toInt() }.toMutableMap()

            val depthValue = snapshot.getLong("depth")?.toInt() ?: 0
            val expandedValue = snapshot.getBoolean("isExpanded") ?: true
            val voteValue = snapshot.getLong("voteCount")?.toInt() ?: 0

            return Reply(
                id = snapshot.id,
                newsId = snapshot.getString("newsId") ?: "",   // NEW
                username = snapshot.getString("username") ?: "",
                message = snapshot.getString("message") ?: "",
                timestamp = snapshot.getTimestamp("timestamp"),
                isController = snapshot.getBoolean("isController") ?: false,
                parentReplyId = snapshot.getString("parentReplyId"),
                emojiCounts = emojiMap,
                depth = depthValue,
                isExpanded = expandedValue,
                voteCount = voteValue
            )
        }
    }
}