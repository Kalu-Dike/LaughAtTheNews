package com.comacomltd.laughatthenews.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ActivityMainBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.ui.dialog.ReplyDialog
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.*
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

    private var lastVisibleDocument: DocumentSnapshot? = null
    private var isLoading = false
    private val PAGE_SIZE = 10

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
        fetchNewsPage()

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

        val layoutManager = LinearLayoutManager(this)

        newsAdapter = NewsAdapter(
            onLikeClicked = { news -> handleLike(news) },
            onReplyClicked = { news -> showReplyDialog(news) },
            onEmojiClicked = { news -> showEmojiDialog(news) },
            adsViewModel = adsViewModel
        )

        binding.newsRecyclerView.apply {
            this.layoutManager = layoutManager
            adapter = newsAdapter
        }

        binding.newsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {

                super.onScrolled(recyclerView, dx, dy)

                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                if (!isLoading && lastVisibleItem >= totalItemCount - 3) {
                    fetchNewsPage()
                }
            }
        })
    }

    private fun setupSwipeRefresh() {

        binding.swipeRefresh.setOnRefreshListener {

            lastVisibleDocument = null
            newsAdapter.submitList(emptyList())
            removeAllReplyListeners()
            fetchNewsPage()
        }
    }

    /** PAGINATED NEWS LOADING **/
    private fun fetchNewsPage() {

        if (isLoading) return

        isLoading = true
        binding.gifImageView.visibility = android.view.View.VISIBLE

        var query: Query = db.collection("news")
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .limit(PAGE_SIZE.toLong())

        lastVisibleDocument?.let { query = query.startAfter(it) }

        query.get()
            .addOnSuccessListener { snapshot ->

                if (!snapshot.isEmpty) {

                    lastVisibleDocument = snapshot.documents.last()

                    val newsList = snapshot.documents.mapNotNull { doc ->

                        val news = doc.toObject(News::class.java)

                        news?.copy(
                            id = doc.id,
                            title = news.title.ifEmpty { "No Title" },
                            content = news.content.ifEmpty { "No content available." },
                            sourceName = news.sourceName.ifEmpty { "Unknown Source" },
                            publishedAt = news.publishedAt ?: Timestamp.now()
                        )
                    }

                    val updatedList = newsAdapter.currentList.toMutableList()
                    updatedList.addAll(newsList)

                    newsAdapter.submitList(updatedList)

                    newsList.forEach { attachReplyListener(it.id) }
                }

                binding.gifImageView.visibility = android.view.View.GONE
                binding.swipeRefresh.isRefreshing = false
                isLoading = false
            }

            .addOnFailureListener { error ->

                Log.e("Firestore", "Pagination fetch failed", error)

                binding.gifImageView.visibility = android.view.View.GONE
                binding.swipeRefresh.isRefreshing = false
                isLoading = false
            }
    }

    /** REPLY LISTENERS WITH DEPTH **/
    private fun attachReplyListener(newsId: String) {

        replyListeners[newsId]?.remove()

        val listener = db.collection("news").document(newsId)
            .collection("replies")
            .orderBy("timestamp")
            .addSnapshotListener { snapshots, error ->

                if (error != null || snapshots == null) return@addSnapshotListener

                val allReplies = snapshots.documents.mapNotNull {
                    Reply.fromSnapshot(it)
                }

                val controllerReply = allReplies.find { it.isControllerParent }

                val threadedReplies = mutableListOf<Reply>()

                controllerReply?.let {
                    it.depth = 0
                    it.replies = buildReplyTree(it, allReplies, 1)
                    threadedReplies.add(it)
                }

                val position = newsAdapter.currentList.indexOfFirst { it.id == newsId }

                if (position != -1) {

                    val news = newsAdapter.currentList[position]

                    val updatedNews = news.copy(
                        replies = threadedReplies
                    )

                    newsAdapter.submitList(
                        newsAdapter.currentList.toMutableList().apply {
                            set(position, updatedNews)
                        }
                    )
                }
            }

        replyListeners[newsId] = listener
    }

    private fun buildReplyTree(parent: Reply, allReplies: List<Reply>, currentDepth: Int = 1): MutableList<Reply> {

        val children = allReplies
            .filter { it.parentReplyId == parent.id }
            .sortedBy { it.timestamp } // oldest first
            .toMutableList()

        children.forEach {
            it.depth = currentDepth
            it.replies = buildReplyTree(it, allReplies, currentDepth + 1)
        }

        return children
    }

    private fun removeAllReplyListeners() {

        replyListeners.values.forEach { it.remove() }
        replyListeners.clear()
    }

    /** USER INTERACTIONS **/

    private fun handleLike(news: News) {

        db.collection("news").document(news.id)
            .update("likeCount", FieldValue.increment(1))

        Toast.makeText(this, "Liked: ${news.title}", Toast.LENGTH_SHORT).show()

        handleUserAction()
    }

    private fun showReplyDialog(news: News) {

        val dialog = ReplyDialog(this, "") { reply ->

            val username = SessionManager.getUserName() ?: "User"

            val replyWithTimestamp = reply.copy(
                username = username,
                timestamp = Timestamp.now(),
                parentReplyId = reply.parentReplyId
            )

            val newsRef = db.collection("news").document(news.id)

            newsRef.collection("replies")
                .add(replyWithTimestamp)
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

            newsRef.update(
                "emojiCounts.$selectedEmoji",
                FieldValue.increment(1)
            )
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Reacted with $selectedEmoji",
                        Toast.LENGTH_SHORT
                    ).show()

                    handleUserAction()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        this,
                        "Failed to react",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

        builder.show()
    }

    /** ADS **/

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
            "ca-app-pub-3940256099942544/1033173712",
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

        removeAllReplyListeners()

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