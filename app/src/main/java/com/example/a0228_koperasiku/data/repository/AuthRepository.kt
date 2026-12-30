package com.example.a0228_koperasiku.data.repository

import com.example.a0228_koperasiku.data.local.TokenStore
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.remote.toApiResult

class AuthRepository(private val api: KoperasiApiService, private val tokenStore: TokenStore) {
    suspend fun login(email: String, password: String): ApiResult<AuthResponse> = try {
        val res = api.login(LoginRequest(email.trim(), password)).toApiResult()
        if (res is ApiResult.Success) {
            val d = res.data
            tokenStore.saveSession(d.accessToken, d.refreshToken.orEmpty(), d.user?.role.orEmpty(), d.user?.id ?: 0, d.user?.nama.orEmpty())
        }
        res
    } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal terhubung ke server") }

    suspend fun register(nama: String, email: String, password: String, noHp: String? = null, alamat: String? = null): ApiResult<AuthResponse> = try {
        api.register(RegisterRequest(nama.trim(), email.trim(), password, noHp?.takeIf { it.isNotBlank() }, alamat?.takeIf { it.isNotBlank() })).toApiResult()
    } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal mendaftar akun") }

    suspend fun logout() {
        runCatching { api.logout() }
        tokenStore.clear()
    }
}
