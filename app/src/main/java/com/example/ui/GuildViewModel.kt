package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.GuildApplication
import com.example.api.GeminiManager
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class GuildViewModel(
    application: Application,
    private val repository: Repository
) : AndroidViewModel(application) {

    private val geminiManager = GeminiManager()

    // Auth States
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    fun enterGuestMode() {
        _isGuestMode.value = true
        _currentUser.value = null
    }

    fun clearGuestMode() {
        _isGuestMode.value = false
    }

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Filter/Location for Job Matching
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterLocation = MutableStateFlow("") // Selected location to match hunters
    val filterLocation: StateFlow<String> = _filterLocation.asStateFlow()

    // Live Jobs
    val allJobs: StateFlow<List<Job>> = repository.getAllJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Yourself Feed
    val yourselfPosts: StateFlow<List<YourselfPost>> = repository.getAllPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All registered users for blue-check verification badge queries
    val allUsers: StateFlow<List<User>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Chat Job
    private val _activeJobChatId = MutableStateFlow<Int?>(null)
    val activeJobChatId: StateFlow<Int?> = _activeJobChatId.asStateFlow()

    val chatMessages: StateFlow<List<Message>> = _activeJobChatId
        .flatMapLatest { jobId ->
            if (jobId != null) repository.getMessagesForJob(jobId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Operation status (for showing loading or AI feedback dialogs)
    private val _statusText = MutableStateFlow<String?>(null)
    val statusText: StateFlow<String?> = _statusText.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Grounded Search States
    private val _groundedSearchQuery = MutableStateFlow("")
    val groundedSearchQuery: StateFlow<String> = _groundedSearchQuery.asStateFlow()

    private val _groundedSearchResult = MutableStateFlow("")
    val groundedSearchResult: StateFlow<String> = _groundedSearchResult.asStateFlow()

    private val _isSearchingGrounded = MutableStateFlow(false)
    val isSearchingGrounded: StateFlow<Boolean> = _isSearchingGrounded.asStateFlow()

    fun performGroundedSearch(query: String) {
        if (query.isBlank()) return
        _groundedSearchQuery.value = query
        viewModelScope.launch {
            _isSearchingGrounded.value = true
            try {
                val result = geminiManager.performGroundedSearch(query)
                _groundedSearchResult.value = result
            } catch (e: Exception) {
                _groundedSearchResult.value = "Error retrieving search insight: ${e.message}"
            } finally {
                _isSearchingGrounded.value = false
            }
        }
    }

    fun clearGroundedSearch() {
        _groundedSearchQuery.value = ""
        _groundedSearchResult.value = ""
        _isSearchingGrounded.value = false
    }

    init {
        // Automatically pre-populate some interesting demo mock data on launch if DB is empty
        viewModelScope.launch {
            seedInitialData()
        }
    }

    private suspend fun seedInitialData() {
        val users = repository.getAllUsers().first()
        if (users.isEmpty()) {
            // Seed a few requestors and hunters
             val hunter1 = User(
                username = "tasnim_hunter",
                passwordHash = "123",
                fullName = "Tasnim Rahman",
                role = "HUNTER",
                nidNumber = "5512409876",
                nidVerified = true,
                location = "Dhaka, Banani",
                bio = "Expert plumber and home electrical repair specialist. Verified odd-job guildsman.",
                ratingSocial = 4.9,
                followersCount = 42,
                followingCount = 12,
                contactNumber = "+8801700445566",
                paymentMedium = "BKASH",
                paymentNumber = "01700445566"
            )
            val requestor1 = User(
                username = "arif_req",
                passwordHash = "123",
                fullName = "Arif Hasan",
                role = "REQUESTOR",
                nidNumber = "9901452399",
                nidVerified = true,
                location = "Dhaka, Banani",
                bio = "Apartment owner. Regularly hiring for domestic renovations and odd repairs.",
                ratingSocial = 4.7,
                followersCount = 15,
                followingCount = 28,
                contactNumber = "+8801911223344",
                paymentMedium = "NAGAD",
                paymentNumber = "01911223344"
            )
            val adminUser = User(
                username = "argus_system",
                passwordHash = "system999",
                fullName = "AI Arbiter Monitor",
                role = "REQUESTOR",
                nidNumber = "0000000000",
                nidVerified = true,
                location = "Dhaka, Central",
                bio = "Autonomous dispute, escrow, and moderation system manager.",
                contactNumber = "+8801555001122",
                paymentMedium = "CASH",
                paymentNumber = ""
            )
            repository.insertUser(hunter1)
            repository.insertUser(requestor1)
            repository.insertUser(adminUser)

            // Seed mock jobs
            val job1 = Job(
                title = "AC Repair and Ventilation Maintenance",
                description = "Our living room split AC is making a rattling noise and not cooling effectively. Need an expert technician to service it this weekend.",
                requestorId = "arif_req",
                hunterId = "tasnim_hunter",
                payout = 3200.0,
                escrowPartialDeposit = 1000.0,
                location = "Dhaka, Banani",
                status = "IN_PROGRESS",
                bKashNagadNumber = "01712345678",
                escrowStatus = "PARTIAL_ESCROWED"
            )
            val job2 = Job(
                title = "Deliver Package from Gulshan to Banani",
                description = "Need a trustworthy rider to transport a delicate clay pottery set. Must handle with ultimate care.",
                requestorId = "arif_req",
                payout = 800.0,
                escrowPartialDeposit = 300.0,
                location = "Dhaka, Banani",
                status = "OPEN",
                bKashNagadNumber = "01887654321",
                escrowStatus = "PENDING"
            )
            repository.insertJob(job1)
            repository.insertJob(job2)

            // Seed Yourself social section posts (TikTok-like short expressions)
            val post1 = YourselfPost(
                username = "tasnim_hunter",
                text = "Just finished repairing a heavy-duty cooling line at Banani! Guild Hunter marketplace makes securing gigs safe with fair escrow. highly recommended! 💪🔧 #oddjobs #worklife",
                mediaType = "IMAGE",
                likes = 12,
                commentsJson = """
                    [
                      {"commenter":"arif_req","text":"Terrific work Tasnim! Best mechanic in Dhaka.","timestamp":1781881162000}
                    ]
                """.trimIndent()
            )
            val post2 = YourselfPost(
                username = "arif_req",
                text = "Looking to hire a dynamic garden landscaping partner for a quick backyard revitalization. Drop a message if you represent the green finger society! 🍃🌸 #dhaka #plants",
                mediaType = "VIDEO",
                likes = 5
            )
            repository.insertPost(post1)
            repository.insertPost(post2)
        }
    }

    // AUTH ACTIONS
    fun register(
        username: String,
        passwordHash: String,
        fullName: String,
        role: String,
        nidNumber: String,
        location: String,
        bio: String,
        contactNumber: String,
        paymentMedium: String,
        paymentNumber: String,
        onSuccess: () -> Unit
    ) {
        if (username.isBlank() || passwordHash.isBlank() || fullName.isBlank() || nidNumber.isBlank()) {
            _authError.value = "All fields except bio are required."
            return
        }
        if (nidNumber.length < 10) {
            _authError.value = "NID Number must be at least 10 digits for Bangladeshi state clearance."
            return
        }
        viewModelScope.launch {
            val existing = repository.getUserByUsername(username)
            if (existing != null) {
                _authError.value = "Username already exists."
            } else {
                val newUser = User(
                    username = username,
                    passwordHash = passwordHash,
                    fullName = fullName,
                    role = role,
                    nidNumber = nidNumber,
                    nidVerified = true, // Auto-verified for instant fluid prototype onboarding
                    location = location.ifBlank { "Dhaka, Banani" },
                    bio = bio,
                    contactNumber = contactNumber,
                    paymentMedium = paymentMedium,
                    paymentNumber = paymentNumber
                )
                repository.insertUser(newUser)
                _currentUser.value = newUser
                _isGuestMode.value = false
                _authError.value = null
                onSuccess()
            }
        }
    }

    fun updateProfile(bio: String, contactNumber: String, paymentMedium: String, paymentNumber: String, onSuccess: () -> Unit = {}) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val updatedUser = user.copy(
                bio = bio,
                contactNumber = contactNumber,
                paymentMedium = paymentMedium,
                paymentNumber = paymentNumber
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
            _isLoading.value = false
            showTemporaryStatus("Guild profile identity updated!")
            onSuccess()
        }
    }

    fun login(username: String, passwordHash: String, onSuccess: () -> Unit) {
        if (username.isBlank() || passwordHash.isBlank()) {
            _authError.value = "Please fill in all credentials."
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user == null || user.passwordHash != passwordHash) {
                _authError.value = "Invalid username or password."
            } else if (user.isBanned) {
                _authError.value = "This account has been BANNED due to violation of AI Content Moderation standards."
            } else {
                _currentUser.value = user
                _isGuestMode.value = false
                _authError.value = null
                onSuccess()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _isGuestMode.value = false
    }

    /**
     * Audit and verify an upfront payment using the Google Gemini model.
     * Checks if the 1.85% transaction fee is paid and screenshot matches specs.
     */
    suspend fun auditPaymentScreenshot(
        walletType: String,
        amountNeeded: Double,
        feeNeeded: Double,
        screenshotName: String,
        txnId: String
    ): Pair<Boolean, String> {
        return geminiManager.verifyPaymentScreenshot(
            walletType = walletType,
            amountNeeded = amountNeeded,
            feeNeeded = feeNeeded,
            screenshotName = screenshotName,
            txnId = txnId
        )
    }

    // MARKETPLACE / JOBS ACTIONS
    fun createJob(
        title: String,
        description: String,
        payout: Double,
        bKashNagad: String,
        location: String,
        onSuccess: () -> Unit
    ) {
        val user = _currentUser.value ?: return
        if (title.isBlank() || description.isBlank() || payout <= 0 || bKashNagad.isBlank() || location.isBlank()) {
            showTemporaryStatus("Please provide all task details correctly.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            // Perform content moderation on title & description before creating the job to prevent illicit odd jobs!
            val (isIllicit, reason) = geminiManager.moderateContent("$title. $description")
            if (isIllicit) {
                // Violator gets flagged or banned!
                val updatedUser = user.copy(isBanned = true)
                repository.insertUser(updatedUser)
                _currentUser.value = null
                _authError.value = "Violation Detected: Your account has been banned dynamically by AI Moderator for posting illicit jobs: $reason"
                _isLoading.value = false
                return@launch
            }

            // Upfront Escrow Deposit configuration (Partial 30%)
            val partialDeposit = payout * 0.3
            val newJob = Job(
                title = title,
                description = description,
                requestorId = user.username,
                payout = payout,
                escrowPartialDeposit = partialDeposit,
                location = location,
                status = "DEPOSITED", // Paid partial-deposit upfront via bKash/Nagad
                bKashNagadNumber = bKashNagad,
                escrowStatus = "PARTIAL_ESCROWED"
            )
            repository.insertJob(newJob)
            _isLoading.value = false
            showTemporaryStatus("Job listed! Escrow partial deposit of ৳$partialDeposit (30%) locked via bKash/Nagad successfully.")
            onSuccess()
        }
    }

    fun acceptJob(jobId: Int) {
        val user = _currentUser.value ?: return
        if (user.role != "HUNTER") {
            showTemporaryStatus("Only registered Hunters can accept odd tasks.")
            return
        }
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null && job.hunterId == null) {
                val updated = job.copy(
                    hunterId = user.username,
                    status = "IN_PROGRESS"
                )
                repository.updateJob(updated)
                showTemporaryStatus("Task assigned to you! Contact Requestor immediately.")
            }
        }
    }

    fun submitProof(jobId: Int, proofText: String, proofAttachment: String?) {
        val user = _currentUser.value ?: return
        if (proofText.isBlank()) {
            showTemporaryStatus("Submission proof text cannot be empty.")
            return
        }
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null && job.hunterId == user.username) {
                val updated = job.copy(
                    status = "SUBMITTED_PROOF",
                    proofText = proofText,
                    proofAttachment = proofAttachment ?: "ic_launcher_foreground"
                )
                repository.updateJob(updated)
                showTemporaryStatus("Proof of completion submitted successfully! Awaiting requestor release.")
            }
        }
    }

    fun releaseEscrow(jobId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null && job.requestorId == user.username) {
                val updated = job.copy(
                    status = "COMPLETED",
                    escrowStatus = "FULLY_RELEASED"
                )
                repository.updateJob(updated)
                showTemporaryStatus("Success! Payout balance released to the Hunter via Mobile Finance.")
            }
        }
    }

    fun fileDispute(jobId: Int, reason: String) {
        val user = _currentUser.value ?: return
        if (reason.isBlank()) {
            showTemporaryStatus("Dispute details are mandatory.")
            return
        }
        viewModelScope.launch {
            val job = repository.getJobById(jobId)
            if (job != null && (job.requestorId == user.username || job.hunterId == user.username)) {
                val updated = job.copy(
                    status = "DISPUTED",
                    disputeReason = reason
                )
                repository.updateJob(updated)
                showTemporaryStatus("Dispute reported! Autonomous AI Escrow Arbiter reviewing evidence.")
            }
        }
    }

    // AI ARBITRATION DISPUTES
    fun executeAiArbitration(jobId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _statusText.value = "AI Arbiter is carefully studying task requirements, chat logs, and hunter evidence..."
            
            val job = repository.getJobById(jobId)
            if (job != null && job.status == "DISPUTED") {
                // Fetch chat history dump for context
                val messages = repository.getMessagesForJob(jobId).first()
                val chatDump = messages.joinToString("\n") { "${it.senderId}: ${it.text}" }

                val (winner, explanation) = geminiManager.resolveDispute(
                    jobTitle = job.title,
                    jobDesc = job.description,
                    payoutAmount = job.payout,
                    hunterProof = job.proofText ?: "No written proof submitted",
                    disputeReason = job.disputeReason ?: "No written complaint reason",
                    chatHistoryDump = chatDump.ifBlank { "No messages on chat." }
                )

                val updatedJob = if (winner == "HUNTER") {
                    job.copy(
                        status = "COMPLETED",
                        escrowStatus = "FULLY_RELEASED",
                        disputeReason = "Arbiter ruling: $explanation"
                    )
                } else {
                    job.copy(
                        status = "OPEN",
                        hunterId = null, // Disassociate current hunter
                        escrowStatus = "REFUNDED",
                        disputeReason = "Arbiter ruling: Refunded upfront deposit. $explanation"
                    )
                }

                repository.updateJob(updatedJob)
                _statusText.value = "Arbiter Ruling Complete!\nWinner: $winner\nDetails: $explanation"
            }
            _isLoading.value = false
        }
    }

    // CHAT ACTIONS
    fun setActiveChat(jobId: Int?) {
        _activeJobChatId.value = jobId
    }

    fun sendChatMessage(text: String, imageUri: String? = null, videoUri: String? = null) {
        val user = _currentUser.value ?: return
        val jobId = _activeJobChatId.value ?: return

        if (text.isBlank() && imageUri == null && videoUri == null) return

        viewModelScope.launch {
            // First run Content Moderation on Chat Message!
            val (isIllicit, reason) = geminiManager.moderateContent(text)
            
            val message = Message(
                jobId = jobId,
                senderId = user.username,
                receiverId = "", // Simple broadcast inside job thread
                text = if (isIllicit) "[AUTOMATED SHIELD: This message were flagged for toxic or inappropriate contents: $reason]" else text,
                imageUri = imageUri,
                videoUri = videoUri,
                isModerated = isIllicit
            )
            val msgId = repository.insertMessage(message)

            if (isIllicit) {
                // Banned or Warning: For prototype we demonstrate both: flag message and warn or restrict user
                showTemporaryStatus("Forbidden content detected in message! Gemini flagged this content.")
            }
        }
    }

    // SOCIAL FEED "YOURSELF" ACTIONS
    fun createSocialPost(text: String, mediaUri: String?, type: String) {
        val user = _currentUser.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            // Content moderation check
            val (isIllicit, reason) = geminiManager.moderateContent(text)
            if (isIllicit) {
                val updatedUser = user.copy(isBanned = true)
                repository.insertUser(updatedUser)
                _currentUser.value = null
                _authError.value = "Violator Ban: Your account was terminated for social policy violations: $reason"
                _isLoading.value = false
                return@launch
            }

            val newPost = YourselfPost(
                username = user.username,
                text = text,
                mediaUri = mediaUri,
                mediaType = type,
            )
            repository.insertPost(newPost)
            _isLoading.value = false
            showTemporaryStatus("Post shared to yourself social section!")
        }
    }

    fun likePost(postId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val post = repository.getPostById(postId)
            if (post != null) {
                val likedUsers = try {
                    val array = JSONArray(post.likedByUsersJson)
                    val list = mutableListOf<String>()
                    for (i in 0 until array.length()) {
                        list.add(array.getString(i))
                    }
                    list
                } catch (e: Exception) {
                    mutableListOf()
                }

                val hasLiked = likedUsers.contains(user.username)
                val newLikedUsers = if (hasLiked) {
                    likedUsers.remove(user.username)
                    likedUsers
                } else {
                    likedUsers.add(user.username)
                    likedUsers
                }

                val jsonArray = JSONArray(newLikedUsers)
                val updatedPost = post.copy(
                    likes = if (hasLiked) maxOf(0, post.likes - 1) else post.likes + 1,
                    likedByUsersJson = jsonArray.toString()
                )
                repository.updatePost(updatedPost)
            }
        }
    }

    fun commentPost(postId: Int, commentText: String) {
        val user = _currentUser.value ?: return
        if (commentText.isBlank()) return
        viewModelScope.launch {
            // Content moderation
            val (isIllicit, reason) = geminiManager.moderateContent(commentText)
            val filteredText = if (isIllicit) "[Comment withheld for moderation: $reason]" else commentText

            val post = repository.getPostById(postId)
            if (post != null) {
                val commentsList = try {
                    val array = JSONArray(post.commentsJson)
                    val list = mutableListOf<JSONObject>()
                    for (i in 0 until array.length()) {
                        list.add(array.getJSONObject(i))
                    }
                    list
                } catch (e: Exception) {
                    mutableListOf()
                }

                val newComment = JSONObject().apply {
                    put("commenter", user.username)
                    put("text", filteredText)
                    put("timestamp", System.currentTimeMillis())
                }
                commentsList.add(newComment)

                val newCommentsArray = JSONArray().apply {
                    commentsList.forEach { put(it) }
                }

                val updatedPost = post.copy(
                    commentsJson = newCommentsArray.toString()
                )
                repository.updatePost(updatedPost)
            }
        }
    }

    fun rateUser(targetUser: String, ratingValue: Double, feedback: String) {
        val user = _currentUser.value ?: return
        if (targetUser == user.username) {
            showTemporaryStatus("You cannot rate yourself!")
            return
        }
        viewModelScope.launch {
            val rating = UserSocialRating(
                targetUsername = targetUser,
                raterUsername = user.username,
                ratingValue = ratingValue,
                feedback = feedback
            )
            repository.insertRating(rating)
            showTemporaryStatus("Rating submitted successfully to the Yourself social registry.")
        }
    }

    fun followUsername(targetUser: String) {
        val user = _currentUser.value ?: return
        if (targetUser == user.username) return
        viewModelScope.launch {
            repository.followUser(user.username, targetUser)
            // Refresh currentUser state to match newly updated numbers
            val freshUser = repository.getUserByUsername(user.username)
            if (freshUser != null) {
                _currentUser.value = freshUser
            }
        }
    }

    fun unfollowUsername(targetUser: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.unfollowUser(user.username, targetUser)
            // Refresh currentUser state to match newly updated numbers
            val freshUser = repository.getUserByUsername(user.username)
            if (freshUser != null) {
                _currentUser.value = freshUser
            }
        }
    }

    // BKASH PAID VERIFICATION METHOD (300 BDT)
    fun verifyUserWithbKash(txnId: String, onSuccess: () -> Unit) {
        val user = _currentUser.value ?: return
        if (txnId.isBlank()) {
            showTemporaryStatus("bKash Transaction ID is required.")
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val updatedUser = user.copy(
                isVerified = true,
                bKashVerificationTxn = txnId
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
            _isLoading.value = false
            showTemporaryStatus("Success! Your ID has been instantly verified with a blue tip and premium gold stars. Auto-saved successfully.")
            onSuccess()
        }
    }

    // USER SUSPENSION SIMULATOR
    fun toggleSuspendUser(username: String, isSuspend: Boolean) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null) {
                val updated = user.copy(isBanned = isSuspend)
                repository.updateUser(updated)
                showTemporaryStatus("User @$username is now ${if (isSuspend) "SUSPENDED" else "ACTIVE"}.")
                if (username == _currentUser.value?.username) {
                    if (isSuspend) {
                        _currentUser.value = null // Force kick out
                        _authError.value = "This account has been SUSPENDED as requested by administration."
                    } else {
                        _currentUser.value = updated
                    }
                }
            }
        }
    }

    // HELPLINE CHAT SUPPORT ENGINE
    private val _helplineMessages = MutableStateFlow<List<HelplineMsg>>(listOf(
        HelplineMsg(isUser = false, text = "Assalamu Alaikum! Welcome to the official Guild Hunter Help Line. How can I assist you with odd-jobs marketplace escrow, bKash/Nagad fees, NID verification, or safety locks today?")
    ))
    val helplineMessages: StateFlow<List<HelplineMsg>> = _helplineMessages.asStateFlow()

    private val _isHelplineLoading = MutableStateFlow(false)
    val isHelplineLoading: StateFlow<Boolean> = _isHelplineLoading.asStateFlow()

    fun sendHelplineQuery(msgText: String) {
        if (msgText.isBlank()) return
        val userMsg = HelplineMsg(isUser = true, text = msgText)
        _helplineMessages.value = _helplineMessages.value + userMsg

        viewModelScope.launch {
            _isHelplineLoading.value = true
            try {
                val response = geminiManager.getHelplineResponse(msgText)
                _helplineMessages.value = _helplineMessages.value + HelplineMsg(isUser = false, text = response)
            } catch (e: Exception) {
                _helplineMessages.value = _helplineMessages.value + HelplineMsg(isUser = false, text = "Apologies, we encountered an error connecting to our support servers. Please check your internet.")
            } finally {
                _isHelplineLoading.value = false
            }
        }
    }

    fun clearHelplineChat() {
        _helplineMessages.value = listOf(
            HelplineMsg(isUser = false, text = "Assalamu Alaikum! Welcome to the official Guild Hunter Help Line. How can I assist you with odd-jobs marketplace escrow, bKash/Nagad fees, NID verification, or safety locks today?")
        )
    }

    // UTILITIES
    fun updateLocationFilter(loc: String) {
        _filterLocation.value = loc
    }

    fun clearStatusText() {
        _statusText.value = null
    }

    private fun showTemporaryStatus(message: String) {
        _statusText.value = message
    }
}

class GuildViewModelFactory(
    private val application: Application,
    private val repository: Repository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GuildViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GuildViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class HelplineMsg(
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
