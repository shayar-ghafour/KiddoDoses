package com.gibrsoz.kiddodose.ui.main

import kotlin.math.roundToInt

/** Renders a Double with at most one decimal, whole numbers without a fraction. */
internal fun formatNumber(n: Double): String {
    val tenths = (n * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}