package com.gibrsoz.kiddodose.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Serializable DTOs mirroring drugs.json (schema v1). Phase 1: behaviour-preserving. */
@Serializable
data class DrugDataset(
    val schemaVersion: Int,
    val datasetVersion: String,
    val generated: String,
    val drugs: List<DrugDto>
)

@Serializable
data class DrugDto(
    val id: String,
    val generic: String,
    val brand: String? = null,
    val category: String,
    val form: String,
    val route: String = "Oral",
    /** Legacy display string from Drugs.kt (kept for Phase-1 UI parity). */
    val frequency: String = "Once daily",
    val concentration: ConcentrationDto,
    /** Null only for age-band-only or fixed-dose-only entries. */
    val dosing: DosingDto? = null,
    val indications: List<IndicationDto> = emptyList(),
    val ageBands: List<AgeBandDto>? = null,
    val source: SourceDto,
    val notes: String? = null,
    val dilution: String? = null
)

@Serializable
data class ConcentrationDto(
    val amount: Double,
    val amountUnit: String,
    val volume: Double,
    val volumeUnit: String
)

@Serializable
data class DosingDto(
    val basis: String,
    val mgPerKg: MgPerKgDto? = null,
    val allowedIntervals: List<Int> = emptyList(),
    val defaultInterval: Int = 24,
    val maxPerDose: Double? = null,
    val maxPerDay: Double? = null,
    val maxPerKgPerDay: Double? = null
)

@Serializable
data class MgPerKgDto(
    val min: Double,
    val max: Double? = null
)

@Serializable
data class IndicationDto(
    val label: String,
    val mgPerKg: MgPerKgDto,
    val default: Boolean = false
)

@Serializable
data class AgeBandDto(
    val label: String,
    val fromMonths: Int,
    val toMonths: Int? = null,
    val doseMl: Double
)

@Serializable
data class SourceDto(
    val title: String,
    val url: String,
    val reviewed: String = "",
    val reviewer: String = ""
)
