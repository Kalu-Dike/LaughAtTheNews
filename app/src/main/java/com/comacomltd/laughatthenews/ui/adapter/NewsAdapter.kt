package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.databinding.ItemNewsBinding
import com.comacomltd.laughatthenews.databinding.ItemNativeAdBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.google.android.gms.ads.nativead.NativeAd

private const val VIEW_TYPE_NEWS = 0
private const val VIEW_TYPE_NATIVE_AD = 1

class NewsAdapter(
    private val onLikeClicked: (News) -> Unit = {},
    private val onReplyClicked: (News) -> Unit = {},
    private val onEmojiClicked: (News) -> Unit = {},
    private val adsViewModel: AdsViewModel
) : ListAdapter<News, RecyclerView.ViewHolder>(DIFF_CALLBACK) {

    init {
        setHasStableIds(true)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<News>() {

            override fun areItemsTheSame(oldItem: News, newItem: News): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: News, newItem: News): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun getItemId(position: Int): Long {
        val item = getItem(position)
        return item.id.hashCode().toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return if (position % 5 == 0 && position != 0) {
            VIEW_TYPE_NATIVE_AD
        } else {
            VIEW_TYPE_NEWS
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return if (viewType == VIEW_TYPE_NEWS) {

            val binding = ItemNewsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

            NewsViewHolder(binding)

        } else {

            val binding = ItemNativeAdBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

            NativeAdViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (holder) {

            is NewsViewHolder -> {
                val news = getItem(position)
                holder.bind(news)
            }

            is NativeAdViewHolder -> {
                holder.bindNativeAd()
            }
        }
    }

    inner class NewsViewHolder(
        private val binding: ItemNewsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(news: News) {

            binding.newsTitle.text = news.title
            binding.newsDescription.text = news.content
            binding.newsSource.text = news.sourceName

            binding.tvLikeCount.text = news.likeCount.toString()
            binding.tvReplyCount.text = news.replyCount.toString()

            binding.btnLike.setOnClickListener {
                onLikeClicked(news)
            }

            binding.btnReply.setOnClickListener {
                onReplyClicked(news)
            }

            binding.btnEmoji.setOnClickListener {
                onEmojiClicked(news)
            }
        }
    }

    inner class NativeAdViewHolder(
        private val binding: ItemNativeAdBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var loadedAd: NativeAd? = null

        fun bindNativeAd() {

            if (loadedAd != null) {
                return
            }

            adsViewModel.loadNativeAd(binding.root.context) { nativeAd: NativeAd ->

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