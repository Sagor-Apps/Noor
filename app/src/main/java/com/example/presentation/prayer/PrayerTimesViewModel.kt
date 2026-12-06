package com.example.presentation.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.repository.PrayerRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.City
import com.example.domain.model.DailyPrayerSchedule
import com.example.service.AdhanAlarmScheduler
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrayerTimesUiState(
    val settings: AppSettings = AppSettings(),
    val schedule: DailyPrayerSchedule? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val isRamadan: Boolean = false,
    val sehriCountdown: String = "",
    val iftarCountdown: String = "",
    val cities: List<City> = emptyList(),
)

@HiltViewModel
class PrayerTimesViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val prayerRepository: PrayerRepository,
    private val alarmScheduler: AdhanAlarmScheduler,
) : ViewModel() {

    private val cities = prayerRepository.getAllCities()

    private var cachedSettings: AppSettings? = null
    private var cachedDayKey: Long = -1L
    private var cachedSchedule: DailyPrayerSchedule? = null
    private var cachedIsRamadan: Boolean = false

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    val uiState: StateFlow<PrayerTimesUiState> = combine(
        settingsDataStore.settingsFlow,
        tickerFlow,
    ) { settings, nowMs ->
        val tz = java.util.TimeZone.getTimeZone(settings.cachedTimeZoneId)
        val dayKey = (nowMs + tz.getOffset(nowMs)) / 86_400_000L
        val prevSchedule = cachedSchedule
        val needsRecompute = cachedSettings != settings ||
            cachedDayKey != dayKey ||
            prevSchedule == null ||
            nowMs >= prevSchedule.nextPrayerMillis

        val schedule = if (needsRecompute) {
            val fresh = prayerRepository.getScheduleForSettings(settings, nowMs)
            val hijri = HijriCalendarEngine.todayHijri(settings.cachedTimeZoneId, settings.hijriAdjustmentDays)
            cachedSettings = settings
            cachedDayKey = dayKey
            cachedSchedule = fresh
            cachedIsRamadan = hijri.month == 9
            fresh
        } else {
            prevSchedule
        }

        val useBnDigits = settings.useBanglaDigits
        val sehriLeft = if (cachedIsRamadan && schedule.sehriEndMillis > nowMs) {
            DigitFormatter.formatCountdown(schedule.sehriEndMillis - nowMs, useBnDigits)
        } else {
            ""
        }
        val iftarLeft = if (cachedIsRamadan && schedule.iftarMillis > nowMs && nowMs >= schedule.sehriEndMillis) {
            DigitFormatter.formatCountdown(schedule.iftarMillis - nowMs, useBnDigits)
        } else {
            ""
        }

        PrayerTimesUiState(
            settings = settings,
            schedule = schedule,
            nowMillis = nowMs,
            isRamadan = cachedIsRamadan,
            sehriCountdown = sehriLeft,
            iftarCountdown = iftarLeft,
            cities = cities,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PrayerTimesUiState(cities = cities),
    )

    fun refreshGpsLocation() {
        viewModelScope.launch {
            if (prayerRepository.refreshAutoLocation()) {
                alarmScheduler.rescheduleAllPrayerAlarms()
            }
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            prayerRepository.selectManualCity(city)
            alarmScheduler.rescheduleAllPrayerAlarms()
        }
    }
}
