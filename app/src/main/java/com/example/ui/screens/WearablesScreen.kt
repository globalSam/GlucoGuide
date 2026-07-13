package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WearableDevice
import com.example.ui.HealthViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WearablesScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val devices by viewModel.wearableDevices.collectAsState()
    val scope = rememberCoroutineScope()

    // Sync state map to simulate sync loading indicators
    val syncStates = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.SettingsInputAntenna, contentDescription = null, tint = TealAccent)
                    Text("Wireless Device Registry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Link your CGM sensors, insulin pumps, or smart trackers to sync health readings seamlessly into GlucoGuide.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Available Integrations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("wearables_list")
        ) {
            item {
                // --- DEXCOM G7 ⇄ OMNIPOD 5 CLOSED LOOP STATUS PANEL ---
                val isG7Connected = devices.any { it.id == "dexcom" && it.isConnected }
                val isPodConnected = devices.any { it.id == "omnipod" && it.isConnected }
                val closedLoopActive = isG7Connected && isPodConnected

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (closedLoopActive) Emerald500.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (closedLoopActive) Emerald500.copy(alpha = 0.3f) else Slate800
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .testTag("closed_loop_status_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Loop,
                                    contentDescription = null,
                                    tint = if (closedLoopActive) Emerald500 else Color.Gray,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Dexcom G7 ⇄ Omnipod 5 Link",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Mode Badge
                            Surface(
                                color = if (closedLoopActive) Emerald500.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                color = if (closedLoopActive) Emerald500 else Color.Gray,
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            )
                                    )
                                    Text(
                                        text = if (closedLoopActive) "Automated AID" else "Manual Mode",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (closedLoopActive) Emerald400 else Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Telemetry Visual Path
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (closedLoopActive) Emerald500.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Dexcom G7 Node
                            Surface(
                                color = if (isG7Connected) Emerald500.copy(alpha = 0.12f) else Slate800.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isG7Connected) Emerald500.copy(alpha = 0.25f) else Slate700)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Dexcom G7", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, color = if (isG7Connected) Emerald400 else Slate400)
                                    Text("Active Sensor", style = MaterialTheme.typography.labelSmall, color = if (isG7Connected) Emerald400.copy(alpha = 0.7f) else Slate500)
                                }
                            }

                            // Telemetry Signal Flow Arrows
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f).height(1.dp).background(if (closedLoopActive) Emerald500 else Slate700))
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Telemetry Link",
                                    tint = if (closedLoopActive) Emerald500 else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Box(modifier = Modifier.weight(1f).height(1.dp).background(if (closedLoopActive) Emerald500 else Slate700))
                            }

                            // Omnipod 5 Node
                            Surface(
                                color = if (isPodConnected) Indigo400.copy(alpha = 0.12f) else Slate800.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isPodConnected) Indigo400.copy(alpha = 0.25f) else Slate700)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Omnipod 5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, color = if (isPodConnected) Indigo400 else Slate400)
                                    Text("Insulin Pump", style = MaterialTheme.typography.labelSmall, color = if (isPodConnected) Indigo400.copy(alpha = 0.7f) else Slate500)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Status Description
                        Text(
                            text = if (closedLoopActive) {
                                "Closed-Loop algorithm is currently running. Real-time interstitial glucose readings from your Dexcom G7 are successfully driving basal insulin rate adjustments every 5 minutes on the Omnipod 5 to optimize your time-in-range."
                            } else {
                                "Smart closed-loop automated insulin delivery is currently suspended. To activate, please verify both Dexcom G7 CGM and Omnipod 5 Pump are connected below."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Status checklist & efficiency metrics
                        if (closedLoopActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Emerald500.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Target Range", style = MaterialTheme.typography.labelSmall, color = Slate400)
                                    Text("110 mg/dL (Tight)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Emerald400)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Link Quality", style = MaterialTheme.typography.labelSmall, color = Slate400)
                                    Text("100% (Excellent)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Emerald400)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("AID Algorithm", style = MaterialTheme.typography.labelSmall, color = Slate400)
                                    Text("SmartRate™ v2", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Emerald400)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (isG7Connected) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (isG7Connected) Emerald500 else Color.Gray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Dexcom G7",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isG7Connected) MaterialTheme.colorScheme.onSurface else Color.Gray
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (isPodConnected) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (isPodConnected) Emerald500 else Color.Gray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Omnipod 5",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPodConnected) MaterialTheme.colorScheme.onSurface else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(devices, key = { it.id }) { device ->
                val isSyncing = syncStates[device.id] ?: false

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Device Icon
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        if (device.isConnected) TealAccent.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                                        shape = MaterialTheme.shapes.medium
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (device.isConnected) Icons.Filled.BluetoothConnected else Icons.Outlined.Sensors,
                                    contentDescription = null,
                                    tint = if (device.isConnected) TealAccent else Color.Gray,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (device.isConnected) "Status: Connected (Cloud Linked)" else "Status: Disconnected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (device.isConnected) TealAccent else Color.Gray,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Connection Switch
                            Switch(
                                checked = device.isConnected,
                                onCheckedChange = { isChecked ->
                                    viewModel.toggleWearableConnection(device.id, isChecked)
                                },
                                modifier = Modifier.testTag("switch_${device.id}")
                            )
                        }

                        // Sync Metadata details
                        AnimatedVisibility(visible = device.isConnected) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Telemetry stream: Live (Every 5 min)", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = if (device.lastSyncedTimestamp != null) {
                                                "Last synced: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(device.lastSyncedTimestamp))}"
                                            } else {
                                                "Last synced: Never"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (isSyncing) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = TealAccent)
                                            Text("Syncing...", style = MaterialTheme.typography.labelSmall, color = TealAccent)
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    syncStates[device.id] = true
                                                    delay(2000) // simulated network delay
                                                    syncStates[device.id] = false
                                                    // Trigger connection toggle to record a new synced reading!
                                                    viewModel.toggleWearableConnection(device.id, true)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("sync_button_${device.id}")
                                        ) {
                                            Icon(Icons.Filled.Sync, contentDescription = "Sync", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Sync Now", style = MaterialTheme.typography.labelSmall)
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
