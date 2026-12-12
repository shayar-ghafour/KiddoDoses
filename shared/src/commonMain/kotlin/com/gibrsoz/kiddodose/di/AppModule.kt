package com.gibrsoz.kiddodose.di

import com.gibrsoz.kiddodose.data.DEFAULT_MANIFEST_URL
import com.gibrsoz.kiddodose.data.DatasetUpdater
import com.gibrsoz.kiddodose.data.createHttpClient
import com.gibrsoz.kiddodose.data.store.AppPrefs
import com.gibrsoz.kiddodose.data.store.createDataStore
import com.gibrsoz.kiddodose.viewmodel.DrugListViewModel
import com.gibrsoz.kiddodose.viewmodel.SettingsViewModel
import com.gibrsoz.kiddodose.viewmodel.WeightViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { AppPrefs(createDataStore()) }
    // Phase 4: single updater shared by the drug list (dataset) and Settings (status).
    // New Ktor dependency noted per ground rule 6: ktor-client-core (common) +
    // ktor-client-okhttp (Android) + ktor-client-darwin (iOS).
    single { DatasetUpdater(createHttpClient(), get<AppPrefs>(), DEFAULT_MANIFEST_URL) }
    viewModelOf(::WeightViewModel)
    viewModelOf(::DrugListViewModel)
    viewModelOf(::SettingsViewModel)
}
