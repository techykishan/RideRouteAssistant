package com.personalrideassistant.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val PREFERENCES_NAME = "ride_assistant_prefs"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREFERENCES_NAME)

class AppPreferences(private val context: Context) {
    companion object {
        private val CURRENCY_KEY = stringPreferencesKey("currency")
        private val DISTANCE_UNIT_KEY = stringPreferencesKey("distance_unit")
    }

    val currencyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[CURRENCY_KEY] ?: "INR"
    }

    val distanceUnitFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[DISTANCE_UNIT_KEY] ?: "km"
    }

    suspend fun setCurrency(currency: String) {
        context.dataStore.edit { prefs ->
            prefs[CURRENCY_KEY] = currency
        }
    }

    suspend fun setDistanceUnit(unit: String) {
        context.dataStore.edit { prefs ->
            prefs[DISTANCE_UNIT_KEY] = unit
        }
    }
}
