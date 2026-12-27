package com.example.hemostock.repositori

import android.util.Log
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class RepositoryAuth(
    private val authApi: ServiceApiAuth,
    private val api: ServiceApiHemoStock,
    private val tokenManager: TokenManager,
    private val session: SessionManager,
    private val json: Json,
) {
    suspend fun login(username: String, password: String): ApiResult<User> =
        when (val r = safeData(json) { authApi.login(LoginRequest(username.trim(), password)) }) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> {
                tokenManager.save(r.data.accessToken, r.data.refreshToken)
                session.setUser(r.data.user)
                session.clearNotice()
                ApiResult.Success(r.data.user)
            }
        }

    suspend fun register(req: RegisterRequest): ApiResult<String> =
        safeMessage(json) { authApi.register(req) }

    suspend fun restoreSession(): ApiResult<User> {
        if (!tokenManager.hasSession) return ApiResult.Failure("")
        return when (val r = safeData(json) { api.me() }) {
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

suspend fun <T> safeCall(json: Json, block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val raw = try { e.response()?.errorBody()?.string() } catch (ex: Exception) { null }
        val code = e.code()
        Log.e("HemoStock", "HTTP $code: $raw")
        val parsed = try {
            raw?.let { json.decodeFromString(ApiError.serializer(), it) }
        } catch (ex: Exception) {
            null
        }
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
        Log.e("HemoStock", "Gagal terhubung", e)
        ApiResult.Failure(MSG_TIDAK_TERHUBUNG)
    } catch (e: Exception) {
        Log.e("HemoStock", "Galat tak terduga", e)
        ApiResult.Failure(MSG_SERVER)
    }

suspend fun <T : Any> safeData(json: Json, block: suspend () -> ApiResponse<T>): ApiResult<T> =
    when (val r = safeCall(json, block)) {
        is ApiResult.Failure -> r
        is ApiResult.Success -> r.data.data?.let { ApiResult.Success(it, r.data.message) } ?: ApiResult.Failure(MSG_SERVER)
    }

suspend fun safeMessage(json: Json, block: suspend () -> ApiResponse<JsonElement>): ApiResult<String> =
    when (val r = safeCall(json, block)) {
        is ApiResult.Failure -> r
        is ApiResult.Success -> ApiResult.Success(r.data.message.orEmpty(), r.data.message)
    }