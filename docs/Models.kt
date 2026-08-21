package com.kiddodoses.data.models

import kotlinx.serialization.Serializable

/** Category a drug belongs to */
enum class DrugCategory(val label: String, val emoji: String) {
    ANTIBIOTIC("Antibiotics", "💊"),
    SYRUP("Syrups", "🍼"),
    INJECTION("Injections", "💉")
}

/** Physical form of the drug */
enum class DrugForm(val label: String) {
    SYRUP("Syrup"),
    SUSPENSION("Suspension"),
    DROPS("Drops"),
    VIAL("Vial"),
    AMPOULE("Ampoule"),
    INFUSION("Infusion")
}

/** How dosing is determined for this drug */
enum class DosingType(val label: String) {
    WEIGHT_BASED("Weight-based"),
    AGE_BASED("Age-based"),
    BOTH("Weight & Age"),
    FIXED("Fixed dose")
}

/** A single drug entry */
data class Drug(
    val id: String,
    val genericName: String,
    val brandName: String?,
    val category: DrugCategory,
    val form: DrugForm,
    val concentrations: List<Concentration>,
    val dosingType: DosingType,
    val weightDose: WeightDose? = null,
    val maxDoseMg: Double? = null,
    /** If true, maxDoseMg is per kg per day. If false, it's per dose. */
    val maxDosePerDay: Boolean = false,
    val ageDoses: List<AgeDose>? = null,
    val route: String = "Oral",
    val frequency: String,
    val notes: String? = null,
    val dilutionInstructions: String? = null
) {
    /** Display name — brand name if available, otherwise generic */
    val displayName: String get() = brandName ?: genericName

    /** Full name combining brand + generic */
    val fullName: String get() = if (brandName != null) "$brandName ($genericName)" else genericName

    /** Check if this drug matches a search query */
    fun matchesQuery(query: String): Boolean {
        val q = query.lowercase()
        return genericName.lowercase().contains(q) ||
            brandName?.lowercase()?.contains(q) == true ||
            id.lowercase().contains(q)
    }
}

/** A specific concentration of a drug */
data class Concentration(
    val amount: Double,
    val unit: String,        // "mg", "g", "unit"
    val volume: Double,
    val volumeUnit: String   // "ml", "cc", "bottle"
) {
    val mgPerMl: Double get() = if (volume > 0) amount / volume else 0.0
    val display: String get() = "${formatNumber(amount)}${unit}/${formatNumber(volume)}${volumeUnit}"

    private fun formatNumber(n: Double): String {
        return if (n == n.toLong().toDouble()) n.toLong().toString() else n.toString()
    }
}

/** Weight-based dosing range in mg/kg */
data class WeightDose(
    val minMgPerKg: Double,
    val maxMgPerKg: Double? = null  // null = single value
) {
    val display: String get() {
        val mid = if (maxMgPerKg != null) "$minMgPerKg-$maxMgPerKg" else "$minMgPerKg"
        return "$mid mg/kg"
    }
    val average: Double get() = maxMgPerKg?.let { (minMgPerKg + it) / 2.0 } ?: minMgPerKg
}

/** Age-based dosing entry */
data class AgeDose(
    val label: String,
    val minMonths: Int,
    val maxMonths: Int,
    val doseMl: Double       // volume to administer in ml/cc
)

/** Result of a dose calculation */
data class DoseResult(
    val totalMg: Double? = null,
    val volumeMl: Double = 0.0,
    val dosingLabel: String? = null,
    val maxDoseApplied: Boolean = false
) {
    companion object {
        val EMPTY = DoseResult()
    }
}

/** A section of drugs in the list (for categorization) */
data class DrugSection(
    val title: String,
    val drugs: List<Drug>
) {
    val isNotEmpty: Boolean get() = drugs.isNotEmpty()
}