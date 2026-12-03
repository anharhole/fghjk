package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkerEntity::class,
        BookingEntity::class,
        FavouriteEntity::class,
        SearchHistoryEntity::class,
        RecentlyViewedEntity::class,
        KnowledgeArticleEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KeraLocalDatabase : RoomDatabase() {
    abstract fun workerDao(): WorkerDao
    abstract fun bookingDao(): BookingDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
    abstract fun knowledgeArticleDao(): KnowledgeArticleDao

    companion object {
        @Volatile
        private var INSTANCE: KeraLocalDatabase? = null

        fun getInstance(context: Context): KeraLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KeraLocalDatabase::class.java,
                    "kera_local_marketplace.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
