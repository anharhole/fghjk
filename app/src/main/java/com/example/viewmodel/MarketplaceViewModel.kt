package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MarketplaceRepository
import com.example.data.local.RecentlyViewedEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.location.GpsResult
import com.example.data.location.LocationRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.search.SearchEngine
import com.example.data.search.SearchFilterState
import com.example.data.search.SearchResultsBundle
import com.example.model.AvailabilityStatus
import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.KeralaLocality
import com.example.model.LocationSource
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile
import com.example.model.WorkerSortOption
import com.example.model.WorkerWithDistance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MarketplaceUiState {
    data object Loading : MarketplaceUiState
    data class Success(val data: MarketplaceSnapshot) : MarketplaceUiState
    data class Error(val message: String) : MarketplaceUiState
}

data class MarketplaceSnapshot(
    val customerLocation: CustomerLocation,
    val radiusKm: Int,
    val allWorkersCount: Int,
    val nearbyWorkers: List<WorkerWithDistance>,
    val recommendedWorkers: List<WorkerWithDistance>,
    val affordableWorkers: List<WorkerWithDistance>,
    val localTalentWorkers: List<WorkerWithDistance>,
    val recentlyViewedWorkers: List<WorkerWithDistance>,
    val favouriteWorkers: List<WorkerWithDistance>,
    val favouriteIds: Set<String>,
    val searchResults: SearchResultsBundle,
    val recentSearches: List<SearchHistoryEntity>,
    val compareWorkers: List<WorkerWithDistance>
)

data class AppNotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val isRead: Boolean = false
)

