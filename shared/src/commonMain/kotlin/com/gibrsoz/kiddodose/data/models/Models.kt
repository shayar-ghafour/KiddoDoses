package com.gibrsoz.kiddodose.data.models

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

/** Whether the mg/kg figure is a daily total or a per-administration dose. */
enum class DosingBasis {
    PER_DAY,
    PER_DOSE
}

/** Which maximum bound fired during calculation, if any. */
enum class CappedBy {
    PER_DOSE,
    PER_DAY,
    PER_KG_PER_DAY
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
    /** Legacy per-dose cap alias, kept for display compat. New code uses [maxPerDose]. */
    val maxDoseMg: Double? = null,
    /** If true, maxDoseMg is per kg per day. If false, it's per dose. */
    val maxDosePerDay: Boolean = false,
    val ageDoses: List<AgeDose>? = null,
    val route: String = "Oral",
    val frequency: String,
    val notes: String? = null,
    val dilutionInstructions: String? = null,
    /** V2 engine fields below. Defaults keep test/local constructions compiling. */
    val basis: DosingBasis = DosingBasis.PER_DOSE,
    val allowedIntervals: List<Int> = listOf(24),
    val defaultInterval: Int = 24,
    val maxPerDose: Double? = null,
    val maxPerDay: Double? = null,
    val maxPerKgPerDay: Double? = null,
    /** Labelled slider stops (indication variants). Empty = single standard range. */
    val indications: List<DoseIndication> = emptyList(),
    val sourceTitle: String? = null,
    val sourceUrl: String? = null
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
    val volumeUnit: String   // "ml", "cc"
) {
    /** Unit-aware mg/ml. "g" converts x1000; "unit" passes through (volume carries meaning). */
    val mgPerMl: Double get() = if (volume <= 0.0) {
        0.0
    } else {
        when (unit) {
            "g" -> amount * 1000.0 / volume
            "mg", "unit" -> amount / volume
            else -> amount / volume
        }
    }
    val display: String get() = "${formatNumber(amount)}${unit}/${formatNumber(volume)}${volumeUnit}"

    private fun formatNumber(n: Double): String {
        return if (n == n.toLong().toDouble()) n.toLong().toString() else n.toString()
    }
}

/** Weight-based dosing range in mg/kg (basis is carried by [Drug.basis]). */
data class WeightDose(
    val minMgPerKg: Double,
    val maxMgPerKg: Double? = null  // null = single value
) {
    val average: Double get() = maxMgPerKg?.let { (minMgPerKg + it) / 2.0 } ?: minMgPerKg
}

/**
 * Age-based dosing entry, half-open interval [fromMonths, toMonths).
 * `toMonths == null` means no upper bound. Contiguity (next.from == prev.to) makes
 * overlap and gaps structurally impossible; enforced by tools/validate_drugs.py.
 */
data class AgeDose(
    val label: String,
    val fromMonths: Int,
    val toMonths: Int? = null,
    val doseMl: Double       // volume to administer in ml/cc
)

/** A labelled slider stop: an indication variant with its own mg/kg figure. */
data class DoseIndication(
    val label: String,
    val minMgPerKg: Double,
    val maxMgPerKg: Double? = null,
    val default: Boolean = false
)

/** Result of a dose calculation (v2 engine). */
data class DoseResult(
    val basis: DosingBasis? = null,
    val mgPerDose: Double? = null,
    val mgPerDay: Double? = null,
    val dosesPerDay: Double? = null,
    val volumeMl: Double = 0.0,
    val cappedBy: CappedBy? = null,
    val ageBased: Boolean = false,
    val dosingLabel: String? = null
) {
    companion object {
        val EMPTY = DoseResult()
    }

    /** Legacy alias: the old `totalMg` was the per-administration figure. */
    val totalMg: Double? get() = mgPerDose

    /** Legacy alias: any cap firing counts as "max dose applied". */
    val maxDoseApplied: Boolean get() = cappedBy != null
}

/** A section of drugs in the list (for categorization) */
data class DrugSection(
    val title: String,
    val drugs: List<Drug>
) {
    val isNotEmpty: Boolean get() = drugs.isNotEmpty()
}
