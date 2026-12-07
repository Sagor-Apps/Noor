package com.example.presentation.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.DuaEntity
import com.example.data.local.db.user.PrayerLogEntity
import com.example.data.local.db.user.TasbihHistoryEntity
import com.example.data.repository.ToolsRepository
import com.example.domain.calculator.FitrahCalculator
import com.example.domain.calculator.MirathCalculator
import com.example.domain.calculator.PrayerTimeCalculator
import com.example.domain.calculator.ZakatCalculator
import com.example.domain.model.AppSettings
import com.example.domain.model.DeceasedGender
import com.example.domain.model.FitrahInput
import com.example.domain.model.FitrahResult
import com.example.domain.model.FitrahStaple
import com.example.domain.model.MirathInput
import com.example.domain.model.MirathResult
import com.example.domain.model.NisabStandard
import com.example.domain.model.PrayerName
import com.example.domain.model.ZakatInput
import com.example.domain.model.ZakatResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

// ---------------- QIBLA ----------------

data class QiblaUiState(
    val settings: AppSettings = AppSettings(),
    val azimuthDegrees: Float = 0f,
    val qiblaBearingDegrees: Double = 277.6,
    val distanceKm: Double = 5175.0,
    val hasSensor: Boolean = true,
    val lowAccuracy: Boolean = false,
)

