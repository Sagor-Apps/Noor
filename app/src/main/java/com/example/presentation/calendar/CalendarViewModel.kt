package com.example.presentation.calendar

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.CalendarDayCell
import com.example.domain.model.IslamicEvent
import com.example.service.AdhanAlarmScheduler
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine
import com.example.widget.NoorCalendarPrayerWidget
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

enum class CalendarViewMode {
    HIJRI,
    GREGORIAN,
}

data class CalendarUiState(
    val settings: AppSettings = AppSettings(),
    val mode: CalendarViewMode = CalendarViewMode.HIJRI,
    val displayMonthTitle: String = "",
    val secondaryRangeTitle: String = "",
    val dayCells: List<CalendarDayCell> = emptyList(),
    val selectedCell: CalendarDayCell? = null,
    val upcomingEvents: List<IslamicEvent> = emptyList(),
    val reminderMessage: String? = null,
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val alarmScheduler: AdhanAlarmScheduler,
) : ViewModel() {

    private val viewMode = MutableStateFlow(CalendarViewMode.HIJRI)
    private val monthOffset = MutableStateFlow(0)
    private val selectedCellState = MutableStateFlow<CalendarDayCell?>(null)
    private val reminderEventFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        settingsDataStore.settingsFlow,
        viewMode,
        monthOffset,
        selectedCellState,
        reminderEventFlow,
    ) { settings, mode, offset, selectedCell, reminderMsg ->
        val tzId = settings.cachedTimeZoneId
        val hijriOffset = settings.hijriAdjustmentDays
        val isBn = settings.language == AppLanguage.BANGLA
        val useBnDigits = settings.useBanglaDigits

        val todayCal = Calendar.getInstance(TimeZone.getTimeZone(tzId))
        val todayHijri = HijriCalendarEngine.todayHijri(tzId, hijriOffset)

        val cells: List<CalendarDayCell>
        val title: String
        val secondaryTitle: String

        if (mode == CalendarViewMode.HIJRI) {
            val totalMonths = (todayHijri.year * 12 + (todayHijri.month - 1)) + offset
            val targetYear = totalMonths.floorDiv(12)
            val targetMonth = totalMonths.mod(12) + 1
            cells = HijriCalendarEngine.buildHijriMonthGrid(targetYear, targetMonth, tzId, hijriOffset)
            val mName = if (isBn) {
                HijriCalendarEngine.hijriMonthsBangla[targetMonth - 1]
            } else {
                HijriCalendarEngine.hijriMonthsEnglish[targetMonth - 1]
            }
            title = "$mName ${DigitFormatter.formatNumber(targetYear, useBnDigits)}"
            val monthCells = cells.filter { it.isCurrentMonth }
            val first = monthCells.firstOrNull()
            val last = monthCells.lastOrNull()
            secondaryTitle = if (first != null && last != null) {
                val gMonths = if (isBn) HijriCalendarEngine.gregorianMonthsBangla else HijriCalendarEngine.gregorianMonthsEnglish
                val m1 = gMonths[first.gregorianMonth - 1]
                val m2 = gMonths[last.gregorianMonth - 1]
                if (m1 == m2) {
                    "$m1 ${DigitFormatter.formatNumber(first.gregorianYear, useBnDigits)}"
                } else {
                    "$m1 – $m2 ${DigitFormatter.formatNumber(last.gregorianYear, useBnDigits)}"
                }
            } else ""
        } else {
            val gCal = (todayCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, offset)
            }
            val gYear = gCal.get(Calendar.YEAR)
            val gMonth = gCal.get(Calendar.MONTH) + 1
            cells = HijriCalendarEngine.buildGregorianMonthGrid(gYear, gMonth, tzId, hijriOffset)
            val gName = if (isBn) {
                HijriCalendarEngine.gregorianMonthsBangla[gMonth - 1]
            } else {
                HijriCalendarEngine.gregorianMonthsEnglish[gMonth - 1]
            }
            title = "$gName ${DigitFormatter.formatNumber(gYear, useBnDigits)}"
            val monthCells = cells.filter { it.isCurrentMonth }
            val first = monthCells.firstOrNull()
            val last = monthCells.lastOrNull()
            secondaryTitle = if (first != null && last != null) {
                val hMonths = if (isBn) HijriCalendarEngine.hijriMonthsBangla else HijriCalendarEngine.hijriMonthsEnglish
                val h1 = hMonths[first.hijriDate.month - 1]
                val h2 = hMonths[last.hijriDate.month - 1]
                if (h1 == h2) {
                    "$h1 ${DigitFormatter.formatNumber(first.hijriDate.year, useBnDigits)}"
                } else {
                    "$h1 – $h2 ${DigitFormatter.formatNumber(last.hijriDate.year, useBnDigits)}"
                }
            } else ""
        }

        val effectiveSelected = selectedCell ?: cells.firstOrNull { it.isToday }
        val upcoming = HijriCalendarEngine.upcomingEvents(
            fromMillis = System.currentTimeMillis(),
            timeZoneId = tzId,
            adjustmentDays = hijriOffset,
            limit = 15,
        )

        CalendarUiState(
            settings = settings,
            mode = mode,
            displayMonthTitle = title,
            secondaryRangeTitle = secondaryTitle,
            dayCells = cells,
            selectedCell = effectiveSelected,
            upcomingEvents = upcoming,
            reminderMessage = reminderMsg,
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CalendarUiState(),
    )

    fun setMode(mode: CalendarViewMode) {
        viewMode.value = mode
        monthOffset.value = 0
        selectedCellState.value = null
    }

    fun prevMonth() {
        monthOffset.value -= 1
        selectedCellState.value = null
    }

    fun nextMonth() {
        monthOffset.value += 1
        selectedCellState.value = null
    }

    fun jumpToToday() {
        monthOffset.value = 0
        selectedCellState.value = null
    }

    fun selectDay(cell: CalendarDayCell) {
        selectedCellState.value = cell
    }

    fun adjustHijriOffset(delta: Int) {
        val current = uiState.value.settings.hijriAdjustmentDays
        val updated = (current + delta).coerceIn(-2, 2)
        viewModelScope.launch {
            settingsDataStore.setHijriAdjustment(updated)
            runCatching { NoorCalendarPrayerWidget().updateAll(context) }
        }
    }

    fun scheduleEventReminder(event: IslamicEvent) {
        val isBn = uiState.value.settings.language == AppLanguage.BANGLA
        val title = if (isBn) event.titleBangla else event.titleEnglish
        val triggerAt = if (event.daysRemaining == 0) {
            System.currentTimeMillis() + 5_000L
        } else {
            // 8:00 AM on event day
            event.nextOccurrenceMillis + 8 * 3600_000L
        }
        alarmScheduler.scheduleEventReminder(event.id, title, triggerAt)
        reminderEventFlow.value = title
    }

    fun clearReminderMessage() {
        reminderEventFlow.value = null
    }
}
