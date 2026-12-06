package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DigitFormatter {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun formatNumber(value: Int, useBangla: Boolean): String =
        formatString(value.toString(), useBangla)

    fun formatNumber(value: Long, useBangla: Boolean): String =
        formatString(value.toString(), useBangla)

    fun formatDecimal(value: Double, decimals: Int = 2, useBangla: Boolean): String {
        val pattern = if (decimals <= 0) "#,##0" else "#,##0.${"0".repeat(decimals)}"
        val formatted = DecimalFormat(pattern).format(value)
        return formatString(formatted, useBangla)
    }

    fun formatString(input: String, useBangla: Boolean): String {
        if (!useBangla) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toArabicDigits(value: Int): String {
        val raw = value.toString()
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(arabicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTime(
        epochMillis: Long,
        timeZoneId: String,
        useBangla: Boolean,
        isBanglaLanguage: Boolean,
    ): String {
        val locale = if (isBanglaLanguage) Locale("bn", "BD") else Locale.ENGLISH
        val sdf = SimpleDateFormat("hh:mm a", locale)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        val raw = sdf.format(Date(epochMillis))
        val localizedPeriod = if (isBanglaLanguage) {
            raw.replace("AM", "পূর্বাহ্ণ", ignoreCase = true)
                .replace("PM", "অপরাহ্ণ", ignoreCase = true)
        } else {
            raw
        }
        return formatString(localizedPeriod, useBangla)
    }

    fun formatShortTime(
        epochMillis: Long,
        timeZoneId: String,
        useBangla: Boolean,
    ): String {
        val sdf = SimpleDateFormat("hh:mm", Locale.ENGLISH)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return formatString(sdf.format(Date(epochMillis)), useBangla)
    }

    fun formatTimeParts(
        epochMillis: Long,
        timeZoneId: String,
        useBangla: Boolean,
        isBanglaLanguage: Boolean,
    ): Pair<String, String> {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val timeFmt = SimpleDateFormat("h:mm", Locale.ENGLISH).apply { timeZone = tz }
        val periodFmt = SimpleDateFormat("a", Locale.ENGLISH).apply { timeZone = tz }
        val timeText = formatString(timeFmt.format(Date(epochMillis)), useBangla)
        val rawPeriod = periodFmt.format(Date(epochMillis))
        val periodText = if (isBanglaLanguage) {
            if (rawPeriod.equals("AM", ignoreCase = true)) "পূর্বাহ্ণ" else "অপরাহ্ণ"
        } else {
            rawPeriod.uppercase(Locale.ENGLISH)
        }
        return timeText to periodText
    }

    fun formatCompactStripTime(
        epochMillis: Long,
        timeZoneId: String,
        useBangla: Boolean,
        isBanglaLanguage: Boolean,
    ): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val timeFmt = SimpleDateFormat("h:mm", Locale.ENGLISH).apply { timeZone = tz }
        val periodFmt = SimpleDateFormat("a", Locale.ENGLISH).apply { timeZone = tz }
        val timeText = formatString(timeFmt.format(Date(epochMillis)), useBangla)
        val rawPeriod = periodFmt.format(Date(epochMillis))
        val suffix = if (isBanglaLanguage) {
            if (rawPeriod.equals("AM", ignoreCase = true)) "পূঃ" else "অপ"
        } else {
            rawPeriod.uppercase(Locale.ENGLISH)
        }
        return "$timeText $suffix"
    }

    fun formatCountdown(millisRemaining: Long, useBangla: Boolean): String {
        val totalSeconds = (millisRemaining.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val raw = String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
        return formatString(raw, useBangla)
    }
}
