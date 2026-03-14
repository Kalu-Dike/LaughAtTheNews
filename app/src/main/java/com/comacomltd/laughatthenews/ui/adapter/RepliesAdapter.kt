package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.databinding.ItemThreadReplyBinding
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

            renderEmojiReactions(reply)

            renderNestedReplies(reply, 1)

            binding.root.setOnClickListener {
                onReplyClicked(reply)
            }
        }

        private fun renderEmojiReactions(reply: Reply) {

            binding.emojiContainer.removeAllViews()

            val emojiMap: Map<String, Int> = reply.emojiCounts ?: emptyMap()

            emojiMap.forEach { (emoji, count) ->

                val tv = TextView(binding.root.context)

                tv.text = "$emoji $count"
                tv.textSize = 13f
                tv.setPadding(6, 2, 6, 2)

                binding.emojiContainer.addView(tv)
            }
        }

        private fun renderNestedReplies(reply: Reply, depth: Int) {

            binding.threadedRepliesContainer.removeAllViews()

            reply.replies.forEach { nestedReply ->

                val nestedBinding = ItemThreadReplyBinding.inflate(
                    LayoutInflater.from(binding.root.context),
                    binding.threadedRepliesContainer,
                    false
                )

                nestedBinding.threadUsername.text = nestedReply.username
                nestedBinding.threadMessage.text = nestedReply.message

                val indent = depth * 32

                nestedBinding.root.setPadding(indent, 4, 4, 4)

                binding.threadedRepliesContainer.addView(nestedBinding.root)

                if (nestedReply.replies.isNotEmpty()) {
                    renderChildReplies(nestedReply, depth + 1)
                }
            }
        }

        private fun renderChildReplies(reply: Reply, depth: Int) {

            reply.replies.forEach { child ->

                val childBinding = ItemThreadReplyBinding.inflate(
                    LayoutInflater.from(binding.root.context),
                    binding.threadedRepliesContainer,
                    false
                )

                childBinding.threadUsername.text = child.username
                childBinding.threadMessage.text = child.message

                val indent = depth * 32

                childBinding.root.setPadding(indent, 4, 4, 4)

                binding.threadedRepliesContainer.addView(childBinding.root)

                if (child.replies.isNotEmpty()) {
                    renderChildReplies(child, depth + 1)
                }
            }
        }
    }
}