package com.ezanvakti.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.ezanvakti.app.data.local.AppPreferences
import com.ezanvakti.app.domain.calc.DailyPrayerTimes
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object PrayerAlarmScheduler {

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_SOUND_TYPE = "extra_sound_type"
    const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
    const val EXTRA_PRE_MINUTES = "extra_pre_minutes"

    fun scheduleDayPrayers(
        context: Context,
        times: DailyPrayerTimes,
        prefs: AppPreferences,
        dayOffset: Int = 0
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = LocalDateTime.now()
        val zone = ZoneId.systemDefault()

        times.asOrderedList().forEachIndexed { idx, (name, time) ->
            val setting = prefs.prayerNotifications[name] ?: return@forEachIndexed
            val targetDateTime = LocalDateTime.of(times.date, time)

            val mainReqCode = 1000 + (dayOffset * 100) + idx * 10
            val preReqCode = 1001 + (dayOffset * 100) + idx * 10

            cancelAlarm(context, alarmManager, mainReqCode)
            cancelAlarm(context, alarmManager, preReqCode)

            if (!setting.enabled) return@forEachIndexed

            if (targetDateTime.isAfter(now)) {
                val triggerAt = targetDateTime.atZone(zone).toInstant().toEpochMilli()
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra(EXTRA_PRAYER_NAME, name)
                    putExtra(EXTRA_SOUND_TYPE, setting.soundType.name)
                    putExtra(EXTRA_IS_PRE_REMINDER, false)
                    putExtra(EXTRA_PRE_MINUTES, 0)
                }
                setExactAlarm(context, alarmManager, mainReqCode, triggerAt, intent)
            }

            if (setting.preReminderMinutes > 0) {
                val preDateTime = targetDateTime.minusMinutes(setting.preReminderMinutes.toLong())
                if (preDateTime.isAfter(now)) {
                    val triggerAt = preDateTime.atZone(zone).toInstant().toEpochMilli()
                    val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        putExtra(EXTRA_PRAYER_NAME, name)
                        putExtra(EXTRA_SOUND_TYPE, setting.soundType.name)
                        putExtra(EXTRA_IS_PRE_REMINDER, true)
                        putExtra(EXTRA_PRE_MINUTES, setting.preReminderMinutes)
                    }
                    setExactAlarm(context, alarmManager, preReqCode, triggerAt, intent)
                }
            }
        }
    }

    private fun setExactAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent
    ) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun scheduleCustomReminder(
        context: Context,
        reminderId: Long,
        title: String,
        hour: Int,
        minute: Int,
        enabled: Boolean
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val reqCode = 5000 + reminderId.toInt()
        cancelAlarm(context, am, reqCode)
        if (!enabled) return

        var target = LocalDate.now().atTime(hour, minute)
        if (!target.isAfter(LocalDateTime.now())) {
            target = target.plusDays(1)
        }
        val triggerAt = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, title)
            putExtra(EXTRA_SOUND_TYPE, "NOTIFICATION")
            putExtra(EXTRA_IS_PRE_REMINDER, false)
            putExtra(EXTRA_PRE_MINUTES, 0)
        }
        setExactAlarm(context, am, reqCode, triggerAt, intent)
    }
}
