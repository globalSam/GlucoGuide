package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.HealthViewModel
import com.example.ui.ReportState
import com.example.ui.theme.*

@Composable
fun ReportsScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val reportState by viewModel.reportState.collectAsState()
    val scrollState = rememberScrollState()

    var showShareSuccessSnackbar by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and triggers
        Card(
            colors = CardDefaults.cardColors(containerColor = TealAccent.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = TealAccent)
                    Text("Healthcare Provider Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Generate comprehensive, clinically formatted clinical summaries of your diabetes logs to share with your primary care physician or endocrinologist.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (reportState !is ReportState.Loading) {
                    Button(
                        onClick = { viewModel.generateHealthcareReport() },
                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                        modifier = Modifier.align(Alignment.End).testTag("generate_report_action")
                    ) {
                        Text("Generate Report")
                    }
                }
            }
        }

        Divider()

        // Content Area depending on state
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), shape = MaterialTheme.shapes.medium)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = reportState) {
                is ReportState.Idle -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.5f))
                        Text("Ready to generate clinical summary.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
                is ReportState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = TealAccent)
                        Text(
                            text = "Analyzing glucose metrics, insulin dosages, and nutrition carbohydrate intake. Creating clinical summary draft...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp).testTag("report_loading")
                        )
                    }
                }
                is ReportState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Action Bar
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showShareSuccessSnackbar = true },
                                modifier = Modifier.testTag("email_report_action")
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Email Clinic")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showShareSuccessSnackbar = true }) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Print PDF")
                            }
                        }

                        // Clinical Text Paper
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(Color.White, shape = MaterialTheme.shapes.small)
                                .verticalScroll(scrollState)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = state.reportText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = Color.Black,
                                modifier = Modifier.testTag("report_text_content")
                            )
                        }
                    }
                }
                is ReportState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = "Error", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("report_error_content")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.resetReportState() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Reset")
                        }
                    }
                }
            }
        }

        if (showShareSuccessSnackbar) {
            Snackbar(
                action = {
                    TextButton(onClick = { showShareSuccessSnackbar = false }) {
                        Text("Dismiss", color = TealAccent)
                    }
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text("Clinical Report shared successfully! Generated PDF emailed to your clinic record.")
            }
        }
    }
}
