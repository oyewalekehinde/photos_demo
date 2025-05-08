package com.example.recruitmenttask.network

import com.example.recruitmenttask.network.model.Album
import com.example.recruitmenttask.network.model.Photo
import com.example.recruitmenttask.network.model.User
import retrofit2.http.GET

interface PlaceholderApiClient {
    @GET("albums")
    suspend fun getAlbums(): List<Album>

    @GET("photos")
    suspend fun getPhotos(): List<Photo>

    @GET("users")
    suspend fun getUsers(): List<User>
}
