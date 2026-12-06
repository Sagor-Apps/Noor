package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val workManager = WorkManager.getInstance(context)
            workManager.enqueue(OneTimeWorkRequestBuilder<PrayerRefreshWorker>().build())
            val periodic = PeriodicWorkRequestBuilder<PrayerRefreshWorker>(12, TimeUnit.HOURS).build()
            workManager.enqueueUniquePeriodicWork(
                PrayerRefreshWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodic,
            )
        }
    }
}
