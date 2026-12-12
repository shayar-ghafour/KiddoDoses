package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.calculate
import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.ui.components.StarButton

@Composable
fun DrugCard(
    drug: Drug,
    weightKg: Double,
    ageMonths: Int?,
    isFavorite: Boolean,
    onToggleFavorite: (id: String, newFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // Collapsed summary always uses the lower bound at the default interval (§6.1).
    val summary = remember(drug, weightKg, ageMonths) { calculate(drug, weightKg, ageMonths) }
    var expanded by rememberSaveable(drug.id) { mutableStateOf(false) }
    val ageBlock = remember(drug.id, ageMonths) { ageBlockReason(drug.id, ageMonths) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarButton(
                    favorited = isFavorite,
                    onToggle = { onToggleFavorite(drug.id, !isFavorite) }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text((drug.displayName + " ${drug.concentrations.firstOrNull()?.display}"), style = MaterialTheme.typography.titleMedium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (ageBlock != null) {
                            Text(
                                text = "Not for this age",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text(
                                text = doseSummary(
                                    summary,
                                    drug.concentrations.firstOrNull()?.display
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (summary.ageBased) {
                            AgeTag()
                        }
                    }
                    Text(
                        text = drug.genericName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${drug.frequency} · ${drug.route}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // The basis travels with the collapsed card too.
                    val collapsedBasis = remember(drug, summary) {
                        collapsedBasisLine(drug, summary)
                    }
                    if (collapsedBasis != null) {
                        Text(
                            text = collapsedBasis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp
                    else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DrugCardDetails(
                    drug = drug,
                    weightKg = weightKg,
                    ageMonths = ageMonths,
                    ageBlock = ageBlock
                )
            }
        }
    }
}

private fun collapsedBasisLine(drug: Drug, summary: DoseResult): String? {
    if (summary.ageBased) return "Age-based dosing"
    val basis = basisLine(drug, drug.weightDose?.minMgPerKg ?: return null, drug.defaultInterval)
    return basis
}

@Composable
private fun AgeTag() {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.tertiary)
    ) {
        Text(
            text = "Age Based",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

private fun doseSummary(result: DoseResult, concDisplay: String?): String {
    val mg = result.totalMg
    if (result == DoseResult.EMPTY || mg == null) return "No dose data"
    // §6.6: a volume is never shown without its concentration on the same line.
    val base = "${formatNumber(result.volumeMl)} ml = ${formatNumber(mg)} mg"
    return if (concDisplay != null) "$base · $concDisplay" else base
}

@Composable
private fun DrugCardDetails(
    drug: Drug,
    weightKg: Double,
    ageMonths: Int?,
    ageBlock: String?
) {
    var weightConfirmed by rememberSaveable(drug.id, weightKg) { mutableStateOf(false) }
    val slip = remember(weightKg, weightConfirmed) {
        if (weightConfirmed) null else slipAlternative(weightKg)
    }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (ageBlock != null) {
            Text(
                text = ageBlock,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            DrugInfoRows(drug = drug)
            return
        }
        if (slip != null) {
            Text(
                text = "Weight ${formatNumber(weightKg)} kg looks unusually high — " +
                    "did you mean ${formatNumber(slip)} kg? Confirm before calculating.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { weightConfirmed = true }
            ) {
                Text("Confirm ${formatNumber(weightKg)} kg")
            }
            DrugInfoRows(drug = drug)
            return
        }

        val weightDose = drug.weightDose
        if (weightDose != null) {
            val min = weightDose.minMgPerKg
            var selected by rememberSaveable(drug.id) { mutableStateOf(min) }
            var intervalState by rememberSaveable(drug.id) { mutableStateOf(drug.defaultInterval) }
            // The picker only ever offers allowedIntervals, so anything else
            // (e.g. restored state from an older dataset) falls back safely.
            val interval = if (intervalState in drug.allowedIntervals) intervalState else drug.defaultInterval

            val upper = sliderUpperBound(drug, weightKg, interval) ?: min
            val effective = selected.coerceIn(min, maxOf(min, upper))
            val result = remember(drug, weightKg, ageMonths, effective, interval) {
                calculate(drug, weightKg, ageMonths, effective, interval)
            }

            basisLine(drug, effective, interval)?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val top = maxOf(min, upper)
            if (top > min) {
                Text(
                    text = doseSliderLabel(drug, effective),
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = effective.toFloat(),
                    onValueChange = { selected = it.toDouble() },
                    valueRange = min.toFloat()..top.toFloat()
                )
                if (drug.indications.size > 1) {
                    drug.indications.forEach { stop ->
                        TextButton(onClick = {
                            selected = stop.minMgPerKg.coerceIn(min, top)
                        }) {
                            Text(indicationStopLabel(stop.label, stop.minMgPerKg, stop.maxMgPerKg))
                        }
                    }
                }
            } else {
                // Single value: the basis line already states the figure; no slider needed.
            }

            if (drug.allowedIntervals.size > 1) {
                Text(text = "Interval", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    drug.allowedIntervals.forEachIndexed { index, hours ->
                        SegmentedButton(
                            selected = interval == hours,
                            onClick = { intervalState = hours },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = drug.allowedIntervals.size
                            )
                        ) {
                            Text("q${hours}h")
                        }
                    }
                }
            }

            DoseResultRows(drug = drug, result = result, weightKg = weightKg, intervalHours = interval)
            CopyResultButton(drug = drug, result = result)
        } else {
            val result = remember(drug, weightKg, ageMonths) { calculate(drug, weightKg, ageMonths) }
            DoseResultRows(drug = drug, result = result, weightKg = weightKg, intervalHours = null)
            CopyResultButton(drug = drug, result = result)
        }
        DrugInfoRows(drug = drug)
    }
}

private fun doseSliderLabel(drug: Drug, selected: Double): String {
    val unit = if (drug.basis == DosingBasis.PER_DAY) "mg/kg/day" else "mg/kg per dose"
    return "${formatNumber(selected)} $unit"
}

private fun indicationStopLabel(label: String, min: Double, max: Double?): String {
    val range = if (max != null && max > min) "${formatNumber(min)}–${formatNumber(max)}" else formatNumber(min)
    return "$label: $range mg/kg"
}

@Composable
private fun DoseResultRows(
    drug: Drug,
    result: DoseResult,
    weightKg: Double,
    intervalHours: Int?
) {
    val mg = result.totalMg
    if (result != DoseResult.EMPTY && mg != null) {
        if (result.ageBased) {
            DetailRow(
                label = "Dose",
                value = result.dosingLabel?.removePrefix("Age: ") ?: "Age-based"
            )
        } else if (weightKg > 0.0) {
            DetailRow(
                label = "Dose",
                value = "${formatNumber(mg / weightKg)} mg/kg per dose"
            )
        }
        // A volume is never shown without its concentration on the same line.
        val conc = drug.concentrations.firstOrNull()?.display
        DetailRow(
            label = "Volume",
            value = "${formatNumber(result.volumeMl)} ml (${formatNumber(mg)} mg)" +
                (if (conc != null) " · $conc" else "")
        )
        if (result.basis == DosingBasis.PER_DAY && !result.ageBased && result.mgPerDay != null && weightKg > 0.0) {
            val perDay = result.mgPerDay
            var line = "${formatNumber(perDay)} mg = ${formatNumber(perDay / weightKg)} mg/kg/day"
            val max = drug.maxPerKgPerDay
            if (max != null) {
                val pct = dailyPercentOfMax(perDay, weightKg, max)
                line += " ($pct% of ${formatNumber(max)} mg/kg/day maximum)"
            }
            DetailRow(label = "Per day", value = line)
        }
        // The specific cap replaces the old generic flag.
        capMessage(drug, result)?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (!result.ageBased && intervalHours != null) {
            DetailRow(
                label = "Frequency",
                value = frequencyLine(intervalHours, result.dosesPerDay)
            )
        } else {
            DetailRow(label = "Frequency", value = drug.frequency)
        }
        DetailRow(label = "Route", value = drug.route)
        maxDoseLine(drug)?.let { DetailRow(label = "Max dose", value = it) }
    } else {
        Text(
            text = "No dose calculated — weight or age required.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        DetailRow(label = "Frequency", value = drug.frequency)
        DetailRow(label = "Route", value = drug.route)
    }
}

private fun maxDoseLine(drug: Drug): String? {
    val parts = mutableListOf<String>()
    drug.maxPerDose?.let { parts += "${formatNumber(it)} mg per dose" }
    drug.maxPerDay?.let { parts += "${formatNumber(it)} mg per day" }
    drug.maxPerKgPerDay?.let { parts += "${formatNumber(it)} mg/kg/day" }
    if (parts.isEmpty()) {
        drug.maxDoseMg?.let { parts += "${formatNumber(it)} mg" }
    }
    return parts.joinToString(" · ").ifEmpty { null }
}

@Composable
private fun DrugInfoRows(drug: Drug) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        drug.concentrations.firstOrNull()?.let {
            DetailRow(label = "Concentration", value = it.display)
        }
        if (drug.sourceUrl != null) {
            SourceRow(title = drug.sourceTitle ?: "Source", url = drug.sourceUrl)
        }
        drug.notes?.let { DetailRow(label = "Note", value = it) }
        if (drug.category == DrugCategory.INJECTION) {
            drug.dilutionInstructions?.let { DetailRow(label = "Dilution", value = it) }
        }
    }
}

@Composable
private fun SourceRow(title: String, url: String) {
    val uriHandler = LocalUriHandler.current
    Text(
        text = "Source: $title",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable { uriHandler.openUri(url) }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyMedium
    )
}

@Suppress("DEPRECATION")
@Composable
private fun CopyResultButton(drug: Drug, result: DoseResult) {
    val clipboard = LocalClipboardManager.current
    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = { clipboard.setText(AnnotatedString(copyText(drug, result))) }) {
        Text("Copy Result")
    }
}

private fun copyText(drug: Drug, result: DoseResult): String {
    val mg = result.totalMg
    val conc = drug.concentrations.firstOrNull()?.display
    val doseLine = if (result == DoseResult.EMPTY || mg == null) "No dose calculated"
    else "${formatNumber(result.volumeMl)} ml (${formatNumber(mg)} mg)" +
        (if (conc != null) " [$conc]" else "")
    return buildString {
        appendLine(drug.fullName)
        appendLine("Dose: $doseLine")
        if (result.basis != null && result.mgPerDay != null) {
            appendLine("Per day: ${formatNumber(result.mgPerDay)} mg")
        }
        result.cappedBy?.let {
            val cap = when (it) {
                CappedBy.PER_DOSE -> "per dose"
                CappedBy.PER_DAY -> "per day"
                CappedBy.PER_KG_PER_DAY -> "per kg per day"
            }
            appendLine("Cap applied: $cap")
        }
        appendLine("Frequency: ${drug.frequency}")
        append("Route: ${drug.route}")
    }
}
