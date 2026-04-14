package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.FragmentManageNewsBinding
import com.comacomltd.laughatthenews.ui.CommentSheetFragment
import com.comacomltd.laughatthenews.ui.adapter.ManageNewsAdapter // ADDED IMPORT
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ManageNewsFragment : Fragment(R.layout.fragment_manage_news) {

    private var _binding: FragmentManageNewsBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentManageNewsBinding.bind(view)

        setupUI()
        loadNewsForManagement()
    }

    private fun setupUI() {
        binding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.rvManageNews.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadNewsForManagement() {
        db.collection("news")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { snapshot ->
                // Safety check for fragment lifecycle
                if (!isAdded || _binding == null) return@addOnSuccessListener

                val newsItems = snapshot.documents
                if (newsItems.isEmpty()) {
                    Toast.makeText(context, "No news found to manage", Toast.LENGTH_SHORT).show()
                } else {
                    // FIXED: Initialize the adapter with the Firestore documents
                    val adapter = ManageNewsAdapter(newsItems) { newsId ->
                        openFunnySideEditor(newsId)
                    }
                    binding.rvManageNews.adapter = adapter
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error loading news: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun openFunnySideEditor(newsId: String) {
        // Reusing the tested CommentSheetFragment logic
        // This will now pass the specific newsId to the sheet
        val commentSheet = CommentSheetFragment.newInstance(
            newsId = newsId,
            hint = "Add the 'Funny Side' to this satire..."
        )
        commentSheet.show(parentFragmentManager, "FunnySideSheet")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}