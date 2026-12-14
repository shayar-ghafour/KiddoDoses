package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.calculate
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculatorTest {

    private fun weightDrug(
        id: String,
        min: Double,
        max: Double? = null,
        basis: DosingBasis = DosingBasis.PER_DAY,
        intervals: List<Int> = listOf(8),
        maxPerDose: Double? = null,
        maxPerDay: Double? = null,
        maxPerKgPerDay: Double? = null,
        concAmount: Double = 125.0,
        concUnit: String = "mg",
        concVolume: Double = 5.0
    ): Drug = Drug(
        id = id,
        genericName = id,
        brandName = null,
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(concAmount, concUnit, concVolume, "ml")),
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

    @Test
    fun perDay_dividesDailyTotalByInterval() {
        // Vancomycin-like: 40 mg/kg/day, 20 kg, q8h -> 800 mg/day, 266.67 mg/dose.
        val drug = weightDrug("vanco", 40.0, 60.0, intervals = listOf(8),
            concAmount = 500.0, concVolume = 5.0)
        val r = calculate(drug, weightKg = 20.0, selectedMgPerKg = 40.0, intervalHours = 8)
        assertEquals(DosingBasis.PER_DAY, r.basis)
        assertEquals(266.66666666666669, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(800.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(3.0, r.dosesPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(2.6666666666666665, r.volumeMl, absoluteTolerance = 1e-9)
        assertNull(r.cappedBy)
        assertFalse(r.maxDoseApplied)
    }

    @Test
    fun perDose_ignoresInterval() {
        // Adrenaline-like bolus: 0.01 mg/kg, 10 kg -> 0.1 mg however often it is given.
        val drug = weightDrug("adr", 0.01, null, basis = DosingBasis.PER_DOSE,
            intervals = listOf(24), concAmount = 1.0, concVolume = 1.0)
        val r = calculate(drug, weightKg = 10.0, selectedMgPerKg = 0.01, intervalHours = 24)
        assertEquals(DosingBasis.PER_DOSE, r.basis)
        assertEquals(0.1, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(0.1, r.volumeMl, absoluteTolerance = 1e-9)
        assertNull(r.cappedBy)
    }

    @Test
    fun defaults_useMinAndDefaultInterval() {
        val drug = weightDrug("vanco", 40.0, 60.0, intervals = listOf(8),
            concAmount = 500.0, concVolume = 5.0)
        val explicit = calculate(drug, 20.0, 40.0, 8)
        val defaulted = calculate(drug, 20.0)
        assertEquals(explicit.mgPerDose ?: Double.NaN, defaulted.mgPerDose ?: Double.NaN,
            absoluteTolerance = 1e-9)
        assertEquals(explicit.volumeMl, defaulted.volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun intervalChange_keepsDailyTotalConstant() {
        val drug = weightDrug("amoxil", 20.0, 45.0, intervals = listOf(8, 12))
        val q8 = calculate(drug, weightKg = 20.0, selectedMgPerKg = 20.0, intervalHours = 8)
        val q12 = calculate(drug, weightKg = 20.0, selectedMgPerKg = 20.0, intervalHours = 12)
        assertEquals(q8.mgPerDay ?: Double.NaN, q12.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(400.0, q8.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        // ...while the per-dose volume changes.
        assertEquals(133.33333333333334, q8.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(200.0, q12.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
    }

    @Test
    fun maxPerDose_capFiresDistinctly() {
        // 60 kg x 45 mg/kg/day q12h -> 1350 mg/dose > 1000 cap.
        val drug = weightDrug("amoxil250", 20.0, 45.0, intervals = listOf(8, 12), maxPerDose = 1000.0)
        val r = calculate(drug, weightKg = 60.0, selectedMgPerKg = 45.0, intervalHours = 12)
        assertEquals(1000.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(CappedBy.PER_DOSE, r.cappedBy)
        assertTrue(r.maxDoseApplied)
    }

    @Test
    fun maxPerDay_capFiresDistinctly() {
        // Vancomycin-like 60 kg: per-dose clamps at 1000, then daily 3000 clamps at 2000.
        val drug = weightDrug("vanco", 40.0, 60.0, intervals = listOf(8),
            maxPerDose = 1000.0, maxPerDay = 2000.0, maxPerKgPerDay = 60.0,
            concAmount = 500.0, concVolume = 5.0)
        val r = calculate(drug, weightKg = 60.0, selectedMgPerKg = 60.0, intervalHours = 8)
        assertEquals(2000.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(666.6666666666666, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(CappedBy.PER_DAY, r.cappedBy)
    }

    @Test
    fun maxPerKgPerDay_capFiresDistinctly() {
        // Paracetamol-like: 75 mg/kg/day x 30 kg = 2250 > 60x30 = 1800 cap.
        val drug = weightDrug("adol", 60.0, 75.0, intervals = listOf(6, 4), maxPerKgPerDay = 60.0)
        val r = calculate(drug, weightKg = 30.0, selectedMgPerKg = 75.0, intervalHours = 4)
        assertEquals(1800.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(300.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(CappedBy.PER_KG_PER_DAY, r.cappedBy)
    }

    @Test
    fun gramConcentration_convertsX1000() {
        assertEquals(100.0, Concentration(1.0, "g", 10.0, "ml").mgPerMl, absoluteTolerance = 1e-9)
        // 20 kg IV amoxicillin renders ~6 ml, not 600 ml.
        val drug = weightDrug("amoxinj", 60.0, 120.0, intervals = listOf(8),
            concAmount = 1.0, concUnit = "g", concVolume = 10.0)
        val r = calculate(drug, weightKg = 20.0, selectedMgPerKg = 90.0, intervalHours = 8)
        assertEquals(600.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(6.0, r.volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun unitConcentration_passesThrough() {
        assertEquals(100000.0, Concentration(100000.0, "unit", 1.0, "ml").mgPerMl,
            absoluteTolerance = 1e-9)
        // 20 kg pantoprazole renders ~3.75 ml, not 0.38 ml.
        val drug = weightDrug("protec", 0.5, 1.0, intervals = listOf(24),
            concAmount = 40.0, concVolume = 10.0)
        val r = calculate(drug, weightKg = 20.0, selectedMgPerKg = 0.75, intervalHours = 24)
        assertEquals(15.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(3.75, r.volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun invalidInterval_fallsBackToDefault() {
        val drug = weightDrug("amoxil", 20.0, 45.0, intervals = listOf(8, 12))
        val r = calculate(drug, weightKg = 20.0, selectedMgPerKg = 20.0, intervalHours = 99)
        assertEquals(400.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(3.0, r.dosesPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
    }

    @Test
    fun missingWeight_returnsEmpty() {
        val drug = weightDrug("amoxil", 20.0, 45.0)
        assertTrue(calculate(drug, weightKg = null) == DoseResult.EMPTY)
        assertNull(calculate(drug, weightKg = null).totalMg)
        assertEquals(0.0, calculate(drug, weightKg = null).volumeMl,
            absoluteTolerance = 1e-9)
    }

    @Test
    fun fixedDoseDrugWithoutWeightDose_returnsEmpty() {
        val drug = Drug(
            id = "nystatin",
            genericName = "Nystatin",
            brandName = null,
            category = DrugCategory.INJECTION,
            form = DrugForm.SUSPENSION,
            concentrations = listOf(Concentration(100000.0, "unit", 1.0, "ml")),
            dosingType = DosingType.FIXED,
            frequency = "Every 6 hours"
        )
        assertTrue(calculate(drug, weightKg = 10.0) == DoseResult.EMPTY)
    }

    @Test
    fun zeroVolumeConcentration_returnsEmpty() {
        val drug = Drug(
            id = "test_zero_volume",
            genericName = "Test Zero Volume",
            brandName = null,
            category = DrugCategory.SYRUP,
            form = DrugForm.SYRUP,
            concentrations = listOf(Concentration(125.0, "mg", volume = 0.0, volumeUnit = "ml")),
            dosingType = DosingType.WEIGHT_BASED,
            weightDose = WeightDose(minMgPerKg = 10.0, maxMgPerKg = 20.0),
            frequency = "Once daily"
        )
        assertTrue(calculate(drug, weightKg = 10.0) == DoseResult.EMPTY)
    }

    // FIXED basis (§ engine v2): an absolute dose per administration, never scaled by weight.

    @Test
    fun fixedBasis_isIndependentOfWeight() {
        // Nystatin-like: 200,000 units each dose at 1 kg, 4 kg and 30 kg -> same dose, 2 mL.
        val drug = weightDrug(
            "nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED,
            intervals = listOf(6, 8), concAmount = 100000.0, concUnit = "unit", concVolume = 1.0,
            maxPerDose = 600000.0
        )
        for (kg in listOf(1.0, 4.0, 30.0)) {
            val r = calculate(drug, weightKg = kg, selectedMgPerKg = 200000.0, intervalHours = 6)
            assertEquals(DosingBasis.FIXED, r.basis)
            assertEquals(200000.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
            assertEquals(2.0, r.volumeMl, absoluteTolerance = 1e-9)
            assertEquals(4.0, r.dosesPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
            assertEquals(800000.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
            assertNull(r.cappedBy)
        }
    }

    @Test
    fun fixedBasis_doesNotNeedWeight() {
        val drug = weightDrug(
            "nystatin", 100000.0, null, basis = DosingBasis.FIXED,
            intervals = listOf(6), concAmount = 100000.0, concUnit = "unit", concVolume = 1.0
        )
        val r = calculate(drug, weightKg = null, selectedMgPerKg = 100000.0, intervalHours = 6)
        assertEquals(1.0, r.volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun fixedBasis_stillHonoursPerDoseCap() {
        val drug = weightDrug(
            "nystatin", 100000.0, 600000.0, basis = DosingBasis.FIXED,
            intervals = listOf(6), concAmount = 100000.0, concUnit = "unit", concVolume = 1.0,
            maxPerDose = 600000.0
        )
        val r = calculate(drug, weightKg = 10.0, selectedMgPerKg = 800000.0, intervalHours = 6)
        assertEquals(600000.0, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(6.0, r.volumeMl, absoluteTolerance = 1e-9)
        assertEquals(CappedBy.PER_DOSE, r.cappedBy)
    }

    @Test
    fun perDose_maxPerKgPerDay_keepsDailyTotalAtReference() {
        // Cefdinir: 7 mg/kg q12h and 14 mg/kg q24h are the same 14 mg/kg/day.
        // The per-kg ceiling must collapse a mis-paired slider/interval onto it.
        val drug = weightDrug(
            "cefdinir", 7.0, 14.0, basis = DosingBasis.PER_DOSE, intervals = listOf(12, 24),
            maxPerDose = 600.0, maxPerDay = 600.0, maxPerKgPerDay = 14.0,
            concAmount = 250.0, concVolume = 5.0
        )
        // 10 kg, slider at the 14 stop but q12h selected -> 7 mg/kg each dose, not 14.
        val mispaired = calculate(drug, weightKg = 10.0, selectedMgPerKg = 14.0, intervalHours = 12)
        assertEquals(70.0, mispaired.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(140.0, mispaired.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(CappedBy.PER_KG_PER_DAY, mispaired.cappedBy)
        // 10 kg, 14 mg/kg once daily -> 140 mg in one dose.
        val onceDaily = calculate(drug, weightKg = 10.0, selectedMgPerKg = 14.0, intervalHours = 24)
        assertEquals(140.0, onceDaily.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        // 50 kg q12h -> 300 mg each dose (the >43 kg label dose).
        val big = calculate(drug, weightKg = 50.0, selectedMgPerKg = 7.0, intervalHours = 12)
        assertEquals(300.0, big.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(600.0, big.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
    }

    @Test
    fun zeroAmountConcentration_returnsEmpty() {
        val drug = Drug(
            id = "test_zero_amount",
            genericName = "Test Zero Amount",
            brandName = null,
            category = DrugCategory.SYRUP,
            form = DrugForm.SYRUP,
            concentrations = listOf(Concentration(amount = 0.0, unit = "mg", volume = 5.0, volumeUnit = "ml")),
            dosingType = DosingType.WEIGHT_BASED,
            weightDose = WeightDose(minMgPerKg = 10.0, maxMgPerKg = 20.0),
            frequency = "Once daily"
        )
        assertTrue(calculate(drug, weightKg = 10.0) == DoseResult.EMPTY)
    }
}
