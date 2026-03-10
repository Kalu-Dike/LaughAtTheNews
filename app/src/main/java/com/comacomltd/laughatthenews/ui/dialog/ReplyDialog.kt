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
    private val onSendClicked: (Reply) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogReplyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Inflate the dialog layout with ViewBinding
        binding = DialogReplyBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)
        setCancelable(true)

        binding.btnSendReply.setOnClickListener {
            val text = binding.editReply.text.toString().trim()
            if (text.isNotEmpty()) {
                val reply = Reply(
                    userName = "User", // match your data class
                    message = text,
                    timestamp = Timestamp.now()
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