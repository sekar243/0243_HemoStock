package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.Kantong
import com.example.hemostock.modeldata.KantongRequest
import kotlinx.serialization.json.Json

class RepositoryKantong(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun list(q: String?, idGolongan: Int?, idLokasi: Int?): ApiResult<List<Kantong>> =
        safeData(json) { api.kantongList(q?.trim()?.ifEmpty { null }, idGolongan, idLokasi) }

    suspend fun detail(id: Int): ApiResult<Kantong> = safeData(json) { api.kantongDetail(id) }

    suspend fun create(req: KantongRequest): ApiResult<Kantong> = safeData(json) { api.kantongCreate(req) }

    suspend fun update(id: Int, req: KantongRequest): ApiResult<Kantong> = safeData(json) { api.kantongUpdate(id, req) }

    suspend fun delete(id: Int): ApiResult<String> = safeMessage(json) { api.kantongDelete(id) }
}
