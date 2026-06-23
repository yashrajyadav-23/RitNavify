package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CampusData
import com.example.data.CampusEvent
import com.example.data.SpotType
import com.example.viewmodel.CampusViewModel

@Composable
fun HomeTab(
    viewModel: CampusViewModel,
    onNavigateToLocationTab: () -> Unit
) {
    val userLat by viewModel.userLatitude.collectAsState()
    val userLng by viewModel.userLongitude.collectAsState()
    val isSimulation by viewModel.isSimulationMode.collectAsState()
    val events by viewModel.campusEvents.collectAsState()
    val activeNotification by viewModel.activeNotification.collectAsState()

    var showAddEventDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFEF7FF)), // cozy light lavender theme background
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Welcome Banner & Custom Campus Graphic
            item {
                WelcomeSection()
            }

            // Active Notification Toast overlay inside Home
            item {
                AnimatedVisibility(
                    visible = activeNotification != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    activeNotification?.let { notif ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Select spot on map
                                    val targetSpot = CampusData.spots.firstOrNull { it.id == notif.spotId }
                                    if (targetSpot != null) {
                                        viewModel.selectSpot(targetSpot)
                                        onNavigateToLocationTab()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = "Active Announcement",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "LIVE APP NOTIFICATION",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = notif.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = notif.description,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { viewModel.dismissNotification() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Campus Information (Extracted authentically from RIT website check)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF4FF)),
                    shape = RoundedCornerShape(32.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFCC00), // RIT brand yellow
                                modifier = Modifier.size(12.dp)
                            ) {}
                            Text(
                                text = "Rajarambapu Institute of Tech.",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1D1B20)
                            )
                        }
                        Text(
                            text = "An Autonomous Institute Affiliated to Shivaji University, Kolhapur",
                            fontSize = 11.sp,
                            color = Color(0xFF6750A4),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 20.dp, top = 2.dp, bottom = 12.dp)
                        )

                        HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 12.dp))

                        Text(
                            text = "🏛 Legacy & Autonomy",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Established in 1983 under the visionary leadership of Loknete Rajarambapu Patil through the prestigious Kasegaon Education Society (founded in 1945). Over the past four decades, RIT has scaled academic heights as a pioneering UGC Autonomous engineering institute near Sangli, Maharashtra. The college boasts an elite NAAC Accredited 'A+' Grade and NBA certified technical programs, setting the benchmark for engineering pedagogy.",
                            fontSize = 13.sp,
                            color = Color(0xFF49454F),
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "🎯 Institutional Vision",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "To be a globally outstanding learning center, developing engineers with a blend of scientific expertise, humane value frameworks, and strong leadership roles.",
                            fontSize = 13.sp,
                            color = Color(0xFF49454F),
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "🚀 Institutional Mission",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "To produce top-tier technical and managerial professionals of high quality by imparting deep core competencies, inspiring life-long research mindsets, and encouraging robust social responsibilities under demanding international academic standards.",
                            fontSize = 13.sp,
                            color = Color(0xFF49454F),
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Events Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Campus Events",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Button(
                        onClick = { showAddEventDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFCC00), // RIT brand yellow
                            contentColor = Color(0xFF1F1B4D) // Dark Navy
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Event",
                                modifier = Modifier.size(16.dp)
                            )
                            Text("SCHEDULE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (events.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "No events scheduled",
                                tint = Color(0xFF7D5260),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No Events Scheduled",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20)
                            )
                            Text(
                                text = "Tap 'SCHEDULE' to add guest lectures, industry boot camps, sports tournaments or cultural exams.",
                                fontSize = 12.sp,
                                color = Color(0xFF49454F),
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Lazy lists of campus events
            items(events) { event ->
                CampusEventItem(
                    event = event,
                    onShowOnMap = {
                        val targetSpot = CampusData.spots.firstOrNull { it.id == event.spotId }
                        if (targetSpot != null) {
                            viewModel.selectSpot(targetSpot)
                            onNavigateToLocationTab()
                        }
                    },
                    onTriggerNotification = {
                        viewModel.triggerMockNotification(event)
                    }
                )
            }
        }

        if (showAddEventDialog) {
            AddEventDialog(
                onDismiss = { showAddEventDialog = false },
                onAdd = { title, desc, loc, dateTime, category ->
                    val newEvent = CampusEvent(
                        id = "scheduled_${System.currentTimeMillis()}",
                        title = title,
                        description = desc,
                        spotId = "", // manual spot
                        customLocationName = loc,
                        dateTime = dateTime,
                        category = category
                    )
                    viewModel.addEvent(newEvent)
                }
            )
        }
    }
}

