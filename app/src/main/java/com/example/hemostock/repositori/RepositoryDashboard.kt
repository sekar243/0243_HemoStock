package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.modeldata.DashboardData
import com.google.gson.Gson

class RepositoryDashboard(private val api: ServiceApiHemoStock, private val gson: Gson) {
    suspend fun load(): ApiResult<DashboardData> = safeData(gson) { api.dashboard() }
}