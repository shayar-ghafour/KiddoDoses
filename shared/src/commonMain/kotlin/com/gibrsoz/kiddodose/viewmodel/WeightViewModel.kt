package com.gibrsoz.kiddodose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gibrsoz.kiddodose.data.store.AppPrefs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal const val MAX_QUICK_WEIGHTS = 8

internal fun mergeQuickWeight(current: List<Float>, new: Float, max: Int): List<Float> =
    (listOf(new) + current.filterNot { it == new }).take(max)

class WeightViewModel(private val appPrefs: AppPrefs) : ViewModel() {

    private val _weightKg = MutableStateFlow(10.0)
    val weightKg: StateFlow<Double> = _weightKg.asStateFlow()

    private val _quickWeights = MutableStateFlow(DEFAULT_QUICK_WEIGHTS)
    val quickWeights: StateFlow<List<Float>> = _quickWeights.asStateFlow()

    private var historySaveJob: Job? = null

    init {
        viewModelScope.launch { appPrefs.weightKg.collect { _weightKg.value = it.toDouble() } }
        viewModelScope.launch {
            appPrefs.quickWeights.collect { stored ->
                _quickWeights.value = stored.ifEmpty { DEFAULT_QUICK_WEIGHTS }
            }
        }
    }

    fun setWeight(weightKg: Double) {
        val rounded = (weightKg * 10).roundToInt() / 10.0
        _weightKg.value = rounded
        viewModelScope.launch { appPrefs.setWeightKg(rounded.toFloat()) }
        scheduleHistorySave(rounded.toFloat())
    }

    fun adjust(delta: Double) = setWeight((_weightKg.value + delta).coerceIn(1.0, 50.0))

    fun setQuickWeight(weightKg: Float) {
        setWeight(weightKg.toDouble())
    }

    private fun scheduleHistorySave(weightKg: Float) {
        historySaveJob?.cancel()
        historySaveJob = viewModelScope.launch {
            delay(HISTORY_SAVE_DELAY_MS)
            addQuickWeight(weightKg)
        }
    }

    private suspend fun addQuickWeight(weightKg: Float) {
        val next = mergeQuickWeight(_quickWeights.value.ifEmpty { DEFAULT_QUICK_WEIGHTS }, weightKg, MAX_QUICK_WEIGHTS)
        if (next == _quickWeights.value) return
        _quickWeights.value = next
        appPrefs.setQuickWeights(next)
    }

    companion object {
        val DEFAULT_QUICK_WEIGHTS = listOf(12f, 15f, 18f, 24f, 30f)
        const val HISTORY_SAVE_DELAY_MS = 2_000L
    }
}