class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    private val prefs: UserPreferencesRepository,
    private val locationRepo: LocationRepository
) : ViewModel() {

    private val _searchFilters = MutableStateFlow(SearchFilterState())
    val searchFilters: StateFlow<SearchFilterState> = _searchFilters.asStateFlow()

    private val _compareIds = MutableStateFlow<List<String>>(emptyList())
    val compareIds: StateFlow<List<String>> = _compareIds.asStateFlow()

    private val _gpsLoading = MutableStateFlow(false)
    val gpsLoading: StateFlow<Boolean> = _gpsLoading.asStateFlow()

    private val _gpsMessage = MutableStateFlow<String?>(null)
    val gpsMessage: StateFlow<String?> = _gpsMessage.asStateFlow()

    private val _retryTrigger = MutableStateFlow(0)

    private val _notifications = MutableStateFlow(
        listOf(
            AppNotificationItem(
                id = "n1",
                title = "Welcome to KERA LOCAL",
                body = "Explore nearby professionals across all 14 Kerala districts. Demo profiles are clearly marked.",
                timestampLabel = "Just now"
            ),
            AppNotificationItem(
                id = "n2",
                title = "Transparent ₹ Pricing",
                body = "Basic home visits start from ₹199 in demo mode with zero hidden charges.",
                timestampLabel = "Today"
            )
        )
    )
    val notifications: StateFlow<List<AppNotificationItem>> = _notifications.asStateFlow()

    val accessibilityMode: StateFlow<Boolean> = prefs.accessibilityMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val notificationsEnabled: StateFlow<Boolean> = prefs.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val uiState: StateFlow<MarketplaceUiState> = combine(
        repository.observeAllWorkers(),
        prefs.customerLocation,
        prefs.radiusKm,
        _searchFilters,
        repository.observeFavouriteIds(),
        repository.observeRecentSearches(),
        repository.observeRecentlyViewed(),
        _compareIds,
        _retryTrigger
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val workers = values[0] as List<WorkerProfile>
        val loc = values[1] as CustomerLocation
        val radius = values[2] as Int
        val filters = values[3] as SearchFilterState
        @Suppress("UNCHECKED_CAST")
        val favIds = values[4] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val recentSearches = values[5] as List<SearchHistoryEntity>
        @Suppress("UNCHECKED_CAST")
        val recentlyViewed = values[6] as List<RecentlyViewedEntity>
        @Suppress("UNCHECKED_CAST")
        val compIds = values[7] as List<String>

        val allWithDistance = workers.map { w ->
            WorkerWithDistance(
                worker = w,
                distanceKm = HaversineDistance.distanceKm(loc.latitude, loc.longitude, w.latitude, w.longitude)
            )
        }

        val withinRadius = allWithDistance
            .filter { it.distanceKm <= radius.toDouble() }
            .sortedBy { it.distanceKm }

        // Smart Service Matching: score by proximity + availability + sample rating + affordability
        val recommended = withinRadius.sortedByDescending { (w, dist) ->
            val distScore = (radius - dist).coerceAtLeast(0.0) / radius.coerceAtLeast(1)
            val availScore = if (w.availability == AvailabilityStatus.AVAILABLE_TODAY) 1.0 else 0.4
            val ratingScore = w.sampleRating / 5.0
            distScore * 0.45 + availScore * 0.30 + ratingScore * 0.25
        }.take(8)

        val affordable = withinRadius
            .sortedWith(compareBy<WorkerWithDistance> { it.worker.startingPriceInr }.thenBy { it.distanceKm })
            .take(8)

        val localTalent = allWithDistance
            .filter { it.worker.isLocalTalentFeatured }
            .sortedBy { it.distanceKm }

        val viewedMap = recentlyViewed.associateBy { it.workerId }
        val recentlyViewedWorkers = allWithDistance
            .filter { viewedMap.containsKey(it.worker.id) }
            .sortedByDescending { viewedMap[it.worker.id]?.viewedAtMillis ?: 0L }

        val favouriteWorkers = allWithDistance
            .filter { favIds.contains(it.worker.id) }
            .sortedBy { it.distanceKm }

        val compareWorkers = allWithDistance
            .filter { compIds.contains(it.worker.id) }
            .sortedBy { it.distanceKm }

        val searchBundle = SearchEngine.searchWorkers(workers, loc, radius, filters)

        MarketplaceUiState.Success(
            MarketplaceSnapshot(
                customerLocation = loc,
                radiusKm = radius,
                allWorkersCount = workers.size,
                nearbyWorkers = withinRadius,
                recommendedWorkers = recommended,
                affordableWorkers = affordable,
                localTalentWorkers = localTalent,
                recentlyViewedWorkers = recentlyViewedWorkers,
                favouriteWorkers = favouriteWorkers,
                favouriteIds = favIds,
                searchResults = searchBundle,
                recentSearches = recentSearches,
                compareWorkers = compareWorkers
            )
        ) as MarketplaceUiState
    }.catch { error ->
        emit(MarketplaceUiState.Error(error.localizedMessage ?: "Failed to load local professionals."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MarketplaceUiState.Loading
    )

    init {
        seedDatabase()
    }

    fun seedDatabase() {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (_: Exception) {
                _retryTrigger.value++
            }
        }
    }

    fun retryLoad() {
        _retryTrigger.value++
        seedDatabase()
    }

    fun refreshGpsLocation() {
        viewModelScope.launch {
            _gpsLoading.value = true
            _gpsMessage.value = null
            when (val res = locationRepo.fetchCurrentGpsLocation()) {
                is GpsResult.Success -> {
                    prefs.setCustomerLocation(res.location)
                    _gpsMessage.value = "Updated to live GPS: ${res.location.label}"
                }
                is GpsResult.Failure -> {
                    _gpsMessage.value = res.message
                }
            }
            _gpsLoading.value = false
        }
    }

    fun clearGpsMessage() {
        _gpsMessage.value = null
    }

    fun selectManualLocality(locality: KeralaLocality, isSimulator: Boolean = false) {
        viewModelScope.launch {
            prefs.setCustomerLocation(
                CustomerLocation(
                    label = "${locality.name}, ${locality.district.displayName}",
                    locality = locality.name,
                    district = locality.district.displayName,
                    pinCode = locality.pinCode,
                    latitude = locality.latitude,
                    longitude = locality.longitude,
                    source = if (isSimulator) LocationSource.DEMO_SIMULATOR else LocationSource.MANUAL
                )
            )
        }
    }

    fun setRadiusKm(km: Int) {
        viewModelScope.launch {
            prefs.setRadiusKm(km)
        }
    }

    fun setAccessibilityMode(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAccessibilityMode(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchFilters.value = _searchFilters.value.copy(query = query)
    }

    fun submitSearch(query: String) {
        _searchFilters.value = _searchFilters.value.copy(query = query)
        viewModelScope.launch {
            val state = uiState.value
            val count = (state as? MarketplaceUiState.Success)?.data?.searchResults?.workers?.size ?: 0
            repository.recordSearch(query, count)
        }
    }

    fun clearSearchFilters() {
        _searchFilters.value = SearchFilterState()
    }

    fun updateFilters(transform: (SearchFilterState) -> SearchFilterState) {
        _searchFilters.value = transform(_searchFilters.value)
    }

    fun setCategoryFilter(group: ServiceCategoryGroup?, subcategory: String? = null) {
        _searchFilters.value = _searchFilters.value.copy(
            categoryGroup = group,
            subcategory = subcategory
        )
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun toggleFavourite(worker: WorkerProfile, currentlyFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavourite(worker.id, currentlyFav)
        }
    }

    fun toggleCompareWorker(workerId: String) {
        val current = _compareIds.value
        _compareIds.value = if (current.contains(workerId)) {
            current - workerId
        } else {
            (current + workerId).takeLast(4)
        }
    }

    fun clearCompare() {
        _compareIds.value = emptyList()
    }

    fun recordWorkerViewed(worker: WorkerProfile) {
        viewModelScope.launch {
            repository.recordWorkerViewed(worker)
        }
    }

    fun addNotification(title: String, body: String) {
        val newItem = AppNotificationItem(
            id = "n_${System.currentTimeMillis()}",
            title = title,
            body = body,
            timestampLabel = "Just now",
            isRead = false
        )
        _notifications.value = listOf(newItem) + _notifications.value
    }

    fun upsertWorker(worker: WorkerProfile) {
        viewModelScope.launch {
            repository.upsertWorker(worker)
        }
    }

    fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }
}
