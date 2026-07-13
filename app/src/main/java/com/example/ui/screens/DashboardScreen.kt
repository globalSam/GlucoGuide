package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.data.GlucoseEntry
import com.example.data.WearableDevice
import com.example.ui.HealthViewModel
import com.example.ui.components.CgmTelemetryChart
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HealthViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToMeds: () -> Unit,
    onNavigateToWearables: () -> Unit,
    onNavigateToLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glucoseEntries by viewModel.glucoseEntries.collectAsState()
    val wearableDevices by viewModel.wearableDevices.collectAsState()
    val quickInsight by viewModel.quickInsight.collectAsState()
    val bloodPressureEntries by viewModel.bloodPressureEntries.collectAsState()

    var showAddGlucoseDialog by remember { mutableStateOf(false) }
    var showAddFoodDialog by remember { mutableStateOf(false) }
    var showAddBpDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Derived statistics
    val latestReading = glucoseEntries.firstOrNull()
    val previousReading = if (glucoseEntries.size > 1) glucoseEntries[1] else null

    val trendArrow = when {
        latestReading == null || previousReading == null -> "→"
        latestReading.reading > previousReading.reading + 10f -> "↗"
        latestReading.reading < previousReading.reading - 10f -> "↘"
        else -> "→"
    }

    val statusText = when {
        latestReading == null -> "No data"
        latestReading.reading < 70f -> "Low Blood Sugar"
        latestReading.reading <= 140f -> "In Target"
        latestReading.reading <= 180f -> "Elevated"
        else -> "Dangerously High"
    }

    val statusColor = when {
        latestReading == null -> MaterialTheme.colorScheme.onSurfaceVariant
        latestReading.reading < 70f -> LowGlucose
        latestReading.reading <= 140f -> NormalGlucose
        latestReading.reading <= 180f -> ElevatedGlucose
        else -> DangerGlucose
    }

    val latestBP = bloodPressureEntries.firstOrNull()
    val bpStatusColor = when {
        latestBP == null -> MaterialTheme.colorScheme.onSurfaceVariant
        latestBP.systolic >= 180 || latestBP.diastolic >= 120 -> DangerGlucose
        latestBP.systolic >= 140 || latestBP.diastolic >= 90 -> DangerGlucose
        latestBP.systolic >= 130 || latestBP.diastolic >= 80 -> ElevatedGlucose
        latestBP.systolic >= 120 -> ElevatedGlucose
        else -> NormalGlucose
    }

    val bpStatusText = when {
        latestBP == null -> "No logs"
        latestBP.systolic >= 180 || latestBP.diastolic >= 120 -> "Hypertensive Crisis"
        latestBP.systolic >= 140 || latestBP.diastolic >= 90 -> "Hypertension Stage 2"
        latestBP.systolic >= 130 || latestBP.diastolic >= 80 -> "Hypertension Stage 1"
        latestBP.systolic >= 120 -> "Elevated BP"
        else -> "Normal BP"
    }

    val cgmConnected = wearableDevices.any { it.id == "dexcom" && it.isConnected }
    val pumpConnected = wearableDevices.any { it.id == "omnipod" && it.isConnected }
    val closedLoopActive = cgmConnected && pumpConnected

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome and Dynamic AI Insight
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI",
                        tint = TealAccent
                    )
                    Text(
                        text = "GlucoGuide Smart Insight",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = quickInsight,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.generateQuickInsight() },
                    colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Re-Analyze", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 2. CGM Live Stream / Reading Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Live CGM Stream",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (cgmConnected) NormalGlucose else Color.Gray,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                            )
                            Text(
                                text = if (cgmConnected) "Dexcom G7 Active" else "CGM Wearable Off-line",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (latestReading != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${latestReading.reading.toInt()}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = statusColor
                            )
                            Column {
                                Text("mg/dL", style = MaterialTheme.typography.labelSmall)
                                Text(trendArrow, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = statusColor)
                            }
                        }
                    } else {
                        Text("No readings", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                if (latestReading != null) {
                    Text(
                        text = "$statusText • Logged ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(latestReading.timestamp))} (${latestReading.mealContext})",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Chart View
                CgmTelemetryChart(
                    glucoseEntries = glucoseEntries,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // --- DEXCOM G7 ⇄ OMNIPOD 5 CLOSED LOOP BANNER ---
        if (closedLoopActive) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Emerald500.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToWearables() }
                    .testTag("dashboard_closed_loop_banner")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Loop,
                        contentDescription = "Closed Loop Link",
                        tint = Emerald400,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dexcom G7 ⇄ Omnipod 5: Active",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald400
                        )
                        Text(
                            text = "Automated Insulin Delivery (AID) is regulating your basal rates. Receiving CGM readings every 5 minutes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "View Details",
                        tint = Emerald400
                    )
                }
            }
        }

        // 3. Integration & Device Status side-by-side grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Omnipod / Pump Delivery
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (closedLoopActive) Emerald500.copy(alpha = 0.04f)
                                     else if (pumpConnected) Indigo950.copy(alpha = 0.2f)
                                     else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (closedLoopActive) Emerald500.copy(alpha = 0.3f)
                            else if (pumpConnected) Indigo400.copy(alpha = 0.2f)
                            else Slate800
                ),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToWearables() }
                    .testTag("omnipod_pump_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    color = if (closedLoopActive) Emerald500 else if (pumpConnected) Indigo400 else Color.Gray,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                        Text(
                            text = "Omnipod 5",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (closedLoopActive) Emerald400 else if (pumpConnected) Indigo400 else Color.Gray
                        )
                    }
                    Text(
                        text = if (closedLoopActive) "2.45 U/hr (Auto)" else if (pumpConnected) "2.45 U/hr" else "Disconnected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (closedLoopActive) Emerald400 else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (closedLoopActive) "Loop Active" else if (pumpConnected) "Manual Mode" else "Pump Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (closedLoopActive) Emerald400.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Next Dose Reminders / Medication Status
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Slate700.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToMeds() }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Next Dose",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate400,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Metformin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Scheduled Dose",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                }
            }
        }

        // Blood Pressure Status Track Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate800),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToLogs() }
                .testTag("bp_track_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Cardiovascular Health",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(bpStatusColor, shape = androidx.compose.foundation.shape.CircleShape)
                            )
                            Text(
                                text = bpStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (latestBP != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${latestBP.systolic}/${latestBP.diastolic}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = bpStatusColor
                                )
                                Text("mmHg", style = MaterialTheme.typography.labelSmall, color = Slate400)
                            }
                            if (latestBP.pulse != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = "Pulse",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${latestBP.pulse}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("bpm", style = MaterialTheme.typography.labelSmall, color = Slate400)
                                }
                            }
                        }
                    } else {
                        Text("No logs recorded", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }

                if (latestBP != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Last checked ${SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(latestBP.timestamp))}" +
                                (if (latestBP.notes.isNullOrEmpty()) "" else " • ${latestBP.notes}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Quick Actions Grid
        Text(
            text = "Self-Management Tools",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Log Glucose",
                subtitle = "Manual check",
                icon = Icons.Outlined.WaterDrop,
                color = DangerGlucose,
                onClick = { showAddGlucoseDialog = true },
                modifier = Modifier.weight(1f).testTag("log_glucose_action")
            )
            QuickActionCard(
                title = "Log Food",
                subtitle = "Track Carbs",
                icon = Icons.Outlined.Restaurant,
                color = ElevatedGlucose,
                onClick = { showAddFoodDialog = true },
                modifier = Modifier.weight(1f).testTag("log_food_action")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Log Blood Pressure",
                subtitle = "Systolic / Diastolic",
                icon = Icons.Outlined.FavoriteBorder,
                color = Color(0xFFEF4444),
                onClick = { showAddBpDialog = true },
                modifier = Modifier.weight(1f).testTag("log_bp_action")
            )
            QuickActionCard(
                title = "Adherence Reminders",
                subtitle = "Insulin & Pills",
                icon = Icons.Outlined.Medication,
                color = TealAccent,
                onClick = onNavigateToMeds,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "AI Companion",
                subtitle = "Direct advice",
                icon = Icons.Outlined.Chat,
                color = ChartLineColor,
                onClick = onNavigateToChat,
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = "Wearable Sync",
                subtitle = "Manage integration",
                icon = Icons.Outlined.Sensors,
                color = Indigo400,
                onClick = onNavigateToWearables,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // --- LOG GLUCOSE DIALOG ---
    if (showAddGlucoseDialog) {
        var readingText by remember { mutableStateOf("") }
        var notesText by remember { mutableStateOf("") }
        val mealContexts = listOf("Fasting", "Before Meal", "After Meal", "Bedtime", "Other")
        var selectedContext by remember { mutableStateOf("Fasting") }
        var isContextDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddGlucoseDialog = false },
            title = { Text("Log Blood Glucose") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = readingText,
                        onValueChange = { readingText = it },
                        label = { Text("Glucose Reading (mg/dL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("glucose_input")
                    )

                    // Custom Dropdown replacement for meal context
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isContextDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Context: $selectedContext")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = isContextDropdownExpanded,
                            onDismissRequest = { isContextDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            mealContexts.forEach { contextOption ->
                                DropdownMenuItem(
                                    text = { Text(contextOption) },
                                    onClick = {
                                        selectedContext = contextOption
                                        isContextDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val reading = readingText.toFloatOrNull()
                        if (reading != null) {
                            viewModel.addGlucoseEntry(reading, selectedContext, notesText.takeIf { it.isNotBlank() })
                            showAddGlucoseDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_glucose_button")
                ) {
                    Text("Save Log")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGlucoseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- LOG FOOD DIALOG ---
    if (showAddFoodDialog) {
        var foodNameText by remember { mutableStateOf("") }
        var carbsText by remember { mutableStateOf("") }
        var caloriesText by remember { mutableStateOf("") }
        var notesText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddFoodDialog = false },
            title = { Text("Log Food & Carbohydrates") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = foodNameText,
                        onValueChange = { foodNameText = it },
                        label = { Text("Food / Meal Name") },
                        modifier = Modifier.fillMaxWidth().testTag("food_name_input")
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbohydrates (grams)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("food_carbs_input")
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it },
                        label = { Text("Calories (kcal) - optional") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Meal notes (e.g. dinner, snack)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val carbs = carbsText.toFloatOrNull()
                        if (foodNameText.isNotBlank() && carbs != null) {
                            viewModel.addFoodEntry(
                                name = foodNameText,
                                carbsGrams = carbs,
                                calories = caloriesText.toFloatOrNull(),
                                notes = notesText.takeIf { it.isNotBlank() }
                            )
                            showAddFoodDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_food_button")
                ) {
                    Text("Save Meal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFoodDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- LOG BLOOD PRESSURE DIALOG ---
    if (showAddBpDialog) {
        var systolicText by remember { mutableStateOf("") }
        var diastolicText by remember { mutableStateOf("") }
        var pulseText by remember { mutableStateOf("") }
        var notesText by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddBpDialog = false },
            title = { Text("Log Blood Pressure") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = systolicText,
                            onValueChange = { systolicText = it },
                            label = { Text("Systolic (mmHg)") },
                            placeholder = { Text("120") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("systolic_input")
                        )
                        OutlinedTextField(
                            value = diastolicText,
                            onValueChange = { diastolicText = it },
                            label = { Text("Diastolic (mmHg)") },
                            placeholder = { Text("80") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("diastolic_input")
                        )
                    }

                    OutlinedTextField(
                        value = pulseText,
                        onValueChange = { pulseText = it },
                        label = { Text("Pulse (bpm - optional)") },
                        placeholder = { Text("72") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("pulse_input")
                    )

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth().testTag("bp_notes_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sys = systolicText.toIntOrNull()
                        val dia = diastolicText.toIntOrNull()
                        if (sys == null || dia == null) {
                            errorMessage = "Please enter valid numbers for Systolic and Diastolic pressure."
                            return@Button
                        }
                        if (sys <= 0 || dia <= 0) {
                            errorMessage = "Systolic and Diastolic values must be positive."
                            return@Button
                        }
                        viewModel.addBloodPressureEntry(
                            systolic = sys,
                            diastolic = dia,
                            pulse = pulseText.toIntOrNull(),
                            notes = notesText.trim().ifEmpty { null }
                        )
                        showAddBpDialog = false
                    },
                    modifier = Modifier.testTag("save_bp_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Slate800),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
