package com.example.hemostock.apiservice

import com.example.hemostock.local.SessionManager
import com.example.hemostock.local.TokenManager
import com.example.hemostock.modeldata.AkunRequest
import com.example.hemostock.modeldata.ApiResponse
import com.example.hemostock.modeldata.DashboardData
import com.example.hemostock.modeldata.Golongan
import com.example.hemostock.modeldata.Kantong
import com.example.hemostock.modeldata.KantongRequest
import com.example.hemostock.modeldata.LoginData
import com.example.hemostock.modeldata.LoginRequest
import com.example.hemostock.modeldata.Lokasi
import com.example.hemostock.modeldata.RefreshData
import com.example.hemostock.modeldata.RefreshRequest
import com.example.hemostock.modeldata.RegisterRequest
import com.example.hemostock.modeldata.Sumber
import com.example.hemostock.modeldata.User
import kotlinx.serialization.json.JsonElement
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiAuth {
    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<JsonElement>

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("api/v1/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<RefreshData>>
}

// Endpoint yang memerlukan access token
interface ServiceApiHemoStock {
    @GET("api/v1/auth/me")
    suspend fun me(): ApiResponse<User>

    @GET("api/v1/dashboard")
    suspend fun dashboard(): ApiResponse<DashboardData>

    // Kantong darah
    @GET("api/v1/kantong")
    suspend fun kantongList(
        @Query("q") q: String?,
        @Query("id_golongan") idGolongan: Int?,
        @Query("id_lokasi") idLokasi: Int?,
    ): ApiResponse<List<Kantong>>

    @GET("api/v1/kantong/{id}")
    suspend fun kantongDetail(@Path("id") id: Int): ApiResponse<Kantong>

    @POST("api/v1/kantong")
    suspend fun kantongCreate(@Body body: KantongRequest): ApiResponse<Kantong>

    @PUT("api/v1/kantong/{id}")
    suspend fun kantongUpdate(@Path("id") id: Int, @Body body: KantongRequest): ApiResponse<Kantong>

    @DELETE("api/v1/kantong/{id}")
    suspend fun kantongDelete(@Path("id") id: Int): ApiResponse<JsonElement>

    // ----- Golongan Darah -----
    @GET("api/v1/golongan")
    suspend fun golonganList(@Query("q") q: String?): ApiResponse<List<Golongan>>

    @POST("api/v1/golongan")
    suspend fun golonganCreate(@Body body: Map<String, String?>): ApiResponse<Golongan>

    @PUT("api/v1/golongan/{id}")
    suspend fun golonganUpdate(@Path("id") id: Int, @Body body: Map<String, String?>): ApiResponse<Golongan>

    @DELETE("api/v1/golongan/{id}")
    suspend fun golonganDelete(@Path("id") id: Int): ApiResponse<JsonElement>

    // Lokasi Penyimpanan
    @GET("api/v1/lokasi")
    suspend fun lokasiList(@Query("q") q: String?): ApiResponse<List<Lokasi>>

    @POST("api/v1/lokasi")
    suspend fun lokasiCreate(@Body body: Map<String, String?>): ApiResponse<Lokasi>

    @PUT("api/v1/lokasi/{id}")
    suspend fun lokasiUpdate(@Path("id") id: Int, @Body body: Map<String, String?>): ApiResponse<Lokasi>

    @DELETE("api/v1/lokasi/{id}")
    suspend fun lokasiDelete(@Path("id") id: Int): ApiResponse<JsonElement>

    // Sumber Darah
    @GET("api/v1/sumber")
    suspend fun sumberList(@Query("q") q: String?): ApiResponse<List<Sumber>>

    @POST("api/v1/sumber")
    suspend fun sumberCreate(@Body body: Map<String, String?>): ApiResponse<Sumber>

    @PUT("api/v1/sumber/{id}")
    suspend fun sumberUpdate(@Path("id") id: Int, @Body body: Map<String, String?>): ApiResponse<Sumber>

    @DELETE("api/v1/sumber/{id}")
    suspend fun sumberDelete(@Path("id") id: Int): ApiResponse<JsonElement>

    // Akun pengguna (Admin)
    @GET("api/v1/pengguna")
    suspend fun akunList(@Query("q") q: String?): ApiResponse<List<User>>

    @POST("api/v1/pengguna")
    suspend fun akunCreate(@Body body: AkunRequest): ApiResponse<User>

    @PUT("api/v1/pengguna/{id}")
    suspend fun akunUpdate(@Path("id") id: Int, @Body body: AkunRequest): ApiResponse<User>

    @DELETE("api/v1/pengguna/{id}")
    suspend fun akunDelete(@Path("id") id: Int): ApiResponse<JsonElement>
}

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.accessToken
        val request = if (token.isNullOrEmpty()) {
            chain.request()
        } else {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        }
        return chain.proceed(request)
    }
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val authApi: ServiceApiAuth,
    private val session: SessionManager,
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val sentHeader = response.request.header("Authorization") ?: return null
        if (priorResponses(response) >= 2) return null

        val current = tokenManager.accessToken
        if (!current.isNullOrEmpty() && "Bearer $current" != sentHeader) {
            return response.request.newBuilder().header("Authorization", "Bearer $current").build()
        }

        val refresh = tokenManager.refreshToken
        if (refresh.isNullOrEmpty()) {
            session.expire()
            return null
        }

        val result = authApi.refresh(RefreshRequest(refresh)).execute()
        val newToken = result.body()?.data?.accessToken
        if (!result.isSuccessful || newToken.isNullOrEmpty()) {
            if (result.code() in 400..499) session.expire()
            return null
        }
        tokenManager.accessToken = newToken
        return response.request.newBuilder().header("Authorization", "Bearer $newToken").build()
    }

    private fun priorResponses(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}