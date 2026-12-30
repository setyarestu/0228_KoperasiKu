package com.example.a0228_koperasiku.data.repository

import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.remote.toApiResult

class PinjamanRepository(private val api: KoperasiApiService) {
    suspend fun getPinjaman(): ApiResult<List<PinjamanDto>> = try {
        api.getPinjaman().toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal memuat pinjaman")
    }

    suspend fun ajukanPinjaman(
        nominal: Double,
        tenor: Int,
        keterangan: String?,
        dokumenPath: String = "uploads/pengajuan.pdf"
    ): ApiResult<PinjamanDto> = try {
        val tujuanFix = keterangan?.trim()?.takeIf { it.isNotEmpty() } ?: "Keperluan anggota"
        api.ajukanPinjaman(
            AjukanPinjamanRequest(
                jumlah = nominal,
                tenorBulan = tenor,
                tujuan = tujuanFix,
                dokumenPath = dokumenPath.ifBlank { "uploads/pengajuan.pdf" }
            )
        ).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal mengajukan pinjaman")
    }

    suspend fun updatePinjaman(
        id: Int,
        nominal: Double,
        tenor: Int,
        keterangan: String?,
        dokumenPath: String = "uploads/pengajuan.pdf"
    ): ApiResult<PinjamanDto> = try {
        val tujuanFix = keterangan?.trim()?.takeIf { it.isNotEmpty() } ?: "Keperluan anggota"
        api.updatePinjaman(
            id = id,
            body = UpdatePinjamanRequest(
                jumlah = nominal,
                tenorBulan = tenor,
                tujuan = tujuanFix,
                dokumenPath = dokumenPath.ifBlank { "uploads/pengajuan.pdf" }
            )
        ).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal mengubah pinjaman")
    }

    suspend fun deletePinjaman(id: Int): ApiResult<Unit> = try {
        val res = api.deletePinjaman(id)
        if (res.isSuccessful) ApiResult.Success(Unit)
        else ApiResult.Error("Gagal menghapus pinjaman (${res.code()})", res.code())
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menghapus pinjaman")
    }

    suspend fun setujuiPinjaman(id: Int, bungaPersen: Double = 1.0): ApiResult<PinjamanDto> = try {
        api.setujuiPinjaman(id, SetujuiPinjamanRequest(bungaPersen)).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menyetujui pinjaman")
    }

    suspend fun tolakPinjaman(id: Int): ApiResult<PinjamanDto> = try {
        api.tolakPinjaman(id).toApiResult()
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Gagal menolak pinjaman")
    }
}