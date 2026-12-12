package com.gibrsoz.kiddodose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gibrsoz.kiddodose.data.DatasetInfo
import com.gibrsoz.kiddodose.data.DatasetUpdater
import com.gibrsoz.kiddodose.data.UpdateStatus
import com.gibrsoz.kiddodose.data.store.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val appPrefs: AppPrefs,
    private val updater: DatasetUpdater
) : ViewModel() {

    private val _themeMode = MutableStateFlow("system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    /** Versioned dataset display (§7.3): version, drug count, age, changelog. */
    val datasetInfo: StateFlow<DatasetInfo?> = updater.info
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Last manual or background update-check result. */
    val updateStatus: StateFlow<UpdateStatus> = updater.status
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UpdateStatus.Idle)

    init {
        viewModelScope.launch { appPrefs.themeMode.collect { _themeMode.value = it } }
        viewModelScope.launch {
            appPrefs.notificationsEnabled.collect { _notificationsEnabled.value = it }
        }
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        viewModelScope.launch { appPrefs.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        viewModelScope.launch { appPrefs.setNotificationsEnabled(enabled) }
    }

    fun checkForUpdates() {
        viewModelScope.launch { updater.checkForUpdates() }
    }

    fun revertToBundled() {
        viewModelScope.launch { updater.revertToBundled() }
    }
}
