package com.comacomltd.laughatthenews.data.remote

import com.comacomltd.laughatthenews.data.remote.dto.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String,
        @Query("apikey") apiKey: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int = 20
    ): NewsResponse
}