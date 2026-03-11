package com.comacomltd.laughatthenews.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ActivityMainBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.ui.dialog.ReplyDialog
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.LoadAdError
import pl.droidsonroids.gif.GifDrawable
import java.io.IOException

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var newsAdapter: NewsAdapter
    private val db = FirebaseFirestore.getInstance()
    private val adsViewModel: AdsViewModel by viewModels()
    private val replyListeners = mutableMapOf<String, ListenerRegistration>()

    private var interstitialAd: InterstitialAd? = null
    private var userActionCount = 0
    private val INTERSTITIAL_TRIGGER = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGif()
        setupRecyclerView()
        setupSwipeRefresh()
        fetchNewsRealtime()

        adsViewModel.loadBanner()
        loadInterstitialAd()
    }

    private fun setupGif() {
        try {
            val gifDrawable = GifDrawable(resources.openRawResource(R.raw.laughing_animation))
            binding.gifImageView.setImageDrawable(gifDrawable)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(
            onLikeClicked = { news -> handleLike(news) },
            onReplyClicked = { news -> showReplyDialog(news) },
            onEmojiClicked = { news -> showEmojiDialog(news) },
            adsViewModel = adsViewModel
        )

        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            fetchNewsRealtime()
        }
    }

    private fun fetchNewsRealtime() {
        binding.gifImageView.visibility = android.view.View.VISIBLE

        db.collection("news")
            .orderBy("publishedAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Realtime fetch failed", error)
                    binding.gifImageView.visibility = android.view.View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    return@addSnapshotListener
                }

                snapshot?.let {
                    val newsList = it.documents.mapNotNull { doc ->
                        val news = doc.toObject(News::class.java)
                        news?.copy(
                            id = doc.id,
                            title = news.title.ifEmpty { "No Title" },
                            content = news.content.ifEmpty { "No content available." },
                            sourceName = news.sourceName.ifEmpty { "Unknown Source" },
                            publishedAt = news.publishedAt ?: Timestamp.now()
                        )
                    }

                    newsAdapter.submitList(newsList)
                    newsList.forEach { attachReplyListener(it.id) }

                    binding.gifImageView.visibility = android.view.View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }
            }
    }

    private fun attachReplyListener(newsId: String) {
        replyListeners[newsId]?.remove()

        val listener = db.collection("news")
            .document(newsId)
            .collection("replies")
            .orderBy("timestamp")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val replies = snapshots.documents.mapNotNull { it.toObject(Reply::class.java) }
                val position = newsAdapter.currentList.indexOfFirst { it.id == newsId }

                if (position != -1) {
                    val news = newsAdapter.currentList[position]
                    val updatedNews = news.copy(replies = replies)
                    newsAdapter.submitList(newsAdapter.currentList.toMutableList().apply {
                        set(position, updatedNews)
                    })
                }
            }

        replyListeners[newsId] = listener
    }

    private fun handleLike(news: News) {
        db.collection("news").document(news.id)
            .update("likeCount", FieldValue.increment(1))
        Toast.makeText(this, "Liked: ${news.title}", Toast.LENGTH_SHORT).show()
        handleUserAction()
    }

    private fun showReplyDialog(news: News) {
        val dialog = ReplyDialog(this) { reply ->
            val username = SessionManager.getUserName() ?: "User"
            val replyWithTimestamp = reply.copy(
                username = username,
                timestamp = Timestamp.now()
            )

            val newsRef = db.collection("news").document(news.id)
            newsRef.collection("replies").add(replyWithTimestamp)
                .addOnSuccessListener {
                    newsRef.update("replyCount", FieldValue.increment(1))
                    Toast.makeText(this, "Reply sent!", Toast.LENGTH_SHORT).show()
                    handleUserAction()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to send reply.", Toast.LENGTH_SHORT).show()
                }
        }
        dialog.show()
    }

    private fun showEmojiDialog(news: News) {
        val emojis = listOf("😂", "😍", "👍", "😮", "😢")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("React with emoji")
        builder.setItems(emojis.toTypedArray()) { _, which ->
            val selectedEmoji = emojis[which]
            val newsRef = db.collection("news").document(news.id)
            newsRef.update("emojiCounts.$selectedEmoji", FieldValue.increment(1))
                .addOnSuccessListener {
                    Toast.makeText(this, "Reacted with $selectedEmoji", Toast.LENGTH_SHORT).show()
                    handleUserAction()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to react", Toast.LENGTH_SHORT).show()
                }
        }
        builder.show()
    }

    private fun handleUserAction() {
        userActionCount++
        if (userActionCount >= INTERSTITIAL_TRIGGER) {
            showInterstitialAd()
            userActionCount = 0
        }
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            "ca-app-pub-3940256099942544/1033173712", // Test Interstitial ID
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun showInterstitialAd() {
        interstitialAd?.show(this)
        loadInterstitialAd()
    }

    override fun onDestroy() {
        super.onDestroy()
        replyListeners.values.forEach { it.remove() }
        replyListeners.clear()
        binding.bannerAdView.destroy()
    }

    override fun onPause() {
        binding.bannerAdView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.bannerAdView.resume()
    }
}