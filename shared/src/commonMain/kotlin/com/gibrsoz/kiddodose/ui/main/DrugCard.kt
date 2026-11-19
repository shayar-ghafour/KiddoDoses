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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.calculate
import com.gibrsoz.kiddodose.data.models.DoseResult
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
    val result = remember(drug, weightKg, ageMonths) { calculate(drug, weightKg, ageMonths) }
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
                        Text(
                            text = doseSummary(result),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (result.ageBased) {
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
                DrugCardDetails(drug = drug, result = result)
            }
        }
    }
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

private fun doseSummary(result: DoseResult): String {
    val mg = result.totalMg
    if (result == DoseResult.EMPTY || mg == null) return "No dose data"
    return "${formatNumber(result.volumeMl)} ml = ${formatNumber(mg)} mg"
}

@Composable
private fun DrugCardDetails(drug: Drug, result: DoseResult) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        drug.concentrations.firstOrNull()?.let {
            DetailRow(label = "Concentration", value = it.display)
        }
        val mg = result.totalMg
        if (result != DoseResult.EMPTY && mg != null) {
            val source = if (result.ageBased) {
                result.dosingLabel?.removePrefix("Age: ") ?: "Age-based"
            } else {
                "Weight-based"
            }
            DetailRow(label = "Dose", value = source)
            DetailRow(label = "Volume", value = "${formatNumber(result.volumeMl)} ml (${formatNumber(mg)} mg)")
            if (result.maxDoseApplied) {
                Text(
                    text = "Max dose applied",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Text(
                text = "No dose calculated — weight or age required.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DetailRow(label = "Frequency", value = drug.frequency)
        DetailRow(label = "Route", value = drug.route)
        drug.maxDoseMg?.let { DetailRow(label = "Max dose", value = "${formatNumber(it)} mg") }
        drug.notes?.let { DetailRow(label = "Note", value = it) }
        if (drug.category == DrugCategory.INJECTION) {
            drug.dilutionInstructions?.let { DetailRow(label = "Dilution", value = it) }
        }
        CopyResultButton(drug = drug, result = result)
    }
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
    val doseLine = if (result == DoseResult.EMPTY || mg == null) "No dose calculated"
    else "${formatNumber(result.volumeMl)} ml (${formatNumber(mg)} mg)"
    return buildString {
        appendLine(drug.fullName)
        appendLine("Dose: $doseLine")
        appendLine("Frequency: ${drug.frequency}")
        append("Route: ${drug.route}")
    }
}