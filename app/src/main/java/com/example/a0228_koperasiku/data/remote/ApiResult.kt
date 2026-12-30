package com.example.a0228_koperasiku.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

@Serializable
private data class ErrorBody(val message: String? = null, val error: String? = null)
private val errorJson = Json { ignoreUnknownKeys = true }

fun <T> Response<T>.toApiResult(): ApiResult<T> =
    if (isSuccessful) {
        val body = body()
        if (body != null) ApiResult.Success(body) else ApiResult.Error("Respons server kosong", code())
    } else {
        val raw = errorBody()?.string().orEmpty()
        val parsed = runCatching { errorJson.decodeFromString<ErrorBody>(raw) }.getOrNull()
        ApiResult.Error(parsed?.message ?: parsed?.error ?: "Terjadi kesalahan (${code()})", code())
    }