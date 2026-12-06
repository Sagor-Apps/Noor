package com.example.presentation.settings

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.repository.BackupRepository
import com.example.data.repository.PrayerRepository
import com.example.domain.model.AdhanSoundOption
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.City
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.ThemeMode
import com.example.service.AdhanAlarmScheduler
import com.example.widget.NoorCalendarPrayerWidget
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val cities: List<City> = emptyList(),
    val canScheduleExactAlarms: Boolean = true,
    val statusMessage: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val prayerRepository: PrayerRepository,
    private val backupRepository: BackupRepository,
    private val alarmScheduler: AdhanAlarmScheduler,
) : ViewModel() {

    private val statusMsg = MutableStateFlow<String?>(null)
    private val exactAlarmRefresh = MutableStateFlow(0)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsDataStore.settingsFlow,
        statusMsg,
        exactAlarmRefresh,
    ) { settings, msg, _ ->
        SettingsUiState(
            settings = settings,
            cities = prayerRepository.getAllCities(),
            canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SettingsUiState(
            cities = prayerRepository.getAllCities(),
            canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
        ),
    )

    fun refreshPermissions() {
        exactAlarmRefresh.value++
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            settingsDataStore.setLanguage(lang)
            updateWidgetAndAlarms()
        }
    }

    fun setUseBanglaDigits(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setUseBanglaDigits(enabled)
            runCatching { NoorCalendarPrayerWidget().updateAll(context) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsDataStore.setThemeMode(mode) }
    }

    fun refreshAutoLocation() {
        viewModelScope.launch {
            prayerRepository.refreshAutoLocation()
            updateWidgetAndAlarms()
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            prayerRepository.selectManualCity(city)
            updateWidgetAndAlarms()
        }
    }

    fun setCalculationMethod(method: CalculationMethodOption) {
        viewModelScope.launch {
            settingsDataStore.setCalculationMethod(method)
            updateWidgetAndAlarms()
        }
    }

    fun setAsrMethod(method: AsrMethodOption) {
        viewModelScope.launch {
            settingsDataStore.setAsrMethod(method)
            updateWidgetAndAlarms()
        }
    }

    fun setPrayerAdjustment(prayer: PrayerName, minutes: Int) {
        viewModelScope.launch {
            settingsDataStore.setPrayerAdjustment(prayer, minutes)
            updateWidgetAndAlarms()
        }
    }

    fun setPrayerNotification(prayer: PrayerName, mode: PrayerNotificationMode) {
        viewModelScope.launch {
            settingsDataStore.setPrayerNotification(prayer, mode)
            alarmScheduler.rescheduleAllPrayerAlarms()
        }
    }

    fun setAdhanSound(sound: AdhanSoundOption) {
        viewModelScope.launch {
            settingsDataStore.setAdhanSound(sound)
            alarmScheduler.rescheduleAllPrayerAlarms()
        }
    }

    fun setSilentModeReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setSilentModeReminder(enabled)
            alarmScheduler.rescheduleAllPrayerAlarms()
        }
    }

    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch {
            settingsDataStore.setHijriAdjustment(days)
            runCatching { NoorCalendarPrayerWidget().updateAll(context) }
        }
    }

    fun setArabicFontSize(sp: Float) {
        viewModelScope.launch { settingsDataStore.setArabicFontSize(sp) }
    }

    fun setTranslationFontSize(sp: Float) {
        viewModelScope.launch { settingsDataStore.setTranslationFontSize(sp) }
    }

    suspend fun exportBackupJson(): String = backupRepository.exportBackupJson()

    fun importBackupJson(raw: String, successMsg: String, failMsg: String) {
        viewModelScope.launch {
            val res = backupRepository.importBackupJson(raw)
            statusMsg.value = if (res.isSuccess) {
                updateWidgetAndAlarms()
                successMsg
            } else {
                failMsg
            }
        }
    }

    fun setStatusMessage(msg: String?) {
        statusMsg.value = msg
    }

    private suspend fun updateWidgetAndAlarms() {
        alarmScheduler.rescheduleAllPrayerAlarms()
        runCatching { NoorCalendarPrayerWidget().updateAll(context) }
    }
}
