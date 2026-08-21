package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.allDrugs
import com.gibrsoz.kiddodose.data.models.Drug
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelsTest {

    private fun drugById(id: String): Drug = allDrugs.first { it.id == id }

    @Test
    fun matchesQuery_matchesGenericName() {
        val drug = drugById("amoxil_125")
        assertTrue(drug.matchesQuery("amoxicillin"))
        assertTrue(drug.matchesQuery("Amoxicillin"))
        assertTrue(drug.matchesQuery("amox"))
    }

    @Test
    fun matchesQuery_matchesBrandName() {
        val drug = drugById("amoxil_125")
        assertTrue(drug.matchesQuery("amoxil"))
        assertTrue(drug.matchesQuery("AMOXIL"))
    }

    @Test
    fun matchesQuery_matchesId() {
        val drug = drugById("amoxil_125")
        assertTrue(drug.matchesQuery("125"))
        assertTrue(drug.matchesQuery("amoxil_125"))
    }

    @Test
    fun matchesQuery_noMatch() {
        val drug = drugById("amoxil_125")
        assertFalse(drug.matchesQuery("azithromycin"))
        assertFalse(drug.matchesQuery("aspirin"))
    }

    @Test
    fun concentration_mgPerMlAndDisplay() {
        val concentration = drugById("amoxil_125").concentrations.first()
        assertEquals(25.0, concentration.mgPerMl, absoluteTolerance = 1e-9)
        assertEquals("125mg/5ml", concentration.display)
    }

    @Test
    fun displayName_prefersBrandNameWhenPresent() {
        assertEquals("Amoxil", drugById("amoxil_125").displayName)
        assertEquals("Azithromycin", drugById("azithromycin_100").displayName)
    }
}