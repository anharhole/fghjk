package com.example.data.search

import com.example.model.AvailabilityStatus
import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.KeralaLocations
import com.example.model.ServiceCatalog
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile
import com.example.model.WorkerSortOption
import com.example.model.WorkerWithDistance
import kotlin.math.min

data class SearchFilterState(
    val query: String = "",
    val categoryGroup: ServiceCategoryGroup? = null,
    val subcategory: String? = null,
    val districtFilter: String? = null,
    val maxPriceInr: Int? = null,
    val availabilityFilter: AvailabilityStatus? = null,
    val minRating: Double = 0.0,
    val sortOption: WorkerSortOption = WorkerSortOption.NEAREST,
    val emergencyOnly: Boolean = false
)

data class SearchResultsBundle(
    val workers: List<WorkerWithDistance>,
    val correctedSuggestion: String? = null,
    val autocompleteSuggestions: List<String> = emptyList()
)

object SearchEngine {

    private val synonymAliases = mapOf(
        "electrition" to "Electricians",
        "eletrician" to "Electricians",
        "current" to "Electricians",
        "wiring" to "Electricians",
        "plumer" to "Plumbers",
        "plumbing" to "Plumbers",
        "pipe" to "Plumbers",
        "carpenter" to "Carpenters",
        "carpntr" to "Carpenters",
        "carpentor" to "Carpenters",
        "ac" to "AC Repair",
        "ac repar" to "AC Repair",
        "air conditioner" to "AC Servicing",
        "fridge" to "Refrigerator Repair",
        "refrigrator" to "Refrigerator Repair",
        "refrigrator repair" to "Refrigerator Repair",
        "washing machine" to "Washing Machine Repair",
        "washin machine" to "Washing Machine Repair",
        "washer" to "Washing Machine Repair",
        "tv" to "Television Repair",
        "paint" to "Painters",
        "painting" to "Painters",
        "paintr" to "Painters",
        "clean" to "House Cleaning",
        "cleaning" to "Deep Cleaning",
        "pest controll" to "Pest Control",
        "hom clening" to "House Cleaning",
        "mechenic" to "Car Mechanics",
        "fix my fan" to "Electricians",
        "water leaking" to "Plumbers",
        "ac not cooling" to "AC Repair",
        "paint house" to "Painters",
        "washing machine stopped" to "Washing Machine Repair",
        "clean home" to "Deep Cleaning",
        "mason" to "Masons",
        "driver" to "Local Drivers",
        "salon" to "Home Salon Services",
        "makeup" to "Makeup Artists",
        "mehendi" to "Mehendi Artists",
        "photo" to "Photographers",
        "tutor" to "Home Tutors",
        "tuition" to "Home Tutors",
        "laundry" to "Laundry",
        "tailor" to "Tailoring",
        "cochin" to "Edappally",
        "kochi" to "Edappally",
        "trivandrum" to "Pattom",
        "calicut" to "Mavoor Road",
        "alleppey" to "Mullakkal",
        "trichur" to "Swaraj Round",
        "quilon" to "Chinnakada"
    )

    private val searchableTerms: List<String> by lazy {
        (ServiceCatalog.allSubcategories.map { it.name } +
            ServiceCategoryGroup.entries.map { it.title } +
            KeralaLocations.allLocalities.map { it.name } +
            KeralaLocations.allLocalities.map { it.district.displayName })
            .distinct()
    }

