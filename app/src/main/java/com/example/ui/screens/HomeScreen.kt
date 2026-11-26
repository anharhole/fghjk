package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HaversineDistance
import com.example.model.KeralaLocations
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerWithDistance
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KeraLocalLogo
import com.example.ui.components.LocationHeaderBar
import com.example.ui.components.WorkerCard
import com.example.ui.components.WorkerPortraitAvatar
import com.example.ui.components.categoryGradient
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyTint
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.NaturalSand
import com.example.ui.theme.OceanNavy
import com.example.ui.theme.TropicalForestGreen
import com.example.ui.theme.WaterfallAqua
import com.example.viewmodel.AppNotificationItem
import com.example.viewmodel.MarketplaceSnapshot
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MarketplaceUiState,
    isGpsLoading: Boolean,
    gpsMessage: String?,
    notifications: List<AppNotificationItem>,
    onRetry: () -> Unit,
    onRefreshGps: () -> Unit,
    onDismissGpsMessage: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onOpenLocationSelect: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenAllServices: () -> Unit,
    onOpenCategory: (ServiceCategoryGroup) -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String) -> Unit,
    onQuickServiceRequest: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenLocalTalent: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenMapView: () -> Unit,
    onOpenComparison: () -> Unit,
    onOpenTracking: () -> Unit,
    onOpenFavourites: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit,
    onExpandRadius: (Int) -> Unit
) {
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showProviderInfoDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRefreshGps()
        } else {
            onOpenLocationSelect()
        }
    }

    when (uiState) {
        is MarketplaceUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = LagoonTeal)
                    Spacer(Modifier.height(12.dp))
                    Text("Loading Kerala local professionals...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is MarketplaceUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    title = "Could not load service directory",
                    subtitle = uiState.message,
                    actionLabel = "Retry Loading",
                    onActionClick = onRetry
                )
            }
        }
        is MarketplaceUiState.Success -> {
            val data: MarketplaceSnapshot = uiState.data
            val unreadCount = notifications.count { !it.isRead }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Ocean Header + Branding + Location + GPS + Notifications + Search + Hero
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(DeepOceanBlue, OceanNavy, LagoonTeal)
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column {
                            KeraLocalLogo()
                            Spacer(Modifier.height(12.dp))
                            LocationHeaderBar(
                                location = data.customerLocation,
                                radiusKm = data.radiusKm,
                                unreadNotifications = unreadCount,
                                isGpsLoading = isGpsLoading,
                                onSelectLocationClick = onOpenLocationSelect,
                                onGpsClick = {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                },
                                onNotificationsClick = {
                                    showNotificationsSheet = true
                                    onMarkNotificationsRead()
                                }
                            )

                            if (!gpsMessage.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onDismissGpsMessage)
                                ) {
                                    Text(
                                        text = gpsMessage,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MorningMist,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Hero Section with Kerala nature illustration
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(156.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_kera_hero_banner),
                                    contentDescription = "Kerala backwaters and misty tea hills",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    DeepOceanBlue.copy(alpha = 0.88f),
                                                    DeepOceanBlue.copy(alpha = 0.35f)
                                                )
                                            )
                                        )
                                        .padding(16.dp)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Surface(
                                            color = TropicalForestGreen.copy(alpha = 0.9f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "ALL 14 KERALA DISTRICTS • DEMO MARKETPLACE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Trusted Help Around\n${data.customerLocation.locality}",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${data.nearbyWorkers.size} demo professionals within ${data.radiusKm} km",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MorningMist
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Main Search Bar
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenSearch("") }
                                    .testTag("home_search_bar")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search services",
                                        tint = LagoonTeal
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Search electrician, plumber, AC repair, Kochi...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = MorningMist,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${data.radiusKm} km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepOceanBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Quick Utility Strip (Map, Track Booking, Compare, Saved)
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            QuickUtilityChip(
                                icon = Icons.Default.Map,
                                label = "Map View",
                                onClick = onOpenMapView,
                                testTag = "home_map_chip"
                            )
                        }
                        item {
                            QuickUtilityChip(
                                icon = Icons.Default.QrCodeScanner,
                                label = "Track Booking",
                                onClick = onOpenTracking,
                                testTag = "home_track_chip"
                            )
                        }
                        item {
                            QuickUtilityChip(
                                icon = Icons.AutoMirrored.Filled.CompareArrows,
                                label = if (data.compareWorkers.isEmpty()) "Compare" else "Compare (${data.compareWorkers.size})",
                                onClick = onOpenComparison,
                                testTag = "home_compare_chip"
                            )
                        }
                        item {
                            QuickUtilityChip(
                                icon = Icons.Default.Favorite,
                                label = "Favourites (${data.favouriteIds.size})",
                                onClick = onOpenFavourites,
                                testTag = "home_fav_chip"
                            )
                        }
                    }
                }

                // 3. Emergency Home-Service Request Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmergencyTint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, EmergencyCoral.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenEmergency)
                            .testTag("home_emergency_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmergencyCoral)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ElectricBolt,
                                    contentDescription = "Urgent Service",
                                    tint = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Emergency Home-Service Request",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmergencyCoral
                                )
                                Text(
                                    text = "Urgent plumbing, electrical or appliance request (not 112 public emergency)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6B1E17)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open emergency request",
                                tint = EmergencyCoral
                            )
                        }
                    }
                }

                // 4. Popular Service Categories
                item {
                    SectionHeader(
                        title = "Popular Service Categories",
                        actionLabel = "All 8 Categories",
                        onAction = onOpenAllServices
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ServiceCategoryGroup.entries) { group ->
                            CategoryHighlightTile(
                                group = group,
                                onClick = { onOpenCategory(group) }
                            )
                        }
                    }
                }

                // 5. Quick Service Request + AI Service Assistant Row
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MorningMist),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onQuickServiceRequest)
                                .testTag("home_quick_request_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Handyman,
                                    contentDescription = "Quick Service Request",
                                    tint = DeepOceanBlue
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Quick Request",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepOceanBlue
                                )
                                Text(
                                    text = "Get quotes & book in 60 sec",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LagoonTeal
                                )
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepOceanBlue),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenAiAssistant)
                                .testTag("home_ai_assistant_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Service Assistant",
                                    tint = WaterfallAqua
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "AI Assistant",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Match real nearby pros",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MountainMint
                                )
                            }
                        }
                    }
                }

                // 6. Nearby Professionals (Filtered strictly by selected radius & sorted by distance)
                item {
                    SectionHeader(
                        title = "Nearby Professionals (${data.radiusKm} km)",
                        actionLabel = "Map View",
                        onAction = onOpenMapView
                    )
                }

                if (data.nearbyWorkers.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            val nextRadius = KeralaLocations.supportedRadiiKm.firstOrNull { it > data.radiusKm } ?: 50
                            EmptyStateView(
                                title = "No demo workers within ${data.radiusKm} km",
                                subtitle = "Try expanding your search radius around ${data.customerLocation.locality} or switch to another Kerala town.",
                                actionLabel = "Expand Radius to $nextRadius km",
                                onActionClick = { onExpandRadius(nextRadius) }
                            )
                        }
                    }
                } else {
                    items(data.nearbyWorkers.take(4), key = { it.worker.id }) { item ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            WorkerCard(
                                item = item,
                                isFavourite = data.favouriteIds.contains(item.worker.id),
                                isCompared = data.compareWorkers.any { it.worker.id == item.worker.id },
                                onClick = { onOpenWorkerProfile(item.worker.id) },
                                onToggleFavourite = { onToggleFavourite(item, data.favouriteIds.contains(item.worker.id)) },
                                onToggleCompare = { onToggleCompare(item.worker.id) },
                                onRequestClick = { onRequestWorker(item.worker.id) }
                            )
                        }
                    }
                }

                // 7. Recommended Workers (Smart Service Matching)
                if (data.recommendedWorkers.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Recommended Workers (Smart Match)",
                            actionLabel = "Compare",
                            onAction = onOpenComparison
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(data.recommendedWorkers, key = { "rec_${it.worker.id}" }) { item ->
                                CompactWorkerTile(
                                    item = item,
                                    onClick = { onOpenWorkerProfile(item.worker.id) }
                                )
                            }
                        }
                    }
                }

                // 8. Affordable Services
                if (data.affordableWorkers.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Affordable Services (₹)",
                            actionLabel = "See All",
                            onAction = { onOpenSearch("") }
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(data.affordableWorkers, key = { "aff_${it.worker.id}" }) { item ->
                                AffordableWorkerCard(
                                    item = item,
                                    onClick = { onOpenWorkerProfile(item.worker.id) }
                                )
                            }
                        }
                    }
                }

                // 9. Recently Viewed Services
                if (data.recentlyViewedWorkers.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Recently Viewed Services",
                            actionLabel = null,
                            onAction = null
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(data.recentlyViewedWorkers, key = { "rv_${it.worker.id}" }) { item ->
                                CompactWorkerTile(
                                    item = item,
                                    onClick = { onOpenWorkerProfile(item.worker.id) }
                                )
                            }
                        }
                    }
                }

                // 10. Local Talent Hub Banner Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onOpenLocalTalent)
                            .testTag("home_local_talent_card")
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_kera_talent_banner),
                                contentDescription = "Kerala Local Talent Hub",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Local Talent Hub",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepOceanBlue
                                    )
                                    Text(
                                        text = "Discover Kerala artisans, tutors, bridal stylists, caterers & micro-businesses.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = onOpenLocalTalent,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Explore")
                                }
                            }
                        }
                    }
                }

                // 11. Become a Service Provider + Customer Support & Help
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NaturalSand.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkOutline,
                                    contentDescription = "Become a Service Provider",
                                    tint = DeepOceanBlue,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Become a Service Provider",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepOceanBlue
                                    )
                                    Text(
                                        text = "Technicians, helpers & tutors across Kerala can onboard when live registry opens.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { showProviderInfoDialog = true }) {
                                    Text("Info")
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenHelpSupport,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("home_help_support_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Customer Support & Help")
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(onDismissRequest = { showNotificationsSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = "Smart Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepOceanBlue
                )
                Spacer(Modifier.height(12.dp))
                notifications.forEach { n ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MorningMist.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(n.timestampLabel, style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showProviderInfoDialog) {
        AlertDialog(
            onDismissRequest = { showProviderInfoDialog = false },
            title = { Text("Join KERA LOCAL as a Provider") },
            text = {
                Text(
                    "All profiles currently shown in KERA LOCAL are fictional demonstration profiles for testing. " +
                        "Live provider verification and onboarding will allow Kerala electricians, plumbers, mechanics, tutors, and artisans to register with verified coordinates and transparent pricing."
                )
            },
            confirmButton = {
                Button(onClick = { showProviderInfoDialog = false }) {
                    Text("Got It")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(actionLabel, color = LagoonTeal, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickUtilityChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = DeepOceanBlue)
        }
    }
}

@Composable
private fun CategoryHighlightTile(
    group: ServiceCategoryGroup,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(146.dp)
            .clickable(onClick = onClick)
            .testTag("category_tile_${group.name}")
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(categoryGradient(group)))
                .padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = categoryIcon(group),
                    contentDescription = group.title,
                    tint = Color.White
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "From ₹${group.startingFromInr}",
                style = MaterialTheme.typography.labelSmall,
                color = MorningMist
            )
        }
    }
}

