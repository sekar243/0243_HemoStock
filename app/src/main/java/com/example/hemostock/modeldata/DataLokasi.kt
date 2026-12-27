package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Lokasi(
    val id: Int,
    val nama: String,
    val keterangan: String? = null,
)