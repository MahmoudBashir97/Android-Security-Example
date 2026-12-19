package com.mahmoudbashir.androidsecurity.network

import com.mahmoudbashir.androidsecurity.data.PostsResponse
import retrofit2.http.GET

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): PostsResponse
}
