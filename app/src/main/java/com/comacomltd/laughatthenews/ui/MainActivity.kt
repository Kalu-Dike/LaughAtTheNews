package com.comacomltd.laughatthenews.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ActivityMainBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.ui.dialog.ReplyDialog
import com.comacomltd.laughatthenews.ui.controller.ControllerSignInActivity
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.*
import com.google.firebase.auth.FirebaseAuth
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

    private lateinit var auth: FirebaseAuth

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

        auth = FirebaseAuth.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, ControllerSignInActivity::class.java))
            finish()
            return
        }

        setupGif()
        setupRecyclerView()
        setupSwipeRefresh()
        fetchNewsPage()

        adsViewModel.loadBanner()
        loadInterstitialAd()
    }

    // CREATE MENU
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // HANDLE MENU CLICK
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {

            R.id.action_logout -> {

                FirebaseAuth.getInstance().signOut()

                Toast.makeText(
                    this,
                    "Logged out successfully",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(
                    Intent(this, ControllerSignInActivity::class.java)
                )

                finish()

                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupGif() {
        try {
            val gifDrawable =
                GifDrawable(resources.openRawResource(R.raw.laughing_animation))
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

        binding.newsRecyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {

            override fun onScrolled(
                recyclerView: RecyclerView,
                dx: Int,
                dy: Int
            ) {
                super.onScrolled(recyclerView, dx, dy)

                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem =
                    layoutManager.findLastVisibleItemPosition()

                if (!isLoading &&
                    lastVisibleItem >= totalItemCount - 3
                ) {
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

                    lastVisibleDocument =
                        snapshot.documents.last()

                    val newsList = snapshot.documents.mapNotNull { doc ->
                        val news =
                            doc.toObject(News::class.java)

                        news?.copy(id = doc.id)
                    }

                    val updatedList =
                        newsAdapter.currentList.toMutableList()

                    updatedList.addAll(newsList)

                    newsAdapter.submitList(updatedList)

                    newsList.forEach {
                        attachReplyListener(it.id)
                    }
                }

                binding.gifImageView.visibility =
                    android.view.View.GONE
                binding.swipeRefresh.isRefreshing = false
                isLoading = false
            }
            .addOnFailureListener {
                binding.gifImageView.visibility =
                    android.view.View.GONE
                binding.swipeRefresh.isRefreshing = false
                isLoading = false
            }
    }

    private fun attachReplyListener(newsId: String) {
        replyListeners[newsId]?.remove()

        val listener = db.collection("news")
            .document(newsId)
            .collection("replies")
            .addSnapshotListener { snapshots, error ->

                if (error != null || snapshots == null) return@addSnapshotListener

                val replies =
                    snapshots.documents.mapNotNull {
                        Reply.fromSnapshot(it)
                    }

                val position =
                    newsAdapter.currentList.indexOfFirst {
                        it.id == newsId
                    }

                if (position != -1) {

                    val news =
                        newsAdapter.currentList[position]

                    val updatedNews =
                        news.copy(replies = replies)

                    newsAdapter.submitList(
                        newsAdapter.currentList.toMutableList()
                            .apply {
                                set(position, updatedNews)
                            }
                    )
                }
            }

        replyListeners[newsId] = listener
    }

    private fun removeAllReplyListeners() {
        replyListeners.values.forEach { it.remove() }
        replyListeners.clear()
    }

    private fun handleLike(news: News) {
        db.collection("news")
            .document(news.id)
            .update("likeCount", FieldValue.increment(1))

        handleUserAction()
    }

    private fun showReplyDialog(news: News) {
        val dialog = ReplyDialog(this, "") { reply ->
            val username =
                SessionManager.getUserName() ?: "User"

            val replyWithTimestamp =
                reply.copy(
                    username = username,
                    timestamp = Timestamp.now()
                )

            db.collection("news")
                .document(news.id)
                .collection("replies")
                .add(replyWithTimestamp)

            handleUserAction()
        }

        dialog.show()
    }

    private fun showEmojiDialog(news: News) {

        val emojis = listOf("😂", "😍", "👍", "😮", "😢")

        val builder =
            androidx.appcompat.app.AlertDialog.Builder(this)

        builder.setItems(emojis.toTypedArray()) { _, which ->

            val selected = emojis[which]

            db.collection("news")
                .document(news.id)
                .update(
                    "emojiCounts.$selected",
                    FieldValue.increment(1)
                )

            handleUserAction()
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
            "ca-app-pub-3940256099942544/1033173712",
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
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
    }
}