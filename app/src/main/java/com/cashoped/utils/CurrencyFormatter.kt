package com.cashoped.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {

    private val idrLocale = Locale("id", "ID")

    fun formatIdr(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(idrLocale)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatUsd(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        return formatter.format(amount)
    }

    fun formatNumber(value: Long, locale: Locale = Locale.getDefault()): String {
        return NumberFormat.getInstance(locale).format(value)
    }
}
