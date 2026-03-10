package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemControllerCommentBinding
import com.comacomltd.laughatthenews.model.ControllerComment

class ControllerCommentsAdapter(
    private val onCommentClicked: (ControllerComment) -> Unit = {}
) : ListAdapter<ControllerComment, ControllerCommentsAdapter.CommentViewHolder>(DiffCallback) {

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<ControllerComment>() {
            override fun areItemsTheSame(
                oldItem: ControllerComment,
                newItem: ControllerComment
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: ControllerComment,
                newItem: ControllerComment
            ): Boolean = oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemControllerCommentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CommentViewHolder(private val binding: ItemControllerCommentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(comment: ControllerComment) {
            binding.commentText.text = comment.text
            binding.commentUsername.text = comment.username

            binding.root.setOnClickListener {
                onCommentClicked(comment)
            }
        }
    }
}