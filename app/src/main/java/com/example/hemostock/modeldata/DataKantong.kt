package com.example.hemostock.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Kantong(
    @SerialName("id_kantong") val id: Int,
    @SerialName("kode_kantong") val kode: String,
    @SerialName("id_golongan") val idGolongan: Int,
    @SerialName("nama_golongan") val namaGolongan: String,
    @SerialName("id_lokasi") val idLokasi: Int,
    @SerialName("nama_lokasi") val namaLokasi: String,
    @SerialName("id_sumber") val idSumber: Int,
    @SerialName("nama_sumber") val namaSumber: String,
    @SerialName("id_pengguna") val idPengguna: Int,
    @SerialName("nama_pencatat") val namaPencatat: String,
    @SerialName("tanggal_kedaluwarsa") val tanggalKedaluwarsa: String,
    val status: String,
    @SerialName("foto_label") val fotoLabel: String?,
)


@Serializable
data class KantongRequest(
     @SerialName("kode_kantong") val kode: String,
     @SerialName("id_golongan") val idGolongan: Int?,
     @SerialName("id_lokasi") val idLokasi: Int?,
     @SerialName("id_sumber") val idSumber: Int?,
     @SerialName("tanggal_kedaluwarsa") val tanggal: String,
    val status: String,
     @SerialName("foto_label") val fotoLabel: String?,
)

object StatusKantong {
    const val TERSEDIA = "Tersedia"
    const val KEDALUWARSA = "Kedaluwarsa"
    const val TIDAK_TERSEDIA = "Tidak Tersedia"
    val semua = listOf(TERSEDIA, KEDALUWARSA, TIDAK_TERSEDIA)
}