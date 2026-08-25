package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.Drug

/** Pure dose calculation — an age band wins if it matches, otherwise weight-based. */
fun calculate(
    drug: Drug,
    weightKg: Double?,
    ageMonths: Int?
): DoseResult {
    val concentration = drug.concentrations.firstOrNull() ?: return DoseResult.EMPTY
    val mgPerMl = concentration.mgPerMl
    if (mgPerMl <= 0.0) return DoseResult.EMPTY

    if (ageMonths != null) {
        val band = drug.ageDoses?.firstOrNull { ageMonths in it.minMonths..it.maxMonths }
        if (band != null) {
            return DoseResult(
                totalMg = band.doseMl * mgPerMl,
                volumeMl = band.doseMl,
                dosingLabel = "Age: ${band.label}",
                ageBased = true
            )
        }
    }

    val weightDose = drug.weightDose
    if (weightKg != null && weightKg > 0.0 && weightDose != null) {
        var totalMg = weightDose.average * weightKg
        var maxDoseApplied = false
        val maxDose = drug.maxDoseMg
        if (maxDose != null && totalMg > maxDose) {
            totalMg = maxDose
            maxDoseApplied = true
        }
        return DoseResult(
            totalMg = totalMg,
            volumeMl = totalMg / mgPerMl,
            maxDoseApplied = maxDoseApplied
        )
    }

    return DoseResult.EMPTY
}