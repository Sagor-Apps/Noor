package com.example.domain.model

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val epochMillis: Long,
    val isCurrent: Boolean = false,
    val isNext: Boolean = false,
)

data class ForbiddenTimeWindow(
    val labelKey: String,
    val startMillis: Long,
    val endMillis: Long,
)

data class DailyPrayerSchedule(
    val dateMillis: Long,
    val timeZoneId: String,
    val prayers: List<PrayerTimeEntry>,
    val nextPrayer: PrayerName,
    val nextPrayerMillis: Long,
    val currentPrayer: PrayerName?,
    val ishraqStartMillis: Long,
    val chashtStartMillis: Long,
    val chashtEndMillis: Long,
    val zawalStartMillis: Long,
    val zawalEndMillis: Long,
    val tahajjudStartMillis: Long,
    val fajrForTomorrowMillis: Long,
    val sehriEndMillis: Long,
    val iftarMillis: Long,
    val forbiddenWindows: List<ForbiddenTimeWindow>,
    val qiblaDegrees: Double,
    val distanceToKaabaKm: Double,
)
