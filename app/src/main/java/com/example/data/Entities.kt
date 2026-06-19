package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val passwordHash: String, // Simple simulation password hash
    val fullName: String,
    val role: String, // "HUNTER" or "REQUESTOR"
    val nidNumber: String,
    val nidVerified: Boolean = false,
    val isBanned: Boolean = false,
    val location: String = "Dhaka, Banani",
    val bio: String = "",
    val ratingSocial: Double = 5.0,
    val ratedCountSocial: Int = 1,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isVerified: Boolean = false,
    val bKashVerificationTxn: String = "",
    val contactNumber: String = "",
    val paymentMedium: String = "CASH", // "BKASH", "NAGAD", "CASH"
    val paymentNumber: String = ""
)

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val requestorId: String,
    val hunterId: String? = null,
    val payout: Double,
    val escrowPartialDeposit: Double, // Partial deposit upfront
    val location: String, // E.g., "Dhaka, Banani" or "Dhaka, Gulshan"
    val status: String, // "OPEN", "DEPOSITED", "IN_PROGRESS", "SUBMITTED_PROOF", "COMPLETED", "DISPUTED"
    val bKashNagadNumber: String,
    val proofText: String? = null,
    val proofAttachment: String? = null, // Path to uploaded image/video
    val disputeReason: String? = null,
    val escrowStatus: String = "PENDING" // "PENDING", "PARTIAL_ESCROWED", "FULLY_RELEASED", "REFUNDED"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val videoUri: String? = null,
    val isModerated: Boolean = false // If flagged as harmful by Gemini content moderation
)

@Entity(tableName = "yourself_posts")
data class YourselfPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val text: String,
    val mediaUri: String? = null, // Custom image URL or mockup video path
    val mediaType: String, // "IMAGE", "VIDEO", "TEXT"
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val likedByUsersJson: String = "[]", // JSON Array of usernames who liked this
    val commentsJson: String = "[]" // JSON Array of structured Comments
)

@Entity(tableName = "follows")
data class Follow(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val followerUsername: String,
    val followingUsername: String
)

@Entity(tableName = "user_social_ratings")
data class UserSocialRating(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetUsername: String,
    val raterUsername: String,
    val ratingValue: Double, // 1 to 5 stars
    val feedback: String = ""
)
