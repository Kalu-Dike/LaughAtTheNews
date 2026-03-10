package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.paging.PagingData
import com.comacomltd.laughatthenews.databinding.FragmentNewsFeedBinding
import com.comacomltd.laughatthenews.domain.model.Article
import com.comacomltd.laughatthenews.ui.adapter.NewsPagingAdapter
import com.comacomltd.laughatthenews.viewmodel.AdsViewModel
import com.comacomltd.laughatthenews.ui.controller.ControllerCommentManager
import com.comacomltd.laughatthenews.viewmodel.NewsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NewsFeedFragment : Fragment() {

    private var _binding: FragmentNewsFeedBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NewsViewModel by viewModels()
    private val adsViewModel: AdsViewModel by viewModels()
    private val controllerCommentManager: ControllerCommentManager by viewModels()

    private lateinit var newsPagingAdapter: NewsPagingAdapter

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

        setupAdapter()
        observePagedNews()

        // Load banner ad
        adsViewModel.loadBanner()
    }

    private fun setupAdapter() {

        newsPagingAdapter = NewsPagingAdapter { article ->

            // Show interstitial ad when article clicked
            adsViewModel.showInterstitial()

            // You could also open article here later
        }

        binding.newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = newsPagingAdapter
        }
    }

    private fun observePagedNews() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.getPagedNews().collectLatest { pagingData: PagingData<Article> ->
                    newsPagingAdapter.submitData(pagingData)
                }

            }

        }
    }

    // ----------------- Controller Comment Feature -----------------

    fun postControllerComment(article: Article, commentText: String) {

        controllerCommentManager.postComment(article, commentText) { success ->

            if (success) {
                Toast.makeText(requireContext(), "Comment posted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Failed to post comment.", Toast.LENGTH_SHORT).show()
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}