package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KeraLocalDatabase
import com.example.data.local.MarketplaceRepository
import com.example.data.local.WorkerSeedCatalog
import com.example.data.local.WorkerSeedCatalogExtra
import com.example.data.search.SearchEngine
import com.example.data.search.SearchFilterState
import com.example.model.BookingStatus
import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.KeralaDistrict
import com.example.model.KeralaLocations
import com.example.model.LocationSource
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerSortOption
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeraLocalMarketplaceTest {

    private lateinit var db: KeraLocalDatabase
    private lateinit var repository: MarketplaceRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, KeraLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MarketplaceRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `seed catalog has unique profiles covering all 14 Kerala districts and 8 categories`() {
        val allWorkers = WorkerSeedCatalog.initialWorkers + WorkerSeedCatalogExtra.additionalWorkers
        assertTrue("Expected rich catalog of workers", allWorkers.size >= 55)

        val uniqueIds = allWorkers.map { it.id }.toSet()
        assertEquals("Every worker ID must be unique", allWorkers.size, uniqueIds.size)

        val uniqueNames = allWorkers.map { it.name.trim().lowercase() }.toSet()
        assertEquals("Every worker name must be unique", allWorkers.size, uniqueNames.size)

        val uniqueSeeds = allWorkers.map { it.avatarSeed }.toSet()
        assertEquals("Every worker avatarSeed must be unique", allWorkers.size, uniqueSeeds.size)

        assertEquals(14, allWorkers.map { it.district }.toSet().size)
        assertEquals(ServiceCategoryGroup.entries.size, allWorkers.map { it.categoryGroup }.toSet().size)

        allWorkers.forEach { w ->
            assertTrue("Worker ${w.name} must have valid Kerala coordinates", KeralaLocations.isWithinKeralaBounds(w.latitude, w.longitude))
            assertTrue("Worker ${w.name} must have positive price", w.startingPriceInr > 0)
            assertTrue("Worker ${w.name} must be marked as demo", w.isDemoProfile)
        }
    }

    @Test
    fun `search engine filters by radius, updates on location change, sorts by distance, and autocorrects`() {
        val allWorkers = WorkerSeedCatalog.initialWorkers + WorkerSeedCatalogExtra.additionalWorkers
        val edappally = KeralaLocations.defaultCustomerLocation

        // 1. Search electrician near Edappally within 10 km
        val electricianResults = SearchEngine.searchWorkers(
            allWorkers = allWorkers,
            customerLocation = edappally,
            radiusKm = 10,
            filters = SearchFilterState(query = "electrician", sortOption = WorkerSortOption.NEAREST)
        )
        assertTrue(electricianResults.workers.isNotEmpty())
        assertTrue(electricianResults.workers.all { it.distanceKm <= 10.0 })
        // Verify strictly ascending distance
        val distances = electricianResults.workers.map { it.distanceKm }
        assertEquals(distances.sorted(), distances)

        // 2. Switch customer location to Munnar (Idukki) and confirm distances recalculate accurately
        val munnarLoc = KeralaLocations.allLocalities.first { it.name == "Munnar" }
        val munnarCustomer = CustomerLocation(
            label = "Munnar, Idukki",
            locality = munnarLoc.name,
            district = KeralaDistrict.IDUKKI.displayName,
            pinCode = munnarLoc.pinCode,
            latitude = munnarLoc.latitude,
            longitude = munnarLoc.longitude,
            source = LocationSource.DEMO_SIMULATOR
        )
        val munnarResults = SearchEngine.searchWorkers(
            allWorkers = allWorkers,
            customerLocation = munnarCustomer,
            radiusKm = 15,
            filters = SearchFilterState(sortOption = WorkerSortOption.NEAREST)
        )
        assertTrue(munnarResults.workers.isNotEmpty())
        assertTrue(munnarResults.workers.any { it.worker.locality == "Munnar" })
        assertTrue(munnarResults.workers.all { it.distanceKm <= 15.0 })

        // 3. Verify Haversine calculation sanity between Kochi and Thiruvananthapuram (~170-200 km)
        val tvm = KeralaLocations.allLocalities.first { it.name == "Pattom" }
        val kochiToTvm = HaversineDistance.distanceKm(edappally.latitude, edappally.longitude, tvm.latitude, tvm.longitude)
        assertTrue("Expected Kochi to TVM distance ~180 km, was $kochiToTvm", kochiToTvm in 160.0..205.0)

        // 4. Synonym alias matches Electricians directly, and un-aliased typo triggers Levenshtein autocorrect
        val aliasBundle = SearchEngine.searchWorkers(
            allWorkers = allWorkers,
            customerLocation = edappally,
            radiusKm = 10,
            filters = SearchFilterState(query = "electrition")
        )
        assertTrue(aliasBundle.workers.isNotEmpty())

        val typoBundle = SearchEngine.searchWorkers(
            allWorkers = allWorkers,
            customerLocation = edappally,
            radiusKm = 10,
            filters = SearchFilterState(query = "plumbrs")
        )
        assertEquals("Plumbers", typoBundle.correctedSuggestion)
    }

    @Test
    fun `guest booking creation, PIN verification, status simulation, and DB health check work end-to-end`() = runTest {
        repository.ensureSeeded()
        val health = repository.runDatabaseHealthCheck()
        assertTrue(health.totalWorkers >= 55)
        assertTrue(health.duplicateNamesOrIds.isEmpty())
        assertTrue(health.duplicatePhotoUris.isEmpty())
        assertTrue(health.missingOrInvalidCoordinates.isEmpty())
        assertTrue(health.invalidPrices.isEmpty())
        assertEquals(14, health.districtsCovered)
        assertEquals(8, health.categoriesCovered)

        val worker = repository.getAllWorkersOnce().first()
        val created = repository.createBooking(
            serviceName = "Electricians",
            categoryName = worker.categoryGroup.title,
            primaryWorker = worker,
            additionalWorkers = emptyList(),
            problemDescription = "Main MCB tripping repeatedly in kitchen",
            attachmentUri = null,
            locality = "Edappally",
            district = "Ernakulam",
            preferredDate = "Today",
            preferredTime = "10:00 AM – 12:00 PM",
            budgetInr = 450,
            urgentRequest = false
        )

        assertTrue(created.bookingRef.startsWith("KL-2026-"))
        assertEquals(4, created.verificationCode.length)
        assertEquals(BookingStatus.REQUEST_SUBMITTED, created.parsedStatus())

        // Verify correct PIN succeeds & wrong PIN fails
        assertNotNull(repository.findBookingByReference(created.bookingRef, created.verificationCode))
        assertNull(repository.findBookingByReference(created.bookingRef, "0000"))

        // Advance booking status and review
        repository.advanceBookingStatus(created.id, BookingStatus.PROVIDER_ACCEPTED, approved = false)
        val updated = repository.getBookingById(created.id)
        assertEquals(BookingStatus.PROVIDER_ACCEPTED, updated?.parsedStatus())

        repository.submitBookingReview(created.id, "Prompt and tidy demo service!", 5)
        val completed = repository.getBookingById(created.id)
        assertEquals(BookingStatus.COMPLETED, completed?.parsedStatus())
        assertEquals(5, completed?.customerRating)
        assertFalse(completed?.customerReview.isNullOrBlank())
    }
}
