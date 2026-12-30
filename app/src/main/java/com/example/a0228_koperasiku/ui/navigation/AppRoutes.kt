package com.example.a0228_koperasiku.ui.navigation

object AppRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val SIMPANAN = "simpanan"
    const val JENIS_SIMPANAN = "jenis_simpanan"
    const val PINJAMAN = "pinjaman"
    const val ANGSURAN = "angsuran/{pinjamanId}"
    const val ANGGOTA = "anggota"

    fun angsuran(pinjamanId: Int): String = "angsuran/"
}


