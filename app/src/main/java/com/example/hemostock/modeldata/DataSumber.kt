package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Sumber(
    val id: Int,
    val nama: String,
    val alamat: String? = null,
    val kontak: String? = null,
)