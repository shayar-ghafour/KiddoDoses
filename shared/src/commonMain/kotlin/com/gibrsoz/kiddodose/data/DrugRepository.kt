package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.model.AgeBandDto
import com.gibrsoz.kiddodose.data.model.ConcentrationDto
import com.gibrsoz.kiddodose.data.model.DrugDataset
import com.gibrsoz.kiddodose.data.model.DrugDto
import com.gibrsoz.kiddodose.data.models.AgeDose
import com.gibrsoz.kiddodose.data.models.Concentration
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.DosingType
import com.gibrsoz.kiddodose.data.models.DoseIndication
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugForm
import com.gibrsoz.kiddodose.data.models.WeightDose
import kotlinx.serialization.json.Json

/** JSON parsing + DTO -> domain mapping. Pure functions, fully testable without I/O. */
private val datasetJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

fun parseDataset(json: String): DrugDataset = datasetJson.decodeFromString(DrugDataset.serializer(), json)

fun DrugDataset.toDomain(): List<Drug> = drugs.map { it.toDomain() }

fun DrugDto.toDomain(): Drug {
    val category = runCatching { DrugCategory.valueOf(category) }.getOrElse { DrugCategory.SYRUP }
    val form = runCatching { DrugForm.valueOf(form) }.getOrElse { DrugForm.SYRUP }
    val weightDose = dosing?.mgPerKg?.let { WeightDose(it.min, it.max) }
    val basis = when (dosing?.basis) {
        "PER_DAY" -> DosingBasis.PER_DAY
        else -> DosingBasis.PER_DOSE
    }
    val intervals = dosing?.allowedIntervals?.takeIf { it.isNotEmpty() } ?: listOf(24)
    val defaultInterval = dosing?.defaultInterval?.takeIf { intervals.contains(it) }
        ?: intervals.first()
    val maxPerDose = dosing?.maxPerDose
    val ageDoses = ageBands?.map { it.toDomain() }
    val dosingType = when {
        weightDose != null && ageDoses != null -> DosingType.BOTH
        weightDose != null -> DosingType.WEIGHT_BASED
        ageDoses != null -> DosingType.AGE_BASED
        else -> DosingType.FIXED
    }
    return Drug(
        id = id,
        genericName = generic,
        brandName = brand,
        category = category,
        form = form,
        concentrations = listOf(concentration.toDomain()),
        dosingType = dosingType,
        weightDose = weightDose,
        maxDoseMg = maxPerDose,
        maxDosePerDay = false,
        ageDoses = ageDoses,
        route = route,
        frequency = frequency,
        notes = notes,
        dilutionInstructions = dilution,
        basis = basis,
        allowedIntervals = intervals,
        defaultInterval = defaultInterval,
        maxPerDose = maxPerDose,
        maxPerDay = dosing?.maxPerDay,
        maxPerKgPerDay = dosing?.maxPerKgPerDay,
        indications = indications.map {
            DoseIndication(
                label = it.label,
                minMgPerKg = it.mgPerKg.min,
                maxMgPerKg = it.mgPerKg.max,
                default = it.default
            )
        },
        sourceTitle = source.title,
        sourceUrl = source.url
    )
}

fun ConcentrationDto.toDomain(): Concentration =
    Concentration(amount = amount, unit = amountUnit, volume = volume, volumeUnit = volumeUnit)

fun AgeBandDto.toDomain(): AgeDose =
    AgeDose(label = label, fromMonths = fromMonths, toMonths = toMonths, doseMl = doseMl)
