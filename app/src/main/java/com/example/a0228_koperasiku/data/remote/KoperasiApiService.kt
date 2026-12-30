package com.example.a0228_koperasiku.data.remote

import com.example.a0228_koperasiku.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface KoperasiApiService {
    // Auth
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    // Anggota / Users
    @GET("anggota")
    suspend fun getAnggota(): Response<List<UserDto>>

    // Jenis Simpanan
    @GET("jenis-simpanan")
    suspend fun getJenisSimpanan(): Response<List<JenisSimpananDto>>

    @POST("jenis-simpanan")
    suspend fun createJenisSimpanan(@Body body: JenisSimpananDto): Response<JenisSimpananDto>

    // Simpanan & Rekap
    @GET("simpanan")
    suspend fun getSimpanan(): Response<List<SimpananDto>>

    @GET("simpanan/rekap")
    suspend fun getRekapSimpanan(): Response<RekapSimpananDto>

    @POST("simpanan")
    suspend fun createSimpanan(@Body body: SimpananRequest): Response<SimpananCreateResponse>

    // Pinjaman
    @GET("pinjaman")
    suspend fun getPinjaman(): Response<List<PinjamanDto>>

    @POST("pinjaman")
    suspend fun ajukanPinjaman(@Body body: AjukanPinjamanRequest): Response<PinjamanDto>

    @PUT("pinjaman/{id}")
    suspend fun updatePinjaman(
        @Path("id") id: Int,
        @Body body: UpdatePinjamanRequest
    ): Response<PinjamanDto>

    @DELETE("pinjaman/{id}")
    suspend fun deletePinjaman(@Path("id") id: Int): Response<Unit>

    @DELETE("simpanan/{id}")
    suspend fun deleteSimpanan(@Path("id") id: Int): Response<Unit>

    @PUT("pinjaman/{id}/setujui")
    suspend fun setujuiPinjaman(
        @Path("id") id: Int,
        @Body body: SetujuiPinjamanRequest = SetujuiPinjamanRequest()
    ): Response<PinjamanDto>

    @PUT("pinjaman/{id}/tolak")
    suspend fun tolakPinjaman(@Path("id") id: Int): Response<PinjamanDto>

    // Angsuran
    @GET("pinjaman/{pinjamanId}/angsuran")
    suspend fun getAngsuran(@Path("pinjamanId") pinjamanId: Int): Response<List<AngsuranDto>>

    @PUT("angsuran/{id}/bayar")
    suspend fun bayarAngsuran(@Path("id") id: Int): Response<AngsuranDto>
}