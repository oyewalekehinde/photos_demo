package com.example.photos.network.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val username: String
)
