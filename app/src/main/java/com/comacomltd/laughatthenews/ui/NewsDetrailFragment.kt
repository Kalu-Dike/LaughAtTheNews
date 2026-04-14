package com.comacomltd.laughatthenews.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs // Use navArgs instead of toRoute
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.FragmentNewsDetailBinding
import com.comacomltd.laughatthenews.model.*
import com.comacomltd.laughatthenews.ui.adapter.NewsDetailAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NewsDetailFragment : Fragment(R.layout.fragment_news_detail) {

    private var _binding: FragmentNewsDetailBinding? = null
    private val binding get() = _binding!!

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var articleListener: ListenerRegistration? = null

    private lateinit var newsAdapter: NewsDetailAdapter
    private var currentNews: News? = null

    // Standard way to get arguments in Navigation 2.7.7
    private val args: NewsDetailFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentNewsDetailBinding.bind(view)

        // Get newsId from SafeArgs
        val newsId = args.newsId

        setupRecyclerView()
        listenToSocialEcosystem(newsId)
        setupBackNavigation()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsDetailAdapter(
            onReplyClick = { /* logic */ },
            onLikeClick = { /* logic */ },
            onReadFullArticleClick = { url -> openArticleInWebView(url) },
            onShareClick = { news -> /* share logic */ }
        )
        binding.newsDetailRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.newsDetailRecyclerView.adapter = newsAdapter
    }

    private fun openArticleInWebView(url: String) {
        binding.webViewContainer.visibility = View.VISIBLE
        binding.newsWebView.apply {
            settings.javaScriptEnabled = true
            webViewClient = android.webkit.WebViewClient()
            loadUrl(url)
        }
    }

    private fun setupBackNavigation() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (_binding != null && binding.webViewContainer.visibility == View.VISIBLE) {
                    binding.webViewContainer.visibility = View.GONE
                    binding.newsWebView.loadUrl("about:blank")
                } else {
                    isEnabled = false
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun listenToSocialEcosystem(newsId: String) {
        articleListener = db.collection("news").document(newsId).addSnapshotListener { snapshot, _ ->
            if (_binding != null && snapshot != null && snapshot.exists()) {
                currentNews = News.fromSnapshot(snapshot)
                updateUIList()
            }
        }
    }

    private fun updateUIList() {
        val newsItem = currentNews ?: return
        val uiList = mutableListOf<NewsDetailItem>()
        uiList.add(NewsDetailItem.Header(newsItem))
        newsAdapter.submitList(uiList.toList())
    }

    override fun onDestroyView() {
        articleListener?.remove()
        _binding = null
        super.onDestroyView()
    }
}