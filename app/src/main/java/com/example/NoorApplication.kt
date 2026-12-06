package com.example

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.service.NoorNotificationHelper
import com.example.service.PrayerRefreshWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class NoorApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        NoorNotificationHelper.ensureChannels(this)
        appScope.launch {
            val wm = WorkManager.getInstance(this@NoorApplication)
            wm.enqueue(OneTimeWorkRequestBuilder<PrayerRefreshWorker>().build())
            val periodic = PeriodicWorkRequestBuilder<PrayerRefreshWorker>(12, TimeUnit.HOURS).build()
            wm.enqueueUniquePeriodicWork(
                PrayerRefreshWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodic,
            )
        }
    }
}
