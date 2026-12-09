package com.example.photos.ui.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photos.network.PlaceholderApiClient
import com.example.photos.network.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotosViewModel
@Inject
constructor(
    private val client: PlaceholderApiClient
) : ViewModel() {

    data class State(
        val content: ContentState = ContentState.Loading,
        val likes: Set<Int> = emptySet()
    )


    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        loadPhotos()
    }

     fun loadPhotos() {
        viewModelScope.launch {
            _state.update { it.copy(content = ContentState.Loading) }
            try {
                val photos = client.getPhotos()
                _state.update { it.copy(content = ContentState.Success(photos)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        content = ContentState.Error(
                            e.message ?: "Something went Wrong"
                        )
                    )
                }
            }
        }
    }

    fun onLike(photoId: Int) {
        _state.update { current ->
            current.copy(
                likes = if (photoId in current.likes) current.likes - 1 else current.likes + photoId
            )

        }
    }
}

sealed interface ContentState {
    data object Loading : ContentState
    data class Error(val message: String) : ContentState
    data class Success(val photos: List<Photo>) : ContentState
}