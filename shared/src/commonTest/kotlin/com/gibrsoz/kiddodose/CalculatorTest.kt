package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.allDrugs
import com.gibrsoz.kiddodose.data.calculate
import com.gibrsoz.kiddodose.data.models.Concentration
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugForm
import com.gibrsoz.kiddodose.data.models.DosingType
import com.gibrsoz.kiddodose.data.models.WeightDose
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

class CalculatorTest {

    private fun drugById(id: String): Drug = allDrugs.first { it.id == id }

    private fun DoseResult.assertDose(expectedMg: Double, expectedMl: Double) {
        val mg = totalMg
        if (mg == null) fail("expected totalMg=$expectedMg but it was null")
        assertEquals(expectedMg, mg, absoluteTolerance = 1e-9)
        assertEquals(expectedMl, volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun singleValueWeight_usesMinDosePerKg() {
        // Azithromycin 100mg/5ml: 10 mg/kg single value, max 500 mg.
        val result = calculate(drugById("azithromycin_100"), weightKg = 10.0, ageMonths = null)
        result.assertDose(expectedMg = 100.0, expectedMl = 5.0) // 100 / (100/5)
        assertFalse(result.maxDoseApplied)
        assertNull(result.dosingLabel)
    }

    @Test
    fun rangeMidpoint_usesAverageOfMinAndMax() {
        // Amoxil 125mg/5ml: 20-40 mg/kg -> 30 avg, max 500 mg.
        val result = calculate(drugById("amoxil_125"), weightKg = 10.0, ageMonths = null)
        result.assertDose(expectedMg = 300.0, expectedMl = 12.0) // 300 / (125/5)
        assertFalse(result.maxDoseApplied)
    }

    @Test
    fun maxDoseCap_appliesAndSetsFlag() {
        // 20 kg * 30 avg = 600 mg > 500 cap.
        val result = calculate(drugById("amoxil_125"), weightKg = 20.0, ageMonths = null)
        result.assertDose(expectedMg = 500.0, expectedMl = 20.0) // 500 / 25
        assertTrue(result.maxDoseApplied)
    }

    @Test
    fun agePriority_returnsBandDoseMlDirectly() {
        // Age 3 months matches the "1-6 months" band (5.0 ml), overriding the weight path.
        val result = calculate(drugById("amoxil_125"), weightKg = 10.0, ageMonths = 3)
        result.assertDose(expectedMg = 125.0, expectedMl = 5.0) // 5 ml * 25 mg/ml
        assertEquals("Age: 1-6 months", result.dosingLabel)
        assertTrue(result.ageBased)
    }

    @Test
    fun weightFallback_isNotAgeBased() {
        // No age band matches (age null), so the weight path is used.
        val result = calculate(drugById("amoxil_125"), weightKg = 10.0, ageMonths = null)
        result.assertDose(expectedMg = 300.0, expectedMl = 12.0)
        assertFalse(result.ageBased)
    }

    @Test
    fun ageOutsideAllBands_fallsBackToWeight() {
        // Age 66 months sits in the gap between the "1-5 years" (ends at 60)
        // and "6-12 years" (starts at 72) bands; the calculator must fall back to weight.
        val result = calculate(drugById("amoxil_125"), weightKg = 10.0, ageMonths = 66)
        result.assertDose(expectedMg = 300.0, expectedMl = 12.0)
        assertFalse(result.ageBased)
    }

    @Test
    fun missingWeightAndAge_returnsEmpty() {
        val result = calculate(drugById("amoxil_125"), weightKg = null, ageMonths = null)
        assertTrue(result == DoseResult.EMPTY)
        assertNull(result.totalMg)
        assertEquals(0.0, result.volumeMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun fixedDoseDrugWithoutWeightDose_returnsEmpty() {
        val result = calculate(drugById("bonnisan"), weightKg = 10.0, ageMonths = null)
        assertTrue(result == DoseResult.EMPTY)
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
        assertTrue(calculate(drug, weightKg = 10.0, ageMonths = null) == DoseResult.EMPTY)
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
        assertTrue(calculate(drug, weightKg = 10.0, ageMonths = null) == DoseResult.EMPTY)
    }
}