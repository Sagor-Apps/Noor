package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import com.example.R
import com.example.domain.model.AdhanSoundOption

object NoorNotificationHelper {
    const val CHANNEL_ADHAN_MAKKAH = "noor_adhan_makkah"
    const val CHANNEL_ADHAN_MADINAH = "noor_adhan_madinah"
    const val CHANNEL_ADHAN_SOFT = "noor_adhan_soft"
    const val CHANNEL_ADHAN_SYSTEM = "noor_adhan_system"
    const val CHANNEL_PRAYER_SILENT = "noor_prayer_silent"
    const val CHANNEL_SILENT_REMINDER = "noor_silent_reminder"
    const val CHANNEL_EVENT_REMINDER = "noor_event_reminder"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val audioAttr = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_ALARM)
            .build()

        val channels = listOf(
            NotificationChannel(
                CHANNEL_ADHAN_MAKKAH,
                context.getString(R.string.channel_adhan_makkah),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(rawUri(context, R.raw.adhan_makkah), audioAttr)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_ADHAN_MADINAH,
                context.getString(R.string.channel_adhan_madinah),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(rawUri(context, R.raw.adhan_madinah), audioAttr)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_ADHAN_SOFT,
                context.getString(R.string.channel_adhan_soft),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(rawUri(context, R.raw.adhan_soft), audioAttr)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_ADHAN_SYSTEM,
                context.getString(R.string.channel_adhan_system),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttr)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_PRAYER_SILENT,
                context.getString(R.string.channel_prayer_silent),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                setSound(null, null)
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_SILENT_REMINDER,
                context.getString(R.string.channel_silent_mode_reminder),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                setSound(null, null)
            },
            NotificationChannel(
                CHANNEL_EVENT_REMINDER,
                context.getString(R.string.channel_event_reminder),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        channels.forEach { nm.createNotificationChannel(it) }
    }

    fun channelForAdhan(sound: AdhanSoundOption): String = when (sound) {
        AdhanSoundOption.MAKKAH -> CHANNEL_ADHAN_MAKKAH
        AdhanSoundOption.MADINAH -> CHANNEL_ADHAN_MADINAH
        AdhanSoundOption.SOFT_CHIME -> CHANNEL_ADHAN_SOFT
        AdhanSoundOption.SYSTEM_DEFAULT -> CHANNEL_ADHAN_SYSTEM
    }

    fun rawUri(context: Context, rawResId: Int): Uri =
        Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawResId")
}
