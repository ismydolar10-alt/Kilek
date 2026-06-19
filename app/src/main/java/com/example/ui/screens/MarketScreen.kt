package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import com.example.data.Job
import com.example.ui.GuildViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    viewModel: GuildViewModel,
    onJobClick: (Int) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()
    val filterLocation by viewModel.filterLocation.collectAsState()

    val groundedSearchQuery by viewModel.groundedSearchQuery.collectAsState()
    val groundedSearchResult by viewModel.groundedSearchResult.collectAsState()
    val isSearchingGrounded by viewModel.isSearchingGrounded.collectAsState()
    var customSearchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showGuestRestrictionDialog by remember { mutableStateOf(false) }

    // Creation states
    var jobTitle by remember { mutableStateOf("") }
    var jobDesc by remember { mutableStateOf("") }
    var jobPayout by remember { mutableStateOf("") }
    var selectedWalletType by remember { mutableStateOf("bKash") } // bKash or Nagad
    var walletNumber by remember { mutableStateOf("") }
    var selectedWorkLoc by remember { mutableStateOf("Dhaka, Banani") }

    // Dropdowns
    val locationsList = listOf(
        "Dhaka, Banani",
        "Dhaka, Gulshan",
        "Dhaka, Dhanmondi",
        "Dhaka, Uttara",
        "Chittagong, GEC",
        "Sylhet, Zindabazar",
        "Rajshahi, Saheb Bazar"
    )
    var expandedJobLoc by remember { mutableStateOf(false) }

    // Escrow simulation steps inside post dialog
    var escrowStep by remember { mutableStateOf(0) } // 0: input, 1: simulated OTP & PIN, 2: Upload Payment & AI Screenshot Audit, 3: success
    var simulatedOtp by remember { mutableStateOf("") }
    var simulatedPin by remember { mutableStateOf("") }

    // AI Payment screenshot audit states
    var uploadedScreenshotName by remember { mutableStateOf("") }
    var providedTxnId by remember { mutableStateOf("") }
    var aiAuditFeedback by remember { mutableStateOf("") }
    var isAuditingPayment by remember { mutableStateOf(false) }

    // Filtering logic (match people within the same area by default or custom filter)
    val matchedJobs = remember(allJobs, filterLocation, currentUser) {
        val activeLocation = filterLocation.ifBlank {
            currentUser?.location ?: "Dhaka, Banani"
        }
        allJobs.filter {
            it.location.equals(activeLocation, ignoreCase = true)
        }
    }

    val isGuestMode by viewModel.isGuestMode.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "GUILD MARKETPLACE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Matching in: ${filterLocation.ifBlank { currentUser?.location ?: "Dhaka, Banani" }}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    // Quick location match selector icon
                    var locDropDownExpanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { locDropDownExpanded = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter Location", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = locDropDownExpanded,
                        onDismissRequest = { locDropDownExpanded = false }
                    ) {
                        if (currentUser != null) {
                            DropdownMenuItem(
                                text = { Text("My Location (${currentUser?.location})") },
                                onClick = {
                                    viewModel.updateLocationFilter(currentUser?.location ?: "Dhaka, Banani")
                                    locDropDownExpanded = false
                                }
                            )
                        }
                        locationsList.forEach { loc ->
                            DropdownMenuItem(
                                text = { Text(loc) },
                                onClick = {
                                    viewModel.updateLocationFilter(loc)
                                    locDropDownExpanded = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF102830))
            )
        },
        floatingActionButton = {
            if (currentUser?.role == "REQUESTOR" || isGuestMode) {
                FloatingActionButton(
                    onClick = {
                        if (isGuestMode) {
                            showGuestRestrictionDialog = true
                        } else {
                            escrowStep = 0
                            showCreateDialog = true
                        }
                    },
                    containerColor = Color(0xFFD4AF37), // Metallic gold
                    contentColor = Color.Black,
                    modifier = Modifier.testTag("post_job_fab"),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Post New Job")
                }
            }
        },
        containerColor = Color(0xFF0C1B20)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // User Brief Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isGuestMode) Color(0xFF1E2629) else Color(0xFF132A32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGuestMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.Gray, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Guest Explorer",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.LightGray
                                )
                                Text(
                                    text = "Join the Guild for NID Escrow Protection",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        Button(
                            onClick = { viewModel.clearGuestMode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("JOIN NOW", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFD4AF37), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser?.fullName?.take(1)?.uppercase() ?: "U",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentUser?.fullName ?: "Guild Member",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (currentUser?.isVerified == true) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(Color(0xFF3897F0), shape = CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Verified Blue Tick",
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("🌟", fontSize = 12.sp)
                                    }
                                }
                                Text(
                                    text = "${currentUser?.role} | Verified NID: ${currentUser?.nidNumber}",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                        // Status Badge
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "SECURE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isGuestMode) {
                NidVerificationGuestPlaceholder(
                    onVerifyClick = {
                        viewModel.clearGuestMode()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Grounded AI Search Bar and Standard Rates Intelligence Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("grounded_ai_rates_search_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Grounded AI Rates & Area Intelligence",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        // Real-time search grounding badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1B4D3E), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Google Grounded",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Query live Google Search grounded index to view typical odd-job pricing standards or locate materials in your area.",
                        fontSize = 11.sp,
                        color = Color.LightGray.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Input Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customSearchText,
                            onValueChange = { customSearchText = it },
                            placeholder = { Text("e.g. plumbing repair standard rates Dhaka Banani", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("grounded_ai_search_input"),
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                if (customSearchText.isNotEmpty()) {
                                    IconButton(onClick = { customSearchText = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear input", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedContainerColor = Color(0xFF0C1B20),
                                unfocusedContainerColor = Color(0xFF0C1B20)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (customSearchText.isNotBlank()) {
                                    viewModel.performGroundedSearch(customSearchText)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("grounded_ai_search_btn")
                        ) {
                            Text("GO", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Suggestion Queries
                    Text(
                        text = "Tap Quick Suggestions:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFD700)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val suggestions = listOf("Plumbing rates Dhaka", "Banani AC service cost", "General home cleaning fee")
                        suggestions.forEach { sug ->
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF2C5364).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                    .clickable {
                                        customSearchText = sug
                                        viewModel.performGroundedSearch(sug)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("sug_${sug.take(5).lowercase()}")
                            ) {
                                Text(
                                    text = sug,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Loading State
                    if (isSearchingGrounded) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color(0xFFFFD700),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Querying live index + Google Search grounding...",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    // Result presentation
                    if (groundedSearchResult.isNotEmpty() && !isSearchingGrounded) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grounded_search_result_box"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1B20)),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Search Query: \"$groundedSearchQuery\"",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.LightGray,
                                        modifier = Modifier.weight(1f)
                                    )
                                    // Clear result button
                                    IconButton(
                                        onClick = { viewModel.clearGroundedSearch() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear result", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .height(1.dp)
                                        .background(Color.Gray.copy(alpha = 0.2f))
                                )
                                Text(
                                    text = groundedSearchResult,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("grounded_ai_intelligence", groundedSearchResult)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied intelligence report to clipboard!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD700)),
                                        border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .height(30.dp)
                                            .testTag("copy_grounded_report_btn")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("COPY DETAILS", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section title
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Matched Gigs Area Matching",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = "${matchedJobs.size} Found",
                    fontSize = 13.sp,
                    color = Color(0xFFD4AF37)
                )
            }

            if (matchedJobs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No match",
                            modifier = Modifier.size(64.dp),
                            tint = Color.White.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No open odd jobs in ${filterLocation.ifBlank { currentUser?.location ?: "Dhaka" }}",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Try switching areas from the filter dialog above.",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matchedJobs, key = { it.id }) { job ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJobClick(job.id) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = job.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "৳${job.payout.toInt()}",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD4AF37),
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = job.description,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = "location",
                                            modifier = Modifier.size(14.dp),
                                            tint = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = job.location,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }

                                    // Escrow and workflow Badge status
                                    val statusColor = when (job.status) {
                                        "OPEN" -> Color(0xFF2196F3)
                                        "DEPOSITED" -> Color(0xFFFF9800)
                                        "IN_PROGRESS" -> Color(0xFFFF5722)
                                        "SUBMITTED_PROOF" -> Color(0xFF9C27B0)
                                        "COMPLETED" -> Color(0xFF4CAF50)
                                        "DISPUTED" -> Color(0xFFE91E63)
                                        else -> Color.Gray
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = when (job.status) {
                                                "DEPOSITED" -> "ESCROW DEPOSITED (30%)"
                                                "SUBMITTED_PROOF" -> "PROOF FILED"
                                                else -> job.status
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialog to Post Job and initiate bKash/Nagad Escrow Upfront Partial Payment ---
        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payments, contentDescription = null, tint = Color(0xFFE91E63))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (escrowStep < 2) "Post Job & Lock Escrow" else "Escrow Confirmed!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (escrowStep == 0) {
                            Text(
                                "To post a work on Guild Hunter, we secure hunters by locking a partial deposit upfront in our secure escrow.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Job parameters
                            OutlinedTextField(
                                value = jobTitle,
                                onValueChange = { jobTitle = it },
                                label = { Text("Task Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("job_title_input")
                            )

                            OutlinedTextField(
                                value = jobDesc,
                                onValueChange = { jobDesc = it },
                                label = { Text("Task Completion Details") },
                                modifier = Modifier.fillMaxWidth().height(80.dp).testTag("job_desc_input")
                            )

                            OutlinedTextField(
                                value = jobPayout,
                                onValueChange = { jobPayout = it },
                                label = { Text("Payout Offer Amount (৳ BDT)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("job_payout_input")
                            )

                            // Escrow source
                            Text("Mobile Escrow Provider:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { selectedWalletType = "bKash" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedWalletType == "bKash") Color(0xFFE2125D) else Color.LightGray,
                                        contentColor = if (selectedWalletType == "bKash") Color.White else Color.Black
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("bKash")
                                }
                                Button(
                                    onClick = { selectedWalletType = "Nagad" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedWalletType == "Nagad") Color(0xFFEA5A24) else Color.LightGray,
                                        contentColor = if (selectedWalletType == "Nagad") Color.White else Color.Black
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Nagad")
                                }
                            }

                            OutlinedTextField(
                                value = walletNumber,
                                onValueChange = { walletNumber = it },
                                label = { Text("$selectedWalletType Number") },
                                placeholder = { Text("01XXXXXXXXX") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("wallet_number_input")
                            )

                            // Location dropdown trigger
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedWorkLoc,
                                    onValueChange = {},
                                    label = { Text("Job Location Area") },
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    trailingIcon = {
                                        IconButton(onClick = { expandedJobLoc = true }) {
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                        }
                                    }
                                )
                                DropdownMenu(
                                    expanded = expandedJobLoc,
                                    onDismissRequest = { expandedJobLoc = false }
                                ) {
                                    locationsList.forEach { loc ->
                                        DropdownMenuItem(
                                            text = { Text(loc) },
                                            onClick = {
                                                selectedWorkLoc = loc
                                                expandedJobLoc = false
                                            }
                                        )
                                    }
                                }
                            }

                            val payoutVal = jobPayout.toDoubleOrNull() ?: 0.0
                            if (payoutVal > 0) {
                                val upfrontDep = payoutVal * 0.3
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE91E63).copy(alpha = 0.1f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Escrow Policy: Upfront Locked Deposit (30%): ৳${upfrontDep.toInt()}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color(0xFFE91E63)
                                        )
                                        Text(
                                            text = "The remaining balancing 70% (৳${(payoutVal * 0.7).toInt()}) will be paid upon job completion validation.",
                                            fontSize = 10.sp,
                                            color = Color.Black.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }

                        } else if (escrowStep == 1) {
                            // Immersive dynamic payment challenge overlay mimicking standard bKash/Nagad app widget
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (selectedWalletType == "bKash") Color(0xFFE2125D) else Color(0xFFEA5A24),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$selectedWalletType Secure Checkpoint",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Receiver: Guild Escrow Limited",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp
                                    )
                                    val payoutVal = jobPayout.toDoubleOrNull() ?: 0.0
                                    Text(
                                        text = "Charge: ৳${(payoutVal * 0.3).toInt()}",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }

                            Text(
                                "Enter simulated SMS OTP code & wallet PIN to confirm transactional lock.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )

                            OutlinedTextField(
                                value = simulatedOtp,
                                onValueChange = { simulatedOtp = it },
                                label = { Text("Simulated OTP (e.g. 123456)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("otp_input")
                            )

                            OutlinedTextField(
                                value = simulatedPin,
                                onValueChange = { simulatedPin = it },
                                label = { Text("$selectedWalletType 4-Digit Secret PIN") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("pin_input")
                            )
                        } else if (escrowStep == 2) {
                            val payoutVal = jobPayout.toDoubleOrNull() ?: 0.0
                            val partialDeposit = payoutVal * 0.3
                            val txnFee = partialDeposit * 0.0185
                            val totalCharged = partialDeposit + txnFee

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Bangladeshi Payment Escrow Verification",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD700),
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Escrow Partial (30%): ৳${partialDeposit.toInt()} BDT", fontSize = 11.sp, color = Color.LightGray)
                                    Text("Transaction fee (1.85%): ৳${txnFee.toInt()} BDT", fontSize = 11.sp, color = Color.LightGray)
                                    Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))
                                    Text(
                                        text = "Total Payable: ৳${totalCharged.toInt()} BDT",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (selectedWalletType == "bKash") Color(0xFFE2125B) else Color(0xFFEA5A24)
                                    )
                                }
                            }

                            Text(
                                text = "Choose a Payment Screenshot to upload:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        uploadedScreenshotName = "bkash_payment_success.png"
                                        providedTxnId = "BK" + (10000000..99999999).random().toString() + "S"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Correct Receipt", fontSize = 9.sp, color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        uploadedScreenshotName = "wrong_or_missing_fee.png"
                                        providedTxnId = "BK123"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Missing Fee Receipt", fontSize = 9.sp, color = Color.White)
                                }
                            }

                            if (uploadedScreenshotName.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Green, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Selected: $uploadedScreenshotName",
                                        color = Color.Green,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = providedTxnId,
                                onValueChange = { providedTxnId = it },
                                label = { Text("Transaction ID (TxnID)") },
                                placeholder = { Text("e.g. BK89234857S") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("txn_input")
                            )

                            if (isAuditingPayment) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI Agent is auditing mobile receipt fee...", fontSize = 11.sp, color = Color.LightGray)
                                }
                            }

                            if (aiAuditFeedback.isNotEmpty()) {
                                val isError = aiAuditFeedback.contains("Rejected", ignoreCase = true)
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isError) Color(0xFF420D0D) else Color(0xFF0D3212)
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = aiAuditFeedback,
                                        fontSize = 11.sp,
                                        color = if (isError) Color(0xFFFF8B8B) else Color(0xFF8BFF8B),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    val payoutVal = jobPayout.toDoubleOrNull() ?: 0.0
                    val partialDeposit = payoutVal * 0.3
                    val txnFee = partialDeposit * 0.0185

                    Button(
                        onClick = {
                            if (escrowStep == 0) {
                                if (jobTitle.isNotBlank() && jobDesc.isNotBlank() && payoutVal > 0 && walletNumber.isNotBlank()) {
                                    escrowStep = 1
                                } else {
                                    Toast.makeText(context, "Please fill in all details.", Toast.LENGTH_SHORT).show()
                                }
                            } else if (escrowStep == 1) {
                                if (simulatedOtp.isNotBlank() && simulatedPin.isNotBlank()) {
                                    escrowStep = 2
                                    // Prepopulate some default accurate details to make it clean on click
                                    uploadedScreenshotName = "bkash_payment_success.png"
                                    providedTxnId = "BK" + (10000000..99999999).random().toString() + "S"
                                } else {
                                    Toast.makeText(context, "Please enter correct SMS OTP and secure PIN code.", Toast.LENGTH_SHORT).show()
                                }
                            } else if (escrowStep == 2) {
                                if (providedTxnId.isBlank() || uploadedScreenshotName.isBlank()) {
                                    Toast.makeText(context, "Please select/upload a screenshot and enter TxnID.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    isAuditingPayment = true
                                    aiAuditFeedback = ""
                                    val (isApproved, feedback) = viewModel.auditPaymentScreenshot(
                                        walletType = selectedWalletType,
                                        amountNeeded = partialDeposit,
                                        feeNeeded = txnFee,
                                        screenshotName = uploadedScreenshotName,
                                        txnId = providedTxnId
                                    )
                                    isAuditingPayment = false
                                    aiAuditFeedback = feedback

                                    if (isApproved) {
                                        viewModel.createJob(
                                            title = jobTitle,
                                            description = jobDesc,
                                            payout = payoutVal,
                                            bKashNagad = "$selectedWalletType $walletNumber (Verified Txn: $providedTxnId)",
                                            location = selectedWorkLoc,
                                            onSuccess = {
                                                showCreateDialog = false
                                                // reset
                                                jobTitle = ""
                                                jobDesc = ""
                                                jobPayout = ""
                                                walletNumber = ""
                                                simulatedOtp = ""
                                                simulatedPin = ""
                                                uploadedScreenshotName = ""
                                                providedTxnId = ""
                                                aiAuditFeedback = ""
                                                escrowStep = 0
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (escrowStep == 2) Color(0xFFFFD700) else Color(0xFF102830),
                            contentColor = if (escrowStep == 2) Color.Black else Color.White
                        ),
                        enabled = !isAuditingPayment
                    ) {
                        Text(
                            text = when (escrowStep) {
                                0 -> "SECURE UPFRONT"
                                1 -> "CONFIRM PIN LOCK"
                                else -> "AI SCREENSHOT AUDIT & CONFIRM"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showGuestRestrictionDialog) {
            GuestRestrictionDialog(
                onDismiss = { showGuestRestrictionDialog = false },
                onRegisterLogin = {
                    showGuestRestrictionDialog = false
                    viewModel.clearGuestMode()
                }
            )
        }
    }
}

@Composable
fun GuestRestrictionDialog(
    onDismiss: () -> Unit,
    onRegisterLogin: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Restricted Action",
                    tint = Color(0xFFE94560),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Access Restricted", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        text = {
            Text(
                text = "You are currently browsing as a guest. Please sign in or register an identity with your State NID to post tasks, apply for jobs, write posts, follow others, and communicate with other hunters/requestors.",
                fontSize = 14.sp,
                color = Color.LightGray
            )
        },
        confirmButton = {
            Button(
                onClick = onRegisterLogin,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black)
            ) {
                Text("Register / Sign In", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Looking", color = Color.Gray)
            }
        }
    )
}

@Composable
fun NidVerificationGuestPlaceholder(
    onVerifyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nid_verification_guest_placeholder"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A30)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE94560).copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFE94560).copy(alpha = 0.15f), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Unverified Identity Status",
                        tint = Color(0xFFE94560),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "National ID Verification Status",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFE94560), shape = CircleShape)
                        )
                        Text(
                            text = "STATUS: UNVERIFIED GUEST",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE94560),
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Text(
                text = "Anonymous guest browsers are restricted from core marketplace features to prevent scam risks and protect escrow deposits. Create an identity and provide a standard local National ID (NID) to unlock job applications, task listings, chats, and payouts.",
                color = Color.LightGray.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Button(
                onClick = onVerifyClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD4AF37),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("verify_identity_guest_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "VERIFY IDENTITY NOW",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
