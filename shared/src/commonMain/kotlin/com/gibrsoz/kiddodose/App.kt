package com.gibrsoz.kiddodose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.gibrsoz.kiddodose.di.appModule
import com.gibrsoz.kiddodose.navigation.AppNavigation
import com.gibrsoz.kiddodose.ui.theme.KiddoDoseTheme
import com.gibrsoz.kiddodose.viewmodel.SettingsViewModel
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration { modules(appModule) }) {
        val settingsViewModel: SettingsViewModel = koinViewModel()
        val themeMode by settingsViewModel.themeMode.collectAsState()
        KiddoDoseTheme(themeMode = themeMode) {
            AppNavigation()
        }
    }
}