package com.example.a0228_koperasiku.ui.theme

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    return "Rp ${nf.format(amount)}"
}

fun formatShortDate(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    return raw.take(10)
}