package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.example.ui.theme.SurfaceSlate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.data.model.FamilyMember
import com.example.ui.viewmodel.FamilyViewModel

@Composable
fun DashboardScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val members by viewModel.membersState.collectAsState(initial = emptyList())
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isSimulating by viewModel.isSimulationActive.collectAsStateWithLifecycle()
    val sosAlerts by viewModel.sosAlertsState.collectAsState(initial = emptyList())
    val activeSos = sosAlerts.filter { it.status == "ACTIVE" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcomer & Branding
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛡️", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Family Guardian",
                            fontSize = 24.sp,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = Localization.getString("tagline", currentLang),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // RED CRITICAL ALERTS BOARD
        if (activeSos.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_board_banner"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = "SOS Incident", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🚨 DISTRESS BEACON ACTIVE",
                                color = Color.White,
                                fontSize = 16.sp,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "A critical emergency alert is raised in the cloud family perimeter. Secure child location signals immediately.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.setScreen("emergency") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            modifier = Modifier.testTag("resolve_sos_navigation_btn")
                        ) {
                            Text("Resolve Active Incidents", color = Color.Red, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Active State Simulation Toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🛰️ Live GPS Spatial Simulation",
                            color = Color.White,
                            fontSize = 14.sp,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Updates child battery, heading, and triggers geofence alarms.",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isSimulating,
                        onCheckedChange = { viewModel.toggleSimulation(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("simulation_toggle_switch")
                    )
                }
            }
        }

        // Title: Members list
        item {
            Text(
                text = "👨‍👩‍👧‍👦 Family Circle",
                fontSize = 16.sp,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Members Cards Grid/List
        items(members) { member ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_member_card_${member.id}"),
                onClick = {
                    viewModel.selectMember(member.id)
                    viewModel.setScreen("tracking")
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Custom Profile Avatar bubble with Safety Score Ring
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (member.role == "PARENT") MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = member.avatarUrl, fontSize = 24.sp)
                        }
                        // Tiny Online Indicator Dot
                        if (member.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = member.name,
                                fontSize = 16.sp,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (member.role == "PARENT") Color(0x33F59E0B) else Color(0x330EA5E9)
                                )
                            ) {
                                Text(
                                    text = member.role,
                                    fontSize = 8.sp,
                                    color = if (member.role == "PARENT") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Battery and status row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${Localization.getString("battery", currentLang)}: ${member.batteryLevel}%",
                                fontSize = 11.sp,
                                color = if (member.batteryLevel < 30) Color.Red else Color.LightGray
                            )
                            if (member.isCharging) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "⚡ (${Localization.getString("charging", currentLang)})",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Score: ${member.safetyScore}/100",
                                fontSize = 11.sp,
                                color = if (member.safetyScore < 70) Color.Yellow else MaterialTheme.colorScheme.tertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "GPS: (${String.format("%.4f", member.latitude)}, ${String.format("%.4f", member.longitude)})",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowRight,
                        contentDescription = "Details",
                        tint = Color.LightGray
                    )
                }
            }
        }

        // Language quick selection footer in dashboard
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌐 Active Platform Language",
                        color = Color.White,
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Localization.Language.values().forEach { lang ->
                            val isSelected = lang == currentLang
                            Button(
                                onClick = { viewModel.setLanguage(lang) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF334155)
                                ),
                                contentPadding = ButtonDefaults.ContentPadding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("select_language_${lang.code}")
                            ) {
                                Text("${lang.flag} ${lang.code.uppercase()}", fontSize = 9.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
