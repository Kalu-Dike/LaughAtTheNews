package com.comacomltd.laughatthenews.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ActivityMainBinding
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var newsAdapter: NewsAdapter
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize AdMob
        MobileAds.initialize(this) {}
        val adRequest = AdRequest.Builder().build()
        binding.bannerAdView.loadAd(adRequest)

        // Setup RecyclerView
        newsAdapter = NewsAdapter()
        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
            setHasFixedSize(true)
        }

        // Load news feed initially
        loadNewsFeed()

        // Pull-to-refresh listener
        binding.swipeRefresh.setOnRefreshListener {
            loadNewsFeed()
        }
    }

    private fun loadNewsFeed() {
        // Start the refresh animation
        binding.swipeRefresh.isRefreshing = true

        lifecycleScope.launch {
            try {
                // Fetch news documents from Firestore
                val newsList = withContext(Dispatchers.IO) {
                    firestore.collection("news")
                        .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                        .get()
                        .await()
                        .documents
                        .map { doc ->
                            mapOf(
                                "title" to (doc.getString("title") ?: ""),
                                "description" to (doc.getString("description") ?: ""),
                                "source" to (doc.getString("source") ?: ""),
                                "controllerComment" to (doc.getString("controllerComment") ?: "")
                            )
                        }
                }

                // Update the adapter with fetched news
                newsAdapter.submitList(newsList)

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@MainActivity,
                    "Failed to load news: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                // Stop the refresh animation
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }
}