package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BloodPressureEntry
import com.example.data.FoodEntry
import com.example.data.GlucoseEntry
import com.example.ui.HealthViewModel
import com.example.ui.theme.*
import androidx.compose.material.icons.filled.Favorite
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LogsScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val glucoseEntries by viewModel.glucoseEntries.collectAsState()
    val foodEntries by viewModel.foodEntries.collectAsState()
    val bloodPressureEntries by viewModel.bloodPressureEntries.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Glucose History", "Food & Nutrition", "Blood Pressure")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Segmented Control
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                    modifier = Modifier.testTag("logs_tab_$index")
                ) {
                    Text(label)
                }
            }
        }

        // List display based on selected tab
        AnimatedContent(targetState = selectedTab, label = "tab_fade") { tabIndex ->
            when (tabIndex) {
                0 -> GlucoseLogsTab(
                    entries = glucoseEntries,
                    onDelete = { viewModel.deleteGlucoseEntry(it) }
                )
                1 -> FoodLogsTab(
                    entries = foodEntries,
                    onDelete = { viewModel.deleteFoodEntry(it) }
                )
                2 -> BloodPressureLogsTab(
                    entries = bloodPressureEntries,
                    onDelete = { viewModel.deleteBloodPressureEntry(it) }
                )
            }
        }
    }
}

@Composable
fun GlucoseLogsTab(
    entries: List<GlucoseEntry>,
    onDelete: (Int) -> Unit
) {
    if (entries.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.5f))
                Text("No blood glucose logs recorded", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("glucose_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                val statusColor = when {
                    entry.reading < 70f -> LowGlucose
                    entry.reading <= 140f -> NormalGlucose
                    entry.reading <= 180f -> ElevatedGlucose
                    else -> DangerGlucose
                }

                val statusText = when {
                    entry.reading < 70f -> "Hypo (<70)"
                    entry.reading <= 140f -> "Target"
                    entry.reading <= 180f -> "High"
                    else -> "Hyper (>180)"
                }

                val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Color strip indicating level
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(50.dp)
                                .background(statusColor, shape = MaterialTheme.shapes.small)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${entry.reading.toInt()} mg/dL",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                                Badge(
                                    containerColor = statusColor.copy(alpha = 0.15f),
                                    contentColor = statusColor
                                ) {
                                    Text(statusText, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$dateStr • ${entry.mealContext}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!entry.notes.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Notes: ${entry.notes}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Light
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDelete(entry.id) },
                            modifier = Modifier.testTag("delete_glucose_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete Log",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodLogsTab(
    entries: List<FoodEntry>,
    onDelete: (Int) -> Unit
) {
    if (entries.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Restaurant, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.5f))
                Text("No food logs recorded", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("food_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!entry.notes.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Notes: ${entry.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Food info chip
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Badge(
                                containerColor = ElevatedGlucose.copy(alpha = 0.15f),
                                contentColor = ElevatedGlucose
                            ) {
                                Text(
                                    text = "${entry.carbsGrams.toInt()}g Carbs",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (entry.calories != null) {
                                Text(
                                    text = "${entry.calories.toInt()} kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDelete(entry.id) },
                            modifier = Modifier.testTag("delete_food_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete Log",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BloodPressureLogsTab(
    entries: List<BloodPressureEntry>,
    onDelete: (Int) -> Unit
) {
    if (entries.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = Color.Gray.copy(alpha = 0.5f)
                )
                Text("No blood pressure logs recorded", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("bp_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                val bpColor = when {
                    entry.systolic >= 180 || entry.diastolic >= 120 -> DangerGlucose
                    entry.systolic >= 140 || entry.diastolic >= 90 -> DangerGlucose
                    entry.systolic >= 130 || entry.diastolic >= 80 -> ElevatedGlucose
                    entry.systolic >= 120 -> ElevatedGlucose
                    else -> NormalGlucose
                }

                val bpCategory = when {
                    entry.systolic >= 180 || entry.diastolic >= 120 -> "Hypertensive Crisis"
                    entry.systolic >= 140 || entry.diastolic >= 90 -> "Stage 2 Hypertension"
                    entry.systolic >= 130 || entry.diastolic >= 80 -> "Stage 1 Hypertension"
                    entry.systolic >= 120 -> "Elevated BP"
                    else -> "Normal BP"
                }

                val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(54.dp)
                                .background(bpColor, shape = MaterialTheme.shapes.small)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${entry.systolic}/${entry.diastolic}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = bpColor
                                )
                                Badge(
                                    containerColor = bpColor.copy(alpha = 0.15f),
                                    contentColor = bpColor
                                ) {
                                    Text(
                                        text = bpCategory,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$dateStr" + if (entry.pulse != null) " • Pulse: ${entry.pulse} bpm" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!entry.notes.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Notes: ${entry.notes}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Light
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDelete(entry.id) },
                            modifier = Modifier.testTag("delete_bp_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete Log",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}
