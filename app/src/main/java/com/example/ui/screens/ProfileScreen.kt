package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GuildViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: GuildViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val context = LocalContext.current

    var showVerificationDialog by remember { mutableStateOf(false) }
    var bKashTxnId by remember { mutableStateOf("") }
    
    // Admin suspension debug dialog
    var showSuspendDemoDialog by remember { mutableStateOf(false) }
    var demoSuspendUsername by remember { mutableStateOf("") }
    
    // Settings and Helpline panel states
    var showSettingsDialog by remember { mutableStateOf(false) }
    var settingsTab by remember { mutableStateOf("HELPLINE") } // HELPLINE, SANDBOX, FAQ
    var helplineCallActive by remember { mutableStateOf(false) }
    var helplineCallDuration by remember { mutableStateOf(0) }
    var helplineQueryText by remember { mutableStateOf("") }

    LaunchedEffect(helplineCallActive) {
        if (helplineCallActive) {
            helplineCallDuration = 0
            while (helplineCallActive) {
                kotlinx.coroutines.delay(1000)
                helplineCallDuration++
            }
        }
    }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editBio by remember { mutableStateOf("") }
    var editContact by remember { mutableStateOf("") }
    var editPaymentMedium by remember { mutableStateOf("BKASH") }
    var editPaymentNumber by remember { mutableStateOf("") }

    if (currentUser == null) {
        val isGuestMode by viewModel.isGuestMode.collectAsState()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("MY GUILD IDENTITY", fontWeight = FontWeight.Bold, color = Color.White) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF102830))
                )
            },
            containerColor = Color(0xFF070F12)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1F2F32)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Guest",
                        tint = Color.LightGray,
                        modifier = Modifier.size(54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Guest Explorer",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Unregistered Guest Account",
                    color = Color(0xFFFFD700),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Premium Benefits of Joint Member",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700),
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                        BenefitRow(icon = Icons.Default.Verified, title = "Official Verification", description = "Get standard local NID verification to interact on tasks as requestor or hunter.")
                        BenefitRow(icon = Icons.Default.Shield, title = "Secure Escrow Access", titleColor = Color(0xFFFFD700), description = "Hold deposit in our secure smart escrow wallet for total gig work insurance.")
                        BenefitRow(icon = Icons.Default.Forum, title = "Live Secure Active Chat", description = "Contact contract partners instantly with real-time encrypted messages.")
                        BenefitRow(icon = Icons.Default.Star, title = "Yourself Social Portal", description = "Express skills, leave posts, follow top performing odd-job hunters, and build reviews.")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.clearGuestMode() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_prompt_from_guest")
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REGISTER OR SIGN IN", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        return
    }

    val user = currentUser ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MY GUILD IDENTITY", fontWeight = FontWeight.Bold, color = Color.White) },
                actions = {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("admin_audit_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Security Audit Center", tint = Color.LightGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF102830))
            )
        },
        containerColor = Color(0xFF070F12)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Profile Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(if (user.isVerified) Color(0xFFD4AF37) else Color(0xFF1F4A50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.fullName.take(1).uppercase(),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (user.isVerified) Color.Black else Color.White
                            )
                        }

                        // Red/Green security state indicator or Verified Badge
                        if (user.isVerified) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3897F0)) // Brand Blue Facebook tick
                                    .clickable { showVerificationDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verified Blue Tip",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // FullName & Verified badges row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = user.fullName,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        // Facebook tick adjacent to Name
                        if (user.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3897F0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verified Badge",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }

                            // Star indicator controlled
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "🌟",
                                fontSize = 16.sp,
                                modifier = Modifier.testTag("verified_gold_star")
                            )
                        }

                        // The plus button next to the profile name to trigger verification
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(
                            onClick = { showVerificationDialog = true },
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFFD4AF37), shape = CircleShape)
                                .testTag("trigger_verification_plus")
                        ) {
                            Icon(
                                imageVector = if (user.isVerified) Icons.Default.VerifiedUser else Icons.Default.Add,
                                contentDescription = "Verify Badge Menu",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "@${user.username}",
                        color = Color.LightGray.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bio Status Info
                    Text(
                        text = user.bio.ifBlank { "No guild bio provided yet. Update and post on Yourself feed to build brand aura!" },
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Social Stats grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = user.followersCount.toString(),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Followers", color = Color.Gray, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${String.format("%.1f", user.ratingSocial)} ⭐",
                                color = Color(0xFFFFD700),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Guild Rating", color = Color.Gray, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = user.followingCount.toString(),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Following", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Identification Info Details List
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Guild Credentials",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700),
                        fontSize = 15.sp
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                    ProfileRowItem(label = "Guild Role", value = user.role)
                    ProfileRowItem(label = "Assigned Location", value = user.location)
                    ProfileRowItem(label = "Contact Number", value = if (user.contactNumber.isBlank()) "Not provided (Tap Edit below)" else user.contactNumber)
                    
                    // bKash / Nagad / Cash payment option display with brand badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Escrow Payout Medium", color = Color.LightGray.copy(alpha = 0.6f), fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (user.paymentMedium == "BKASH") {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE2125B), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("bkash_badge_icon")
                                ) {
                                    Text("bKash ⚡", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                if (user.paymentNumber.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = user.paymentNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else if (user.paymentMedium == "NAGAD") {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFF04B23), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("nagad_badge_icon")
                                ) {
                                    Text("Nagad 🔥", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                if (user.paymentNumber.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = user.paymentNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF2C5364), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("cash_badge_icon")
                                ) {
                                    Text("Cash 💵", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    ProfileRowItem(label = "State NID Number", value = user.nidNumber)
                    ProfileRowItem(
                        label = "Verification Status",
                        value = if (user.isVerified) "Verified Premium ID (Blue Tip 🌟)" else "Basic Registration (Unverified)"
                    )
                    if (user.isVerified) {
                        ProfileRowItem(label = "bKash Txn Reference", value = user.bKashVerificationTxn)
                    }
                }
            }

            // Edit Profile Button
            OutlinedButton(
                onClick = {
                    editBio = user.bio
                    editContact = user.contactNumber
                    editPaymentMedium = user.paymentMedium
                    editPaymentNumber = user.paymentNumber
                    showEditProfileDialog = true
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD700)),
                border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_profile_dialog_trigger_btn")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("EDIT CONTACT & BIO DETAILS", fontWeight = FontWeight.Bold)
            }

            // Trust Notification Panel (explaining Facebook-like permanent protection)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF102830)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(36.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shield Account Level Protection",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                        Text(
                            text = "Verified Facebook-style blue badge members are labeled safe, auto-saved internally, and carry permanent ban protection against automatic AI false alerts.",
                            fontSize = 11.sp,
                            color = Color.LightGray.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Quick Actions Log Out Component
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE94560),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_logout_bt")
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("LOGOUT OUT OF IDENTITY", fontWeight = FontWeight.Bold)
            }
        }

        // --- BKASH PAYMENT VERIFICATION DIALOG MODAL ---
        if (showVerificationDialog) {
            val bkashNumber = "01339799407"
            AlertDialog(
                onDismissRequest = { showVerificationDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF3897F0), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Instant Blue Badge Verify", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Get your account verified with a Facebook-like blue tick logo and premium star rating logo next to your name across the entire marketplace feed.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2125B)) // bKash official color mockup
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Type: bKash Cash-Out", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("৳300.00 BDT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("bKash Merchant Account Number:", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bkashNumber,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("bkash_merchant", bkashNumber)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied bKash recipient number!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White)
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Instructions: Copy the bKash number of the agent above, open your bKash digital wallet, perform Cash Out of exactly 300 taka, then paste the 10-character Transaction ID (TxnID) reference below to link & authenticate verification.",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )

                        OutlinedTextField(
                            value = bKashTxnId,
                            onValueChange = { bKashTxnId = it },
                            label = { Text("bKash Transaction ID (e.g. BK89AJ22B)") },
                            modifier = Modifier.fillMaxWidth().testTag("bkash_txnd_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true,
                            trailingIcon = {
                                Button(
                                    onClick = { bKashTxnId = "BK" + (100000..999999).random().toString() + "S" },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text("Mock Up", fontSize = 10.sp, color = Color.Black)
                                }
                            }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (bKashTxnId.isBlank()) {
                                Toast.makeText(context, "Please enter your bKash Transaction ID first.", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.verifyUserWithbKash(bKashTxnId) {
                                    showVerificationDialog = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2125B)),
                        modifier = Modifier.testTag("bkash_verify_submit_btn")
                    ) {
                        Text("VERIFY PAYMENT")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVerificationDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // --- SECURITY AUDIT SUSPENSION CENTRE DIALOG MODAL ---
        if (showSuspendDemoDialog) {
            AlertDialog(
                onDismissRequest = { showSuspendDemoDialog = false },
                title = { Text("Sanctions Sandbox Control") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "This dashboard models real-time user suspensions due to rule infractions or toxic behaviors flagged across our community hub.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        OutlinedTextField(
                            value = demoSuspendUsername,
                            onValueChange = { demoSuspendUsername = it },
                            label = { Text("Username to target (e.g. yours)") },
                            modifier = Modifier.fillMaxWidth().testTag("suspend_username_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(
                                onClick = {
                                    viewModel.toggleSuspendUser(demoSuspendUsername, true)
                                    showSuspendDemoDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("SUSPEND ID")
                            }

                            Button(
                                onClick = {
                                    viewModel.toggleSuspendUser(demoSuspendUsername, false)
                                    showSuspendDemoDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F4A50))
                            ) {
                                Text("RESTORE ID")
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        
                        Text(
                            "Alternatively, you can test suspending yourself to visualize how bKash premium protection shields accounts from persistent security system locks.",
                            fontSize = 10.sp,
                            color = Color.DarkGray
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSuspendDemoDialog = false }) {
                        Text("Dismiss")
                    }
                }
            )
        }

        if (showEditProfileDialog) {
            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Update Identity Profile",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Configure your profile bio/skills and provide accurate contact number options for active contract partners to reach you.",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )

                        OutlinedTextField(
                            value = editContact,
                            onValueChange = { editContact = it },
                            label = { Text("Contact Number (Mobile / WhatsApp)") },
                            placeholder = { Text("e.g. +88017XXXXXXXX") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color.LightGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("edit_contact_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray
                            ),
                            singleLine = true
                        )

                        // Payment selector in dialog
                        Text(
                            text = "Primary Escrow Payment Medium:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("BKASH" to "bKash", "NAGAD" to "Nagad", "CASH" to "Cash").forEach { (key, display) ->
                                val selected = editPaymentMedium == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .background(
                                            color = if (selected) {
                                                if (key == "BKASH") Color(0xFFE2125B)
                                                else if (key == "NAGAD") Color(0xFFF04B23)
                                                else Color(0xFF2C5364)
                                            } else Color(0xFF132A32),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { 
                                            editPaymentMedium = key
                                            if (key == "CASH") editPaymentNumber = ""
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = display,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        if (editPaymentMedium != "CASH") {
                            OutlinedTextField(
                                value = editPaymentNumber,
                                onValueChange = { editPaymentNumber = it },
                                label = { Text("$editPaymentMedium Account Number") },
                                placeholder = { Text("e.g. 017xxxxxxxx") },
                                leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color.LightGray) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth().testTag("edit_payment_number_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFD4AF37),
                                    unfocusedBorderColor = Color.Gray,
                                    focusedLabelColor = Color(0xFFFFD700),
                                    unfocusedLabelColor = Color.LightGray
                                ),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Guild Bio (Skills & Services Offered)") },
                            placeholder = { Text("e.g. Expert custom metal fabrication, electric repair...") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = Color.LightGray) },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("edit_bio_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.updateProfile(editBio, editContact, editPaymentMedium, editPaymentNumber)
                            showEditProfileDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4AF37),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("save_profile_btn")
                    ) {
                        Text("SAVE CHANGES", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileRowItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.LightGray.copy(alpha = 0.6f), fontSize = 13.sp)
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun BenefitRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    titleColor: Color = Color.White,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (titleColor != Color.White) titleColor else Color(0xFFD4AF37),
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = titleColor, fontSize = 14.sp)
            Text(text = description, color = Color.LightGray.copy(alpha = 0.8f), fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}