@Composable
private fun CompactWorkerTile(
    item: WorkerWithDistance,
    onClick: () -> Unit
) {
    val w = item.worker
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .width(185.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WorkerPortraitAvatar(
                    name = w.name,
                    avatarSeed = w.avatarSeed,
                    categoryGroup = w.categoryGroup,
                    photoUri = w.photoUri,
                    size = 48.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = w.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = HaversineDistance.formatDistance(item.distanceKm),
                        style = MaterialTheme.typography.labelSmall,
                        color = LagoonTeal
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = w.profession,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "₹${w.startingPriceInr}${w.pricingMethod.unitSuffix}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepOceanBlue,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberBadge, modifier = Modifier.size(13.dp))
                    Text("${w.sampleRating}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun AffordableWorkerCard(
    item: WorkerWithDistance,
    onClick: () -> Unit
) {
    val w = item.worker
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MorningMist.copy(alpha = 0.55f)),
        modifier = Modifier
            .width(175.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                color = TropicalForestGreen,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "DEMO ₹${w.startingPriceInr}${w.pricingMethod.unitSuffix}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = w.subcategories.firstOrNull() ?: w.profession,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DeepOceanBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${w.name} • ${w.locality}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${HaversineDistance.formatDistance(item.distanceKm)} away",
                style = MaterialTheme.typography.labelSmall,
                color = LagoonTeal
            )
        }
    }
}
