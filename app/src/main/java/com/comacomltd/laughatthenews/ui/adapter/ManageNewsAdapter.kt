package com.comacomltd.laughatthenews.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.comacomltd.laughatthenews.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.DocumentSnapshot

class ManageNewsAdapter(
    private val newsList: List<DocumentSnapshot>,
    private val onAddFunnySideClick: (String) -> Unit
) : RecyclerView.Adapter<ManageNewsAdapter.ManageViewHolder>() {

    class ManageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvManageTitle)
        val source: TextView = view.findViewById(R.id.tvManageSource)
        val btnAdd: MaterialButton = view.findViewById(R.id.btnAddFunnySide)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manage_news, parent, false)
        return ManageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ManageViewHolder, position: Int) {
        val doc = newsList[position]
        holder.title.text = doc.getString("title") ?: "No Title"
        holder.source.text = "Source: ${doc.getString("source") ?: "Unknown"}"

        // Change button text if "Funny Side" already exists
        val hasFunnySide = !doc.getString("controllerComment").isNullOrEmpty()
        holder.btnAdd.text = if (hasFunnySide) "Edit Funny Side" else "Add Funny Side"

        holder.btnAdd.setOnClickListener {
            onAddFunnySideClick(doc.id)
        }
    }

    override fun getItemCount() = newsList.size
}