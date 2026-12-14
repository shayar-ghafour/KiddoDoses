package com.gibrsoz.kiddodose.ui.main

import kotlin.math.roundToInt

/**
 * Renders a Double rounded to two decimals, trimming trailing zeros.
 * Thousands are grouped (100000 -> "100,000") so unit-based doses stay readable.
 */
internal fun formatNumber(n: Double): String {
    val hundredths = (n * 100).roundToInt()
    val frac = hundredths % 100
    val whole = groupThousands(hundredths / 100)
    return when {
        frac == 0 -> whole
        frac % 10 == 0 -> "$whole.${frac / 10}"
        else -> "$whole.${frac.toString().padStart(2, '0')}"
    }
}

/** Inserts thousands separators: 1234567 -> "1,234,567". */
private fun groupThousands(value: Int): String {
    val negative = value < 0
    val digits = (if (negative) -value else value).toString()
    if (digits.length <= 3) return if (negative) "-$digits" else digits
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return if (negative) "-$grouped" else grouped
}