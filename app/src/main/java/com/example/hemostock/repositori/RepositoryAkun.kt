package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.AkunRequest
import com.example.hemostock.modeldata.User
import kotlinx.serialization.json.Json

class RepositoryAkun(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun list(q: String?): ApiResult<List<User>> =
        safeData(json) { api.akunList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(req: AkunRequest): ApiResult<User> = safeData(json) { api.akunCreate(req) }

    suspend fun update(id: Int, req: AkunRequest): ApiResult<User> = safeData(json) { api.akunUpdate(id, req) }

    suspend fun delete(id: Int): ApiResult<String> = safeMessage(json) { api.akunDelete(id) }
}