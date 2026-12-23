package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.AkunRequest
import com.example.hemostock.modeldata.User
import com.google.gson.Gson

class RepositoryAkun(private val api: ServiceApiHemoStock, private val gson: Gson) {
    suspend fun list(q: String?): ApiResult<List<User>> =
        safeData(gson) { api.akunList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(req: AkunRequest): ApiResult<User> = safeData(gson) { api.akunCreate(req) }

    suspend fun update(id: Int, req: AkunRequest): ApiResult<User> = safeData(gson) { api.akunUpdate(id, req) }

    suspend fun delete(id: Int): ApiResult<String> = safeMessage(gson) { api.akunDelete(id) }
}