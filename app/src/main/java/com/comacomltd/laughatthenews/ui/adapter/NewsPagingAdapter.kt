package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.domain.model.Article
import java.text.SimpleDateFormat
import java.util.*

class NewsPagingAdapter(
    private val onArticleClicked: (Article) -> Unit = {}
) : PagingDataAdapter<Article, NewsPagingAdapter.NewsViewHolder>(DiffCallback) {

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem == newItem
            }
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
        val article = getItem(position)
        if (article != null) {
            holder.bind(article)
        }
    }

    inner class NewsViewHolder(
        private val binding: ItemNewsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val formatter = SimpleDateFormat("dd MMM yyyy", Locale("en", "NG"))

        fun bind(article: Article) {

            binding.newsTitle.text = article.title
            binding.newsDescription.text = article.description
            binding.newsSource.text = article.sourceName

            // Convert Date → String
            binding.newsDate.text = formatter.format(article.publishedAt)

            // Controller comment
            val comment = article.controllerComment
            binding.controllerComment.text = comment ?: ""
            binding.controllerComment.visibility =
                if (comment.isNullOrEmpty()) View.GONE else View.VISIBLE

            binding.root.setOnClickListener {
                onArticleClicked(article)
            }
        }
    }
}