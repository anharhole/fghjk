package com.example.data.local

import com.example.model.BookingStatus
import com.example.model.KeralaLocations
import com.example.model.WorkerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

data class DatabaseHealthReport(
    val totalWorkers: Int,
    val duplicatePhotoUris: List<String>,
    val duplicateNamesOrIds: List<String>,
    val missingOrInvalidCoordinates: List<String>,
    val invalidPrices: List<String>,
    val districtsCovered: Int,
    val categoriesCovered: Int
)

class MarketplaceRepository(private val db: KeraLocalDatabase) {

    private val workerDao = db.workerDao()
    private val bookingDao = db.bookingDao()
    private val favouriteDao = db.favouriteDao()
    private val searchHistoryDao = db.searchHistoryDao()
    private val recentlyViewedDao = db.recentlyViewedDao()
    private val knowledgeDao = db.knowledgeArticleDao()

    suspend fun ensureSeeded() {
        val combined = (WorkerSeedCatalog.initialWorkers + WorkerSeedCatalogExtra.additionalWorkers)
            .distinctBy { it.id }
        workerDao.upsertAll(combined.map { WorkerEntity.fromDomain(it) })
        
        if (knowledgeDao.getAllArticlesOnce().isEmpty()) {
            val initialArticles = listOf(
                KnowledgeArticleEntity(
                    id = "kn_1",
                    title = "Kerala Districts and Localities Overview",
                    category = "Kerala Knowledge",
                    content = "KERA LOCAL covers all 14 districts of Kerala from Thiruvananthapuram to Kasaragod, spanning 41 key localities such as Edappally, Kakkanad, Kazhakkoottam, and Mavoor Road.",
                    source = "Kera Local Official Guide",
                    verified = true,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    version = 1
                ),
                KnowledgeArticleEntity(
                    id = "kn_2",
                    title = "Electrical Safety & Emergency Troubleshooting",
                    category = "Safety & Tech",
                    content = "For tripping MCBs or fuse blowouts, turn off main power before inspecting. Never attempt live wire repairs. For gas or electrical hazards, call public emergency 112.",
                    source = "Kerala Electrical Safety Standards",
                    verified = true,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    version = 1
                ),
                KnowledgeArticleEntity(
                    id = "kn_3",
                    title = "Transparent Pricing & Guest Booking Guide",
                    category = "Marketplace Help",
                    content = "Customers can browse, compare, and book demo professionals without creating an account. Guest bookings generate a unique Reference and 4-digit PIN for tracking.",
                    source = "Kera Local Marketplace FAQ",
                    verified = true,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    version = 1
                )
            )
            initialArticles.forEach { knowledgeDao.upsertArticle(it) }
        }
    }

    fun observeAllKnowledgeArticles(): Flow<List<KnowledgeArticleEntity>> = knowledgeDao.observeAllArticles()

    suspend fun upsertKnowledgeArticle(article: KnowledgeArticleEntity) {
        knowledgeDao.upsertArticle(article)
    }

    suspend fun deleteKnowledgeArticle(id: String) {
        knowledgeDao.deleteArticle(id)
    }

    fun observeAllWorkers(): Flow<List<WorkerProfile>> =
        workerDao.observeAllWorkers().map { entities -> entities.map { it.toDomain() } }

    suspend fun getAllWorkersOnce(): List<WorkerProfile> =
        workerDao.getAllWorkersOnce().map { it.toDomain() }

    suspend fun getWorkerById(id: String): WorkerProfile? =
        workerDao.getWorkerById(id)?.toDomain()

    suspend fun upsertWorker(worker: WorkerProfile) {
        workerDao.upsert(WorkerEntity.fromDomain(worker))
    }

    suspend fun deleteWorker(id: String) {
        workerDao.deleteById(id)
    }

    suspend fun resetDemoCatalog() {
        val combined = (WorkerSeedCatalog.initialWorkers + WorkerSeedCatalogExtra.additionalWorkers)
            .distinctBy { it.id }
        workerDao.upsertAll(combined.map { WorkerEntity.fromDomain(it) })
    }

    fun observeAllBookings(): Flow<List<BookingEntity>> = bookingDao.observeAllBookings()

    suspend fun findBookingByReference(ref: String, verificationCode: String): BookingEntity? {
        val cleanedRef = ref.trim()
        val cleanedCode = verificationCode.trim()
        val found = bookingDao.findByReference(cleanedRef) ?: return null
        return if (found.verificationCode == cleanedCode) found else null
    }

    suspend fun getBookingById(id: String): BookingEntity? = bookingDao.getById(id)

