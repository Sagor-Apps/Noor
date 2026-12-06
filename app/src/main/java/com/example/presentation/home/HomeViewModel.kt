package com.example.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.user.PrayerLogEntity
import com.example.data.local.db.user.ReadingProgressEntity
import com.example.data.location.LocationProvider
import com.example.data.repository.PrayerRepository
import com.example.data.repository.QuranRepository
import com.example.data.repository.ToolsRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.City
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.HijriDate
import com.example.domain.model.PrayerName
import com.example.service.AdhanAlarmScheduler
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

data class HomeUiState(
    val settings: AppSettings = AppSettings(),
    val schedule: DailyPrayerSchedule? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val hijriDate: HijriDate = HijriDate(1447, 1, 1),
    val hijriFormatted: String = "",
    val gregorianFormatted: String = "",
    val headerDateFormatted: String = "",
    val countdownText: String = "00:00:00",
    val currentPrayerProgress: Float = 0f,
    val isRamadan: Boolean = false,
    val readingProgress: ReadingProgressEntity? = null,
    val todayIso: String = "",
    val todayPrayerLog: PrayerLogEntity = PrayerLogEntity(""),
    val prayerStreakDays: Int = 0,
    val memorizedAyahCount: Int = 0,
    val hasLocationPermission: Boolean = false,
    val locationRationaleDismissed: Boolean = false,
    val isRefreshingLocation: Boolean = false,
    val cities: List<City> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val prayerRepository: PrayerRepository,
    private val quranRepository: QuranRepository,
    private val toolsRepository: ToolsRepository,
    private val locationProvider: LocationProvider,
    private val alarmScheduler: AdhanAlarmScheduler,
) : ViewModel() {

    private val cities = prayerRepository.getAllCities()

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private val rationaleDismissed = MutableStateFlow(false)
    private val refreshingLoc = MutableStateFlow(false)

    // Cached per (settings, dayKey, nextPrayerMillis) so 1-second ticks only format countdowns
    private var cachedSettings: AppSettings? = null
    private var cachedDayKey: Long = -1L
    private var cachedSchedule: DailyPrayerSchedule? = null
    private var cachedHijri: HijriDate = HijriDate(1447, 1, 1)
    private var cachedHijriFormatted: String = ""
    private var cachedGregFormatted: String = ""
    private var cachedHeaderDateFormatted: String = ""
    private var cachedTodayIso: String = ""

    private val dayIsoFlow: Flow<String> = combine(
        settingsDataStore.settingsFlow.map { it.cachedTimeZoneId }.distinctUntilChanged(),
        tickerFlow,
    ) { tzId, nowMs ->
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(tzId)
        }
        fmt.format(Date(nowMs))
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val todayPrayerLogFlow: Flow<PrayerLogEntity> = dayIsoFlow.flatMapLatest { iso ->
        toolsRepository.observePrayerLog(iso)
    }

    private data class UserDataBundle(
        val settings: AppSettings,
        val progress: ReadingProgressEntity?,
        val prayerLog: PrayerLogEntity,
        val allPrayerLogs: List<PrayerLogEntity>,
        val memorizedCount: Int,
    )

    private val userDataFlow = combine(
        settingsDataStore.settingsFlow,
        quranRepository.observeReadingProgress(),
        todayPrayerLogFlow,
        toolsRepository.observeAllPrayerLogs(),
        quranRepository.observeAllMemorizedAyahs().map { list -> list.count { it.status == 2 } },
    ) { settings, progress, prayerLog, allLogs, memorizedCount ->
        UserDataBundle(settings, progress, prayerLog, allLogs, memorizedCount)
    }

    private val transientFlow = combine(
        tickerFlow,
        rationaleDismissed,
        refreshingLoc,
    ) { nowMs, dismissed, refreshing ->
        Triple(nowMs, dismissed, refreshing)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        userDataFlow,
        transientFlow,
    ) { bundle, (nowMs, dismissed, refreshing) ->
        val settings = bundle.settings
        val progress = bundle.progress
        val prayerLog = bundle.prayerLog
        val tz = TimeZone.getTimeZone(settings.cachedTimeZoneId)
        val dayKey = (nowMs + tz.getOffset(nowMs)) / 86_400_000L
        val prevSchedule = cachedSchedule
        val needsRecompute = cachedSettings != settings ||
            cachedDayKey != dayKey ||
            prevSchedule == null ||
            nowMs >= prevSchedule.nextPrayerMillis

        val schedule = if (needsRecompute) {
            val freshSchedule = prayerRepository.getScheduleForSettings(settings, nowMs)
            val hijri = HijriCalendarEngine.todayHijri(
                timeZoneId = settings.cachedTimeZoneId,
                adjustmentDays = settings.hijriAdjustmentDays,
            )
            val isBn = settings.language == AppLanguage.BANGLA
            val useBnDigits = settings.useBanglaDigits
            val hijriMonth = if (isBn) {
                HijriCalendarEngine.hijriMonthsBangla[hijri.month - 1]
            } else {
                HijriCalendarEngine.hijriMonthsEnglish[hijri.month - 1]
            }
            val hijriStr = "${DigitFormatter.formatNumber(hijri.day, useBnDigits)} $hijriMonth, ${
                DigitFormatter.formatNumber(hijri.year, useBnDigits)
            }"
            val locale = if (isBn) Locale.forLanguageTag("bn-BD") else Locale.ENGLISH
            val gregSdf = SimpleDateFormat("EEEE, dd MMM yyyy", locale).apply {
                timeZone = tz
            }
            val headerSdf = SimpleDateFormat("d MMM, yyyy", locale).apply {
                timeZone = tz
            }
            val isoSdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                timeZone = tz
            }
            val gregStr = DigitFormatter.formatString(gregSdf.format(Date(nowMs)), useBnDigits)
            val headerDateStr = DigitFormatter.formatString(headerSdf.format(Date(nowMs)), useBnDigits)

            cachedSettings = settings
            cachedDayKey = dayKey
            cachedSchedule = freshSchedule
            cachedHijri = hijri
            cachedHijriFormatted = hijriStr
            cachedGregFormatted = gregStr
            cachedHeaderDateFormatted = headerDateStr
            cachedTodayIso = isoSdf.format(Date(nowMs))
            freshSchedule
        } else {
            prevSchedule
        }

        val remainingMs = (schedule.nextPrayerMillis - nowMs).coerceAtLeast(0L)
        val countdown = DigitFormatter.formatCountdown(remainingMs, settings.useBanglaDigits)

        val intervalStartMs = when (schedule.currentPrayer) {
            PrayerName.FAJR,
            PrayerName.SUNRISE,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA,
            -> schedule.prayers.firstOrNull { it.prayer == schedule.currentPrayer }?.epochMillis ?: nowMs
            null -> schedule.nextPrayerMillis - 8L * 3_600_000L
        }
        val totalInterval = (schedule.nextPrayerMillis - intervalStartMs).coerceAtLeast(1L)
        val elapsed = (nowMs - intervalStartMs).coerceIn(0L, totalInterval)
        val progressFraction = (elapsed.toFloat() / totalInterval.toFloat()).coerceIn(0f, 1f)

        val streakDays = toolsRepository.computePrayerStreak(bundle.allPrayerLogs, cachedTodayIso)

        HomeUiState(
            settings = settings,
            schedule = schedule,
            nowMillis = nowMs,
            hijriDate = cachedHijri,
            hijriFormatted = cachedHijriFormatted,
            gregorianFormatted = cachedGregFormatted,
            headerDateFormatted = cachedHeaderDateFormatted,
            countdownText = countdown,
            currentPrayerProgress = progressFraction,
            isRamadan = cachedHijri.month == 9,
            readingProgress = progress,
            todayIso = cachedTodayIso,
            todayPrayerLog = prayerLog,
            prayerStreakDays = streakDays,
            memorizedAyahCount = bundle.memorizedCount,
            hasLocationPermission = locationProvider.hasLocationPermission(),
            locationRationaleDismissed = dismissed,
            isRefreshingLocation = refreshing,
            cities = cities,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HomeUiState(cities = cities),
    )

    fun togglePrayerTracked(prayer: PrayerName) {
        val st = uiState.value
        val iso = st.todayIso.ifEmpty {
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                timeZone = TimeZone.getTimeZone(st.settings.cachedTimeZoneId)
            }.format(Date(st.nowMillis))
        }
        val currentLog = if (st.todayPrayerLog.dateIso == iso) {
            st.todayPrayerLog
        } else {
            PrayerLogEntity(dateIso = iso)
        }
        viewModelScope.launch {
            toolsRepository.togglePrayerTracked(iso, prayer, currentLog)
        }
    }

    fun onLocationPermissionGranted() {
        viewModelScope.launch {
            refreshingLoc.value = true
            prayerRepository.refreshAutoLocation()
            alarmScheduler.rescheduleAllPrayerAlarms()
            refreshingLoc.value = false
        }
    }

    fun dismissLocationRationale() {
        rationaleDismissed.value = true
    }

    fun selectManualCity(city: City) {
        viewModelScope.launch {
            prayerRepository.selectManualCity(city)
            alarmScheduler.rescheduleAllPrayerAlarms()
        }
    }
}
