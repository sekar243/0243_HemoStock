package com.example.hemostock.repositori

import com.example.hemostock.apiservice.ServiceApiAuth
import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.local.MSG_SESI_BERAKHIR
import com.example.hemostock.local.SessionManager
import com.example.hemostock.local.TokenManager
import com.example.hemostock.modeldata.ApiError
import com.example.hemostock.modeldata.ApiResponse
import com.example.hemostock.modeldata.LoginRequest
import com.example.hemostock.modeldata.RegisterRequest
import com.example.hemostock.modeldata.User
import com.google.gson.Gson
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class RepositoryAuth(
    private val authApi: ServiceApiAuth,
    private val api: ServiceApiHemoStock,
    private val tokenManager: TokenManager,
    private val session: SessionManager,
    private val gson: Gson,
) {
    suspend fun login(username: String, password: String): ApiResult<User> =
        when (val r = safeData(gson) { authApi.login(LoginRequest(username.trim(), password)) }) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                tokenManager.save(r.data.accessToken, r.data.refreshToken)
                session.setUser(r.data.user)
                session.clearNotice()
                ApiResult.Success(r.data.user)
            }
        }

    suspend fun register(req: RegisterRequest): ApiResult<String> =
        safeMessage(gson) { authApi.register(req) }

    suspend fun restoreSession(): ApiResult<User> {
        if (!tokenManager.hasSession) return ApiResult.Failure("")
        return when (val r = safeData(gson) { api.me() }) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                session.setUser(r.data)
                r
            }
        }
    }

    fun logout() = session.logout()
}

const val MSG_TIDAK_TERHUBUNG = "Tidak dapat terhubung ke internet. Periksa koneksi Anda lalu coba lagi."
const val MSG_TIMEOUT = "Server tidak merespons. Silakan coba lagi."
const val MSG_SERVER = "Terjadi gangguan pada server. Silakan coba beberapa saat lagi."

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()

    data class Failure(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
        val httpCode: Int? = null,
    ) : ApiResult<Nothing>()
}

suspend fun <T> safeCall(gson: Gson, block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val parsed = try {
            e.response()?.errorBody()?.string()?.let { gson.fromJson(it, ApiError::class.java) }
        } catch (ex: Exception) {
            null
        }
        val code = e.code()
        val message = when {
            code >= 500 -> MSG_SERVER
            !parsed?.message.isNullOrBlank() -> parsed?.message!!
            code == 401 -> MSG_SESI_BERAKHIR
            code == 404 -> "Data tidak ditemukan."
            code == 403 -> "Anda tidak memiliki izin untuk mengakses fitur ini."
            else -> MSG_SERVER
        }
        ApiResult.Failure(message, parsed?.errors.orEmpty(), code)
    } catch (e: SocketTimeoutException) {
        ApiResult.Failure(MSG_TIMEOUT)
    } catch (e: IOException) {
        ApiResult.Failure(MSG_TIDAK_TERHUBUNG)
    } catch (e: Exception) {
        ApiResult.Failure(MSG_SERVER)
    }

suspend fun <T : Any> safeData(gson: Gson, block: suspend () -> ApiResponse<T>): ApiResult<T> =
    when (val r = safeCall(gson, block)) {
        is ApiResult.Failure -> r
        is ApiResult.Success -> r.data.data?.let { ApiResult.Success(it, r.data.message) } ?: ApiResult.Failure(MSG_SERVER)
    }

suspend fun safeMessage(gson: Gson, block: suspend () -> ApiResponse<Any>): ApiResult<String> =
    when (val r = safeCall(gson, block)) {
        is ApiResult.Failure -> r
        is ApiResult.Success -> ApiResult.Success(r.data.message.orEmpty(), r.data.message)
    }