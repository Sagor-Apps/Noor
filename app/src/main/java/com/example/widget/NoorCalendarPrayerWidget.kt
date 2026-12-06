package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.local.datastore.SettingsDataStore
import com.example.domain.calculator.PrayerTimeCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerName
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class NoorCalendarPrayerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = runCatching {
            SettingsDataStore(context).settingsFlow.first()
        }.getOrNull()

        val lat = settings?.cachedLatitude ?: 23.8103
        val lng = settings?.cachedLongitude ?: 90.4125
        val tzId = settings?.cachedTimeZoneId ?: "Asia/Dhaka"
        val isBn = (settings?.language ?: AppLanguage.BANGLA) == AppLanguage.BANGLA
        val useBnDigits = settings?.useBanglaDigits ?: isBn
        val hijriOffset = settings?.hijriAdjustmentDays ?: 0
        val now = System.currentTimeMillis()

        val hijri = HijriCalendarEngine.todayHijri(tzId, hijriOffset)
        val hijriMonthName = if (isBn) {
            HijriCalendarEngine.hijriMonthsBangla[hijri.month - 1]
        } else {
            HijriCalendarEngine.hijriMonthsEnglish[hijri.month - 1]
        }
        val hijriText = "${DigitFormatter.formatNumber(hijri.day, useBnDigits)} $hijriMonthName, ${DigitFormatter.formatNumber(hijri.year, useBnDigits)}"

        val gregSdf = SimpleDateFormat("EEE, dd MMM yyyy", if (isBn) Locale("bn", "BD") else Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(tzId)
        }
        val gregText = DigitFormatter.formatString(gregSdf.format(Date(now)), useBnDigits)

        val schedule = if (settings != null) {
            PrayerTimeCalculator.calculateSchedule(
                latitude = lat,
                longitude = lng,
                timeZoneId = tzId,
                dateMillis = now,
                method = settings.calculationMethod,
                asrMethod = settings.asrMethod,
                adjustments = settings.adjustments,
            )
        } else {
            PrayerTimeCalculator.calculateSchedule(
                latitude = lat,
                longitude = lng,
                timeZoneId = tzId,
                dateMillis = now,
                method = com.example.domain.model.CalculationMethodOption.KARACHI,
                asrMethod = com.example.domain.model.AsrMethodOption.HANAFI,
                adjustments = com.example.domain.model.PrayerAdjustments(),
            )
        }

        val nextPrayerLabel = when (schedule.nextPrayer) {
            PrayerName.FAJR -> context.getString(R.string.prayer_fajr)
            PrayerName.SUNRISE -> context.getString(R.string.prayer_sunrise)
            PrayerName.DHUHR -> context.getString(R.string.prayer_dhuhr)
            PrayerName.ASR -> context.getString(R.string.prayer_asr)
            PrayerName.MAGHRIB -> context.getString(R.string.prayer_maghrib)
            PrayerName.ISHA -> context.getString(R.string.prayer_isha)
        }
        val nextPrayerTime = DigitFormatter.formatTime(
            schedule.nextPrayerMillis,
            tzId,
            useBnDigits,
            isBn,
        )
        val nextEvent = HijriCalendarEngine.upcomingEvents(now, tzId, hijriOffset, limit = 1).firstOrNull()
        val eventLine = nextEvent?.let {
            val title = if (isBn) it.titleBangla else it.titleEnglish
            val days = DigitFormatter.formatNumber(it.daysRemaining, useBnDigits)
            if (isBn) "$title ($days দিন পর)" else "$title (in $days d)"
        } ?: ""

        provideContent {
            WidgetContent(
                hijriText = hijriText,
                gregText = gregText,
                nextLabel = nextPrayerLabel,
                nextTime = nextPrayerTime,
                eventLine = eventLine,
                locationLabel = if (isBn) {
                    settings?.cachedLocationNameBn ?: "ঢাকা"
                } else {
                    settings?.cachedLocationNameEn ?: "Dhaka"
                },
            )
        }
    }

    @Composable
    private fun WidgetContent(
        hijriText: String,
        gregText: String,
        nextLabel: String,
        nextTime: String,
        eventLine: String,
        locationLabel: String,
    ) {
        val bgColor = ColorProvider(Color(0xFF072E28))
        val goldColor = ColorProvider(Color(0xFFE8C468))
        val textWhite = ColorProvider(Color(0xFFF3F8F6))
        val textMuted = ColorProvider(Color(0xFFB5CEC7))

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .cornerRadius(20.dp)
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = hijriText,
                        style = TextStyle(color = goldColor, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = gregText,
                        style = TextStyle(color = textMuted, fontSize = 12.sp),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = nextLabel,
                        style = TextStyle(color = textMuted, fontSize = 11.sp),
                    )
                    Text(
                        text = nextTime,
                        style = TextStyle(color = textWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = locationLabel,
                    style = TextStyle(color = textMuted, fontSize = 11.sp),
                    modifier = GlanceModifier.defaultWeight(),
                )
                if (eventLine.isNotBlank()) {
                    Text(
                        text = eventLine,
                        style = TextStyle(color = goldColor, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}

class NoorWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoorCalendarPrayerWidget()
}
