package com.ezanvakti.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ezanvakti.app.EzanVaktiApp
import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.data.remote.MosquePlace
import com.ezanvakti.app.data.remote.WeatherInfo
import com.ezanvakti.app.domain.calc.*
import com.ezanvakti.app.service.PrayerAlarmScheduler
import com.ezanvakti.app.ui.theme.ThemeMode
import com.ezanvakti.app.widget.PrayerWidgetLarge
import com.ezanvakti.app.widget.PrayerWidgetSmall
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

data class NextPrayerInfo(
    val currentPrayerName: String,
    val nextPrayerName: String,
    val nextPrayerTime: LocalTime,
    val remainingDuration: Duration,
    val progressFraction: Float
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as EzanVaktiApp
    private val container = app.container

    val prefs: StateFlow<AppPreferences> = container.prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val savedCities = container.prayerRepo.observeSavedCities()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteVerses = container.quranRepo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val readingHistory = container.quranRepo.observeHistory()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val zikirItems = container.worshipRepo.observeZikirItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val zikirRecords = container.worshipRepo.observeZikirRecords()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val todayAmel = container.worshipRepo.observeAmelForDate(LocalDate.now().toString())
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val recentAmel = container.worshipRepo.observeRecentAmel()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val reminders = container.worshipRepo.observeReminders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteDuas = container.worshipRepo.observeFavoriteDuas()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteEsma = container.worshipRepo.observeFavoriteEsma()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val audioState = container.audioPlayer.state
    val reciters = container.audioPlayer.reciters

    private val _todayPrayers = MutableStateFlow<DailyPrayerTimes?>(null)
    val todayPrayers: StateFlow<DailyPrayerTimes?> = _todayPrayers.asStateFlow()

    private val _calendarPrayers = MutableStateFlow<List<DailyPrayerTimes>>(emptyList())
    val calendarPrayers: StateFlow<List<DailyPrayerTimes>> = _calendarPrayers.asStateFlow()

    private val _prayerLoading = MutableStateFlow(false)
    val prayerLoading: StateFlow<Boolean> = _prayerLoading.asStateFlow()

    private val _nextPrayerInfo = MutableStateFlow<NextPrayerInfo?>(null)
    val nextPrayerInfo: StateFlow<NextPrayerInfo?> = _nextPrayerInfo.asStateFlow()

    private val _weatherState = MutableStateFlow<Result<WeatherInfo>?>(null)
    val weatherState: StateFlow<Result<WeatherInfo>?> = _weatherState.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _mosquesState = MutableStateFlow<Result<List<MosquePlace>>?>(null)
    val mosquesState: StateFlow<Result<List<MosquePlace>>?> = _mosquesState.asStateFlow()

    private val _mosquesLoading = MutableStateFlow(false)
    val mosquesLoading: StateFlow<Boolean> = _mosquesLoading.asStateFlow()

    private val _gpsMessage = MutableStateFlow<String?>(null)
    val gpsMessage: StateFlow<String?> = _gpsMessage.asStateFlow()

    // Quran reader state
    private val _selectedSurahNumber = MutableStateFlow(1)
    val selectedSurahNumber: StateFlow<Int> = _selectedSurahNumber.asStateFlow()

    private val _surahVerses = MutableStateFlow<List<QuranVerseCacheEntity>>(emptyList())
    val surahVerses: StateFlow<List<QuranVerseCacheEntity>> = _surahVerses.asStateFlow()

    private val _quranLoading = MutableStateFlow(false)
    val quranLoading: StateFlow<Boolean> = _quranLoading.asStateFlow()

    private val _quranError = MutableStateFlow<String?>(null)
    val quranError: StateFlow<String?> = _quranError.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.collectLatest { p ->
                loadTodayPrayers(p)
                loadWeather(p)
            }
        }
        viewModelScope.launch {
            while (true) {
                updateNextPrayerCountdown()
                delay(1000L)
            }
        }
        container.audioPlayer.setOnAutoNextSurah { nextSurah ->
            openSurah(nextSurah, autoPlayFirst = true)
        }
        openSurah(1)
    }

    fun loadTodayPrayers(p: AppPreferences = prefs.value, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _prayerLoading.value = true
            val cityKey = "${p.cityName}-${p.districtName}"
            val times = container.prayerRepo.getPrayerTimesForDate(
                cityKey = cityKey,
                date = LocalDate.now(),
                latitude = p.latitude,
                longitude = p.longitude,
                method = p.calculationMethod,
                madhhab = p.asrMadhhab,
                forceRefresh = forceRefresh
            )
            _todayPrayers.value = times
            _prayerLoading.value = false
            updateNextPrayerCountdown()
            PrayerAlarmScheduler.scheduleDayPrayers(app, times, p)
            PrayerWidgetSmall.refreshAll(app)
            PrayerWidgetLarge.refreshAll(app)
        }
    }

    fun loadCalendarRange(daysCount: Int) {
        viewModelScope.launch {
            _prayerLoading.value = true
            val p = prefs.value
            val cityKey = "${p.cityName}-${p.districtName}"
            _calendarPrayers.value = container.prayerRepo.getPrayerTimesRange(
                cityKey = cityKey,
                startDate = LocalDate.now(),
                daysCount = daysCount,
                latitude = p.latitude,
                longitude = p.longitude,
                method = p.calculationMethod,
                madhhab = p.asrMadhhab
            )
            _prayerLoading.value = false
        }
    }

    private fun updateNextPrayerCountdown() {
        val times = _todayPrayers.value ?: return
        val now = LocalTime.now()
        val ordered = times.asOrderedList()
        val nextIndex = ordered.indexOfFirst { it.second.isAfter(now) }

        val (currentName, nextName, nextTime, prevTime) = if (nextIndex == -1) {
            listOf("Yatsı", "İmsak", times.imsak, times.yatsi)
        } else if (nextIndex == 0) {
            listOf("Yatsı", ordered[0].first, ordered[0].second, LocalTime.MIDNIGHT)
        } else {
            listOf(
                ordered[nextIndex - 1].first,
                ordered[nextIndex].first,
                ordered[nextIndex].second,
                ordered[nextIndex - 1].second
            )
        }

        val cName = currentName as String
        val nName = nextName as String
        val nTime = nextTime as LocalTime
        val pTime = prevTime as LocalTime

        val remaining = if (nTime.isAfter(now)) {
            Duration.between(now, nTime)
        } else {
            Duration.between(now, LocalTime.MAX).plus(Duration.between(LocalTime.MIN, nTime)).plusSeconds(1)
        }

        val totalSpan = if (nTime.isAfter(pTime)) {
            Duration.between(pTime, nTime).seconds.coerceAtLeast(1)
        } else {
            Duration.between(pTime, LocalTime.MAX).seconds + Duration.between(LocalTime.MIN, nTime).seconds
        }.coerceAtLeast(1)

        val elapsed = (totalSpan - remaining.seconds).coerceIn(0, totalSpan)
        val fraction = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        _nextPrayerInfo.value = NextPrayerInfo(cName, nName, nTime, remaining, fraction)
    }

    fun detectLocationWithGps() {
        viewModelScope.launch {
            _gpsMessage.value = "Konum belirleniyor..."
            val detected = container.locationHelper.getCurrentLocation()
            if (detected != null) {
                container.prefsRepo.updateLocation(
                    detected.cityName, detected.districtName, detected.latitude, detected.longitude
                )
                container.prayerRepo.saveCity(
                    CityOption(detected.cityName, detected.districtName, detected.latitude, detected.longitude)
                )
                _gpsMessage.value = "Konum güncellendi: ${detected.cityName} (${detected.districtName})"
            } else {
                _gpsMessage.value = "GPS konumu alınamadı. Konum servislerini kontrol edin veya manuel şehir seçin."
            }
        }
    }

    fun clearGpsMessage() {
        _gpsMessage.value = null
    }

    fun selectCity(city: CityOption) {
        viewModelScope.launch {
            container.prefsRepo.updateLocation(city.cityName, city.districtName, city.latitude, city.longitude)
            container.prayerRepo.saveCity(city)
        }
    }

    fun deleteSavedCity(city: SavedCityEntity) {
        viewModelScope.launch { container.prayerRepo.deleteCity(city) }
    }

    fun updateCalculationSettings(method: CalculationMethod, madhhab: AsrMadhhab) {
        viewModelScope.launch {
            container.prefsRepo.updateCalculationSettings(method, madhhab)
        }
    }

    fun updatePrayerNotification(setting: PrayerNotificationSetting) {
        viewModelScope.launch {
            container.prefsRepo.updatePrayerNotification(setting)
            _todayPrayers.value?.let { times ->
                PrayerAlarmScheduler.scheduleDayPrayers(app, times, prefs.value)
            }
        }
    }

    fun loadWeather(p: AppPreferences = prefs.value, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _weatherLoading.value = true
            val cityKey = "${p.cityName}-${p.districtName}"
            _weatherState.value = container.weatherAndPlacesRepo.getWeather(cityKey, p.latitude, p.longitude, forceRefresh)
            _weatherLoading.value = false
        }
    }

    fun loadNearbyMosques(lat: Double = prefs.value.latitude, lon: Double = prefs.value.longitude) {
        viewModelScope.launch {
            _mosquesLoading.value = true
            _mosquesState.value = container.weatherAndPlacesRepo.getNearbyMosques(lat, lon)
            _mosquesLoading.value = false
        }
    }

    // Quran actions
    fun openSurah(surahNumber: Int, autoPlayFirst: Boolean = false) {
        _selectedSurahNumber.value = surahNumber.coerceIn(1, 114)
        viewModelScope.launch {
            _quranLoading.value = true
            _quranError.value = null
            val mealId = prefs.value.selectedMealId
            val res = container.quranRepo.getSurahVerses(_selectedSurahNumber.value, mealId)
            res.onSuccess { verses ->
                _surahVerses.value = verses
                val surahInfo = SurahCatalog.getByNumber(_selectedSurahNumber.value)
                container.prefsRepo.updateLastRead(_selectedSurahNumber.value, 1)
                container.quranRepo.recordReading(_selectedSurahNumber.value, surahInfo.turkishName, 1)
                if (autoPlayFirst && verses.isNotEmpty()) {
                    container.audioPlayer.playAyah(_selectedSurahNumber.value, 1, verses.size)
                }
            }.onFailure { err ->
                _quranError.value = "Sure yüklenemedi (internet bağlantınızı kontrol edin): ${err.localizedMessage ?: ""}"
                _surahVerses.value = emptyList()
            }
            _quranLoading.value = false
        }
    }

    fun playAyah(ayahNumber: Int) {
        val surah = _selectedSurahNumber.value
        val count = SurahCatalog.getByNumber(surah).ayahCount
        container.audioPlayer.playAyah(surah, ayahNumber, count)
    }

    fun toggleAudioPlayPause() = container.audioPlayer.togglePlayPause()
    fun nextAudioAyah() = container.audioPlayer.nextAyah()
    fun prevAudioAyah() = container.audioPlayer.prevAyah()
    fun setAudioSpeed(speed: Float) = container.audioPlayer.setSpeed(speed)
    fun setAudioVolume(vol: Float) = container.audioPlayer.setVolume(vol)
    fun toggleAudioRepeat() = container.audioPlayer.toggleRepeat()
    fun toggleAutoNextSurah() = container.audioPlayer.toggleAutoNextSurah()
    fun setReciter(id: String) = container.audioPlayer.setReciter(id)
    fun downloadCurrentSurahAudio() {
        val surah = _selectedSurahNumber.value
        val count = SurahCatalog.getByNumber(surah).ayahCount
        container.audioPlayer.downloadSurahAudio(surah, count)
    }

    fun toggleFavoriteVerse(verse: QuranVerseCacheEntity, currentlyFav: Boolean) {
        viewModelScope.launch {
            val name = SurahCatalog.getByNumber(verse.surahNumber).turkishName
            container.quranRepo.toggleFavorite(verse, name, currentlyFav)
        }
    }

    fun bookmarkVerse(verse: QuranVerseCacheEntity) {
        viewModelScope.launch {
            val name = SurahCatalog.getByNumber(verse.surahNumber).turkishName
            container.quranRepo.markBookmark(verse, name)
            container.prefsRepo.updateLastRead(verse.surahNumber, verse.ayahNumber)
        }
    }

    fun updateQuranPrefs(tajweed: Boolean, mealId: String) {
        viewModelScope.launch {
            container.prefsRepo.updateQuranPrefs(tajweed, mealId)
            openSurah(_selectedSurahNumber.value)
        }
    }

    suspend fun searchQuranVerses(query: String): List<QuranVerseCacheEntity> =
        container.quranRepo.searchVerses(query)

    // Zikir & Worship
    fun addCustomZikir(title: String, arabic: String, meaning: String, target: Int) {
        viewModelScope.launch { container.worshipRepo.addCustomZikir(title, arabic, meaning, target) }
    }

    fun saveZikirSession(title: String, count: Int) {
        viewModelScope.launch {
            container.worshipRepo.recordZikirCount(title, count, LocalDate.now().toString())
        }
    }

    fun saveAmel(record: AmelRecordEntity) {
        viewModelScope.launch { container.worshipRepo.saveAmel(record) }
    }

    fun saveReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val id = container.worshipRepo.saveReminder(reminder)
            val effectiveId = if (reminder.id == 0L) id else reminder.id
            PrayerAlarmScheduler.scheduleCustomReminder(
                app, effectiveId, reminder.title, reminder.hour, reminder.minute, reminder.enabled
            )
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            PrayerAlarmScheduler.scheduleCustomReminder(app, reminder.id, reminder.title, reminder.hour, reminder.minute, false)
            container.worshipRepo.deleteReminder(reminder)
        }
    }

    fun toggleFavoriteDua(dua: DuaItem, isFav: Boolean) {
        viewModelScope.launch { container.worshipRepo.toggleFavoriteDua(dua, isFav) }
    }

    fun toggleFavoriteEsma(number: Int, isFav: Boolean) {
        viewModelScope.launch { container.worshipRepo.toggleFavoriteEsma(number, isFav) }
    }

    // Theme & Customization
    fun updateTheme(mode: ThemeMode, accentHex: Long? = null) {
        viewModelScope.launch { container.prefsRepo.updateTheme(mode, accentHex) }
    }

    fun updateFontScales(fontScale: Float, arabicScale: Float) {
        viewModelScope.launch { container.prefsRepo.updateFontScales(fontScale, arabicScale) }
    }

    fun updateHomeCards(order: List<String>, hidden: Set<String>) {
        viewModelScope.launch { container.prefsRepo.updateHomeCards(order, hidden) }
    }

    fun updateLanguage(code: String) {
        viewModelScope.launch { container.prefsRepo.updateLanguage(code) }
    }

    override fun onCleared() {
        super.onCleared()
        container.audioPlayer.release()
    }
}
