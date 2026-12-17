package com.ezanvakti.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProDao {
    // Kaza Namazı
    @Query("SELECT * FROM kaza_debts")
    fun observeKazaDebts(): Flow<List<KazaDebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKazaDebt(item: KazaDebtEntity)

    @Query("SELECT * FROM kaza_logs ORDER BY createdAtMillis DESC")
    fun observeKazaLogs(): Flow<List<KazaLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKazaLog(log: KazaLogEntity)

    @Delete
    suspend fun deleteKazaLog(log: KazaLogEntity)

    // Hafızlık / Ezber
    @Query("SELECT * FROM memorization_items ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeMemorizationItems(): Flow<List<MemorizationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemorizationItem(item: MemorizationItemEntity)

    @Delete
    suspend fun deleteMemorizationItem(item: MemorizationItemEntity)

    // Kelime Kelime Favoriler
    @Query("SELECT * FROM favorite_words ORDER BY id DESC")
    fun observeFavoriteWords(): Flow<List<FavoriteWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteWord(word: FavoriteWordEntity)

    @Delete
    suspend fun deleteFavoriteWord(word: FavoriteWordEntity)

    // AI Asistan Sohbet
    @Query("SELECT * FROM ai_chat_messages ORDER BY createdAtMillis ASC")
    fun observeChatMessages(): Flow<List<AiChatMessageEntity>>

    @Insert
    suspend fun insertChatMessage(msg: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearChatMessages()

    // Bilgi Yarışması
    @Query("SELECT * FROM quiz_scores ORDER BY playedAtMillis DESC LIMIT 50")
    fun observeQuizScores(): Flow<List<QuizScoreEntity>>

    @Insert
    suspend fun insertQuizScore(score: QuizScoreEntity)

    // İslam Tarihi Favoriler
    @Query("SELECT * FROM history_favorites")
    fun observeHistoryFavorites(): Flow<List<HistoryFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryFavorite(fav: HistoryFavoriteEntity)

    @Delete
    suspend fun deleteHistoryFavorite(fav: HistoryFavoriteEntity)

    // Aile İbadet Takvimi
    @Query("SELECT * FROM family_profiles ORDER BY id ASC")
    fun observeFamilyProfiles(): Flow<List<FamilyProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyProfile(profile: FamilyProfileEntity): Long

    @Delete
    suspend fun deleteFamilyProfile(profile: FamilyProfileEntity)

    @Query("SELECT * FROM family_daily_logs WHERE dateIso >= :sinceIso ORDER BY dateIso DESC")
    fun observeFamilyLogsSince(sinceIso: String): Flow<List<FamilyDailyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyLog(log: FamilyDailyLogEntity)

    // Mukabele
    @Query("SELECT * FROM mukabele_cuz ORDER BY cuzNumber ASC")
    fun observeMukabele(): Flow<List<MukabeleCuzEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMukabeleCuz(cuz: MukabeleCuzEntity)

    // Favori Camiler ve Restoranlar
    @Query("SELECT * FROM saved_place_favorites ORDER BY name ASC")
    fun observeFavoritePlaces(): Flow<List<SavedPlaceFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavoritePlace(place: SavedPlaceFavoriteEntity)

    @Delete
    suspend fun deleteFavoritePlace(place: SavedPlaceFavoriteEntity)

    // Sesli Dua Kayıtları
    @Query("SELECT * FROM voice_dua_logs ORDER BY createdAtMillis DESC")
    fun observeVoiceDuaLogs(): Flow<List<VoiceDuaLogEntity>>

    @Insert
    suspend fun insertVoiceDuaLog(log: VoiceDuaLogEntity)

    @Delete
    suspend fun deleteVoiceDuaLog(log: VoiceDuaLogEntity)
}
