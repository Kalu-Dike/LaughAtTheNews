package com.comacomltd.laughatthenews.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.domain.model.Comment
import com.comacomltd.laughatthenews.data.repository.CommentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Dialog for adding a reply or emoji to a comment.
 */
class CommentDialog(
    context: Context,
    private val articleId: String,
    private val parentComment: Comment? = null,
    private val commentRepository: CommentRepository = CommentRepository(),
    private val onCommentPosted: () -> Unit = {}
) : Dialog(context) {

    private lateinit var commentEditText: EditText
    private lateinit var postButton: Button
    private lateinit var emojiButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val view = layoutInflater.inflate(R.layout.dialog_comment, null)
        setContentView(view)

        commentEditText = view.findViewById(R.id.commentEditText)
        postButton = view.findViewById(R.id.postButton)
        emojiButton = view.findViewById(R.id.emojiButton)

        // Post button click
        postButton.setOnClickListener {
            val text = commentEditText.text.toString().trim()
            if (text.isNotEmpty()) {
                postComment(text)
            } else {
                Toast.makeText(context, "Please enter a comment", Toast.LENGTH_SHORT).show()
            }
        }

        // Emoji button click (for demonstration, add a smile emoji)
        emojiButton.setOnClickListener {
            val current = commentEditText.text.toString()
            commentEditText.setText("$current 😂")
            commentEditText.setSelection(commentEditText.text.length)
        }
    }

    private fun postComment(text: String) {
        val newComment = Comment(
            articleId = articleId,
            userId = "USER_ID_PLACEHOLDER", // replace with actual userId
            username = "Anonymous", // replace with actual username
            text = text,
            parentCommentId = parentComment?.id
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                commentRepository.postComment(newComment)
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Comment posted!", Toast.LENGTH_SHORT).show()
                    onCommentPosted()
                    dismiss()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Failed to post comment", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}