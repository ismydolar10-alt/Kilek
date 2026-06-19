package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class Repository(private val db: AppDatabase) {
    val userDao = db.userDao()
    val jobDao = db.jobDao()
    val messageDao = db.messageDao()
    val yourselfPostDao = db.yourselfPostDao()
    val followDao = db.followDao()
    val ratingDao = db.ratingDao()

    // Users
    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)

    // Jobs
    fun getAllJobs(): Flow<List<Job>> = jobDao.getAllJobs()
    fun getJobsByLocation(loc: String): Flow<List<Job>> = jobDao.getJobsByLocation(loc)
    fun getJobsByRequestor(requestorId: String): Flow<List<Job>> = jobDao.getJobsByRequestor(requestorId)
    fun getJobsByHunter(hunterId: String): Flow<List<Job>> = jobDao.getJobsByHunter(hunterId)
    suspend fun getJobById(jobId: Int): Job? = jobDao.getJobById(jobId)
    suspend fun insertJob(job: Job): Long = jobDao.insertJob(job)
    suspend fun updateJob(job: Job) = jobDao.updateJob(job)
    suspend fun deleteJob(job: Job) = jobDao.deleteJob(job)

    // Messages
    fun getMessagesForJob(jobId: Int): Flow<List<Message>> = messageDao.getMessagesForJob(jobId)
    suspend fun insertMessage(message: Message): Long = messageDao.insertMessage(message)
    suspend fun flagMessageModerated(messageId: Int) = messageDao.flagMessageModerated(messageId)

    // Yourself Posts
    fun getAllPosts(): Flow<List<YourselfPost>> = yourselfPostDao.getAllPosts()
    fun getPostsByUsername(username: String): Flow<List<YourselfPost>> = yourselfPostDao.getPostsByUsername(username)
    suspend fun getPostById(postId: Int): YourselfPost? = yourselfPostDao.getPostById(postId)
    suspend fun insertPost(post: YourselfPost): Long = yourselfPostDao.insertPost(post)
    suspend fun updatePost(post: YourselfPost) = yourselfPostDao.updatePost(post)
    suspend fun deletePost(post: YourselfPost) = yourselfPostDao.deletePost(post)

    // Follows
    suspend fun getFollowRelation(follower: String, following: String): Follow? = 
        followDao.getFollowRelation(follower, following)
    suspend fun followUser(follower: String, following: String) {
        val existing = getFollowRelation(follower, following)
        if (existing == null) {
            followDao.insertFollow(Follow(followerUsername = follower, followingUsername = following))
            // Update user follower/following counts
            val userFollower = getUserByUsername(following)
            if (userFollower != null) {
                updateUser(userFollower.copy(followersCount = userFollower.followersCount + 1))
            }
            val userFollowing = getUserByUsername(follower)
            if (userFollowing != null) {
                updateUser(userFollowing.copy(followingCount = userFollowing.followingCount + 1))
            }
        }
    }
    suspend fun unfollowUser(follower: String, following: String) {
        val existing = getFollowRelation(follower, following)
        if (existing != null) {
            followDao.deleteFollow(follower, following)
            // Update user follower/following counts
            val userFollower = getUserByUsername(following)
            if (userFollower != null) {
                updateUser(userFollower.copy(followersCount = maxOf(0, userFollower.followersCount - 1)))
            }
            val userFollowing = getUserByUsername(follower)
            if (userFollowing != null) {
                updateUser(userFollowing.copy(followingCount = maxOf(0, userFollowing.followingCount - 1)))
            }
        }
    }
    fun getFollowersCountFlow(username: String): Flow<Int> = followDao.getFollowersCountFlow(username)
    fun getFollowingCountFlow(username: String): Flow<Int> = followDao.getFollowingCountFlow(username)

    // Ratings
    fun getRatingsForUser(username: String): Flow<List<UserSocialRating>> = ratingDao.getRatingsForUser(username)
    suspend fun insertRating(rating: UserSocialRating) {
        ratingDao.insertRating(rating)
        // Recalculate average social rating
        val ratings = getRatingsForUser(rating.targetUsername).first()
        if (ratings.isNotEmpty()) {
            val avg = ratings.map { it.ratingValue }.average()
            val user = getUserByUsername(rating.targetUsername)
            if (user != null) {
                updateUser(user.copy(ratingSocial = avg, ratedCountSocial = ratings.size))
            }
        }
    }
}
