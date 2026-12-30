package com.example.a0228_koperasiku.data.remote

import com.example.a0228_koperasiku.data.local.TokenStore
import com.example.a0228_koperasiku.data.remote.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApiProvider: () -> KoperasiApiService
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/refresh")) return null

        val refreshToken = runBlocking { tokenStore.getRefreshToken() }.trim()
        if (refreshToken.isEmpty()) return null

        val newToken = runBlocking {
            try {
                val res = refreshApiProvider().refresh(RefreshRequest(refreshToken))
                if (res.isSuccessful && res.body() != null) {
                    val t = res.body()!!.accessToken.trim()
                    if (t.isNotEmpty()) {
                        tokenStore.updateAccessToken(t)
                        t
                    } else {
                        tokenStore.clear()
                        null
                    }
                } else {
                    tokenStore.clear()
                    null
                }
            } catch (_: Exception) {
                null
            }
        } ?: return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}