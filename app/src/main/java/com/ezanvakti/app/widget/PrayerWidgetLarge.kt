package com.ezanvakti.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ezanvakti.app.EzanVaktiApp
import com.ezanvakti.app.MainActivity
import com.ezanvakti.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class PrayerWidgetLarge : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val scope = CoroutineScope(Dispatchers.IO)
            scope.launch {
                val app = context.applicationContext as EzanVaktiApp
                val prefs = app.container.prefsRepo.preferencesFlow.first()
                val cityKey = "${prefs.cityName}-${prefs.districtName}"
                val times = app.container.prayerRepo.getPrayerTimesForDate(
                    cityKey, LocalDate.now(), prefs.latitude, prefs.longitude,
                    prefs.calculationMethod, prefs.asrMadhhab
                )
                val now = LocalTime.now()
                val next = times.asOrderedList().firstOrNull { it.second.isAfter(now) }
                    ?: ("İmsak" to times.imsak)
                val dur = if (next.second.isAfter(now)) {
                    Duration.between(now, next.second)
                } else {
                    Duration.between(now, LocalTime.MAX).plus(Duration.between(LocalTime.MIN, next.second))
                }
                val h = dur.toHours()
                val m = dur.toMinutes() % 60
                val fmt = DateTimeFormatter.ofPattern("HH:mm")

                val clickIntent = Intent(context, MainActivity::class.java)
                val pending = PendingIntent.getActivity(
                    context, 0, clickIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (id in ids) {
                    val views = RemoteViews(context.packageName, R.layout.widget_prayer_large).apply {
                        setTextViewText(R.id.widget_large_city, "${prefs.cityName} (${prefs.districtName})")
                        setTextViewText(R.id.widget_large_countdown, "Sonraki: ${next.first} • ${String.format("%02d:%02d", h, m)}")
                        setTextViewText(R.id.widget_imsak, "İmsak\n${times.imsak.format(fmt)}")
                        setTextViewText(R.id.widget_gunes, "Güneş\n${times.gunes.format(fmt)}")
                        setTextViewText(R.id.widget_ogle, "Öğle\n${times.ogle.format(fmt)}")
                        setTextViewText(R.id.widget_ikindi, "İkindi\n${times.ikindi.format(fmt)}")
                        setTextViewText(R.id.widget_aksam, "Akşam\n${times.aksam.format(fmt)}")
                        setTextViewText(R.id.widget_yatsi, "Yatsı\n${times.yatsi.format(fmt)}")
                        setOnClickPendingIntent(R.id.widget_large_root, pending)
                    }
                    manager.updateAppWidget(id, views)
                }
            }
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerWidgetLarge::class.java))
            if (ids.isNotEmpty()) updateWidgets(context, manager, ids)
        }
    }
}
