package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.ui.adapter.NewsAdapter
import com.comacomltd.laughatthenews.viewmodel.NewsFeedViewModel

class NewsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NewsAdapter

    // ViewModel
    private val newsViewModel: NewsFeedViewModel by viewModels()

    companion object {
        private const val ARG_CATEGORY = "category"

        fun newInstance(category: String): NewsFragment {
            val fragment = NewsFragment()
            val args = Bundle()
            args.putString(ARG_CATEGORY, category)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_news, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = NewsAdapter(emptyList())
        recyclerView.adapter = adapter

        val category = arguments?.getString(ARG_CATEGORY) ?: "all"

        observeNews()
        loadNews(category)

        return view
    }

    private fun observeNews() {
        newsViewModel.newsList.observe(viewLifecycleOwner) { newsList ->
            if (newsList != null) {
                adapter.updateData(newsList)
            } else {
                Toast.makeText(requireContext(), "No news available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadNews(category: String) {
        when (category) {

            "all" -> {
                newsViewModel.fetchAllNews()
            }

            "trending" -> {
                newsViewModel.fetchTrendingNews()
            }

            "politics" -> {
                newsViewModel.fetchNewsByCategory("politics")
            }

            "sports" -> {
                newsViewModel.fetchNewsByCategory("sports")
            }

            "tech" -> {
                newsViewModel.fetchNewsByCategory("technology")
            }

            "hot" -> {
                newsViewModel.fetchHotTakes()
            }
        }
    }
}