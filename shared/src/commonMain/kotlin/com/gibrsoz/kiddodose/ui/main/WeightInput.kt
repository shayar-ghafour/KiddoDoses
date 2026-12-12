package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.viewmodel.WeightViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

private val MIN_WEIGHT = 1.0
private val MAX_WEIGHT = 50.0
private const val SLIDER_STEPS = 48 // 1..50 kg in 1 kg steps: 50 values -> 48 interior steps.

/**
 * Simplified weight entry: one card, one clear answer.
 *
 * - Direct type-in + two big steppers (+/− 0.5 kg) + one slider (1 kg steps).
 */
@Composable
fun WeightInput(
    weightViewModel: WeightViewModel,
    modifier: Modifier = Modifier
) {
    val weight by weightViewModel.weightKg.collectAsState()
    val quickWeights by weightViewModel.quickWeights.collectAsState()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Child weight",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepperButton(
                    onClick = { weightViewModel.adjust(-0.5) }
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease weight by 0.5 kg")
                }

                WeightField(
                    weight = weight,
                    onConfirm = { weightViewModel.setWeight(it) },
                    modifier = Modifier.weight(1f)
                )

                StepperButton(
                    onClick = { weightViewModel.adjust(0.5) }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase weight by 0.5 kg")
                }
            }

            Text(
                text = "− / + adjust by 0.5 kg • slider moves by 1 kg",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Slider(
                value = weight.toFloat().coerceIn(MIN_WEIGHT.toFloat(), MAX_WEIGHT.toFloat()),
                onValueChange = { weightViewModel.setWeight(it.toDouble().roundToInt().toDouble()) },
                valueRange = MIN_WEIGHT.toFloat()..MAX_WEIGHT.toFloat(),
                steps = SLIDER_STEPS
            )

            if (quickWeights.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickWeights, key = { it }) { w ->
                        val selected = abs(weight - w.toDouble()) < 0.01
                        FilterChip(
                            selected = selected,
                            onClick = { weightViewModel.setQuickWeight(w) },
                            label = { Text("${formatNumber(w.toDouble())} kg") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        content()
    }
}

@Composable
private fun WeightField(
    weight: Double,
    onConfirm: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(weight) { mutableStateOf(formatNumber(weight)) }
    // Keep the field in sync when weight changes from slider/steppers.
    LaunchedEffect(weight) {
        val formatted = formatNumber(weight)
        if (text.toDoubleOrNull() != weight) text = formatted
    }
    OutlinedTextField(
        value = text,
        onValueChange = { next ->
            text = next
            next.toDoubleOrNull()?.let { parsed ->
                if (parsed in MIN_WEIGHT..MAX_WEIGHT) onConfirm(parsed)
            }
        },
        modifier = modifier,
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        suffix = { Text("kg", style = MaterialTheme.typography.bodyLarge) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                text.toDoubleOrNull()?.let { parsed ->
                    onConfirm(parsed.coerceIn(MIN_WEIGHT, MAX_WEIGHT))
                }
            }
        ),
        shape = RoundedCornerShape(16.dp)
    )
}
