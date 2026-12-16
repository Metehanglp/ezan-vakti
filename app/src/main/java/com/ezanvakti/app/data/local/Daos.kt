package com.ezanvakti.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerTimesDao {
    @Query("SELECT * FROM prayer_times_cache WHERE cityKey = :cityKey AND dateIso = :dateIso LIMIT 1")
    suspend fun getForDate(cityKey: String, dateIso: String): PrayerTimesCacheEntity?

    @Query("SELECT * FROM prayer_times_cache WHERE cityKey = :cityKey AND dateIso BETWEEN :startIso AND :endIso ORDER BY dateIso ASC")
    suspend fun getRange(cityKey: String, startIso: String, endIso: String): List<PrayerTimesCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PrayerTimesCacheEntity>)

    @Query("SELECT * FROM saved_cities ORDER BY addedAtMillis DESC")
    fun observeSavedCities(): Flow<List<SavedCityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCity(city: SavedCityEntity)

    @Delete
    suspend fun deleteCity(city: SavedCityEntity)
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_verses_cache WHERE surahNumber = :surah AND mealId = :mealId ORDER BY ayahNumber ASC")
    suspend fun getSurahVerses(surah: Int, mealId: String): List<QuranVerseCacheEntity>

    @Query("SELECT * FROM quran_verses_cache WHERE turkishText LIKE '%' || :query || '%' LIMIT 40")
    suspend fun searchCachedVerses(query: String): List<QuranVerseCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<QuranVerseCacheEntity>)

    @Query("SELECT * FROM favorite_verses ORDER BY savedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteVerseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteVerseEntity)

    @Query("DELETE FROM favorite_verses WHERE surahNumber = :surah AND ayahNumber = :ayah")
    suspend fun removeFavorite(surah: Int, ayah: Int)

    @Query("SELECT * FROM reading_history ORDER BY readAtMillis DESC LIMIT 30")
    fun observeHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert
    suspend fun insertHistory(entry: ReadingHistoryEntity)
}

@Dao
interface WorshipDao {
    @Query("SELECT * FROM zikir_items ORDER BY isCustom ASC, id ASC")
    fun observeZikirItems(): Flow<List<ZikirItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikirItems(items: List<ZikirItemEntity>)

    @Delete
    suspend fun deleteZikirItem(item: ZikirItemEntity)

    @Query("SELECT * FROM zikir_records ORDER BY recordedAtMillis DESC")
    fun observeZikirRecords(): Flow<List<ZikirRecordEntity>>

    @Insert
    suspend fun insertZikirRecord(record: ZikirRecordEntity)

    @Query("SELECT * FROM amel_records WHERE dateIso = :dateIso LIMIT 1")
    fun observeAmelForDate(dateIso: String): Flow<AmelRecordEntity?>

    @Query("SELECT * FROM amel_records ORDER BY dateIso DESC LIMIT 31")
    fun observeRecentAmel(): Flow<List<AmelRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAmel(record: AmelRecordEntity)

    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity): Long

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM favorite_duas")
    fun observeFavoriteDuas(): Flow<List<FavoriteDuaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteDua(dua: FavoriteDuaEntity)

    @Query("DELETE FROM favorite_duas WHERE duaId = :duaId")
    suspend fun removeFavoriteDua(duaId: String)

    @Query("SELECT * FROM favorite_esma")
    fun observeFavoriteEsma(): Flow<List<FavoriteEsmaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteEsma(item: FavoriteEsmaEntity)

    @Query("DELETE FROM favorite_esma WHERE number = :number")
    suspend fun removeFavoriteEsma(number: Int)
}
