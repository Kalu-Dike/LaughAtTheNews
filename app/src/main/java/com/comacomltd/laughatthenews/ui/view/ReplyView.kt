package com.comacomltd.laughatthenews.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.Reply
import java.text.SimpleDateFormat
import java.util.*

class ReplyView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding: ItemReplyBinding

    init {
        orientation = VERTICAL
        // ✅ Correct LayoutInflater import
        binding = ItemReplyBinding.inflate(LayoutInflater.from(context), this, true)
    }

    fun setReply(reply: Reply) {
        binding.tvUsername.text = reply.userName.ifEmpty { "Anonymous" }
        binding.tvMessage.text = reply.message
        binding.tvTimestamp.text = reply.timestamp?.let {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(it.toDate())
        } ?: "Unknown time"
    }
}