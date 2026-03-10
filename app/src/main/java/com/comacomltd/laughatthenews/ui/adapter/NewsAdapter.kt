package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.ui.view.ReplyView
import java.text.SimpleDateFormat
import java.util.*

class NewsAdapter(
    private val onLikeClicked: (News) -> Unit = {},
    private val onReplyClicked: (News) -> Unit = {},
    private val onEmojiClicked: (News) -> Unit = {}
) : ListAdapter<News, NewsAdapter.NewsViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<News>() {
            override fun areItemsTheSame(oldItem: News, newItem: News) =
                oldItem.title == newItem.title && oldItem.publishedAt == newItem.publishedAt

            override fun areContentsTheSame(oldItem: News, newItem: News) = oldItem == newItem
        }
    }

    inner class NewsViewHolder(private val binding: ItemNewsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(news: News) {
            // Title, Description, Source
            binding.newsTitle.text = news.title.ifEmpty { "No Title" }
            binding.newsDescription.text = news.content.ifEmpty { "No content available." }
            binding.newsSource.text = news.sourceName.ifEmpty { "Unknown Source" }

            // Controller comment
            binding.controllerComment.visibility =
                if (news.controllerComment.isEmpty()) android.view.View.GONE
                else {
                    binding.controllerComment.text = news.controllerComment
                    android.view.View.VISIBLE
                }

            // Load image
            if (news.imageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(news.imageUrl)
                    .into(binding.ivNewsImage)
            } else {
                binding.ivNewsImage.setImageDrawable(null)
            }

            // Date formatting
            binding.newsDate.text = try {
                val timestamp = news.publishedAt ?: com.google.firebase.Timestamp.now()
                SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(timestamp.toDate())
            } catch (e: Exception) {
                "Unknown Date"
            }

            // Button listeners
            binding.btnLike.setOnClickListener { onLikeClicked(news) }
            binding.btnReply.setOnClickListener { onReplyClicked(news) }
            binding.btnEmoji.setOnClickListener { onEmojiClicked(news) }

            // Display replies
            binding.repliesContainer.removeAllViews()
            news.replies.forEach { reply ->
                val replyView = ReplyView(binding.root.context)
                replyView.setReply(reply) // Reply object with timestamp
                binding.repliesContainer.addView(replyView)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}