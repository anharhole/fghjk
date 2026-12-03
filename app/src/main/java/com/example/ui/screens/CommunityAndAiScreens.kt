package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HaversineDistance
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerWithDistance
import com.example.ui.components.DemoProfileBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WorkerCard
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyTint
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.MountainMint
import com.example.ui.theme.OceanNavy
import com.example.viewmodel.AiChatMessage
import com.example.viewmodel.AiStreamState
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    uiState: MarketplaceUiState,
    messages: List<AiChatMessage>,
    streamState: AiStreamState,
    selectedMode: String,
    selectedLanguage: String,
    selectedImageBitmap: android.graphics.Bitmap?,
    isListening: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onDismissError: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onQuickRequest: () -> Unit,
    onSelectMode: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectImage: (android.graphics.Bitmap?) -> Unit,
    onToggleListening: (Boolean) -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenAdminTesting: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snapshot = (uiState as? MarketplaceUiState.Success)?.data

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = android.graphics.ImageDecoder.decodeBitmap(
                    android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                )
                onSelectImage(bitmap)
            } catch (e: Exception) {
                Log.e("AiAssistant", "Failed to load image", e)
            }
        }
    }

    val smartModes = listOf(
        "Ask COCO", "Fix My Problem", "Find Nearby", "Smart Estimate",
        "Learning Mode", "HomeCare Planner", "Project Planner",
        "Language Bridge", "Booking Companion", "Vision Mode"
    )

    val languages = listOf("English", "Malayalam", "Hindi")

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("COCO AI 5.0 ULTIMATE") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenPlanner, modifier = Modifier.minimumInteractiveComponentSize().testTag("menu_planner")) {
                        Icon(Icons.Default.DateRange, contentDescription = "HomeCare Planner", tint = Color.White)
                    }
                    IconButton(onClick = onOpenMemory, modifier = Modifier.minimumInteractiveComponentSize().testTag("menu_memory")) {
                        Icon(Icons.Default.Storage, contentDescription = "Memory & Preferences", tint = Color.White)
                    }
                    IconButton(onClick = onOpenAdminTesting, modifier = Modifier.minimumInteractiveComponentSize().testTag("menu_admin_testing")) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "AI Testing Dashboard", tint = Color.White)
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
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Smart Modes row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.background(MorningMist.copy(alpha = 0.4f))
            ) {
                items(smartModes) { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode) },
                        modifier = Modifier.testTag("mode_chip_$mode")
                    )
                }
            }

            // Language selector row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Language: ", style = MaterialTheme.typography.labelMedium, color = DeepOceanBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(languages) { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang) },
                            modifier = Modifier.testTag("lang_chip_$lang")
                        )
                    }
                }
            }

            // Chat Messages list
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = if (msg.isUser) DeepOceanBlue else MorningMist.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (msg.attachedImage != null) {
                                    androidx.compose.foundation.Image(
                                        bitmap = msg.attachedImage.asImageBitmap(),
                                        contentDescription = "Attached Photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) Color.White else DeepOceanBlue
                                )
                                if (msg.matchedWorkers.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("Matched Nearby Demo Pros:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LagoonTeal)
                                    Spacer(Modifier.height(6.dp))
                                    msg.matchedWorkers.forEach { wItem ->
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 6.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onOpenWorkerProfile(wItem.worker.id) }
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(10.dp)
                                            ) {
                                                Text("${wItem.worker.name} (${wItem.worker.profession})", style = MaterialTheme.typography.labelMedium, color = DeepOceanBlue, modifier = Modifier.weight(1f))
                                                Text("₹${wItem.worker.startingPriceInr} • ${HaversineDistance.formatDistance(wItem.distanceKm)}", style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (streamState) {
                    is AiStreamState.Loading -> {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = LagoonTeal)
                                Text("COCO AI is analyzing ($selectedMode)...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    is AiStreamState.Streaming -> {
                        item {
                            Surface(color = MorningMist.copy(alpha = 0.7f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                                Text(streamState.partialText, style = MaterialTheme.typography.bodyMedium, color = DeepOceanBlue, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                    is AiStreamState.Error -> {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = EmergencyTint), shape = RoundedCornerShape(14.dp)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(streamState.message, style = MaterialTheme.typography.bodySmall, color = EmergencyCoral)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = onDismissError) { Text("Dismiss") }
                                        Button(
                                            onClick = onQuickRequest,
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Open Quick Request")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is AiStreamState.Idle -> Unit
                }
            }

            // Attached image preview if any
            if (selectedImageBitmap != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MorningMist)
                        .padding(8.dp)
                ) {
                    androidx.compose.foundation.Image(
                        bitmap = selectedImageBitmap.asImageBitmap(),
                        contentDescription = "Preview",
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Photo attached for COCO Vision analysis", style = MaterialTheme.typography.bodySmall, color = DeepOceanBlue, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onSelectImage(null) }) {
                        Icon(Icons.Default.Clear, contentDescription = "Remove")
                    }
                }
            }

            // Voice listening active banner
            if (isListening) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmergencyCoral.copy(alpha = 0.15f))
                        .padding(8.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = EmergencyCoral)
                    Spacer(Modifier.width(8.dp))
                    Text("COCO Live Voice listening active... Speak now.", style = MaterialTheme.typography.bodySmall, color = EmergencyCoral, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { onToggleListening(false) }) {
                        Text("Stop")
                    }
                }
            }

            // Input bar with Voice, Vision & Send
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_vision_upload")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Upload Photo for Vision", tint = LagoonTeal)
                }

                IconButton(
                    onClick = {
                        val next = !isListening
                        onToggleListening(next)
                        if (next) {
                            onSendMessage("Voice Input: I need help with a home repair or booking.")
                        }
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_voice_toggle")
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Live Voice", tint = if (isListening) EmergencyCoral else DeepOceanBlue)
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask COCO ($selectedMode)...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("ai_input_field")
                )
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() || selectedImageBitmap != null) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeepOceanBlue)
                        .testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalTalentHubScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    var filterGroup by remember { mutableStateOf<ServiceCategoryGroup?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kerala Local Talent Hub") },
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
        if (snapshot == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Loading local talent...")
            }
            return@Scaffold
        }

        val talent = remember(snapshot.localTalentWorkers, filterGroup) {
            snapshot.localTalentWorkers.filter { filterGroup == null || it.worker.categoryGroup == filterGroup }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_kera_talent_banner),
                            contentDescription = "Local Talent Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(130.dp)
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Skilled Neighbours & Micro-Businesses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            Text("Support local tutors, bridal artists, mural painters, sadya caterers, tailors, and photographers across Kerala.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item { DemoProfileBanner() }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = filterGroup == null, onClick = { filterGroup = null }, label = { Text("All Talent (${snapshot.localTalentWorkers.size})") })
                    }
                    items(listOf(ServiceCategoryGroup.BEAUTY_PERSONAL, ServiceCategoryGroup.EVENTS, ServiceCategoryGroup.EDUCATION, ServiceCategoryGroup.DAILY_NEEDS, ServiceCategoryGroup.HOME_SERVICES)) { g ->
                        FilterChip(
                            selected = filterGroup == g,
                            onClick = { filterGroup = if (filterGroup == g) null else g },
                            label = { Text(g.title) }
                        )
                    }
                }
            }

            if (talent.isEmpty()) {
                item {
                    EmptyStateView("No talent profiles in this filter", "Clear category filter to see all featured Kerala talent.")
                }
            } else {
                items(talent, key = { it.worker.id }) { item ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteWorkersScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onExploreServices: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onRequestWorker: (String) -> Unit,
    onToggleFavourite: (WorkerWithDistance, Boolean) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Favourites") },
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
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (snapshot == null || snapshot.favouriteWorkers.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No saved workers yet",
                        subtitle = "Tap the heart icon on any demo professional to save them here for quick booking later (no login needed).",
                        actionLabel = "Browse Services",
                        onActionClick = onExploreServices
                    )
                }
            } else {
                items(snapshot.favouriteWorkers, key = { it.worker.id }) { item ->
                    WorkerCard(
                        item = item,
                        isFavourite = true,
                        isCompared = snapshot.compareWorkers.any { it.worker.id == item.worker.id },
                        onClick = { onOpenWorkerProfile(item.worker.id) },
                        onToggleFavourite = { onToggleFavourite(item, true) },
                        onToggleCompare = { onToggleCompare(item.worker.id) },
                        onRequestClick = { onRequestWorker(item.worker.id) }
                    )
                }
            }
        }
    }
}
