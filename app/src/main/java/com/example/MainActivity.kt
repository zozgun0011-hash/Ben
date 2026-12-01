package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.Confession
import com.example.data.GizliRepository
import com.example.data.StoryItem
import com.example.data.UserProfile
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ReportBottomSheet
import com.example.ui.components.TipSupportSheet
import com.example.ui.screens.AuthOnboardingScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSubPage
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FrostWhiteCard
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.GizliTheme
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftPlumMuted
import com.example.viewmodel.GizliViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GizliTheme {
                AppContent()
            }
        }
    }
}

private enum class BottomTab { HOME, DISCOVER, CREATE, MESSAGES, PROFILE }

@Composable
fun AppContent() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthOnboardingScreen(
            onAuthSuccess = { /* authStateFlow automatically transitions into authenticated session */ }
        )
    } else {
        val uid = user.uid
        key(uid) {
            GizliMainShell(
                currentUserId = uid,
                currentUserEmail = user.email,
                currentUserDisplayName = user.displayName,
                currentUserPhotoUrl = user.photoUrl?.toString()
            )
        }
    }
}

@Composable
private fun GizliMainShell(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserDisplayName: String?,
    currentUserPhotoUrl: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GizliViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GizliViewModel(
                    repository = GizliRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserDisplayName = currentUserDisplayName,
                    currentUserPhotoUrl = currentUserPhotoUrl
                )
            }
        }
    )

    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val privateState by viewModel.myPrivateState.collectAsStateWithLifecycle()
    val confessionsState by viewModel.confessionsState.collectAsStateWithLifecycle()
    val storiesState by viewModel.storiesState.collectAsStateWithLifecycle()
    val publicUsersState by viewModel.publicUsersState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val liveRoomsState by viewModel.liveRoomsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val activeCommentsState by viewModel.activeCommentsState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val myProfile = (myProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val confessions = (confessionsState as? UiState.Success)?.data ?: emptyList()
    val stories = (storiesState as? UiState.Success)?.data ?: emptyList()
    val publicUsers = (publicUsersState as? UiState.Success)?.data ?: emptyList()
    val conversations = (conversationsState as? UiState.Success)?.data ?: emptyList()
    val activeMessages = (activeMessagesState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val liveRooms = (liveRoomsState as? UiState.Success)?.data ?: emptyList()
    val reports = (reportsState as? UiState.Success)?.data ?: emptyList()
    val activeComments = (activeCommentsState as? UiState.Success)?.data ?: emptyList()

    var currentTab by remember { mutableStateOf(BottomTab.HOME) }
    var createStoryMode by remember { mutableStateOf(false) }
    var profileSubPage by remember { mutableStateOf(ProfileSubPage.NONE) }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var commentsTarget by remember { mutableStateOf<Confession?>(null) }
    var tipTarget by remember { mutableStateOf<Confession?>(null) }
    var reportTarget by remember { mutableStateOf<Confession?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (currentTab != BottomTab.HOME && activeStory == null && activeConversationId == null && profileSubPage == ProfileSubPage.NONE) {
        BackHandler { currentTab = BottomTab.HOME }
    }

    val openMessageForConfession: (Confession) -> Unit = { post ->
        val peerName = if (post.anonymousPost) "Anonim İtirafçı" else post.authorName
        viewModel.startConversation(
            targetUid = post.userId,
            peerName = peerName,
            peerAvatarEmoji = post.authorAvatarEmoji,
            channelTab = if (post.anonymousPost) "anonymous" else "messages",
            anonymousThread = post.anonymousPost,
            initialMessage = "İtirafın hakkında yazıyorum: \"${post.title.take(40)}\"",
            onOpened = {
                currentTab = BottomTab.MESSAGES
            }
        )
    }

    // Fullscreen Story Viewer Overlay
    val storyToView = activeStory
    if (storyToView != null) {
        val liveStory = stories.firstOrNull { it.id == storyToView.id } ?: storyToView
        StoryViewerScreen(
            story = liveStory,
            onClose = { activeStory = null },
            onVoteA = { viewModel.interactStory(liveStory.id, voteA = true) },
            onVoteB = { viewModel.interactStory(liveStory.id, voteB = true) },
            onLike = { viewModel.interactStory(liveStory.id, like = true) }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GizliBrushes.screenBackground)
            .statusBarsPadding()
    ) {
        // Active Screen Content
        when (currentTab) {
            BottomTab.HOME -> HomeScreen(
                myProfile = myProfile,
                privateState = privateState,
                confessionsState = confessionsState,
                storiesState = storiesState,
                unreadNotificationsCount = notifications.count { !it.read },
                onOpenCreateConfession = {
                    createStoryMode = false
                    currentTab = BottomTab.CREATE
                },
                onOpenCreateStory = {
                    createStoryMode = true
                    currentTab = BottomTab.CREATE
                },
                onOpenStoryViewer = { story ->
                    activeStory = story
                    viewModel.interactStory(story.id)
                },
                onOpenDiscover = { currentTab = BottomTab.DISCOVER },
                onOpenMessages = { currentTab = BottomTab.MESSAGES },
                onOpenNotifications = {
                    profileSubPage = ProfileSubPage.NOTIFICATIONS
                    currentTab = BottomTab.PROFILE
                },
                onOpenPremium = {
                    profileSubPage = ProfileSubPage.PREMIUM_WALLET
                    currentTab = BottomTab.PROFILE
                },
                onOpenQuests = {
                    profileSubPage = ProfileSubPage.QUESTS_LEVELS
                    currentTab = BottomTab.PROFILE
                },
                onLikeConfession = viewModel::likeConfession,
                onOpenComments = { post ->
                    commentsTarget = post
                    viewModel.openComments(post.id)
                },
                onShareConfession = viewModel::shareConfession,
                onSaveConfession = viewModel::toggleSaveConfession,
                onTipConfession = { tipTarget = it },
                onMessageAuthor = openMessageForConfession,
                onUnlockConfession = viewModel::unlockPaidConfession,
                onReportConfession = { reportTarget = it }
            )

            BottomTab.DISCOVER -> DiscoverScreen(
                myProfile = myProfile,
                privateState = privateState,
                confessions = confessions,
                publicUsers = publicUsers,
                liveRooms = liveRooms,
                onToggleFollow = viewModel::toggleFollow,
                onSubscribeCreator = viewModel::subscribeCreator,
                onStartAnonMessageToUser = { user: UserProfile ->
                    viewModel.startConversation(
                        targetUid = user.userId,
                        peerName = "Anonim · @${user.username}",
                        peerAvatarEmoji = "🤫",
                        channelTab = "anonymous",
                        anonymousThread = true,
                        initialMessage = "Merhaba! Sana anonim bir mesaj gönderiyorum 💜",
                        onOpened = { currentTab = BottomTab.MESSAGES }
                    )
                },
                onCreateLiveRoom = viewModel::createLiveRoom,
                onJoinLiveRoom = viewModel::joinLiveRoom,
                onLikeConfession = viewModel::likeConfession,
                onOpenComments = { post ->
                    commentsTarget = post
                    viewModel.openComments(post.id)
                },
                onShareConfession = viewModel::shareConfession,
                onSaveConfession = viewModel::toggleSaveConfession,
                onTipConfession = { tipTarget = it },
                onMessageAuthor = openMessageForConfession,
                onUnlockConfession = viewModel::unlockPaidConfession,
                onReportConfession = { reportTarget = it }
            )

            BottomTab.CREATE -> CreateScreen(
                myProfile = myProfile,
                defaultAnonymous = privateState.defaultAnonymous,
                initialModeStory = createStoryMode,
                onPublishConfession = { title, body, teaser, cat, mood, emoji, age, tags, anon, hideLoc, commOn, msgOn, paid, price, media ->
                    viewModel.publishConfession(
                        title = title,
                        content = body,
                        previewTeaser = teaser,
                        category = cat,
                        mood = mood,
                        moodEmoji = emoji,
                        ageRange = age,
                        hashtags = tags,
                        anonymousPost = anon,
                        hideLocation = hideLoc,
                        commentsEnabled = commOn,
                        messagesEnabled = msgOn,
                        paidContent = paid,
                        priceTry = price,
                        mediaTag = media,
                        onSuccess = { currentTab = BottomTab.HOME }
                    )
                },
                onPublishStory = { caption, type, anon, bg, music, pA, pB ->
                    viewModel.publishStory(
                        caption = caption,
                        storyType = type,
                        anonymousStory = anon,
                        bgStyle = bg,
                        musicLabel = music,
                        pollOptionA = pA,
                        pollOptionB = pB,
                        onSuccess = { currentTab = BottomTab.HOME }
                    )
                }
            )

            BottomTab.MESSAGES -> MessagesScreen(
                myUid = currentUserId,
                conversations = conversations,
                activeConversationId = activeConversationId,
                activeMessages = activeMessages,
                publicUsers = publicUsers,
                onSelectConversation = viewModel::openConversation,
                onStartConversation = { targetUid, peerName, emoji, tab, anon, initial ->
                    viewModel.startConversation(targetUid, peerName, emoji, tab, anon, initial)
                },
                onSendMessage = viewModel::sendChatMessage,
                onReactMessage = viewModel::reactToMessage,
                onPinMessage = viewModel::togglePinMessage,
                onEditMessage = viewModel::editMessage,
                onDeleteMessage = viewModel::deleteMessage,
                onMarkSnapViewed = viewModel::markSnapViewed,
                onToggleDisappearing = viewModel::toggleDisappearingMode
            )

            BottomTab.PROFILE -> ProfileScreen(
                myProfile = myProfile,
                privateState = privateState,
                myConfessions = confessions.filter { it.userId == currentUserId },
                myStories = stories.filter { it.userId == currentUserId },
                allUsers = publicUsers,
                allConfessions = confessions,
                notifications = notifications,
                reports = reports,
                isAdmin = viewModel.isAdminUser,
                activeSubPage = profileSubPage,
                onChangeSubPage = { profileSubPage = it },
                onSaveProfile = { u, d, b, e, c, p ->
                    viewModel.saveProfileEdits(u, d, b, e, c, p)
                },
                onSelectTheme = viewModel::selectProfileTheme,
                onActivatePremiumOrGems = viewModel::activatePremiumOrAddGems,
                onClaimQuest = viewModel::claimQuest,
                onUpdatePrivacy = viewModel::updatePrivacy,
                onMarkNotificationRead = viewModel::markNotificationRead,
                onAdminResolveReport = viewModel::adminResolveReport,
                onAdminModerateConfession = viewModel::adminModerateConfession,
                onAdminToggleVerify = viewModel::adminToggleVerify,
                onSignOut = {
                    viewModel.openConversation(null)
                    viewModel.openComments(null)
                    signOutUser(credentialManager, scope)
                }
            )
        }

        // Snackbar Host above bottom bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        )

        // Premium 5-Tab Bottom Navigation Bar with Oversized Gradient Center "+ İtiraf" Button
        GizliBottomNavBar(
            currentTab = currentTab,
            onSelectTab = { tab ->
                if (tab == BottomTab.CREATE) createStoryMode = false
                if (tab != BottomTab.PROFILE) profileSubPage = ProfileSubPage.NONE
                if (tab != BottomTab.MESSAGES) viewModel.openConversation(null)
                currentTab = tab
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    // Bottom Sheets
    val activeCommentConfession = commentsTarget
    if (activeCommentConfession != null) {
        CommentsBottomSheet(
            confession = activeCommentConfession,
            comments = activeComments,
            onDismiss = {
                commentsTarget = null
                viewModel.openComments(null)
            },
            onPostComment = { text, anon, emoji ->
                viewModel.submitComment(activeCommentConfession.id, text, anon, emoji)
            },
            onLikeComment = { commentId ->
                viewModel.likeComment(activeCommentConfession.id, commentId)
            }
        )
    }

    val activeTipConfession = tipTarget
    if (activeTipConfession != null) {
        TipSupportSheet(
            targetName = if (activeTipConfession.anonymousPost) "Anonim" else activeTipConfession.authorName,
            gemsBalance = myProfile.gemsBalance,
            onDismiss = { tipTarget = null },
            onSendTip = { gems -> viewModel.tipConfession(activeTipConfession, gems) }
        )
    }

    val activeReportConfession = reportTarget
    if (activeReportConfession != null) {
        ReportBottomSheet(
            targetId = activeReportConfession.id,
            targetType = "confession",
            onDismiss = { reportTarget = null },
            onSubmitReport = { reason, details ->
                viewModel.reportContent(activeReportConfession.id, "confession", reason, details)
            }
        )
    }
}

@Composable
private fun GizliBottomNavBar(
    currentTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = FrostWhiteCard.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, LilacBorder),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTabItem(
                    label = "Ana Sayfa",
                    selected = currentTab == BottomTab.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    tag = "nav_home",
                    onClick = { onSelectTab(BottomTab.HOME) }
                )
                NavTabItem(
                    label = "Keşfet",
                    selected = currentTab == BottomTab.DISCOVER,
                    selectedIcon = Icons.Filled.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    tag = "nav_discover",
                    onClick = { onSelectTab(BottomTab.DISCOVER) }
                )
                // Spacer for oversized center gradient + İtiraf button
                Spacer(modifier = Modifier.size(64.dp))
                NavTabItem(
                    label = "Mesajlar",
                    selected = currentTab == BottomTab.MESSAGES,
                    selectedIcon = Icons.Filled.Forum,
                    unselectedIcon = Icons.Outlined.Forum,
                    tag = "nav_messages",
                    onClick = { onSelectTab(BottomTab.MESSAGES) }
                )
                NavTabItem(
                    label = "Profil",
                    selected = currentTab == BottomTab.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    tag = "nav_profile",
                    onClick = { onSelectTab(BottomTab.PROFILE) }
                )
            }
        }

        // Oversized Glowing Gradient Center "+ İtiraf" FAB
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset(y = (-12).dp)
                .clickable { onSelectTab(BottomTab.CREATE) }
                .testTag("nav_create_confession")
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(14.dp, CircleShape, ambientColor = ElectricViolet, spotColor = NeonFuchsia)
                    .clip(CircleShape)
                    .background(GizliBrushes.primaryNeon),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "İtiraf Yaz",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "İtiraf",
                style = MaterialTheme.typography.labelSmall,
                color = if (currentTab == BottomTab.CREATE) NeonFuchsia else ElectricViolet,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) ElectricViolet else SoftPlumMuted,
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) DeepPlumInk else SoftPlumMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 10.sp
        )
    }
}
