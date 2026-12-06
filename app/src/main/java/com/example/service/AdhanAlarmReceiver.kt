package com.example.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.AdhanSoundOption
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AdhanAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var alarmScheduler: AdhanAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        NoorNotificationHelper.ensureChannels(context)

        val action = intent.action
        if (action == AdhanAlarmScheduler.ACTION_EVENT_REMINDER) {
            val title = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_EVENT_TITLE)
                ?: context.getString(R.string.islamic_event_notification_title)
            showEventNotification(context, title)
            pendingResult.finish()
            return
        }

        val prayerRaw = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_PRAYER_NAME)
        val modeRaw = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_NOTIF_MODE)
        val soundRaw = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_ADHAN_SOUND)
        val silentReminder = intent.getBooleanExtra(AdhanAlarmScheduler.EXTRA_SILENT_REMINDER, false)

        val prayer = prayerRaw?.let { runCatching { PrayerName.valueOf(it) }.getOrNull() }
            ?: PrayerName.FAJR
        val mode = modeRaw?.let { runCatching { PrayerNotificationMode.valueOf(it) }.getOrNull() }
            ?: PrayerNotificationMode.ADHAN
        val sound = soundRaw?.let { runCatching { AdhanSoundOption.valueOf(it) }.getOrNull() }
            ?: AdhanSoundOption.MAKKAH

        showPrayerNotification(context, prayer, mode, sound, silentReminder)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                alarmScheduler.rescheduleAllPrayerAlarms()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showPrayerNotification(
        context: Context,
        prayer: PrayerName,
        mode: PrayerNotificationMode,
        sound: AdhanSoundOption,
        silentReminder: Boolean,
    ) {
        if (!hasPostNotificationPermission(context)) return

        val channelId = if (mode == PrayerNotificationMode.SILENT) {
            NoorNotificationHelper.CHANNEL_PRAYER_SILENT
        } else {
            NoorNotificationHelper.channelForAdhan(sound)
        }

        val prayerLabel = when (prayer) {
            PrayerName.FAJR -> context.getString(R.string.prayer_fajr)
            PrayerName.SUNRISE -> context.getString(R.string.prayer_sunrise)
            PrayerName.DHUHR -> context.getString(R.string.prayer_dhuhr)
            PrayerName.ASR -> context.getString(R.string.prayer_asr)
            PrayerName.MAGHRIB -> context.getString(R.string.prayer_maghrib)
            PrayerName.ISHA -> context.getString(R.string.prayer_isha)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            prayer.ordinal,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bodyText = if (prayer == PrayerName.SUNRISE) {
            context.getString(R.string.notif_sunrise_body)
        } else {
            context.getString(R.string.notif_prayer_body, prayerLabel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_noor_notif)
            .setContentTitle(prayerLabel)
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)

        NotificationManagerCompat.from(context).notify(2000 + prayer.ordinal, builder.build())

        if (silentReminder && prayer != PrayerName.SUNRISE) {
            val silentNotif = NotificationCompat.Builder(context, NoorNotificationHelper.CHANNEL_SILENT_REMINDER)
                .setSmallIcon(R.drawable.ic_noor_notif)
                .setContentTitle(context.getString(R.string.silent_mode_reminder_title))
                .setContentText(context.getString(R.string.silent_mode_reminder_body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(2100 + prayer.ordinal, silentNotif)
        }
    }

    private fun showEventNotification(context: Context, title: String) {
        if (!hasPostNotificationPermission(context)) return
        val tapIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context,
            3001,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, NoorNotificationHelper.CHANNEL_EVENT_REMINDER)
            .setSmallIcon(R.drawable.ic_noor_notif)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.islamic_event_notification_body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
        NotificationManagerCompat.from(context).notify(3001, builder.build())
    }

    private fun hasPostNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
