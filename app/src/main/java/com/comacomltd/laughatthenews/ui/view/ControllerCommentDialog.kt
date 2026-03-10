package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.comacomltd.laughatthenews.databinding.DialogControllerCommentBinding
import com.comacomltd.laughatthenews.domain.model.Article

class ControllerCommentDialog(
    private val article: Article,
    private val postComment: (Article, String) -> Unit
) : DialogFragment() {

    private var _binding: DialogControllerCommentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogControllerCommentBinding.inflate(inflater, container, false)

        binding.submitBtn.setOnClickListener {
            val commentText = binding.commentInput.text.toString().trim()
            if (commentText.isNotEmpty()) {
                postComment(article, commentText)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "Enter a comment", Toast.LENGTH_SHORT).show()
            }
        }

        binding.cancelBtn.setOnClickListener { dismiss() }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}