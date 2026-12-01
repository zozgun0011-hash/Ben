package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GizliRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Firestore erişimi için Google ile giriş yapmalısınız.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, operation, path)
            }
            throw error
        }

    // --- BOOTSTRAP PROFILE & PRIVATE STATE ---

    suspend fun ensureUserProfileInitialized(
        uid: String,
        displayName: String?,
        photoUrl: String?
    ): Result<Unit> {
        val userPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Oturum kullanıcısı uyuşmuyor." }

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeDisplay = (displayName?.trim()?.takeIf { it.isNotBlank() } ?: "Gizli Üye").take(50)
                val baseHandle = safeDisplay.lowercase()
                    .replace(Regex("[^a-z0-9_]"), "")
                    .ifBlank { "gizli" }
                    .take(18)
                val handle = "${baseHandle}_${uid.take(4).lowercase()}"

                val profileMap = mapOf(
                    "userId" to uid,
                    "username" to handle,
                    "displayName" to safeDisplay,
                    "bio" to "Söyleyemediklerimi burada güvenle anlatıyorum. 💜",
                    "avatarEmoji" to "🦋",
                    "photoUrl" to photoUrl?.take(500),
                    "level" to 1L,
                    "xp" to 25L,
                    "rankTitle" to "Yeni Üye",
                    "badges" to listOf("💜 İlk 1000 Üye"),
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "subscribersCount" to 0L,
                    "gemsBalance" to 250L,
                    "totalEarningsTry" to 0L,
                    "postsCount" to 0L,
                    "confessionsCount" to 0L,
                    "storiesCount" to 0L,
                    "premiumActive" to false,
                    "creatorMode" to false,
                    "subscriptionPriceTry" to 99L,
                    "profileTheme" to "purple_dream",
                    "verified" to false,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(profileMap).await()
            }

            val privateRef = userRef.collection("private").document("settings")
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                privateRef.set(
                    mapOf(
                        "userId" to uid,
                        "whoCanMessage" to "everyone",
                        "whoCanAnonMessage" to "everyone",
                        "whoCanSeeProfile" to "everyone",
                        "whoCanSeePosts" to "everyone",
                        "whoCanFollow" to "everyone",
                        "showOnlineStatus" to true,
                        "showReadReceipts" to true,
                        "defaultAnonymous" to true,
                        "storyPrivacy" to "everyone",
                        "twoFactorEnabled" to false,
                        "completedQuests" to emptyList<String>(),
                        "savedConfessionIds" to emptyList<String>(),
                        "unlockedConfessionIds" to emptyList<String>(),
                        "subscribedCreatorIds" to emptyList<String>(),
                        "followedUserIds" to emptyList<String>(),
                        "blockedUserIds" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Welcome notification inside user's own notification inbox
                userRef.collection("notifications").document().set(
                    mapOf(
                        "userId" to uid,
                        "type" to "badge",
                        "title" to "Gizli Dünyasına Hoş Geldin! 💜",
                        "body" to "İlk 1000 Üye rozetin ve 250 💎 Gems hediyen hesabına tanımlandı.",
                        "actorName" to "Gizli",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    // --- REALTIME OBSERVATION STREAMS (100% RULE-ALIGNED QUERIES) ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val activeUid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(activeUid, OperationType.GET, path)
        )
    }

    fun observeUserPrivateState(uid: String): Flow<UserPrivateState> = flow {
        val activeUid = requireUserId()
        val path = "users/$uid/private/settings"
        emitAll(
            db.collection("users").document(uid).collection("private").document("settings")
                .snapshots()
                .map { snap ->
                    snap.toObject(UserPrivateState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserPrivateState(userId = uid)
                }
                .logFirestoreErrors(activeUid, OperationType.GET, path)
        )
    }

    fun observePublicUsers(): Flow<List<UserProfile>> = flow {
        val activeUid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observePublicConfessions(): Flow<List<Confession>> = flow {
        val activeUid = requireUserId()
        val path = "confessions"
        emitAll(
            db.collection("confessions")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Confession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeComments(confessionId: String): Flow<List<ConfessionComment>> = flow {
        val activeUid = requireUserId()
        val path = "confessions/$confessionId/comments"
        emitAll(
            db.collection("confessions").document(confessionId).collection("comments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ConfessionComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observePublicStories(): Flow<List<StoryItem>> = flow {
        val activeUid = requireUserId()
        val path = "stories"
        emitAll(
            db.collection("stories")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeConversations(uid: String): Flow<List<Conversation>> = flow {
        val activeUid = requireUserId()
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeMessages(conversationId: String, uid: String): Flow<List<ChatMessage>> = flow {
        val activeUid = requireUserId()
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        val activeUid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeLiveRooms(): Flow<List<LiveRoom>> = flow {
        val activeUid = requireUserId()
        val path = "live_rooms"
        emitAll(
            db.collection("live_rooms")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.listenersCount }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<ModerationReport>> = flow {
        val activeUid = requireUserId()
        val path = "reports"
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(activeUid, OperationType.LIST, path)
        )
    }

    // --- CONFESSION MUTATIONS ---

    suspend fun createConfession(
        profile: UserProfile,
        title: String,
        content: String,
        previewTeaser: String,
        category: String,
        mood: String,
        moodEmoji: String,
        ageRange: String,
        hashtags: List<String>,
        anonymousPost: Boolean,
        hideLocation: Boolean,
        commentsEnabled: Boolean,
        messagesEnabled: Boolean,
        paidContent: Boolean,
        priceTry: Long,
        mediaTag: String
    ): Result<String> {
        val path = "confessions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanContent = content.trim().take(2000)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) { "Başlık ve itiraf metni boş olamaz." }

            val cleanTeaser = previewTeaser.trim().ifBlank {
                cleanContent.take(90) + if (cleanContent.length > 90) "..." else ""
            }.take(280)
            val cleanTags = hashtags.map { it.trim().take(30) }.filter { it.isNotEmpty() }.take(8)
            val docRef = db.collection("confessions").document()

            val payload = mapOf(
                "userId" to uid,
                "authorName" to if (anonymousPost) "Anonim" else "@${profile.username}",
                "authorAvatarEmoji" to if (anonymousPost) moodEmoji else profile.avatarEmoji.ifBlank { "💜" },
                "authorLevel" to profile.level.coerceIn(1L, 100L),
                "authorRank" to profile.rankTitle.ifBlank { "Yeni Üye" }.take(40),
                "anonymousPost" to anonymousPost,
                "title" to cleanTitle,
                "content" to cleanContent,
                "previewTeaser" to cleanTeaser,
                "category" to category.take(40).ifBlank { "Gizli Sırlar" },
                "mood" to mood.take(40).ifBlank { "Duygusal" },
                "moodEmoji" to moodEmoji.take(12).ifBlank { "💜" },
                "ageRange" to ageRange.take(24),
                "hashtags" to cleanTags,
                "hideLocation" to hideLocation,
                "commentsEnabled" to commentsEnabled,
                "messagesEnabled" to messagesEnabled,
                "paidContent" to paidContent,
                "priceTry" to if (paidContent) priceTry.coerceIn(1L, 5000L) else 0L,
                "mediaTag" to mediaTag.take(120),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "tipsGemsTotal" to 0L,
                "savesCount" to 0L,
                "sharesCount" to 0L,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Award XP and update counts on user's profile
            val newXp = profile.xp + 35L
            val (newLevel, newRank) = GizliCatalogs.computeLevelAndRank(newXp)
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel,
                    "rankTitle" to newRank,
                    "postsCount" to FieldValue.increment(1L),
                    "confessionsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeConfession(confessionId: String): Result<Unit> {
        val path = "confessions/$confessionId"
        return try {
            requireUserId()
            db.collection("confessions").document(confessionId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun shareConfession(confessionId: String): Result<Unit> {
        val path = "confessions/$confessionId"
        return try {
            requireUserId()
            db.collection("confessions").document(confessionId).update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSaveConfession(uid: String, confessionId: String, currentlySaved: Boolean): Result<Unit> {
        val path = "users/$uid/private/settings"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val privateRef = db.collection("users").document(uid).collection("private").document("settings")
            privateRef.update(
                mapOf(
                    "savedConfessionIds" to if (currentlySaved) FieldValue.arrayRemove(confessionId) else FieldValue.arrayUnion(confessionId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val confessionRef = db.collection("confessions").document(confessionId)
            db.runTransaction { tx ->
                val snap = tx.get(confessionRef)
                if (snap.exists()) {
                    val current = snap.getLong("savesCount") ?: 0L
                    val next = (current + if (currentlySaved) -1L else 1L).coerceAtLeast(0L)
                    tx.update(
                        confessionRef,
                        mapOf(
                            "savesCount" to next,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun tipConfession(
        senderProfile: UserProfile,
        confession: Confession,
        gemsAmount: Long
    ): Result<Unit> {
        val path = "confessions/${confession.id}"
        return try {
            val uid = requireUserId()
            require(gemsAmount > 0L) { "Geçersiz destek miktarı." }
            require(senderProfile.gemsBalance >= gemsAmount) { "Yetersiz Gems bakiyesi! Cüzdanından Gems ekleyebilirsin." }

            // Deduct from sender
            val newXp = senderProfile.xp + 25L
            val (newLevel, newRank) = GizliCatalogs.computeLevelAndRank(newXp)
            db.collection("users").document(uid).update(
                mapOf(
                    "gemsBalance" to (senderProfile.gemsBalance - gemsAmount).coerceAtLeast(0L),
                    "xp" to newXp,
                    "level" to newLevel,
                    "rankTitle" to newRank,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Increment confession tips
            db.collection("confessions").document(confession.id).update(
                mapOf(
                    "tipsGemsTotal" to FieldValue.increment(gemsAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Credit creator earnings (1 Gem ~ 1 TL creator credit)
            if (confession.userId.isNotBlank()) {
                db.collection("users").document(confession.userId).update(
                    mapOf(
                        "totalEarningsTry" to FieldValue.increment(gemsAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            addOwnNotification(
                uid = uid,
                type = "support",
                title = "💜 Destek Gönderildi!",
                body = "${confession.authorName} için $gemsAmount 💎 Gems destek gönderdin.",
                actorName = confession.authorName
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockPaidConfession(
        buyerProfile: UserProfile,
        confession: Confession
    ): Result<Unit> {
        val path = "users/${buyerProfile.userId}/private/settings"
        return try {
            val uid = requireUserId()
            val costGems = confession.priceTry.coerceAtLeast(10L)
            require(buyerProfile.gemsBalance >= costGems) { "Kilidi açmak için $costGems 💎 Gems gerekli." }

            db.collection("users").document(uid).update(
                mapOf(
                    "gemsBalance" to (buyerProfile.gemsBalance - costGems).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).collection("private").document("settings").update(
                mapOf(
                    "unlockedConfessionIds" to FieldValue.arrayUnion(confession.id),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (confession.userId.isNotBlank() && confession.userId != uid) {
                db.collection("users").document(confession.userId).update(
                    mapOf(
                        "totalEarningsTry" to FieldValue.increment(confession.priceTry),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        profile: UserProfile,
        confessionId: String,
        text: String,
        anonymousComment: Boolean,
        moodEmoji: String
    ): Result<Unit> {
        val path = "confessions/$confessionId/comments"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(600)
            require(clean.isNotEmpty()) { "Yorum boş olamaz." }
            val commentRef = db.collection("confessions").document(confessionId).collection("comments").document()
            commentRef.set(
                mapOf(
                    "userId" to uid,
                    "confessionId" to confessionId,
                    "authorName" to if (anonymousComment) "Anonim" else "@${profile.username}",
                    "authorAvatarEmoji" to if (anonymousComment) moodEmoji else profile.avatarEmoji,
                    "anonymousComment" to anonymousComment,
                    "text" to clean,
                    "moodEmoji" to moodEmoji.take(12),
                    "likesCount" to 0L,
                    "awardedGems" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("confessions").document(confessionId).update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeComment(confessionId: String, commentId: String): Result<Unit> {
        val path = "confessions/$confessionId/comments/$commentId"
        return try {
            requireUserId()
            db.collection("confessions").document(confessionId)
                .collection("comments").document(commentId)
                .update(
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- STORIES ---

    suspend fun createStory(
        profile: UserProfile,
        caption: String,
        storyType: String,
        anonymousStory: Boolean,
        bgStyle: String,
        musicLabel: String,
        pollOptionA: String,
        pollOptionB: String
    ): Result<Unit> {
        val path = "stories"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(400)
            require(cleanCaption.isNotEmpty()) { "Hikâye metni boş olamaz." }
            val safeType = if (storyType in listOf("text", "confession", "poll", "question")) storyType else "text"
            val safeBg = if (bgStyle in listOf("midnight", "lilac", "rose", "sunset", "royal")) bgStyle else "midnight"

            db.collection("stories").document().set(
                mapOf(
                    "userId" to uid,
                    "authorName" to if (anonymousStory) "Anonim" else "@${profile.username}",
                    "authorAvatarEmoji" to if (anonymousStory) "🌙" else profile.avatarEmoji,
                    "anonymousStory" to anonymousStory,
                    "caption" to cleanCaption,
                    "storyType" to safeType,
                    "pollOptionA" to pollOptionA.trim().take(80),
                    "pollOptionB" to pollOptionB.trim().take(80),
                    "pollVotesA" to 0L,
                    "pollVotesB" to 0L,
                    "bgStyle" to safeBg,
                    "musicLabel" to musicLabel.trim().take(80),
                    "viewsCount" to 1L,
                    "likesCount" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val newXp = profile.xp + 25L
            val (newLevel, newRank) = GizliCatalogs.computeLevelAndRank(newXp)
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel,
                    "rankTitle" to newRank,
                    "storiesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun interactStory(storyId: String, voteA: Boolean = false, voteB: Boolean = false, like: Boolean = false): Result<Unit> {
        val path = "stories/$storyId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "viewsCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (voteA) updates["pollVotesA"] = FieldValue.increment(1L)
            if (voteB) updates["pollVotesB"] = FieldValue.increment(1L)
            if (like) updates["likesCount"] = FieldValue.increment(1L)
            db.collection("stories").document(storyId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CONVERSATIONS & REALTIME MESSAGING ---

    suspend fun createOrOpenConversation(
        targetUid: String,
        peerName: String,
        peerAvatarEmoji: String,
        channelTab: String,
        anonymousThread: Boolean,
        initialMessage: String
    ): Result<String> {
        val path = "conversations"
        return try {
            val uid = requireUserId()
            val cleanMsg = initialMessage.trim().take(300)
            val participants = if (targetUid.isBlank() || targetUid == uid) listOf(uid) else listOf(uid, targetUid)
            val safeTab = if (channelTab in listOf("messages", "anonymous", "requests", "vip", "archive")) channelTab else "messages"

            val convRef = db.collection("conversations").document()
            convRef.set(
                mapOf(
                    "participantUids" to participants,
                    "senderUid" to uid,
                    "recipientUid" to (targetUid.ifBlank { uid }),
                    "peerName" to peerName.trim().take(60).ifBlank { "Gizli Mesaj" },
                    "peerAvatarEmoji" to peerAvatarEmoji.take(12).ifBlank { "🤫" },
                    "channelTab" to safeTab,
                    "anonymousThread" to anonymousThread,
                    "lastMessage" to cleanMsg.ifBlank { "Sohbet başlatıldı" },
                    "unreadCount" to 0L,
                    "pinned" to false,
                    "disappearingMode" to false,
                    "onlineStatus" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (cleanMsg.isNotEmpty()) {
                convRef.collection("messages").document().set(
                    mapOf(
                        "senderUid" to uid,
                        "participantUids" to participants,
                        "text" to cleanMsg,
                        "messageType" to if (anonymousThread) "anon" else "text",
                        "reactionEmoji" to "",
                        "replyPreview" to "",
                        "pinned" to false,
                        "edited" to false,
                        "ephemeralSeconds" to 0L,
                        "viewed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        conversation: Conversation,
        text: String,
        messageType: String = "text",
        replyPreview: String = "",
        ephemeralSeconds: Long = 0L
    ): Result<Unit> {
        val path = "conversations/${conversation.id}/messages"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(1000)
            require(clean.isNotEmpty()) { "Mesaj boş olamaz." }
            val safeType = if (messageType in listOf("text", "anon", "gif", "snap_once", "snap_3s", "voice", "sticker")) messageType else "text"

            val convRef = db.collection("conversations").document(conversation.id)
            convRef.collection("messages").document().set(
                mapOf(
                    "senderUid" to uid,
                    "participantUids" to conversation.participantUids,
                    "text" to clean,
                    "messageType" to safeType,
                    "reactionEmoji" to "",
                    "replyPreview" to replyPreview.trim().take(140),
                    "pinned" to false,
                    "edited" to false,
                    "ephemeralSeconds" to ephemeralSeconds.coerceIn(0L, 60L),
                    "viewed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            convRef.update(
                mapOf(
                    "lastMessage" to clean.take(280),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMessage(
        conversationId: String,
        messageId: String,
        reactionEmoji: String? = null,
        pinned: Boolean? = null,
        viewed: Boolean? = null,
        editedText: String? = null
    ): Result<Unit> {
        val path = "conversations/$conversationId/messages/$messageId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (reactionEmoji != null) updates["reactionEmoji"] = reactionEmoji.take(12)
            if (pinned != null) updates["pinned"] = pinned
            if (viewed != null) updates["viewed"] = viewed
            if (editedText != null && editedText.trim().isNotEmpty()) {
                updates["text"] = editedText.trim().take(1000)
                updates["edited"] = true
            }
            db.collection("conversations").document(conversationId)
                .collection("messages").document(messageId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(conversationId: String, messageId: String): Result<Unit> {
        val path = "conversations/$conversationId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("conversations").document(conversationId)
                .collection("messages").document(messageId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleDisappearingMode(conversationId: String, enabled: Boolean): Result<Unit> {
        val path = "conversations/$conversationId"
        return try {
            requireUserId()
            db.collection("conversations").document(conversationId).update(
                mapOf(
                    "disappearingMode" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PROFILE, FOLLOW, SUBSCRIBE, QUESTS, PREMIUM, PRIVACY ---

    suspend fun updateProfile(
        uid: String,
        username: String,
        displayName: String,
        bio: String,
        avatarEmoji: String,
        creatorMode: Boolean,
        subscriptionPriceTry: Long
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val cleanUser = username.trim().replace("@", "").take(32)
            val cleanName = displayName.trim().take(50)
            require(cleanUser.length >= 2 && cleanName.isNotEmpty()) { "Kullanıcı adı en az 2 karakter olmalıdır." }

            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanUser,
                    "displayName" to cleanName,
                    "bio" to bio.trim().take(240),
                    "avatarEmoji" to avatarEmoji.take(12).ifBlank { "💜" },
                    "creatorMode" to creatorMode,
                    "subscriptionPriceTry" to subscriptionPriceTry.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileTheme(uid: String, themeId: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val validThemes = setOf(
                "purple_dream", "pink_glow", "dark_secret", "midnight",
                "diamond", "neon", "royal", "lavender", "cyber"
            )
            val safeTheme = if (themeId in validThemes) themeId else "purple_dream"
            db.collection("users").document(uid).update(
                mapOf(
                    "profileTheme" to safeTheme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun activatePremiumAndGems(profile: UserProfile, addGems: Long, enablePremium: Boolean): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            val updatedBadges = profile.badges.toMutableSet()
            if (enablePremium) {
                updatedBadges.add("💎 Premium")
                updatedBadges.add("👑 VIP")
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "gemsBalance" to (profile.gemsBalance + addGems).coerceAtMost(10000000L),
                    "premiumActive" to (profile.premiumActive || enablePremium),
                    "badges" to updatedBadges.take(16),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addOwnNotification(
                uid = uid,
                type = if (enablePremium) "badge" else "earning",
                title = if (enablePremium) "👑 Gizli Premium Aktif!" else "💎 +$addGems Gems Yüklendi",
                body = if (enablePremium) "Tüm VIP temalar, gelişmiş gizlilik ve öncelikli keşfet açıldı." else "Cüzdanına $addGems Gems eklendi.",
                actorName = "Gizli VIP"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollowUser(myUid: String, targetUserId: String, currentlyFollowing: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val uid = requireUserId()
            check(uid == myUid)
            db.collection("users").document(myUid).collection("private").document("settings").update(
                mapOf(
                    "followedUserIds" to if (currentlyFollowing) FieldValue.arrayRemove(targetUserId) else FieldValue.arrayUnion(targetUserId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val delta = if (currentlyFollowing) -1L else 1L
            val myUserRef = db.collection("users").document(myUid)
            db.runTransaction { tx ->
                val mySnap = tx.get(myUserRef)
                if (mySnap.exists()) {
                    val nextFollowing = ((mySnap.getLong("followingCount") ?: 0L) + delta).coerceAtLeast(0L)
                    tx.update(
                        myUserRef,
                        mapOf(
                            "followingCount" to nextFollowing,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            if (targetUserId != myUid) {
                val targetRef = db.collection("users").document(targetUserId)
                db.runTransaction { tx ->
                    val targetSnap = tx.get(targetRef)
                    if (targetSnap.exists()) {
                        val nextFollowers = ((targetSnap.getLong("followersCount") ?: 0L) + delta).coerceAtLeast(0L)
                        tx.update(
                            targetRef,
                            mapOf(
                                "followersCount" to nextFollowers,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }.await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun subscribeToCreator(buyer: UserProfile, creator: UserProfile): Result<Unit> {
        val path = "users/${creator.userId}"
        return try {
            val uid = requireUserId()
            check(uid == buyer.userId)
            val cost = creator.subscriptionPriceTry.coerceAtLeast(49L)
            require(buyer.gemsBalance >= cost) { "Abonelik için $cost 💎 Gems bakiyesi gerekiyor." }

            db.collection("users").document(uid).update(
                mapOf(
                    "gemsBalance" to (buyer.gemsBalance - cost).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).collection("private").document("settings").update(
                mapOf(
                    "subscribedCreatorIds" to FieldValue.arrayUnion(creator.userId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (creator.userId != uid) {
                db.collection("users").document(creator.userId).update(
                    mapOf(
                        "subscribersCount" to FieldValue.increment(1L),
                        "totalEarningsTry" to FieldValue.increment(cost),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            addOwnNotification(
                uid = uid,
                type = "subscriber",
                title = "👑 Abonelik Başlatıldı",
                body = "@${creator.username} özel içeriklerine ve abone sohbetine erişimin açıldı.",
                actorName = "@${creator.username}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyQuest(profile: UserProfile, quest: DailyQuest): Result<Unit> {
        val path = "users/${profile.userId}/private/settings"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            val newXp = (profile.xp + quest.rewardXp).coerceAtMost(10000000L)
            val (newLevel, newRank) = GizliCatalogs.computeLevelAndRank(newXp)
            db.collection("users").document(uid).collection("private").document("settings").update(
                mapOf(
                    "completedQuests" to FieldValue.arrayUnion(quest.id),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel,
                    "rankTitle" to newRank,
                    "gemsBalance" to (profile.gemsBalance + quest.rewardGems).coerceAtMost(10000000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(uid: String, updates: Map<String, Any>): Result<Unit> {
        val path = "users/$uid/private/settings"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).collection("private").document("settings")
                .update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(uid: String, notificationId: String): Result<Unit> {
        val path = "users/$uid/notifications/$notificationId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                .update(mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun addOwnNotification(
        uid: String,
        type: String,
        title: String,
        body: String,
        actorName: String
    ) {
        try {
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "userId" to uid,
                    "type" to type,
                    "title" to title.take(120),
                    "body" to body.take(300),
                    "actorName" to actorName.take(50),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/notifications")
        }
    }

    // --- LIVE ROOMS ---

    suspend fun createLiveRoom(profile: UserProfile, title: String, topic: String, emoji: String): Result<Unit> {
        val path = "live_rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Oda başlığı boş olamaz." }
            db.collection("live_rooms").document().set(
                mapOf(
                    "hostUserId" to uid,
                    "hostName" to "@${profile.username}",
                    "title" to cleanTitle,
                    "topic" to topic.trim().take(50).ifBlank { "Canlı Sohbet" },
                    "emoji" to emoji.take(12).ifBlank { "🎙️" },
                    "listenersCount" to 1L,
                    "status" to "live",
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinLiveRoom(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "listenersCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SAFETY REPORTS & ADMIN MODERATION ---

    suspend fun submitReport(
        targetId: String,
        targetType: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            val safeType = if (targetType in listOf("confession", "comment", "user", "message")) targetType else "confession"
            val safeReason = if (reason in listOf("spam", "harassment", "fraud", "inappropriate", "underage")) reason else "inappropriate"
            db.collection("reports").document().set(
                mapOf(
                    "userId" to uid,
                    "targetId" to targetId.take(128).ifBlank { "unknown" },
                    "targetType" to safeType,
                    "reason" to safeReason,
                    "details" to details.trim().take(500),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            val safeStatus = if (status in listOf("resolved", "dismissed")) status else "resolved"
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminModerateConfession(confessionId: String, visibility: String): Result<Unit> {
        val path = "confessions/$confessionId"
        return try {
            requireUserId()
            val safeVis = if (visibility in listOf("public", "hidden", "flagged")) visibility else "hidden"
            db.collection("confessions").document(confessionId).update(
                mapOf(
                    "visibility" to safeVis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleVerifyUser(targetUid: String, verified: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
