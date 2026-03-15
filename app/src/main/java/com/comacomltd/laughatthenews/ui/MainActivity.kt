package com.comacomltd.laughatthenews.ui

import android.content.Intent
import android.os.Bundle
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
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.*
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSwipeRefresh()

        fetchNewsPage()

        adsViewModel.loadBanner()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {

        newsAdapter = NewsAdapter(
            onLikeClicked = { news -> handleLike(news) },
            onReplyClicked = { news -> showReplyDialog(news) },
            onEmojiClicked = { news -> },
            adsViewModel = adsViewModel
        )

        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            lastVisibleDocument = null
            newsAdapter.submitList(emptyList())
            fetchNewsPage()
        }
    }

    private fun fetchNewsPage() {

        if (isLoading) return

        isLoading = true

        var query: Query = db.collection("news")
            .limit(PAGE_SIZE.toLong())

        lastVisibleDocument?.let {
            query = query.startAfter(it)
        }

        query.get()
            .addOnSuccessListener { snapshot ->

                if (!snapshot.isEmpty) {

                    lastVisibleDocument =
                        snapshot.documents.last()

                    val newsList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(News::class.java)?.copy(id = doc.id)
                    }

                    val updatedList =
                        newsAdapter.currentList.toMutableList()

                    updatedList.addAll(newsList)

                    newsAdapter.submitList(updatedList)
                }

                isLoading = false
                binding.swipeRefresh.isRefreshing = false
            }
            .addOnFailureListener { e ->

                Toast.makeText(
                    this,
                    "Failed to load news: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                isLoading = false
                binding.swipeRefresh.isRefreshing = false
            }
    }

    private fun handleLike(news: News) {
        db.collection("news")
            .document(news.id)
            .update("likeCount", FieldValue.increment(1))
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
        }

        dialog.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        replyListeners.values.forEach { it.remove() }
        replyListeners.clear()
    }
}