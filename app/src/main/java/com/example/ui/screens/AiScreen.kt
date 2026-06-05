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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.ui.theme.SurfaceSlate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.ui.viewmodel.FamilyViewModel

@Composable
fun AiScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val members by viewModel.membersState.collectAsState(initial = emptyList())
    val selectedMemberId by viewModel.selectedMemberId.collectAsStateWithLifecycle()
    val aiReports by viewModel.aiReportsState.collectAsState(initial = emptyList())

    val selectedMember = members.find { it.id == selectedMemberId }
    // Get latest report for current member
    val reportsForMember = aiReports.filter { it.targetMemberId == selectedMemberId }
    val latestReport = reportsForMember.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Advisor Header
        item {
            Column {
                Text(
                    text = Localization.getString("tab_ai", currentLang),
                    fontSize = 24.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "AI Security Core & Travel Analytics Assistant",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }

        if (selectedMember == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        text = "Kindly select a child profile from the dashboard first to generate customized AI security audits.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            // Target selector display
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedMember.avatarUrl, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedMember.name,
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Current Physical Safety Index: ${selectedMember.safetyScore}%",
                                fontSize = 11.sp,
                                color = if (selectedMember.safetyScore < 80) Color.Yellow else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // AI Trigger and loading overlay
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Assembling device logs, GPSTrail histories, battery curves. Requesting expert Gemini security summary...",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        Button(
                            onClick = { viewModel.generateAiSafetyReport(selectedMember.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_trigger_ai_report")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh AI")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(Localization.getString("ai_btn_generate", currentLang))
                        }
                    }
                }
            }

            // Analysis details output card
            if (latestReport != null) {
                // Safety score block
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "🧠 Core Assessment Index",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(
                                            if (latestReport.dangerScore < 80) Color(0x22EF4444) else Color(0x2210B981),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${latestReport.dangerScore}%",
                                        color = if (latestReport.dangerScore < 80) Color.Red else Color.Green,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = if (latestReport.dangerScore < 80) "WARNING: Threat Vectors Present" else "SECURE: Regular Movement Matches",
                                        color = if (latestReport.dangerScore < 80) Color.Yellow else Color.Green,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Calculated automatically via real-time spatial analysis.",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                // AI Commentary Text block
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✍️ Executive Intelligence Overview",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = latestReport.analysisText,
                                fontSize = 12.sp,
                                color = Color.LightGray,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Report timestamp: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date(latestReport.timestamp)),
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Identified Risk Vectors
                item {
                    Text(
                        text = "⚠️ Detected Anomalies & Risk Factors",
                        fontSize = 15.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                val risks = latestReport.riskFactors.split(";").filter { it.isNotEmpty() }
                if (risks.isEmpty()) {
                    item {
                        Text("No active hazard signatures logged.", fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    items(risks) { factor ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x15F59E0B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🛑", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = factor.trim(), fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }

                // AI Recommendations
                item {
                    Text(
                        text = "🚀 Proactive Action Steps",
                        fontSize = 15.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                val recs = latestReport.recommendations.split(";").filter { it.isNotEmpty() }
                if (recs.isEmpty()) {
                    item {
                        Text("Monitoring continues correctly. No updates suggested.", fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    items(recs) { action ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x1510B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("✅", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = action.trim(), fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🤖", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Security Reports Empty",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Click the button above to assemble child device tracking telemetry and generate dynamic safety guidelines using artificial intelligence.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
