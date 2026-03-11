package com.comacomltd.laughatthenews.ui.view

import android.content.Context
import android.graphics.Color
import android.media.MediaPlayer
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.getSystemService
import androidx.core.view.isVisible
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.Reply
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

class ReplyView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding: ItemReplyBinding

    init {
        orientation = VERTICAL
        binding = ItemReplyBinding.inflate(LayoutInflater.from(context), this, true)
    }

    /** Sets reply data into the UI */
    fun setReply(reply: Reply) {
        val usernameText = reply.username.ifEmpty { "Anonymous" }
        binding.tvUsername.text = usernameText
        binding.tvMessage.text = reply.message
        binding.tvTimestamp.text = formatTimestamp(reply.timestamp)
        binding.emojiContainer.removeAllViews()

        if (reply.isController) {
            binding.root.setBackgroundColor(Color.parseColor("#FFF9C4"))
            binding.tvUsername.text = "$usernameText [Controller]"
            binding.tvMessage.setTextColor(Color.parseColor("#FF6F00"))
            addLaughingEmojis()
            vibratePhone()
            // playLaughSound() // optional
        } else {
            binding.root.setBackgroundColor(Color.TRANSPARENT)
            binding.tvMessage.setTextColor(Color.BLACK)
        }
    }

    private fun addLaughingEmojis() {
        val emojiText = "😂"
        for (i in 1..5) {
            val emojiView = TextView(context).apply {
                text = emojiText
                textSize = 16f
                alpha = 0f
                scaleX = 0.5f
                scaleY = 0.5f
            }
            binding.emojiContainer.addView(emojiView)
            emojiView.animate()
                .alpha(1f)
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .setStartDelay(i * 150L)
                .setDuration(300)
                .withEndAction {
                    emojiView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(200)
                        .start()
                }.start()
        }
        binding.emojiContainer.isVisible = true
    }

    private fun vibratePhone() {
        val vibrator = context.getSystemService<Vibrator>()
        vibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun playLaughSound() {
        try {
            val mediaPlayer = MediaPlayer.create(context, R.raw.laugh_sound)
            mediaPlayer.start()
            mediaPlayer.setOnCompletionListener { it.release() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        return try {
            timestamp?.toDate()?.let {
                SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(it)
            } ?: "Unknown time"
        } catch (e: Exception) {
            "Unknown time"
        }
    }
}