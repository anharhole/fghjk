package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.DatabaseHealthReport
import com.example.model.AvailabilityStatus
import com.example.model.KeralaLocations
import com.example.model.PricingMethod
import com.example.model.ServiceCatalog
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeBg
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.MarketplaceUiState
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isUnlocked: Boolean,
    healthReport: DatabaseHealthReport?,
    adminMessage: String?,
    marketplaceState: MarketplaceUiState,
    bookings: List<BookingEntity>,
    onBack: () -> Unit,
    onUnlock: (String) -> Unit,
    onLock: () -> Unit,
    onSaveWorker: (WorkerProfile) -> Unit,
    onRemoveWorker: (String) -> Unit,
    onResetSeed: () -> Unit,
    onRefreshHealth: () -> Unit,
    onAdvanceBooking: (BookingEntity) -> Unit
) {
    var passcodeInput by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var newProfession by remember { mutableStateOf("Electrical Specialist") }
    var selectedCategory by remember { mutableStateOf(ServiceCategoryGroup.HOME_SERVICES) }
    var selectedLocality by remember { mutableStateOf(KeralaLocations.allLocalities.first { it.name == "Edappally" }) }
    var newPrice by remember { mutableStateOf("299") }
    var selectedAvailability by remember { mutableStateOf(AvailabilityStatus.AVAILABLE_TODAY) }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedPhotoUri = uri?.toString() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin & Demo DB Console") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isUnlocked) {
                        IconButton(onClick = onLock) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock Admin")
                        }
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
        if (!isUnlocked) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = AmberBadgeBg), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = "Protected Demo Admin Area. Enter passcode KERA2026 to manage fictional demonstration workers, bookings, and database health checks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(14.dp)
                    )
                }
                OutlinedTextField(
                    value = passcodeInput,
                    onValueChange = { passcodeInput = it },
                    label = { Text("Admin Passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_passcode_input")
                )
                if (!adminMessage.isNullOrBlank()) {
                    Text(adminMessage, color = EmergencyCoral, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { onUnlock(passcodeInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_unlock_button")
                ) {
                    Text("Unlock Admin Console")
                }
            }
            return@Scaffold
        }

        val snapshot = (marketplaceState as? MarketplaceUiState.Success)?.data

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!adminMessage.isNullOrBlank()) {
                item {
                    Surface(color = MorningMist, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(adminMessage, style = MaterialTheme.typography.bodyMedium, color = DeepOceanBlue, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // Database Health Diagnostics
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = TropicalForestGreen)
                                Spacer(Modifier.width(8.dp))
                                Text("Database Health Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            }
                            IconButton(onClick = onRefreshHealth) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Diagnostics")
                            }
                        }
                        if (healthReport != null) {
                            Text("Total Workers: ${healthReport.totalWorkers} • Districts: ${healthReport.districtsCovered}/14 • Categories: ${healthReport.categoriesCovered}/8", style = MaterialTheme.typography.bodyMedium)
                            Text("Duplicate Photo URIs: ${healthReport.duplicatePhotoUris.size} • Duplicate Names/Seeds: ${healthReport.duplicateNamesOrIds.size}", style = MaterialTheme.typography.bodySmall)
                            Text("Invalid Coordinates: ${healthReport.missingOrInvalidCoordinates.size} • Invalid Prices: ${healthReport.invalidPrices.size}", style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(onClick = onResetSeed, modifier = Modifier.fillMaxWidth()) {
                            Text("Reset Demo Catalog to Default Seed")
                        }
                    }
                }
            }

            // Add Demo Worker Form
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add Demo Worker Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Unique Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = newProfession, onValueChange = { newProfession = it }, label = { Text("Profession Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = newPrice,
                            onValueChange = { newPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Starting Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Category", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServiceCategoryGroup.entries) { g ->
                                FilterChip(selected = selectedCategory == g, onClick = { selectedCategory = g }, label = { Text(g.title) })
                            }
                        }
                        Text("Kerala Locality", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(KeralaLocations.allLocalities) { loc ->
                                FilterChip(selected = selectedLocality.id == loc.id, onClick = { selectedLocality = loc }, label = { Text("${loc.name} (${loc.district.displayName})") })
                            }
                        }
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (pickedPhotoUri != null) "Portrait Selected" else "Pick Optional Portrait Photo")
                        }
                        Button(
                            onClick = {
                                if (newName.trim().length >= 3) {
                                    val price = (newPrice.toIntOrNull() ?: 299).coerceAtLeast(99)
                                    val defaultSub = ServiceCatalog.subcategoriesFor(selectedCategory).firstOrNull()?.name ?: selectedCategory.title
                                    onSaveWorker(
                                        WorkerProfile(
                                            id = "kl_admin_${UUID.randomUUID().toString().take(8)}",
                                            name = newName.trim(),
                                            profession = newProfession.ifBlank { selectedCategory.title },
                                            categoryGroup = selectedCategory,
                                            subcategories = listOf(defaultSub),
                                            specialisations = listOf("Local Support", defaultSub),
                                            description = "Demo profile added via Admin Console for ${selectedLocality.name}.",
                                            experienceYears = 5,
                                            locality = selectedLocality.name,
                                            district = selectedLocality.district,
                                            pinCode = selectedLocality.pinCode,
                                            latitude = selectedLocality.latitude,
                                            longitude = selectedLocality.longitude,
                                            startingPriceInr = price,
                                            pricingMethod = PricingMethod.INSPECTION_CHARGE,
                                            labourChargesInr = price,
                                            materialChargesInr = 0,
                                            transportChargesInr = 40,
                                            additionalChargesInr = 0,
                                            availability = selectedAvailability,
                                            sampleRating = 4.6,
                                            sampleReviewCount = 1,
                                            sampleReviews = listOf("Sample review: Added via Admin Console."),
                                            servicesOffered = listOf(defaultSub),
                                            estimatedDuration = "1–2 hrs",
                                            avatarSeed = (System.currentTimeMillis() % 100000).toInt(),
                                            photoUri = pickedPhotoUri,
                                            demoBadges = listOf("Demo Admin Entry"),
                                            isDemoProfile = true
                                        )
                                    )
                                    newName = ""
                                    pickedPhotoUri = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TropicalForestGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Demo Worker")
                        }
                    }
                }
            }

            // Bookings simulation control
            if (bookings.isNotEmpty()) {
                item {
                    Text("Manage Demo Bookings (${bookings.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                }
                items(bookings, key = { it.id }) { b ->
                    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${b.bookingRef} • ${b.serviceName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${b.workerName} • ${b.parsedStatus().label}", style = MaterialTheme.typography.bodySmall, color = LagoonTeal)
                            }
                            Button(onClick = { onAdvanceBooking(b) }, colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue)) {
                                Text("Advance")
                            }
                        }
                    }
                }
            }

            // Existing workers quick remove list + search logs
            if (snapshot != null) {
                item {
                    Text("Nearby Demo Workers (${snapshot.nearbyWorkers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                }
                items(snapshot.nearbyWorkers.take(15), key = { "adm_${it.worker.id}" }) { item ->
                    val w = item.worker
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${w.name} (${w.profession})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${w.locality}, ${w.district.displayName} • ₹${w.startingPriceInr}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onRemoveWorker(w.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove worker", tint = EmergencyCoral)
                            }
                        }
                    }
                }

                if (snapshot.recentSearches.isNotEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Search History Logs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                snapshot.recentSearches.forEach { s ->
                                    Text("\"${s.query}\" -> ${s.resultCount} results", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
