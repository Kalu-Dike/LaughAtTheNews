package com.comacomltd.laughatthenews.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Reply(
    var id: String = "",
    var username: String = "",
    var message: String = "",
    var timestamp: Timestamp? = null,
    var isController: Boolean = false,
    var parentReplyId: String? = null,
    var replies: MutableList<Reply> = mutableListOf(),
    var emojiCounts: MutableMap<String, Long> = mutableMapOf(),
    var depth: Int = 0,           // for indentation
    var isExpanded: Boolean = true, // for collapsible threads
    var voteCount: Int = 0        // for top-voted highlighting
) {
    val isControllerParent: Boolean
        get() = isController && (parentReplyId.isNullOrEmpty())

    companion object {
        fun fromSnapshot(snapshot: DocumentSnapshot): Reply {

            val emojiMap = snapshot.get("emojiCounts") as? Map<String, Long> ?: emptyMap()
            val depthValue = snapshot.getLong("depth")?.toInt() ?: 0
            val expandedValue = snapshot.getBoolean("isExpanded") ?: true
            val voteValue = snapshot.getLong("voteCount")?.toInt() ?: 0

            return Reply(
                id = snapshot.id,
                username = snapshot.getString("username") ?: "",
                message = snapshot.getString("message") ?: "",
                timestamp = snapshot.getTimestamp("timestamp"),
                isController = snapshot.getBoolean("isController") ?: false,
                parentReplyId = snapshot.getString("parentReplyId"),
                emojiCounts = emojiMap.toMutableMap(),
                depth = depthValue,
                isExpanded = expandedValue,
                voteCount = voteValue
            )
        }
    }
}