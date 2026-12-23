// Schedules one persistent daily reminder without requiring the user to enable an in-app switch.
// WorkManager reschedules the work across device restarts and applies Android battery constraints.
package com.veerji8577.wallpaperchange.features.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object DailyReminderScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyWallpaperReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private const val UNIQUE_WORK_NAME = "daily_wallpaper_reminder"
}
