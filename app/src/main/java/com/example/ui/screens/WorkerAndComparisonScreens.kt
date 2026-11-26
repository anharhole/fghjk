package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.HaversineDistance
import com.example.model.WorkerProfile
import com.example.model.WorkerWithDistance
import com.example.ui.components.DemoProfileBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WorkerPortraitAvatar
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.NaturalSand
import com.example.ui.theme.OceanNavy
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkerProfileScreen(
    workerId: String,
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onRecordViewed: (WorkerProfile) -> Unit,
    onToggleFavourite: (WorkerProfile, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit,
    onRequestService: (WorkerProfile) -> Unit,
    onOpenComparison: () -> Unit
) {
    val snapshot = (uiState as? MarketplaceUiState.Success)?.data
    val item: WorkerWithDistance? = remember(snapshot, workerId) {
        snapshot?.nearbyWorkers?.firstOrNull { it.worker.id == workerId }
            ?: snapshot?.localTalentWorkers?.firstOrNull { it.worker.id == workerId }
            ?: snapshot?.favouriteWorkers?.firstOrNull { it.worker.id == workerId }
            ?: snapshot?.searchResults?.workers?.firstOrNull { it.worker.id == workerId }
            ?: snapshot?.recentlyViewedWorkers?.firstOrNull { it.worker.id == workerId }
    }

    LaunchedEffect(item?.worker?.id) {
        item?.worker?.let(onRecordViewed)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item?.worker?.name ?: "Professional Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (item != null && snapshot != null) {
                        val isFav = snapshot.favouriteIds.contains(item.worker.id)
                        IconButton(
                            onClick = { onToggleFavourite(item.worker, isFav) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Toggle Favourite",
                                tint = if (isFav) Color(0xFFFF8A8A) else Color.White
                            )
                        }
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
        if (item == null || snapshot == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding).padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = "Worker profile not found",
                    subtitle = "This profile may be outside your current filter or removed in admin mode.",
                    actionLabel = "Go Back",
                    onActionClick = onBack
                )
            }
            return@Scaffold
        }

        val w = item.worker
        val isCompared = snapshot.compareWorkers.any { it.worker.id == w.id }
        val breakdown = w.priceBreakdown

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { DemoProfileBanner() }

            // Header card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(DeepOceanBlue, OceanNavy, LagoonTeal)))
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                WorkerPortraitAvatar(
                                    name = w.name,
                                    avatarSeed = w.avatarSeed,
                                    categoryGroup = w.categoryGroup,
                                    photoUri = w.photoUri,
                                    size = 86.dp
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(w.profession, style = MaterialTheme.typography.bodyMedium, color = MountainMint, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${w.locality}, ${w.district.displayName} (${w.pinCode}) • ${HaversineDistance.formatDistance(item.distanceKm)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MorningMist
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberBadge, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${w.sampleRating} (${w.sampleReviewCount} sample reviews) • ${w.experienceYears} yrs exp",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = MorningMist, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = w.availability.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TropicalForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(color = NaturalSand, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "Est. ${w.estimatedDuration}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepOceanBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(w.description, style = MaterialTheme.typography.bodyMedium)

                            if (w.demoBadges.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    w.demoBadges.forEach { badge ->
                                        Surface(color = MorningMist.copy(alpha = 0.7f), shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                text = badge,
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
                }
            }

            // Specialisations & Services Offered
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Specialisations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            w.specialisations.forEach { sp ->
                                Surface(color = MorningMist, shape = RoundedCornerShape(8.dp)) {
                                    Text(sp, style = MaterialTheme.typography.labelMedium, color = DeepOceanBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                        HorizontalDivider()
                        Text("Services Offered", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        w.servicesOffered.forEach { svc ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TropicalForestGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(svc, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Transparent Price Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NaturalSand.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Indicative Pricing & Cost Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        Text("Pricing Method: ${w.pricingMethod.label}", style = MaterialTheme.typography.labelMedium, color = LagoonTeal)
                        PriceRow("Starting / Inspection Rate", "₹${breakdown.startingPriceInr}${w.pricingMethod.unitSuffix}")
                        PriceRow("Estimated Labour Charge", "₹${breakdown.labourChargesInr}")
                        PriceRow("Estimated Material Allowance", "₹${breakdown.materialChargesInr}")
                        PriceRow("Local Travel / Transport", "₹${breakdown.transportChargesInr}")
                        if (breakdown.additionalChargesInr > 0) {
                            PriceRow("Additional Equipment / Setup", "₹${breakdown.additionalChargesInr}")
                        }
                        HorizontalDivider()
                        PriceRow("Estimated Total (Pre-Quote)", "₹${breakdown.estimatedTotalInr}", bold = true)
                    }
                }
            }

            // Sample Reviews
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sample Demonstration Reviews", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        w.sampleReviews.forEach { rev ->
                            Surface(color = MorningMist.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(rev, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }

            // Actions
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onToggleCompare(w.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("worker_compare_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isCompared) "In Compare" else "Compare")
                    }
                    Button(
                        onClick = { onRequestService(w) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.3f).height(52.dp).testTag("worker_request_service_button")
                    ) {
                        Text("Request Service")
                    }
                }
                if (snapshot.compareWorkers.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(
                        onClick = onOpenComparison,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text("Open Price Comparison (${snapshot.compareWorkers.size} selected)")
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, bold: Boolean = false) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = DeepOceanBlue
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceComparisonScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onToggleCompare: (String) -> Unit,
    onClearCompare: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (WorkerProfile, List<WorkerProfile>) -> Unit
) {
    var jobUnits by remember { mutableIntStateOf(2) }
    var materialAllowance by remember { mutableIntStateOf(300) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compare & Cost Estimator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onClearCompare) {
                        Text("Clear", color = MountainMint)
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
        if (snapshot == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading price data...")
            }
            return@Scaffold
        }

        val listToCompare = if (snapshot.compareWorkers.isNotEmpty()) {
            snapshot.compareWorkers
        } else {
            snapshot.nearbyWorkers.take(3)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { DemoProfileBanner() }

            item {
                Text(
                    text = if (snapshot.compareWorkers.isNotEmpty()) {
                        "Comparing ${listToCompare.size} selected workers"
                    } else {
                        "Showing top ${listToCompare.size} nearest workers in ${snapshot.customerLocation.locality} (tap Compare on any worker card to customize)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = LagoonTeal
                )
            }

            if (listToCompare.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No workers available in current radius",
                        subtitle = "Expand your radius or pick another location to compare professionals."
                    )
                }
            } else {
                // Multi-worker estimator controls
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MorningMist.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Multi-Worker Cost Estimator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Estimated Scope / Hours / Units: $jobUnits", style = MaterialTheme.typography.bodyMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (jobUnits > 1) jobUnits-- },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) { Icon(Icons.Default.Remove, contentDescription = "Decrease units") }
                                    IconButton(
                                        onClick = { if (jobUnits < 10) jobUnits++ },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) { Icon(Icons.Default.Add, contentDescription = "Increase units") }
                                }
                            }
                            Text("Optional Parts / Material Budget: ₹$materialAllowance", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = materialAllowance.toFloat(),
                                onValueChange = { materialAllowance = (it / 50f).toInt() * 50 },
                                valueRange = 0f..5000f
                            )
                        }
                    }
                }

                // Side-by-side scrollable matrix
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        listToCompare.forEach { item ->
                            val w = item.worker
                            val estimatedCost = w.labourChargesInr * jobUnits + w.transportChargesInr + materialAllowance
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .width(230.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        WorkerPortraitAvatar(w.name, w.avatarSeed, w.categoryGroup, w.photoUri, size = 48.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                w.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable { onOpenWorkerProfile(w.id) }
                                            )
                                            Text(w.profession, style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                                        }
                                    }
                                    HorizontalDivider()
                                    PriceRow("Distance", HaversineDistance.formatDistance(item.distanceKm))
                                    PriceRow("Starting", "₹${w.startingPriceInr}${w.pricingMethod.unitSuffix}")
                                    PriceRow("Labour/unit", "₹${w.labourChargesInr}")
                                    PriceRow("Transport", "₹${w.transportChargesInr}")
                                    PriceRow("Experience", "${w.experienceYears} yrs")
                                    PriceRow("Rating", "${w.sampleRating} ★")
                                    Surface(color = MorningMist, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("Estimated Quote ($jobUnits units)", style = MaterialTheme.typography.labelSmall)
                                            Text("₹$estimatedCost", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            val others = listToCompare.map { it.worker }.filter { it.id != w.id }
                                            onRequestWorker(w, others)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Text("Request Quote")
                                    }
                                    if (snapshot.compareWorkers.any { it.worker.id == w.id }) {
                                        TextButton(
                                            onClick = { onToggleCompare(w.id) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Remove")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
