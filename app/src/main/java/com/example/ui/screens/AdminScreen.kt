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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.ui.viewmodel.FamilyViewModel
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val userRole by viewModel.currentUserRole.collectAsStateWithLifecycle()

    var gdprPreviewText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin header
        item {
            Column {
                Text(
                    text = Localization.getString("tab_admin", currentLang),
                    fontSize = 24.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "System Operator Suite & Regulatory Compliance",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }

        // Context Role Profile Simulator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🎭 Operator Profile Simulation Console",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Toggle your simulated dashboard access. Switch to Child view to test consent responses or send custom check-ins in the chat.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setUserRole("PARENT") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (userRole == "PARENT") MaterialTheme.colorScheme.primary else Color(0xFF334155)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sim_profile_parent")
                        ) {
                            Text("Parent", fontSize = 10.sp)
                        }
                        Button(
                            onClick = { viewModel.setUserRole("CHILD_ALI") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (userRole == "CHILD_ALI") MaterialTheme.colorScheme.tertiary else Color(0xFF334155)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sim_profile_ali")
                        ) {
                            Text("Ali (Kid)", fontSize = 10.sp)
                        }
                        Button(
                            onClick = { viewModel.setUserRole("CHILD_YASMIN") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (userRole == "CHILD_YASMIN") MaterialTheme.colorScheme.tertiary else Color(0xFF334155)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sim_profile_yasmin")
                        ) {
                            Text("Yasmin (Kid)", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // GDPR Compliance Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📁 GDPR & COPPA Compliance Engine",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Download, inspect, or sanitize all registered device coordinates. In accordance with COPPA, all visual metadata is strictly client-side protected.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                gdprPreviewText = viewModel.getExportedGdprLogs()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_export_gdpr_compliance")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Export")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compile & Decrypt GDPR Spatial History", fontSize = 12.sp)
                    }

                    if (gdprPreviewText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SelectionContainer {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF020617), RoundedCornerShape(6.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("preview_gdpr_export.txt", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Button(
                                        onClick = { gdprPreviewText = "" },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        modifier = Modifier.height(28.dp).testTag("clear_gdpr_preview")
                                    ) {
                                        Text("Hide logs", color = Color.Red, fontSize = 10.sp)
                                    }
                                }
                                HorizontalDivider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 6.dp))
                                Text(
                                    text = gdprPreviewText,
                                    color = Color(0xFF10B981),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dangerous System Resets
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x33EF4444)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚠️ Danger Zone: Administrative Storage",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Wipes out all sqlite schemas, geofences, SOS reports, message history and logs completely. Sets database back to factory initial state.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.resetSystemDatabase() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_reset_sqlite_db")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Wipe")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wipe Database & Seed Factory State", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
