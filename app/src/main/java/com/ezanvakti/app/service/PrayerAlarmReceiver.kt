package com.ezanvakti.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ezanvakti.app.MainActivity
import com.ezanvakti.app.R
import com.ezanvakti.app.data.local.AdhanSoundType

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val prayerName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "Namaz Vakti"
        val soundRaw = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_SOUND_TYPE) ?: AdhanSoundType.NOTIFICATION.name
        val isPre = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, false)
        val preMinutes = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_PRE_MINUTES, 0)

        val soundType = runCatching { AdhanSoundType.valueOf(soundRaw) }.getOrDefault(AdhanSoundType.NOTIFICATION)

        val title = if (isPre) {
            "$prayerName vaktine $preMinutes dakika kaldı"
        } else {
            "$prayerName Vakti Geldi"
        }
        val body = if (isPre) {
            "Abdest ve hazırlık için hatırlatma."
        } else {
            "Haydi namaza, haydi kurtuluşa. Allah kabul etsin."
        }

        showNotification(context, title, body, soundType)
    }

    private fun showNotification(
        context: Context,
        title: String,
        body: String,
        soundType: AdhanSoundType
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = when (soundType) {
            AdhanSoundType.SILENT -> CHANNEL_SILENT
            AdhanSoundType.FULL_ADHAN, AdhanSoundType.SHORT_ADHAN -> CHANNEL_ADHAN
            AdhanSoundType.NOTIFICATION -> CHANNEL_DEFAULT
        }
        ensureChannels(context, nm)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)

        if (soundType == AdhanSoundType.SILENT) {
            builder.setSilent(true)
        } else {
            val soundUri = RingtoneManager.getDefaultUri(
                if (soundType == AdhanSoundType.FULL_ADHAN) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION
            )
            builder.setSound(soundUri)
        }

        nm.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), builder.build())
    }

    companion object {
        const val CHANNEL_ADHAN = "ezan_vakti_adhan"
        const val CHANNEL_DEFAULT = "ezan_vakti_default"
        const val CHANNEL_SILENT = "ezan_vakti_silent"

        fun ensureChannels(context: Context, nm: NotificationManager) {
            val alarmAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "Ezan ve Vakit Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Namaz vakti geldiğinde sesli ezan / uyarı bildirimleri"
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), alarmAudio)
                enableVibration(true)
            }

            val defaultChannel = NotificationChannel(
                CHANNEL_DEFAULT,
                "Hatırlatıcı Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Vakit öncesi ve ibadet hatırlatıcıları"
                enableVibration(true)
            }

            val silentChannel = NotificationChannel(
                CHANNEL_SILENT,
                "Sessiz Vakit Uyarıları",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Sessiz namaz vakti bildirimleri"
                setSound(null, null)
            }

            nm.createNotificationChannel(adhanChannel)
            nm.createNotificationChannel(defaultChannel)
            nm.createNotificationChannel(silentChannel)
        }
    }
}
