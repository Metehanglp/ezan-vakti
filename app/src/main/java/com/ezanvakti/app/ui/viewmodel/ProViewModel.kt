package com.ezanvakti.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ezanvakti.app.EzanVaktiApp
import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.data.remote.MosquePlace
import com.ezanvakti.app.data.remote.RestaurantPlace
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as EzanVaktiApp
    private val proDao = app.container.db.proDao()
    private val api = app.container.apiService
    val audioPlayer = app.container.audioPlayer

    val kazaDebts = proDao.observeKazaDebts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val kazaLogs = proDao.observeKazaLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val memorizationItems = proDao.observeMemorizationItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favoriteWords = proDao.observeFavoriteWords()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val chatMessages = proDao.observeChatMessages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val quizScores = proDao.observeQuizScores()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val historyFavorites = proDao.observeHistoryFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val familyProfiles = proDao.observeFamilyProfiles()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val familyLogsWeek = proDao.observeFamilyLogsSince(LocalDate.now().minusDays(7).toString())
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val mukabeleCuz = proDao.observeMukabele()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favoritePlaces = proDao.observeFavoritePlaces()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val voiceDuaLogs = proDao.observeVoiceDuaLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Sleep timer state
    private val _sleepSecondsLeft = MutableStateFlow(0)
    val sleepSecondsLeft: StateFlow<Int> = _sleepSecondsLeft.asStateFlow()
    private var sleepJob: Job? = null

    // Halal restaurants & mosques
    private val _restaurants = MutableStateFlow<Result<List<RestaurantPlace>>?>(null)
    val restaurants: StateFlow<Result<List<RestaurantPlace>>?> = _restaurants.asStateFlow()
    private val _mosques = MutableStateFlow<Result<List<MosquePlace>>?>(null)
    val mosques: StateFlow<Result<List<MosquePlace>>?> = _mosques.asStateFlow()
    private val _placesLoading = MutableStateFlow(false)
    val placesLoading: StateFlow<Boolean> = _placesLoading.asStateFlow()

    // AI Assistant
    fun askIslamicAssistant(question: String): Pair<String, String> {
        val (answer, source) = ProIslamicCatalogs.answerQuestion(question)
        viewModelScope.launch {
            proDao.insertChatMessage(AiChatMessageEntity(role = "user", content = question))
            proDao.insertChatMessage(AiChatMessageEntity(role = "assistant", content = answer, sourceNote = source))
        }
        return answer to source
    }

    fun clearChat() {
        viewModelScope.launch { proDao.clearChatMessages() }
    }

    // Kaza Namazı
    fun saveKazaDebt(item: KazaDebtEntity) {
        viewModelScope.launch { proDao.upsertKazaDebt(item) }
    }

    fun markKazaCompleted(debt: KazaDebtEntity, delta: Int) {
        viewModelScope.launch {
            val newDone = (debt.completedCount + delta).coerceIn(0, debt.totalDebt.coerceAtLeast(0))
            proDao.upsertKazaDebt(debt.copy(completedCount = newDone))
            if (delta > 0) {
                proDao.upsertKazaLog(
                    KazaLogEntity(
                        prayerName = debt.prayerName,
                        count = delta,
                        dateIso = LocalDate.now().toString(),
                        note = "Kaza namazı kılındı"
                    )
                )
            }
        }
    }

    fun deleteKazaLog(log: KazaLogEntity) {
        viewModelScope.launch { proDao.deleteKazaLog(log) }
    }

    // Hafızlık / Ezber
    fun addOrUpdateMemorization(item: MemorizationItemEntity) {
        viewModelScope.launch { proDao.upsertMemorizationItem(item) }
    }

    fun markMemorized(item: MemorizationItemEntity, memorized: Boolean) {
        viewModelScope.launch {
            val nextInterval = if (memorized) (item.intervalDays * 2).coerceAtMost(30) else 1
            val nextDay = LocalDate.now().toEpochDay() + nextInterval
            proDao.upsertMemorizationItem(
                item.copy(isMemorized = memorized, intervalDays = nextInterval, nextReviewEpochDay = nextDay)
            )
        }
    }

    fun deleteMemorization(item: MemorizationItemEntity) {
        viewModelScope.launch { proDao.deleteMemorizationItem(item) }
    }

    // Kelime Favorileri
    fun saveFavoriteWord(surah: Int, ayah: Int, word: WordByWordItem) {
        viewModelScope.launch {
            proDao.insertFavoriteWord(
                FavoriteWordEntity(
                    surahNumber = surah,
                    ayahNumber = ayah,
                    arabicWord = word.arabic,
                    transliteration = word.transliteration,
                    turkishMeaning = word.meaning,
                    rootInfo = word.root
                )
            )
        }
    }

    fun deleteFavoriteWord(word: FavoriteWordEntity) {
        viewModelScope.launch { proDao.deleteFavoriteWord(word) }
    }

    // Sleep Mode with gradual fade out
    fun startSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        val totalSec = (minutes * 60).coerceAtLeast(10)
        _sleepSecondsLeft.value = totalSec
        val startVol = audioPlayer.state.value.volume.coerceAtLeast(0.2f)
        sleepJob = viewModelScope.launch {
            for (rem in totalSec downTo 1) {
                _sleepSecondsLeft.value = rem
                // Gradually fade out in the last 30 seconds
                if (rem <= 30) {
                    audioPlayer.setVolume((startVol * (rem / 30f)).coerceIn(0f, 1f))
                }
                delay(1000L)
            }
            if (audioPlayer.state.value.isPlaying) {
                audioPlayer.togglePlayPause()
            }
            audioPlayer.setVolume(startVol)
            _sleepSecondsLeft.value = 0
        }
    }

    fun cancelSleepTimer() {
        sleepJob?.cancel()
        _sleepSecondsLeft.value = 0
    }

    // Quiz
    fun saveQuizScore(category: String, difficulty: String, correct: Int, total: Int) {
        val multiplier = when (difficulty) {
            "Zor" -> 3
            "Orta" -> 2
            else -> 1
        }
        viewModelScope.launch {
            proDao.insertQuizScore(
                QuizScoreEntity(
                    category = category,
                    difficulty = difficulty,
                    correctCount = correct,
                    totalCount = total,
                    points = correct * 10 * multiplier
                )
            )
        }
    }

    // History Favorites
    fun toggleHistoryFavorite(entry: HistoryEntry, isFav: Boolean) {
        viewModelScope.launch {
            val entity = HistoryFavoriteEntity(entry.id, entry.title, entry.category)
            if (isFav) proDao.deleteHistoryFavorite(entity) else proDao.insertHistoryFavorite(entity)
        }
    }

    // Family
    fun addFamilyProfile(name: String, isChild: Boolean) {
        viewModelScope.launch {
            proDao.upsertFamilyProfile(
                FamilyProfileEntity(
                    name = name.trim(),
                    isChild = isChild,
                    dailyPrayerGoal = if (isChild) 3 else 5,
                    dailyQuranPagesGoal = if (isChild) 1 else 2,
                    dailyZikirGoal = if (isChild) 15 else 33
                )
            )
        }
    }

    fun deleteFamilyProfile(profile: FamilyProfileEntity) {
        viewModelScope.launch { proDao.deleteFamilyProfile(profile) }
    }

    fun upsertFamilyLog(log: FamilyDailyLogEntity) {
        viewModelScope.launch { proDao.upsertFamilyLog(log) }
    }

    // Mukabele
    fun toggleMukabeleCuz(cuz: MukabeleCuzEntity) {
        viewModelScope.launch {
            proDao.upsertMukabeleCuz(
                cuz.copy(
                    completed = !cuz.completed,
                    completedAtMillis = if (!cuz.completed) System.currentTimeMillis() else 0L
                )
            )
        }
    }

    // Places
    fun loadPlaces(lat: Double, lon: Double) {
        viewModelScope.launch {
            _placesLoading.value = true
            _mosques.value = runCatching { api.fetchNearbyMosques(lat, lon) }
            _restaurants.value = runCatching { api.fetchNearbyRestaurants(lat, lon) }
            _placesLoading.value = false
        }
    }

    fun toggleFavoritePlace(place: SavedPlaceFavoriteEntity, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) proDao.deleteFavoritePlace(place) else proDao.upsertFavoritePlace(place)
        }
    }

    // Voice Dua Logs
    fun saveVoiceDuaLog(text: String, lang: String) {
        viewModelScope.launch { proDao.insertVoiceDuaLog(VoiceDuaLogEntity(text = text, languageCode = lang)) }
    }

    fun deleteVoiceDuaLog(log: VoiceDuaLogEntity) {
        viewModelScope.launch { proDao.deleteVoiceDuaLog(log) }
    }
}
