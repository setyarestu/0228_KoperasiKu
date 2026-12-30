package com.example.a0228_koperasiku.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SimpananDto(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("jenis_simpanan_id") val jenisSimpananId: Int,
    val tipe: String, // setor / tarik
    val nominal: Double,
    val keterangan: String? = null,
    val tanggal: String? = null,
    @SerialName("jenis_simpanan") val jenisSimpanan: JenisSimpananDto? = null
)

@Serializable
data class SimpananRequest(
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("jenis_simpanan_id") val jenisSimpananId: Int,
    val tipe: String,
    val nominal: Double,
    val keterangan: String? = null
)

@Serializable
data class JenisSaldoDto(
    @SerialName("jenis_simpanan_id") val jenisSimpananId: Int,
    val nama: String,
    val saldo: Double
)

@Serializable
data class RekapSimpananDto(
    @SerialName("total_saldo") val totalSaldo: Double = 0.0,
    @SerialName("per_jenis") val perJenis: List<JenisSaldoDto> = emptyList()
)


