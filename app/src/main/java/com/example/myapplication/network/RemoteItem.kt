package com.example.myapplication.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteItem(
    @SerialName("_id")
    val id: String? = null,
    val name: String,
    val value: String
)
