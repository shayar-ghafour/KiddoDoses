package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.models.Concentration
import com.gibrsoz.kiddodose.data.models.DosingType
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugForm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelsTest {

    private fun amoxil() = Drug(
        id = "amoxil_125",
        genericName = "Amoxicillin",
        brandName = "Amoxil",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        frequency = "Every 8 or 12 hours"
    )

    @Test
    fun matchesQuery_matchesGenericName() {
        val drug = amoxil()
        assertTrue(drug.matchesQuery("amoxicillin"))
        assertTrue(drug.matchesQuery("Amoxicillin"))
        assertTrue(drug.matchesQuery("amox"))
    }

    @Test
    fun matchesQuery_matchesBrandName() {
        val drug = amoxil()
        assertTrue(drug.matchesQuery("amoxil"))
        assertTrue(drug.matchesQuery("AMOXIL"))
    }

    @Test
    fun matchesQuery_matchesId() {
        val drug = amoxil()
        assertTrue(drug.matchesQuery("125"))
        assertTrue(drug.matchesQuery("amoxil_125"))
    }

    @Test
    fun matchesQuery_noMatch() {
        val drug = amoxil()
        assertFalse(drug.matchesQuery("azithromycin"))
        assertFalse(drug.matchesQuery("aspirin"))
    }

    @Test
    fun concentration_mgPerMlAndDisplay() {
        val concentration = amoxil().concentrations.first()
        assertEquals(25.0, concentration.mgPerMl, absoluteTolerance = 1e-9)
        assertEquals("125mg/5ml", concentration.display)
    }

    @Test
    fun concentration_gramConvertsToMg() {
        assertEquals(100.0, Concentration(1.0, "g", 10.0, "ml").mgPerMl, absoluteTolerance = 1e-9)
    }

    @Test
    fun concentration_unitPassesThrough() {
        assertEquals(100000.0, Concentration(100000.0, "unit", 1.0, "ml").mgPerMl,
            absoluteTolerance = 1e-9)
    }

    @Test
    fun displayName_prefersBrandNameWhenPresent() {
        assertEquals("Amoxil", amoxil().displayName)
        assertEquals("Azithromycin", amoxil().copy(brandName = null, genericName = "Azithromycin").displayName)
    }
}
