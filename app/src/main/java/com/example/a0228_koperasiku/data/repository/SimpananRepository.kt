package com.example.a0228_koperasiku.data.repository

import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.remote.toApiResult

class SimpananRepository(private val api: KoperasiApiService) {
    suspend fun getSimpanan(): ApiResult<List<SimpananDto>> = try { api.getSimpanan().toApiResult() } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal memuat simpanan") }
    suspend fun getJenisSimpanan(): ApiResult<List<JenisSimpananDto>> = try { api.getJenisSimpanan().toApiResult() } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal memuat jenis simpanan") }
    suspend fun createJenisSimpanan(nama: String, keterangan: String?, nominalDefault: Double?): ApiResult<JenisSimpananDto> = try {
        api.createJenisSimpanan(JenisSimpananDto(0, nama.trim(), keterangan?.takeIf { it.isNotBlank() }, nominalDefault)).toApiResult()
    } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal menambah jenis simpanan") }
    suspend fun createTransaksi(req: SimpananRequest): ApiResult<SimpananDto> = try { api.createSimpanan(req).toApiResult() } catch (e: Exception) { ApiResult.Error(e.message ?: "Gagal menyimpan transaksi") }
}
