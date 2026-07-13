package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MedicationEntry
import com.example.ui.HealthViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val medicationEntries by viewModel.medicationEntries.collectAsState()

    var showAddMedDialog by remember { mutableStateOf(false) }

    val totalMeds = medicationEntries.size
    val takenMeds = medicationEntries.count { it.isTaken }
    val adherencePercent = if (totalMeds > 0) (takenMeds.toFloat() / totalMeds) else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Adherence Status Header
        Card(
            colors = CardDefaults.cardColors(containerColor = TealAccent.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Today's Adherence",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TealAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$takenMeds of $totalMeds medications logged taken",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { adherencePercent },
                        modifier = Modifier.fillMaxWidth(),
                        color = TealAccent,
                        trackColor = TealAccent.copy(alpha = 0.2f)
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { adherencePercent },
                        modifier = Modifier.size(56.dp),
                        color = TealAccent,
                        trackColor = TealAccent.copy(alpha = 0.2f),
                        strokeWidth = 6.dp
                    )
                    Text(
                        text = "${(adherencePercent * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TealAccent
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Medication Checklist",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { showAddMedDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                modifier = Modifier.testTag("add_medication_action")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Reminder")
            }
        }

        // Checklist List
        if (medicationEntries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Medication, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.5f))
                    Text("No medication reminders scheduled.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("medication_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(medicationEntries, key = { it.id }) { med ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (med.isTaken) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checked or unchecked circle
                            IconButton(
                                onClick = { viewModel.toggleMedicationTaken(med) },
                                modifier = Modifier.testTag("check_med_${med.id}")
                            ) {
                                Icon(
                                    imageVector = if (med.isTaken) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline,
                                    contentDescription = "Toggle status",
                                    tint = if (med.isTaken) TealAccent else Color.Gray,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = med.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (med.isTaken) Color.Gray else Color.Unspecified
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${med.dosage} • ${med.type}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (med.reminderTime != null) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ) {
                                            Text(med.reminderTime, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp))
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteMedicationEntry(med.id) },
                                modifier = Modifier.testTag("delete_med_${med.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete Reminder",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- ADD MEDICATION DIALOG ---
    if (showAddMedDialog) {
        var medName by remember { mutableStateOf("") }
        var dosage by remember { mutableStateOf("") }
        val medTypes = listOf("Insulin", "Oral Medication", "Other Therapy")
        var selectedType by remember { mutableStateOf("Insulin") }
        var isTypeExpanded by remember { mutableStateOf(false) }
        var reminderTimeText by remember { mutableStateOf("08:00") } // simple text for time

        AlertDialog(
            onDismissRequest = { showAddMedDialog = false },
            title = { Text("Add Scheduled Medication") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = medName,
                        onValueChange = { medName = it },
                        label = { Text("Medication Name (e.g. Humalog, Metformin)") },
                        modifier = Modifier.fillMaxWidth().testTag("med_name_input")
                    )

                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage / Instructions (e.g. 5 Units, 500mg)") },
                        modifier = Modifier.fillMaxWidth().testTag("med_dosage_input")
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isTypeExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Type: $selectedType")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.Add, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = isTypeExpanded,
                            onDismissRequest = { isTypeExpanded = false }
                        ) {
                            medTypes.forEach { typeOption ->
                                DropdownMenuItem(
                                    text = { Text(typeOption) },
                                    onClick = {
                                        selectedType = typeOption
                                        isTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reminderTimeText,
                        onValueChange = { reminderTimeText = it },
                        label = { Text("Reminder Time (HH:MM format, e.g. 18:30)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (medName.isNotBlank() && dosage.isNotBlank()) {
                            viewModel.addMedicationEntry(
                                name = medName,
                                dosage = dosage,
                                type = selectedType,
                                reminderTime = reminderTimeText.takeIf { it.isNotBlank() }
                            )
                            showAddMedDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_medication_button")
                ) {
                    Text("Add Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
