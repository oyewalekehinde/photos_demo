package com.example.photos.ui.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photos.network.PlaceholderApiClient
import com.example.photos.network.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PhotosViewModel
@Inject
constructor(
    private val client: PlaceholderApiClient
) : ViewModel() {

    data class State(
        val photos: List<Photo> = emptyList()
    )
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        loadPhotos()
    }

    private fun loadPhotos() {
        viewModelScope.launch {
            val photos = client.getPhotos()
            _state.update { it.copy(photos = photos) }
        }
    }

    fun onLike(photoId: Int) {
        // TODO: Handle
    }
}
