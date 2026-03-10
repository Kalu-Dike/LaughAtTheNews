package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.domain.model.Comment
import com.comacomltd.laughatthenews.ui.dialog.CommentDialog

/**
 * Adapter for displaying comments under each news article.
 * Shows Top Reactions and supports Like / Reply / Emoji buttons.
 */
class CommentAdapter(
    private val articleId: String, // Needed to open CommentDialog
    private val comments: List<Comment>,
    private val onLikeClicked: (Comment) -> Unit = {},
    private val refreshComments: () -> Unit = {} // Callback after posting reply/emoji
) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.commentUsername)
        val text: TextView = view.findViewById(R.id.commentText)
        val likeButton: ImageButton = view.findViewById(R.id.commentLike)
        val replyButton: ImageButton = view.findViewById(R.id.commentReply)
        val emojiButton: ImageButton = view.findViewById(R.id.commentEmoji)
        val likeCount: TextView = view.findViewById(R.id.commentLikeCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]

        // Bind basic info
        holder.username.text = comment.username
        holder.text.text = comment.text
        holder.likeCount.text = comment.likes.toString()

        // Top Reaction Highlight (optional styling)
        if (position < 3) {
            holder.text.setTypeface(null, android.graphics.Typeface.BOLD)
        } else {
            holder.text.setTypeface(null, android.graphics.Typeface.NORMAL)
        }

        // Button click listeners
        holder.likeButton.setOnClickListener { onLikeClicked(comment) }

        holder.replyButton.setOnClickListener {
            CommentDialog(
                context = holder.itemView.context,
                articleId = articleId,
                parentComment = comment,
                onCommentPosted = {
                    refreshComments() // refresh after reply is posted
                }
            ).show()
        }

        holder.emojiButton.setOnClickListener {
            CommentDialog(
                context = holder.itemView.context,
                articleId = articleId,
                parentComment = comment,
                onCommentPosted = {
                    refreshComments() // refresh after emoji comment
                }
            ).show()
        }
    }

    override fun getItemCount(): Int = comments.size
}