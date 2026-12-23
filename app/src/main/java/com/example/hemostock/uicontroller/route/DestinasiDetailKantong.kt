package com.example.hemostock.uicontroller.route

object DestinasiDetailKantong : DestinasiNavigasi {
    override val route = "kantong_detail"
    const val ARG_ID = "id"
    val routeWithArgs = "$route/{$ARG_ID}"

    fun buat(id: Int) = "$route/$id"
}