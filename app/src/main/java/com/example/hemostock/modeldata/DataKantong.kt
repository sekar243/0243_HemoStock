package com.example.hemostock.modeldata

import com.google.gson.annotations.SerializedName

data class Kantong(
    @SerializedName("id_kantong") val id: Int,
    @SerializedName("kode_kantong") val kode: String,
    @SerializedName("id_golongan") val idGolongan: Int,
    @SerializedName("nama_golongan") val namaGolongan: String,
    @SerializedName("id_lokasi") val idLokasi: Int,
    @SerializedName("nama_lokasi") val namaLokasi: String,
    @SerializedName("id_sumber") val idSumber: Int,
    @SerializedName("nama_sumber") val namaSumber: String,
    @SerializedName("id_pengguna") val idPengguna: Int,
    @SerializedName("nama_pencatat") val namaPencatat: String,
    @SerializedName("tanggal_kedaluwarsa") val tanggalKedaluwarsa: String,
    val status: String,
    @SerializedName("foto_label") val fotoLabel: String?,
)

data class KantongRequest(
    @SerializedName("kode_kantong") val kode: String,
    @SerializedName("id_golongan") val idGolongan: Int?,
    @SerializedName("id_lokasi") val idLokasi: Int?,
    @SerializedName("id_sumber") val idSumber: Int?,
    @SerializedName("tanggal_kedaluwarsa") val tanggal: String,
    val status: String,
    @SerializedName("foto_label") val fotoLabel: String?,
)

object StatusKantong {
    const val TERSEDIA = "Tersedia"
    const val KEDALUWARSA = "Kedaluwarsa"
    const val TIDAK_TERSEDIA = "Tidak Tersedia"
    val semua = listOf(TERSEDIA, KEDALUWARSA, TIDAK_TERSEDIA)
}