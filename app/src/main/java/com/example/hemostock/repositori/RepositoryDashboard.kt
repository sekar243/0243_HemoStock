package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.DashboardData
import kotlinx.serialization.json.Json

class RepositoryDashboard(private val api: ServiceApiHemoStock, private val json: Json) {
    suspend fun load(): ApiResult<DashboardData> = safeData(json) { api.dashboard() }
}