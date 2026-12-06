package com.example.domain.model

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..30
)

data class CalendarDayCell(
    val gregorianYear: Int,
    val gregorianMonth: Int, // 1..12
    val gregorianDay: Int,   // 1..31
    val hijriDate: HijriDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val events: List<IslamicEvent>,
)

enum class IslamicEventType {
    MAJOR_EID,
    RAMADAN_SPECIAL,
    HISTORIC_NIGHT,
    SUNNAH_FASTING,
    ISLAMIC_MILESTONE,
}

data class IslamicEvent(
    val id: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleBangla: String,
    val titleEnglish: String,
    val descriptionBangla: String,
    val descriptionEnglish: String,
    val type: IslamicEventType,
    val nextOccurrenceMillis: Long = 0L,
    val daysRemaining: Int = 0,
)
