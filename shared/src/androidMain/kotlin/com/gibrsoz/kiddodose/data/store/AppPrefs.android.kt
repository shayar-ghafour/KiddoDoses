package com.gibrsoz.kiddodose.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File

private lateinit var dataStoreContext: Context

/** Required before the first DataStore access (call once from MainActivity.onCreate). */
fun initDataStoreContext(context: Context) {
    dataStoreContext = context.applicationContext
}

actual fun createDataStore(): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
        produceFile = { File(dataStoreContext.filesDir, DATASTORE_FILE_NAME) }
    )