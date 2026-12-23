package com.example.hemostock.modeldata

import com.google.gson.annotations.SerializedName

data class GolonganCount(
    @SerializedName("nama_golongan") val namaGolongan: String,
    val jumlah: Int,
)

data class DashboardData(
    val total: Int,
    val mendekati: Int,
    val melewati: Int,
    @SerializedName("batas_hari") val batasHari: Int,
    @SerializedName("per_golongan") val perGolongan: List<GolonganCount>,
)