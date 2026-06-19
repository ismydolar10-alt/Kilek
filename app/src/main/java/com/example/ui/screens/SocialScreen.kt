package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YourselfPost
import com.example.ui.GuildViewModel
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScreen(
    viewModel: GuildViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val yourselfPosts by viewModel.yourselfPosts.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showCreatePost by remember { mutableStateOf(false) }
    val isGuestMode by viewModel.isGuestMode.collectAsState()
    var showGuestRestrictionDialog by remember { mutableStateOf(false) }
    var postText by remember { mutableStateOf("") }
    var postMediaType by remember { mutableStateOf("IMAGE") } // IMAGE, VIDEO, TEXT
    var mockMediaSelect by remember { mutableStateOf("ic_launcher_foreground") }

    // Dialog sheets
    var activeCommentsPostId by remember { mutableStateOf<Int?>(null) }
    var activeRatingUsername by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("YOURSELF HUB", fontWeight = FontWeight.Bold, color = Color.White) },
                actions = {
                    IconButton(
                        onClick = {
                            if (isGuestMode) {
                                showGuestRestrictionDialog = true
                            } else {
                                showCreatePost = true
                            }
                        },
                        modifier = Modifier.testTag("creative_post_button")
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = "Add Post", tint = Color.LightGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF102830))
            )
        },
        containerColor = Color(0xFF070F12)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (yourselfPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                        Text("No social expressions yet. Choose Add above!", color = Color.White.copy(alpha = 0.5f))
                    }
                }
            } else {
                // Vertical-scroll list representing the immersive vertical feed (TikTok cards)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(yourselfPosts, key = { it.id }) { post ->
                        val isVerified = allUsers.find { it.username == post.username }?.isVerified == true
                        TikTokPostCard(
                            post = post,
                            currentUserUsername = currentUser?.username ?: "",
                            isAuthorVerified = isVerified,
                            onLike = {
                                if (isGuestMode) {
                                    showGuestRestrictionDialog = true
                                } else {
                                    viewModel.likePost(post.id)
                                }
                            },
                            onCommentClick = {
                                if (isGuestMode) {
                                    showGuestRestrictionDialog = true
                                } else {
                                    activeCommentsPostId = post.id
                                }
                            },
                            onRateUserClick = {
                                if (isGuestMode) {
                                    showGuestRestrictionDialog = true
                                } else {
                                    activeRatingUsername = post.username
                                }
                            },
                            onFollowToggle = {
                                if (isGuestMode) {
                                    showGuestRestrictionDialog = true
                                } else {
                                    viewModel.followUsername(post.username)
                                }
                            }
                        )
                    }
                }
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFFD4AF37)
                )
            }
        }

        // --- Post Creation Sheet Modal ---
        if (showCreatePost) {
            AlertDialog(
                onDismissRequest = { showCreatePost = false },
                title = { Text("Create 'Yourself' expression", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Express yourself with the system. Posts are dynamically audited for security checks.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        OutlinedTextField(
                            value = postText,
                            onValueChange = { postText = it },
                            label = { Text("What is on your mind?") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("social_post_input")
                        )

                        Text("Select Media Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("TEXT", "IMAGE", "VIDEO").forEach { type ->
                                Button(
                                    onClick = { postMediaType = type },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (postMediaType == type) Color(0xFF2C5364) else Color.LightGray,
                                        contentColor = if (postMediaType == type) Color.White else Color.Black
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(type, fontSize = 11.sp)
                                }
                            }
                        }

                        if (postMediaType != "TEXT") {
                            Text("Select Simulated File Preview:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ic_launcher_foreground", "work_landscape_jpeg", "video_stream_mp4").forEach { preset ->
                                    Button(
                                        onClick = { mockMediaSelect = preset },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (mockMediaSelect == preset) Color(0xFFD4AF37) else Color.LightGray,
                                            contentColor = Color.Black
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(preset.split("_").last(), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.createSocialPost(
                                text = postText,
                                mediaUri = if (postMediaType == "TEXT") null else mockMediaSelect,
                                type = postMediaType
                            )
                            showCreatePost = false
                            postText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF102830))
                    ) {
                        Text("SHARE")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreatePost = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // --- Comments Display Overlay Sheet ---
        activeCommentsPostId?.let { postId ->
            val post = yourselfPosts.find { it.id == postId }
            if (post != null) {
                var newCommentBody by remember { mutableStateOf("") }
                val comments = remember(post.commentsJson) {
                    val list = mutableListOf<Triple<String, String, Long>>()
                    try {
                        val array = JSONArray(post.commentsJson)
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            list.add(
                                Triple(
                                    obj.optString("commenter", "Anonymous"),
                                    obj.optString("text", ""),
                                    obj.optLong("timestamp", 0)
                                )
                            )
                        }
                    } catch (e: Exception) {
                        // blank
                    }
                    list
                }

                AlertDialog(
                    onDismissRequest = { activeCommentsPostId = null },
                    title = { Text("Feed Comments", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.height(180.dp).verticalScroll(rememberScrollState())) {
                                if (comments.isEmpty()) {
                                    Text("Be the first to comment on this expression!", color = Color.Gray, fontSize = 12.sp)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        comments.forEach { (commenter, text, _) ->
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color.LightGray.copy(alpha = 0.2f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("@$commenter", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text(text, fontSize = 13.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 4.dp))

                            OutlinedTextField(
                                value = newCommentBody,
                                onValueChange = { newCommentBody = it },
                                label = { Text("Add comment...") },
                                modifier = Modifier.fillMaxWidth().testTag("comment_input_box")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.commentPost(postId, newCommentBody)
                                newCommentBody = ""
                            }
                        ) {
                            Text("POST COMMENT")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { activeCommentsPostId = null }) {
                            Text("Close")
                        }
                    }
                )
            }
        }

        // --- Social Rating Star feedback widget ---
        activeRatingUsername?.let { targetUser ->
            var starsValue by remember { mutableStateOf(5.0) }
            var feedbackText by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { activeRatingUsername = null },
                title = { Text("Rate @$targetUser Social Express", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Grade their social interaction, verified jobs completed reputation review, or authenticity on Yourself feed.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        // 5 stars clickable selector
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..5).forEach { star ->
                                IconButton(onClick = { starsValue = star.toDouble() }) {
                                    Icon(
                                        imageVector = if (starsValue >= star) Icons.Default.Star else Icons.Default.StarOutline,
                                        contentDescription = "$star Stars",
                                        tint = if (starsValue >= star) Color(0xFFFFD700) else Color.Gray,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }

                        Text("Current Rating: $starsValue Out of 5.0", fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            label = { Text("Write community feedback opinion") },
                            modifier = Modifier.fillMaxWidth().testTag("rating_feedback_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.rateUser(targetUser, starsValue, feedbackText)
                            activeRatingUsername = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF102830))
                    ) {
                        Text("SUBMIT RATING")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeRatingUsername = null }) {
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
fun TikTokPostCard(
    post: YourselfPost,
    currentUserUsername: String,
    isAuthorVerified: Boolean = false,
    onLike: () -> Unit,
    onCommentClick: () -> Unit,
    onRateUserClick: () -> Unit,
    onFollowToggle: () -> Unit
) {
    var hasLiked by remember(post.likedByUsersJson, currentUserUsername) {
        val liked = try {
            val array = JSONArray(post.likedByUsersJson)
            val list = mutableListOf<String>()
            for (i in 0 until array.length()) {
                list.add(array.getString(i))
            }
            list.contains(currentUserUsername)
        } catch (e: Exception) {
            false
        }
        mutableStateOf(liked)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF132A32)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Immersive Media Segment background helper
            if (post.mediaType != "TEXT") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (post.mediaType == "IMAGE") {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(80.dp)
                            )
                            Text(
                                "PHOTO EXPRESS: [${post.mediaUri}]",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            // Video vinyl mockup spinning
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = null,
                                tint = Color(0xFFFFD700).copy(alpha = 0.6f),
                                modifier = Modifier.size(80.dp)
                            )
                            Text(
                                "SIMULATED VIDEO PLAY: [${post.mediaUri}]",
                                color = Color(0xFFFFD700).copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Large styled text
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Dark shadow overlay for details readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
            )

            // Dynamic Info Card Overlay details (bottom aligned)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .fillMaxWidth(0.75f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "@${post.username}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    if (isAuthorVerified) {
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
                        Text("🌟", fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onFollowToggle,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                        modifier = Modifier.height(24.dp).testTag("follow_toggle_btn")
                    ) {
                        Text("Follow", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }

                if (post.mediaType != "TEXT") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = post.text,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 3
                    )
                }
            }

            // Right Engagement sidebar panel
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Likes action
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onLike, modifier = Modifier.testTag("like_button")) {
                        Icon(
                            imageVector = if (hasLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (hasLiked) Color.Red else Color.White
                        )
                    }
                    Text("${post.likes}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Comments Action
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onCommentClick, modifier = Modifier.testTag("comment_button_trigger")) {
                        Icon(Icons.Default.Comment, contentDescription = "Comment", tint = Color.White)
                    }
                    Text("Comments", color = Color.White, fontSize = 10.sp)
                }

                // P2P ratings action
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onRateUserClick, modifier = Modifier.testTag("rate_user_button")) {
                        Icon(Icons.Default.Star, contentDescription = "Rate", tint = Color(0xFFFFD700))
                    }
                    Text("Rate Rep", color = Color.White, fontSize = 10.sp)
                }
            }
        }
    }
}
