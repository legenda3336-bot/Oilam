package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyZone
import com.example.data.model.LocationLog
import com.example.ui.viewmodel.FamilyViewModel
import kotlinx.coroutines.launch
import kotlin.math.cos
import com.example.ui.theme.SecondarySlate
import android.content.Intent
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.size
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.example.service.LocationTrackingService
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TrackingScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val members by viewModel.membersState.collectAsState(initial = emptyList())
    val zones by viewModel.zonesState.collectAsState(initial = emptyList())
    val logs by viewModel.allLocationLogs.collectAsState(initial = emptyList())
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val selectedMemberId by viewModel.selectedMemberId.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var isTrackerRunning by remember { mutableStateOf(LocationTrackingService.isServiceRunning) }

    val currentMemberId = when {
        currentUserRole.contains("ALI") -> "ali_id"
        currentUserRole.contains("YASMIN") -> "yasmin_id"
        else -> "mom_id"
    }
    val currentMemberName = members.find { it.id == currentMemberId }?.name ?: "Parent Device"

    val foregroundPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    val backgroundPermissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        rememberPermissionState(permission = android.Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    } else {
        null
    }

    val notificationPermissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(permission = android.Manifest.permission.POST_NOTIFICATIONS)
    } else {
        null
    }

    var showAddZoneDialog by remember { mutableStateOf(false) }
    var clickedLat by remember { mutableStateOf(41.2995) }
    var clickedLng by remember { mutableStateOf(69.2401) }

    var zoneNameInput by remember { mutableStateOf("Custom Zone") }
    var zoneTypeInput by remember { mutableStateOf("SAFE") }
    var zoneRadiusInput by remember { mutableStateOf(150f) }

    var showGoogleMap by remember { mutableStateOf(false) }

    val defaultCenter = LatLng(41.2995, 69.2401)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultCenter, 13f)
    }

    LaunchedEffect(selectedMemberId, members) {
        if (selectedMemberId != null) {
            val selectedMem = members.find { it.id == selectedMemberId }
            if (selectedMem != null) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                    LatLng(selectedMem.latitude, selectedMem.longitude),
                    14.5f
                )
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()

    // Bounding dimensions of our map coordinates for standard projections
    val minLat = 41.2750
    val maxLat = 41.3200
    val minLng = 69.1900
    val maxLng = 69.2900

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Tracker Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = Localization.getString("tab_tracking", currentLang),
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Interactive Radar-GPS Grid simulation",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Member Filter Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(members) { member ->
                val isSelected = member.id == selectedMemberId
                Card(
                    modifier = Modifier.testTag("filter_member_${member.id}"),
                    onClick = { viewModel.selectMember(member.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = member.avatarUrl, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = member.name,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // --- LIVE GPS REAL-TIME TRACKING SERVICES SECTION ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("live_gps_control_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (isTrackerRunning) Color(0xFF1E293B) else Color(0xFF0F172A)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Pulse / State Indicator
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    color = if (isTrackerRunning) Color(0xFF10B981) else Color(0xFF64748B),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isTrackerRunning) "Live GPS: ACTIVE" else "Live GPS Tracker: OFF",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Text(
                        text = "Device Profile: $currentMemberName",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val hasForeground = foregroundPermissionsState.allPermissionsGranted
                val hasBackground = backgroundPermissionState?.status?.isGranted ?: true
                val hasNotification = notificationPermissionState?.status?.isGranted ?: true

                if (!hasForeground || !hasNotification) {
                    // Show explanatory text and grant button
                    Column {
                        Text(
                            text = "To track this device's position in real-time, please grant foreground location and notification permissions.",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (!hasForeground) {
                                    foregroundPermissionsState.launchMultiplePermissionRequest()
                                }
                                if (!hasNotification && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionState?.launchPermissionRequest()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                            modifier = Modifier.fillMaxWidth().testTag("grant_gps_permissions_btn")
                        ) {
                            Text("Grant Location & Notification Permissions", fontSize = 11.sp, color = Color.White)
                        }
                    }
                } else {
                    // Permissions exist or ready
                    Column {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackground) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💡 Background permission is recommended for full security trail.",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { backgroundPermissionState?.launchPermissionRequest() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                    modifier = Modifier.testTag("grant_background_gps_btn")
                                ) {
                                    Text("Enable Background GPS", fontSize = 10.sp, color = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isTrackerRunning) {
                                        // STOP SERVICE
                                        val intent = Intent(context, LocationTrackingService::class.java).apply {
                                            action = LocationTrackingService.ACTION_STOP
                                        }
                                        context.startService(intent)
                                        isTrackerRunning = false
                                        viewModel.toggleSimulation(true) // Default back to simulated loop updates for family members
                                    } else {
                                        // START SERVICE
                                        val intent = Intent(context, LocationTrackingService::class.java).apply {
                                            action = LocationTrackingService.ACTION_START
                                            putExtra(LocationTrackingService.EXTRA_MEMBER_ID, currentMemberId)
                                        }
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            context.startForegroundService(intent)
                                        } else {
                                            context.startService(intent)
                                        }
                                        isTrackerRunning = true
                                        viewModel.toggleSimulation(false) // Disable simulated movement for this device specifically to avoid GPS jitter
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTrackerRunning) Color(0xFFEF4444) else Color(0xFF10B981)
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("gps_tracking_toggle_btn")
                            ) {
                                Text(
                                    text = if (isTrackerRunning) "Stop Live Tracker" else "Start Live GPS Tracker",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Map / Radar Switcher Capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(Color(0xFF0F172A), RoundedCornerShape(24.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { showGoogleMap = false },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("toggle_radar_btn"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!showGoogleMap) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (!showGoogleMap) Color.White else Color.Gray
                )
            ) {
                Text("📡 Interactive Radar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { showGoogleMap = true },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("toggle_gmap_btn"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showGoogleMap) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (showGoogleMap) Color.White else Color.Gray
                )
            ) {
                Text("🗺️ Live Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (showGoogleMap) {
            // Google Maps View
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF020617))
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        mapType = MapType.NORMAL,
                        isMyLocationEnabled = false
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = true,
                        compassEnabled = true,
                        myLocationButtonEnabled = false
                    ),
                    onMapLongClick = { latLng ->
                        clickedLat = latLng.latitude
                        clickedLng = latLng.longitude
                        showAddZoneDialog = true
                    }
                ) {
                    // 1. Draw Safe/Danger Geofence Zones
                    zones.forEach { zone ->
                        val zoneColor = when (zone.type) {
                            "HOME" -> Color(0xFF0EA5E9)    // Ocean Cyan
                            "SCHOOL" -> Color(0xFF10B981)  // Emerald Green
                            "DANGER" -> Color(0xFFEF4444)  // Warning Crimson
                            else -> Color(0xFFF59E0B)      // Amber Orange
                        }
                        Circle(
                            center = LatLng(zone.latitude, zone.longitude),
                            radius = zone.radiusMeters,
                            fillColor = zoneColor.copy(alpha = 0.15f),
                            strokeColor = zoneColor.copy(alpha = 0.7f),
                            strokeWidth = 4f
                        )
                    }

                    // 2. Draw Selected Member's trail lines (Polylines)
                    if (selectedMemberId != null) {
                        val selectedLogs = logs.filter { it.memberId == selectedMemberId }.sortedBy { it.timestamp }
                        if (selectedLogs.size > 1) {
                            val points = selectedLogs.map { LatLng(it.latitude, it.longitude) }
                            Polyline(
                                points = points,
                                color = Color(0xFF06B6D4),
                                width = 8f
                            )
                        }
                    }

                    // 3. Draw All family members as custom Markers
                    members.forEach { m ->
                        Marker(
                            state = MarkerState(position = LatLng(m.latitude, m.longitude)),
                            title = "${m.avatarUrl} ${m.name}",
                            snippet = "Battery: ${m.batteryLevel}% | ${m.speedPoints.toInt()} km/h"
                        )
                    }
                }

                // Overlay Map Instruction/HUD
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xAA020617)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "💡 Long press any spot on Google Map to deploy a digital Safe / Home zone.",
                        fontSize = 9.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            // Dynamic Radar Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF020617))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = { offset ->
                                // Convert canvas offset to coordinate estimates
                                val factorX = offset.x / size.width
                                val factorY = 1f - (offset.y / size.height) // reverse Y axis projection

                                val estimatedLng = minLng + (maxLng - minLng) * factorX
                                val estimatedLat = minLat + (maxLat - minLat) * factorY

                                clickedLat = estimatedLat
                                clickedLng = estimatedLng
                                showAddZoneDialog = true
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height

                    // 1. Draw Radar Grids (Concentric circle lines representing coverage)
                    val centerOffset = Offset(canvasWidth / 2f, canvasHeight / 2f)
                    val gridColor = Color(0xFF0F172A)
                    drawCircle(color = gridColor, radius = canvasWidth / 5f, center = centerOffset, style = Stroke(width = 1f))
                    drawCircle(color = gridColor, radius = canvasWidth / 2.5f, center = centerOffset, style = Stroke(width = 1f))
                    drawCircle(color = gridColor, radius = canvasWidth / 1.5f, center = centerOffset, style = Stroke(width = 1f))

                    // Axis gridlines
                    drawLine(gridColor, Offset(0f, canvasHeight / 2f), Offset(canvasWidth, canvasHeight / 2f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(canvasWidth / 2f, 0f), Offset(canvasWidth / 2f, canvasHeight), strokeWidth = 1f)

                    // Helper to map Lat/Lng coordinates directly into dynamic Canvas layout coordinates
                    fun translateCoordinates(lat: Double, lng: Double): Offset {
                        val normalizedX = (lng - minLng) / (maxLng - minLng)
                        val normalizedY = 1.0 - ((lat - minLat) / (maxLat - minLat)) // Invert Y coordinate

                        val pxX = (normalizedX * canvasWidth).toFloat().coerceIn(0f, canvasWidth)
                        val pxY = (normalizedY * canvasHeight).toFloat().coerceIn(0f, canvasHeight)
                        return Offset(pxX, pxY)
                    }

                    // 2. Draw Geofencing Zones
                    zones.forEach { zone ->
                        val zoneOffset = translateCoordinates(zone.latitude, zone.longitude)
                        // Radius conversion approximation (1 degree is roughly 111,000 meters)
                        // Scale meters to canvas pixels proportional to coordinate grid resolution
                        val coordinateSpanLng = maxLng - minLng
                        val metersPerDegreeLng = 111320.0 * cos(Math.toRadians(zone.latitude))
                        val zoneRadiusPixels = (zone.radiusMeters / (coordinateSpanLng * metersPerDegreeLng) * canvasWidth).toFloat()

                        val zoneColor = when (zone.type) {
                            "HOME" -> Color(0xFF0EA5E9)    // Ocean Cyan
                            "SCHOOL" -> Color(0xFF10B981)  // Emerald Green
                            "DANGER" -> Color(0xFFEF4444)  // Warning Crimson
                            else -> Color(0xFFF59E0B)      // Amber Orange
                        }

                        // Soft transparent glowing backdrop circle
                        drawCircle(
                            color = zoneColor.copy(alpha = 0.12f),
                            radius = zoneRadiusPixels,
                            center = zoneOffset
                        )

                        // External boundary stroke
                        drawCircle(
                            color = zoneColor.copy(alpha = 0.6f),
                            radius = zoneRadiusPixels,
                            center = zoneOffset,
                            style = Stroke(
                                width = 2f,
                                pathEffect = if (zone.type == "DANGER") PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                            )
                        )

                        // Draw Zone Label
                        drawText(
                            textMeasurer = textMeasurer,
                            text = "📍 " + zone.name,
                            topLeft = Offset(zoneOffset.x - 40f, zoneOffset.y - (zoneRadiusPixels + 35f)),
                            style = androidx.compose.ui.text.TextStyle(
                                color = zoneColor.copy(alpha = 0.85f),
                                fontSize = 8.sp
                            )
                        )
                    }

                    // 3. Draw Selected Member's Historic Path line trails
                    if (selectedMemberId != null) {
                        val selectedLogs = logs.filter { it.memberId == selectedMemberId }.sortedBy { it.timestamp }
                        if (selectedLogs.size > 1) {
                            for (i in 0 until selectedLogs.size - 1) {
                                val p1 = translateCoordinates(selectedLogs[i].latitude, selectedLogs[i].longitude)
                                val p2 = translateCoordinates(selectedLogs[i + 1].latitude, selectedLogs[i + 1].longitude)
                                drawLine(
                                    color = Color(0xFF06B6D4).copy(alpha = 0.7f),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = 5f,
                                    pathEffect = PathEffect.cornerPathEffect(15f)
                                )
                            }
                        }
                    }

                    // 4. Plot Active Family Members
                    members.forEach { m ->
                        val memberOffset = translateCoordinates(m.latitude, m.longitude)
                        val isSelected = m.id == selectedMemberId

                        // Selected glow ripple effect
                        if (isSelected) {
                            drawCircle(
                                color = Color(0xFF06B6D4).copy(alpha = 0.35f),
                                radius = 35f,
                                center = memberOffset
                            )
                        }

                        // Profile Solid ring node
                        val ringColor = if (m.role == "PARENT") Color(0xFFF59E0B) else Color(0xFF0EA5E9)
                        drawCircle(
                            color = ringColor,
                            radius = 16f,
                            center = memberOffset
                        )
                        drawCircle(
                            color = Color(0xFF020617),
                            radius = 13f,
                            center = memberOffset
                        )

                        // Draw Member label & Avatar Text coordinates
                        drawText(
                            textMeasurer = textMeasurer,
                            text = m.avatarUrl,
                            topLeft = Offset(memberOffset.x - 10f, memberOffset.y - 12f),
                            style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                        )

                        drawText(
                            textMeasurer = textMeasurer,
                            text = "${m.name} (${m.batteryLevel}%)",
                            topLeft = Offset(memberOffset.x - 30f, memberOffset.y + 18f),
                            style = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 9.sp,
                                background = Color(0xCC000000)
                            )
                        )
                    }
                }

                // Map HUD Instruction overlay
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xAA020617)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "💡 Hold anywhere on radar grid to deploy custom safe/home Geofence zones dynamically.",
                        fontSize = 9.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Add Zone dialog simulator
        if (showAddZoneDialog) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📐 Deploy New Geofence",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { zoneTypeInput = "SAFE" },
                            modifier = Modifier.weight(1f).testTag("select_type_safe"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (zoneTypeInput == "SAFE") MaterialTheme.colorScheme.tertiary else SecondarySlate
                            )
                        ) {
                            Text("Safe Hub", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { zoneTypeInput = "HOME" },
                            modifier = Modifier.weight(1f).testTag("select_type_home"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (zoneTypeInput == "HOME") MaterialTheme.colorScheme.primary else SecondarySlate
                            )
                        ) {
                            Text("Home", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { zoneTypeInput = "DANGER" },
                            modifier = Modifier.weight(1f).testTag("select_type_danger"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (zoneTypeInput == "DANGER") MaterialTheme.colorScheme.error else SecondarySlate
                            )
                        ) {
                            Text("Danger Zone", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Coordinates: Lat: ${String.format("%.4f", clickedLat)}, Lng: ${String.format("%.4f", clickedLng)}", fontSize = 11.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text("Boundary Size (Radius): ${zoneRadiusInput.toInt()} meters", fontSize = 11.sp, color = Color.LightGray)
                    Slider(
                        value = zoneRadiusInput,
                        onValueChange = { zoneRadiusInput = it },
                        valueRange = 50f..500f,
                        modifier = Modifier.testTag("zone_radius_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { showAddZoneDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier.testTag("cancel_zone_btn")
                        ) {
                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.addNewZone(
                                    name = "$zoneTypeInput Zone #${(10..99).random()}",
                                    type = zoneTypeInput,
                                    lat = clickedLat,
                                    lng = clickedLng,
                                    radius = zoneRadiusInput.toDouble()
                                )
                                showAddZoneDialog = false
                            },
                            modifier = Modifier.testTag("deploy_zone_btn")
                        ) {
                            Text("Deploy Boundary")
                        }
                    }
                }
            }
        }
    }
}
