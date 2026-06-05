package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.ui.theme.SurfaceSlate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.ui.viewmodel.FamilyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EmergencyScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val sosAlerts by viewModel.sosAlertsState.collectAsState(initial = emptyList())
    val activeList = sosAlerts.filter { it.status == "ACTIVE" }
    val resolvedList = sosAlerts.filter { it.status == "RESOLVED" }

    var isPressing by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableStateOf(0f) }

    val coroutineScope = rememberCoroutineScope()

    // Countdown logic for security SOS trigger
    LaunchedEffect(isPressing) {
        if (isPressing) {
            val startTime = System.currentTimeMillis()
            val duration = 3000f // 3 seconds
            while (isPressing && holdProgress < 1.0f) {
                val elapsed = System.currentTimeMillis() - startTime
                holdProgress = (elapsed / duration).coerceIn(0f, 1f)
                if (holdProgress >= 1.0f) {
                    viewModel.triggerSosEmergency("mom_id") // Parent triggers SOS in simulator view
                    isPressing = false
                }
                delay(50)
            }
        } else {
            holdProgress = 0f
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = if (isPressing) 1.25f else 1.0f,
        animationSpec = tween(300)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Red alert active warning flashers
        if (activeList.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Distress Triggered",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = Localization.getString("sos_active_alert", currentLang),
                                fontSize = 14.sp,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Distress signals broadcast. Global dispatch system tracking user spatial footprint.",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                    }
                }
            }
        }

        // Title and description
        item {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text(
                    text = Localization.getString("tab_emergency", currentLang),
                    fontSize = 24.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = Localization.getString("sos_desc", currentLang),
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }
        }

        // Circular Countdown Panic Trigger Button
        item {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(vertical = 32.dp)
                    .size(200.dp)
            ) {
                // Background visual outer glow ring
                CircularProgressIndicator(
                    progress = holdProgress,
                    modifier = Modifier.size(190.dp),
                    color = MaterialTheme.colorScheme.error,
                    strokeWidth = 6.dp,
                    trackColor = Color(0xFF1E293B)
                )

                // Hold Button body
                Box(
                    modifier = Modifier
                        .scale(animatedScale)
                        .size(150.dp)
                        .background(
                            if (isPressing) MaterialTheme.colorScheme.error else Color(0x33EF4444),
                            CircleShape
                        )
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPressing = true
                                    tryAwaitRelease()
                                    isPressing = false
                                }
                            )
                        }
                        .testTag("sos_panic_hold_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .background(MaterialTheme.colorScheme.error, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🚨", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "SOS",
                                color = Color.White,
                                fontSize = 20.sp,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }
        }

        // Active critical SOS alerts list for resolution
        if (activeList.isNotEmpty()) {
            item {
                Text(
                    text = "🚨 Active Incident Logs",
                    fontSize = 16.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(activeList) { alert ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_sos_card_${alert.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0x22EF4444))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SOS from Device ID: ${alert.senderId}",
                                fontSize = 14.sp,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)) {
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 8.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(text = alert.message, fontSize = 12.sp, color = Color.LightGray)
                        Text(
                            text = "Coordinates: Lat: ${alert.latitude}, Lng: ${alert.longitude}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { viewModel.resolveSosAlert(alert.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("resolve_sos_action_btn_${alert.id}")
                        ) {
                            Text("Mark SOS Confirmed & Resolved", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Local Emergency Links & Hotlines
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "📞 Global Security Hotlines",
                    fontSize = 16.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🚔", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Emergency Police Service", fontSize = 13.sp, color = Color.White)
                                    Text("Immediate law dispatch link", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            Button(
                                onClick = { /* Dial police */ },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                modifier = Modifier.testTag("dial_police_btn")
                            ) {
                                Icon(Icons.Filled.Phone, contentDescription = "Dial", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("102", fontSize = 10.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🚑", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Medical Ambulance Dispatch", fontSize = 13.sp, color = Color.White)
                                    Text("Paramedic squad alert", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            Button(
                                onClick = { /* Dial medical */ },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                modifier = Modifier.testTag("dial_medical_btn")
                            ) {
                                Icon(Icons.Filled.Phone, contentDescription = "Dial", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("103", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
