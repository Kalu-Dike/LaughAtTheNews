package com.comacomltd.laughatthenews.ui

import kotlinx.serialization.Serializable

@Serializable object Home
@Serializable object Search
@Serializable object Profile
@Serializable object SignUp
@Serializable object SignIn
@Serializable object AdminDashboard
@Serializable object NewsList // Added to match nav_graph
@Serializable data class NewsDetail(val newsId: String)