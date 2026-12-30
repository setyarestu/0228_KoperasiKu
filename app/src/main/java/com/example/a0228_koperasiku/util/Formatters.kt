package com.example.a0228_koperasiku.util

import java.text.NumberFormat
import java.util.Locale

private val rupiahLocale = Locale("id", "ID")
fun formatRupiah(amount: Double): String = NumberFormat.getCurrencyInstance(rupiahLocale).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}.format(amount)
fun formatPercent(value: Double): String = "%"
