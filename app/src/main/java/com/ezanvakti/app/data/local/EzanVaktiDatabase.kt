package com.ezanvakti.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PrayerTimesCacheEntity::class,
        SavedCityEntity::class,
        QuranVerseCacheEntity::class,
        FavoriteVerseEntity::class,
        ReadingHistoryEntity::class,
        ZikirItemEntity::class,
        ZikirRecordEntity::class,
        AmelRecordEntity::class,
        ReminderEntity::class,
        FavoriteDuaEntity::class,
        FavoriteEsmaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EzanVaktiDatabase : RoomDatabase() {
    abstract fun prayerTimesDao(): PrayerTimesDao
    abstract fun quranDao(): QuranDao
    abstract fun worshipDao(): WorshipDao

    companion object {
        @Volatile
        private var INSTANCE: EzanVaktiDatabase? = null

        fun getInstance(context: Context): EzanVaktiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EzanVaktiDatabase::class.java,
                    "ezan_vakti.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.worshipDao().insertZikirItems(StaticIslamicData.defaultZikirs)
                                database.prayerTimesDao().saveCity(
                                    SavedCityEntity("İstanbul-Fatih", "İstanbul", "Fatih", 41.0082, 28.9784)
                                )
                                StaticIslamicData.defaultReminders.forEach {
                                    database.worshipDao().upsertReminder(it)
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
