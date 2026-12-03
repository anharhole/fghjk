package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.model.KeralaLocations
import com.example.model.SavedAddressDoc
import com.example.model.UserProfileDoc
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.KeraLocalLogo
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.NaturalSand
import com.example.ui.theme.OceanNavy
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.MarketplaceUiState
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileScreen(
    currentUser: FirebaseUser?,
    userProfileState: CloudUiState<UserProfileDoc?>,
    savedAddressesState: CloudUiState<List<SavedAddressDoc>>,
    marketplaceState: MarketplaceUiState,
    bookings: List<BookingEntity>,
    accessibilityMode: Boolean,
    authLoading: Boolean,
    authMessage: String?,
    onOpenSignIn: () -> Unit,
    onOpenCreateAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFavourites: () -> Unit,
    onOpenTracking: (String, String) -> Unit,
    onOpenHelpSupport: () -> Unit,
    onSignOut: () -> Unit,
    onSaveProfile: (String, String, String, String, Boolean) -> Unit,
    onAddAddress: (SavedAddressDoc) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSyncLocalToCloud: () -> Unit,
    onDismissAuthMessage: () -> Unit
) {
    val snapshot = (marketplaceState as? MarketplaceUiState.Success)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Profile & Account") },
                actions = {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.minimumInteractiveComponentSize().testTag("profile_settings_button")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepOceanBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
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
            if (!authMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = MorningMist,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onDismissAuthMessage)
                    ) {
                        Text(authMessage, style = MaterialTheme.typography.bodyMedium, color = DeepOceanBlue, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            if (currentUser == null) {
                // Guest Mode Card (optional sign-in never forced)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepOceanBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = MountainMint, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Guest Mode Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("Browse, compare & book freely without an account.", style = MaterialTheme.typography.bodySmall, color = MorningMist)
                                }
                            }
                            Text(
                                text = "Sign in optionally with Google if you want cloud-synced saved addresses, favourites, and booking backup across devices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MorningMist
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenSignIn,
                                    colors = ButtonDefaults.buttonColors(containerColor = TropicalForestGreen),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("profile_sign_in_button")
                                ) {
                                    Text("Sign In")
                                }
                                OutlinedButton(
                                    onClick = onOpenCreateAccount,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("profile_create_account_button")
                                ) {
                                    Text("Create Account")
                                }
                            }
                        }
                    }
                }
            } else {
                // Signed-in Google Profile keyed by currentUser.uid
                item {
                    key(currentUser.uid) {
                        val cloudProfile = (userProfileState as? CloudUiState.Success)?.data
                        var displayName by remember(cloudProfile, currentUser.uid) {
                            mutableStateOf(cloudProfile?.displayName ?: currentUser.displayName ?: "Kera Customer")
                        }
                        var phone by remember(cloudProfile, currentUser.uid) {
                            mutableStateOf(cloudProfile?.phone ?: "")
                        }

                        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Signed In (Google Cloud Sync)", style = MaterialTheme.typography.labelMedium, color = TropicalForestGreen, fontWeight = FontWeight.Bold)
                                        Text(currentUser.email ?: "Google Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                                    }
                                    IconButton(onClick = onSignOut, modifier = Modifier.minimumInteractiveComponentSize()) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = DeepOceanBlue)
                                    }
                                }

                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = { displayName = it },
                                    label = { Text("Display Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Optional Phone Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            onSaveProfile(
                                                displayName,
                                                phone,
                                                snapshot?.customerLocation?.locality ?: "Edappally",
                                                snapshot?.customerLocation?.district ?: "Ernakulam",
                                                accessibilityMode
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Text("Save Profile")
                                    }
                                    OutlinedButton(
                                        onClick = onSyncLocalToCloud,
                                        enabled = !authLoading,
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Sync Data")
                                    }
                                }
                            }
                        }
                    }
                }

                // Cloud Saved Addresses (when signed in)
                item {
                    key(currentUser.uid) {
                        var addrLabel by remember { mutableStateOf("Home") }
                        var addrLine by remember { mutableStateOf("") }
                        var addrPin by remember { mutableStateOf(snapshot?.customerLocation?.pinCode ?: "682024") }
                        val addresses = (savedAddressesState as? CloudUiState.Success)?.data.orEmpty()

                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Saved Kerala Addresses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                                addresses.forEach { addr ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${addr.label} • ${addr.locality}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("${addr.addressLine}, ${addr.district} (${addr.pinCode})", style = MaterialTheme.typography.bodySmall)
                                        }
                                        IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Address")
                                        }
                                    }
                                    HorizontalDivider()
                                }
                                OutlinedTextField(value = addrLabel, onValueChange = { addrLabel = it }, label = { Text("Label (Home / Office)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = addrLine, onValueChange = { addrLine = it }, label = { Text("House / Street Details") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = addrPin, onValueChange = { addrPin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("6-Digit PIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedButton(
                                    onClick = {
                                        if (addrLine.trim().length >= 3 && addrPin.length == 6) {
                                            onAddAddress(
                                                SavedAddressDoc(
                                                    label = addrLabel.ifBlank { "Home" },
                                                    addressLine = addrLine.trim(),
                                                    locality = snapshot?.customerLocation?.locality ?: "Edappally",
                                                    district = snapshot?.customerLocation?.district ?: "Ernakulam",
                                                    pinCode = addrPin,
                                                    latitude = snapshot?.customerLocation?.latitude ?: 10.0261,
                                                    longitude = snapshot?.customerLocation?.longitude ?: 76.3125
                                                )
                                            )
                                            addrLine = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Add Address to Cloud")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Links (Favourites, Booking History, Settings, Help)
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileNavRow(
                            icon = Icons.Default.Favorite,
                            title = "Favourite Workers (${snapshot?.favouriteIds?.size ?: 0})",
                            subtitle = "Saved local & cloud professionals",
                            onClick = onOpenFavourites
                        )
                        HorizontalDivider()
                        ProfileNavRow(
                            icon = Icons.Default.QrCode2,
                            title = "Booking History & Guest Tracking (${bookings.size})",
                            subtitle = "Track by Reference & 4-digit PIN",
                            onClick = { onOpenTracking("", "") }
                        )
                        HorizontalDivider()
                        ProfileNavRow(
                            icon = Icons.Default.Settings,
                            title = "Settings, Accessibility & Admin Tools",
                            subtitle = "Accessibility mode, radius & demo controls",
                            onClick = onOpenSettings
                        )
                        HorizontalDivider()
                        ProfileNavRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "Customer Support & Help",
                            subtitle = "How demo mode, pricing & PIN tracking work",
                            onClick = onOpenHelpSupport
                        )
                    }
                }
            }

            if (bookings.isNotEmpty()) {
                item {
                    Text("Recent Requests", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                }
                items(bookings.take(5), key = { it.id }) { b ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTracking(b.bookingRef, b.verificationCode) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${b.bookingRef} • ${b.serviceName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${b.workerName} • PIN ${b.verificationCode}", style = MaterialTheme.typography.bodySmall, color = LagoonTeal)
                            }
                            Surface(color = MorningMist, shape = RoundedCornerShape(8.dp)) {
                                Text(b.parsedStatus().label, style = MaterialTheme.typography.labelSmall, color = DeepOceanBlue, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = LagoonTeal)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    isCreateAccount: Boolean,
    authLoading: Boolean,
    authMessage: String?,
    onBack: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isCreateAccount) "Create KERA LOCAL Account" else "Sign In (Optional)") },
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
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(DeepOceanBlue, OceanNavy, LagoonTeal)), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeraLocalLogo()
                    Text(
                        text = if (isCreateAccount) "Optional Account Creation" else "Optional Customer Sign-In",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Sign-in is never mandatory. You can browse services, compare prices, and book professionals as a Guest anytime. Signing in with Google syncs your saved Kerala addresses, favourites, and bookings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorningMist
                    )
                }
            }

            if (!authMessage.isNullOrBlank()) {
                Surface(color = MorningMist, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(authMessage, style = MaterialTheme.typography.bodyMedium, color = DeepOceanBlue, modifier = Modifier.padding(12.dp))
                }
            }

            GoogleSignInButton(
                isLoading = authLoading,
                label = if (isCreateAccount) "Continue with Google to Create Account" else "Sign in with Google",
                onClick = onGoogleSignIn
            )

            OutlinedButton(
                onClick = onContinueAsGuest,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("continue_as_guest_button")
            ) {
                Text("Continue Without Account (Guest Mode)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    accessibilityMode: Boolean,
    notificationsEnabled: Boolean,
    currentRadiusKm: Int,
    onBack: () -> Unit,
    onToggleAccessibility: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onChangeRadius: (Int) -> Unit,
    onOpenLocationSimulator: () -> Unit,
    onOpenProviderDashboard: () -> Unit,
    onOpenAdminConsole: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Accessibility") },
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = DeepOceanBlue)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Accessibility Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Larger readable text and high-contrast light palette", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = accessibilityMode,
                                onCheckedChange = onToggleAccessibility,
                                modifier = Modifier.testTag("settings_accessibility_switch")
                            )
                        }
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = LagoonTeal)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Smart Booking Notifications", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Show status & quotation alerts in notification tray", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = notificationsEnabled, onCheckedChange = onToggleNotifications)
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Default Search Radius", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(KeralaLocations.supportedRadiiKm) { km ->
                                FilterChip(selected = currentRadiusKm == km, onClick = { onChangeRadius(km) }, label = { Text("$km km") })
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenLocationSimulator,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open Kerala Location & Demo Simulator")
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MorningMist.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onOpenProviderDashboard)
                            .padding(16.dp)
                            .testTag("settings_provider_portal_card")
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = DeepOceanBlue, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Provider Portal & Dashboard", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            Text("Manage profile, pricing, availability, and live location sharing", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NaturalSand.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onOpenAdminConsole)
                            .padding(16.dp)
                            .testTag("settings_admin_console_card")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DeepOceanBlue, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin & Demo Database Console", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            Text("Manage demo workers, bookings & DB health diagnostics (Passcode: KERA2026)", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(
    onBack: () -> Unit,
    onOpenTracking: () -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    val faqs = listOf(
        "Are the service providers real?" to "Currently all worker profiles are clearly labeled fictional demonstration profiles so you can test every feature across Kerala. Real providers will replace demo data when onboarding opens.",
        "Do I need an account to book a service?" to "No. KERA LOCAL lets guests browse, compare prices, request services, and track bookings using a Booking Reference and 4-digit Verification PIN.",
        "How are distances calculated?" to "Every professional has stored Kerala latitude and longitude coordinates. Distances update dynamically using the Haversine formula whenever you use GPS, select a locality, or change radius.",
        "What about emergency home requests?" to "Urgent Home-Service Requests are only for plumbing, electrical, appliance, or vehicle breakdowns. For medical, fire, or police emergencies, call 112 immediately."
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Support & Help") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(faqs) { (q, a) ->
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(q, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                        Text(a, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenTracking, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text("Track a Booking")
                    }
                    Button(
                        onClick = onOpenAiAssistant,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text("Ask AI Assistant")
                    }
                }
            }
        }
    }
}
