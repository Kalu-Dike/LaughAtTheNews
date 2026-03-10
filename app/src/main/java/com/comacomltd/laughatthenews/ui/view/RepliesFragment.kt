package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.databinding.FragmentRepliesBinding
import com.comacomltd.laughatthenews.model.NewsReply
import com.comacomltd.laughatthenews.ui.adapter.RepliesAdapter

class RepliesFragment : Fragment() {

    private var _binding: FragmentRepliesBinding? = null
    private val binding get() = _binding!!

    private lateinit var repliesAdapter: RepliesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRepliesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup adapter
        repliesAdapter = RepliesAdapter(
            onReplyClicked = { reply ->
                // Temporary: just print reply content
                println("Clicked reply: ${reply.content}")
            }
        )

        binding.repliesRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = repliesAdapter
        }

        // Temporary: load dummy replies
        val dummyReplies = listOf(
            NewsReply(id = "r1", content = "This is a reply 1", username = "UserA"),
            NewsReply(id = "r2", content = "This is a reply 2", username = "UserB")
        )
        repliesAdapter.submitList(dummyReplies)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}