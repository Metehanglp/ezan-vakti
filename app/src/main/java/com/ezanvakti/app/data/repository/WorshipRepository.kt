package com.ezanvakti.app.data.repository

import com.ezanvakti.app.data.local.*
import kotlinx.coroutines.flow.Flow

class WorshipRepository(private val dao: WorshipDao) {
    fun observeZikirItems(): Flow<List<ZikirItemEntity>> = dao.observeZikirItems()
    fun observeZikirRecords(): Flow<List<ZikirRecordEntity>> = dao.observeZikirRecords()
    fun observeAmelForDate(dateIso: String): Flow<AmelRecordEntity?> = dao.observeAmelForDate(dateIso)
    fun observeRecentAmel(): Flow<List<AmelRecordEntity>> = dao.observeRecentAmel()
    fun observeReminders(): Flow<List<ReminderEntity>> = dao.observeReminders()
    fun observeFavoriteDuas(): Flow<List<FavoriteDuaEntity>> = dao.observeFavoriteDuas()
    fun observeFavoriteEsma(): Flow<List<FavoriteEsmaEntity>> = dao.observeFavoriteEsma()

    suspend fun addCustomZikir(title: String, arabic: String, meaning: String, target: Int) {
        dao.insertZikirItems(
            listOf(
                ZikirItemEntity(
                    title = title,
                    arabicText = arabic,
                    meaning = meaning,
                    defaultTarget = target,
                    isCustom = true
                )
            )
        )
    }

    suspend fun recordZikirCount(title: String, count: Int, dateIso: String) {
        if (count > 0) {
            dao.insertZikirRecord(ZikirRecordEntity(zikirTitle = title, count = count, dateIso = dateIso))
        }
    }

    suspend fun saveAmel(record: AmelRecordEntity) = dao.upsertAmel(record)
    suspend fun saveReminder(reminder: ReminderEntity): Long = dao.upsertReminder(reminder)
    suspend fun deleteReminder(reminder: ReminderEntity) = dao.deleteReminder(reminder)

    suspend fun toggleFavoriteDua(dua: DuaItem, isFav: Boolean) {
        if (isFav) {
            dao.removeFavoriteDua(dua.id)
        } else {
            dao.insertFavoriteDua(
                FavoriteDuaEntity(dua.id, dua.category, dua.title, dua.arabic, dua.transliteration, dua.meaning)
            )
        }
    }

    suspend fun toggleFavoriteEsma(number: Int, isFav: Boolean) {
        if (isFav) dao.removeFavoriteEsma(number) else dao.addFavoriteEsma(FavoriteEsmaEntity(number))
    }
}
