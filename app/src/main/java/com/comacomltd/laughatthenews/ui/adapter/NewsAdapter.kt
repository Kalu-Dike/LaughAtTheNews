package com.comacomltd.laughatthenews.ui.adapter

import android.app.AlertDialog
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.view.ReplyView
import com.comacomltd.laughatthenews.data.firestore.FirestoreHelper
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.*

class NewsAdapter(
    private val onLikeClicked: (News) -> Unit = {},
    private val onReplyClicked: (News) -> Unit = {},
    private val onEmojiClicked: (News) -> Unit = {}
) : ListAdapter<News, NewsAdapter.NewsViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<News>() {
            override fun areItemsTheSame(oldItem: News, newItem: News) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: News, newItem: News) = oldItem == newItem
        }
    }

    private val firestoreHelper = FirestoreHelper()
    private val replyListeners = mutableMapOf<String, ListenerRegistration>()
    private val auth = FirebaseAuth.getInstance()

    inner class NewsViewHolder(private val binding: ItemNewsBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(news: News) {
            // News text data
            binding.newsTitle.text = news.title.ifEmpty { "No Title" }
            binding.newsDescription.text = news.content.ifEmpty { "No content available." }
            binding.newsSource.text = news.sourceName.ifEmpty { "Unknown Source" }

            // Controller comment
            binding.controllerComment.apply {
                if (news.controllerComment.isEmpty()) visibility = android.view.View.GONE
                else {
                    text = "${news.controllerComment} 😂😂😂😂😂"
                    visibility = android.view.View.VISIBLE
                }
            }

            // Image
            if (news.imageUrl.isNotEmpty()) Glide.with(binding.root.context).load(news.imageUrl).into(binding.ivNewsImage)
            else binding.ivNewsImage.setImageDrawable(null)

            // Published date
            binding.newsDate.text = news.publishedAt?.let {
                try { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(it.toDate()) }
                catch (e: Exception) { "Unknown Date" }
            } ?: "Unknown Date"

            // Counts
            binding.tvLikeCount.text = news.likeCount.toString()
            binding.tvReplyCount.text = news.replyCount.toString()

            // Emoji container
            binding.emojiContainer.removeAllViews()
            news.emojiCounts.forEach { (emoji, count) ->
                val emojiLayout = LinearLayout(binding.root.context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val emojiBtn = Button(binding.root.context).apply {
                    text = emoji
                    setOnClickListener { firestoreHelper.addEmoji(news.id, emoji) }
                }
                val countView = TextView(binding.root.context).apply {
                    text = count.toString()
                    setPadding(4, 0, 8, 0)
                }
                emojiLayout.addView(emojiBtn)
                emojiLayout.addView(countView)
                binding.emojiContainer.addView(emojiLayout)
            }

            // Like / Reply / Emoji buttons
            binding.btnLike.setOnClickListener { firestoreHelper.addLike(news.id) }
            binding.btnReply.setOnClickListener { showReplyDialog(news) }
            binding.btnEmoji.setOnClickListener { onEmojiClicked(news) }

            // Remove previous listener
            replyListeners[news.id]?.remove()

            // Listen to replies dynamically
            replyListeners[news.id] = firestoreHelper.listenReplies(news.id) { replies ->
                binding.repliesContainer.removeAllViews()

                val controllerReplies = replies.filter { it.isController }
                val userReplies = replies.filter { !it.isController }
                val sortedReplies = controllerReplies + userReplies

                sortedReplies.forEach { reply ->
                    val replyView = ReplyView(binding.root.context)
                    replyView.setReply(reply)
                    binding.repliesContainer.addView(replyView)
                }
            }
        }

        private fun showReplyDialog(news: News) {
            val input = EditText(binding.root.context)
            input.hint = "Write your comment..."

            AlertDialog.Builder(binding.root.context)
                .setTitle("Reply to News")
                .setView(input)
                .setPositiveButton("Post") { dialog, _ ->
                    val text = input.text.toString().trim()
                    if (text.isNotEmpty()) {
                        val uid = auth.currentUser?.uid ?: return@setPositiveButton
                        val username = "User" // replace with real username
                        val isController = auth.currentUser?.isEmailVerified == true
                        val reply = Reply(
                            replyId = "", // Firestore will generate
                            username = username,
                            message = text,
                            timestamp = Timestamp.now(),
                            isController = isController
                        )
                        firestoreHelper.addReply(news.id, reply)
                    }
                    dialog.dismiss()
                }
                .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun clearListeners() {
        replyListeners.values.forEach { it.remove() }
        replyListeners.clear()
    }
}