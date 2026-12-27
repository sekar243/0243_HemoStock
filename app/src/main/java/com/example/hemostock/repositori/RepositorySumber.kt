package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Sumber
import kotlinx.serialization.json.Json

class RepositorySumber(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun list(q: String? = null): ApiResult<List<Sumber>> =
        safeData(json) { api.sumberList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Sumber> =
        safeData(json) { api.sumberCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Sumber> =
        safeData(json) { api.sumberUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(json) { api.sumberDelete(id) }
}