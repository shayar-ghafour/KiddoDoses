package com.gibrsoz.kiddodose.di

import com.gibrsoz.kiddodose.data.store.AppPrefs
import com.gibrsoz.kiddodose.data.store.createDataStore
import org.koin.dsl.module

val appModule = module {
    single { AppPrefs(createDataStore()) }
    // ViewModels are registered here once they exist (step 05).
}