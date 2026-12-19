package com.mahmoudbashir.androidsecurity.data

data class Post(
    val id: Int,
    val title: String,
    val body: String
)

data class PostsResponse(
    val posts: List<Post>
)
