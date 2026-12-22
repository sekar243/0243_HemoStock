package com.example.hemostock.modeldata

import com.google.gson.annotations.SerializedName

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

data class LoginRequest(val username: String, val password: String)

data class RegisterRequest(
    val nama: String,
    val username: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String,
)

data class LoginData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User,
)

data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class RefreshData(@SerializedName("access_token") val accessToken: String)