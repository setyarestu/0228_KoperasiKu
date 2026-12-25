package id.koperasiku.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PinjamanDto(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    val nominal: Double,
    val tenor: Int,
    @SerialName("bunga_persen") val bungaPersen: Double = 1.0,
    val status: String,
    val keterangan: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AjukanPinjamanRequest(
    val nominal: Double,
    val tenor: Int,
    val keterangan: String? = null
)

@Serializable
data class SetujuiPinjamanRequest(
    @SerialName("bunga_persen") val bungaPersen: Double = 1.0
)

@Serializable
data class AngsuranDto(
    val id: Int,
    @SerialName("pinjaman_id") val pinjamanId: Int,
    @SerialName("angsuran_ke") val angsuranKe: Int,
    val nominal: Double,
    @SerialName("jatuh_tempo") val jatuhTempo: String? = null,
    val status: String,
    @SerialName("tanggal_bayar") val tanggalBayar: String? = null
)
