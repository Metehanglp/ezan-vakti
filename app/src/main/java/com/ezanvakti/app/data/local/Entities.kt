package com.ezanvakti.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times_cache", primaryKeys = ["cityKey", "dateIso"])
data class PrayerTimesCacheEntity(
    val cityKey: String,
    val dateIso: String,
    val imsak: String,
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String,
    val source: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
    @PrimaryKey val cityKey: String,
    val cityName: String,
    val districtName: String,
    val latitude: Double,
    val longitude: Double,
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_verses_cache", primaryKeys = ["surahNumber", "ayahNumber", "mealId"])
data class QuranVerseCacheEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val mealId: String,
    val arabicText: String,
    val turkishText: String,
    val juzNumber: Int,
    val pageNumber: Int
)

@Entity(tableName = "favorite_verses", primaryKeys = ["surahNumber", "ayahNumber"])
data class FavoriteVerseEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicText: String,
    val turkishText: String,
    val isBookmark: Boolean = false,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val readAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "zikir_items")
data class ZikirItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val arabicText: String,
    val meaning: String,
    val defaultTarget: Int = 33,
    val isCustom: Boolean = false
)

@Entity(tableName = "zikir_records")
data class ZikirRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val zikirTitle: String,
    val count: Int,
    val dateIso: String,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "amel_records")
data class AmelRecordEntity(
    @PrimaryKey val dateIso: String,
    val sabahDone: Boolean = false,
    val ogleDone: Boolean = false,
    val ikindiDone: Boolean = false,
    val aksamDone: Boolean = false,
    val yatsiDone: Boolean = false,
    val quranPagesRead: Int = 0,
    val zikirCount: Int = 0,
    val fastingDone: Boolean = false,
    val dailyNote: String = ""
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val hour: Int,
    val minute: Int,
    val daysMask: String = "1,2,3,4,5,6,7", // 1=Pzt..7=Paz
    val enabled: Boolean = true
)

@Entity(tableName = "favorite_duas")
data class FavoriteDuaEntity(
    @PrimaryKey val duaId: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val meaning: String
)

@Entity(tableName = "favorite_esma")
data class FavoriteEsmaEntity(
    @PrimaryKey val number: Int
)
