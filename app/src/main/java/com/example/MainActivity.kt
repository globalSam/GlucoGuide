package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.HealthViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HealthViewModel by viewModels {
        HealthViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                GlucoGuideApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlucoGuideApp(viewModel: HealthViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600

    val tabs = listOf(
        NavigationItem("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavigationItem("Logs", Icons.Filled.List, Icons.Outlined.List),
        NavigationItem("Meds", Icons.Filled.Medication, Icons.Outlined.Medication),
        NavigationItem("Devices", Icons.Filled.Sensors, Icons.Outlined.Sensors),
        NavigationItem("Reports", Icons.Filled.Description, Icons.Outlined.Description),
        NavigationItem("Chat Portal", Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "GlucoGuide",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (!isWideScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("bottom_nav")
                ) {
                    tabs.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            modifier = Modifier.testTag("nav_item_$index")
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("side_nav_rail")
                ) {
                    tabs.forEachIndexed { index, item ->
                        NavigationRailItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            modifier = Modifier.testTag("nav_item_$index")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    AppScreenContent(
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        onNavigateToTab = { selectedTab = it }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AppScreenContent(
                    selectedTab = selectedTab,
                    viewModel = viewModel,
                    onNavigateToTab = { selectedTab = it }
                )
            }
        }
    }
}

@Composable
fun AppScreenContent(
    selectedTab: Int,
    viewModel: HealthViewModel,
    onNavigateToTab: (Int) -> Unit
) {
    when (selectedTab) {
        0 -> DashboardScreen(
            viewModel = viewModel,
            onNavigateToChat = { onNavigateToTab(5) },
            onNavigateToMeds = { onNavigateToTab(2) },
            onNavigateToWearables = { onNavigateToTab(3) },
            onNavigateToLogs = { onNavigateToTab(1) }
        )
        1 -> LogsScreen(
            viewModel = viewModel
        )
        2 -> MedicationScreen(
            viewModel = viewModel
        )
        3 -> WearablesScreen(
            viewModel = viewModel
        )
        4 -> ReportsScreen(
            viewModel = viewModel
        )
        5 -> ChatScreen(
            viewModel = viewModel
        )
    }
}

data class NavigationItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
