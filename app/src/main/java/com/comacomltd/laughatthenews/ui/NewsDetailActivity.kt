package com.comacomltd.laughatthenews.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ItemReplyBinding
import com.comacomltd.laughatthenews.model.News
import com.comacomltd.laughatthenews.model.Reply
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.*

class NewsDetailActivity : AppCompatActivity() {

    private lateinit var newsTitle: TextView
    private lateinit var newsContent: TextView
    private lateinit var newsImage: androidx.appcompat.widget.AppCompatImageView
    private lateinit var controllerComment: TextView
    private lateinit var commentsContainer: LinearLayout
    private lateinit var shareButton: androidx.appcompat.widget.AppCompatButton

    private val db = FirebaseFirestore.getInstance()
    private var repliesListener: ListenerRegistration? = null
    private var currentNewsId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_detail)

        newsTitle = findViewById(R.id.newsTitle)
        newsContent = findViewById(R.id.newsContent)
        newsImage = findViewById(R.id.newsImage)
        controllerComment = findViewById(R.id.controllerComment)
        commentsContainer = findViewById(R.id.commentsContainer)
        shareButton = findViewById(R.id.shareButton)

        val news = intent.getParcelableExtra<News>("newsItem")
        news?.let {
            currentNewsId = it.id
            displayNews(it)
            setupRealtimeReplies(it.id)
        }

        shareButton.setOnClickListener {
            news?.let { shareNews(it) }
        }
    }

    private fun displayNews(news: News) {
        newsTitle.text = news.title
        newsContent.text = news.content
        controllerComment.text = news.controllerComment

        Glide.with(this)
            .load(news.imageUrl)
            .placeholder(R.drawable.placeholder_image) // make sure this drawable exists
            .into(newsImage)

        commentsContainer.removeAllViews()
        news.replies.forEach { reply ->
            commentsContainer.addView(createReplyView(reply, 0))
        }
    }

    private fun createReplyView(reply: Reply, depth: Int): View {
        val binding = ItemReplyBinding.inflate(LayoutInflater.from(this))

        binding.tvUsername.text = if (reply.isController) "Controller" else reply.username
        binding.tvMessage.text = reply.message
        binding.tvTimestamp.text =
            reply.timestamp?.toDate()?.let { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(it) } ?: ""

        val padding = 20 * depth
        binding.replyRoot.setPadding(padding, binding.replyRoot.paddingTop, 8, 8)

        if (reply.isController) {
            binding.tvUsername.setTypeface(null, android.graphics.Typeface.BOLD)
            binding.tvUsername.setTextColor(resources.getColor(R.color.purple_700, null))
        }

        val topReply = reply.replies.maxByOrNull { it.voteCount ?: 0 }
        if (topReply != null && reply.id == topReply.id) {
            binding.replyRoot.setBackgroundResource(R.drawable.top_voted_reply_bg)
        }

        binding.emojiContainer.removeAllViews()
        reply.emojiCounts.forEach { (emoji, count) ->
            val tv = TextView(this)
            tv.text = "$emoji $count"
            tv.textSize = 13f
            tv.setPadding(6, 2, 6, 2)
            binding.emojiContainer.addView(tv)
        }

        // Fixed: Ensure buttons exist in layout
        binding.btnLike?.setOnClickListener {
            updateReplyVote(reply, increment = 1)
        }

        binding.btnEmoji?.setOnClickListener {
            updateReplyEmoji(reply, "👍")
        }

        binding.threadedRepliesContainer.removeAllViews()
        if (reply.replies.isNotEmpty()) {
            val toggle = TextView(this)
            toggle.text = if (reply.isExpanded) "▼ Hide Replies" else "► Show Replies"
            toggle.setTextColor(resources.getColor(R.color.purple_700, null))
            toggle.setPadding(0, 4, 0, 4)
            toggle.setOnClickListener {
                reply.isExpanded = !reply.isExpanded
                toggle.text = if (reply.isExpanded) "▼ Hide Replies" else "► Show Replies"
                binding.threadedRepliesContainer.visibility = if (reply.isExpanded) View.VISIBLE else View.GONE
            }
            binding.threadedRepliesContainer.addView(toggle)
        }

        if (reply.isExpanded) {
            reply.replies.forEach { nested ->
                binding.threadedRepliesContainer.addView(createReplyView(nested, depth + 1))
            }
        } else {
            binding.threadedRepliesContainer.visibility = View.GONE
        }

        return binding.root
    }

    private fun updateReplyVote(reply: Reply, increment: Int) {
        val newsId = currentNewsId ?: return
        val replyId = reply.id
        val newsRef = db.collection("news").document(newsId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(newsRef)
            val replies = snapshot.get("replies") as? List<Map<String, Any>> ?: emptyList()
            val updatedReplies = replies.map { r ->
                if (r["id"] == replyId) {
                    val currentVotes = (r["voteCount"] as? Long ?: 0L) + increment.toLong()
                    r.toMutableMap().apply { put("voteCount", currentVotes) }
                } else r
            }
            transaction.update(newsRef, "replies", updatedReplies)
        }
    }

    private fun updateReplyEmoji(reply: Reply, emojiKey: String) {
        val newsId = currentNewsId ?: return
        val replyId = reply.id
        val newsRef = db.collection("news").document(newsId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(newsRef)
            val replies = snapshot.get("replies") as? List<Map<String, Any>> ?: emptyList()
            val updatedReplies = replies.map { r ->
                if (r["id"] == replyId) {
                    val emojiMap = r["emojiCounts"] as? Map<String, Long> ?: emptyMap()
                    val currentCount = (emojiMap[emojiKey] ?: 0L) + 1L
                    r.toMutableMap().apply { put("emojiCounts", emojiMap + (emojiKey to currentCount)) }
                } else r
            }
            transaction.update(newsRef, "replies", updatedReplies)
        }
    }

    private fun setupRealtimeReplies(newsId: String) {
        val newsRef = db.collection("news").document(newsId)
        repliesListener = newsRef.addSnapshotListener { snapshot, _ ->
            snapshot?.toObject(News::class.java)?.let { news ->
                commentsContainer.removeAllViews()
                news.replies.forEach { reply ->
                    commentsContainer.addView(createReplyView(reply, 0))
                }
            }
        }
    }

    private fun shareNews(news: News) {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, news.title)
        shareIntent.putExtra(Intent.EXTRA_TEXT, "${news.title}\n\n${news.content}")
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    override fun onDestroy() {
        super.onDestroy()
        repliesListener?.remove()
    }
}