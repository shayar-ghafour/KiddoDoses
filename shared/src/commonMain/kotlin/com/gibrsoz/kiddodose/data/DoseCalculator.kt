package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.Drug

/**
 * Pure v2 dose calculation: daily totals divided by a structured interval.
 *
 * - An age band wins if it matches (half-open [fromMonths, toMonths)), otherwise
 *   weight-based dosing applies.
 * - [selectedMgPerKg] comes from the dose slider (defaults to mgPerKg.min);
 *   [intervalHours] comes from the interval picker and must be in allowedIntervals
 *   (anything else falls back to the default interval).
 * - PER_DAY: mgPerDose = selectedMgPerKg * weightKg / dosesPerDay (daily total constant).
 * - PER_DOSE: mgPerDose = selectedMgPerKg * weightKg (loading doses, PRN boluses).
 * - Three independent maxima, each reported distinctly via [CappedBy].
 */
fun calculate(
    drug: Drug,
    weightKg: Double?,
    ageMonths: Int?,
    selectedMgPerKg: Double? = null,
    intervalHours: Int? = null
): DoseResult {
    val concentration = drug.concentrations.firstOrNull() ?: return DoseResult.EMPTY
    val mgPerMl = concentration.mgPerMl
    if (mgPerMl <= 0.0) return DoseResult.EMPTY

    if (ageMonths != null) {
        val band = drug.ageDoses?.firstOrNull { ageMonths >= it.fromMonths &&
            (it.toMonths == null || ageMonths < it.toMonths) }
        if (band != null) {
            val totalMg = band.doseMl * mgPerMl
            return DoseResult(
                mgPerDose = totalMg,
                mgPerDay = null,
                dosesPerDay = null,
                volumeMl = band.doseMl,
                ageBased = true,
                dosingLabel = "Age: ${band.label}"
            )
        }
    }

    val weightDose = drug.weightDose ?: return DoseResult.EMPTY
    if (weightKg == null || weightKg <= 0.0) return DoseResult.EMPTY

    val selected = selectedMgPerKg ?: weightDose.minMgPerKg
    val requested = intervalHours ?: drug.defaultInterval
    val interval = if (drug.allowedIntervals.contains(requested)) requested else drug.defaultInterval
    if (interval <= 0) return DoseResult.EMPTY
    val dosesPerDay = 24.0 / interval

    var mgPerDose = if (drug.basis == DosingBasis.PER_DAY) {
        selected * weightKg / dosesPerDay
    } else {
        selected * weightKg
    }
    var cappedBy: CappedBy? = null
    drug.maxPerDose?.let { cap ->
        if (mgPerDose > cap) {
            mgPerDose = cap
            cappedBy = CappedBy.PER_DOSE
        }
    }

    var mgPerDay = mgPerDose * dosesPerDay
    var dailyCap: Double? = null
    var dailyCapBy: CappedBy? = null
    drug.maxPerDay?.let { cap ->
        if (mgPerDay > cap && (dailyCap == null || cap < dailyCap)) {
            dailyCap = cap
            dailyCapBy = CappedBy.PER_DAY
        }
    }
    drug.maxPerKgPerDay?.let { capPerKg ->
        val cap = capPerKg * weightKg
        if (mgPerDay > cap && (dailyCap == null || cap < dailyCap)) {
            dailyCap = cap
            dailyCapBy = CappedBy.PER_KG_PER_DAY
        }
    }
    val finalDailyCap = dailyCap
    if (finalDailyCap != null) {
        mgPerDay = finalDailyCap
        mgPerDose = mgPerDay / dosesPerDay
        cappedBy = dailyCapBy
    }

    return DoseResult(
        basis = drug.basis,
        mgPerDose = mgPerDose,
        mgPerDay = mgPerDay,
        dosesPerDay = dosesPerDay,
        volumeMl = mgPerDose / mgPerMl,
        cappedBy = cappedBy
    )
}
