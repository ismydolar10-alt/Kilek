package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GuildViewModel
import com.example.ui.GuildViewModelFactory
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Fetch lazy initialized repository from the state Application
                val app = application as GuildApplication
                val factory = GuildViewModelFactory(app, app.repository)
                val mViewModel: GuildViewModel = viewModel(factory = factory)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GuildAppNavigator(viewModel = mViewModel)
                }
            }
        }
    }
}

@Composable
fun GuildAppNavigator(viewModel: GuildViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isGuestMode by viewModel.isGuestMode.collectAsState()

    // Immersive Simple State-based crash-proof Navigation
    var currentScreen by remember { mutableStateOf("AUTH") } // AUTH, HOME, JOB_DETAILS, CHAT_THREAD
    var selectedJobIdForDetail by remember { mutableStateOf<Int?>(null) }
    var activeHomeTab by remember { mutableStateOf("MARKET") } // MARKET, SOCIAL

    // Auto-migrate screen state if logged in or guest browsing
    val loggedIn = currentUser != null
    LaunchedEffect(loggedIn, isGuestMode) {
        if (!loggedIn && !isGuestMode) {
            currentScreen = "AUTH"
        } else {
            if (currentScreen == "AUTH") {
                currentScreen = "HOME"
            }
        }
    }

    Crossfade(targetState = currentScreen, label = "navigation_crossfade") { screen ->
        when (screen) {
            "AUTH" -> {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = {
                        currentScreen = "HOME"
                    }
                )
            }
            "HOME" -> {
                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = activeHomeTab == "MARKET",
                                onClick = { activeHomeTab = "MARKET" },
                                icon = { Icon(Icons.Default.Storefront, contentDescription = "Market") },
                                label = { Text("Marketplace") },
                                modifier = Modifier.testTag("nav_marketplace")
                            )
                            NavigationBarItem(
                                selected = activeHomeTab == "SOCIAL",
                                onClick = { activeHomeTab = "SOCIAL" },
                                icon = { Icon(Icons.Default.Group, contentDescription = "Yourself Hub") },
                                label = { Text("Yourself") },
                                modifier = Modifier.testTag("nav_yourself")
                            )
                            NavigationBarItem(
                                selected = activeHomeTab == "PROFILE",
                                onClick = { activeHomeTab = "PROFILE" },
                                icon = { Icon(Icons.Default.Person, contentDescription = "Profile Details") },
                                label = { Text("Profile") },
                                modifier = Modifier.testTag("nav_profile")
                            )
                        }
                    }
                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        when (activeHomeTab) {
                            "MARKET" -> {
                                MarketScreen(
                                    viewModel = viewModel,
                                    onJobClick = { jobId ->
                                        selectedJobIdForDetail = jobId
                                        currentScreen = "JOB_DETAILS"
                                    }
                                )
                            }
                            "SOCIAL" -> {
                                SocialScreen(viewModel = viewModel)
                            }
                            "PROFILE" -> {
                                ProfileScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
            "JOB_DETAILS" -> {
                selectedJobIdForDetail?.let { id ->
                    JobDetailScreen(
                        jobId = id,
                        viewModel = viewModel,
                        onBack = {
                            currentScreen = "HOME"
                        },
                        onOpenChat = {
                            currentScreen = "CHAT_THREAD"
                        }
                    )
                } ?: run {
                    currentScreen = "HOME"
                }
            }
            "CHAT_THREAD" -> {
                selectedJobIdForDetail?.let { id ->
                    ChatDetailScreen(
                        jobId = id,
                        viewModel = viewModel,
                        onBack = {
                            currentScreen = "JOB_DETAILS"
                        }
                    )
                } ?: run {
                    currentScreen = "HOME"
                }
            }
        }
    }
}
