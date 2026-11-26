package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.search.SearchFilterState
import com.example.model.AvailabilityStatus
import com.example.model.HaversineDistance
import com.example.model.KeralaDistrict
import com.example.model.KeralaLocations
import com.example.model.ServiceCatalog
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerSortOption
import com.example.model.WorkerWithDistance
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WorkerCard
import com.example.ui.components.categoryGradient
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.MarketplaceSnapshot
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AllServicesScreen(
    onBack: () -> Unit,
    onOpenCategory: (ServiceCategoryGroup) -> Unit,
    onOpenSubcategorySearch: (ServiceCategoryGroup, String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Kerala Services (57)") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepOceanBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(ServiceCategoryGroup.entries) { group ->
                val subs = ServiceCatalog.subcategoriesFor(group)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(categoryGradient(group)))
                                .clickable { onOpenCategory(group) }
                                .padding(16.dp)
                                .testTag("all_services_group_${group.name}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Icon(categoryIcon(group), contentDescription = group.title, tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(group.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(group.subtitle, style = MaterialTheme.typography.bodySmall, color = MorningMist)
                            }
                            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "From ₹${group.startingFromInr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            subs.forEach { sub ->
                                Surface(
                                    color = MorningMist.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenSubcategorySearch(group, sub.name) }
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "${sub.name} • ₹${sub.illustrativePriceInr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepOceanBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceCategoryScreen(
    group: ServiceCategoryGroup,
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String, String?) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit,
    onExpandRadius: (Int) -> Unit
) {
    var selectedSubcategory by remember(group) { mutableStateOf<String?>(null) }
    val subcategories = remember(group) { ServiceCatalog.subcategoriesFor(group) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(group.title) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepOceanBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is MarketplaceUiState.Loading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading ${group.title}...")
            }
            is MarketplaceUiState.Error -> Box(Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
                EmptyStateView("Error loading category", uiState.message)
            }
            is MarketplaceUiState.Success -> {
                val data = uiState.data
                val filteredWorkers = remember(data.nearbyWorkers, group, selectedSubcategory) {
                    data.nearbyWorkers.filter { item ->
                        val w = item.worker
                        w.categoryGroup == group &&
                            (selectedSubcategory == null || w.subcategories.any { it.equals(selectedSubcategory, ignoreCase = true) })
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(categoryGradient(group)))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(group.subtitle, style = MaterialTheme.typography.bodyMedium, color = MorningMist)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${filteredWorkers.size} demo pros within ${data.radiusKm} km of ${data.customerLocation.locality}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedSubcategory == null,
                                    onClick = { selectedSubcategory = null },
                                    label = { Text("All (${subcategories.size})") }
                                )
                            }
                            items(subcategories) { sub ->
                                FilterChip(
                                    selected = selectedSubcategory == sub.name,
                                    onClick = {
                                        selectedSubcategory = if (selectedSubcategory == sub.name) null else sub.name
                                    },
                                    label = { Text("${sub.name} (₹${sub.illustrativePriceInr})") }
                                )
                            }
                        }
                    }

                    if (filteredWorkers.isEmpty()) {
                        item {
                            val nextRadius = KeralaLocations.supportedRadiiKm.firstOrNull { it > data.radiusKm } ?: 50
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                EmptyStateView(
                                    title = "No ${selectedSubcategory ?: group.title} pros within ${data.radiusKm} km",
                                    subtitle = "Expand your radius or pick another Kerala town to view more demo professionals.",
                                    actionLabel = if (data.radiusKm < 50) "Expand Radius to $nextRadius km" else "Show All Subcategories",
                                    onActionClick = {
                                        if (data.radiusKm < 50) onExpandRadius(nextRadius) else selectedSubcategory = null
                                    }
                                )
                            }
                        }
                    } else {
                        items(filteredWorkers, key = { it.worker.id }) { item ->
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                WorkerCard(
                                    item = item,
                                    isFavourite = data.favouriteIds.contains(item.worker.id),
                                    isCompared = data.compareWorkers.any { it.worker.id == item.worker.id },
                                    onClick = { onOpenWorkerProfile(item.worker.id) },
                                    onToggleFavourite = { onToggleFavourite(item, data.favouriteIds.contains(item.worker.id)) },
                                    onToggleCompare = { onToggleCompare(item.worker.id) },
                                    onRequestClick = { onRequestWorker(item.worker.id, selectedSubcategory) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    initialQuery: String,
    emergencyOnly: Boolean,
    uiState: MarketplaceUiState,
    filters: SearchFilterState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onUpdateFilters: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onClearHistory: () -> Unit,
    onExpandRadius: (Int) -> Unit,
    onOpenLocationSelect: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialQuery, emergencyOnly) {
        if (initialQuery.isNotBlank() || emergencyOnly) {
            onUpdateFilters {
                it.copy(
                    query = if (initialQuery.isNotBlank()) initialQuery else it.query,
                    emergencyOnly = emergencyOnly || it.emergencyOnly
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Local Services") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("search_filter_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Filters and Sort")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepOceanBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        val snapshot = (uiState as? MarketplaceUiState.Success)?.data
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search input box
            item {
                OutlinedTextField(
                    value = filters.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Try electrician, AC repair, Munnar, plumbing...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LagoonTeal) },
                    trailingIcon = {
                        if (filters.query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSubmitSearch(filters.query)
                            keyboard?.hide()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field")
                )
            }

            if (snapshot != null) {
                // Location & radius summary bar
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = MorningMist,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .clickable(onClick = onOpenLocationSelect)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = DeepOceanBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${snapshot.customerLocation.locality} (${snapshot.radiusKm} km)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepOceanBlue
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(filters.sortOption.label.split(" ").first())
                            }
                            if (filters != SearchFilterState()) {
                                TextButton(onClick = onClearFilters) { Text("Reset") }
                            }
                        }
                    }
                }

                // Autocomplete chips
                if (snapshot.searchResults.autocompleteSuggestions.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(snapshot.searchResults.autocompleteSuggestions) { suggestion ->
                                FilterChip(
                                    selected = filters.query.equals(suggestion, ignoreCase = true),
                                    onClick = {
                                        onSubmitSearch(suggestion)
                                        keyboard?.hide()
                                    },
                                    label = { Text(suggestion) }
                                )
                            }
                        }
                    }
                }

                // Recent searches
                if (filters.query.isBlank() && snapshot.recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Recent Searches", style = MaterialTheme.typography.labelLarge, color = DeepOceanBlue)
                            TextButton(onClick = onClearHistory) { Text("Clear History") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(snapshot.recentSearches) { item ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSubmitSearch(item.query) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = LagoonTeal)
                                        Spacer(Modifier.width(4.dp))
                                        Text(item.query, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Autocorrect banner if zero results
                val correction = snapshot.searchResults.correctedSuggestion
                if (!correction.isNullOrBlank()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MorningMist),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "Did you mean \"$correction\"?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepOceanBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onSubmitSearch(correction) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal)
                                ) {
                                    Text("Search \"$correction\"")
                                }
                            }
                        }
                    }
                }

                val results = snapshot.searchResults.workers
                item {
                    Text(
                        text = "${results.size} matching demo professionals • Sorted by ${filters.sortOption.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = LagoonTeal
                    )
                }

                if (results.isEmpty()) {
                    item {
                        val nextRadius = KeralaLocations.supportedRadiiKm.firstOrNull { it > snapshot.radiusKm } ?: 50
                        EmptyStateView(
                            title = "No professionals matched in ${snapshot.radiusKm} km",
                            subtitle = "Adjust your filters or expand the search radius around ${snapshot.customerLocation.locality}.",
                            actionLabel = if (snapshot.radiusKm < 50) "Expand Radius to $nextRadius km" else "Reset All Filters",
                            onActionClick = {
                                if (snapshot.radiusKm < 50) onExpandRadius(nextRadius) else onClearFilters()
                            }
                        )
                    }
                } else {
                    items(results, key = { it.worker.id }) { item ->
                        WorkerCard(
                            item = item,
                            isFavourite = snapshot.favouriteIds.contains(item.worker.id),
                            isCompared = snapshot.compareWorkers.any { it.worker.id == item.worker.id },
                            onClick = { onOpenWorkerProfile(item.worker.id) },
                            onToggleFavourite = { onToggleFavourite(item, snapshot.favouriteIds.contains(item.worker.id)) },
                            onToggleCompare = { onToggleCompare(item.worker.id) },
                            onRequestClick = { onRequestWorker(item.worker.id) }
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        val currentRadius = (uiState as? MarketplaceUiState.Success)?.data?.radiusKm ?: 10
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("Filter & Sort Results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                }
                item {
                    Text("Sort By", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorkerSortOption.entries) { opt ->
                            FilterChip(
                                selected = filters.sortOption == opt,
                                onClick = { onUpdateFilters { it.copy(sortOption = opt) } },
                                label = { Text(opt.label) }
                            )
                        }
                    }
                }
                item {
                    Text("Search Radius (Haversine)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(KeralaLocations.supportedRadiiKm) { km ->
                            FilterChip(
                                selected = currentRadius == km,
                                onClick = { onExpandRadius(km) },
                                label = { Text("$km km") }
                            )
                        }
                    }
                }
                item {
                    Text("Category Group", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filters.categoryGroup == null,
                                onClick = { onUpdateFilters { it.copy(categoryGroup = null, subcategory = null) } },
                                label = { Text("All") }
                            )
                        }
                        items(ServiceCategoryGroup.entries) { group ->
                            FilterChip(
                                selected = filters.categoryGroup == group,
                                onClick = { onUpdateFilters { it.copy(categoryGroup = group, subcategory = null) } },
                                label = { Text(group.title) }
                            )
                        }
                    }
                }
                item {
                    Text("District", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filters.districtFilter == null,
                                onClick = { onUpdateFilters { it.copy(districtFilter = null) } },
                                label = { Text("Any District") }
                            )
                        }
                        items(KeralaDistrict.entries) { d ->
                            FilterChip(
                                selected = filters.districtFilter == d.displayName,
                                onClick = { onUpdateFilters { it.copy(districtFilter = d.displayName) } },
                                label = { Text(d.displayName) }
                            )
                        }
                    }
                }
                item {
                    Text("Maximum Starting Price (₹)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val prices = listOf(null, 250, 500, 1000, 2000)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(prices) { p ->
                            FilterChip(
                                selected = filters.maxPriceInr == p,
                                onClick = { onUpdateFilters { it.copy(maxPriceInr = p) } },
                                label = { Text(if (p == null) "Any Price" else "Up to ₹$p") }
                            )
                        }
                    }
                }
                item {
                    Text("Availability", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filters.availabilityFilter == null,
                                onClick = { onUpdateFilters { it.copy(availabilityFilter = null) } },
                                label = { Text("Any") }
                            )
                        }
                        items(AvailabilityStatus.entries) { st ->
                            FilterChip(
                                selected = filters.availabilityFilter == st,
                                onClick = { onUpdateFilters { it.copy(availabilityFilter = st) } },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Emergency-eligible workers only", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = filters.emergencyOnly,
                            onCheckedChange = { checked -> onUpdateFilters { it.copy(emergencyOnly = checked) } }
                        )
                    }
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                onClearFilters()
                                showFilterSheet = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        Button(
                            onClick = { showFilterSheet = false },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Apply")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
