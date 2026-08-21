package com.gibrsoz.kiddodose.di

import com.gibrsoz.kiddodose.data.store.AppPrefs
import com.gibrsoz.kiddodose.data.store.createDataStore
import com.gibrsoz.kiddodose.viewmodel.DrugListViewModel
import com.gibrsoz.kiddodose.viewmodel.SettingsViewModel
import com.gibrsoz.kiddodose.viewmodel.WeightViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { AppPrefs(createDataStore()) }
    viewModelOf(::WeightViewModel)
    viewModelOf(::DrugListViewModel)
    viewModelOf(::SettingsViewModel)
}