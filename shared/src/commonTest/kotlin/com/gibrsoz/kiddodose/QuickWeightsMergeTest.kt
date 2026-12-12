package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.viewmodel.MAX_QUICK_WEIGHTS
import com.gibrsoz.kiddodose.viewmodel.mergeQuickWeight
import kotlin.test.Test
import kotlin.test.assertEquals

class QuickWeightsMergeTest {

    @Test
    fun newWeightGoesFirst() {
        val current = listOf(12f, 15f, 18f)
        assertEquals(listOf(20f, 12f, 15f, 18f), mergeQuickWeight(current, 20f, MAX_QUICK_WEIGHTS))
    }

    @Test
    fun duplicateIsMovedToFront_notDuplicated() {
        val current = listOf(12f, 15f, 18f)
        assertEquals(listOf(15f, 12f, 18f), mergeQuickWeight(current, 15f, MAX_QUICK_WEIGHTS))
    }

    @Test
    fun capKeepsMostRecentAndDropsLeastRecent() {
        val current = List(8) { it.toFloat() } // [0..7], 0 being most recent
        val merged = mergeQuickWeight(current, 99f, MAX_QUICK_WEIGHTS)

        assertEquals(MAX_QUICK_WEIGHTS, merged.size)
        assertEquals(99f, merged.first())
        // Least recently used (7f, the tail) falls off.
        assertEquals(listOf(99f, 0f, 1f, 2f, 3f, 4f, 5f, 6f), merged)
    }

    @Test
    fun emptyCurrentYieldsSingleEntry() {
        assertEquals(listOf(14.5f), mergeQuickWeight(emptyList(), 14.5f, MAX_QUICK_WEIGHTS))
    }

    @Test
    fun maxSmallerThanCurrentStillTrimsToMax() {
        val current = List(10) { (it + 1).toFloat() }
        val merged = mergeQuickWeight(current, 50f, max = 4)

        assertEquals(listOf(50f, 1f, 2f, 3f), merged)
    }
}
