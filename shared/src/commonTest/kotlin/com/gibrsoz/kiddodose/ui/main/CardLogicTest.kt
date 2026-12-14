package com.gibrsoz.kiddodose.ui.main

import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.Concentration
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.DosingType
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugForm
import com.gibrsoz.kiddodose.data.models.WeightDose
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CardLogicTest {

    private fun weightDrug(
        id: String,
        min: Double,
        max: Double? = null,
        basis: DosingBasis = DosingBasis.PER_DAY,
        intervals: List<Int> = listOf(8),
        maxPerDose: Double? = null,
        maxPerDay: Double? = null,
        maxPerKgPerDay: Double? = null
    ): Drug = Drug(
        id = id,
        genericName = id,
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(min, max),
        frequency = "Every 8 hours",
        basis = basis,
        allowedIntervals = intervals,
        defaultInterval = intervals.first(),
        maxPerDose = maxPerDose,
        maxPerDay = maxPerDay,
        maxPerKgPerDay = maxPerKgPerDay
    )

    // basisLine (§6.2 — show the basis)

    @Test
    fun basisLine_perDay_showsDailyDividedIntoDoses() {
        val drug = weightDrug("vanco", 40.0, 60.0)
        assertEquals(
            "40 mg/kg a day ÷ 3 doses (every 8 h) = 13.33 mg/kg each dose",
            basisLine(drug, selectedMgPerKg = 40.0, intervalHours = 8)
        )
    }

    @Test
    fun basisLine_perDay_twelveHourInterval_twoDoses() {
        val drug = weightDrug("amoxil", 20.0, 45.0, intervals = listOf(8, 12))
        assertEquals(
            "20 mg/kg a day ÷ 2 doses (every 12 h) = 10 mg/kg each dose",
            basisLine(drug, selectedMgPerKg = 20.0, intervalHours = 12)
        )
    }

    @Test
    fun basisLine_perDose_statesNoDailyTotal() {
        val drug = weightDrug("adr", 0.01, null, basis = DosingBasis.PER_DOSE, intervals = listOf(24))
        assertEquals(
            "0.01 mg/kg each dose · no daily total",
            basisLine(drug, selectedMgPerKg = 0.01, intervalHours = 24)
        )
    }

    @Test
    fun basisLine_noWeightDose_returnsNull() {
        val drug = weightDrug("zinc", 1.0, 2.0).copy(weightDose = null)
        assertNull(basisLine(drug, selectedMgPerKg = 1.0, intervalHours = 24))
    }

    // slipAlternative (§6.6)

    @Test
    fun slip_decimalSlipSuggestsTenths() {
        assertEquals(7.5, slipAlternative(75.0) ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(4.5, slipAlternative(45.0) ?: Double.NaN, absoluteTolerance = 1e-9)
    }

    @Test
    fun slip_ordinaryWeights_notFlagged() {
        assertNull(slipAlternative(7.5))
        assertNull(slipAlternative(10.0))
        assertNull(slipAlternative(20.0))
        assertNull(slipAlternative(30.0))
        assertNull(slipAlternative(34.9))
    }

    // capMessage (§6.5 — specific, not generic)

    @Test
    fun capMessage_namesWhichBoundFired() {
        val perDose = weightDrug("a", 1.0, 2.0, maxPerDose = 1000.0)
        assertEquals(
            "Capped at 1,000 mg per dose",
            capMessage(perDose, DoseResult(cappedBy = CappedBy.PER_DOSE))
        )
        val perDay = weightDrug("b", 1.0, 2.0, maxPerDay = 2000.0)
        assertEquals(
            "Capped at 2,000 mg/day",
            capMessage(perDay, DoseResult(cappedBy = CappedBy.PER_DAY))
        )
        val perKg = weightDrug("c", 1.0, 2.0, maxPerKgPerDay = 60.0)
        assertEquals(
            "Capped at 60 mg/kg/day",
            capMessage(perKg, DoseResult(cappedBy = CappedBy.PER_KG_PER_DAY))
        )
        assertNull(capMessage(perDose, DoseResult(cappedBy = null)))
    }

    // dailyPercentOfMax (§6.5 per-day row)

    @Test
    fun dailyPercent_tracksMaximum() {
        assertEquals(50, dailyPercentOfMax(mgPerDay = 900.0, weightKg = 30.0, maxPerKgPerDay = 60.0))
        assertEquals(100, dailyPercentOfMax(mgPerDay = 1800.0, weightKg = 30.0, maxPerKgPerDay = 60.0))
    }

    // sliderUpperBound (§6.3 — slider must not breach a per-dose ceiling)

    @Test
    fun sliderBound_noCap_returnsRangeTop() {
        val drug = weightDrug("amoxil", 20.0, 45.0)
        assertEquals(45.0, sliderUpperBound(drug, weightKg = 20.0, intervalHours = 8) ?: Double.NaN,
            absoluteTolerance = 1e-9)
    }

    @Test
    fun sliderBound_perDoseCap_clampsRange() {
        val drug = weightDrug("vanco", 40.0, 60.0, maxPerDose = 1000.0)
        // 20 kg: 1000 mg x 3 doses / 20 kg = 150 -> range top 60 stands.
        assertEquals(60.0, sliderUpperBound(drug, weightKg = 20.0, intervalHours = 8) ?: Double.NaN,
            absoluteTolerance = 1e-9)
        // 60 kg: 1000 x 3 / 60 = 50 -> slider ends at 50, the cap can never fire.
        assertEquals(50.0, sliderUpperBound(drug, weightKg = 60.0, intervalHours = 8) ?: Double.NaN,
            absoluteTolerance = 1e-9)
    }

    @Test
    fun sliderBound_noWeightDose_returnsNull() {
        val drug = weightDrug("zinc", 1.0, 2.0).copy(weightDose = null)
        assertNull(sliderUpperBound(drug, weightKg = 10.0, intervalHours = 24))
    }

    // frequencyLine (§6.4)

    @Test
    fun frequencyLine_formats() {
        assertEquals("Once daily", frequencyLine(24))
        assertEquals("Every 8 hours · 3 doses/day", frequencyLine(8, 3.0))
        assertEquals("Every 8 hours", frequencyLine(8, null))
    }

    // FIXED basis: absolute units each dose (nystatin)

    @Test
    fun doseUnit_readsConcentrationUnit() {
        assertEquals("mg", doseUnit(weightDrug("amoxil", 20.0, 45.0)))
        val nystatin = weightDrug("nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED)
            .copy(concentrations = listOf(Concentration(100000.0, "unit", 1.0, "ml")))
        assertEquals("units", doseUnit(nystatin))
    }

    @Test
    fun basisLine_fixed_isNotWeightBased() {
        val drug = weightDrug("nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED,
            intervals = listOf(6, 8))
            .copy(concentrations = listOf(Concentration(100000.0, "unit", 1.0, "ml")))
        assertEquals(
            "200,000 units each dose · fixed, not weight-based",
            basisLine(drug, selectedMgPerKg = 200000.0, intervalHours = 6)
        )
    }

    @Test
    fun sliderBound_fixed_keepsFullRangeWhateverTheWeight() {
        val drug = weightDrug("nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED,
            maxPerDose = 600000.0)
        // A per-dose cap must not shrink an absolute range, however heavy the child.
        assertEquals(600000.0, sliderUpperBound(drug, weightKg = 40.0, intervalHours = 6) ?: Double.NaN,
            absoluteTolerance = 1e-9)
    }

    @Test
    fun capMessage_usesUnitsForUnitBasedDrugs() {
        val drug = weightDrug("nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED,
            maxPerDose = 600000.0)
            .copy(concentrations = listOf(Concentration(100000.0, "unit", 1.0, "ml")))
        assertEquals(
            "Capped at 600,000 units per dose",
            capMessage(drug, DoseResult(cappedBy = CappedBy.PER_DOSE))
        )
    }
}
