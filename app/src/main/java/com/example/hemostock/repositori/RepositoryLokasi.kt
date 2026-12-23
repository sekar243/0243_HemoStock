package com.example.hemostock.repositori

import com.google.gson.Gson
import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Lokasi

class RepositoryLokasi(private val api: ServiceApiHemoStock, private val gson: Gson) {
    suspend fun list(q: String? = null): ApiResult<List<Lokasi>> =
        safeData(gson) { api.lokasiList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Lokasi> =
        safeData(gson) { api.lokasiCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Lokasi> =
        safeData(gson) { api.lokasiUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(gson) { api.lokasiDelete(id) }
}