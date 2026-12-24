package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GolonganCount(
    @SerialName("nama_golongan") val namaGolongan: String,
    val jumlah: Int,
)

@Serializable
data class DashboardData(
    val total: Int,
    val mendekati: Int,
    val melewati: Int,
    @SerialName("batas_hari") val batasHari: Int,
    @SerialName("per_golongan") val perGolongan: List<GolonganCount>,
)