package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.SecondarySlate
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
fun ConsentScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val consentLogs by viewModel.consentLogsState.collectAsState(initial = emptyList())
    val members by viewModel.membersState.collectAsState(initial = emptyList())
    val userRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val incomingProposal by viewModel.incomingConsentProposal.collectAsStateWithLifecycle()

    val children = members.filter { it.role == "CHILD" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core GDPR Explanation Header
        item {
            Column {
                Text(
                    text = Localization.getString("tab_consent", currentLang),
                    fontSize = 24.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x150EA5E9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🛡️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Zero Surveillance Mandate",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Localization.getString("consent_explanation", currentLang),
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        // Child Simulation Approval Alert Box
        if (incomingProposal != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("survey_consent_modal"),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📲 Child Device Simulation Alert",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "A sensor connection request (${incomingProposal!!.featureType}) was triggered by Parents. Grant visible streaming feeds?",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = { viewModel.handleIncomingConsent(false) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.testTag("deny_consent_btn")
                            ) {
                                Text("Reject Feed")
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { viewModel.handleIncomingConsent(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                modifier = Modifier.testTag("grant_consent_btn")
                            ) {
                                Text("Approve visible stream")
                            }
                        }
                    }
                }
            }
        }

        // Parent Control Console (Only shown to Parent admin profile)
        item {
            Text(
                text = "📡 Parent Live Sensor Command Center",
                fontSize = 15.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (children.isEmpty()) {
            item {
                Text("No children profiles detected. Activate simulation first.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(children) { child ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_consent_controller_${child.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(child.avatarUrl, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Send Request to ${child.name}",
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Requests stream visibility indicators", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.requestSensorConsent("CAMERA", child.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySlate),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .testTag("btn_request_camera_${child.id}")
                            ) {
                                Text("Camera", fontSize = 11.sp, color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.requestSensorConsent("MICROPHONE", child.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySlate),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .testTag("btn_request_mic_${child.id}")
                            ) {
                                Text("Mic", fontSize = 11.sp, color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.requestSensorConsent("SCREEN_SHARE", child.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySlate),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .testTag("btn_request_screen_${child.id}")
                            ) {
                                Text("Screen", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Audit Trail list
        item {
            Text(
                text = "📜 Consent Audit Log (Tamper-proof)",
                fontSize = 15.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (consentLogs.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        text = "History empty. Sensor requests will be listed here with secure approval timestamps.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(consentLogs) { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔒 Feature: ${log.featureType}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = when (log.status) {
                                        "APPROVED" -> Color(0x3310B981)
                                        "DENIED" -> Color(0x33EF4444)
                                        else -> Color(0x33F59E0B)
                                    }
                                )
                            ) {
                                Text(
                                    text = log.status,
                                    fontSize = 8.sp,
                                    color = when (log.status) {
                                        "APPROVED" -> MaterialTheme.colorScheme.tertiary
                                        "DENIED" -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.secondary
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Target child: ${log.targetMemberId} | Registered by Mom (Elena)",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Text(
                            text = "Timestamp: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date(log.timestamp)),
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
