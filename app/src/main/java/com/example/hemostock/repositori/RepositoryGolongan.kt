package com.example.hemostock.repositori

import com.google.gson.Gson
import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Golongan

class RepositoryGolongan(private val api: ServiceApiHemoStock, private val gson: Gson) {
    suspend fun list(q: String? = null): ApiResult<List<Golongan>> =
        safeData(gson) { api.golonganList(q?.trim()?.ifEmpty { null }) }

    suspend fun create(body: Map<String, String?>): ApiResult<Golongan> =
        safeData(gson) { api.golonganCreate(body) }

    suspend fun update(id: Int, body: Map<String, String?>): ApiResult<Golongan> =
        safeData(gson) { api.golonganUpdate(id, body) }

    suspend fun delete(id: Int): ApiResult<String> =
        safeMessage(gson) { api.golonganDelete(id) }
}