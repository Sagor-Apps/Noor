package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.datastore.SettingsDataStore
import com.example.domain.calculator.PrayerTimeCalculator
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhanAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        val am = alarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    suspend fun rescheduleAllPrayerAlarms() {
        NoorNotificationHelper.ensureChannels(context)
        val settings = settingsDataStore.getCurrent()
        val now = System.currentTimeMillis()
        val tz = TimeZone.getTimeZone(settings.cachedTimeZoneId)

        val todaySchedule = PrayerTimeCalculator.calculateSchedule(
            latitude = settings.cachedLatitude,
            longitude = settings.cachedLongitude,
            timeZoneId = settings.cachedTimeZoneId,
            dateMillis = now,
            method = settings.calculationMethod,
            asrMethod = settings.asrMethod,
            adjustments = settings.adjustments,
        )

        val tomorrowCal = Calendar.getInstance(tz).apply {
            timeInMillis = now
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val tomorrowSchedule = PrayerTimeCalculator.calculateSchedule(
            latitude = settings.cachedLatitude,
            longitude = settings.cachedLongitude,
            timeZoneId = settings.cachedTimeZoneId,
            dateMillis = tomorrowCal.timeInMillis,
            method = settings.calculationMethod,
            asrMethod = settings.asrMethod,
            adjustments = settings.adjustments,
        )

        PrayerName.entries.forEach { prayer ->
            val mode = settings.notifications.forPrayer(prayer)
            cancelPrayerAlarm(prayer)
            if (mode == PrayerNotificationMode.OFF) return@forEach

            val todayTime = todaySchedule.prayers.firstOrNull { it.prayer == prayer }?.epochMillis ?: 0L
            val targetTime = if (todayTime > now + 5_000L) {
                todayTime
            } else {
                tomorrowSchedule.prayers.firstOrNull { it.prayer == prayer }?.epochMillis ?: 0L
            }

            if (targetTime > now) {
                scheduleExact(
                    requestCode = prayer.ordinal + 100,
                    triggerAtMillis = targetTime,
                    prayer = prayer,
                    mode = mode,
                    adhanSoundName = settings.adhanSound.name,
                    silentReminder = settings.silentModeReminder,
                )
            }
        }
    }

    fun scheduleEventReminder(
        eventId: String,
        title: String,
        triggerAtMillis: Long,
    ) {
        if (triggerAtMillis <= System.currentTimeMillis()) return
        NoorNotificationHelper.ensureChannels(context)
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            action = ACTION_EVENT_REMINDER
            putExtra(EXTRA_EVENT_ID, eventId)
            putExtra(EXTRA_EVENT_TITLE, title)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            eventId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        scheduleAlarmCompat(triggerAtMillis, pi)
    }

    private fun scheduleExact(
        requestCode: Int,
        triggerAtMillis: Long,
        prayer: PrayerName,
        mode: PrayerNotificationMode,
        adhanSoundName: String,
        silentReminder: Boolean,
    ) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_NAME, prayer.name)
            putExtra(EXTRA_NOTIF_MODE, mode.name)
            putExtra(EXTRA_ADHAN_SOUND, adhanSoundName)
            putExtra(EXTRA_SILENT_REMINDER, silentReminder)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        scheduleAlarmCompat(triggerAtMillis, pi)
    }

    private fun scheduleAlarmCompat(triggerAtMillis: Long, pi: PendingIntent) {
        val am = alarmManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelPrayerAlarm(prayer: PrayerName) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            prayer.ordinal + 100,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            alarmManager?.cancel(pi)
            pi.cancel()
        }
    }

    companion object {
        const val ACTION_PRAYER_ALARM = "com.example.ACTION_PRAYER_ALARM"
        const val ACTION_EVENT_REMINDER = "com.example.ACTION_EVENT_REMINDER"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_NOTIF_MODE = "extra_notif_mode"
        const val EXTRA_ADHAN_SOUND = "extra_adhan_sound"
        const val EXTRA_SILENT_REMINDER = "extra_silent_reminder"
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
    }
}
