package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class User(
    val id: Int,
    val nama: String,
    val username: String,
    val role: String,
) {
    val isAdmin: Boolean get() = role == ROLE_ADMIN

    companion object {
        const val ROLE_ADMIN = "Admin"
        const val ROLE_PETUGAS = "Petugas"
    }
}

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class RegisterRequest(
    val nama: String,
    val username: String,
    val password: String,
    @SerialName("konfirmasi_password") val konfirmasiPassword: String,
)

@Serializable
data class LoginData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: User,
)

@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class RefreshData(@SerialName("access_token") val accessToken: String)