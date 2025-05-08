package com.example.recruitmenttask.network.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val username: String
)
