package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.Reply

class RepliesAdapter(
    private val onReplyClicked: (Reply) -> Unit = {}
) : ListAdapter<Reply, RepliesAdapter.ReplyViewHolder>(DiffCallback) {

    companion object {

        private val DiffCallback = object : DiffUtil.ItemCallback<Reply>() {

            override fun areItemsTheSame(oldItem: Reply, newItem: Reply) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Reply, newItem: Reply) =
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

    inner class ReplyViewHolder(
        private val binding: ItemReplyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(reply: Reply) {

            binding.tvUsername.text = reply.username
            binding.tvMessage.text = reply.message

            binding.emojiContainer.removeAllViews()

            (reply.emojiCounts ?: emptyMap()).forEach { (emoji: String, count: Long) ->

                val tv = TextView(binding.root.context)
                tv.text = "$emoji $count"
                tv.textSize = 13f
                tv.setPadding(6, 2, 6, 2)

                binding.emojiContainer.addView(tv)
            }

            binding.threadedRepliesContainer.removeAllViews()

            reply.replies.forEach { nestedReply ->

                val nestedView = TextView(binding.root.context)
                nestedView.text = "${nestedReply.username}: ${nestedReply.message}"
                nestedView.setPadding(32, 4, 4, 4)
                nestedView.textSize = 13f

                binding.threadedRepliesContainer.addView(nestedView)
            }

            binding.root.setOnClickListener {
                onReplyClicked(reply)
            }
        }
    }
}