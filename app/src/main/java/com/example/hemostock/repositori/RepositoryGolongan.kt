package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Golongan
import kotlinx.serialization.json.Json

class RepositoryGolongan(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun list(q: String? = null): ApiResult<List<Golongan>> =
        safeData(json) { api.golonganList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Golongan> =
        safeData(json) { api.golonganCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Golongan> =
        safeData(json) { api.golonganUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(json) { api.golonganDelete(id) }
}