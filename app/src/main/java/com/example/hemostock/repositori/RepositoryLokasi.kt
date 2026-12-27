package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Lokasi
import kotlinx.serialization.json.Json

class RepositoryLokasi(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun list(q: String? = null): ApiResult<List<Lokasi>> =
        safeData(json) { api.lokasiList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Lokasi> =
        safeData(json) { api.lokasiCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Lokasi> =
        safeData(json) { api.lokasiUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(json) { api.lokasiDelete(id) }
}