package com.gibrsoz.kiddodose.ui.main

import kotlin.math.roundToInt

/** Renders a Double rounded to two decimals, trimming trailing zeros. */
internal fun formatNumber(n: Double): String {
    val hundredths = (n * 100).roundToInt()
    val frac = hundredths % 100
    return when {
        frac == 0 -> "${hundredths / 100}"
        frac % 10 == 0 -> "${hundredths / 100}.${frac / 10}"
        else -> "${hundredths / 100}.${frac.toString().padStart(2, '0')}"
    }
}