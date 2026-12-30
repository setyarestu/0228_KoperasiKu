package com.example.a0228_koperasiku.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PinjamanDto(
    val id: Int = 0,
    @SerialName("user_id") val userId: Int = 0,
    val jumlah: Double = 0.0,
    @SerialName("tenor_bulan") val tenorBulan: Int = 0,
    @SerialName("bunga_persen") val bungaPersen: Double = 1.0,
    val tujuan: String = "",
    val status: String = "",
    @SerialName("alasan_penolakan") val alasanPenolakan: String? = null,
    @SerialName("dokumen_path") val dokumenPath: String? = null,
    @SerialName("tanggal_pengajuan") val tanggalPengajuan: String? = null,
    @SerialName("disetujui_oleh") val disetujuiOleh: Int? = null,
    @SerialName("nama_anggota") val namaAnggota: String? = null,
    val message: String? = null
)

@Serializable
data class AjukanPinjamanRequest(
    val jumlah: Double,
    @SerialName("tenor_bulan") val tenorBulan: Int,
    val tujuan: String,
    @SerialName("dokumen_path") val dokumenPath: String = "uploads/pengajuan.pdf"
)

@Serializable
data class UpdatePinjamanRequest(
    val jumlah: Double,
    @SerialName("tenor_bulan") val tenorBulan: Int,
    val tujuan: String,
    @SerialName("dokumen_path") val dokumenPath: String = "uploads/pengajuan.pdf"
)

@Serializable
data class SetujuiPinjamanRequest(
    @SerialName("bunga_persen") val bungaPersen: Double = 1.0
)

@Serializable
data class AngsuranDto(
    val id: Int = 0,
    @SerialName("pinjaman_id") val pinjamanId: Int = 0,
    @SerialName("angsuran_ke") val angsuranKe: Int = 0,
    val nominal: Double = 0.0,
    @SerialName("jatuh_tempo") val jatuhTempo: String? = null,
    val status: String = "",
    @SerialName("tanggal_bayar") val tanggalBayar: String? = null
)