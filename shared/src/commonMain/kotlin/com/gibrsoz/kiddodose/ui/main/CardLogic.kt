package com.gibrsoz.kiddodose.ui.main

import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.Drug
import kotlin.math.roundToInt

/**
 * Plain-language basis line (§6.2). Null when there is no weight-based dosing to explain.
 * PER_DAY shows the daily total split into per-dose figures; PER_DOSE states
 * there is no daily total so it must never be divided by a frequency.
 */
internal fun basisLine(drug: Drug, selectedMgPerKg: Double, intervalHours: Int): String? {
    if (drug.weightDose == null) return null
    val unit = doseUnit(drug)
    return when (drug.basis) {
        DosingBasis.FIXED ->
            "${formatNumber(selectedMgPerKg)} $unit each dose · fixed, not weight-based"
        DosingBasis.PER_DAY -> {
            val dosesPerDay = 24.0 / intervalHours
            val perDosePerKg = selectedMgPerKg * intervalHours / 24.0
            "${formatNumber(selectedMgPerKg)} mg/kg a day ÷ " +
                "${formatNumber(dosesPerDay)} doses (every $intervalHours h) = " +
                "${formatNumber(perDosePerKg)} mg/kg each dose"
        }
        DosingBasis.PER_DOSE -> "${formatNumber(selectedMgPerKg)} mg/kg each dose · no daily total"
    }
}

/** Display unit for a dose figure — "units" for unit-based concentrations, else "mg". */
internal fun doseUnit(drug: Drug): String =
    if (drug.concentrations.firstOrNull()?.unit == "unit") "units" else "mg"

/**
 * Decimal-slip heuristic (§6.6): 7.5 typed as 75. Returns the candidate intended
 * weight (value ÷ 10) when the entered weight is suspiciously high, else null.
 */
internal fun slipAlternative(weightKg: Double): Double? {
    if (weightKg < 35.0) return null
    val candidate = weightKg / 10.0
    return if (candidate in 2.0..25.0) candidate else null
}

/** Specific cap messaging (§6.5): which bound fired and at what value. */
internal fun capMessage(drug: Drug, result: DoseResult): String? = when (result.cappedBy) {
    CappedBy.PER_DOSE -> drug.maxPerDose?.let { "Capped at ${formatNumber(it)} ${doseUnit(drug)} per dose" }
    CappedBy.PER_DAY -> drug.maxPerDay?.let { "Capped at ${formatNumber(it)} ${doseUnit(drug)}/day" }
    CappedBy.PER_KG_PER_DAY ->
        drug.maxPerKgPerDay?.let { "Capped at ${formatNumber(it)} ${doseUnit(drug)}/kg/day" }
    null -> null
}

/** Percent of the mg/kg/day maximum the current daily total represents. */
internal fun dailyPercentOfMax(mgPerDay: Double, weightKg: Double, maxPerKgPerDay: Double): Int {
    if (weightKg <= 0.0 || maxPerKgPerDay <= 0.0) return 0
    return ((mgPerDay / (maxPerKgPerDay * weightKg)) * 100.0).roundToInt()
}

/** Dose slider granularity: the mg/kg slider moves in 5 mg/kg steps. */
const val DOSE_SLIDER_STEP = 5.0

/**
 * Slider upper bound (§6.3): the slider must not be able to breach a per-dose
 * ceiling, so its range ends where the per-dose cap would fire. Null when there
 * is no weight-based range to slide over.
 */
internal fun sliderUpperBound(drug: Drug, weightKg: Double, intervalHours: Int): Double? {
    val range = drug.weightDose ?: return null
    val top = range.maxMgPerKg ?: range.minMgPerKg
    // An absolute (FIXED) dose does not scale with weight, so no cap can shrink the range.
    if (drug.basis == DosingBasis.FIXED) return top
    val cap = drug.maxPerDose ?: return top
    if (weightKg <= 0.0 || intervalHours <= 0) return top
    val dosesPerDay = 24.0 / intervalHours
    val allowed = if (drug.basis == DosingBasis.PER_DAY) cap * dosesPerDay / weightKg else cap / weightKg
    return maxOf(range.minMgPerKg, minOf(top, allowed))
}

/**
 * Snaps a raw slider position to 5 mg/kg steps anchored at [min].
 * [top] is always reachable as an explicit stop even when it is not on the
 * 5-unit grid; [min] is the default stop. Ranges narrower than one step
 * collapse to just [min] and [top].
 */
internal fun snapDoseToStep(
    value: Double,
    min: Double,
    top: Double,
    step: Double = DOSE_SLIDER_STEP,
): Double {
    if (top <= min || step <= 0.0) return min
    val clamped = value.coerceIn(min, top)
    if (clamped >= top) return top
    if (clamped <= min) return min
    val snapped = min + ((clamped - min) / step).roundToInt() * step
    return snapped.coerceIn(min, top)
}

/** Frequency display derived from the selected interval (the picker offers these only). */
internal fun frequencyLine(intervalHours: Int, dosesPerDay: Double? = null): String {
    val base = if (intervalHours == 24) "Once daily" else "Every $intervalHours hours"
    return if (dosesPerDay != null && intervalHours != 24) {
        "$base · ${formatNumber(dosesPerDay)} doses/day"
    } else {
        base
    }
}
