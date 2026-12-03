package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.ui.theme.TropicalForestGreen
import com.example.viewmodel.UserMemoryPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CocoMemoryScreen(
    userMemory: UserMemoryPreferences,
    onBack: () -> Unit,
    onUpdateMemory: (UserMemoryPreferences) -> Unit,
    onClearMemory: () -> Unit
) {
    var categoriesInput by remember { mutableStateOf(userMemory.preferredCategories.joinToString(", ")) }
    var localitiesInput by remember { mutableStateOf(userMemory.preferredLocalities.joinToString(", ")) }
    var notificationsEnabled by remember { mutableStateOf(userMemory.notificationEnabled) }
    var languageInput by remember { mutableStateOf(userMemory.preferredLanguage) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("COCO AI Memory & Personalisation") },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MorningMist.copy(alpha = 0.3f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Privacy-Controlled Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepOceanBlue)
                            Text("COCO remembers your approved preferences locally to tailor service suggestions.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }

                    OutlinedTextField(
                        value = categoriesInput,
                        onValueChange = { categoriesInput = it },
                        label = { Text("Preferred Service Categories (comma separated)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = localitiesInput,
                        onValueChange = { localitiesInput = it },
                        label = { Text("Preferred Localities (comma separated)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = languageInput,
                        onValueChange = { languageInput = it },
                        label = { Text("Preferred Language (English, Malayalam, Hindi)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enable Contextual Reminders", style = MaterialTheme.typography.bodyLarge, color = DeepOceanBlue)
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it },
                            modifier = Modifier.testTag("switch_notifications")
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val cats = categoriesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                val locs = localitiesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                onUpdateMemory(
                                    UserMemoryPreferences(
                                        preferredCategories = cats,
                                        preferredLocalities = locs,
                                        notificationEnabled = notificationsEnabled,
                                        preferredLanguage = languageInput
                                    )
                                )
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TropicalForestGreen),
                            modifier = Modifier.weight(1f).testTag("btn_save_memory")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Preferences")
                        }

                        OutlinedButton(
                            onClick = {
                                onClearMemory()
                                categoriesInput = ""
                                localitiesInput = ""
                                languageInput = "English"
                                notificationsEnabled = true
                            },
                            modifier = Modifier.weight(1f).testTag("btn_clear_memory")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Clear Memory", color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
