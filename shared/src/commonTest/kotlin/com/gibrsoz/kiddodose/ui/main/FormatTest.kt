package com.gibrsoz.kiddodose.ui.main

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatTest {

    @Test
    fun formatNumber_rendersTwoDecimals() {
        assertEquals("0.04", formatNumber(0.04))
        assertEquals("3.75", formatNumber(3.75))
        assertEquals("0.02", formatNumber(0.02))
    }

    @Test
    fun formatNumber_trimsTrailingZeros() {
        assertEquals("5", formatNumber(5.0))
        assertEquals("12.5", formatNumber(12.5))
        assertEquals("3.7", formatNumber(3.70))
    }

    @Test
    fun formatNumber_roundsBeyondTwoDecimals() {
        assertEquals("0.14", formatNumber(0.145))
        assertEquals("0.15", formatNumber(0.146))
    }

    @Test
    fun formatNumber_zero() {
        assertEquals("0", formatNumber(0.0))
    }

    @Test
    fun formatNumber_groupsThousands() {
        assertEquals("1,000", formatNumber(1000.0))
        assertEquals("100,000", formatNumber(100000.0))
        assertEquals("600,000", formatNumber(600000.0))
        assertEquals("2,400,000", formatNumber(2400000.0))
        assertEquals("1,234.5", formatNumber(1234.5))
    }
}
