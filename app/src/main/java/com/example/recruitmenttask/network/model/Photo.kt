package com.example.recruitmenttask.network.model

import kotlinx.serialization.Serializable

@Serializable
data class Photo(
    val albumId: Int,
    val id: Int,
    val thumbnailUrl: String,
    val title: String
) {
    val photoThumbnailUrl: String
        get() = "https://picsum.photos/seed/${thumbnailUrl.hashCode()}/300"
}
