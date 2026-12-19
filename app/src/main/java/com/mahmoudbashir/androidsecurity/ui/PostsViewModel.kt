package com.mahmoudbashir.androidsecurity.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmoudbashir.androidsecurity.data.Post
import com.mahmoudbashir.androidsecurity.data.PostsRepository
import com.mahmoudbashir.androidsecurity.data.PostsResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Success(val posts: List<Post>) : PostsUiState
    data class Error(val message: String) : PostsUiState
}

@HiltViewModel
class PostsViewModel @Inject constructor(private val repository: PostsRepository) : ViewModel() {
    private val _state = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val state: StateFlow<PostsUiState> = _state.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _state.value = PostsUiState.Loading
            _state.value = when (val result = repository.getPosts()) {
                is PostsResult.Success -> PostsUiState.Success(result.posts)
                is PostsResult.Error -> PostsUiState.Error(result.message)
            }
        }
    }
}
