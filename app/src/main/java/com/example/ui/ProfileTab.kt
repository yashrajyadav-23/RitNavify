package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusSpot
import com.example.viewmodel.CampusViewModel

@Composable
fun ProfileTab(
    viewModel: CampusViewModel,
    onNavigateToLocationTab: () -> Unit
) {
    val favoriteSpots by viewModel.favoriteSpots.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Guest Profile Header Card (No login required)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(32.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Icon placeholder
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6750A4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Y", // Initial
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Yashraj Yadav",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "RIT Campus Companion (Local Profile)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(title = "Favorites", value = "${favoriteSpots.size}")
                        ProfileStatItem(title = "Auth Mode", value = "Guest (Offline)")
                        ProfileStatItem(title = "RIT Wing", value = "Engineering")
                    }
                }
            }
        }

        // Saved / Frequently Visited spots section
        item {
            Text(
                text = "Frequently Visited Spots",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B20),
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )
        }

        if (favoriteSpots.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                    shape = RoundedCornerShape(32.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(28.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "No Saved Spots",
                            tint = Color(0xFFCAC4D0),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No Saved Spots Yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Text(
                            text = "Go to the 'Location' search tab, select any classroom or lab, and tap the bookmark ribbon to list them here for quick transit.",
                            fontSize = 12.sp,
                            color = Color(0xFF49454F),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        } else {
            items(favoriteSpots) { spot ->
                SavedSpotCard(
                    spot = spot,
                    onFocusOnMap = {
                        viewModel.selectSpot(spot)
                        onNavigateToLocationTab()
                    },
                    onRemove = {
                        viewModel.toggleSaveSpot(spot)
                    }
                )
            }
        }

        // Campus Offline Navigation guide
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                shape = RoundedCornerShape(32.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.8f)),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Guidance Info",
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "RitNavify Offline Guidance",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "1. Internet connection is optional. Coordinates, map shapes, events, and saved favorites are cached dynamically locally on standard device memory.\n" +
                               "2. Real-time GPS coordinates updates and distance details require Fused Location permissions (Standard system prompt).\n" +
                               "3. If indoor accuracy is poor, enable 'Demo Walk' simulation on Home Tab to preview campus paths and arrivals.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF49454F),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D1B20)
        )
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF49454F)
        )
    }
}

@Composable
fun SavedSpotCard(
    spot: CampusSpot,
    onFocusOnMap: () -> Unit,
    onRemove: () -> Unit
) {
    val bentoContainerColor = when (spot.type) {
        com.example.data.SpotType.LAB -> Color(0xFFE8DEF8)        // Soft Lavender
        com.example.data.SpotType.CLASSROOM -> Color(0xFFFFD8E4)  // Soft Pink
        com.example.data.SpotType.AMENITY -> Color(0xFFD3E3FD)    // Soft Blue
        com.example.data.SpotType.OFFICE -> Color(0xFFF3EDF7)     // Soft Grey
    }

    val bentoBorderColor = when (spot.type) {
        com.example.data.SpotType.LAB -> Color(0xFFD0BCFF)
        com.example.data.SpotType.CLASSROOM -> Color(0xFFF9BBD0)
        com.example.data.SpotType.AMENITY -> Color(0xFFA8C7FA)
        com.example.data.SpotType.OFFICE -> Color(0xFFCAC4D0)
    }

    val bentoTextColor = when (spot.type) {
        com.example.data.SpotType.LAB -> Color(0xFF1D1B20)
        com.example.data.SpotType.CLASSROOM -> Color(0xFF31111D)
        com.example.data.SpotType.AMENITY -> Color(0xFF041E49)
        com.example.data.SpotType.OFFICE -> Color(0xFF1D1B20)
    }

    val bentoSubTextColor = when (spot.type) {
        com.example.data.SpotType.LAB -> Color(0xFF49454F)
        com.example.data.SpotType.CLASSROOM -> Color(0xFF5E3F4C)
        com.example.data.SpotType.AMENITY -> Color(0xFF2B4365)
        com.example.data.SpotType.OFFICE -> Color(0xFF49454F)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bentoContainerColor),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, bentoBorderColor.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bentoBorderColor.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = "Saved place icon",
                    tint = bentoTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spot.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = bentoTextColor
                )
                Text(
                    text = "${spot.getFloorString()} • ${spot.department}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = bentoSubTextColor
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onFocusOnMap) {
                    Icon(
                        imageVector = Icons.Default.Directions,
                        contentDescription = "Map view direction",
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Unsave spot",
                        tint = Color(0xFFB3261E),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
