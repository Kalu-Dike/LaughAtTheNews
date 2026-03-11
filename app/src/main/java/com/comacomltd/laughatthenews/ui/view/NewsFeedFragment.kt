package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.databinding.FragmentNewsFeedBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NewsFeedFragment : Fragment() {

    private var _binding: FragmentNewsFeedBinding? = null
    private val binding get() = _binding!!

    private val adsViewModel: AdsViewModel by viewModels()
    private lateinit var newsAdapter: NewsAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        fetchNews()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(
            onLikeClicked = {},
            onReplyClicked = {},
            onEmojiClicked = {},
            adsViewModel = adsViewModel
        )

        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = newsAdapter
        }
    }

    private fun fetchNews() {
        db.collection("news")
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("Firestore", "Listen failed.", e)
                    return@addSnapshotListener
                }

                val newsList = mutableListOf<News>()
                snapshots?.forEach { doc ->
                    val news = doc.toObject(News::class.java)
                    newsList.add(news)
                }

                newsAdapter.submitList(newsList)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}