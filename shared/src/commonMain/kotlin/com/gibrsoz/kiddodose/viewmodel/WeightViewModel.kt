package com.gibrsoz.kiddodose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gibrsoz.kiddodose.data.store.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class WeightViewModel(private val appPrefs: AppPrefs) : ViewModel() {

    private val _weightKg = MutableStateFlow(10.0)
    val weightKg: StateFlow<Double> = _weightKg.asStateFlow()

    private val _useAgeBased = MutableStateFlow(false)
    val useAgeBased: StateFlow<Boolean> = _useAgeBased.asStateFlow()

    private val _ageMonths = MutableStateFlow(72)
    val ageMonths: StateFlow<Int> = _ageMonths.asStateFlow()

    private val _quickWeights = MutableStateFlow<List<Float>>(emptyList())
    val quickWeights: StateFlow<List<Float>> = _quickWeights.asStateFlow()

    init {
        viewModelScope.launch { appPrefs.weightKg.collect { _weightKg.value = it.toDouble() } }
        viewModelScope.launch { appPrefs.useAgeBased.collect { _useAgeBased.value = it } }
        viewModelScope.launch { appPrefs.ageMonths.collect { _ageMonths.value = it } }
        viewModelScope.launch { appPrefs.quickWeights.collect { _quickWeights.value = it } }
    }

    fun setWeight(weightKg: Double) {
        val rounded = (weightKg * 10).roundToInt() / 10.0
        _weightKg.value = rounded
        viewModelScope.launch { appPrefs.setWeightKg(rounded.toFloat()) }
    }

    fun adjust(delta: Double) = setWeight((_weightKg.value + delta).coerceIn(1.0, 50.0))

    fun setQuickWeight(weightKg: Float) {
        viewModelScope.launch {
            val current = appPrefs.quickWeights.first()
            val next = (if (current.contains(weightKg)) current else current + weightKg).take(8)
            appPrefs.setQuickWeights(next)
        }
    }

    fun toggleAgeBased() {
        val next = !_useAgeBased.value
        _useAgeBased.value = next
        viewModelScope.launch { appPrefs.setUseAgeBased(next) }
    }

    fun setAge(months: Int) {
        _ageMonths.value = months
        viewModelScope.launch { appPrefs.setAgeMonths(months) }
    }
}