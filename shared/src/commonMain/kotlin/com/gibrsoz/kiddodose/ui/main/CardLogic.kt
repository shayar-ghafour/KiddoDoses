package com.gibrsoz.kiddodose.ui.main

import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.Drug
import kotlin.math.roundToInt

private val PARACETAMOL_IDS = setOf("adol_125", "adol_250", "paracetamol_amp", "paracetamol_vial")
private val IBUPROFEN_IDS = setOf("ibuprofen_100", "ibuprofen_drops")
private const val MEFENAMIC_ID = "ponstan"

/**
 * Basis line (§6.2). Null when there is no weight-based dosing to explain.
 * PER_DAY shows the daily total divided into per-dose figures; PER_DOSE states
 * there is no daily total so it must never be divided by a frequency.
 */
internal fun basisLine(drug: Drug, selectedMgPerKg: Double, intervalHours: Int): String? {
    if (drug.weightDose == null) return null
    return if (drug.basis == DosingBasis.PER_DAY) {
        val dosesPerDay = 24.0 / intervalHours
        val perDosePerKg = selectedMgPerKg * intervalHours / 24.0
        "Basis: ${formatNumber(selectedMgPerKg)} mg/kg/DAY ÷ " +
            "${formatNumber(dosesPerDay)} doses (every $intervalHours h) → " +
            "${formatNumber(perDosePerKg)} mg/kg per dose"
    } else {
        "Basis: ${formatNumber(selectedMgPerKg)} mg/kg per dose (no daily total)"
    }
}

/**
 * Age safety guards (§6.6). Returns the block reason, or null when dosing may proceed.
 * A null age cannot block — without an age there is nothing to check against.
 */
internal fun ageBlockReason(drugId: String, ageMonths: Int?): String? {
    if (ageMonths == null) return null
    if (ageMonths < 1) return "Not for use under 1 month of age."
    if (drugId in PARACETAMOL_IDS && ageMonths < 3) {
        return "Paracetamol is not for use under 3 months of age."
    }
    if ((drugId in IBUPROFEN_IDS || drugId == MEFENAMIC_ID) && ageMonths < 6) {
        return "Not for use under 6 months of age."
    }
    return null
}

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
    CappedBy.PER_DOSE -> drug.maxPerDose?.let { "Capped at ${formatNumber(it)} mg per dose" }
    CappedBy.PER_DAY -> drug.maxPerDay?.let { "Capped at ${formatNumber(it)} mg/day" }
    CappedBy.PER_KG_PER_DAY -> drug.maxPerKgPerDay?.let { "Capped at ${formatNumber(it)} mg/kg/day" }
    null -> null
}

/** Percent of the mg/kg/day maximum the current daily total represents. */
internal fun dailyPercentOfMax(mgPerDay: Double, weightKg: Double, maxPerKgPerDay: Double): Int {
    if (weightKg <= 0.0 || maxPerKgPerDay <= 0.0) return 0
    return ((mgPerDay / (maxPerKgPerDay * weightKg)) * 100.0).roundToInt()
}

/**
 * Slider upper bound (§6.3): the slider must not be able to breach a per-dose
 * ceiling, so its range ends where the per-dose cap would fire. Null when there
 * is no weight-based range to slide over.
 */
internal fun sliderUpperBound(drug: Drug, weightKg: Double, intervalHours: Int): Double? {
    val range = drug.weightDose ?: return null
    val top = range.maxMgPerKg ?: range.minMgPerKg
    val cap = drug.maxPerDose ?: return top
    if (weightKg <= 0.0 || intervalHours <= 0) return top
    val dosesPerDay = 24.0 / intervalHours
    val allowed = if (drug.basis == DosingBasis.PER_DAY) cap * dosesPerDay / weightKg else cap / weightKg
    return maxOf(range.minMgPerKg, minOf(top, allowed))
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
