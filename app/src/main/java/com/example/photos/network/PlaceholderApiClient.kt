package com.example.photos.network

import com.example.photos.network.model.Album
import com.example.photos.network.model.Photo
import com.example.photos.network.model.User
import retrofit2.http.GET

interface PlaceholderApiClient {
    @GET("albums")
    suspend fun getAlbums(): List<Album>

    @GET("photos")
    suspend fun getPhotos(): List<Photo>

    @GET("users")
    suspend fun getUsers(): List<User>
}
