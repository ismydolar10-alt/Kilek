package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)
}

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY id DESC")
    fun getAllJobs(): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE location LIKE '%' || :loc || '%' ORDER BY id DESC")
    fun getJobsByLocation(loc: String): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE requestorId = :requestorId ORDER BY id DESC")
    fun getJobsByRequestor(requestorId: String): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE hunterId = :hunterId ORDER BY id DESC")
    fun getJobsByHunter(hunterId: String): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE id = :jobId LIMIT 1")
    suspend fun getJobById(jobId: Int): Job?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: Job): Long

    @Update
    suspend fun updateJob(job: Job)

    @Delete
    suspend fun deleteJob(job: Job)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE jobId = :jobId ORDER BY timestamp ASC")
    fun getMessagesForJob(jobId: Int): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("UPDATE messages SET isModerated = 1 WHERE id = :messageId")
    suspend fun flagMessageModerated(messageId: Int)
}

@Dao
interface YourselfPostDao {
    @Query("SELECT * FROM yourself_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<YourselfPost>>

    @Query("SELECT * FROM yourself_posts WHERE username = :username ORDER BY timestamp DESC")
    fun getPostsByUsername(username: String): Flow<List<YourselfPost>>

    @Query("SELECT * FROM yourself_posts WHERE id = :postId LIMIT 1")
    suspend fun getPostById(postId: Int): YourselfPost?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: YourselfPost): Long

    @Update
    suspend fun updatePost(post: YourselfPost)

    @Delete
    suspend fun deletePost(post: YourselfPost)
}

@Dao
interface FollowDao {
    @Query("SELECT * FROM follows WHERE followerUsername = :follower AND followingUsername = :following LIMIT 1")
    suspend fun getFollowRelation(follower: String, following: String): Follow?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(follow: Follow): Long

    @Query("DELETE FROM follows WHERE followerUsername = :follower AND followingUsername = :following")
    suspend fun deleteFollow(follower: String, following: String)

    @Query("SELECT COUNT(*) FROM follows WHERE followingUsername = :username")
    fun getFollowersCountFlow(username: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM follows WHERE followerUsername = :username")
    fun getFollowingCountFlow(username: String): Flow<Int>
}

@Dao
interface RatingDao {
    @Query("SELECT * FROM user_social_ratings WHERE targetUsername = :username")
    fun getRatingsForUser(username: String): Flow<List<UserSocialRating>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRating(rating: UserSocialRating): Long
}