@HiltViewModel
class QiblaViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private data class SensorReading(
        val azimuth: Float,
        val hasSensor: Boolean,
        val lowAccuracy: Boolean,
    )

    private val compassFlow: Flow<SensorReading> = callbackFlow {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sm == null || (rotationSensor == null && (accel == null || mag == null))) {
            trySend(SensorReading(0f, hasSensor = false, lowAccuracy = true))
            awaitClose { }
            return@callbackFlow
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val rMat = FloatArray(9)
        val iMat = FloatArray(9)
        val orientation = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        var smoothedAzimuth = 0f
        var lastEmittedAzimuth = Float.NaN
        var lastLowAcc = false
        var lowAcc = false

        fun updateSmoothedAndEmit(newAzimuth: Float) {
            val diff = ((newAzimuth - smoothedAzimuth + 540f) % 360f) - 180f
            smoothedAzimuth = (smoothedAzimuth + 0.18f * diff + 360f) % 360f
            val emittedDiff = if (lastEmittedAzimuth.isNaN()) 999f else {
                abs(((smoothedAzimuth - lastEmittedAzimuth + 540f) % 360f) - 180f)
            }
            if (emittedDiff >= 0.25f || lowAcc != lastLowAcc) {
                lastEmittedAzimuth = smoothedAzimuth
                lastLowAcc = lowAcc
                trySend(SensorReading(smoothedAzimuth, hasSensor = true, lowAccuracy = lowAcc))
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateSmoothedAndEmit(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotationSensor == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rMat, iMat, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rMat, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateSmoothedAndEmit(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                lowAcc = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
                if (lowAcc != lastLowAcc && !lastEmittedAzimuth.isNaN()) {
                    lastLowAcc = lowAcc
                    trySend(SensorReading(lastEmittedAzimuth, hasSensor = true, lowAccuracy = lowAcc))
                }
            }
        }

        if (rotationSensor != null) {
            sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose { sm.unregisterListener(listener) }
    }

    private data class QiblaGeoInfo(
        val settings: AppSettings,
        val bearingDegrees: Double,
        val distanceKm: Double,
    )

    private val geoInfoFlow: Flow<QiblaGeoInfo> = settingsDataStore.settingsFlow
        .distinctUntilChanged { old, new ->
            old.cachedLatitude == new.cachedLatitude &&
                old.cachedLongitude == new.cachedLongitude &&
                old.cachedTimeZoneId == new.cachedTimeZoneId &&
                old.language == new.language &&
                old.useBanglaDigits == new.useBanglaDigits
        }
        .map { settings ->
            val schedule = PrayerTimeCalculator.calculateSchedule(
                latitude = settings.cachedLatitude,
                longitude = settings.cachedLongitude,
                timeZoneId = settings.cachedTimeZoneId,
                dateMillis = System.currentTimeMillis(),
                method = settings.calculationMethod,
                asrMethod = settings.asrMethod,
                adjustments = settings.adjustments,
            )
            QiblaGeoInfo(
                settings = settings,
                bearingDegrees = schedule.qiblaDegrees,
                distanceKm = schedule.distanceToKaabaKm,
            )
        }

    val uiState: StateFlow<QiblaUiState> = combine(
        geoInfoFlow,
        compassFlow,
    ) { geo, reading ->
        QiblaUiState(
            settings = geo.settings,
            azimuthDegrees = reading.azimuth,
            qiblaBearingDegrees = geo.bearingDegrees,
            distanceKm = geo.distanceKm,
            hasSensor = reading.hasSensor,
            lowAccuracy = reading.lowAccuracy,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = QiblaUiState(),
    )
}

// ---------------- TASBIH ----------------

data class TasbihUiState(
    val settings: AppSettings = AppSettings(),
    val selectedPresetIndex: Int = 0,
    val count: Int = 0,
    val target: Int = 33,
    val history: List<TasbihHistoryEntity> = emptyList(),
)

@HiltViewModel
class TasbihViewModel @Inject constructor(
    settingsDataStore: SettingsDataStore,
    private val toolsRepository: ToolsRepository,
) : ViewModel() {

    private val presetIndex = MutableStateFlow(0)
    private val countFlow = MutableStateFlow(0)
    private val targetFlow = MutableStateFlow(33)

    val uiState: StateFlow<TasbihUiState> = combine(
        settingsDataStore.settingsFlow,
        presetIndex,
        countFlow,
        targetFlow,
        toolsRepository.observeTasbihHistory(),
    ) { settings, preset, count, target, history ->
        TasbihUiState(settings, preset, count, target, history)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = TasbihUiState(),
    )

    fun increment(): Boolean {
        val next = countFlow.value + 1
        countFlow.value = next
        return next == targetFlow.value
    }

    fun selectPreset(index: Int, defaultTarget: Int) {
        presetIndex.value = index
        targetFlow.value = defaultTarget
        countFlow.value = 0
    }

    fun setTarget(target: Int) {
        targetFlow.value = target.coerceIn(1, 10000)
    }

    fun saveAndReset(label: String) {
        val currentCount = countFlow.value
        val currentTarget = targetFlow.value
        countFlow.value = 0
        if (currentCount > 0) {
            viewModelScope.launch {
                toolsRepository.saveTasbihSession(label, currentCount, currentTarget)
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch { toolsRepository.clearTasbihHistory() }
    }
}

// ---------------- ZAKAT, MIRATH & FITRAH ----------------

data class CalculatorsUiState(
    val settings: AppSettings = AppSettings(),
    val zakatInput: ZakatInput = ZakatInput(),
    val zakatResult: ZakatResult = ZakatCalculator.calculate(ZakatInput()),
    val mirathInput: MirathInput = MirathInput(totalEstate = 100000.0, hasSpouse = true, sons = 1, daughters = 1),
    val mirathResult: MirathResult = MirathCalculator.calculate(
        MirathInput(totalEstate = 100000.0, hasSpouse = true, sons = 1, daughters = 1)
    ),
    val fitrahInput: FitrahInput = FitrahInput(),
    val fitrahResult: FitrahResult = FitrahCalculator.calculate(FitrahInput()),
)

@HiltViewModel
class CalculatorsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorsUiState())
    val uiState: StateFlow<CalculatorsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settingsFlow.collect { settings ->
                _state.update { st ->
                    val updatedZakat = st.zakatInput.copy(
                        goldPricePerGram = settings.zakatGoldPricePerGram,
                        silverPricePerGram = settings.zakatSilverPricePerGram,
                    )
                    st.copy(
                        settings = settings,
                        zakatInput = updatedZakat,
                        zakatResult = ZakatCalculator.calculate(updatedZakat),
                    )
                }
            }
        }
    }

    fun updateZakat(transform: (ZakatInput) -> ZakatInput) {
        _state.update { st ->
            val next = transform(st.zakatInput)
            st.copy(zakatInput = next, zakatResult = ZakatCalculator.calculate(next))
        }
    }

    fun persistMetalPrices(goldPerGram: Double, silverPerGram: Double) {
        viewModelScope.launch {
            settingsDataStore.setMetalPrices(goldPerGram, silverPerGram)
        }
    }

    fun updateMirath(transform: (MirathInput) -> MirathInput) {
        _state.update { st ->
            val next = transform(st.mirathInput)
            st.copy(mirathInput = next, mirathResult = MirathCalculator.calculate(next))
        }
    }

    fun updateFitrah(transform: (FitrahInput) -> FitrahInput) {
        _state.update { st ->
            val next = transform(st.fitrahInput)
            st.copy(fitrahInput = next, fitrahResult = FitrahCalculator.calculate(next))
        }
    }
}

// ---------------- DUAS ----------------

data class DuasUiState(
    val settings: AppSettings = AppSettings(),
    val selectedCategory: String = "all",
    val duas: List<DuaEntity> = emptyList(),
)

@HiltViewModel
class DuasViewModel @Inject constructor(
    settingsDataStore: SettingsDataStore,
    toolsRepository: ToolsRepository,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow("all")

    val uiState: StateFlow<DuasUiState> = combine(
        settingsDataStore.settingsFlow,
        selectedCategory,
        toolsRepository.observeAllDuas(),
    ) { settings, cat, allDuas ->
        val filtered = if (cat == "all") allDuas else allDuas.filter { it.category == cat }
        DuasUiState(settings = settings, selectedCategory = cat, duas = filtered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DuasUiState(),
    )

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }
}

// ---------------- PRAYER TRACKER ----------------

data class WeeklyDaySummary(
    val dateIso: String,
    val dayLabel: String,
    val log: PrayerLogEntity,
) {
    val completedCount: Int
        get() = listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha).count { it }
}

