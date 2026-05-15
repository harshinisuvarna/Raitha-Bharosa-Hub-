package com.rbh.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rbh.app.data.AppDatabase
import com.rbh.app.data.entity.HistoryEntity
import com.rbh.app.utils.SoilReading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rbh_prefs")

class AppRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val dao = db.historyDao()

    // Keys
    private val KEY_LANG = stringPreferencesKey("lang")
    private val KEY_NAME = stringPreferencesKey("name")
    private val KEY_CROP = stringPreferencesKey("crop")
    private val KEY_ONBOARDED = booleanPreferencesKey("onboarded")
    private val KEY_MOISTURE = intPreferencesKey("moisture")
    private val KEY_TEMPERATURE = intPreferencesKey("temperature")
    private val KEY_NPK_N = intPreferencesKey("npk_n")
    private val KEY_NPK_P = intPreferencesKey("npk_p")
    private val KEY_NPK_K = intPreferencesKey("npk_k")

    // Prefs flows
    val langFlow: Flow<String> = context.dataStore.data.map { it[KEY_LANG] ?: "en" }
    val nameFlow: Flow<String> = context.dataStore.data.map { it[KEY_NAME] ?: "" }
    val cropFlow: Flow<String> = context.dataStore.data.map { it[KEY_CROP] ?: "" }
    val onboardedFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_ONBOARDED] ?: false }
    val soilFlow: Flow<SoilReading> = context.dataStore.data.map {
        SoilReading(
            moisture = it[KEY_MOISTURE] ?: 18,
            temperature = it[KEY_TEMPERATURE] ?: 24,
            npkN = it[KEY_NPK_N] ?: 100,
            npkP = it[KEY_NPK_P] ?: 50,
            npkK = it[KEY_NPK_K] ?: 60
        )
    }

    // History
    val historyFlow: Flow<List<HistoryEntity>> = dao.getAllFlow()

    suspend fun setLang(lang: String) {
        context.dataStore.edit { it[KEY_LANG] = lang }
    }

    suspend fun saveProfile(name: String, crop: String) {
        context.dataStore.edit {
            it[KEY_NAME] = name
            it[KEY_CROP] = crop
            it[KEY_ONBOARDED] = true
        }
    }

    suspend fun resetOnboarding() {
        context.dataStore.edit {
            it[KEY_ONBOARDED] = false
            it[KEY_NAME] = ""
            it[KEY_CROP] = ""
        }
    }

    suspend fun saveSoil(reading: SoilReading) {
        context.dataStore.edit {
            it[KEY_MOISTURE] = reading.moisture
            it[KEY_TEMPERATURE] = reading.temperature
            it[KEY_NPK_N] = reading.npkN
            it[KEY_NPK_P] = reading.npkP
            it[KEY_NPK_K] = reading.npkK
        }
    }

    suspend fun insertHistory(entry: HistoryEntity) = dao.insert(entry)
    suspend fun deleteHistory(id: String) = dao.deleteById(id)
}
