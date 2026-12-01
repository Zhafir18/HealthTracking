package com.zhafir.gerak.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {
    private val goalKey = intPreferencesKey("weekly_goal")
    private val weightKey = intPreferencesKey("weight_kg")

    val goal: Flow<Int> = context.dataStore.data.map { it[goalKey] ?: 4 }

    /** Berat badan dalam kg, dipakai untuk menghitung kalori. */
    val weightKg: Flow<Int> = context.dataStore.data.map { it[weightKey] ?: 65 }

    val reminders: Flow<List<Boolean>> = context.dataStore.data.map { prefs ->
        List(3) { index -> prefs[booleanPreferencesKey("reminder_$index")] ?: false }
    }

    suspend fun setGoal(value: Int) {
        context.dataStore.edit { it[goalKey] = value }
    }

    suspend fun setWeight(value: Int) {
        context.dataStore.edit { it[weightKey] = value }
    }

    suspend fun setReminder(index: Int, enabled: Boolean) {
        context.dataStore.edit { it[booleanPreferencesKey("reminder_$index")] = enabled }
    }
}
