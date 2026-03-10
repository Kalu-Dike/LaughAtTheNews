package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.databinding.FragmentControllerCommentsBinding
import com.comacomltd.laughatthenews.model.ControllerComment
import com.comacomltd.laughatthenews.ui.adapter.ControllerCommentsAdapter

class ControllerCommentsFragment : Fragment() {

    private var _binding: FragmentControllerCommentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var controllerCommentsAdapter: ControllerCommentsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentControllerCommentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup adapter
        controllerCommentsAdapter = ControllerCommentsAdapter(
            onCommentClicked = { comment ->
                // Temporary: just print comment
                println("Clicked comment: ${comment.text}")
            }
        )

        binding.controllerCommentsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = controllerCommentsAdapter
        }

        // Temporary: load dummy comments
        val dummyComments = listOf(
            ControllerComment(id = "c1", text = "Controller comment 1", username = "Admin"),
            ControllerComment(id = "c2", text = "Controller comment 2", username = "Admin")
        )
        controllerCommentsAdapter.submitList(dummyComments)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}