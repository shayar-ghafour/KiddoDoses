package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.buildDrugSections
import com.gibrsoz.kiddodose.data.models.Concentration
import com.gibrsoz.kiddodose.data.models.DosingType
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugForm
import com.gibrsoz.kiddodose.data.models.DrugSection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DrugListSortingTest {

    private fun drug(
        id: String,
        generic: String,
        brand: String?,
        category: DrugCategory
    ): Drug = Drug(
        id = id,
        genericName = generic,
        brandName = brand,
        category = category,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        frequency = "Every 8 hours"
    )

    private val testDrugs = listOf(
        drug("amoxil_125", "Amoxicillin", "Amoxil", DrugCategory.ANTIBIOTIC),
        drug("amoxil_250", "Amoxicillin", "Amoxil", DrugCategory.ANTIBIOTIC),
        drug("amoxil_vial", "Amoxicillin", "Amoxil", DrugCategory.INJECTION),
        drug("keflex_125", "Cephalexin", "Keflex", DrugCategory.ANTIBIOTIC),
        drug("adol_125", "Paracetamol (Acetaminophen)", "Adol", DrugCategory.SYRUP),
        drug("zofran", "Ondansetron", "Zofran", DrugCategory.SYRUP),
        drug("vancomycin", "Vancomycin", null, DrugCategory.INJECTION)
    )

    private fun flatIds(sections: List<DrugSection>): List<String> =
        sections.flatMap { it.drugs }.map { it.id }

    @Test
    fun favoritesComeFirst_withinTheirCategorySection() {
        // Favorites pin to the top of their own section, overriding alphabetical order
        // within that section (sections themselves stay in fixed category order).
        val sections = buildDrugSections(testDrugs, favorites = setOf("zofran", "amoxil_250"))
        val antibioticIds = sections[0].drugs.map { it.id }
        val syrupIds = sections[1].drugs.map { it.id }

        assertEquals("amoxil_250", antibioticIds.first())
        assertEquals("zofran", syrupIds.first())
        // "Adol" < "Zofran" alphabetically, so the favorite must win on the favorites key.
        assertTrue(syrupIds.indexOf("zofran") < syrupIds.indexOf("adol_125"))
    }

    @Test
    fun categoryOrder_antibioticThenSyrupThenInjection() {
        val sections = buildDrugSections(testDrugs)
        assertEquals(listOf("Antibiotics", "Syrups", "Injections"), sections.map { it.title })
        assertEquals(DrugCategory.ANTIBIOTIC, sections[0].drugs.first().category)
        assertEquals(DrugCategory.SYRUP, sections[1].drugs.first().category)
        assertEquals(DrugCategory.INJECTION, sections[2].drugs.first().category)
    }

    @Test
    fun alphabeticalWithinEachCategory() {
        val sections = buildDrugSections(testDrugs)
        for (section in sections) {
            val names = section.drugs.map { it.displayName.lowercase() }
            assertTrue(
                names.zipWithNext().all { (a, b) -> a <= b },
                "Section '${section.title}' must be alphabetical"
            )
        }
        // Spot check: syrups begin with the Adol family.
        assertTrue(sections[1].drugs.take(1).all { it.id.startsWith("adol_") })
    }

    @Test
    fun filterByCategory_returnsOnlyThatCategory() {
        val sections = buildDrugSections(testDrugs, categoryFilter = DrugCategory.INJECTION)
        assertEquals(listOf("Injections"), sections.map { it.title })
        assertTrue(sections.single().drugs.all { it.category == DrugCategory.INJECTION })
        assertEquals(2, sections.single().drugs.size)
    }

    @Test
    fun filterBySearch_returnsOnlyMatches() {
        val exact = buildDrugSections(testDrugs, searchQuery = "zofran")
        assertEquals(listOf("zofran"), flatIds(exact))

        val amoxil = buildDrugSections(testDrugs, searchQuery = "amoxil")
        assertEquals(3, amoxil.flatMap { it.drugs }.size)
        assertTrue(amoxil.flatMap { it.drugs }.all { it.matchesQuery("amoxil") })
    }

    @Test
    fun filterNoMatch_returnsEmptySections() {
        assertTrue(buildDrugSections(testDrugs, searchQuery = "zzzz-no-such-drug").isEmpty())
    }
}
