package com.ezanvakti.app

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.ezanvakti.app.data.local.EzanVaktiDatabase
import com.ezanvakti.app.data.local.UserPreferencesRepository
import com.ezanvakti.app.data.remote.ApiService
import com.ezanvakti.app.data.repository.PrayerRepository
import com.ezanvakti.app.data.repository.QuranRepository
import com.ezanvakti.app.data.repository.WeatherAndPlacesRepository
import com.ezanvakti.app.data.repository.WorshipRepository
import com.ezanvakti.app.service.DailyPrayerWorker
import com.ezanvakti.app.service.LocationHelper
import com.ezanvakti.app.service.PrayerAlarmReceiver
import com.ezanvakti.app.service.QuranAudioPlayer

class AppContainer(context: Context) {
    val db = EzanVaktiDatabase.getInstance(context)
    val prefsRepo = UserPreferencesRepository(context)
    val apiService = ApiService()
    val prayerRepo = PrayerRepository(db.prayerTimesDao(), apiService)
    val quranRepo = QuranRepository(db.quranDao(), apiService)
    val weatherAndPlacesRepo = WeatherAndPlacesRepository(apiService)
    val worshipRepo = WorshipRepository(db.worshipDao())
    val locationHelper = LocationHelper(context)
    val audioPlayer = QuranAudioPlayer(context)
}

class EzanVaktiApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerAlarmReceiver.ensureChannels(this, nm)
        DailyPrayerWorker.enqueue(this)
    }
}
