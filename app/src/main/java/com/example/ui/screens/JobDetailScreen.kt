package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GuildViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    jobId: Int,
    viewModel: GuildViewModel,
    onBack: () -> Unit,
    onOpenChat: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val statusText by viewModel.statusText.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isGuestMode by viewModel.isGuestMode.collectAsState()
    val context = LocalContext.current
    var showGuestRestrictionDialog by remember { mutableStateOf(false) }

    val job = allJobs.find { it.id == jobId }

    // Completion proof states
    var proofText by remember { mutableStateOf("") }
    var proofAttachment by remember { mutableStateOf("") }

    // Dispute state
    var disputeReason by remember { mutableStateOf("") }
    var showDisputeForm by remember { mutableStateOf(false) }

    if (job == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Job details not found or expired.", color = Color.White)
                Button(onClick = onBack) { Text("Back") }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TASK WORKPLACEFLOW", fontWeight = FontWeight.Bold, color = Color.White) },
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title and main details
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "JOB WORK ORDER #${job.id}",
                            fontSize = 12.sp,
                            color = Color(0xFFD4AF37),
                            fontWeight = FontWeight.Bold
                        )
                        // Status Card
                        val statColor = when (job.status) {
                            "OPEN" -> Color(0xFF2196F3)
                            "DEPOSITED" -> Color(0xFFFF9800)
                            "IN_PROGRESS" -> Color(0xFFFF5722)
                            "SUBMITTED_PROOF" -> Color(0xFF9C27B0)
                            "COMPLETED" -> Color(0xFF4CAF50)
                            "DISPUTED" -> Color(0xFFE91E63)
                            else -> Color.Gray
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = statColor.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = job.status,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = job.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = job.description,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        lineHeight = 20.sp
                    )

                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.White.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Payout Match", fontSize = 11.sp, color = Color.Gray)
                            Text("৳${job.payout.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Job Location Area", fontSize = 11.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(job.location, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Escrow Status Module
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guild Escrow Clearance", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Current Status: ${job.escrowStatus}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = {
                            when (job.escrowStatus) {
                                "PENDING" -> 0.1f
                                "PARTIAL_ESCROWED" -> 0.4f
                                "FULLY_RELEASED" -> 1.0f
                                else -> 0.0f
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Color(0xFF4CAF50),
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0% (Locked)", fontSize = 10.sp, color = Color.Gray)
                        Text("30% (Upfront)", fontSize = 10.sp, color = Color.Gray)
                        Text("100% (Completed)", fontSize = 10.sp, color = Color.Gray)
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4).copy(alpha = 0.1f)),
                        modifier = Modifier.padding(top = 10.dp)
                    ) {
                        Text(
                            text = "Upfront deposit of ৳${job.escrowPartialDeposit.toInt()} (30%) is locked. Remaining balance will be released immediately after review of proof of job completion.",
                            fontSize = 11.sp,
                            color = Color(0xFFFFB300),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Chat & Communication Navigation Action
            Button(
                onClick = {
                    if (isGuestMode) {
                        showGuestRestrictionDialog = true
                    } else {
                        viewModel.setActiveChat(job.id)
                        onOpenChat()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chat_thread_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C5364))
            ) {
                Icon(Icons.Default.Chat, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Secure Chat Thread")
            }

            // Display counterpart contact options if current user is part of the job and counterpart has contact number
            if (!isGuestMode) {
                val partnerId = if (currentUser?.username == job.requestorId) job.hunterId else if (currentUser?.username == job.hunterId) job.requestorId else null
                val partner = allUsers.find { it.username == partnerId }
                if (partner != null && partner.contactNumber.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Contract Partner Contact Option",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Contact options are securely unlocked for assigned job participants.",
                                fontSize = 11.sp,
                                color = Color.LightGray.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                 Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = partner.fullName, 
                                            fontWeight = FontWeight.Bold, 
                                            color = Color.White, 
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (partner.paymentMedium == "BKASH") {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFE2125B), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("bKash ⚡", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else if (partner.paymentMedium == "NAGAD") {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFF04B23), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Nagad 🔥", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF2C5364), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Cash 💵", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = "Primary Phone: ${partner.contactNumber}", color = Color.LightGray, fontSize = 12.sp)
                                    if (partner.paymentMedium != "CASH" && partner.paymentNumber.isNotBlank()) {
                                        Text(text = "Payout Account: ${partner.paymentNumber}", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("partner_phone", partner.contactNumber)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied phone number!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF2C5364), CircleShape)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy phone", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isGuestMode) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2629)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Identity Verification Required",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Register with your local National NID and securely verify to lock escrow deposits, interact with requestors, claim tasks, and process secure payouts.",
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showGuestRestrictionDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("CLAIM THIS JOB NOW", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Text("Work Progress Actions", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)

            // STATUS: OPEN and user is Hunter
            if (job.status == "OPEN" && currentUser?.role == "HUNTER") {
                Button(
                    onClick = { viewModel.acceptJob(job.id) },
                    modifier = Modifier.fillMaxWidth().testTag("accept_job_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("ACCEPT THIS TASK VOW")
                }
            }

            // STATUS: IN_PROGRESS and user is Assigned Hunter
            if (job.status == "IN_PROGRESS" && currentUser?.username == job.hunterId) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Submit Work Evidence", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Text("Describe what was done and provide proof references.", fontSize = 11.sp, color = Color.Gray)

                        OutlinedTextField(
                            value = proofText,
                            onValueChange = { proofText = it },
                            label = { Text("Details of work performed") },
                            modifier = Modifier.fillMaxWidth().height(80.dp).testTag("proof_text_input")
                        )

                        Text("Select Mock Work Evidence Item:", fontSize = 11.sp, color = Color.Gray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ic_launcher_foreground", "camera_mockup", "photo_checked").forEach { attachment ->
                                Button(
                                    onClick = { proofAttachment = attachment },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (proofAttachment == attachment) Color(0xFFD4AF37) else Color.LightGray,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(attachment.replace("_", " "), fontSize = 9.sp)
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.submitProof(job.id, proofText, proofAttachment) },
                            modifier = Modifier.fillMaxWidth().testTag("submit_proof_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))
                        ) {
                            Text("SUBMIT PROOF FOR VERIFICATION")
                        }
                    }
                }
            }

            // STATUS: SUBMITTED_PROOF
            if (job.status == "SUBMITTED_PROOF") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1030)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Submitted Hunter Evidence:", fontWeight = FontWeight.Bold, color = Color(0xFFD0BCFF), fontSize = 14.sp)
                        Text(
                            text = "Proof detail: \"${job.proofText}\"",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Proof Attached: ${job.proofAttachment}",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )

                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.1f))

                        if (currentUser?.username == job.requestorId) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.releaseEscrow(job.id) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                ) {
                                    Text("RELEASE BAL", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { showDisputeForm = true },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                                ) {
                                    Text("DISPUTE", fontSize = 11.sp)
                                }
                            }
                        } else {
                            Text("Status: Pending Requestor Verification or dispute review.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // DISPUTE FORM PANEL
            if (showDisputeForm && job.status == "SUBMITTED_PROOF") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF32131F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Declare Escrow Dispute", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Text("This locks remaining assets and engages the autonomous AI Arbiter framework.", fontSize = 11.sp, color = Color.Gray)

                        OutlinedTextField(
                            value = disputeReason,
                            onValueChange = { disputeReason = it },
                            label = { Text("Dispute Details / What is wrong?") },
                            modifier = Modifier.fillMaxWidth().height(80.dp)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    viewModel.fileDispute(job.id, disputeReason)
                                    showDisputeForm = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("LOCK & DISPUTE")
                            }
                            TextButton(onClick = { showDisputeForm = false }) {
                                Text("Cancel", color = Color.White)
                            }
                        }
                    }
                }
            }

            // STATUS: DISPUTED -> Dynamic autonomous Gemini Arbiter Module
            if (job.status == "DISPUTED") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF102830)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFFD4AF37), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini Autonomous AI Arbiter", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                        }

                        Text(
                            text = "The task has been frozen due to a registered dispute. Gemini will dynamically evaluate completion proof and chat logs to reach an immediate binding resolution.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )

                        Divider(color = Color.White.copy(alpha = 0.1f))

                        Text(
                            text = "Claim Details: \"${job.disputeReason}\"",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp
                        )

                        if (isLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFFD4AF37))
                            }
                        }

                        Button(
                            onClick = { viewModel.executeAiArbitration(job.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth().testTag("ai_arbitrator_button")
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN SYSTEM RE-ARBITRATION", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } // Closing the else { work progress actions } block

        if (showGuestRestrictionDialog) {
            GuestRestrictionDialog(
                onDismiss = { showGuestRestrictionDialog = false },
                onRegisterLogin = {
                    showGuestRestrictionDialog = false
                    viewModel.clearGuestMode()
                }
            )
        }

        // Transient AI Feedback Box
            statusText?.let { txt ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F322E)),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("System Log", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50), fontSize = 12.sp)
                            IconButton(onClick = { viewModel.clearStatusText() }, modifier = Modifier.size(16.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = txt,
                            color = Color.White,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }
    }
}
