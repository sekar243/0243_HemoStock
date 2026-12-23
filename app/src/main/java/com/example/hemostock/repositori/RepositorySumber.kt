package com.example.hemostock.repositori

import com.google.gson.Gson
import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Sumber

class RepositorySumber(private val api: ServiceApiHemoStock, private val gson: Gson) {
    suspend fun list(q: String? = null): ApiResult<List<Sumber>> =
        safeData(gson) { api.sumberList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Sumber> =
        safeData(gson) { api.sumberCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Sumber> =
        safeData(gson) { api.sumberUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(gson) { api.sumberDelete(id) }
}