package com.example.hemostock.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.modeldata.DashboardData
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositoryDashboard
import kotlinx.coroutines.launch

class DashboardViewModel(private val repo: RepositoryDashboard) : ViewModel() {
    var data by mutableStateOf<DashboardData?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load() {
        if (loading) return
        loading = true
        viewModelScope.launch {
            when (val r = repo.load()) {
                is ApiResult.Success -> {
                    data = r.data
                    error = null
                }
                is ApiResult.Failure -> error = r.message
            }
            loading = false
        }
    }
}