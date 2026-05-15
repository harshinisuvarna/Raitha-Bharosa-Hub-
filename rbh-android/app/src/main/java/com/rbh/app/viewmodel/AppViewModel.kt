package com.rbh.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rbh.app.data.entity.HistoryEntity
import com.rbh.app.data.repository.AppRepository
import com.rbh.app.utils.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel(context: Context) : ViewModel() {

    private val repo = AppRepository(context)

    val lang: StateFlow<String> = repo.langFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "en")

    val farmerName: StateFlow<String> = repo.nameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val selectedCrop: StateFlow<String> = repo.cropFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val isOnboarded: StateFlow<Boolean> = repo.onboardedFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val soil: StateFlow<SoilReading> = repo.soilFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, generateSoilReading())

    val history: StateFlow<List<HistoryEntity>> = repo.historyFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Derived
    val sowingIndex: StateFlow<Int> = combine(soil, selectedCrop) { s, crop ->
        val thresholds = getCropThresholds(crop)
        calculateSowingIndex(s, thresholds)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val sowingAction: StateFlow<SowingAction> = sowingIndex
        .map { getActionFromIndex(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SowingAction.CAUTION)

    val cropLabel: StateFlow<String> = combine(selectedCrop, lang) { crop, l ->
        getCropLabel(crop, l)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun t(key: String): String = Translations.get(lang.value, key)

    fun setLang(l: String) {
        viewModelScope.launch { repo.setLang(l) }
    }

    fun saveProfile(name: String, crop: String) {
        viewModelScope.launch { repo.saveProfile(name, crop) }
    }

    fun resetOnboarding() {
        viewModelScope.launch { repo.resetOnboarding() }
    }

    fun saveSoil(reading: SoilReading) {
        viewModelScope.launch { repo.saveSoil(reading) }
    }

    fun refreshSoil() {
        viewModelScope.launch { repo.saveSoil(generateSoilReading()) }
    }

    fun addHistoryEntry(
        crop: String,
        sowingIndex: Int,
        status: String,
        npkN: Int,
        npkP: Int,
        npkK: Int,
        moisture: Int,
        observation: String
    ) {
        viewModelScope.launch {
            repo.insertHistory(
                HistoryEntity(
                    id = UUID.randomUUID().toString(),
                    date = System.currentTimeMillis(),
                    crop = crop,
                    sowingIndex = sowingIndex,
                    status = status,
                    npkN = npkN,
                    npkP = npkP,
                    npkK = npkK,
                    moisture = moisture,
                    observation = observation
                )
            )
        }
    }

    fun deleteHistoryEntry(id: String) {
        viewModelScope.launch { repo.deleteHistory(id) }
    }
}
