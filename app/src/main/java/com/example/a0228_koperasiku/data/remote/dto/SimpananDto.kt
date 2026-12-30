package com.example.a0228_koperasiku.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SimpananDto(
    val id: Int = 0,
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("jenis_id") val jenisId: Int = 0,
    val tipe: String = "",
    @SerialName("jumlah") val jumlah: Double = 0.0,
    val keterangan: String? = null,
    val tanggal: String? = null,
    @SerialName("nama_anggota") val namaAnggota: String? = null,
    @SerialName("nama_jenis") val namaJenis: String? = null,
    @SerialName("jenis_simpanan") val jenisSimpanan: JenisSimpananDto? = null
)

@Serializable
data class SimpananRequest(
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("jenis_id") val jenisId: Int,
    val tipe: String,
    @SerialName("jumlah") val jumlah: Double,
    val keterangan: String? = null
)

@Serializable
data class SimpananCreateResponse(
    val id: Int = 0,
    @SerialName("saldo_sesudah") val saldoSesudah: Double? = null,
    val message: String? = null
)

@Serializable
data class JenisSaldoDto(
    @SerialName("jenis_id") val jenisId: Int = 0,
    @SerialName("jenis_nama") val jenisNama: String = "",
    @SerialName("total_setor") val totalSetor: Double = 0.0,
    @SerialName("total_tarik") val totalTarik: Double = 0.0,
    val saldo: Double = 0.0
)

@Serializable
data class RekapSimpananDto(
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("total_saldo") val totalSaldo: Double = 0.0,
    @SerialName("per_jenis") val perJenis: List<JenisSaldoDto> = emptyList()
)
