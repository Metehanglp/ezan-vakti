package com.ezanvakti.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kaza_debts")
data class KazaDebtEntity(
    @PrimaryKey val prayerName: String, // Sabah, Öğle, İkindi, Akşam, Yatsı
    val totalDebt: Int = 0,
    val completedCount: Int = 0,
    val dailyGoal: Int = 1,
    val weeklyGoal: Int = 7
)

@Entity(tableName = "kaza_logs")
data class KazaLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prayerName: String,
    val count: Int,
    val dateIso: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "memorization_items", primaryKeys = ["surahNumber", "ayahNumber"])
data class MemorizationItemEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val turkishText: String,
    val isMemorized: Boolean = false,
    val repeatCount: Int = 0,
    val targetRepeats: Int = 5,
    val nextReviewEpochDay: Long = 0L,
    val intervalDays: Int = 1
)

@Entity(tableName = "favorite_words")
data class FavoriteWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicWord: String,
    val transliteration: String,
    val turkishMeaning: String,
    val rootInfo: String = ""
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "assistant"
    val content: String,
    val sourceNote: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val difficulty: String,
    val correctCount: Int,
    val totalCount: Int,
    val points: Int,
    val playedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_favorites")
data class HistoryFavoriteEntity(
    @PrimaryKey val itemId: String,
    val title: String,
    val category: String
)

@Entity(tableName = "family_profiles")
data class FamilyProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isChild: Boolean = false,
    val dailyPrayerGoal: Int = 5,
    val dailyQuranPagesGoal: Int = 2,
    val dailyZikirGoal: Int = 33
)

@Entity(tableName = "family_daily_logs", primaryKeys = ["profileId", "dateIso"])
data class FamilyDailyLogEntity(
    val profileId: Long,
    val dateIso: String,
    val prayersDone: Int = 0,
    val quranPages: Int = 0,
    val zikirCount: Int = 0,
    val fasted: Boolean = false
)

@Entity(tableName = "mukabele_cuz")
data class MukabeleCuzEntity(
    @PrimaryKey val cuzNumber: Int,
    val completed: Boolean = false,
    val completedAtMillis: Long = 0L
)

@Entity(tableName = "saved_place_favorites")
data class SavedPlaceFavoriteEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val placeType: String, // "CAMI" or "RESTORAN"
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val halalStatus: String = ""
)

@Entity(tableName = "voice_dua_logs")
data class VoiceDuaLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val languageCode: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
