package com.ezanvakti.app.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ezanvakti.app.EzanVaktiApp
import com.ezanvakti.app.widget.PrayerWidgetLarge
import com.ezanvakti.app.widget.PrayerWidgetSmall
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class DailyPrayerWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as EzanVaktiApp
            val prefs = app.container.prefsRepo.preferencesFlow.first()
            val cityKey = "${prefs.cityName}-${prefs.districtName}"
            val today = LocalDate.now()
            val todayTimes = app.container.prayerRepo.getPrayerTimesForDate(
                cityKey = cityKey,
                date = today,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = prefs.calculationMethod,
                madhhab = prefs.asrMadhhab
            )
            val tomorrowTimes = app.container.prayerRepo.getPrayerTimesForDate(
                cityKey = cityKey,
                date = today.plusDays(1),
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = prefs.calculationMethod,
                madhhab = prefs.asrMadhhab
            )
            PrayerAlarmScheduler.scheduleDayPrayers(applicationContext, todayTimes, prefs, dayOffset = 0)
            PrayerAlarmScheduler.scheduleDayPrayers(applicationContext, tomorrowTimes, prefs, dayOffset = 1)
            PrayerWidgetSmall.refreshAll(applicationContext)
            PrayerWidgetLarge.refreshAll(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "ezan_vakti_daily_reschedule"

        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyPrayerWorker>(12, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
