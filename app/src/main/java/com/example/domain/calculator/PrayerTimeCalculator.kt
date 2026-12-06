package com.example.domain.calculator

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.SunnahTimes
import com.batoulapps.adhan.data.DateComponents
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.ForbiddenTimeWindow
import com.example.domain.model.PrayerAdjustments
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerTimeEntry
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculateSchedule(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        dateMillis: Long,
        method: CalculationMethodOption,
        asrMethod: AsrMethodOption,
        adjustments: PrayerAdjustments,
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = dateMillis }
        val dateComponents = DateComponents(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )

        val coords = Coordinates(latitude, longitude)
        val params = toAdhanMethod(method).parameters.apply {
            madhab = when (asrMethod) {
                AsrMethodOption.HANAFI -> Madhab.HANAFI
                AsrMethodOption.SHAFI -> Madhab.SHAFI
            }
            this.adjustments.fajr = adjustments.fajr
            this.adjustments.sunrise = adjustments.sunrise
            this.adjustments.dhuhr = adjustments.dhuhr
            this.adjustments.asr = adjustments.asr
            this.adjustments.maghrib = adjustments.maghrib
            this.adjustments.isha = adjustments.isha
        }

        val pt = PrayerTimes(coords, dateComponents, params)
        val sunnah = SunnahTimes(pt)

        // Tomorrow's Fajr for after-Isha countdown and Tahajjud window
        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowComponents = DateComponents(
            tomorrowCal.get(Calendar.YEAR),
            tomorrowCal.get(Calendar.MONTH) + 1,
            tomorrowCal.get(Calendar.DAY_OF_MONTH),
        )
        val tomorrowPt = PrayerTimes(coords, tomorrowComponents, params)

        val fajrMs = (pt.fajr.time / 1000L) * 1000L
        val sunriseMs = (pt.sunrise.time / 1000L) * 1000L
        val dhuhrMs = (pt.dhuhr.time / 1000L) * 1000L
        val asrMs = (pt.asr.time / 1000L) * 1000L
        val maghribMs = (pt.maghrib.time / 1000L) * 1000L
        val ishaMs = (pt.isha.time / 1000L) * 1000L
        val tomorrowFajrMs = (tomorrowPt.fajr.time / 1000L) * 1000L

        val currentAdhan = pt.currentPrayer(Date(dateMillis))
        val nextAdhan = pt.nextPrayer(Date(dateMillis))

        val currentPrayer = mapPrayer(currentAdhan)
        val (nextPrayer, nextPrayerMillis) = when (nextAdhan) {
            Prayer.NONE -> PrayerName.FAJR to tomorrowFajrMs
            else -> {
                val mapped = mapPrayer(nextAdhan) ?: PrayerName.FAJR
                val time = pt.timeForPrayer(nextAdhan)?.time?.let { (it / 1000L) * 1000L } ?: tomorrowFajrMs
                mapped to time
            }
        }

        val entries = listOf(
            PrayerTimeEntry(PrayerName.FAJR, fajrMs, currentPrayer == PrayerName.FAJR, nextPrayer == PrayerName.FAJR && nextPrayerMillis == fajrMs),
            PrayerTimeEntry(PrayerName.SUNRISE, sunriseMs, currentPrayer == PrayerName.SUNRISE, nextPrayer == PrayerName.SUNRISE),
            PrayerTimeEntry(PrayerName.DHUHR, dhuhrMs, currentPrayer == PrayerName.DHUHR, nextPrayer == PrayerName.DHUHR),
            PrayerTimeEntry(PrayerName.ASR, asrMs, currentPrayer == PrayerName.ASR, nextPrayer == PrayerName.ASR),
            PrayerTimeEntry(PrayerName.MAGHRIB, maghribMs, currentPrayer == PrayerName.MAGHRIB, nextPrayer == PrayerName.MAGHRIB),
            PrayerTimeEntry(PrayerName.ISHA, ishaMs, currentPrayer == PrayerName.ISHA, nextPrayer == PrayerName.ISHA),
        )

        val minuteMs = 60_000L
        val ishraqStart = sunriseMs + 15 * minuteMs
        val chashtStart = sunriseMs + 20 * minuteMs
        val zawalStart = dhuhrMs - 10 * minuteMs
        val chashtEnd = (zawalStart - 5 * minuteMs).coerceAtLeast(chashtStart)
        val sunsetForbiddenStart = maghribMs - 15 * minuteMs

        val forbidden = listOf(
            ForbiddenTimeWindow("makruh_sunrise", sunriseMs, ishraqStart),
            ForbiddenTimeWindow("makruh_zawal", zawalStart, dhuhrMs),
            ForbiddenTimeWindow("makruh_sunset", sunsetForbiddenStart, maghribMs),
        )

        return DailyPrayerSchedule(
            dateMillis = dateMillis,
            timeZoneId = timeZoneId,
            prayers = entries,
            nextPrayer = nextPrayer,
            nextPrayerMillis = nextPrayerMillis,
            currentPrayer = currentPrayer,
            ishraqStartMillis = ishraqStart,
            chashtStartMillis = chashtStart,
            chashtEndMillis = chashtEnd,
            zawalStartMillis = zawalStart,
            zawalEndMillis = dhuhrMs,
            tahajjudStartMillis = (sunnah.lastThirdOfTheNight.time / 1000L) * 1000L,
            fajrForTomorrowMillis = tomorrowFajrMs,
            sehriEndMillis = fajrMs,
            iftarMillis = maghribMs,
            forbiddenWindows = forbidden,
            qiblaDegrees = Qibla(coords).direction,
            distanceToKaabaKm = distanceToKaabaKm(latitude, longitude),
        )
    }

    fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    private fun toAdhanMethod(option: CalculationMethodOption): CalculationMethod = when (option) {
        CalculationMethodOption.KARACHI -> CalculationMethod.KARACHI
        CalculationMethodOption.MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        CalculationMethodOption.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
        CalculationMethodOption.EGYPTIAN -> CalculationMethod.EGYPTIAN
        CalculationMethodOption.ISNA -> CalculationMethod.NORTH_AMERICA
        CalculationMethodOption.SINGAPORE -> CalculationMethod.SINGAPORE
        CalculationMethodOption.KUWAIT -> CalculationMethod.KUWAIT
        CalculationMethodOption.QATAR -> CalculationMethod.QATAR
    }

    private fun mapPrayer(prayer: Prayer?): PrayerName? = when (prayer) {
        Prayer.FAJR -> PrayerName.FAJR
        Prayer.SUNRISE -> PrayerName.SUNRISE
        Prayer.DHUHR -> PrayerName.DHUHR
        Prayer.ASR -> PrayerName.ASR
        Prayer.MAGHRIB -> PrayerName.MAGHRIB
        Prayer.ISHA -> PrayerName.ISHA
        Prayer.NONE, null -> null
    }
}
