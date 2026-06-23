package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusData
import com.example.data.CampusSpot
import com.example.data.SpotType
import com.example.viewmodel.CampusViewModel

enum class CampusViewMode {
    DIRECTORY,
    OFFLINE_MAP
}

// Model for elegant RIT Academic Departments matching the official website list
data class RitDepartment(
    val id: String,
    val name: String,
    val code: String,
    val description: String,
    val established: String,
    val intake: String,
    val labsCount: Int,
    val logoText: String,
    val accentColor: Color,
    val mapLatitude: Double,
    val mapLongitude: Double
)

// Model representing structural blueprint rooms inside each floor level
data class BlueprintRoom(
    val id: String,
    val name: String,
    val shortName: String,
    val type: String,
    val description: String,
    val isToilet: Boolean = false,
    val isSmall: Boolean = false,
    val isGirls: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationTab(
    viewModel: CampusViewModel
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isNavigating by viewModel.isNavigatingTo.collectAsState()
    var activeViewMode by remember { mutableStateOf(CampusViewMode.DIRECTORY) }

    // Department navigation sub-history
    var selectedDepartment by remember { mutableStateOf<RitDepartment?>(null) }
    var selectedFloor by remember { mutableStateOf(3) } // Default to 3rd Floor as requested
    var selectedRoom by remember { mutableStateOf<BlueprintRoom?>(null) }

    // RIT Rajarambapu departments list
    val ritDepartments = remember {
        listOf(
            RitDepartment(
                id = "electrical",
                name = "Department of Electrical Engineering",
                code = "EE",
                description = "Core domain specializing in electrical systems, power electronics, renewable networks, smart grid calibration, solar systems, and machine automation.",
                established = "1983",
                intake = "60 Seats",
                labsCount = 12,
                logoText = "⚡",
                accentColor = Color(0xFF0284C7), // Electric Blue
                mapLatitude = 17.046550,
                mapLongitude = 74.269450
            ),
            RitDepartment(
                id = "cse",
                name = "Department of Computer Science & Engineering",
                code = "CSE",
                description = "Pioneering computing education offering high-performance labs in artificial intelligence, deep learning layers, virtual registries, and decentralized databases.",
                established = "1994",
                intake = "120 Seats",
                labsCount = 15,
                logoText = "💻",
                accentColor = Color(0xFF8B5CF6), // Royal Purple
                mapLatitude = 17.046800,
                mapLongitude = 74.268700
            ),
            RitDepartment(
                id = "mechanical",
                name = "Department of Mechanical Engineering",
                code = "ME",
                description = "Spacious machinery workshop bays teaching physical structures, automated CAD/CAM technical simulations, thermal engineering, and CNC installations.",
                established = "1983",
                intake = "120 Seats",
                labsCount = 14,
                logoText = "⚙️",
                accentColor = Color(0xFFF59E0B), // Vibrant Amber
                mapLatitude = 17.045800,
                mapLongitude = 74.269700
            ),
            RitDepartment(
                id = "civil",
                name = "Department of Civil Engineering",
                code = "CE",
                description = "Smart construction engineering, geo-tectonic surveys, environmental designing, concrete durability analysis, and modern hydraulic fluid workshops.",
                established = "2001",
                intake = "60 Seats",
                labsCount = 9,
                logoText = "🏗️",
                accentColor = Color(0xFF10B981), // Emerald Green
                mapLatitude = 17.046150,
                mapLongitude = 74.269300
            ),
            RitDepartment(
                id = "entc",
                name = "Department of Electronics & Telecommunication",
                code = "E&TC",
                description = "Wireless signals engineering, embedded system designs, sub-micron VLSI layouts, RF antennas, and Internet of Things telemetry calibration units.",
                established = "1991",
                intake = "60 Seats",
                labsCount = 10,
                logoText = "📡",
                accentColor = Color(0xFFEC4899), // Deep Pink
                mapLatitude = 17.046750,
                mapLongitude = 74.269600
            ),
            RitDepartment(
                id = "csit",
                name = "Department of Computer Science & Information Technology",
                code = "CS&IT",
                description = "Modern web engines, network stack protocols, cloud data databases, secure cryptography layers, and smart mobile software engineering.",
                established = "2019",
                intake = "60 Seats",
                labsCount = 8,
                logoText = "🛡️",
                accentColor = Color(0xFF06B6D4), // Cyan
                mapLatitude = 17.046900,
                mapLongitude = 74.268900
            ),
            RitDepartment(
                id = "robotics",
                name = "Department of Robotics & Automation",
                code = "RA",
                description = "Autonomous mechanical arms, embedded pneumatic systems, sensor integrations, automated fabrication loops, and physical cybernetics engineering.",
                established = "2021",
                intake = "60 Seats",
                labsCount = 5,
                logoText = "🤖",
                accentColor = Color(0xFF6366F1), // Indigo
                mapLatitude = 17.046200,
                mapLongitude = 74.269500
            )
        )
    }

    // Filtered departments based on query
    val filteredDepts = remember(searchQuery) {
        ritDepartments.filter { dept ->
            dept.name.contains(searchQuery, ignoreCase = true) ||
                    dept.code.contains(searchQuery, ignoreCase = true) ||
                    dept.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
    ) {
        if (selectedDepartment == null) {
            // RIT DEPARTMENTS LIST VIEW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Box
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search departments (Electrical, CSE...)", color = Color(0xFF49454F)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .border(BorderStroke(1.dp, Color(0xFFCAC4D0)), RoundedCornerShape(32.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF3EDF7),
                        unfocusedContainerColor = Color(0xFFF3EDF7),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20)
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = Color(0xFF49454F)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    tint = Color(0xFF49454F)
                                )
                            }
                        }
                    },
                    singleLine = true
                )

                // Quick Categories pill row
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = searchQuery.isEmpty(),
                            onClick = { viewModel.setSearchQuery("") },
                            label = { Text("All RIT Branches", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFFF3EDF7),
                                selectedContainerColor = Color(0xFFEADDFF),
                                selectedLabelColor = Color(0xFF21005D),
                                labelColor = Color(0xFF49454F)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = searchQuery.isEmpty(),
                                borderColor = Color(0xFFCAC4D0),
                                selectedBorderColor = Color(0xFF6750A4),
                                borderWidth = 1.dp
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = searchQuery.equals("electrical", ignoreCase = true),
                            onClick = { viewModel.setSearchQuery("electrical") },
                            label = { Text("Electrical Core", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFFF3EDF7),
                                selectedContainerColor = Color(0xFFEADDFF),
                                selectedLabelColor = Color(0xFF21005D),
                                labelColor = Color(0xFF49454F)
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = searchQuery.contains("computer", ignoreCase = true) || searchQuery.contains("cse", ignoreCase = true),
                            onClick = { viewModel.setSearchQuery("computer") },
                            label = { Text("Computing Labs", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFFF3EDF7),
                                selectedContainerColor = Color(0xFFEADDFF),
                                selectedLabelColor = Color(0xFF21005D),
                                labelColor = Color(0xFF49454F)
                            )
                        )
                    }
                }

                // Departments List
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (filteredDepts.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 50.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOff,
                                        contentDescription = "No results",
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("No departments found matching search query", color = Color(0xFF64748B), fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        items(filteredDepts) { dept ->
                            DepartmentCardItem(
                                dept = dept,
                                onExploreBlueprint = {
                                    selectedDepartment = dept
                                    selectedFloor = 3 // Standard starting point
                                    selectedRoom = null
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // INTERACTIVE BLUEPRINT PANEL FOR SELECTED DEPARTMENT
            selectedDepartment?.let { dept ->
                DepartmentBlueprintPanel(
                    dept = dept,
                    selectedFloor = selectedFloor,
                    selectedRoom = selectedRoom,
                    onFloorChange = { floorNum ->
                        selectedFloor = floorNum
                        selectedRoom = null
                    },
                    onRoomSelect = { room ->
                        selectedRoom = room
                    },
                    onBackPress = {
                        selectedDepartment = null
                        selectedRoom = null
                    },
                    onLocateOnMap = {
                        // Truncated/Ignored since mapping is removed
                    }
                )
            }
        }
    }
}

@Composable
fun DepartmentCardItem(
    dept: RitDepartment,
    onExploreBlueprint: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = dept.accentColor.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, dept.accentColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExploreBlueprint() }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Round Emoji Avatar Icon
                Surface(
                    color = dept.accentColor.copy(alpha = 0.15f),
                    shape = CircleShape,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = dept.logoText,
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dept.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = dept.accentColor.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = dept.code,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = dept.accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Est. ${dept.established} • ${dept.labsCount} Labs",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF49454F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = dept.description,
                fontSize = 13.sp,
                color = Color(0xFF49454F),
                lineHeight = 18.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(color = dept.accentColor.copy(alpha = 0.15f))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Groups,
                        contentDescription = "Intake Seats",
                        tint = dept.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Intake: ${dept.intake}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF49454F)
                    )
                }

                Button(
                    onClick = onExploreBlueprint,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dept.accentColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = "View Blueprints",
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "EXPLORE BLUEPRINTS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DepartmentBlueprintPanel(
    dept: RitDepartment,
    selectedFloor: Int,
    selectedRoom: BlueprintRoom?,
    onFloorChange: (Int) -> Unit,
    onRoomSelect: (BlueprintRoom) -> Unit,
    onBackPress: () -> Unit,
    onLocateOnMap: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackPress) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back to list",
                    tint = dept.accentColor
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = dept.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1D1B20)
                )
                Text(
                    text = "Offline Building Blueprint Visualizer",
                    fontSize = 11.sp,
                    color = Color(0xFF49454F)
                )
            }
        }

        // Section header
        Text(
            text = "I. BUILDING CROSS-SECTION ELEVATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = dept.accentColor,
            letterSpacing = 1.sp
        )

        // SQUARE BLUE BLUEPRINT ELEVATION BOX (DIVIDED INTO 4 FLOOR CHANNELS PROPERLY)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Blueprint Navy Dark
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(6.dp),
            border = BorderStroke(2.dp, Color(0xFF38BDF8)), // Luminous cyan contour border
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Technical header overlay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DRAFT DIAGRAM: ${dept.code}-CORP-HQ",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                    Text(
                        text = "STATUS: RE-CONNECTED (OFFLINE)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = Color(0xFF34D399) // green
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // The 4-Floor Division Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val floors = listOf(
                        Pair(3, "3rd Floor Level (Classrooms & Washrooms)"),
                        Pair(2, "2nd Floor Level (Faculty & Power Labs)"),
                        Pair(1, "1st Floor Level (HOD Cabin & Computing)"),
                        Pair(0, "Ground Floor Level (Heavy Transformers & Machine Hall)")
                    )

                    floors.forEach { (floorNum, floorLabel) ->
                        val isCurrent = selectedFloor == floorNum
                        val bandColor = if (isCurrent) Color(0xFF0369A1).copy(alpha = 0.5f) else Color.Transparent
                        val strokeColor = if (isCurrent) Color(0xFF38BDF8) else Color(0xFF1E293B)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bandColor)
                                .border(BorderStroke(1.dp, strokeColor), RoundedCornerShape(8.dp))
                                .clickable { onFloorChange(floorNum) }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCurrent) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = "Radio selector",
                                        tint = if (isCurrent) Color(0xFF38BDF8) else Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "F$floorNum - $floorLabel",
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isCurrent) Color.White else Color(0xFF94A3B8)
                                        )
                                    }
                                }

                                if (isCurrent) {
                                    Surface(
                                        color = Color(0xFF0284C7),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "ACTIVE PLAN",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section header
        Text(
            text = "II. ${selectedFloor}RD FLOOR DETAILED SCHEMATIC MAP",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = dept.accentColor,
            letterSpacing = 1.sp
        )

        // HORIZONTAL ROOM MAP LAYOUT
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Blueprint Navy
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Legend indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF38BDF8)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Classroom (CR)", fontSize = 9.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFFACC15)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Laboratory / HOD", fontSize = 9.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFEC4899)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Washroom (WC)", fontSize = 9.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Fetch rooms dynamically based on floor level
                val floorRooms = remember(dept.id, selectedFloor) {
                    getRoomsForFloor(dept.id, selectedFloor)
                }

                if (floorRooms.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B).copy(alpha = 0.5f))
                            .border(BorderStroke(1.dp, Color(0xFF334155)), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Empty Department",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Blueprint Space Empty",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Text(
                                text = "No classrooms or locations allocated in this department.",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Scrollable Blueprint Horizontal Layout Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B).copy(alpha = 0.5f))
                            .border(BorderStroke(1.dp, Color(0xFF334155)), RoundedCornerShape(12.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Let's divide and layout: Left Wing, Central Corridor Lobby, Right Wing
                        val isFiveLeft = (dept.id == "electrical" || dept.id == "civil" || dept.id == "mechanical" || dept.id == "robotics") && selectedFloor == 3
                        val halfIndex = floorRooms.size / 2
                        val leftWingRooms = floorRooms.take(if (isFiveLeft) 5 else halfIndex)
                        val rightWingRooms = floorRooms.drop(if (isFiveLeft) 5 else halfIndex)

                        // LEFT WING PACK
                        leftWingRooms.forEach { room ->
                            val isSelected = selectedRoom?.id == room.id
                            BlueprintRoomNode(
                                room = room,
                                isSelected = isSelected,
                                accentColor = dept.accentColor,
                                onClick = { onRoomSelect(room) }
                            )
                        }

                        // CENTRAL CONCOURSE CONNECTOR (Symmetric Pivot)
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .height(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B))
                                .border(BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.MeetingRoom,
                                    contentDescription = "Corridor Lobby",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "STAIRS & ELEVATION",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8),
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Lobby Concourse",
                                    fontSize = 7.sp,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // RIGHT WING PACK
                        rightWingRooms.forEach { room ->
                            val isSelected = selectedRoom?.id == room.id
                            BlueprintRoomNode(
                                room = room,
                                isSelected = isSelected,
                                accentColor = dept.accentColor,
                                onClick = { onRoomSelect(room) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "👈 SWIPE DIRECTLY LEFT OR RIGHT TO UNLOCK BLUEPRINT DETAILS WINDOW 👉",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        // ROOM DETAILS CONSOLE
        Column(modifier = Modifier.fillMaxWidth()) {
            if (selectedRoom != null) {
                selectedRoom?.let { room ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = dept.accentColor.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, dept.accentColor.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = room.name,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF1D1B20)
                                    )
                                    Text(
                                        text = "Structural Unit: ${room.type} • Floor Level $selectedFloor",
                                        fontSize = 12.sp,
                                        color = Color(0xFF49454F),
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Surface(
                                    color = if (room.isToilet) Color(0xFFFFD8E4) else Color(0xFFEADDFF),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (room.isToilet) "OFFLINE WC" else "ROOM ID: ${room.shortName}",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        color = if (room.isToilet) Color(0xFF31111D) else Color(0xFF21005D),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = room.description,
                                fontSize = 13.sp,
                                color = Color(0xFF49454F),
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = dept.accentColor.copy(alpha = 0.15f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Interactive Guided Indoor Walk simulator
                            var indoorNavActive by remember { mutableStateOf(false) }
                            Button(
                                onClick = { indoorNavActive = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = dept.accentColor,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = "Simulate Walk Guide",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("WALK INDOOR GUIDE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (indoorNavActive) {
                                // Custom visual alert simulation HUD
                                AlertDialog(
                                    onDismissRequest = { indoorNavActive = false },
                                    confirmButton = {
                                        TextButton(onClick = { indoorNavActive = false }) {
                                            Text("DISMISS HUD", fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = "INDOOR WALK: RIT-${dept.code}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp
                                        )
                                    },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "👉 Navigation Active to Class: ${room.shortName}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = dept.accentColor
                                            )
                                            Text(
                                                text = "1. Enter the main building foyer lobby of ${dept.code}.\n" +
                                                        "2. Go up the stairs on the central corridor concourse up to Floor Level $selectedFloor.\n" +
                                                        "3. Turn ${if (room.isGirls || room.shortName == "CR-01" || room.shortName == "CR-301" || room.shortName == "CR-302" || room.shortName == "CR-303") "LEFT" else "RIGHT"} from the elevators.\n" +
                                                        "4. Walk 10 meters. Your destination '${room.name}' will be immediately on your outer wing.",
                                                fontSize = 12.sp,
                                                color = Color(0xFF1D1B20),
                                                lineHeight = 16.sp
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(24.dp),
                                    containerColor = Color(0xFFFEF7FF)
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Layers,
                                contentDescription = "Inspect Rooms",
                                tint = dept.accentColor,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Select any room node from the blueprint above to inspect technical occupancy and offline walkthrough instructions.",
                                fontSize = 12.sp,
                                color = Color(0xFF49454F),
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BlueprintRoomNode(
    room: BlueprintRoom,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val nodeWidth = if (room.isSmall) 68.dp else 94.dp
    val nodeBg = if (isSelected) {
        Color(0xFF0369A1) // Cyan highlight
    } else {
        if (room.isToilet) {
            Color(0xFF881337).copy(alpha = 0.4f) // washroom rose
        } else {
            Color(0xFF1E293B) // standard class navy grey
        }
    }

    val nodeBorderColor = if (isSelected) {
        Color(0xFF38BDF8)
    } else {
        if (room.isToilet) {
            Color(0xFFF43F5E)
        } else {
            Color(0xFF475569)
        }
    }

    Box(
        modifier = Modifier
            .width(nodeWidth)
            .height(76.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(nodeBg)
            .border(BorderStroke(1.5.dp, nodeBorderColor), RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(4.dp)
        ) {
            // Appropriate tiny icon
            Icon(
                imageVector = if (room.isToilet) {
                    if (room.isGirls) Icons.Filled.Woman else Icons.Filled.Man
                } else {
                    Icons.Outlined.MeetingRoom
                },
                contentDescription = room.shortName,
                tint = if (isSelected) Color.White else (if (room.isToilet) Color(0xFFF43F5E) else Color(0xFF94A3B8)),
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = room.shortName,
                fontSize = if (room.isSmall) 9.sp else 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (room.isToilet) "WC ROOM" else "CLASS",
                fontSize = 7.sp,
                color = if (isSelected) Color(0xFFBAE6FD) else Color(0xFF64748B),
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Simple room generation helper mapped to each floor level for specified core departments
fun getRoomsForFloor(deptId: String, floor: Int): List<BlueprintRoom> {
    if (deptId == "electrical" || deptId == "civil" || deptId == "mechanical" || deptId == "robotics") {
        return when (floor) {
            3 -> listOf(
                BlueprintRoom("gt3", "Girls Toilet WC", "G-WC", "Washroom", "Clean offline washroom building wing facility", isToilet = true, isSmall = true, isGirls = true),
                BlueprintRoom("cr401", "Classroom CR-401", "401", "Classroom", "Theory and lecture room 401"),
                BlueprintRoom("cr402", "Classroom CR-402", "402", "Classroom", "Theory and lecture room 402"),
                BlueprintRoom("cr403", "Classroom CR-403", "403", "Classroom", "Theory and lecture room 403"),
                BlueprintRoom("cr404", "Classroom CR-404", "404", "Classroom", "Theory and lecture room 404"),
                BlueprintRoom("cr405", "Classroom CR-405", "405", "Classroom", "Theory and lecture room 405"),
                BlueprintRoom("cr406", "Classroom CR-406", "406", "Classroom", "Theory and lecture room 406"),
                BlueprintRoom("cr407", "Classroom CR-407", "407", "Classroom", "Theory and lecture room 407"),
                BlueprintRoom("cr408", "Classroom CR-408", "408", "Classroom", "Theory and lecture room 408"),
                BlueprintRoom("bt3", "Boys Toilet WC", "B-WC", "Washroom", "Clean offline washroom building wing facility", isToilet = true, isSmall = true, isGirls = false)
            )
            2 -> listOf(
                BlueprintRoom("gt2", "Girls Toilet WC", "G-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = true),
                BlueprintRoom("cr301", "Classroom CR-301", "301", "Classroom", "Theory and lecture room 301"),
                BlueprintRoom("cr302", "Classroom CR-302", "302", "Classroom", "Theory and lecture room 302"),
                BlueprintRoom("cr303", "Classroom CR-303", "303", "Classroom", "Theory and lecture room 303"),
                BlueprintRoom("exam_room", "Exam Controlling Room", "Exam-Ctrl", "Admin Office", "Confidential examinations and valuations panel cell"),
                BlueprintRoom("cr304", "Classroom CR-304", "304", "Classroom", "Theory and lecture room 304"),
                BlueprintRoom("cr305", "Classroom CR-305", "305", "Classroom", "Theory and lecture room 305"),
                BlueprintRoom("cr306", "Classroom CR-306", "306", "Classroom", "Theory and lecture room 306"),
                BlueprintRoom("cr307", "Classroom CR-307", "307", "Classroom", "Theory and lecture room 307"),
                BlueprintRoom("bt2", "Boys Toilet WC", "B-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = false)
            )
            1 -> listOf(
                BlueprintRoom("gt1", "Girls Toilet WC", "G-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = true),
                BlueprintRoom("cr201", "Classroom CR-201", "201", "Classroom", "Theory and lecture room 201"),
                BlueprintRoom("cr202", "Classroom CR-202", "202", "Classroom", "Theory and lecture room 202"),
                BlueprintRoom("cr203", "Classroom CR-203", "203", "Classroom", "Theory and lecture room 203"),
                BlueprintRoom("cr204", "Classroom CR-204", "204", "Classroom", "Theory and lecture room 204"),
                BlueprintRoom("cr205", "Classroom CR-205", "205", "Classroom", "Theory and lecture room 205"),
                BlueprintRoom("cr206", "Classroom CR-206", "206", "Classroom", "Theory and lecture room 206"),
                BlueprintRoom("cr207", "Classroom CR-207", "207", "Classroom", "Theory and lecture room 207"),
                BlueprintRoom("cr208", "Classroom CR-208", "208", "Classroom", "Theory and lecture room 208"),
                BlueprintRoom("bt1", "Boys Toilet WC", "B-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = false)
            )
            else -> {
                val labPrefix = when (deptId) {
                    "civil" -> "CE-LAB"
                    "mechanical" -> "ME-LAB"
                    "robotics" -> "RA-LAB"
                    else -> "EE-LAB"
                }
                val labType = when (deptId) {
                    "civil" -> "Civil Engineering"
                    "mechanical" -> "Mechanical Engineering"
                    "robotics" -> "Robotics & Automation"
                    else -> "Electrical Engineering"
                }
                listOf(
                    BlueprintRoom("bt0", "Boys Toilet WC", "B-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = false),
                    BlueprintRoom("lab_1", "$labType Lab 1", "$labPrefix-01", "Laboratory", "Departmental physical research and calibration lab 1"),
                    BlueprintRoom("lab_2", "$labType Lab 2", "$labPrefix-02", "Laboratory", "Departmental physical research and calibration lab 2"),
                    BlueprintRoom("lab_3", "$labType Lab 3", "$labPrefix-03", "Laboratory", "Departmental physical research and calibration lab 3"),
                    BlueprintRoom("lab_4", "$labType Lab 4", "$labPrefix-04", "Laboratory", "Departmental physical research and calibration lab 4"),
                    BlueprintRoom("lab_5", "$labType Lab 5", "$labPrefix-05", "Laboratory", "Departmental physical research and calibration lab 5"),
                    BlueprintRoom("lab_6", "$labType Lab 6", "$labPrefix-06", "Laboratory", "Departmental physical research and calibration lab 6"),
                    BlueprintRoom("lab_7", "$labType Lab 7", "$labPrefix-07", "Laboratory", "Departmental physical research and calibration lab 7"),
                    BlueprintRoom("gt0", "Girls Toilet WC", "G-WC", "Washroom", "Clean offline washroom building facility", isToilet = true, isSmall = true, isGirls = true)
                )
            }
        }
    } else {
        return emptyList()
    }
}
