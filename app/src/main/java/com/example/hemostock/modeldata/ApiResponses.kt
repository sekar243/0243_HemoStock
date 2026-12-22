package com.example.hemostock.modeldata

data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null,
)

data class ApiError(
    val message: String? = null,
    val errors: Map<String, String>? = null,
)