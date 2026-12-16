package com.ezanvakti.app.data.repository

import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class QuranRepository(
    private val dao: QuranDao,
    private val api: ApiService
) {
    fun observeFavorites(): Flow<List<FavoriteVerseEntity>> = dao.observeFavorites()
    fun observeHistory(): Flow<List<ReadingHistoryEntity>> = dao.observeHistory()

    suspend fun getSurahVerses(surahNumber: Int, mealId: String): Result<List<QuranVerseCacheEntity>> {
        val cached = dao.getSurahVerses(surahNumber, mealId)
        if (cached.isNotEmpty()) return Result.success(cached)

        return try {
            val remote = api.fetchSurahWithTranslation(surahNumber, mealId)
            dao.insertVerses(remote)
            Result.success(remote)
        } catch (e: Exception) {
            val fallback = StaticIslamicData.offlineFallbackVerses(surahNumber)
            if (fallback.isNotEmpty()) {
                Result.success(fallback)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun searchVerses(query: String): List<QuranVerseCacheEntity> =
        dao.searchCachedVerses(query)

    suspend fun toggleFavorite(verse: QuranVerseCacheEntity, surahName: String, currentlyFav: Boolean) {
        if (currentlyFav) {
            dao.removeFavorite(verse.surahNumber, verse.ayahNumber)
        } else {
            dao.upsertFavorite(
                FavoriteVerseEntity(
                    surahNumber = verse.surahNumber,
                    ayahNumber = verse.ayahNumber,
                    surahName = surahName,
                    arabicText = verse.arabicText,
                    turkishText = verse.turkishText,
                    isBookmark = false
                )
            )
        }
    }

    suspend fun markBookmark(verse: QuranVerseCacheEntity, surahName: String) {
        dao.upsertFavorite(
            FavoriteVerseEntity(
                surahNumber = verse.surahNumber,
                ayahNumber = verse.ayahNumber,
                surahName = surahName,
                arabicText = verse.arabicText,
                turkishText = verse.turkishText,
                isBookmark = true
            )
        )
    }

    suspend fun recordReading(surahNumber: Int, surahName: String, ayahNumber: Int) {
        dao.insertHistory(
            ReadingHistoryEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber
            )
        )
    }
}
