package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.viewmodel.WeightViewModel
import kotlin.math.abs

private val MIN_WEIGHT = 1.0
private val MAX_WEIGHT = 50.0

@Composable
fun WeightInput(
    weightViewModel: WeightViewModel,
    modifier: Modifier = Modifier
) {
    val weight by weightViewModel.weightKg.collectAsState()
    val useAgeBased by weightViewModel.useAgeBased.collectAsState()
    val ageMonths by weightViewModel.ageMonths.collectAsState()
    val quickWeights by weightViewModel.quickWeights.collectAsState()

    Column(modifier = modifier.padding(horizontal = 16.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${formatNumber(weight)} kg",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StepButton("-1") { weightViewModel.adjust(-1.0) }
                StepButton("-0.5") { weightViewModel.adjust(-0.5) }
                StepButton("+0.5") { weightViewModel.adjust(0.5) }
                StepButton("+1") { weightViewModel.adjust(1.0) }
            }
        }

        Slider(
            value = weight.toFloat(),
            onValueChange = { weightViewModel.setWeight(it.toDouble()) },
            valueRange = MIN_WEIGHT.toFloat()..MAX_WEIGHT.toFloat(),
            steps = 48,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                activeTickColor = MaterialTheme.colorScheme.onPrimary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                inactiveTickColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickWeights.forEach { w ->
                FilterChip(
                    selected = abs(weight - w.toDouble()) < 0.01,
                    onClick = { weightViewModel.setQuickWeight(w) },
                    label = { Text(formatNumber(w.toDouble())) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Age-based dosing",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.weight(1f))
            Switch(checked = useAgeBased, onCheckedChange = { weightViewModel.toggleAgeBased() })
        }

        if (useAgeBased) {
            val years = ageMonths / 12
            val months = ageMonths % 12
            Text(
                text = if (months == 0) "$years years" else "$years y $months mo",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
            Slider(
                value = minOf(ageMonths, 168).toFloat(),
                onValueChange = { weightViewModel.setAge(it.toInt()) },
                valueRange = 1f..168f
            )
        }
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(label)
    }
}