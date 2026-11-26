package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.model.AvailabilityStatus
import com.example.model.WorkerProfile
import com.example.ui.components.WorkerPortraitAvatar
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeBg
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderDashboardScreen(
    uiState: MarketplaceUiState,
    bookings: List<BookingEntity>,
    onBack: () -> Unit,
    onUpdateWorkerProfile: (WorkerProfile) -> Unit,
    onToggleLiveLocationSharing: (BookingEntity, Boolean) -> Unit,
    onAcceptBooking: (BookingEntity) -> Unit
) {
    val snapshot = (uiState as? MarketplaceUiState.Success)?.data
    val demoWorkers = snapshot?.nearbyWorkers?.map { it.worker }.orEmpty()
    var selectedWorkerId by remember(demoWorkers) { mutableStateOf(demoWorkers.firstOrNull()?.id) }
    val worker = demoWorkers.firstOrNull { it.id == selectedWorkerId } ?: demoWorkers.firstOrNull()

    var editingPrice by remember(worker) { mutableStateOf(worker?.startingPriceInr?.toString() ?: "299") }
    var isAvailable by remember(worker) { mutableStateOf(worker?.availability == AvailabilityStatus.AVAILABLE_TODAY) }
    var liveSharingActive by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Provider Portal & Dashboard") },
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
        if (worker == null || snapshot == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading provider dashboard...")
            }
            return@Scaffold
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberBadgeBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PROVIDER PORTAL — Manage your registered profile, live coverage area, pricing, availability, and consent-based live booking tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Select active provider persona for testing
            item {
                Text("Select Provider Account", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(demoWorkers.take(8), key = { it.id }) { w ->
                        val selected = w.id == worker.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedWorkerId = w.id
                                editingPrice = w.startingPriceInr.toString()
                                isAvailable = w.availability == AvailabilityStatus.AVAILABLE_TODAY
                            },
                            label = { Text("${w.name} (${w.profession.split(" ").first()})") }
                        )
                    }
                }
            }

            // Profile Overview Card
            item {
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WorkerPortraitAvatar(worker.name, worker.avatarSeed, worker.categoryGroup, worker.photoUri, size = 64.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(worker.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${worker.profession} • ${worker.locality}, ${worker.district.displayName}", style = MaterialTheme.typography.bodySmall, color = LagoonTeal)
                                Text("Verification Status: Verified Provider", style = MaterialTheme.typography.labelSmall, color = TropicalForestGreen)
                            }
                        }

                        HorizontalDivider()

                        OutlinedTextField(
                            value = editingPrice,
                            onValueChange = { editingPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Starting Service Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Available Today", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                        }

                        Button(
                            onClick = {
                                val price = editingPrice.toIntOrNull() ?: worker.startingPriceInr
                                val updated = worker.copy(
                                    startingPriceInr = price,
                                    availability = if (isAvailable) AvailabilityStatus.AVAILABLE_TODAY else AvailabilityStatus.ON_REQUEST
                                )
                                onUpdateWorkerProfile(updated)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Save Profile Changes")
                        }
                    }
                }
            }

            // Live Location Sharing Toggle for Active Bookings
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MorningMist.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = DeepOceanBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("Consent-Based Live Location Sharing", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        }
                        Text(
                            text = "Enable live tracking when traveling to an accepted customer booking. Sharing stops automatically after completion.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (liveSharingActive) "Live Sharing Active" else "Sharing Disabled", fontWeight = FontWeight.Bold, color = if (liveSharingActive) TropicalForestGreen else DeepOceanBlue)
                            Switch(
                                checked = liveSharingActive,
                                onCheckedChange = { active ->
                                    liveSharingActive = active
                                    bookings.firstOrNull { it.workerId == worker.id }?.let { bk ->
                                        onToggleLiveLocationSharing(bk, active)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Provider Bookings & Quote Requests
            item {
                Text("Assigned Customer Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
            }

            val workerBookings = bookings.filter { it.workerId == worker.id }
            if (workerBookings.isEmpty()) {
                item {
                    Surface(color = MorningMist, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("No active customer requests assigned to ${worker.name} currently.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(workerBookings, key = { it.id }) { bk ->
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(bk.bookingRef, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Surface(color = MorningMist, shape = RoundedCornerShape(6.dp)) {
                                    Text(bk.parsedStatus().label, style = MaterialTheme.typography.labelSmall, color = DeepOceanBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text("Service: ${bk.serviceName} • Locality: ${bk.locality}", style = MaterialTheme.typography.bodySmall)
                            Text("Issue: ${bk.problemDescription}", style = MaterialTheme.typography.bodySmall, color = LagoonTeal)
                            Text("Estimated Total: ₹${bk.estimatedTotalInr}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = DeepOceanBlue)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onAcceptBooking(bk) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TropicalForestGreen),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Accept & Quote")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
