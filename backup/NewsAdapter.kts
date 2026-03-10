package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.domain.model.Comment
import com.comacomltd.laughatthenews.data.repository.CommentRepository
import com.comacomltd.laughatthenews.ui.adapter.CommentAdapter
import com.comacomltd.laughatthenews.ui.dialog.CommentDialog
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Paging 3 Adapter for displaying news articles in Laugh@TheNews.
 * Fully integrates Controller comments + Top Reactions + Community Comments with live updates.
 */
class NewsAdapter(
    private val onArticleClicked: (Article) -> Unit = {},
    private val commentRepository: CommentRepository = CommentRepository()
) : PagingDataAdapter<Article, NewsAdapter.NewsViewHolder>(DiffCallback) {

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(oldItem: Article, newItem: Article): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Article, newItem: Article): Boolean =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = ItemNewsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        getItem(position)?.let { article ->
            holder.bind(article)
        }
    }

    inner class NewsViewHolder(private val binding: ItemNewsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("en", "NG"))

        fun bind(article: Article) {

            // -----------------------------
            // Basic Article Info
            // -----------------------------
            binding.newsTitle.text = article.title
            binding.newsDescription.text = article.content
            binding.newsSource.text = article.sourceName
            binding.newsDate.text = formatDate(article.publishedAt)

            // -----------------------------
            // Controller Comment Logic
            // -----------------------------
            val controllerComment = article.controllerComment
            if (!controllerComment.isNullOrEmpty()) {
                binding.controllerBadge.visibility = View.VISIBLE
                binding.controllerTitle.visibility = View.VISIBLE
                binding.controllerComment.visibility = View.VISIBLE
                binding.controllerComment.text = controllerComment
            } else {
                binding.controllerBadge.visibility = View.GONE
                binding.controllerTitle.visibility = View.GONE
                binding.controllerComment.visibility = View.GONE
            }

            // -----------------------------
            // Article Click Event
            // -----------------------------
            binding.root.setOnClickListener {
                onArticleClicked(article)
            }

            // -----------------------------
            // Community Comments Section
            // -----------------------------
            val commentRecyclerView: RecyclerView = binding.commentRecyclerView
            commentRecyclerView.layoutManager = LinearLayoutManager(binding.root.context)

            // Function to load and refresh comments
            fun loadComments() {
                CoroutineScope(Dispatchers.Main).launch {
                    try {
                        val topReactions: List<Comment> = commentRepository.getTopReactions(article.id)
                        val allComments: List<Comment> = commentRepository.getComments(article.id)
                            .filter { it !in topReactions }

                        val combinedComments = topReactions + allComments

                        commentRecyclerView.adapter = CommentAdapter(
                            articleId = article.id,
                            comments = combinedComments,
                            onLikeClicked = { comment ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    commentRepository.likeComment(article.id, comment.id)
                                    // Refresh after like
                                    loadComments()
                                }
                            },
                            refreshComments = {
                                loadComments() // refresh after reply/emoji
                            }
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            // Initial load
            loadComments()
        }

        private fun formatDate(date: Date?): String {
            return try {
                date?.let { dateFormatter.format(it) } ?: ""
            } catch (e: Exception) {
                ""
            }
        }
    }
}