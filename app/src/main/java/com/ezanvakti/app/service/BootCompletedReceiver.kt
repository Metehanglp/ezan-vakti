package com.ezanvakti.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ezanvakti.app.EzanVaktiApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as EzanVaktiApp
                val prefs = app.container.prefsRepo.preferencesFlow.first()
                val cityKey = "${prefs.cityName}-${prefs.districtName}"
                val todayTimes = app.container.prayerRepo.getPrayerTimesForDate(
                    cityKey = cityKey,
                    date = LocalDate.now(),
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    method = prefs.calculationMethod,
                    madhhab = prefs.asrMadhhab
                )
                PrayerAlarmScheduler.scheduleDayPrayers(context, todayTimes, prefs)

                val reminders = app.container.worshipRepo.observeReminders().first()
                reminders.filter { it.enabled }.forEach { r ->
                    PrayerAlarmScheduler.scheduleCustomReminder(context, r.id, r.title, r.hour, r.minute, true)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
