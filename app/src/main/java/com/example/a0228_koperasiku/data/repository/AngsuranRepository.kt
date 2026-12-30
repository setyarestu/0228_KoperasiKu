package com.example.a0228_koperasiku.data.repository

import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.AngsuranDto
import com.example.a0228_koperasiku.data.remote.toApiResult

class AngsuranRepository(private val api: KoperasiApiService) {
    suspend fun getAngsuran(pinjamanId: Int): ApiResult<List<AngsuranDto>> = try { api.getAngsuran(pinjamanId).toApiResult() } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal memuat angsuran") }
    suspend fun bayarAngsuran(id: Int): ApiResult<AngsuranDto> = try { api.bayarAngsuran(id).toApiResult() } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal membayar angsuran") }
}
