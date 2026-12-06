package com.example.service

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.widget.NoorCalendarPrayerWidget
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class PrayerRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val alarmScheduler: AdhanAlarmScheduler,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            alarmScheduler.rescheduleAllPrayerAlarms()
            NoorCalendarPrayerWidget().updateAll(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "noor_daily_prayer_refresh"
    }
}
