package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Golongan(
    val id: Int,
    val nama: String,
)
object DaftarGolongan {
    val semua = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
}