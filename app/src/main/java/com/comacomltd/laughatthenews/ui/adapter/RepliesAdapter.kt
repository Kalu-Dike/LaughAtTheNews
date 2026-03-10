package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.NewsReply

class RepliesAdapter(
    private val onReplyClicked: (NewsReply) -> Unit = {}
) : ListAdapter<NewsReply, RepliesAdapter.ReplyViewHolder>(DiffCallback) {

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<NewsReply>() {
            override fun areItemsTheSame(oldItem: NewsReply, newItem: NewsReply) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: NewsReply, newItem: NewsReply) =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReplyViewHolder {
        val binding = ItemReplyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReplyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReplyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReplyViewHolder(private val binding: ItemReplyBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(reply: NewsReply) {
            binding.tvMessage.text = reply.content
            binding.tvUsername.text = reply.username  // <-- corrected line

            binding.root.setOnClickListener {
                onReplyClicked(reply)
            }
        }
    }
}