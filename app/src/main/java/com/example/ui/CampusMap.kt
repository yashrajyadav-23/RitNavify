package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusData
import com.example.data.CampusSpot
import com.example.viewmodel.CampusViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalTextApi::class)
@Composable
fun CampusMap(
    viewModel: CampusViewModel,
    modifier: Modifier = Modifier
) {
    val selectedSpot by viewModel.selectedSpot.collectAsState()
    val userLat by viewModel.userLatitude.collectAsState()
    val userLng by viewModel.userLongitude.collectAsState()
    val isSimulation by viewModel.isSimulationMode.collectAsState()
    val isNavigating by viewModel.isNavigatingTo.collectAsState()

    // Map gesture control states (pan and zoom)
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // Pulsing animations
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Night Space theme
    ) {
        // Base Interactive Canvas
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = constraints.maxWidth.toFloat()
            val canvasHeight = constraints.maxHeight.toFloat()

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.5f, 3.5f)
                            offsetX += pan.x * scale
                            offsetY += pan.y * scale
                        }
                    }
            ) {
                // Apply transformations (Panning & Zooming)
                drawIntoCanvas { _ ->
                    // Center pivot point
                    val midX = canvasWidth / 2
                    val midY = canvasHeight / 2

                    // Coordinate translation helpers
                    // Transform relative campus coordinates (0 to 1000) inside centered scale
                    fun toCanvasCoords(x: Float, y: Float): Offset {
                        val scaleRatio = minOf(canvasWidth, canvasHeight) / 1000f
                        val scaledX = (x - 500f) * scaleRatio * scale + midX + offsetX
                        val scaledY = (y - 500f) * scaleRatio * scale + midY + offsetY
                        return Offset(scaledX, scaledY)
                    }

                    // Convert Lat/Lng to relative canvas map coordinates
                    // Campus center: 17.046345, 74.269123
                    fun gpsToCanvasCoords(lat: Double, lng: Double): Offset {
                        // Lat/Lng scale multipliers: 0.0001 diff is roughly 10-15 meters
                        // Coordinates map to roughly center the canvas around Admin Block (500f, 480f)
                        val latOffset = (lat - CampusData.CAMPUS_LAT) * 1_000_000f // ~1000 pixels for 0.001 deg diff
                        val lngOffset = (lng - CampusData.CAMPUS_LNG) * 1_000_000f

                        val rX = 500f + lngOffset.toFloat() * 0.75f // adjust scaling skew
                        val rY = 480f - latOffset.toFloat() * 1.5f // reverse Y since North is up, Lat increases up

                        return toCanvasCoords(rX, rY)
                    }

                    // 1. Draw grid background lines
                    val scaleRatio = minOf(canvasWidth, canvasHeight) / 1000f
                    for (i in 0..10) {
                        val lineOffset = toCanvasCoords(i * 100f, 0f)
                        val lineOffset2 = toCanvasCoords(i * 100f, 1000f)
                        drawLine(
                            color = Color(0x1F94A3B8),
                            start = Offset(lineOffset.x, toCanvasCoords(0f, 0f).y),
                            end = Offset(lineOffset.x, toCanvasCoords(0f, 1000f).y),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = Color(0x1F94A3B8),
                            start = Offset(toCanvasCoords(0f, 0f).x, lineOffset.y),
                            end = Offset(toCanvasCoords(1000f, 0f).x, lineOffset.y),
                            strokeWidth = 1f
                        )
                    }

                    // 2. Draw pathways / walking roads
                    val roads = listOf(
                        // Main entrance vertical highway
                        listOf(Offset(500f, 950f), Offset(500f, 480f)),
                        // West horizontal road (CSE Wing to Canteen)
                        listOf(Offset(500f, 480f), Offset(150f, 480f), Offset(150f, 750f)),
                        // East horizontal road (ENTC Wing to Workshop)
                        listOf(Offset(500f, 480f), Offset(750f, 480f), Offset(750f, 650f)),
                        // Library pathway
                        listOf(Offset(500f, 480f), Offset(480f, 560f), Offset(520f, 820f))
                    )

                    roads.forEach { roadPath ->
                        for (idx in 0 until roadPath.size - 1) {
                            val startPt = toCanvasCoords(roadPath[idx].x, roadPath[idx].y)
                            val endPt = toCanvasCoords(roadPath[idx + 1].x, roadPath[idx + 1].y)
                            drawLine(
                                color = Color(0xFF334155),
                                start = startPt,
                                end = endPt,
                                strokeWidth = 14f * scale,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFF1E293B),
                                start = startPt,
                                end = endPt,
                                strokeWidth = 10f * scale,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // 3. Draw Campus Boundary & Landscaped Areas
                    drawCircle(
                        color = Color(0x1010B981),
                        center = toCanvasCoords(500f, 500f),
                        radius = 450f * scale * scaleRatio,
                    )

                    // 4. Draw Buildings (Geometric polygons)
                    val buildings = listOf(
                        // Admin Building
                        Triple("Director & Admin Block", Offset(500f, 480f), Color(0xFF4F46E5)),
                        // CSE & IT Wing
                        Triple("CSE & IT Wing", Offset(240f, 300f), Color(0xFF10B981)),
                        // ENTC Block
                        Triple("ENTC & Research Block", Offset(740f, 300f), Color(0xFF06B6D4)),
                        // Library Block
                        Triple("Central Library", Offset(480f, 560f), Color(0xFF8B5CF6)),
                        // Mechanical Workshop
                        Triple("Eng Workshop & CAD", Offset(730f, 630f), Color(0xFFF59E0B)),
                        // Campus Canteen
                        Triple("Canteen Oasis", Offset(150f, 750f), Color(0xFFEF4444)),
                        // Sports Complex
                        Triple("Sports Gymkhana", Offset(520f, 820f), Color(0xFFEC4899))
                    )

                    buildings.forEach { (name, center, color) ->
                        val pos = toCanvasCoords(center.x, center.y)
                        val w = 120f * scale * scaleRatio
                        val h = 80f * scale * scaleRatio

                        // 3d depth layer
                        drawRoundRect(
                            color = color.copy(alpha = 0.3f),
                            topLeft = Offset(pos.x - w / 2 + 5f, pos.y - h / 2 + 5f),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(8f * scale, 8f * scale)
                        )

                        // Main layer
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(pos.x - w / 2, pos.y - h / 2),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(8f * scale, 8f * scale),
                            style = Fill
                        )

                        // Outline layer
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.8f),
                            topLeft = Offset(pos.x - w / 2, pos.y - h / 2),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(8f * scale, 8f * scale),
                            style = Stroke(width = 1.5f * scale)
                        )

                        // Drawing micro text label inside center of building
                        if (scale >= 0.8f) {
                            val textLayoutResult = textMeasurer.measure(
                                text = AnnotatedString(name.split(" ")[0]), // short label
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = (9f * scale).coerceIn(8f, 15f).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            val textWidth = textLayoutResult.size.width
                            val textHeight = textLayoutResult.size.height
                            drawText(
                                textLayoutResult = textLayoutResult,
                                topLeft = Offset(pos.x - textWidth / 2, pos.y - textHeight / 2)
                            )
                        }
                    }

                    // 5. Draw Target Navigation Path (Glowing neon dotted line)
                    isNavigating?.let { targetSpot ->
                        val startPt = gpsToCanvasCoords(userLat, userLng)
                        val endPt = toCanvasCoords(targetSpot.mapX, targetSpot.mapY)

                        drawLine(
                            color = Color(0xFFF97316).copy(alpha = 0.4f),
                            start = startPt,
                            end = endPt,
                            strokeWidth = 6f * scale,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                        )
                        drawLine(
                            color = Color(0xFFF97316),
                            start = startPt,
                            end = endPt,
                            strokeWidth = 3f * scale,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                        )
                    }

                    // 6. Draw Highlighted Searched Spot Pin
                    selectedSpot?.let { spot ->
                        val pinPos = toCanvasCoords(spot.mapX, spot.mapY)

                        // Draw pulsing halo
                        drawCircle(
                            color = Color(0xFFF97316).copy(alpha = pulseAlpha),
                            center = pinPos,
                            radius = pulseRadius * scale
                        )

                        // Draw main circular anchor pin
                        drawCircle(
                            color = Color(0xFFFFFFFF),
                            center = pinPos,
                            radius = 11f * scale
                        )
                        drawCircle(
                            color = Color(0xFFF97316),
                            center = pinPos,
                            radius = 8f * scale
                        )
                        drawCircle(
                            color = Color.White,
                            center = pinPos,
                            radius = 3f * scale
                        )
                    }

                    // 7. Draw GPS Pulsing Radar and Blue Dot for User
                    val userPos = gpsToCanvasCoords(userLat, userLng)

                    // Draw actual coordinate boundary circle if not simulating
                    if (!isSimulation) {
                        drawCircle(
                            color = Color(0x1F2563EB),
                            center = userPos,
                            radius = 60f * scale * scaleRatio // accuracy sphere
                        )
                    }

                    // Pulsing radar glow
                    drawCircle(
                        color = Color(0xFF3B82F6).copy(alpha = pulseAlpha),
                        center = userPos,
                        radius = (pulseRadius + 15f) * scale
                    )

                    // Inner Blue Marker
                    drawCircle(
                        color = Color.White,
                        center = userPos,
                        radius = 9f * scale
                    )
                    drawCircle(
                        color = Color(0xFF3B82F6),
                        center = userPos,
                        radius = 6.5f * scale
                    )
                }
            }
        }

        // Overlay Map Control HUD
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Recenter on user button
            FloatingActionButton(
                onClick = {
                    scale = 1.3f
                    offsetX = 0f
                    offsetY = 0f
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationSearching,
                    contentDescription = "Recenter Map",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Zoom In
            FloatingActionButton(
                onClick = { scale = (scale * 1.3f).coerceAtMost(3.5f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Zoom In",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Zoom Out
            FloatingActionButton(
                onClick = { scale = (scale / 1.3f).coerceAtLeast(0.5f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Zoom Out",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Mini Compass Watermark
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x3B0F172A)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Red,
                    modifier = Modifier.size(8.dp)
                ) {}
                Text("N", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Top Left Indicator if simulating
        if (isSimulation) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xDFD97706)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "GPS Simulation Active",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
