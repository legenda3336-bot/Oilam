package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.SurfaceSlate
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Localization
import com.example.data.model.ChatMessage
import com.example.ui.viewmodel.FamilyViewModel

@Composable
fun ChatScreen(
    viewModel: FamilyViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessagesState.collectAsState(initial = emptyList())
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val userRole by viewModel.currentUserRole.collectAsStateWithLifecycle()

    var chatTextInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto scroll chat to newest messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickCheckins = listOf(
        "I am safe!",
        "👋 Arrived at school",
        "🏡 Heading back home",
        "🔋 Low battery warning!"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Chat Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = Localization.getString("tab_chat", currentLang),
                    fontSize = 24.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Encrypted Family Communication Hub (End-to-End)",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat messages timeline
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isSystem = msg.senderId == "system" || msg.senderId == "emergency"
                val messageColor = when {
                    msg.senderId == "emergency" -> Color(0x33EF4444) // Emer Red outline
                    msg.isAnnouncement -> Color(0x33F59E0B)        // Announcement Amber
                    msg.isSafeSignal -> Color(0x3310B981)          // Safe Signal emerald
                    else -> SurfaceSlate // Normal Slate
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isSystem) Arrangement.Center else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(if (isSystem) 1.0f else 0.85f)
                            .testTag("chat_msg_card_${msg.id}"),
                        colors = CardDefaults.cardColors(containerColor = messageColor)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Sender identity row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg.senderName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        msg.senderId == "emergency" -> Color.Red
                                        msg.isAnnouncement -> MaterialTheme.colorScheme.secondary
                                        msg.isSafeSignal -> MaterialTheme.colorScheme.tertiary
                                        else -> Color.White
                                    }
                                )
                                Text(
                                    text = java.text.SimpleDateFormat("HH:mm").format(java.util.Date(msg.timestamp)),
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = msg.message,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Child Profile Quick Signal Tags (Visible on active typing)
        if (userRole.startsWith("CHILD")) {
            Column {
                Text("Quick Signals:", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickCheckins) { check ->
                        Button(
                            onClick = {
                                viewModel.sendChatMessage(check)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.testTag("quick_chat_signal_${check.replace(" ", "_")}")
                        ) {
                            Text(check, fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Send Text Form
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatTextInput,
                onValueChange = { chatTextInput = it },
                placeholder = { Text("E.g., En route classes", fontSize = 12.sp, color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Announcement Toggle support for parent profile
            val isParent = userRole == "PARENT"
            IconButton(
                onClick = {
                    if (chatTextInput.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(chatTextInput, isAnnouncement = isParent && chatTextInput.lowercase().contains("alert") || chatTextInput.lowercase().contains("attention"))
                        chatTextInput = ""
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }
    }
}
