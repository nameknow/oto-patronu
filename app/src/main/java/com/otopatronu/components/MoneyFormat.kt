package com.otopatronu.components

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object MoneyFormat {
    private val trSymbols = DecimalFormatSymbols(Locale.forLanguageTag("tr-TR")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val intFormatter = DecimalFormat("#,##0", trSymbols)
    private val repFormatter = DecimalFormat("0.0", trSymbols)

    fun tl(amount: Long): String {
        val sign = if (amount < 0L) "-" else ""
        return "${sign}\u20BA${intFormatter.format(abs(amount))}"
    }

    fun tlSigned(amount: Long): String {
        val prefix = when {
            amount > 0L -> "+"
            amount < 0L -> "-"
            else -> ""
        }
        return "${prefix}\u20BA${intFormatter.format(abs(amount))}"
    }

    fun tlCompact(amount: Long): String {
        val absVal = abs(amount)
        val sign = if (amount < 0L) "-" else ""
        return when {
            absVal >= 1_000_000L -> {
                val m = absVal / 1_000_000.0
                "${sign}\u20BA${String.format(Locale.forLanguageTag("tr-TR"), "%.2fM", m)}"
            }
            absVal >= 1_000L -> "${sign}\u20BA${intFormatter.format(absVal / 1_000L)}B"
            else -> tl(amount)
        }
    }

    fun km(value: Int): String = "${intFormatter.format(value.coerceAtLeast(0))} km"

    fun percent(value: Int): String = "%$value"

    fun reputation(value: Double): String = repFormatter.format(value.coerceIn(0.0, 5.0))
}
