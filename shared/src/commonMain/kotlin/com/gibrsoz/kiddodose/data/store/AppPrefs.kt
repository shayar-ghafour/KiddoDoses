package com.gibrsoz.kiddodose.data.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.gibrsoz.kiddodose.data.DatasetDiskStore
import com.gibrsoz.kiddodose.data.StoredDataset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

const val DATASTORE_FILE_NAME = "kiddodose.preferences_pb"

/** On Android this needs a Context supplied first via [initDataStoreContext]. */
expect fun createDataStore(): DataStore<Preferences>

/** Read/write access to the app's persisted preferences, keyed by DataStore. */
class AppPrefs(private val dataStore: DataStore<Preferences>) : DatasetDiskStore {

    val weightKg: Flow<Float> = dataStore.data.map { it[Keys.WEIGHT_KG] ?: 10.0f }
    val useAgeBased: Flow<Boolean> = dataStore.data.map { it[Keys.USE_AGE_BASED] ?: false }
    val ageMonths: Flow<Int> = dataStore.data.map { it[Keys.AGE_MONTHS] ?: 72 }
    val themeMode: Flow<String> = dataStore.data.map { it[Keys.THEME_MODE] ?: "system" }
    val favorites: Flow<Set<String>> =
        dataStore.data.map { it[Keys.FAVORITES]?.decodeStringSet() ?: emptySet() }
    val quickWeights: Flow<List<Float>> =
        dataStore.data.map { it[Keys.QUICK_WEIGHTS]?.decodeFloatList() ?: emptyList() }
    val notificationsEnabled: Flow<Boolean> =
        dataStore.data.map { it[Keys.NOTIFICATIONS] ?: true }

    suspend fun setWeightKg(value: Float) = dataStore.edit { it[Keys.WEIGHT_KG] = value }
    suspend fun setUseAgeBased(value: Boolean) = dataStore.edit { it[Keys.USE_AGE_BASED] = value }
    suspend fun setAgeMonths(value: Int) = dataStore.edit { it[Keys.AGE_MONTHS] = value }
    suspend fun setThemeMode(value: String) = dataStore.edit { it[Keys.THEME_MODE] = value }
    suspend fun setNotificationsEnabled(value: Boolean) =
        dataStore.edit { it[Keys.NOTIFICATIONS] = value }
    suspend fun setQuickWeights(value: List<Float>) =
        dataStore.edit { it[Keys.QUICK_WEIGHTS] = value.encodeFloatList() }

    suspend fun setFavorite(id: String, enabled: Boolean) = dataStore.edit { prefs ->
        val current = prefs[Keys.FAVORITES]?.decodeStringSet() ?: emptySet()
        val next = if (enabled) current + id else current - id
        prefs[Keys.FAVORITES] = next.encodeStringSet()
    }

    // Phase 4: cached remote dataset (offline-first fallback chain: cached -> bundled).
    override suspend fun readCached(): StoredDataset? {
        val prefs = dataStore.data.first()
        val json = prefs[Keys.DATASET_JSON] ?: return null
        val version = prefs[Keys.DATASET_VERSION] ?: return null
        if (json.isBlank() || version.isBlank()) return null
        return StoredDataset(
            json = json,
            version = version,
            updatedAtMs = prefs[Keys.DATASET_UPDATED_AT] ?: 0L,
            changelog = prefs[Keys.DATASET_CHANGELOG] ?: ""
        )
    }

    override suspend fun writeCached(json: String, version: String, updatedAtMs: Long, changelog: String) {
        dataStore.edit { prefs ->
            prefs[Keys.DATASET_JSON] = json
            prefs[Keys.DATASET_VERSION] = version
            prefs[Keys.DATASET_UPDATED_AT] = updatedAtMs
            prefs[Keys.DATASET_CHANGELOG] = changelog
        }
    }

    override suspend fun clearCached() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.DATASET_JSON)
            prefs.remove(Keys.DATASET_VERSION)
            prefs.remove(Keys.DATASET_UPDATED_AT)
            prefs.remove(Keys.DATASET_CHANGELOG)
        }
    }

    private object Keys {
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val USE_AGE_BASED = booleanPreferencesKey("use_age_based")
        val AGE_MONTHS = intPreferencesKey("age_months")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FAVORITES = stringPreferencesKey("favorites")
        val QUICK_WEIGHTS = stringPreferencesKey("quick_weights")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val DATASET_JSON = stringPreferencesKey("dataset_json")
        val DATASET_VERSION = stringPreferencesKey("dataset_version")
        val DATASET_UPDATED_AT = longPreferencesKey("dataset_updated_at")
        val DATASET_CHANGELOG = stringPreferencesKey("dataset_changelog")
    }

    private companion object {
        private val json = Json

        private fun Set<String>.encodeStringSet(): String =
            json.encodeToString(ListSerializer(String.serializer()), toList())

        private fun String.decodeStringSet(): Set<String> =
            json.decodeFromString(ListSerializer(String.serializer()), this).toSet()

        private fun List<Float>.encodeFloatList(): String =
            json.encodeToString(ListSerializer(Float.serializer()), this)

        private fun String.decodeFloatList(): List<Float> =
            json.decodeFromString(ListSerializer(Float.serializer()), this)
    }
}