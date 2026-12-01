package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.ChatMessage
import com.example.data.Confession
import com.example.data.ConfessionComment
import com.example.data.Conversation
import com.example.data.DailyQuest
import com.example.data.GizliRepository
import com.example.data.LiveRoom
import com.example.data.ModerationReport
import com.example.data.StoryItem
import com.example.data.UserPrivateState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class GizliViewModel(
    private val repository: GizliRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    private val currentUserDisplayName: String?,
    private val currentUserPhotoUrl: String?
) : ViewModel() {

    val isAdminUser: Boolean = currentUserEmail.equals("zozgun0011@gmail.com", ignoreCase = true)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _selectedConfessionForComments = MutableStateFlow<String?>(null)
    val selectedConfessionForComments: StateFlow<String?> = _selectedConfessionForComments.asStateFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized(
                uid = currentUserId,
                displayName = currentUserDisplayName,
                photoUrl = currentUserPhotoUrl
            ).onFailure { err ->
                showToast("Profil hazırlanırken hata: ${err.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Veriler yüklenemedi"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val myProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("profile")

    val myPrivateState: StateFlow<UserPrivateState> =
        repository.observeUserPrivateState(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing private state", firestoreError ?: error)
                emit(UserPrivateState(userId = currentUserId))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UserPrivateState(userId = currentUserId)
            )

    val confessionsState: StateFlow<UiState<List<Confession>>> =
        repository.observePublicConfessions().toUiState("confessions")

    val storiesState: StateFlow<UiState<List<StoryItem>>> =
        repository.observePublicStories().toUiState("stories")

    val publicUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observePublicUsers().toUiState("public_users")

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeConversations(currentUserId).toUiState("conversations")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiState("notifications")

    val liveRoomsState: StateFlow<UiState<List<LiveRoom>>> =
        repository.observeLiveRooms().toUiState("live_rooms")

    val reportsState: StateFlow<UiState<List<ModerationReport>>> =
        repository.observeReports(currentUserId, isAdminUser).toUiState("reports")

    val activeCommentsState: StateFlow<UiState<List<ConfessionComment>>> =
        _selectedConfessionForComments
            .flatMapLatest { confessionId ->
                if (confessionId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeComments(confessionId)
            }
            .toUiState("comments")

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeConversationId
            .flatMapLatest { convId ->
                if (convId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeMessages(convId, currentUserId)
            }
            .toUiState("messages")

    fun currentProfileOrFallback(): UserProfile {
        val state = myProfileState.value
        return if (state is UiState.Success && state.data != null) state.data
        else UserProfile(
            id = currentUserId,
            userId = currentUserId,
            username = "gizli_${currentUserId.take(4).lowercase()}",
            displayName = currentUserDisplayName ?: "Gizli Üye"
        )
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun openComments(confessionId: String?) {
        _selectedConfessionForComments.value = confessionId
    }

    fun openConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
    }

    // --- USER ACTIONS ---

    fun publishConfession(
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
        mediaTag: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createConfession(
                profile = currentProfileOrFallback(),
                title = title,
                content = content,
                previewTeaser = previewTeaser,
                category = category,
                mood = mood,
                moodEmoji = moodEmoji,
                ageRange = ageRange,
                hashtags = hashtags,
                anonymousPost = anonymousPost,
                hideLocation = hideLocation,
                commentsEnabled = commentsEnabled,
                messagesEnabled = messagesEnabled,
                paidContent = paidContent,
                priceTry = priceTry,
                mediaTag = mediaTag
            ).onSuccess {
                showToast("İtirafın paylaşıldı! +35 XP kazandın 💜")
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Paylaşım başarısız oldu.")
            }
        }
    }

    fun publishStory(
        caption: String,
        storyType: String,
        anonymousStory: Boolean,
        bgStyle: String,
        musicLabel: String,
        pollOptionA: String,
        pollOptionB: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createStory(
                profile = currentProfileOrFallback(),
                caption = caption,
                storyType = storyType,
                anonymousStory = anonymousStory,
                bgStyle = bgStyle,
                musicLabel = musicLabel,
                pollOptionA = pollOptionA,
                pollOptionB = pollOptionB
            ).onSuccess {
                showToast("24 saatlik hikâyen yayında! +25 XP ✨")
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Hikâye paylaşılamadı.")
            }
        }
    }

    fun likeConfession(confessionId: String) {
        viewModelScope.launch {
            repository.likeConfession(confessionId)
        }
    }

    fun shareConfession(confessionId: String) {
        viewModelScope.launch {
            repository.shareConfession(confessionId)
                .onSuccess { showToast("Paylaşım bağlantısı kopyalandı 🔗") }
        }
    }

    fun toggleSaveConfession(confessionId: String) {
        val currentlySaved = confessionId in myPrivateState.value.savedConfessionIds
        viewModelScope.launch {
            repository.toggleSaveConfession(currentUserId, confessionId, currentlySaved)
                .onSuccess {
                    showToast(if (currentlySaved) "Kaydedilenlerden çıkarıldı" else "İtiraf kaydedildi 🔖")
                }
        }
    }

    fun tipConfession(confession: Confession, gems: Long) {
        viewModelScope.launch {
            repository.tipConfession(currentProfileOrFallback(), confession, gems)
                .onSuccess { showToast("💜 $gems Gems destek gönderildi! +25 XP") }
                .onFailure { showToast(it.localizedMessage ?: "Destek gönderilemedi.") }
        }
    }

    fun unlockPaidConfession(confession: Confession) {
        viewModelScope.launch {
            repository.unlockPaidConfession(currentProfileOrFallback(), confession)
                .onSuccess { showToast("🔓 Premium içeriğin kilidi açıldı!") }
                .onFailure { showToast(it.localizedMessage ?: "Kilit açılamadı.") }
        }
    }

    fun submitComment(confessionId: String, text: String, anonymousComment: Boolean, moodEmoji: String) {
        viewModelScope.launch {
            repository.addComment(currentProfileOrFallback(), confessionId, text, anonymousComment, moodEmoji)
                .onSuccess { showToast("Yorumun eklendi 💬") }
                .onFailure { showToast(it.localizedMessage ?: "Yorum gönderilemedi.") }
        }
    }

    fun likeComment(confessionId: String, commentId: String) {
        viewModelScope.launch {
            repository.likeComment(confessionId, commentId)
        }
    }

    fun interactStory(storyId: String, voteA: Boolean = false, voteB: Boolean = false, like: Boolean = false) {
        viewModelScope.launch {
            repository.interactStory(storyId, voteA, voteB, like)
        }
    }

    fun startConversation(
        targetUid: String,
        peerName: String,
        peerAvatarEmoji: String,
        channelTab: String,
        anonymousThread: Boolean,
        initialMessage: String,
        onOpened: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createOrOpenConversation(
                targetUid = targetUid,
                peerName = peerName,
                peerAvatarEmoji = peerAvatarEmoji,
                channelTab = channelTab,
                anonymousThread = anonymousThread,
                initialMessage = initialMessage
            ).onSuccess { convId ->
                _activeConversationId.value = convId
                onOpened(convId)
            }.onFailure {
                showToast(it.localizedMessage ?: "Sohbet başlatılamadı.")
            }
        }
    }

    fun sendChatMessage(
        conversation: Conversation,
        text: String,
        messageType: String = "text",
        replyPreview: String = "",
        ephemeralSeconds: Long = 0L
    ) {
        viewModelScope.launch {
            repository.sendMessage(conversation, text, messageType, replyPreview, ephemeralSeconds)
                .onFailure { showToast(it.localizedMessage ?: "Mesaj gönderilemedi.") }
        }
    }

    fun reactToMessage(conversationId: String, messageId: String, emoji: String) {
        viewModelScope.launch {
            repository.updateMessage(conversationId, messageId, reactionEmoji = emoji)
        }
    }

    fun togglePinMessage(conversationId: String, messageId: String, pinned: Boolean) {
        viewModelScope.launch {
            repository.updateMessage(conversationId, messageId, pinned = pinned)
                .onSuccess { showToast(if (pinned) "Mesaj sabitlendi 📌" else "Sabitleme kaldırıldı") }
        }
    }

    fun markSnapViewed(conversationId: String, messageId: String) {
        viewModelScope.launch {
            repository.updateMessage(conversationId, messageId, viewed = true)
        }
    }

    fun editMessage(conversationId: String, messageId: String, newText: String) {
        viewModelScope.launch {
            repository.updateMessage(conversationId, messageId, editedText = newText)
                .onSuccess { showToast("Mesaj düzenlendi") }
        }
    }

    fun deleteMessage(conversationId: String, messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(conversationId, messageId)
                .onSuccess { showToast("Mesaj silindi") }
        }
    }

    fun toggleDisappearingMode(conversationId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleDisappearingMode(conversationId, enabled)
                .onSuccess { showToast(if (enabled) "Kaybolan mesajlar açıldı ⏳" else "Kaybolan mesajlar kapatıldı") }
        }
    }

    fun saveProfileEdits(
        username: String,
        displayName: String,
        bio: String,
        avatarEmoji: String,
        creatorMode: Boolean,
        subscriptionPriceTry: Long,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                currentUserId, username, displayName, bio, avatarEmoji, creatorMode, subscriptionPriceTry
            ).onSuccess {
                showToast("Profilin güncellendi ✨")
                onSuccess()
            }.onFailure {
                showToast(it.localizedMessage ?: "Profil güncellenemedi.")
            }
        }
    }

    fun selectProfileTheme(themeId: String) {
        viewModelScope.launch {
            repository.updateProfileTheme(currentUserId, themeId)
                .onSuccess { showToast("Profil teması uygulandı 🎨") }
        }
    }

    fun activatePremiumOrAddGems(addGems: Long, enablePremium: Boolean) {
        viewModelScope.launch {
            repository.activatePremiumAndGems(currentProfileOrFallback(), addGems, enablePremium)
                .onSuccess {
                    showToast(if (enablePremium) "👑 Gizli Premium aktif!" else "💎 +$addGems Gems eklendi!")
                }
        }
    }

    fun toggleFollow(targetUid: String) {
        val following = targetUid in myPrivateState.value.followedUserIds
        viewModelScope.launch {
            repository.toggleFollowUser(currentUserId, targetUid, following)
                .onSuccess { showToast(if (following) "Takipten çıkıldı" else "Takip ediliyor 💜") }
        }
    }

    fun subscribeCreator(creator: UserProfile) {
        viewModelScope.launch {
            repository.subscribeToCreator(currentProfileOrFallback(), creator)
                .onSuccess { showToast("👑 @${creator.username} abonesi oldun!") }
                .onFailure { showToast(it.localizedMessage ?: "Abonelik başlatılamadı.") }
        }
    }

    fun claimQuest(quest: DailyQuest) {
        if (quest.id in myPrivateState.value.completedQuests) return
        viewModelScope.launch {
            repository.claimDailyQuest(currentProfileOrFallback(), quest)
                .onSuccess { showToast("🎉 +${quest.rewardXp} XP & +${quest.rewardGems} 💎 kazandın!") }
        }
    }

    fun updatePrivacy(key: String, value: Any) {
        viewModelScope.launch {
            repository.updatePrivacySettings(currentUserId, mapOf(key to value))
                .onSuccess { showToast("Gizlilik ayarı kaydedildi 🔐") }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, notificationId)
        }
    }

    fun createLiveRoom(title: String, topic: String, emoji: String) {
        viewModelScope.launch {
            repository.createLiveRoom(currentProfileOrFallback(), title, topic, emoji)
                .onSuccess { showToast("🎙️ Canlı oda açıldı!") }
                .onFailure { showToast(it.localizedMessage ?: "Oda açılamadı.") }
        }
    }

    fun joinLiveRoom(roomId: String) {
        viewModelScope.launch {
            repository.joinLiveRoom(roomId)
                .onSuccess { showToast("🎧 Canlı odaya katıldın!") }
        }
    }

    fun reportContent(targetId: String, targetType: String, reason: String, details: String) {
        viewModelScope.launch {
            repository.submitReport(targetId, targetType, reason, details)
                .onSuccess { showToast("Şikâyetin moderasyon ekibine iletildi 🛡️") }
                .onFailure { showToast(it.localizedMessage ?: "Şikâyet gönderilemedi.") }
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            repository.adminResolveReport(reportId, status)
                .onSuccess { showToast("Rapor durumu güncellendi ✅") }
        }
    }

    fun adminModerateConfession(confessionId: String, visibility: String) {
        viewModelScope.launch {
            repository.adminModerateConfession(confessionId, visibility)
                .onSuccess { showToast("İçerik moderasyonu uygulandı 🛡️") }
        }
    }

    fun adminToggleVerify(targetUid: String, verified: Boolean) {
        viewModelScope.launch {
            repository.adminToggleVerifyUser(targetUid, verified)
                .onSuccess { showToast(if (verified) "Kullanıcı doğrulandı 🌟" else "Doğrulama kaldırıldı") }
        }
    }

    private companion object {
        const val TAG = "GizliVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
