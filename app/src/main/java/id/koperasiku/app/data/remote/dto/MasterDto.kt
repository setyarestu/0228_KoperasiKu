package id.koperasiku.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerialName("no_hp") val noHp: String? = null,
    val alamat: String? = null,
    val status: String? = null
)

@Serializable
data class JenisSimpananDto(
    val id: Int,
    val nama: String,
    val keterangan: String? = null,
    @SerialName("nominal_default") val nominalDefault: Double? = null
)
