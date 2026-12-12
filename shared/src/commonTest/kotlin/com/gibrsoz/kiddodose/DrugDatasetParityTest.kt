package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.calculate
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.parseDataset
import com.gibrsoz.kiddodose.data.toDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * V2 dataset integration: the JSON schema maps onto the new engine (basis, intervals,
 * three maxima, half-open age bands). The full 56-entry file is validated by
 * tools/validate_drugs.py; these tests pin the mapping + arithmetic on samples.
 */
class DrugDatasetParityTest {

    private val sampleJson = """
    {
      "schemaVersion": 1,
      "datasetVersion": "2026.12.12",
      "generated": "2026-12-12",
      "drugs": [
        {
          "id": "vancomycin",
          "generic": "Vancomycin",
          "brand": null,
          "category": "INJECTION",
          "form": "VIAL",
          "route": "IV infusion",
          "frequency": "Every 8 hours",
          "concentration": {"amount": 500.0, "amountUnit": "mg", "volume": 5.0, "volumeUnit": "cc"},
          "dosing": {"basis": "PER_DAY", "mgPerKg": {"min": 40.0, "max": 60.0},
                     "allowedIntervals": [8], "defaultInterval": 8,
                     "maxPerDose": 1000.0, "maxPerDay": 2000.0, "maxPerKgPerDay": 60.0},
          "indications": [{"label": "Standard", "mgPerKg": {"min": 40.0, "max": 60.0}, "default": true}],
          "ageBands": null,
          "source": {"title": "WHO Model Formulary for Children 2010",
                     "url": "https://iris.who.int/handle/10665/44309",
                     "reviewed": "2026-12-12", "reviewer": "medic"},
          "notes": null,
          "dilution": null
        },
        {
          "id": "zinc_10",
          "generic": "Zinc Sulfate",
          "brand": null,
          "category": "SYRUP",
          "form": "SYRUP",
          "route": "Oral",
          "frequency": "Once daily",
          "concentration": {"amount": 10.0, "amountUnit": "mg", "volume": 5.0, "volumeUnit": "ml"},
          "dosing": null,
          "indications": [],
          "ageBands": [
            {"label": "Under 6 months", "fromMonths": 0, "toMonths": 6, "doseMl": 5.0},
            {"label": "6 months and over", "fromMonths": 6, "toMonths": null, "doseMl": 10.0}
          ],
          "source": {"title": "WHO Pocket Book of Hospital Care for Children 2013",
                     "url": "https://iris.who.int/handle/10665/44774",
                     "reviewed": "2026-12-12", "reviewer": "medic"},
          "notes": null,
          "dilution": null
        }
      ]
    }
    """.trimIndent()

    @Test
    fun sampleDataset_parsesAndMapsV2Fields() {
        val dataset = parseDataset(sampleJson)
        assertEquals(1, dataset.schemaVersion)
        assertEquals(2, dataset.drugs.size)
        val domain = dataset.toDomain()
        assertEquals(listOf("vancomycin", "zinc_10"), domain.map { it.id })
        val vanco = domain.first { it.id == "vancomycin" }
        assertEquals(DosingBasis.PER_DAY, vanco.basis)
        assertEquals(listOf(8), vanco.allowedIntervals)
        assertEquals(8, vanco.defaultInterval)
        assertEquals(1000.0, vanco.maxPerDose)
        assertEquals(2000.0, vanco.maxPerDay)
        assertEquals(60.0, vanco.maxPerKgPerDay)
        assertEquals(40.0, vanco.weightDose?.minMgPerKg)
        assertEquals(60.0, vanco.weightDose?.maxMgPerKg)
        val zinc = domain.first { it.id == "zinc_10" }
        assertNull(zinc.weightDose)
        assertEquals(2, zinc.ageDoses?.size)
        assertEquals(6, zinc.ageDoses?.get(1)?.fromMonths)
        assertNull(zinc.ageDoses?.get(1)?.toMonths)
    }

    @Test
    fun mappedVancomycin_newEngineDailyMath() {
        val vanco = parseDataset(sampleJson).toDomain().first { it.id == "vancomycin" }
        val r = calculate(vanco, weightKg = 20.0, ageMonths = null, selectedMgPerKg = 40.0, intervalHours = 8)
        assertEquals(DosingBasis.PER_DAY, r.basis)
        assertEquals(800.0, r.mgPerDay ?: Double.NaN, absoluteTolerance = 1e-9)
        assertEquals(266.66666666666669, r.mgPerDose ?: Double.NaN, absoluteTolerance = 1e-9)
    }

    @Test
    fun mappedZinc_ageBandHalfOpen() {
        val zinc = parseDataset(sampleJson).toDomain().first { it.id == "zinc_10" }
        val atSix = calculate(zinc, weightKg = 10.0, ageMonths = 6)
        assertTrue(atSix.ageBased)
        assertEquals(10.0, atSix.volumeMl, absoluteTolerance = 1e-9)
    }
}
