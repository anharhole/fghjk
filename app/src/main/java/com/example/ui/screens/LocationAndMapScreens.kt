package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.KeralaDistrict
import com.example.model.KeralaLocality
import com.example.model.KeralaLocations
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerWithDistance
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WorkerCard
import com.example.ui.components.WorkerPortraitAvatar
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeBg
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.TropicalForestGreen
import com.example.ui.theme.WaterfallAqua
import com.example.viewmodel.MarketplaceUiState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlin.math.cos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionScreen(
    uiState: MarketplaceUiState,
    isGpsLoading: Boolean,
    gpsMessage: String?,
    onBack: () -> Unit,
    onRefreshGps: () -> Unit,
    onSelectLocality: (KeralaLocality, Boolean) -> Unit,
    onSelectRadius: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf<KeralaDistrict?>(null) }
    var simulatorMode by remember { mutableStateOf(false) }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            onRefreshGps()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kerala Location & Radius") },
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
        val snapshot = (uiState as? MarketplaceUiState.Success)?.data
        val filteredLocalities = remember(searchQuery, selectedDistrict) {
            val q = searchQuery.trim().lowercase()
            KeralaLocations.allLocalities.filter { loc ->
                val distOk = selectedDistrict == null || loc.district == selectedDistrict
                val qOk = q.isBlank() ||
                    loc.name.lowercase().contains(q) ||
                    loc.district.displayName.lowercase().contains(q) ||
                    loc.pinCode.contains(q) ||
                    loc.aliases.any { it.lowercase().contains(q) }
                distOk && qOk
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Current Location & Live GPS card
            if (snapshot != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepOceanBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Active Location (${snapshot.customerLocation.source.label})", style = MaterialTheme.typography.labelLarge, color = MountainMint)
                            Text(snapshot.customerLocation.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                text = "PIN ${snapshot.customerLocation.pinCode} • ${snapshot.nearbyWorkers.size} demo pros within ${snapshot.radiusKm} km",
                                style = MaterialTheme.typography.bodySmall,
                                color = MorningMist
                            )
                            Button(
                                onClick = {
                                    gpsLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TropicalForestGreen),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("location_gps_button")
                            ) {
                                if (isGpsLoading) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Detect Current GPS Location")
                            }
                            if (!gpsMessage.isNullOrBlank()) {
                                Text(gpsMessage, style = MaterialTheme.typography.labelMedium, color = WaterfallAqua)
                            }
                        }
                    }
                }

                // Radius selector
                item {
                    Text("Search Radius (km)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(KeralaLocations.supportedRadiiKm) { km ->
                            FilterChip(
                                selected = snapshot.radiusKm == km,
                                onClick = { onSelectRadius(km) },
                                label = { Text("$km km") }
                            )
                        }
                    }
                }
            }

            // Demo Location Simulator Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberBadgeBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = AmberBadge)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DEMO LOCATION SIMULATOR", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                            Text("Simulate being in any Kerala town to test Haversine distances.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF78350F))
                        }
                        Switch(checked = simulatorMode, onCheckedChange = { simulatorMode = it })
                    }
                }
            }

            // Search town / PIN / district
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search town, district or 6-digit Kerala PIN...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LagoonTeal) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("location_search_field")
                )
            }

            // 14 District filter pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDistrict == null,
                            onClick = { selectedDistrict = null },
                            label = { Text("All 14 Districts") }
                        )
                    }
                    items(KeralaDistrict.entries) { d ->
                        FilterChip(
                            selected = selectedDistrict == d,
                            onClick = { selectedDistrict = if (selectedDistrict == d) null else d },
                            label = { Text(d.displayName) }
                        )
                    }
                }
            }

            items(filteredLocalities, key = { it.id }) { loc ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable {
                            onSelectLocality(loc, simulatorMode)
                            onBack()
                        }
                        .testTag("locality_item_${loc.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = LagoonTeal)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(loc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${loc.district.displayName} • PIN ${loc.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (simulatorMode) {
                            Surface(color = AmberBadgeBg, shape = RoundedCornerShape(6.dp)) {
                                Text("SIMULATE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF78350F), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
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
fun MapViewScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onSelectRadius: (Int) -> Unit,
    onOpenLocationSelect: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    var listViewMode by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<ServiceCategoryGroup?>(null) }
    var selectedWorkerId by remember { mutableStateOf<String?>(null) }

    val mapsKeyConfigured = remember {
        BuildConfig.MAPS_API_KEY.isNotBlank() && BuildConfig.MAPS_API_KEY != "YOUR_GOOGLE_MAPS_API_KEY"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Kerala Map") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { listViewMode = !listViewMode },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("map_toggle_view_button")
                    ) {
                        Icon(
                            imageVector = if (listViewMode) Icons.Default.Map else Icons.AutoMirrored.Filled.ViewList,
                            contentDescription = if (listViewMode) "Switch to Map View" else "Switch to List View"
                        )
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
        if (snapshot == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading nearby map...")
            }
            return@Scaffold
        }

        val workers = remember(snapshot.nearbyWorkers, selectedCategory) {
            snapshot.nearbyWorkers.filter { selectedCategory == null || it.worker.categoryGroup == selectedCategory }
        }
        val selectedWorker = remember(workers, selectedWorkerId) {
            workers.firstOrNull { it.worker.id == selectedWorkerId } ?: workers.firstOrNull()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Controls strip
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = MorningMist,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable(onClick = onOpenLocationSelect)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = DeepOceanBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${snapshot.customerLocation.locality} • ${snapshot.radiusKm} km", style = MaterialTheme.typography.labelMedium, color = DeepOceanBlue)
                        }
                    }
                    Text("${workers.size} demo pros", style = MaterialTheme.typography.labelLarge, color = LagoonTeal)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(KeralaLocations.supportedRadiiKm) { km ->
                        FilterChip(
                            selected = snapshot.radiusKm == km,
                            onClick = { onSelectRadius(km) },
                            label = { Text("$km km") }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Categories") }
                        )
                    }
                    items(ServiceCategoryGroup.entries) { g ->
                        FilterChip(
                            selected = selectedCategory == g,
                            onClick = { selectedCategory = if (selectedCategory == g) null else g },
                            label = { Text(g.title) }
                        )
                    }
                }
            }

            if (listViewMode) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (workers.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No professionals in ${snapshot.radiusKm} km",
                                subtitle = "Expand radius to view more demo professionals."
                            )
                        }
                    } else {
                        items(workers, key = { it.worker.id }) { item ->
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
            } else {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (mapsKeyConfigured) {
                        val center = LatLng(snapshot.customerLocation.latitude, snapshot.customerLocation.longitude)
                        val cameraPositionState = rememberCameraPositionState {
                            position = CameraPosition.fromLatLngZoom(center, zoomForRadius(snapshot.radiusKm))
                        }
                        LaunchedEffect(center, snapshot.radiusKm) {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(center, zoomForRadius(snapshot.radiusKm))
                            )
                        }
                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState
                        ) {
                            Circle(
                                center = center,
                                radius = snapshot.radiusKm * 1000.0,
                                strokeColor = DeepOceanBlue,
                                fillColor = WaterfallAqua.copy(alpha = 0.16f),
                                strokeWidth = 3f
                            )
                            Marker(
                                state = MarkerState(position = center),
                                title = "Your Location: ${snapshot.customerLocation.locality}",
                                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                            )
                            workers.forEach { item ->
                                Marker(
                                    state = MarkerState(position = LatLng(item.worker.latitude, item.worker.longitude)),
                                    title = "${item.worker.name} • ₹${item.worker.startingPriceInr}",
                                    snippet = "${item.worker.profession} (${HaversineDistance.formatDistance(item.distanceKm)})",
                                    onClick = {
                                        selectedWorkerId = item.worker.id
                                        false
                                    }
                                )
                            }
                        }
                    } else {
                        KeralaGeoRadarFallbackMap(
                            customerLocation = snapshot.customerLocation,
                            radiusKm = snapshot.radiusKm,
                            workers = workers,
                            selectedWorkerId = selectedWorker?.worker?.id,
                            onSelectWorker = { selectedWorkerId = it }
                        )
                    }
                }

                // Bottom selected worker quick card
                if (selectedWorker != null) {
                    val w = selectedWorker.worker
                    Card(
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            WorkerPortraitAvatar(w.name, w.avatarSeed, w.categoryGroup, w.photoUri, size = 56.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${w.profession} • ${HaversineDistance.formatDistance(selectedWorker.distanceKm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LagoonTeal
                                )
                                Text(
                                    "₹${w.startingPriceInr}${w.pricingMethod.unitSuffix} • DEMO PROFILE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberBadge
                                )
                            }
                            OutlinedButton(onClick = { onOpenWorkerProfile(w.id) }) {
                                Text("Profile")
                            }
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { onRequestWorker(w.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue)
                            ) {
                                Text("Book")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun zoomForRadius(radiusKm: Int): Float = when {
    radiusKm <= 2 -> 13.8f
    radiusKm <= 5 -> 12.6f
    radiusKm <= 10 -> 11.4f
    radiusKm <= 25 -> 10.2f
    else -> 9.2f
}

@Composable
private fun KeralaGeoRadarFallbackMap(
    customerLocation: CustomerLocation,
    radiusKm: Int,
    workers: List<WorkerWithDistance>,
    selectedWorkerId: String?,
    onSelectWorker: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = AmberBadgeBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Geo-Coordinate Radar Map active (add MAPS_API_KEY in AI Studio Secrets for Google Maps tiles). Tap any pin below.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF78350F),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Brush.radialGradient(listOf(MorningMist, Color(0xFFCDE6DC), Color(0xFFB3D7CE))))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = size.minDimension * 0.42f

                // Concentric radius rings
                listOf(1f, 0.66f, 0.33f).forEach { factor ->
                    drawCircle(
                        color = LagoonTeal.copy(alpha = 0.22f),
                        radius = maxR * factor,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5f)
                    )
                }
                // Crosshairs
                drawLine(LagoonTeal.copy(alpha = 0.16f), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1.5f)
                drawLine(LagoonTeal.copy(alpha = 0.16f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.5f)

                // Plot worker lat/lng accurately relative to customerLocation
                val kmPerDegLat = 111.0
                val kmPerDegLng = 111.0 * cos(Math.toRadians(customerLocation.latitude))

                workers.forEach { item ->
                    val dyKm = (customerLocation.latitude - item.worker.latitude) * kmPerDegLat
                    val dxKm = (item.worker.longitude - customerLocation.longitude) * kmPerDegLng
                    val scale = maxR / radiusKm.coerceAtLeast(1).toFloat()
                    val px = (cx + (dxKm.toFloat() * scale)).coerceIn(24f, size.width - 24f)
                    val py = (cy + (dyKm.toFloat() * scale)).coerceIn(24f, size.height - 24f)
                    val isSelected = item.worker.id == selectedWorkerId
                    drawCircle(
                        color = if (isSelected) DeepOceanBlue else TropicalForestGreen,
                        radius = if (isSelected) 16f else 11f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (isSelected) 7f else 4f,
                        center = Offset(px, py)
                    )
                }

                // Customer center pin
                drawCircle(color = DeepOceanBlue, radius = 14f, center = Offset(cx, cy))
                drawCircle(color = WaterfallAqua, radius = 6f, center = Offset(cx, cy))
            }

            // Clickable pin selector chips at top-right/bottom of radar
            LazyRow(
                contentPadding = PaddingValues(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                items(workers, key = { it.worker.id }) { item ->
                    val selected = item.worker.id == selectedWorkerId
                    Surface(
                        color = if (selected) DeepOceanBlue else Color.White.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectWorker(item.worker.id) }
                    ) {
                        Text(
                            text = "${item.worker.name.split(" ").first()} • ${HaversineDistance.formatDistance(item.distanceKm)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White else DeepOceanBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
