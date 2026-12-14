package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.calculate
import com.gibrsoz.kiddodose.data.models.CappedBy
import com.gibrsoz.kiddodose.data.models.DoseResult
import com.gibrsoz.kiddodose.data.models.DosingBasis
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.ui.components.StarButton

/**
 * Simplified card: collapsed shows the answer, expanded explains it.
 *
 * Collapsed = name + big dose + one schedule line. Everything technical
 * (basis math, caps, source) lives inside the expanded view.
 */
@Composable
fun DrugCard(
    drug: Drug,
    weightKg: Double,
    isFavorite: Boolean,
    onToggleFavorite: (id: String, newFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = remember(drug, weightKg) { calculate(drug, weightKg) }
    var expanded by rememberSaveable(drug.id) { mutableStateOf(false) }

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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarButton(
                    favorited = isFavorite,
                    onToggle = { onToggleFavorite(drug.id, !isFavorite) }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = drug.displayName + " " + (drug.concentrations.firstOrNull()?.display ?: ""),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    CollapsedDose(summary, drug.concentrations.firstOrNull()?.display, doseUnit(drug))
                    Text(
                        text = scheduleLine(drug),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                    weightKg = weightKg
                )
            }
        }
    }
}

@Composable
private fun CollapsedDose(result: DoseResult, concDisplay: String?, unit: String = "mg") {
    val mg = result.totalMg
    if (result == DoseResult.EMPTY || mg == null) {
        Text(
            text = "Enter weight to see dose",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "${formatNumber(result.volumeMl)} ml",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "(${formatNumber(mg)} $unit" + (if (concDisplay != null) " · $concDisplay" else "") + ")",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun scheduleLine(drug: Drug): String {
    val freq = frequencyShort(drug)
    return "$freq · ${drug.route}"
}

private fun frequencyShort(drug: Drug): String {
    drug.allowedIntervals.singleOrNull()?.let { h ->
        return if (h == 24) "Once daily" else "Every $h hours"
    }
    return drug.frequency
}

@Composable
private fun DrugCardDetails(
    drug: Drug,
    weightKg: Double
) {
    var weightConfirmed by rememberSaveable(drug.id, weightKg) { mutableStateOf(false) }
    val slip = remember(weightKg, weightConfirmed) {
        if (weightConfirmed) null else slipAlternative(weightKg)
    }
    var showMore by rememberSaveable(drug.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (slip != null) {
            WarningText(
                "Weight ${formatNumber(weightKg)} kg looks unusually high — " +
                    "did you mean ${formatNumber(slip)} kg?"
            )
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { weightConfirmed = true }
            ) {
                Text("Confirm ${formatNumber(weightKg)} kg")
            }
            NoteText(drug)
            return
        }

        val weightDose = drug.weightDose
        if (weightDose != null) {
            val min = weightDose.minMgPerKg
            var selected by rememberSaveable(drug.id) { mutableStateOf(min) }
            var intervalState by rememberSaveable(drug.id) { mutableStateOf(drug.defaultInterval) }
            val interval = if (intervalState in drug.allowedIntervals) intervalState else drug.defaultInterval

            val upper = sliderUpperBound(drug, weightKg, interval) ?: min
            val top = maxOf(min, upper)
            val effective = snapDoseToStep(selected.coerceIn(min, top), min, top)
            val result = remember(drug, weightKg, effective, interval) {
                calculate(drug, weightKg, effective, interval)
            }

            // 1. The answer, highlighted.
            ResultHero(drug = drug, result = result, weightKg = weightKg)

            // 2. Adjustments, only when there is something to adjust.
            if (top > min) {
                AdjustBlock(
                    drug = drug,
                    effective = effective,
                    min = min,
                    top = top,
                    onSelect = { selected = snapDoseToStep(it.coerceIn(min, top), min, top) }
                )
            }
            if (drug.allowedIntervals.size > 1) {
                IntervalBlock(
                    intervals = drug.allowedIntervals,
                    selected = interval,
                    onSelect = { intervalState = it }
                )
            } else {
                basisLine(drug, effective, interval)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            CopyResultButton(drug = drug, result = result)
        } else {
            val result = remember(drug, weightKg) { calculate(drug, weightKg) }
            ResultHero(drug = drug, result = result, weightKg = weightKg)
            CopyResultButton(drug = drug, result = result)
        }

        // 3. Safety + reference info, de-emphasised.
        SafetyBlock(drug = drug)

        TextButton(onClick = { showMore = !showMore }) {
            Text(if (showMore) "Hide details" else "Details & source")
        }
        if (showMore) {
            MoreInfoBlock(drug = drug)
        }
    }
}

@Composable
private fun ResultHero(drug: Drug, result: DoseResult, weightKg: Double) {
    val mg = result.totalMg
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (result != DoseResult.EMPTY && mg != null) {
                Text(
                    text = "Give ${formatNumber(result.volumeMl)} ml",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                val conc = drug.concentrations.firstOrNull()?.display
                Text(
                    text = "= ${formatNumber(mg)} ${doseUnit(drug)}" + (if (conc != null) " ($conc)" else ""),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (result.basis == DosingBasis.PER_DAY && result.mgPerDay != null) {
                    val perDay = result.mgPerDay
                    var line = "${formatNumber(perDay)} ${doseUnit(drug)} per day"
                    drug.maxPerKgPerDay?.let { max ->
                        if (weightKg > 0.0) {
                            val pct = dailyPercentOfMax(perDay, weightKg, max)
                            line += " ($pct% of max)"
                        }
                    }
                    Text(text = line, style = MaterialTheme.typography.bodySmall)
                }
                capMessage(drug, result)?.let {
                    Text(
                        text = "⚠ $it",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "No dose calculated — enter weight.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun AdjustBlock(
    drug: Drug,
    effective: Double,
    min: Double,
    top: Double,
    onSelect: (Double) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "Strength · ${doseSliderLabel(drug, effective)}",
            style = MaterialTheme.typography.labelLarge
        )
        androidx.compose.material3.Slider(
            value = effective.toFloat(),
            onValueChange = { onSelect(it.toDouble()) },
            valueRange = min.toFloat()..top.toFloat()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatNumber(min)} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${formatNumber(top)} max",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (drug.indications.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(drug.indications, key = { it.label }) { stop ->
                    val stopValue = stop.minMgPerKg.coerceIn(min, top)
                    FilterChip(
                        selected = effective == snapDoseToStep(stopValue, min, top),
                        onClick = { onSelect(stopValue) },
                        label = { Text(indicationStopLabel(stop.label, stop.minMgPerKg, stop.maxMgPerKg)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun IntervalBlock(
    intervals: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = "How often", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(intervals, key = { it }) { hours ->
                FilterChip(
                    selected = selected == hours,
                    onClick = { onSelect(hours) },
                    label = { Text(if (hours == 24) "Once daily" else "Every $hours h") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }
        Text(
            text = frequencyLine(selected, if (selected == 24) null else 24.0 / selected),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SafetyBlock(drug: Drug) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        maxDoseLine(drug)?.let {
            Text(
                text = "Max: $it",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "${frequencyLong(drug)} · ${drug.route}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun frequencyLong(drug: Drug): String {
    drug.allowedIntervals.singleOrNull()?.let { h ->
        return if (h == 24) "Once daily" else "Every $h hours"
    }
    return drug.frequency
}

@Composable
private fun MoreInfoBlock(drug: Drug) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        drug.concentrations.firstOrNull()?.let {
            DetailRow(label = "Mix", value = it.display)
        }
        if (drug.sourceUrl != null) {
            SourceRow(title = drug.sourceTitle ?: "Source", url = drug.sourceUrl)
        }
        drug.notes?.let { DetailRow(label = "Note", value = it) }
        if (drug.category == DrugCategory.INJECTION) {
            drug.dilutionInstructions?.let { DetailRow(label = "Mixing", value = it) }
        }
    }
}

@Composable
private fun WarningText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun NoteText(drug: Drug) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        drug.notes?.let { DetailRow(label = "Note", value = it) }
        MoreInfoBlock(drug = drug)
    }
}

private fun doseSliderLabel(drug: Drug, selected: Double): String {
    val unit = doseUnit(drug)
    return when (drug.basis) {
        DosingBasis.FIXED -> "${formatNumber(selected)} $unit each dose"
        DosingBasis.PER_DAY -> "${formatNumber(selected)} $unit/kg/day"
        DosingBasis.PER_DOSE -> "${formatNumber(selected)} $unit/kg each dose"
    }
}

private fun indicationStopLabel(label: String, min: Double, max: Double?): String {
    val range = if (max != null && max > min) "${formatNumber(min)}–${formatNumber(max)}" else formatNumber(min)
    return "$label · $range"
}

private fun maxDoseLine(drug: Drug): String? {
    val parts = mutableListOf<String>()
    drug.maxPerDose?.let { parts += "${formatNumber(it)} ${doseUnit(drug)} each dose" }
    drug.maxPerDay?.let { parts += "${formatNumber(it)} ${doseUnit(drug)} per day" }
    drug.maxPerKgPerDay?.let { parts += "${formatNumber(it)} mg/kg/day" }
    if (parts.isEmpty()) {
        drug.maxDoseMg?.let { parts += "${formatNumber(it)} mg" }
    }
    return parts.joinToString(" · ").ifEmpty { null }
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

@Composable
private fun CopyResultButton(drug: Drug, result: DoseResult) {
    val clipboard = LocalClipboardManager.current
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = { clipboard.setText(AnnotatedString(copyText(drug, result))) }
    ) {
        Icon(Icons.Filled.ContentCopy, contentDescription = null)
        Text("  Copy result", modifier = Modifier.padding(start = 4.dp))
    }
}

private fun copyText(drug: Drug, result: DoseResult): String {
    val mg = result.totalMg
    val conc = drug.concentrations.firstOrNull()?.display
    val doseLine = if (result == DoseResult.EMPTY || mg == null) "No dose calculated"
    else "Give ${formatNumber(result.volumeMl)} ml (${formatNumber(mg)} ${doseUnit(drug)})" +
        (if (conc != null) " [$conc]" else "")
    return buildString {
        appendLine(drug.fullName)
        appendLine("Dose: $doseLine")
        if (result.basis != null && result.mgPerDay != null) {
            appendLine("Per day: ${formatNumber(result.mgPerDay)} ${doseUnit(drug)}")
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