data class TrackerCalendarCell(
    val dateIso: String,
    val dayOfWeekShort: String,
    val dayNumber: Int,
    val completedCount: Int,
    val isSelected: Boolean,
    val isToday: Boolean,
    val isFuture: Boolean,
    val isCurrentMonth: Boolean,
)

data class PrayerBreakdownStat(
    val prayer: PrayerName,
    val doneCount: Int,
    val totalDays: Int,
) {
    val ratio: Float
        get() = if (totalDays <= 0) 0f else (doneCount.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
}

data class PrayerTrackerUiState(
    val settings: AppSettings = AppSettings(),
    val todayIso: String = "",
    val selectedDateIso: String = "",
    val selectedDateFormatted: String = "",
    val selectedLog: PrayerLogEntity = PrayerLogEntity(""),
    val weekStrip: List<TrackerCalendarCell> = emptyList(),
    val monthGrid: List<TrackerCalendarCell> = emptyList(),
    val isCalendarExpanded: Boolean = false,
    val showHistorySheet: Boolean = false,
    val weekly: List<WeeklyDaySummary> = emptyList(),
    val overallPercent: Int = 0,
    val streakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val perfectDaysCount: Int = 0,
    val trackedDaysCount: Int = 0,
    val totalDoneCount: Int = 0,
    val totalMissedCount: Int = 0,
    val prayerBreakdown: List<PrayerBreakdownStat> = emptyList(),
)

private fun PrayerLogEntity.countCompleted(): Int =
    listOf(fajr, dhuhr, asr, maghrib, isha).count { it }

@HiltViewModel
class PrayerTrackerViewModel @Inject constructor(
    settingsDataStore: SettingsDataStore,
    private val toolsRepository: ToolsRepository,
) : ViewModel() {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val todayIso: String = isoFormat.format(Date())

    private val selectedDateIsoFlow = MutableStateFlow(todayIso)
    private val anchorDateIsoFlow = MutableStateFlow(todayIso)
    private val isExpandedFlow = MutableStateFlow(false)
    private val showHistoryFlow = MutableStateFlow(false)

    private val last7Days: List<String> = (6 downTo 0).map { daysAgo ->
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
        isoFormat.format(cal.time)
    }

    val uiState: StateFlow<PrayerTrackerUiState> = combine(
        settingsDataStore.settingsFlow,
        selectedDateIsoFlow,
        anchorDateIsoFlow,
        isExpandedFlow,
        showHistoryFlow,
        toolsRepository.observeAllPrayerLogs(),
    ) { values ->
        val settings = values[0] as AppSettings
        val selectedIso = values[1] as String
        val anchorIso = values[2] as String
        val isExpanded = values[3] as Boolean
        val showHistory = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val allLogs = values[5] as List<PrayerLogEntity>

        val locale = if (settings.language == com.example.domain.model.AppLanguage.BANGLA) {
            Locale.forLanguageTag("bn-BD")
        } else {
            Locale.ENGLISH
        }
        val dayFmt = SimpleDateFormat("EEE", locale)
        val displayDateFmt = SimpleDateFormat("dd MMM yyyy", locale)
        val logsByDate = allLogs.associateBy { it.dateIso }

        val activeLogs = allLogs.filter { it.dateIso <= todayIso && it.countCompleted() > 0 }
        val pastActiveLogs = activeLogs.filter { it.dateIso < todayIso }
        val todayDone = (logsByDate[todayIso]?.countCompleted() ?: 0)
        val totalDone = activeLogs.sumOf { it.countCompleted() }
        val totalMissed = pastActiveLogs.sumOf { 5 - it.countCompleted() }
        val trackedDays = activeLogs.size
        val perfectDays = activeLogs.count { it.countCompleted() == 5 }

        val denom = (pastActiveLogs.size * 5) + if (todayDone > 0 || activeLogs.isEmpty()) 5 else 0
        val overallPct = if (denom > 0) ((totalDone * 100f) / denom).toInt().coerceIn(0, 100) else 0

        val streak = toolsRepository.computePrayerStreak(allLogs, todayIso)
        val longestStreak = maxOf(streak, toolsRepository.computeLongestPrayerStreak(allLogs))

        val weekly = last7Days.map { iso ->
            val date = runCatching { isoFormat.parse(iso) }.getOrNull() ?: Date()
            WeeklyDaySummary(
                dateIso = iso,
                dayLabel = dayFmt.format(date),
                log = logsByDate[iso] ?: PrayerLogEntity(dateIso = iso),
            )
        }

        // Build 7-day horizontal strip starting from anchor date (or containing anchor)
        val anchorDate = runCatching { isoFormat.parse(anchorIso) }.getOrNull() ?: Date()
        val stripStartCal = Calendar.getInstance().apply {
            time = anchorDate
        }
        val weekStrip = (0 until 7).map { offset ->
            val cal = (stripStartCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val iso = isoFormat.format(cal.time)
            TrackerCalendarCell(
                dateIso = iso,
                dayOfWeekShort = dayFmt.format(cal.time),
                dayNumber = cal.get(Calendar.DAY_OF_MONTH),
                completedCount = logsByDate[iso]?.countCompleted() ?: 0,
                isSelected = iso == selectedIso,
                isToday = iso == todayIso,
                isFuture = iso > todayIso,
                isCurrentMonth = true,
            )
        }

        // Build full month grid for expanded calendar view
        val monthCal = Calendar.getInstance().apply {
            time = anchorDate
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val targetMonth = monthCal.get(Calendar.MONTH)
        val leadingEmpty = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        monthCal.add(Calendar.DAY_OF_YEAR, -leadingEmpty)
        val monthGrid = (0 until 42).map {
            val iso = isoFormat.format(monthCal.time)
            val cell = TrackerCalendarCell(
                dateIso = iso,
                dayOfWeekShort = dayFmt.format(monthCal.time),
                dayNumber = monthCal.get(Calendar.DAY_OF_MONTH),
                completedCount = logsByDate[iso]?.countCompleted() ?: 0,
                isSelected = iso == selectedIso,
                isToday = iso == todayIso,
                isFuture = iso > todayIso,
                isCurrentMonth = monthCal.get(Calendar.MONTH) == targetMonth,
            )
            monthCal.add(Calendar.DAY_OF_YEAR, 1)
            cell
        }

        val selectedDateObj = runCatching { isoFormat.parse(selectedIso) }.getOrNull() ?: Date()
        val breakdownDays = trackedDays.coerceAtLeast(1)
        val breakdown = listOf(
            PrayerBreakdownStat(PrayerName.FAJR, activeLogs.count { it.fajr }, breakdownDays),
            PrayerBreakdownStat(PrayerName.DHUHR, activeLogs.count { it.dhuhr }, breakdownDays),
            PrayerBreakdownStat(PrayerName.ASR, activeLogs.count { it.asr }, breakdownDays),
            PrayerBreakdownStat(PrayerName.MAGHRIB, activeLogs.count { it.maghrib }, breakdownDays),
            PrayerBreakdownStat(PrayerName.ISHA, activeLogs.count { it.isha }, breakdownDays),
        )

        PrayerTrackerUiState(
            settings = settings,
            todayIso = todayIso,
            selectedDateIso = selectedIso,
            selectedDateFormatted = displayDateFmt.format(selectedDateObj),
            selectedLog = logsByDate[selectedIso] ?: PrayerLogEntity(dateIso = selectedIso),
            weekStrip = weekStrip,
            monthGrid = monthGrid,
            isCalendarExpanded = isExpanded,
            showHistorySheet = showHistory,
            weekly = weekly,
            overallPercent = overallPct,
            streakDays = streak,
            longestStreakDays = longestStreak,
            perfectDaysCount = perfectDays,
            trackedDaysCount = trackedDays,
            totalDoneCount = totalDone,
            totalMissedCount = totalMissed,
            prayerBreakdown = breakdown,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PrayerTrackerUiState(
            todayIso = todayIso,
            selectedDateIso = todayIso,
            selectedLog = PrayerLogEntity(todayIso),
        ),
    )

    fun selectDate(dateIso: String) {
        if (dateIso > todayIso) return
        selectedDateIsoFlow.value = dateIso
        anchorDateIsoFlow.value = dateIso
    }

    fun toggleCalendarExpanded() {
        isExpandedFlow.value = !isExpandedFlow.value
    }

    fun prevCalendarPeriod() {
        val anchor = runCatching { isoFormat.parse(anchorDateIsoFlow.value) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = anchor
            if (isExpandedFlow.value) {
                add(Calendar.MONTH, -1)
            } else {
                add(Calendar.DAY_OF_YEAR, -7)
            }
        }
        anchorDateIsoFlow.value = isoFormat.format(cal.time)
    }

    fun nextCalendarPeriod() {
        val anchor = runCatching { isoFormat.parse(anchorDateIsoFlow.value) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = anchor
            if (isExpandedFlow.value) {
                add(Calendar.MONTH, 1)
            } else {
                add(Calendar.DAY_OF_YEAR, 7)
            }
        }
        val nextIso = isoFormat.format(cal.time)
        anchorDateIsoFlow.value = if (nextIso > todayIso && !isExpandedFlow.value) todayIso else nextIso
    }

    fun setHistorySheetVisible(visible: Boolean) {
        showHistoryFlow.value = visible
    }

    fun togglePrayer(prayer: PrayerName) {
        val current = uiState.value.selectedLog
        val iso = uiState.value.selectedDateIso.ifBlank { todayIso }
        if (iso > todayIso) return
        viewModelScope.launch {
            toolsRepository.togglePrayerTracked(iso, prayer, current)
        }
    }

    fun markAllForSelectedDate() {
        val iso = uiState.value.selectedDateIso.ifBlank { todayIso }
        if (iso > todayIso) return
        viewModelScope.launch {
            toolsRepository.markAllPrayersForDate(iso)
        }
    }
}

