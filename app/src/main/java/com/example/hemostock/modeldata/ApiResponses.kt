package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null,
)

@Serializable
data class ApiError(
    val message: String? = null,
    val errors: Map<String, String>? = null,
)