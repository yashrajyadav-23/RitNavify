package com.example.ui

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.CampusViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

enum class CampusPages {
    HOME,
    LOCATION,
    PROFILE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun CampusApp(
    viewModel: CampusViewModel
) {
    var currentPage by remember { mutableStateOf(CampusPages.HOME) }

    // Fused Location Permissions check
    val locationPermissionState = rememberPermissionState(
        permission = Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Trigger physical updates if permissions are active or updated
    LaunchedEffect(locationPermissionState.status.isGranted, viewModel.isSimulationMode.collectAsState().value) {
        if (locationPermissionState.status.isGranted && !viewModel.isSimulationMode.value) {
            viewModel.startActualGPSLocationUpdates()
        } else {
            viewModel.stopActualGPSLocationUpdates()
        }
    }

    // Auto prompt permissions on launch purely as visual companion overlay
    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFCC00), // RIT brand yellow
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                "rit",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1F1B4D), // Dark Navy
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "RitNavify",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20) // Deep Charcoal Text
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFEF7FF), // Cozy Lavender theme background
                    titleContentColor = Color(0xFF1D1B20)
                ),
                actions = {
                    // Small quick banner representing location permission level
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (locationPermissionState.status.isGranted) Color(0xFFE8DEF8) else Color(0xFFFFD8E4),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color = if (locationPermissionState.status.isGranted) Color(0xFF10B981) else Color(0xFFB3261E),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (locationPermissionState.status.isGranted) "GPS ACTIVE" else "DEMO WALK",
                                fontSize = 8.sp,
                                color = if (locationPermissionState.status.isGranted) Color(0xFF6750A4) else Color(0xFFB3261E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7), // Light Material 3 background
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentPage == CampusPages.HOME,
                    onClick = { currentPage = CampusPages.HOME },
                    icon = {
                        Icon(
                            imageVector = if (currentPage == CampusPages.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home tab key link"
                        )
                    },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF21005D),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFEADDFF)
                    )
                )

                NavigationBarItem(
                    selected = currentPage == CampusPages.LOCATION,
                    onClick = { currentPage = CampusPages.LOCATION },
                    icon = {
                        Icon(
                            imageVector = if (currentPage == CampusPages.LOCATION) Icons.Filled.Map else Icons.Outlined.Map,
                            contentDescription = "Location navigation tab"
                        )
                    },
                    label = { Text("Location", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF21005D),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFEADDFF)
                    )
                )

                NavigationBarItem(
                    selected = currentPage == CampusPages.PROFILE,
                    onClick = { currentPage = CampusPages.PROFILE },
                    icon = {
                        Icon(
                            imageVector = if (currentPage == CampusPages.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Guest Profile and configuration"
                        )
                    },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF21005D),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFEADDFF)
                    )
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentPage) {
                CampusPages.HOME -> HomeTab(
                    viewModel = viewModel,
                    onNavigateToLocationTab = { currentPage = CampusPages.LOCATION }
                )
                CampusPages.LOCATION -> LocationTab(
                    viewModel = viewModel
                )
                CampusPages.PROFILE -> ProfileTab(
                    viewModel = viewModel,
                    onNavigateToLocationTab = { currentPage = CampusPages.LOCATION }
                )
            }
        }
    }
}
