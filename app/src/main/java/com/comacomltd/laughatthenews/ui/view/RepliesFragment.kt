package com.comacomltd.laughatthenews.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.comacomltd.laughatthenews.databinding.FragmentRepliesBinding
import com.comacomltd.laughatthenews.model.Reply
import com.comacomltd.laughatthenews.ui.adapter.RepliesAdapter
import com.google.firebase.Timestamp

class RepliesFragment : Fragment() {

    private var _binding: FragmentRepliesBinding? = null
    private val binding get() = _binding!!

    private lateinit var repliesAdapter: RepliesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentRepliesBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        repliesAdapter = RepliesAdapter(
            onReplyClicked = { reply ->

                // Temporary debug log
                println("Clicked reply: ${reply.message}")
            }
        )

        binding.repliesRecyclerView.apply {

            layoutManager = LinearLayoutManager(requireContext())

            adapter = repliesAdapter
        }

        // Temporary dummy replies

        val dummyReplies = listOf(

            Reply(
                id = "r1",
                username = "UserA",
                message = "This is a reply 1",
                timestamp = Timestamp.now()
            ),

            Reply(
                id = "r2",
                username = "UserB",
                message = "This is a reply 2",
                timestamp = Timestamp.now()
            )
        )

        repliesAdapter.submitList(dummyReplies)
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}