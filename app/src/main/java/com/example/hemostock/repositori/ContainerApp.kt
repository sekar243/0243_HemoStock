package com.example.hemostock.repositori

import android.content.Context
import com.google.gson.GsonBuilder
import com.example.hemostock.apiservice.AuthInterceptor
import com.example.hemostock.apiservice.ServiceApiAuth
import com.example.hemostock.apiservice.ServiceApiHemoStock
import com.example.hemostock.apiservice.TokenAuthenticator
import com.example.hemostock.local.FileStorage
import com.example.hemostock.local.SessionManager
import com.example.hemostock.local.TokenManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "http://10.0.2.2:3000/"

class ContainerApp(context: Context) {
    val tokenManager = TokenManager(context)
    val session = SessionManager(tokenManager)
    val fileStorage = FileStorage(context)

    val flash = MutableStateFlow<String?>(null)

    private val gson = GsonBuilder().serializeNulls().create()

    // Batas waktu 15 detik
    private fun baseClient() = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val authApi: ServiceApiAuth = retrofit(baseClient().build()).create(ServiceApiAuth::class.java)

    private val apiClient = baseClient()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, authApi, session))
        .build()

    private val api: ServiceApiHemoStock = retrofit(apiClient).create(ServiceApiHemoStock::class.java)

    val repositoryAuth = RepositoryAuth(authApi, api, tokenManager, session, gson)
    val repositoryDashboard = RepositoryDashboard(api, gson)
    val repositoryKantong = RepositoryKantong(api, gson)
    val repositoryGolongan = RepositoryGolongan(api, gson)
    val repositoryLokasi = RepositoryLokasi(api, gson)
    val repositorySumber = RepositorySumber(api, gson)
    val repositoryAkun = RepositoryAkun(api, gson)
}
