package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GuildViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    jobId: Int,
    viewModel: GuildViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()

    val job = allJobs.find { it.id == jobId }

    var typedText by remember { mutableStateOf("") }
    var showAttachmentSheet by remember { mutableStateOf(false) }

    val simulatedPhotos = listOf(
        Pair("Water Pipe Leakage", "ic_launcher_foreground"),
        Pair("AC Wire Spark", "photo_wiring_error"),
        Pair("Landscaping Ground", "photo_flora")
    )
    val simulatedVideos = listOf(
        Pair("AC Squealing Noise Video", "video_fan_noise"),
        Pair("Delivered Box Frame Video", "video_box_dropped")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SECURE GID CHAT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = job?.title ?: "Chat Thread",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF102830))
            )
        },
        containerColor = Color(0xFF0C1B20)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Message list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                reverseLayout = false
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "AI Moderation Shield active inside Chat. Safe communication environment.",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                items(chatMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUser?.username

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMine) Color(0xFF1B4958) else Color(0xFF1B2C33)
                            ),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isMine) 12.dp else 0.dp,
                                bottomEnd = if (isMine) 0.dp else 12.dp
                            ),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.senderId,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMine) Color.White.copy(alpha = 0.8f) else Color(0xFFD4AF37)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // Text
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )

                                // Photo attach preview
                                msg.imageUri?.let { img ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.LightGray)
                                            Text("Shared Photo: $img", fontSize = 11.sp, color = Color.LightGray)
                                        }
                                    }
                                }

                                // Video attach preview
                                msg.videoUri?.let { vid ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color(0xFFFFD700))
                                            Text("Shared Video: $vid", fontSize = 11.sp, color = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Input panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showAttachmentSheet = true },
                        modifier = Modifier.testTag("attachment_button")
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = Color.White)
                    }

                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { typedText = it },
                        placeholder = { Text("Write chat details securely...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        textStyle = LocalTextStyle.current.copy(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color.Gray
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (typedText.isNotBlank()) {
                                    viewModel.sendChatMessage(typedText)
                                    typedText = ""
                                }
                            }
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (typedText.isNotBlank()) {
                                viewModel.sendChatMessage(typedText)
                                typedText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFD4AF37)),
                        modifier = Modifier.testTag("send_chat_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                    }
                }
            }
        }

        // Simulated Media Attachments Sheet dialog
        if (showAttachmentSheet) {
            AlertDialog(
                onDismissRequest = { showAttachmentSheet = false },
                title = { Text("Choose Secure Attachment", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Mock Camera Photo Options:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        simulatedPhotos.forEach { (label, mockFile) ->
                            Button(
                                onClick = {
                                    viewModel.sendChatMessage("Providing plumbing photo of current tasks.", imageUri = mockFile)
                                    showAttachmentSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C5364)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(label, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text("Mock Video Recording Options:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        simulatedVideos.forEach { (label, mockVid) ->
                            Button(
                                onClick = {
                                    viewModel.sendChatMessage("Captured live video check for dispute reference.", videoUri = mockVid)
                                    showAttachmentSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF203A43)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(label, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showAttachmentSheet = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}
