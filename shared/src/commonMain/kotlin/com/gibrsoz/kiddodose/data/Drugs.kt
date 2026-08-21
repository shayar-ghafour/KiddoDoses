package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.models.*

/**
 * Complete drug database, reverse-engineered from
 * Pediatric Dose Calculator APK v1.0.5 by Ehab Ahmed.
 *
 * All ~60 drugs across 3 categories, with weight-based and age-based dosing.
 */
val allDrugs: List<Drug> = listOf(
    // =========================================================================
    // 💊 ANTIBIOTICS — Syrups & Suspensions
    // =========================================================================

    Drug(
        id = "amoxil_125",
        genericName = "Amoxicillin",
        brandName = "Amoxil",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.BOTH,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 500.0,
        ageDoses = listOf(
            AgeDose("Infants ≤1 month", 0, 1, 2.0),
            AgeDose("1-6 months", 1, 6, 5.0),
            AgeDose("6-12 months", 6, 12, 2.0),
            AgeDose("1-5 years", 12, 60, 2.5),
            AgeDose("6-12 years", 72, 144, 5.0),
            AgeDose("Over 12 years", 144, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "Give with food to reduce GI upset. Complete the full course."
    ),

    Drug(
        id = "amoxil_250",
        genericName = "Amoxicillin",
        brandName = "Amoxil",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 1000.0,
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "Stronger concentration — use for older children."
    ),

    Drug(
        id = "ampiclox_125",
        genericName = "Ampicillin + Cloxacillin",
        brandName = "Ampiclox",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.BOTH,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 500.0,
        ageDoses = listOf(
            AgeDose("1-6 years", 12, 72, 2.5),
            AgeDose("6-12 years", 72, 144, 5.0),
            AgeDose("Over 12 years", 144, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Every 6 hours",
        notes = "Broad spectrum — covers gram-positive and some gram-negative."
    ),

    Drug(
        id = "ampiclox_250",
        genericName = "Ampicillin + Cloxacillin",
        brandName = "Ampiclox",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 1000.0,
        route = "Oral",
        frequency = "Every 6 hours"
    ),

    Drug(
        id = "azithromycin_100",
        genericName = "Azithromycin",
        brandName = null,
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(100.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, null),
        maxDoseMg = 500.0,
        route = "Oral",
        frequency = "Once daily",
        notes = "Give on empty stomach. Typically 3-5 day course."
    ),

    Drug(
        id = "azithromycin_200",
        genericName = "Azithromycin",
        brandName = null,
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(200.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, null),
        maxDoseMg = 500.0,
        route = "Oral",
        frequency = "Once daily"
    ),

    Drug(
        id = "bactrim",
        genericName = "Co-trimoxazole (TMP/SMX)",
        brandName = "Bactrim",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(240.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(6.0, 12.0),  // TMP component dosing
        maxDoseMg = 960.0,
        route = "Oral",
        frequency = "Every 12 hours",
        notes = "Based on trimethoprim component. Ensure adequate hydration."
    ),

    Drug(
        id = "cefodox",
        genericName = "Cefpodoxime",
        brandName = "Cefodox",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(100.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(8.0, 12.0),
        maxDoseMg = 400.0,
        route = "Oral",
        frequency = "Every 12 hours",
        notes = "Give with food. Cephalosporin — may cause GI upset."
    ),

    Drug(
        id = "coamoxiclav_312",
        genericName = "Co-amoxiclav (Amoxicillin/Clavulanate)",
        brandName = "Augmentin",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(312.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 1500.0,
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "Stronger than amoxicillin alone. Give with food."
    ),

    Drug(
        id = "coamoxiclav_457",
        genericName = "Co-amoxiclav (Amoxicillin/Clavulanate)",
        brandName = "Augmentin Forte",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(457.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 1500.0,
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "Forte strength — higher clavulanate dose."
    ),

    Drug(
        id = "erythromycin_125",
        genericName = "Erythromycin",
        brandName = null,
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(30.0, 50.0),
        maxDoseMg = 2000.0,
        route = "Oral",
        frequency = "Every 6 hours",
        notes = "Take on empty stomach. Macrolide — may cause GI upset."
    ),

    Drug(
        id = "erythromycin_250",
        genericName = "Erythromycin",
        brandName = null,
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(30.0, 50.0),
        maxDoseMg = 2000.0,
        route = "Oral",
        frequency = "Every 6 hours"
    ),

    Drug(
        id = "flagyl_125",
        genericName = "Metronidazole",
        brandName = "Flagyl",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(7.5, 15.0),
        maxDoseMg = 500.0,
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "Avoid alcohol during treatment and 48h after. Metallic taste common."
    ),

    Drug(
        id = "flagyl_200",
        genericName = "Metronidazole",
        brandName = "Flagyl",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(200.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(7.5, 15.0),
        maxDoseMg = 500.0,
        route = "Oral",
        frequency = "Every 8 hours"
    ),

    Drug(
        id = "keflex_125",
        genericName = "Cephalexin",
        brandName = "Keflex",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 1000.0,
        route = "Oral",
        frequency = "Every 6-8 hours",
        notes = "Cephalosporin. Give with food if GI upset."
    ),

    Drug(
        id = "keflex_250",
        genericName = "Cephalexin",
        brandName = "Keflex",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 1000.0,
        route = "Oral",
        frequency = "Every 6-8 hours"
    ),

    Drug(
        id = "sefarin_125",
        genericName = "Cephalexin",
        brandName = "Sefarin",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 1000.0,
        route = "Oral",
        frequency = "Every 6-8 hours"
    ),

    Drug(
        id = "suprax",
        genericName = "Cefixime",
        brandName = "Suprax",
        category = DrugCategory.ANTIBIOTIC,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(100.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(8.0, null),
        maxDoseMg = 400.0,
        route = "Oral",
        frequency = "Once daily or every 12 hours",
        notes = "Third-generation cephalosporin. Once-daily dosing."
    ),

    // =========================================================================
    // 🍼 SYRUPS & SUSPENSIONS — Non-antibiotic oral medications
    // =========================================================================

//    Drug(
//        id = "adol_120",
//        genericName = "Paracetamol (Acetaminophen)",
//        brandName = "Adol",
//        category = DrugCategory.SYRUP,
//        form = DrugForm.SYRUP,
//        concentrations = listOf(Concentration(120.0, "mg", 5.0, "ml")),
//        dosingType = DosingType.BOTH,
//        weightDose = WeightDose(10.0, 15.0),
//        maxDoseMg = 60.0,  // per kg per day
//        maxDosePerDay = true,
//        ageDoses = listOf(
//            AgeDose("3-6 months", 3, 6, 2.5),
//            AgeDose("6-12 months", 6, 12, 5.0),
//            AgeDose("1-3 years", 12, 36, 5.0),
//            AgeDose("3-6 years", 36, 72, 7.5)
//        ),
//        route = "Oral",
//        frequency = "Every 4-6 hours",
//        notes = "Max 4 doses per day. Do not exceed 60 mg/kg/day. Infant concentration."
//    ),

    Drug(
        id = "adol_125",
        genericName = "Paracetamol (Acetaminophen)",
        brandName = "Adol",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(125.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, 15.0),
        maxDoseMg = 325.0,
        maxDosePerDay = true,
        route = "Oral",
        frequency = "Every 4-6 hours",
        notes = "Child concentration. Max 4 doses/day."
    ),

    Drug(
        id = "adol_250",
        genericName = "Paracetamol (Acetaminophen)",
        brandName = "Adol",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, 15.0),
        maxDoseMg = 500.0,
        maxDosePerDay = true,
        route = "Oral",
        frequency = "Every 4-6 hours",
        notes = "Stronger concentration — for older children."
    ),

    Drug(
        id = "ibuprofen_100",
        genericName = "Ibuprofen",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(100.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(5.0, 10.0),
        maxDoseMg = 400.0,
        ageDoses = listOf(
            AgeDose("6-12 months", 6, 12, 2.5),
            AgeDose("1-3 years", 12, 36, 5.0),
            AgeDose("4-6 years", 48, 72, 7.5),
            AgeDose("7-9 years", 84, 108, 10.0)
        ),
        route = "Oral",
        frequency = "Every 6-8 hours",
        notes = "Give with food or milk. Max 3 doses/day. Contraindicated in dehydration."
    ),

    Drug(
        id = "ibuprofen_drops",
        genericName = "Ibuprofen",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.DROPS,
        concentrations = listOf(Concentration(40.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(5.0, 10.0),
        maxDoseMg = 400.0,
        route = "Oral",
        frequency = "Every 6-8 hours",
        notes = "Concentrated drops — use the dropper provided. Give with food."
    ),

    Drug(
        id = "ponstan",
        genericName = "Mefenamic Acid",
        brandName = "Ponstan",
        category = DrugCategory.SYRUP,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(50.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(6.5, null),
        route = "Oral",
        frequency = "Every 8 hours",
        notes = "NSAID. Give with food. Not for children under 6 months."
    ),

    Drug(
        id = "zofran",
        genericName = "Ondansetron",
        brandName = "Zofran",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(4.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.1, 0.15),
        maxDoseMg = 8.0,
        route = "Oral",
        frequency = "Every 8 hours as needed",
        notes = "Antiemetic. Use sparingly — may cause headache, constipation."
    ),

    Drug(
        id = "zinc_10",
        genericName = "Zinc Sulfate",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(10.0, "mg", 5.0, "ml")),
        dosingType = DosingType.AGE_BASED,
        ageDoses = listOf(
            AgeDose("Under 6 months", 0, 6, 5.0),
            AgeDose("6 months +", 6, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Once daily",
        notes = "Used for diarrhea management. 10-14 day course."
    ),

    Drug(
        id = "zinc_20",
        genericName = "Zinc Sulfate",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(20.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(1.0, 2.0),
        route = "Oral",
        frequency = "Once daily"
    ),

    Drug(
        id = "butadiene",
        genericName = "Salbutamol",
        brandName = "Butadiene",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(2.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.1, 0.2),
        maxDoseMg = 4.0,
        route = "Oral",
        frequency = "Every 6-8 hours",
        notes = "Bronchodilator. May cause tachycardia, jitteriness."
    ),

    Drug(
        id = "chlorpheneramine",
        genericName = "Chlorpheniramine",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(2.0, "mg", 5.0, "ml")),
        dosingType = DosingType.AGE_BASED,
        ageDoses = listOf(
            AgeDose("2-6 years", 24, 72, 2.5),
            AgeDose("6-12 years", 72, 144, 5.0),
            AgeDose("Over 12 years", 144, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Every 6-8 hours",
        notes = "Antihistamine. May cause drowsiness."
    ),

    Drug(
        id = "desloratidne",
        genericName = "Desloratadine",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(2.5, "mg", 5.0, "ml")),
        dosingType = DosingType.AGE_BASED,
        ageDoses = listOf(
            AgeDose("1-5 years", 12, 60, 2.5),
            AgeDose("6-11 years", 72, 132, 5.0),
            AgeDose("Over 12 years", 144, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Once daily",
        notes = "Non-sedating antihistamine."
    ),

    Drug(
        id = "dexon",
        genericName = "Dexamethasone",
        brandName = "Dexon",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(0.5, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.15, 0.3),
        maxDoseMg = 16.0,
        route = "Oral",
        frequency = "Every 6-12 hours",
        notes = "Steroid — short course only. Taper if used >5 days."
    ),

    Drug(
        id = "loratidine",
        genericName = "Loratadine",
        brandName = null,
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(5.0, "mg", 5.0, "ml")),
        dosingType = DosingType.AGE_BASED,
        ageDoses = listOf(
            AgeDose("2-5 years", 24, 60, 5.0),
            AgeDose("Over 6 years", 72, 999, 10.0)
        ),
        route = "Oral",
        frequency = "Once daily",
        notes = "Non-sedating antihistamine."
    ),

    // =========================================================================
    // 🍼 BRAND SYRUPS — Fixed-dose traditional preparations
    // =========================================================================

    Drug(
        id = "bonnisan",
        genericName = "Bonnisan",
        brandName = "Bonnisan",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(120.0, "ml", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Digestive tonic. Herbal preparation for colic, indigestion."
    ),

    Drug(
        id = "bronquium",
        genericName = "Bronquium Elixir",
        brandName = "Bronquium",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(120.0, "ml", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Respiratory elixir — expectorant, bronchodilator."
    ),

    Drug(
        id = "coldin",
        genericName = "Coldin Syrup",
        brandName = "Coldin",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(100.0, "ml", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Cold and cough syrup. Antihistamine + decongestant."
    ),

    Drug(
        id = "colic_ez",
        genericName = "Colic EZ Drops",
        brandName = "Colic EZ",
        category = DrugCategory.SYRUP,
        form = DrugForm.DROPS,
        concentrations = listOf(Concentration(1.0, "bottle", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "As needed",
        notes = "Infant colic drops — simethicone-based antiflatulent."
    ),

    Drug(
        id = "prospan",
        genericName = "Prospan Syrup",
        brandName = "Prospan",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(1.0, "bottle", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Ivy leaf extract — natural cough expectorant."
    ),

    Drug(
        id = "solvodin",
        genericName = "Solvodin Syrup",
        brandName = "Solvodin",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(1.0, "bottle", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Cough syrup — mucolytic, expectorant."
    ),

    Drug(
        id = "tussilet",
        genericName = "Tussilet Syrup",
        brandName = "Tussilet",
        category = DrugCategory.SYRUP,
        form = DrugForm.SYRUP,
        concentrations = listOf(Concentration(1.0, "bottle", 1.0, "bottle")),
        dosingType = DosingType.FIXED,
        route = "Oral",
        frequency = "Three times daily",
        notes = "Cough suppressant. Use according to cough type."
    ),

    // =========================================================================
    // 💉 INJECTIONS — Vials, Ampoules, and IV Preparations
    // =========================================================================

    Drug(
        id = "paracetamol_amp",
        genericName = "Paracetamol (Acetaminophen)",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(10.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, 15.0),
        maxDoseMg = 1000.0,
        route = "IV infusion",
        frequency = "Every 6 hours",
        notes = "Each 1cc diluted by 10 ml G/W. Infuse over 15 min.",
        dilutionInstructions = "1cc + 10ml G/W, infuse over 15 minutes"
    ),

    Drug(
        id = "paracetamol_vial",
        genericName = "Paracetamol (Acetaminophen)",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 100.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, 15.0),
        maxDoseMg = 1000.0,
        route = "IV infusion",
        frequency = "Every 6 hours",
        notes = "Infusion bottle. Ready-to-use solution.",
        dilutionInstructions = "Use as-is or further dilute with N.S"
    ),

    Drug(
        id = "adrenalin",
        genericName = "Adrenaline (Epinephrine)",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(1.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.01, null),
        maxDoseMg = 0.5,
        route = "IV / IM / Subcutaneous",
        frequency = "Every 3-5 minutes as needed",
        notes = "1:1000 (IM) or 1:10,000 (IV). Emergency use only. Monitor HR/BP closely.",
        dilutionInstructions = "For IV: dilute 1mg in 10cc N.S = 0.1mg/ml"
    ),

    Drug(
        id = "amikacin_100",
        genericName = "Amikacin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(100.0, "mg", 2.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(15.0, 20.0),
        maxDoseMg = 1500.0,
        route = "IV / IM",
        frequency = "Once daily or divided every 8-12 hours",
        notes = "Aminoglycoside. Monitor renal function. Adjust interval in renal impairment.",
        dilutionInstructions = "May dilute in N.S and infuse over 30 min"
    ),

    Drug(
        id = "amikacin_500",
        genericName = "Amikacin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(500.0, "mg", 2.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(15.0, 20.0),
        maxDoseMg = 1500.0,
        route = "IV / IM",
        frequency = "Once daily or divided every 8-12 hours",
        dilutionInstructions = "500mg/2cc + 3cc N.S → slow IV over 30 min"
    ),

    Drug(
        id = "aminophyline",
        genericName = "Aminophylline",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(250.0, "mg", 10.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(5.0, 6.0),  // loading dose
        route = "IV infusion",
        frequency = "Loading then maintenance",
        notes = "Asthma — loading dose followed by infusion. Monitor theophylline levels.",
        dilutionInstructions = "Dilute in N.S or G/W. Infuse over 20-30 min"
    ),

    Drug(
        id = "amoxil_vial",
        genericName = "Amoxicillin",
        brandName = "Amoxil",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 5.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 1000.0,
        route = "IV / IM",
        frequency = "Every 8 hours",
        dilutionInstructions = "500mg + 5cc sterile water. Give slowly IV over 3-5 min."
    ),

    Drug(
        id = "ampicillin_vial",
        genericName = "Ampicillin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 5.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(25.0, 50.0),
        maxDoseMg = 2000.0,
        route = "IV / IM",
        frequency = "Every 6 hours",
        dilutionInstructions = "500mg + 5cc N.S. Give slowly IV over 3-5 min."
    ),

    Drug(
        id = "atropine",
        genericName = "Atropine Sulfate",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(0.6, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.02, null),
        maxDoseMg = 0.5,  // pediatric max single dose
        route = "IV / IM",
        frequency = "Every 3-5 min as needed",
        notes = "Emergency: bradycardia, organophosphate poisoning. Dries secretions.",
        dilutionInstructions = "May give undiluted IV push slowly"
    ),

    Drug(
        id = "calcium_gluconate",
        genericName = "Calcium Gluconate 10%",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(100.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(50.0, 100.0),
        maxDoseMg = 2000.0,
        route = "IV infusion",
        frequency = "Single dose or as needed",
        notes = "Hypocalcemia, hyperkalemia, hypermagnesemia. Extravasation causes necrosis!",
        dilutionInstructions = "Dilute in D5W or N.S. Infuse slowly over 10-20 min."
    ),

    Drug(
        id = "ceftazidim",
        genericName = "Ceftazidime",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(1000.0, "mg", 10.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(30.0, 50.0),
        maxDoseMg = 2000.0,
        route = "IV / IM",
        frequency = "Every 8 hours",
        notes = "Third-generation cephalosporin. Pseudomonas coverage.",
        dilutionInstructions = "1gm + 10cc sterile water. IV over 3-5 min or infusion."
    ),

    Drug(
        id = "ceftriaxone",
        genericName = "Ceftriaxone",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(1000.0, "mg", 10.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(50.0, 100.0),
        maxDoseMg = 4000.0,
        route = "IV / IM",
        frequency = "Once daily or every 12 hours",
        notes = "Third-generation cephalosporin. Do not give with calcium-containing IV fluids in neonates.",
        dilutionInstructions = "1g + 10cc N.S. IV over 2-4 min or infusion over 15-30 min."
    ),

    Drug(
        id = "hc_vial",
        genericName = "Hydrocortisone",
        brandName = "H.C",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(100.0, "mg", 2.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(1.0, 2.0),
        maxDoseMg = 100.0,
        route = "IV / IM",
        frequency = "Every 6 hours",
        notes = "Steroid. Stress dosing for adrenal insufficiency. Shock.",
        dilutionInstructions = "100mg + 2ml N.S. IV push slowly or add to infusion."
    ),

    Drug(
        id = "meronem",
        genericName = "Meropenem",
        brandName = "MERONEM",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 5.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 2000.0,
        route = "IV infusion",
        frequency = "Every 8 hours",
        notes = "Carbapenem — broad spectrum. Reserve for severe infections.",
        dilutionInstructions = "500mg + 5cc N.S. Further dilute and infuse over 15-30 min."
    ),

    Drug(
        id = "midazolam",
        genericName = "Midazolam",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(15.0, "mg", 3.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.1, 0.2),
        maxDoseMg = 10.0,
        route = "IV / IM / Intranasal",
        frequency = "Single dose, repeat PRN",
        notes = "Sedative, anticonvulsant. Monitor respiratory status. Have resuscitation equipment ready.",
        dilutionInstructions = "For infusion: add 1cc (5mg) to 49cc N.S → syringe pump"
    ),

    Drug(
        id = "nystatin",
        genericName = "Nystatin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.SUSPENSION,
        concentrations = listOf(Concentration(100000.0, "unit", 1.0, "ml")),
        dosingType = DosingType.FIXED,
        route = "Oral (swish & swallow)",
        frequency = "Every 6 hours",
        notes = "Antifungal — oral thrush. Swish in mouth for 30s then swallow. Do not eat/drink for 30 min after.",
    ),

    Drug(
        id = "phenytoin",
        genericName = "Phenytoin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(15.0, 20.0),
        maxDoseMg = 1000.0,
        route = "IV infusion",
        frequency = "Loading dose, then maintenance",
        notes = "Anticonvulsant. IV must be in N.S only (precipitates in G/W). Filter before use. Extravasation causes tissue necrosis.",
        dilutionInstructions = "Dilute in N.S only. Infuse at max 1mg/kg/min. Use in-line filter."
    ),

    Drug(
        id = "vancomycin",
        genericName = "Vancomycin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 5.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(40.0, 60.0),
        maxDoseMg = 2000.0,
        route = "IV infusion",
        frequency = "Divided every 6 hours",
        notes = "Monitor trough levels. Red Man Syndrome if infused too fast. Must be slow infusion over 60 min.",
        dilutionInstructions = "500mg + 5cc N.S. Further dilute in D5W or N.S. Infuse over ≥60 min."
    ),

    Drug(
        id = "acyclovir",
        genericName = "Acyclovir",
        brandName = "Zovirax",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(250.0, "mg", 5.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(10.0, 15.0),
        maxDoseMg = 1500.0,
        route = "IV infusion",
        frequency = "Every 8 hours",
        notes = "Antiviral — HSV, VZV. Ensure adequate hydration. Monitor renal function.",
        dilutionInstructions = "250mg + 5cc sterile water. Further dilute and infuse over 1 hour."
    ),

    Drug(
        id = "allermine",
        genericName = "Chlorpheniramine",
        brandName = "Allermine",
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(10.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.1, 0.2),
        maxDoseMg = 10.0,
        route = "IV / IM",
        frequency = "Every 6-8 hours",
        notes = "Antihistamine — allergic reactions, anaphylaxis adjunct. May cause drowsiness.",
        dilutionInstructions = "May give IM undiluted. IV: dilute in N.S, give slow push."
    ),

    Drug(
        id = "garamycin",
        genericName = "Gentamicin",
        brandName = "Garamycin",
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(80.0, "mg", 2.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(6.0, 7.5),
        maxDoseMg = 240.0,
        route = "IV / IM",
        frequency = "Once daily or divided every 8 hours",
        notes = "Aminoglycoside. Monitor renal function and hearing. Adjust dose in renal impairment.",
        dilutionInstructions = "Dilute in N.S. Infuse over 30-60 min."
    ),

    Drug(
        id = "claforan",
        genericName = "Cefotaxime",
        brandName = "Claforan",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(1000.0, "mg", 10.0, "cc")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(50.0, 100.0),
        maxDoseMg = 2000.0,
        route = "IV / IM",
        frequency = "Every 6-8 hours",
        notes = "Third-generation cephalosporin. Broad spectrum.",
        dilutionInstructions = "1g + 10cc sterile water. IV over 3-5 min or infusion."
    ),

    Drug(
        id = "flagyl_iv",
        genericName = "Metronidazole",
        brandName = "Flagyl",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(500.0, "mg", 100.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(7.5, 15.0),
        maxDoseMg = 500.0,
        route = "IV infusion",
        frequency = "Every 8 hours",
        notes = "Anaerobic coverage. Ready-to-use infusion bag.",
        dilutionInstructions = "Ready-to-use. No dilution required."
    ),

    Drug(
        id = "luminal",
        genericName = "Phenobarbital",
        brandName = "Luminal",
        category = DrugCategory.INJECTION,
        form = DrugForm.AMPOULE,
        concentrations = listOf(Concentration(200.0, "mg", 1.0, "ml")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(15.0, 20.0),
        maxDoseMg = 1000.0,
        route = "IV / IM",
        frequency = "Loading dose, then daily maintenance",
        notes = "Anticonvulsant. May cause respiratory depression, sedation. Monitor levels.",
        dilutionInstructions = "IV: dilute with N.S. Infuse slowly at max 1mg/kg/min."
    ),

    Drug(
        id = "protec",
        genericName = "Protec (Pantoprazole/PPI)",
        brandName = "Protec",
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(40.0, "mg", 1.0, "vial")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(0.5, 1.0),
        maxDoseMg = 40.0,
        route = "IV infusion",
        frequency = "Once daily",
        notes = "Proton pump inhibitor — GI bleeding prophylaxis, GERD.",
        dilutionInstructions = "Reconstitute with N.S. Infuse over 15-30 min."
    ),

    Drug(
        id = "amoxicillin_inj",
        genericName = "Amoxicillin",
        brandName = null,
        category = DrugCategory.INJECTION,
        form = DrugForm.VIAL,
        concentrations = listOf(Concentration(1.0, "g", 1.0, "vial")),
        dosingType = DosingType.WEIGHT_BASED,
        weightDose = WeightDose(20.0, 40.0),
        maxDoseMg = 1000.0,
        route = "IV / IM",
        frequency = "Every 8 hours",
        dilutionInstructions = "vial 1g + 10cc N.S"
    )
)