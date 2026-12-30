package com.example.a0228_koperasiku.di

import com.example.a0228_koperasiku.data.local.TokenStore
import com.example.a0228_koperasiku.data.remote.ApiConfig
import com.example.a0228_koperasiku.data.remote.AuthInterceptor
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.TokenAuthenticator
import com.example.a0228_koperasiku.data.repository.AngsuranRepository
import com.example.a0228_koperasiku.data.repository.AuthRepository
import com.example.a0228_koperasiku.data.repository.PinjamanRepository
import com.example.a0228_koperasiku.data.repository.SimpananRepository
import com.example.a0228_koperasiku.viewmodel.AnggotaViewModel
import com.example.a0228_koperasiku.viewmodel.AngsuranViewModel
import com.example.a0228_koperasiku.viewmodel.AuthViewModel
import com.example.a0228_koperasiku.viewmodel.DashboardViewModel
import com.example.a0228_koperasiku.viewmodel.PinjamanViewModel
import com.example.a0228_koperasiku.viewmodel.SimpananViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(private val tokenStore: TokenStore) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val refreshApi: KoperasiApiService by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(KoperasiApiService::class.java)
    }

    val apiService: KoperasiApiService by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore) { refreshApi })
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(KoperasiApiService::class.java)
    }

    val authRepository: AuthRepository by lazy { AuthRepository(apiService, tokenStore) }
    val simpananRepository: SimpananRepository by lazy { SimpananRepository(apiService) }
    val pinjamanRepository: PinjamanRepository by lazy { PinjamanRepository(apiService) }
    val angsuranRepository: AngsuranRepository by lazy { AngsuranRepository(apiService) }

    val authViewModel: AuthViewModel by lazy { AuthViewModel(authRepository) }
    val dashboardViewModel: DashboardViewModel by lazy { DashboardViewModel(apiService) }
    val simpananViewModel: SimpananViewModel by lazy { SimpananViewModel(simpananRepository) }
    val pinjamanViewModel: PinjamanViewModel by lazy { PinjamanViewModel(pinjamanRepository) }
    val angsuranViewModel: AngsuranViewModel by lazy { AngsuranViewModel(angsuranRepository) }
    val anggotaViewModel: AnggotaViewModel by lazy { AnggotaViewModel(apiService) }
}