package com.example.a0228_koperasiku.data.remote

import com.example.a0228_koperasiku.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        val skipAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        if (skipAuth) return chain.proceed(req)

        val token = runBlocking { tokenStore.getAccessToken() }.trim()
        val newReq = if (token.isNotEmpty()) {
            req.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            req
        }
        return chain.proceed(newReq)
    }
}