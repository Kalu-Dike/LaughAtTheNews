package com.comacomltd.laughatthenews.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import com.comacomltd.laughatthenews.databinding.DialogReplyBinding
import com.comacomltd.laughatthenews.model.Reply
import com.google.firebase.Timestamp

class ReplyDialog(
    context: Context,
    private val parentReplyId: String,  // <- Controller comment ID
    private val onSendClicked: (Reply) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogReplyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DialogReplyBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)
        setCancelable(true)

        binding.btnSendReply.setOnClickListener {
            val text = binding.editReply.text.toString().trim()
            if (text.isNotEmpty()) {
                val reply = Reply(
                    id = "", // Firestore will generate ID
                    username = "User",
                    message = text,
                    timestamp = Timestamp.now(),
                    parentReplyId = parentReplyId,  // <- attach to controller comment
                    isController = false
                )
                onSendClicked(reply)
                dismiss()
            }
        }

        binding.btnCancelReply.setOnClickListener {
            dismiss()
        }
    }
}