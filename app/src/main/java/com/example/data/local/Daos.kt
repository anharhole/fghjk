package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers")
    fun observeAllWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM workers")
    suspend fun getAllWorkersOnce(): List<WorkerEntity>

    @Query("SELECT COUNT(*) FROM workers")
    suspend fun countWorkers(): Int

    @Query("SELECT * FROM workers WHERE id = :id LIMIT 1")
    suspend fun getWorkerById(id: String): WorkerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(workers: List<WorkerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(worker: WorkerEntity)

    @Query("DELETE FROM workers WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAtMillis DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE bookingRef = :ref COLLATE NOCASE LIMIT 1")
    suspend fun findByReference(ref: String): BookingEntity?

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status, customerApprovedQuotation = :approved, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, approved: Boolean, updatedAt: Long)

    @Query("UPDATE bookings SET customerReview = :review, customerRating = :rating, status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun submitReview(id: String, review: String, rating: Int, status: String, updatedAt: Long)
}

@Dao
interface FavouriteDao {
    @Query("SELECT workerId FROM favourites ORDER BY addedAtMillis DESC")
    fun observeFavouriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavourite(fav: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE workerId = :workerId")
    suspend fun removeFavourite(workerId: String)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAtMillis DESC LIMIT 12")
    fun observeRecentSearches(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

@Dao
interface RecentlyViewedDao {
    @Query("SELECT * FROM recently_viewed ORDER BY viewedAtMillis DESC LIMIT 10")
    fun observeRecentlyViewed(): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertViewed(entry: RecentlyViewedEntity)
}

@Dao
interface KnowledgeArticleDao {
    @Query("SELECT * FROM knowledge_articles ORDER BY lastUpdatedMillis DESC")
    fun observeAllArticles(): Flow<List<KnowledgeArticleEntity>>

    @Query("SELECT * FROM knowledge_articles")
    suspend fun getAllArticlesOnce(): List<KnowledgeArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticle(article: KnowledgeArticleEntity)

    @Query("DELETE FROM knowledge_articles WHERE id = :id")
    suspend fun deleteArticle(id: String)
}

