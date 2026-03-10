package com.comacomltd.laughatthenews.ui

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.databinding.ActivityMainBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ktx.toObject
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels
import com.google.firebase.Timestamp

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var newsAdapter: NewsAdapter
    private val db = FirebaseFirestore.getInstance()
    private val adsViewModel: AdsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSwipeRefresh()
        fetchNews()

        // Load banner ad on startup
        adsViewModel.loadBanner()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            fetchNews()
        }
    }

    private fun fetchNews() {
        db.collection("news")
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("Firestore", "Listen failed.", e)
                    binding.swipeRefreshLayout.isRefreshing = false
                    return@addSnapshotListener
                }

                val newsList = mutableListOf<News>()
                snapshots?.forEach { doc: DocumentSnapshot ->
                    try {
                        val title = doc.getString("title") ?: "No Title"
                        val content = doc.getString("content") ?: ""
                        val source = doc.getString("SourceName") ?: "Unknown"
                        val controllerComment = doc.getString("controllerComment") ?: ""
                        val imageUrl = doc.getString("imageUrl") ?: ""

                        // Convert Firestore Timestamp to Long safely
                        val timestamp = doc.get("publishedAt")
                        val publishedAt = when (timestamp) {
                            is com.google.firebase.Timestamp -> timestamp.toDate().time
                            is java.util.Date -> timestamp.time
                            is Long -> timestamp
                            else -> System.currentTimeMillis()
                        }

                        val newsItem = News(
                            title = title,
                            content = content,
                            SourceName = source,
                            controllerComment = controllerComment,
                            imageUrl = imageUrl,
                            publishedAt = publishedAt
                        )

                        newsList.add(newsItem)
                    } catch (ex: Exception) {
                        Log.e("Firestore", "Error parsing document ${doc.id}", ex)
                    }
                }

                // Update RecyclerView dynamically
                newsAdapter.submitList(newsList)

                // Stop refresh animation
                binding.swipeRefreshLayout.isRefreshing = false
            }
    }
}