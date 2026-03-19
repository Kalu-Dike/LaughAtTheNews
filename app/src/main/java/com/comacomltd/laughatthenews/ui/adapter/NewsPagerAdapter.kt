package com.comacomltd.laughatthenews.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.comacomltd.laughatthenews.ui.view.NewsFragment

class NewsPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // Tabs / Categories
    private val categories = listOf(
        "all",
        "trending",
        "politics",
        "sports",
        "tech",
        "hot"
    )

    override fun getItemCount(): Int = categories.size

    override fun createFragment(position: Int): Fragment {
        return NewsFragment.newInstance(categories[position])
    }
}