@Composable
fun WelcomeSection() {
    Column {
        Text(
            text = "Welcome to",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6750A4).copy(alpha = 0.8f),
            modifier = Modifier.padding(start = 2.dp)
        )
        Text(
            text = "RitNavify",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF1D1B20)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Genuine college banner image from RIT Islampur generated photorealistically
        Image(
            painter = painterResource(id = R.drawable.img_college_banner),
            contentDescription = "Rajarambapu Institute of Technology Campus Banner",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(32.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun AddEventDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, desc: String, loc: String, dateTime: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tech") }
    var expandedCategory by remember { mutableStateOf(false) }

    val categories = listOf("Tech", "Academic", "Cultural", "Sports")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Schedule Campus Event",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1D1B20)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title") },
                    placeholder = { Text("e.g. Kotlin Seminar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    placeholder = { Text("Details about the event...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location Name") },
                    placeholder = { Text("e.g. CSE Seminar Hall") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Date & Time") },
                    placeholder = { Text("e.g. June 25, 10:00 AM") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Category selection dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            IconButton(onClick = { expandedCategory = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedCategory = true },
                        shape = RoundedCornerShape(12.dp)
                    )

                    DropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && location.isNotBlank() && dateTime.isNotBlank()) {
                        onAdd(title, desc, location, dateTime, category)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                shape = RoundedCornerShape(12.dp),
                enabled = title.isNotBlank() && location.isNotBlank() && dateTime.isNotBlank()
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel")
            }
        },
        containerColor = Color(0xFFFEF7FF),
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun CampusEventItem(
    event: CampusEvent,
    onShowOnMap: () -> Unit,
    onTriggerNotification: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD8E4)),
        shape = RoundedCornerShape(32.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF9BBD0).copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Category Chip
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when (event.category) {
                            "Tech" -> Color(0xFFEADDFF)
                            "Cultural" -> Color(0xFFF4B8C9)
                            "Sports" -> Color(0xFFC2F0D5)
                            else -> Color(0xFFE1E2EC)
                        },
                        contentColor = when (event.category) {
                            "Tech" -> Color(0xFF21005D)
                            "Cultural" -> Color(0xFF60002A)
                            "Sports" -> Color(0xFF00391E)
                            else -> Color(0xFF1B1B1F)
                        }
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = event.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Date Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = "Time",
                        tint = Color(0xFF7D5260),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = event.dateTime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7D5260)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = event.title,
                fontSize = 17.sp,
                color = Color(0xFF31111D),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = event.description,
                fontSize = 12.sp,
                color = Color(0xFF5E3F4C),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = "Location",
                    tint = Color(0xFFB3261E),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = event.customLocationName,
                    fontSize = 12.sp,
                    color = Color(0xFF31111D),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Trigger check-in notification preview
                IconButton(
                    onClick = onTriggerNotification,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationAdd,
                        contentDescription = "Simulate Notification alert",
                        tint = Color(0xFF7D5260),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Button(
                    onClick = onShowOnMap,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6750A4),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Explore,
                            contentDescription = "Navigate",
                            modifier = Modifier.size(14.dp)
                        )
                        Text("FIND", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