    fun autocomplete(query: String): List<String> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) {
            return listOf("Electricians", "Plumbers", "AC Repair", "House Cleaning", "Carpenters", "Local Drivers")
        }
        val direct = searchableTerms.filter { it.lowercase().contains(trimmed) }.take(6)
        if (direct.isNotEmpty()) return direct
        val alias = synonymAliases.entries.firstOrNull { it.key.contains(trimmed) }?.value
        return listOfNotNull(alias)
    }

    fun suggestCorrection(query: String): String? {
        val q = query.trim().lowercase()
        if (q.length < 3) return null
        synonymAliases[q]?.let { mapped ->
            if (!mapped.equals(query.trim(), ignoreCase = true)) return mapped
        }
        val exact = searchableTerms.any { it.lowercase() == q || it.lowercase().contains(q) }
        if (exact) return null

        var bestTerm: String? = null
        var bestDist = Int.MAX_VALUE
        for (term in searchableTerms) {
            val d = levenshtein(q, term.lowercase())
            val maxAllowed = if (term.length <= 6) 2 else 3
            if (d <= maxAllowed && d < bestDist) {
                bestDist = d
                bestTerm = term
            }
        }
        return bestTerm
    }

    fun searchWorkers(
        allWorkers: List<WorkerProfile>,
        customerLocation: CustomerLocation,
        radiusKm: Int,
        filters: SearchFilterState
    ): SearchResultsBundle {
        val rawQuery = filters.query.trim()
        val normalizedQuery = rawQuery.lowercase()

        // 1. Compute real Haversine distance for every worker from customerLocation
        val withDistances = allWorkers.map { worker ->
            val km = HaversineDistance.distanceKm(
                customerLocation.latitude,
                customerLocation.longitude,
                worker.latitude,
                worker.longitude
            )
            WorkerWithDistance(worker, km)
        }

        // 2. Enforce exact mathematical radius filter (never show outside radius as nearby)
        val withinRadius = withDistances.filter { it.distanceKm <= radiusKm.toDouble() }

        // 3. Apply query & attribute filters
        val matching = withinRadius.filter { (w, _) ->
            val matchesCategory = filters.categoryGroup == null || w.categoryGroup == filters.categoryGroup
            val matchesSubcategory = filters.subcategory == null ||
                w.subcategories.any { it.equals(filters.subcategory, ignoreCase = true) }
            val matchesDistrict = filters.districtFilter == null ||
                w.district.displayName.equals(filters.districtFilter, ignoreCase = true)
            val matchesPrice = filters.maxPriceInr == null || w.startingPriceInr <= filters.maxPriceInr
            val matchesAvail = filters.availabilityFilter == null || w.availability == filters.availabilityFilter
            val matchesRating = w.sampleRating >= filters.minRating
            val matchesEmergency = !filters.emergencyOnly || w.isEmergencyEligible
            val matchesQuery = normalizedQuery.isBlank() || matchesWorkerQuery(w, normalizedQuery)

            matchesCategory && matchesSubcategory && matchesDistrict &&
                matchesPrice && matchesAvail && matchesRating && matchesEmergency && matchesQuery
        }

        // 4. Sort accurately (distance-first for NEAREST so faraway workers never precede nearby ones)
        val sorted = when (filters.sortOption) {
            WorkerSortOption.NEAREST -> matching.sortedWith(
                compareBy<WorkerWithDistance> { it.distanceKm }
                    .thenBy { it.worker.startingPriceInr }
            )
            WorkerSortOption.LOWEST_PRICE -> matching.sortedWith(
                compareBy<WorkerWithDistance> { it.worker.startingPriceInr }
                    .thenBy { it.distanceKm }
            )
            WorkerSortOption.HIGHEST_RATING -> matching.sortedWith(
                compareByDescending<WorkerWithDistance> { it.worker.sampleRating }
                    .thenBy { it.distanceKm }
            )
            WorkerSortOption.MOST_EXPERIENCED -> matching.sortedWith(
                compareByDescending<WorkerWithDistance> { it.worker.experienceYears }
                    .thenBy { it.distanceKm }
            )
            WorkerSortOption.EARLIEST_AVAILABILITY -> matching.sortedWith(
                compareBy<WorkerWithDistance> { it.worker.availability.priorityOrder }
                    .thenBy { it.distanceKm }
            )
        }

        val correction = if (sorted.isEmpty() && rawQuery.isNotBlank()) suggestCorrection(rawQuery) else null

        return SearchResultsBundle(
            workers = sorted,
            correctedSuggestion = correction,
            autocompleteSuggestions = autocomplete(rawQuery)
        )
    }

    private fun matchesWorkerQuery(worker: WorkerProfile, query: String): Boolean {
        val tokens = query.split(Regex("\\s+")).filter { it.length >= 2 }
        if (tokens.isEmpty()) return true

        val haystack = buildString {
            append(worker.name).append(' ')
            append(worker.profession).append(' ')
            append(worker.categoryGroup.title).append(' ')
            append(worker.subcategories.joinToString(" ")).append(' ')
            append(worker.specialisations.joinToString(" ")).append(' ')
            append(worker.servicesOffered.joinToString(" ")).append(' ')
            append(worker.locality).append(' ')
            append(worker.district.displayName).append(' ')
            append(worker.pinCode).append(' ')
            append(worker.description)
        }.lowercase()

        // Also match catalog keywords for the worker's subcategories
        val catalogKeywords = ServiceCatalog.allSubcategories
            .filter { sub -> worker.subcategories.any { it.equals(sub.name, ignoreCase = true) } }
            .flatMap { it.keywords }
            .joinToString(" ")
            .lowercase()

        val fullText = "$haystack $catalogKeywords"

        return tokens.all { token ->
            val mapped = synonymAliases[token]?.lowercase()
            fullText.contains(token) || (mapped != null && fullText.contains(mapped))
        }
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}
