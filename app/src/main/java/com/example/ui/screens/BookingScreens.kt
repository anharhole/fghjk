package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BookingEntity
import com.example.model.BookingStatus
import com.example.model.CustomerLocation
import com.example.model.ServiceCatalog
import com.example.model.WorkerProfile
import com.example.model.WorkerWithDistance
import com.example.ui.components.DemoProfileBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WorkerCard
import com.example.ui.components.WorkerPortraitAvatar
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeBg
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyTint
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.NaturalSand
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.MarketplaceUiState
import com.example.viewmodel.TrackingLookupState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceRequestScreen(
    preselectedWorkerId: String?,
    preselectedServiceName: String?,
    initialUrgent: Boolean,
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onOpenLocationSelect: () -> Unit,
    onSubmitRequest: (
        serviceName: String,
        categoryName: String,
        primaryWorker: WorkerProfile,
        additionalWorkers: List<WorkerProfile>,
        problemDescription: String,
        attachmentUri: String?,
        customerLocation: CustomerLocation,
        preferredDate: String,
        preferredTime: String,
        budgetInr: Int,
        urgentRequest: Boolean
    ) -> Unit
) {
    val snapshot = (uiState as? MarketplaceUiState.Success)?.data
    val candidateWorkers = remember(snapshot, preselectedWorkerId) {
        val list = snapshot?.nearbyWorkers?.map { it.worker }.orEmpty()
        if (list.isNotEmpty()) list else snapshot?.localTalentWorkers?.map { it.worker }.orEmpty()
    }
    val initialWorker = remember(candidateWorkers, preselectedWorkerId) {
        candidateWorkers.firstOrNull { it.id == preselectedWorkerId } ?: candidateWorkers.firstOrNull()
    }

    var selectedWorkerId by remember(initialWorker) { mutableStateOf(initialWorker?.id) }
    val selectedWorker = candidateWorkers.firstOrNull { it.id == selectedWorkerId } ?: initialWorker
    val additionalWorkerIds = remember { mutableStateListOf<String>() }

    var serviceName by remember(preselectedServiceName, selectedWorker) {
        mutableStateOf(
            preselectedServiceName
                ?: selectedWorker?.subcategories?.firstOrNull()
                ?: ServiceCatalog.allSubcategories.first().name
        )
    }
    var description by remember { mutableStateOf("") }
    var attachmentUri by remember { mutableStateOf<Uri?>(null) }
    var selectedDate by remember { mutableStateOf("Today") }
    var selectedTime by remember { mutableStateOf("10:00 AM – 12:00 PM") }
    var budgetText by remember(selectedWorker) {
        mutableStateOf((selectedWorker?.priceBreakdown?.estimatedTotalInr ?: 500).toString())
    }
    var urgentRequest by remember(initialUrgent) { mutableStateOf(initialUrgent) }
    var priceApproved by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> attachmentUri = uri }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (urgentRequest) "Urgent Service Request" else "Request Service") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (urgentRequest) EmergencyCoral else DeepOceanBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        if (snapshot == null || selectedWorker == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = "No professionals in active radius",
                    subtitle = "Select a Kerala locality or widen your search radius first.",
                    actionLabel = "Change Location",
                    onActionClick = onOpenLocationSelect
                )
            }
            return@Scaffold
        }

        val breakdown = selectedWorker.priceBreakdown

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { DemoProfileBanner() }

            // Selected Worker
            item {
                Text("1. Selected Professional (Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(candidateWorkers.take(12), key = { it.id }) { w ->
                        val active = w.id == selectedWorker.id
                        Surface(
                            color = if (active) DeepOceanBlue else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .border(1.dp, if (active) DeepOceanBlue else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedWorkerId = w.id
                                    serviceName = w.subcategories.firstOrNull() ?: w.profession
                                    budgetText = w.priceBreakdown.estimatedTotalInr.toString()
                                }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                                WorkerPortraitAvatar(w.name, w.avatarSeed, w.categoryGroup, w.photoUri, size = 40.dp, showDemoCornerTag = false)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(w.name, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else DeepOceanBlue)
                                    Text("₹${w.startingPriceInr} • ${w.locality}", style = MaterialTheme.typography.labelSmall, color = if (active) MountainMint else LagoonTeal)
                                }
                            }
                        }
                    }
                }
            }

            // Optional multi-worker quote request
            item {
                val otherChoices = candidateWorkers.filter { it.id != selectedWorker.id && it.categoryGroup == selectedWorker.categoryGroup }.take(4)
                if (otherChoices.isNotEmpty()) {
                    Text("Optional: Also invite other nearby quotes", style = MaterialTheme.typography.labelLarge, color = LagoonTeal)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(otherChoices, key = { it.id }) { w ->
                            val added = additionalWorkerIds.contains(w.id)
                            FilterChip(
                                selected = added,
                                onClick = {
                                    if (added) additionalWorkerIds.remove(w.id) else additionalWorkerIds.add(w.id)
                                },
                                label = { Text("${w.name.split(" ").first()} (₹${w.startingPriceInr})") }
                            )
                        }
                    }
                }
            }

            // Service & Problem Description
            item {
                Text("2. Service Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service Needed") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe the work or issue") },
                    placeholder = { Text("E.g., Kitchen sink pipe leak or bedroom AC cooling low...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("request_description_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (attachmentUri != null) "Photo Attached (Tap to Change)" else "Attach Issue Photo (Photo Picker)")
                }
                if (attachmentUri != null) {
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = attachmentUri,
                        contentDescription = "Selected issue photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }

            // Schedule & Location
            item {
                Text("3. Location & Preferred Slot", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = MorningMist,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLocationSelect)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = DeepOceanBlue)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(snapshot.customerLocation.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("PIN ${snapshot.customerLocation.pinCode} • Tap to change", style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Today", "Tomorrow", "This Weekend", "Next Week")) { d ->
                        FilterChip(selected = selectedDate == d, onClick = { selectedDate = d }, label = { Text(d) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("8:00 AM – 10:00 AM", "10:00 AM – 12:00 PM", "2:00 PM – 4:00 PM", "4:30 PM – 6:30 PM")) { t ->
                        FilterChip(selected = selectedTime == t, onClick = { selectedTime = t }, label = { Text(t) })
                    }
                }
            }

            // Budget & Price Breakdown Approval
            item {
                Text("4. Transparent Cost & Approval", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Indicative Customer Budget (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = NaturalSand.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Indicative Quote Summary (${selectedWorker.pricingMethod.label})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Starting visit: ₹${breakdown.startingPriceInr} • Labour: ₹${breakdown.labourChargesInr} • Materials est: ₹${breakdown.materialChargesInr} • Travel: ₹${breakdown.transportChargesInr}", style = MaterialTheme.typography.bodySmall)
                        Text("Estimated Total: ₹${breakdown.estimatedTotalInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Switch(checked = urgentRequest, onCheckedChange = { urgentRequest = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Mark as Urgent Home-Service Request", style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { priceApproved = !priceApproved }
                ) {
                    Checkbox(checked = priceApproved, onCheckedChange = { priceApproved = it })
                    Text(
                        text = "I understand this creates a guest-accessible DEMO simulation booking with transparent ₹ pricing.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (!validationError.isNullOrBlank()) {
                item {
                    Text(validationError!!, color = EmergencyCoral, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            item {
                Button(
                    onClick = {
                        when {
                            serviceName.isBlank() -> validationError = "Please enter the service needed."
                            description.trim().length < 5 -> validationError = "Please describe the problem in at least 5 characters."
                            !priceApproved -> validationError = "Please confirm the transparent pricing & demo notice."
                            else -> {
                                validationError = null
                                val extras = candidateWorkers.filter { additionalWorkerIds.contains(it.id) }
                                onSubmitRequest(
                                    serviceName.trim(),
                                    selectedWorker.categoryGroup.title,
                                    selectedWorker,
                                    extras,
                                    description.trim(),
                                    attachmentUri?.toString(),
                                    snapshot.customerLocation,
                                    selectedDate,
                                    selectedTime,
                                    budgetText.toIntOrNull() ?: breakdown.estimatedTotalInr,
                                    urgentRequest
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (urgentRequest) EmergencyCoral else DeepOceanBlue
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_service_request_button")
                ) {
                    Text("Submit Service Request (Guest OK)")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmationScreen(
    bookingId: String,
    bookings: List<BookingEntity>,
    onTrackBooking: (String, String) -> Unit,
    onGoHome: () -> Unit
) {
    val booking = bookings.firstOrNull { it.id == bookingId } ?: bookings.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Confirmed") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TropicalForestGreen,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        if (booking == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateView("Booking not found", "Return home to start a new service request.", "Back Home", onGoHome)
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
                        text = "DEMO SIMULATION MODE — No real technician is dispatched. Save your Reference & 4-digit PIN below to test guest booking tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepOceanBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp).fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Confirmed", tint = MountainMint, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Booking Reference", style = MaterialTheme.typography.labelLarge, color = MountainMint)
                        Text(booking.bookingRef, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "Guest Verification PIN: ${booking.verificationCode}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Request Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        Text("Service: ${booking.serviceName} (${booking.categoryName})")
                        Text("Assigned Demo Pro: ${booking.workerName}")
                        Text("Location: ${booking.locality}, ${booking.district}")
                        Text("Schedule: ${booking.preferredDate} • ${booking.preferredTime}")
                        Text("Estimated Total: ₹${booking.estimatedTotalInr} (Budget: ₹${booking.budgetInr})", fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                    }
                }
            }

            item {
                Button(
                    onClick = { onTrackBooking(booking.bookingRef, booking.verificationCode) },
                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirmation_track_button")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Track Booking Timeline")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Return to Home")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTrackingScreen(
    initialRef: String,
    initialPin: String,
    lookupState: TrackingLookupState,
    allBookings: List<BookingEntity>,
    actionMessage: String?,
    onBack: () -> Unit,
    onLookup: (String, String) -> Unit,
    onSelectBooking: (BookingEntity) -> Unit,
    onSimulateNextStep: (BookingEntity) -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    onSubmitReview: (BookingEntity, String, Int) -> Unit
) {
    var refInput by remember(initialRef) { mutableStateOf(initialRef) }
    var pinInput by remember(initialPin) { mutableStateOf(initialPin) }
    var reviewText by remember { mutableStateOf("") }
    var reviewStars by remember { mutableIntStateOf(5) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Service Request") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Guest Booking Verification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        Text("No account required. Enter your Booking Reference and 4-digit PIN.", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = refInput,
                                onValueChange = { refInput = it },
                                label = { Text("Booking Ref") },
                                placeholder = { Text("KL-2026-1234") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f).testTag("tracking_ref_input")
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("4-Digit PIN") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("tracking_pin_input")
                            )
                        }
                        Button(
                            onClick = { onLookup(refInput, pinInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("tracking_lookup_button")
                        ) {
                            Text("Verify & Track Booking")
                        }
                    }
                }
            }

            if (allBookings.isNotEmpty()) {
                item {
                    Text("Recent Local Requests", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allBookings.take(6), key = { it.id }) { b ->
                            FilterChip(
                                selected = (lookupState as? TrackingLookupState.Found)?.booking?.id == b.id,
                                onClick = {
                                    refInput = b.bookingRef
                                    pinInput = b.verificationCode
                                    onSelectBooking(b)
                                },
                                label = { Text("${b.bookingRef} (${b.parsedStatus().label})") }
                            )
                        }
                    }
                }
            }

            if (!actionMessage.isNullOrBlank()) {
                item {
                    Surface(color = MorningMist, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(actionMessage, style = MaterialTheme.typography.bodyMedium, color = DeepOceanBlue, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            when (lookupState) {
                is TrackingLookupState.Idle -> Unit
                is TrackingLookupState.NotFound -> {
                    item {
                        EmptyStateView("Booking Not Verified", lookupState.message)
                    }
                }
                is TrackingLookupState.Found -> {
                    val booking = lookupState.booking
                    val status = booking.parsedStatus()
                    val timelineSteps = BookingStatus.entries.filter { it != BookingStatus.CANCELLED }

                    item {
                        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text(booking.bookingRef, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                                        Text("${booking.serviceName} • ${booking.workerName}", style = MaterialTheme.typography.bodyMedium, color = LagoonTeal)
                                    }
                                    Surface(
                                        color = if (status == BookingStatus.CANCELLED) EmergencyTint else MorningMist,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = status.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (status == BookingStatus.CANCELLED) EmergencyCoral else DeepOceanBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                HorizontalDivider()

                                timelineSteps.forEach { step ->
                                    val reached = status != BookingStatus.CANCELLED && status.stepIndex >= step.stepIndex
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(if (reached) TropicalForestGreen else MaterialTheme.colorScheme.outline)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = step.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (status == step) FontWeight.Bold else FontWeight.Normal,
                                            color = if (reached) DeepOceanBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (status != BookingStatus.COMPLETED && status != BookingStatus.CANCELLED) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { onSimulateNextStep(booking) },
                                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                            modifier = Modifier.weight(1.3f).minimumInteractiveComponentSize().testTag("simulate_next_step_button")
                                        ) {
                                            Text(if (status == BookingStatus.QUOTATION_RECEIVED) "Approve Quote & Next" else "Simulate Next Step")
                                        }
                                        OutlinedButton(
                                            onClick = { onCancelBooking(booking) },
                                            modifier = Modifier.weight(0.8f).minimumInteractiveComponentSize()
                                        ) {
                                            Text("Cancel")
                                        }
                                    }
                                }

                                if (status == BookingStatus.COMPLETED) {
                                    HorizontalDivider()
                                    if (booking.customerReview.isNullOrBlank()) {
                                        Text("Leave a Post-Completion Review", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            (1..5).forEach { star ->
                                                IconButton(onClick = { reviewStars = star }) {
                                                    Icon(
                                                        Icons.Default.Star,
                                                        contentDescription = "$star stars",
                                                        tint = if (star <= reviewStars) AmberBadge else MaterialTheme.colorScheme.outline
                                                    )
                                                }
                                            }
                                        }
                                        OutlinedTextField(
                                            value = reviewText,
                                            onValueChange = { reviewText = it },
                                            label = { Text("Share your feedback") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                onSubmitReview(booking, reviewText.ifBlank { "Great demo service experience!" }, reviewStars)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Submit Review")
                                        }
                                    } else {
                                        Text("Your Review (${booking.customerRating ?: 5} ★): ${booking.customerReview}", style = MaterialTheme.typography.bodyMedium, color = TropicalForestGreen)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyServiceScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestUrgent: (String?, String?) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    val snapshot = (uiState as? MarketplaceUiState.Success)?.data
    val urgentWorkers = remember(snapshot) {
        snapshot?.nearbyWorkers?.filter { it.worker.isEmergencyEligible }.orEmpty()
    }
    val urgentServices = listOf("Electricians", "Plumbers", "AC Repair", "Refrigerator Repair", "Car Mechanics", "Two-Wheeler Mechanics")

    val context = LocalContext.current
    var showCallDialog by remember { mutableStateOf(false) }

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text("Call National Emergency 112?") },
            text = { Text("You are about to initiate a direct phone call to India National Emergency Response Number 112 (Police, Fire, Ambulance). Do you wish to proceed?") },
            confirmButton = {
                Button(
                    onClick = {
                        showCallDialog = false
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // fallback if dialer intent unavailable
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyCoral)
                ) {
                    Text("Proceed to Call 112")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCallDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Urgent Home-Service Request") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmergencyCoral,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Prominent Call 112 Action Button
            item {
                Button(
                    onClick = { showCallDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyCoral),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("CALL NATIONAL EMERGENCY 112", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Mandatory prominent non-112 safety disclaimer
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmergencyTint),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, EmergencyCoral, RoundedCornerShape(18.dp))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Warning, contentDescription = "Emergency Disclaimer", tint = EmergencyCoral, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("NOT FOR LIFE-THREATENING EMERGENCIES", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmergencyCoral)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "For medical, fire, police, gas explosion, or life-safety emergencies, call India National Emergency Number 112 immediately. KERA LOCAL urgent requests are for home/appliance/vehicle repairs only (demo mode).",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B1E17)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = EmergencyCoral, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Public Emergency Helpline: 112 (Police / Fire / Ambulance)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmergencyCoral)
                            }
                        }
                    }
                }
            }

            item {
                Text("Select Urgent Home Repair Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(urgentServices) { svc ->
                        Button(
                            onClick = { onRequestUrgent(urgentWorkers.firstOrNull()?.worker?.id, svc) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyCoral),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.ElectricBolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(svc)
                        }
                    }
                }
            }

            if (snapshot != null) {
                item {
                    Text(
                        text = "${urgentWorkers.size} Urgent-Eligible Demo Pros within ${snapshot.radiusKm} km of ${snapshot.customerLocation.locality}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepOceanBlue
                    )
                }

                if (urgentWorkers.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No urgent-eligible demo pros in ${snapshot.radiusKm} km",
                            subtitle = "Submit a general urgent request or widen your location radius.",
                            actionLabel = "Submit Urgent Request",
                            onActionClick = { onRequestUrgent(null, "Urgent Home Repair") }
                        )
                    }
                } else {
                    items(urgentWorkers, key = { it.worker.id }) { item ->
                        WorkerCard(
                            item = item,
                            isFavourite = snapshot.favouriteIds.contains(item.worker.id),
                            isCompared = snapshot.compareWorkers.any { it.worker.id == item.worker.id },
                            onClick = { onOpenWorkerProfile(item.worker.id) },
                            onToggleFavourite = { onToggleFavourite(item, snapshot.favouriteIds.contains(item.worker.id)) },
                            onToggleCompare = { onToggleCompare(item.worker.id) },
                            onRequestClick = { onRequestUrgent(item.worker.id, item.worker.subcategories.firstOrNull()) }
                        )
                    }
                }
            }
        }
    }
}
