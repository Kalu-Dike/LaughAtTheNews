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
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels
import pl.droidsonroids.gif.GifDrawable
import java.io.IOException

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

        // GIF animation for loading
        try {
            val gifDrawable = GifDrawable(resources.openRawResource(R.raw.laughing_animation))
            binding.gifImageView.setImageDrawable(gifDrawable)
        } catch (e: IOException) {
            e.printStackTrace()
        }

        setupRecyclerView()
        setupSwipeRefresh()
        fetchNewsRealtime()
        adsViewModel.loadBanner()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(
            onLikeClicked = { news ->
                Toast.makeText(this, "Liked: ${news.title}", Toast.LENGTH_SHORT).show()
            },
            onReplyClicked = { news ->
                // Show ReplyDialog
                val dialog = ReplyDialog(this) { reply ->
                    // Set timestamp before saving
                    val replyWithTimestamp = reply.copy(timestamp = Timestamp.now())

                    // Add reply to Firestore
                    db.collection("news")
                        .whereEqualTo("title", news.title)
                        .get()
                        .addOnSuccessListener { docs ->
                            for (doc in docs) {
                                db.collection("news")
                                    .document(doc.id)
                                    .update("replies", FieldValue.arrayUnion(replyWithTimestamp))
                            }
                        }

                    // Update local RecyclerView instantly
                    val updatedNews = news.copy(
                        replies = news.replies + replyWithTimestamp
                    )
                    val currentList = newsAdapter.currentList.toMutableList()
                    val index = currentList.indexOf(news)
                    if (index != -1) {
                        currentList[index] = updatedNews
                        newsAdapter.submitList(currentList)
                    }
                }
                dialog.show()
            },
            onEmojiClicked = { news ->
                Toast.makeText(this, "Emoji clicked for: ${news.title}", Toast.LENGTH_SHORT).show()
            }
        )

        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.gifImageView.visibility = android.view.View.VISIBLE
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
                            title = if (news.title.isEmpty()) "No Title" else news.title,
                            content = if (news.content.isEmpty()) "No content available." else news.content,
                            sourceName = if (news.sourceName.isEmpty()) "Unknown Source" else news.sourceName,
                            publishedAt = news.publishedAt ?: Timestamp.now()
                        )
                    }
                    val sortedNews = newsList.sortedByDescending { it.publishedAt?.toDate() }
                    newsAdapter.submitList(sortedNews)
                    binding.gifImageView.visibility = android.view.View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }
            }
    }
}