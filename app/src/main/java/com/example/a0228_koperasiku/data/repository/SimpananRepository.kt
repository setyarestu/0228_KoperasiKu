package com.example.a0228_koperasiku.data.repository

import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.remote.toApiResult

class SimpananRepository(private val api: KoperasiApiService) {
    suspend fun getSimpanan(): ApiResult<List<SimpananDto>> = try {
        api.getSimpanan().toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal memuat simpanan")
    }

    suspend fun getRekapSimpanan(): ApiResult<RekapSimpananDto> = try {
        api.getRekapSimpanan().toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal memuat rekap simpanan")
    }

    suspend fun getJenisSimpanan(): ApiResult<List<JenisSimpananDto>> = try {
        api.getJenisSimpanan().toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal memuat jenis simpanan")
    }

    suspend fun createJenisSimpanan(
        nama: String,
        keterangan: String?,
        nominalDefault: Double?
    ): ApiResult<JenisSimpananDto> = try {
        api.createJenisSimpanan(
            JenisSimpananDto(
                id = 0,
                nama = nama.trim(),
                keterangan = keterangan?.takeIf { it.isNotBlank() },
                nominalDefault = nominalDefault
            )
        ).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menambah jenis simpanan")
    }

    suspend fun createTransaksi(req: SimpananRequest): ApiResult<SimpananCreateResponse> = try {
        api.createSimpanan(req).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menyimpan transaksi")
    }

    suspend fun deleteSimpanan(id: Int): ApiResult<Unit> = try {
        val res = api.deleteSimpanan(id)
        if (res.isSuccessful) ApiResult.Success(Unit)
        else ApiResult.Error("Gagal menghapus simpanan (${res.code()})")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menghapus simpanan")
    }
}