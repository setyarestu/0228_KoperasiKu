package com.example.a0228_koperasiku.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "anggota",
    @SerialName("no_telp") val noHp: String? = null,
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



