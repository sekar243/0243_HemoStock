package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class AkunRequest(
    val nama: String,
    val username: String,
    val password: String?,
    val role: String,
)