    suspend fun createBooking(
        serviceName: String,
        categoryName: String,
        primaryWorker: WorkerProfile,
        additionalWorkers: List<WorkerProfile>,
        problemDescription: String,
        attachmentUri: String?,
        locality: String,
        district: String,
        preferredDate: String,
        preferredTime: String,
        budgetInr: Int,
        urgentRequest: Boolean
    ): BookingEntity {
        val now = System.currentTimeMillis()
        val pin = Random.nextInt(1000, 9999).toString()
        val refSuffix = Random.nextInt(1000, 9999)
        val prefix = if (urgentRequest) "KL-URG" else "KL-2026"
        val ref = "$prefix-$refSuffix"
        val breakdown = primaryWorker.priceBreakdown

        val entity = BookingEntity(
            id = "bk_${UUID.randomUUID().toString().take(12)}",
            bookingRef = ref,
            verificationCode = pin,
            serviceName = serviceName,
            categoryName = categoryName,
            workerId = primaryWorker.id,
            workerName = primaryWorker.name,
            additionalWorkerIds = additionalWorkers.joinToString(",") { it.id },
            problemDescription = problemDescription.trim(),
            attachmentUri = attachmentUri,
            locality = locality,
            district = district,
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            budgetInr = budgetInr,
            startingPriceInr = breakdown.startingPriceInr,
            labourChargesInr = breakdown.labourChargesInr,
            materialChargesInr = breakdown.materialChargesInr,
            transportChargesInr = breakdown.transportChargesInr,
            estimatedTotalInr = breakdown.estimatedTotalInr,
            status = BookingStatus.REQUEST_SUBMITTED.name,
            urgentRequest = urgentRequest,
            simulationMode = primaryWorker.isDemoProfile,
            customerApprovedQuotation = false,
            customerReview = null,
            customerRating = null,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        bookingDao.upsert(entity)
        return entity
    }

    suspend fun advanceBookingStatus(bookingId: String, nextStatus: BookingStatus, approved: Boolean = false) {
        bookingDao.updateStatus(
            id = bookingId,
            status = nextStatus.name,
            approved = approved,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun submitBookingReview(bookingId: String, review: String, rating: Int) {
        bookingDao.submitReview(
            id = bookingId,
            review = review.trim(),
            rating = rating.coerceIn(1, 5),
            status = BookingStatus.COMPLETED.name,
            updatedAt = System.currentTimeMillis()
        )
    }

    fun observeFavouriteIds(): Flow<Set<String>> =
        favouriteDao.observeFavouriteIds().map { it.toSet() }

    suspend fun toggleFavourite(workerId: String, currentlyFavourite: Boolean) {
        if (currentlyFavourite) {
            favouriteDao.removeFavourite(workerId)
        } else {
            favouriteDao.addFavourite(FavouriteEntity(workerId, System.currentTimeMillis()))
        }
    }

    fun observeRecentSearches(): Flow<List<SearchHistoryEntity>> = searchHistoryDao.observeRecentSearches()

    suspend fun recordSearch(query: String, resultCount: Int) {
        val cleaned = query.trim()
        if (cleaned.length >= 2) {
            searchHistoryDao.insertSearch(SearchHistoryEntity(cleaned, System.currentTimeMillis(), resultCount))
        }
    }

    suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }

    fun observeRecentlyViewed(): Flow<List<RecentlyViewedEntity>> = recentlyViewedDao.observeRecentlyViewed()

    suspend fun recordWorkerViewed(worker: WorkerProfile) {
        recentlyViewedDao.insertViewed(
            RecentlyViewedEntity(
                workerId = worker.id,
                serviceName = worker.subcategories.firstOrNull() ?: worker.profession,
                viewedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun runDatabaseHealthCheck(): DatabaseHealthReport {
        val workers = getAllWorkersOnce()
        val nonNullPhotos = workers.mapNotNull { it.photoUri?.takeIf { u -> u.isNotBlank() } }
        val dupPhotos = nonNullPhotos.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.toList()

        val dupNames = workers.groupingBy { it.name.trim().lowercase() }.eachCount()
            .filter { it.value > 1 }.keys.toList()
        val dupSeeds = workers.groupingBy { it.avatarSeed }.eachCount()
            .filter { it.value > 1 }.keys.map { "AvatarSeed #$it" }

        val invalidCoords = workers.filter {
            !KeralaLocations.isWithinKeralaBounds(it.latitude, it.longitude) ||
                (it.latitude == 0.0 && it.longitude == 0.0)
        }.map { "${it.name} (${it.id})" }

        val invalidPrices = workers.filter { it.startingPriceInr <= 0 }
            .map { "${it.name} (₹${it.startingPriceInr})" }

        return DatabaseHealthReport(
            totalWorkers = workers.size,
            duplicatePhotoUris = dupPhotos,
            duplicateNamesOrIds = dupNames + dupSeeds,
            missingOrInvalidCoordinates = invalidCoords,
            invalidPrices = invalidPrices,
            districtsCovered = workers.map { it.district }.distinct().size,
            categoriesCovered = workers.map { it.categoryGroup }.distinct().size
        )
    }
}
