package com.example.hemostock.uicontroller.route

object DestinasiFormKantong : DestinasiNavigasi {
    override val route = "kantong_form"
    const val ARG_ID = "id"
    val routeWithArgs = "$route?$ARG_ID={$ARG_ID}"

    fun buat(id: Int? = null) = "$route?$ARG_ID=${id ?: -1}"
}