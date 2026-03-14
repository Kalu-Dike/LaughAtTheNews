package com.comacomltd.laughatthenews.ui.adapter

import android.content.Intent
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.databinding.ItemNativeAdBinding
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.NewsDetailActivity
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.google.android.gms.ads.nativead.NativeAd
import java.text.SimpleDateFormat
import java.util.*

private const val VIEW_TYPE_NEWS = 0
private const val VIEW_TYPE_NATIVE_AD = 1

class NewsAdapter(
    private val onLikeClicked: (News) -> Unit = {},
    private val onReplyClicked: (News) -> Unit = {},
    private val onEmojiClicked: (News) -> Unit = {},
    private val adsViewModel: AdsViewModel
) : ListAdapter<News, RecyclerView.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<News>() {
            override fun areItemsTheSame(oldItem: News, newItem: News) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: News, newItem: News) = oldItem == newItem
        }
    }

    override fun getItemId(position: Int) = getItem(position).id.hashCode().toLong()

    override fun getItemViewType(position: Int) =
        if (position % 5 == 0 && position != 0) VIEW_TYPE_NATIVE_AD else VIEW_TYPE_NEWS

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_NEWS) {
            val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            NewsViewHolder(binding)
        } else {
            val binding = ItemNativeAdBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            NativeAdViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is NewsViewHolder -> holder.bind(getItem(position))
            is NativeAdViewHolder -> holder.bindNativeAd()
        }
    }

    inner class NewsViewHolder(private val binding: ItemNewsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(news: News) {
            // --- Basic info ---
            binding.tvTitle.text = news.title
            binding.tvDescription.text = news.content
            binding.tvSource.text = news.sourceName
            binding.tvLikeCount.text = news.likeCount.toString()
            binding.tvReplyCount.text = news.replyCount.toString()

            // --- Controller comment & threaded replies ---
            binding.controllerCommentContainer.visibility =
                if (news.replies.isNotEmpty()) View.VISIBLE else View.GONE

            val controllerReply = news.replies.firstOrNull()
            binding.tvControllerComment.text = controllerReply?.message ?: ""
            binding.tvControllerComment.setTypeface(null, Typeface.BOLD)

            binding.secondaryRepliesContainer.removeAllViews()
            binding.repliesContainer.removeAllViews()

            val topReply = controllerReply?.replies?.maxByOrNull { it.voteCount ?: 0 }

            controllerReply?.replies?.forEach { reply ->
                binding.repliesContainer.addView(createReplyView(reply, topReply))
            }

            // --- Emoji rendering ---
            binding.emojiContainer.removeAllViews()
            news.emojiCounts.forEach { (emoji, count) ->
                val tv = TextView(binding.root.context)
                tv.text = "$emoji $count"
                tv.textSize = 14f
                tv.setPadding(8, 4, 8, 4)
                binding.emojiContainer.addView(tv)
            }

            // --- Action buttons ---
            binding.btnLike.setOnClickListener { onLikeClicked(news) }
            binding.btnReply.setOnClickListener { onReplyClicked(news) }
            binding.btnEmoji.setOnClickListener { onEmojiClicked(news) }

            // --- NewsDetailActivity launch ---
            binding.root.setOnClickListener {
                val intent = Intent(binding.root.context, NewsDetailActivity::class.java)
                intent.putExtra("newsItem", news)
                binding.root.context.startActivity(intent)
            }
        }

        private fun createReplyView(reply: Reply, topReply: Reply?): View {
            val replyBinding = ItemReplyBinding.inflate(LayoutInflater.from(binding.root.context))

            replyBinding.tvUsername.text = if (reply.isController) "Controller" else reply.username
            replyBinding.tvMessage.text = reply.message
            replyBinding.tvTimestamp.text =
                reply.timestamp?.toDate()?.let { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(it) } ?: ""

            if (reply.isController) {
                replyBinding.tvUsername.setTypeface(null, Typeface.BOLD)
                replyBinding.tvUsername.setTextColor(binding.root.context.getColor(R.color.purple_700))
            }

            if (topReply != null && reply.id == topReply.id) {
                replyBinding.replyRoot.setBackgroundResource(R.drawable.top_voted_reply_bg)
            } else {
                val levelColors = listOf(
                    R.color.white,
                    R.color.reply_level_1,
                    R.color.reply_level_2,
                    R.color.reply_level_3
                )
                val bgColor = if (reply.depth < levelColors.size) levelColors[reply.depth] else levelColors.last()
                replyBinding.replyRoot.setBackgroundColor(binding.root.context.getColor(bgColor))
            }

            val padding = 20 * reply.depth
            replyBinding.replyRoot.setPadding(padding, replyBinding.replyRoot.paddingTop, 8, 8)

            replyBinding.emojiContainer.removeAllViews()
            reply.emojiCounts.forEach { (emoji, count) ->
                val tv = TextView(binding.root.context)
                tv.text = "$emoji $count"
                tv.textSize = 13f
                tv.setPadding(6, 2, 6, 2)
                replyBinding.emojiContainer.addView(tv)
            }

            replyBinding.threadedRepliesContainer.removeAllViews()
            if (reply.replies.isNotEmpty()) {
                val toggle = TextView(binding.root.context)
                toggle.text = if (reply.isExpanded) "▼ Hide Replies" else "► Show Replies"
                toggle.setTextColor(binding.root.context.getColor(R.color.purple_700))
                toggle.setPadding(0, 4, 0, 4)
                toggle.setOnClickListener {
                    reply.isExpanded = !reply.isExpanded
                    toggle.text = if (reply.isExpanded) "▼ Hide Replies" else "► Show Replies"
                    replyBinding.threadedRepliesContainer.visibility = if (reply.isExpanded) View.VISIBLE else View.GONE
                }
                replyBinding.threadedRepliesContainer.addView(toggle)
            }

            if (reply.isExpanded) {
                reply.replies.forEach { nestedReply ->
                    replyBinding.threadedRepliesContainer.addView(createReplyView(nestedReply, topReply))
                }
            } else {
                replyBinding.threadedRepliesContainer.visibility = View.GONE
            }

            return replyBinding.root
        }
    }

    inner class NativeAdViewHolder(private val binding: ItemNativeAdBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var loadedAd: NativeAd? = null

        fun bindNativeAd() {
            if (loadedAd != null) return
            adsViewModel.loadNativeAd(binding.root.context) { nativeAd ->
                loadedAd = nativeAd
                binding.nativeAdView.headlineView = binding.adHeadline
                binding.nativeAdView.bodyView = binding.adBody
                binding.nativeAdView.callToActionView = binding.adCallToAction

                (binding.nativeAdView.headlineView as TextView).text = nativeAd.headline
                (binding.nativeAdView.bodyView as TextView).text = nativeAd.body
                (binding.nativeAdView.callToActionView as TextView).text = nativeAd.callToAction

                binding.nativeAdView.setNativeAd(nativeAd)
            }
        }
    }
}