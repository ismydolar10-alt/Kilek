package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GuildViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    viewModel: GuildViewModel,
    onAuthSuccess: () -> Unit
) {
    val authError by viewModel.authError.collectAsState()
    var isLoginTab by remember { mutableStateOf(true) }

    // Input States
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("HUNTER") } // HUNTER or REQUESTOR
    var nidNumber by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Dhaka, Banani") }
    var bio by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var paymentMedium by remember { mutableStateOf("BKASH") } // "BKASH", "NAGAD", "CASH"
    var paymentNumber by remember { mutableStateOf("") }

    val locationsList = listOf(
        "Dhaka, Banani",
        "Dhaka, Gulshan",
        "Dhaka, Dhanmondi",
        "Dhaka, Uttara",
        "Chittagong, GEC",
        "Sylhet, Zindabazar",
        "Rajshahi, Saheb Bazar"
    )
    var expandedLocation by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header Logo Area
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Guild Security Shield",
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 12.dp),
                tint = Color(0xFFFFD700) // Guild Gold
            )

            Text(
                text = "GUILD HUNTER",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Secured Odd Jobs & Social Hub",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 32.dp),
                textAlign = TextAlign.Center
            )

            // Tabs Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Tab Headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = { isLoginTab = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLoginTab) Color(0xFFD4AF37) else Color.Transparent,
                                contentColor = if (isLoginTab) Color.Black else Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("tab_login")
                        ) {
                            Text("LOGIN")
                        }
                        Button(
                            onClick = { isLoginTab = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isLoginTab) Color(0xFFD4AF37) else Color.Transparent,
                                contentColor = if (!isLoginTab) Color.Black else Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("tab_register")
                        ) {
                            Text("REGISTER")
                        }
                    }

                    // Form Fields
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("username_input"),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color(0xFFFFD700),
                            unfocusedLabelColor = Color.LightGray,
                            focusedLeadingIconColor = Color(0xFFFFD700),
                            unfocusedLeadingIconColor = Color.LightGray
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("password_input"),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color(0xFFFFD700),
                            unfocusedLabelColor = Color.LightGray,
                            focusedLeadingIconColor = Color(0xFFFFD700),
                            unfocusedLeadingIconColor = Color.LightGray
                        ),
                        singleLine = true
                    )

                    if (!isLoginTab) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name (as in NID)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("name_input"),
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray,
                                focusedLeadingIconColor = Color(0xFFFFD700),
                                unfocusedLeadingIconColor = Color.LightGray
                            ),
                            singleLine = true
                        )

                        // NID Card Verification Input
                        OutlinedTextField(
                            value = nidNumber,
                            onValueChange = { if (it.length <= 17) nidNumber = it },
                            label = { Text("NID Number (Bangladeshi ID)") },
                            placeholder = { Text("e.g. 5512409876") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("nid_input"),
                            leadingIcon = { Icon(Icons.Default.Fingerprint, contentDescription = null) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray,
                                focusedLeadingIconColor = Color(0xFFFFD700),
                                unfocusedLeadingIconColor = Color.LightGray
                            ),
                            singleLine = true
                        )

                        // Contact Number Option Input
                        OutlinedTextField(
                            value = contactNumber,
                            onValueChange = { contactNumber = it },
                            label = { Text("Contact Number (Mobile)") },
                            placeholder = { Text("e.g. +8801700112233") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("contact_input"),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray,
                                focusedLeadingIconColor = Color(0xFFFFD700),
                                unfocusedLeadingIconColor = Color.LightGray
                            ),
                            singleLine = true
                        )

                        // Payment Medium Selection (bKash, Nagad, Cash)
                        Text(
                            text = "Primary Escrow Payment Medium:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700),
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("BKASH" to "bKash", "NAGAD" to "Nagad", "CASH" to "Cash").forEach { (key, display) ->
                                val selected = paymentMedium == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .background(
                                            color = if (selected) {
                                                if (key == "BKASH") Color(0xFFE2125B)
                                                else if (key == "NAGAD") Color(0xFFF04B23)
                                                else Color(0xFF2C5364)
                                            } else Color(0xFF132A32),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { 
                                            paymentMedium = key
                                            if (key == "CASH") paymentNumber = ""
                                        }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = display,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        if (paymentMedium != "CASH") {
                            OutlinedTextField(
                                value = paymentNumber,
                                onValueChange = { paymentNumber = it },
                                label = { Text("$paymentMedium Account Number") },
                                placeholder = { Text("e.g. 017xxxxxxxx") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .testTag("payment_number_input"),
                                leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFFFFD700)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFD4AF37),
                                    unfocusedBorderColor = Color.Gray,
                                    focusedLabelColor = Color(0xFFFFD700),
                                    unfocusedLabelColor = Color.LightGray,
                                    focusedLeadingIconColor = Color(0xFFFFD700),
                                    unfocusedLeadingIconColor = Color.LightGray
                                ),
                                singleLine = true
                            )
                        }

                        // Role Selector Button
                        Text(
                            text = "Select Guild Role:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700), // Guild Gold for extreme contrast
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = role == "HUNTER",
                                        onClick = { role = "HUNTER" },
                                        modifier = Modifier.testTag("role_hunter"),
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFFFFD700),
                                            unselectedColor = Color.LightGray
                                        )
                                    )
                                    Text("Hunter (Job Taker)", color = Color.White)
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = role == "REQUESTOR",
                                        onClick = { role = "REQUESTOR" },
                                        modifier = Modifier.testTag("role_requestor"),
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFFFFD700),
                                            unselectedColor = Color.LightGray
                                        )
                                    )
                                    Text("Requestor (Employer)", color = Color.White)
                                }
                            }
                        }

                        // Location drop down
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            OutlinedTextField(
                                value = location,
                                onValueChange = {},
                                label = { Text("State Area Location") },
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedLocation = true },
                                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color.White,
                                    disabledBorderColor = Color.Gray,
                                    disabledLabelColor = Color.LightGray,
                                    disabledLeadingIconColor = Color(0xFFFFD700),
                                    disabledTrailingIconColor = Color(0xFFFFD700)
                                )
                            )
                            DropdownMenu(
                                expanded = expandedLocation,
                                onDismissRequest = { expandedLocation = false },
                                modifier = Modifier.background(Color(0xFF132A32))
                            ) {
                                locationsList.forEach { loc ->
                                    DropdownMenuItem(
                                        text = { Text(loc, color = Color.White, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            location = loc
                                            expandedLocation = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Profile Guild Bio (Job Skills)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFFFFD700),
                                unfocusedLabelColor = Color.LightGray,
                                focusedLeadingIconColor = Color(0xFFFFD700),
                                unfocusedLeadingIconColor = Color.LightGray
                            )
                        )
                    }

                    // Error Reporting
                    authError?.let { err ->
                        Text(
                            text = err,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag("auth_error"),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Main Submit Action
                    Button(
                        onClick = {
                            if (isLoginTab) {
                                viewModel.login(username, password, onAuthSuccess)
                            } else {
                                viewModel.register(
                                    username,
                                    password,
                                    fullName,
                                    role,
                                    nidNumber,
                                    location,
                                    bio,
                                    contactNumber,
                                    paymentMedium,
                                    paymentNumber,
                                    onAuthSuccess
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(top = 8.dp)
                            .testTag("auth_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isLoginTab) "SIGN IN TO GUILD" else "JOIN THE GUILD (VERIFY NID)",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.enterGuestMode()
                            onAuthSuccess()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD700)),
                        border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("browse_as_guest_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "BROWSE AS GUEST (LOOK AROUND)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
