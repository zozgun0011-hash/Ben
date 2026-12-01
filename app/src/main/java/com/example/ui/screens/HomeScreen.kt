package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Confession
import com.example.data.GizliCatalogs
import com.example.data.StoryItem
import com.example.data.UserPrivateState
import com.example.data.UserProfile
import com.example.ui.components.AvatarRing
import com.example.ui.components.ConfessionCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GizliGradientButton
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted
import com.example.viewmodel.UiState

@Composable
fun HomeScreen(
    myProfile: UserProfile,
    privateState: UserPrivateState,
    confessionsState: UiState<List<Confession>>,
    storiesState: UiState<List<StoryItem>>,
    unreadNotificationsCount: Int,
    onOpenCreateConfession: () -> Unit,
    onOpenCreateStory: () -> Unit,
    onOpenStoryViewer: (StoryItem) -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenQuests: () -> Unit,
    onLikeConfession: (String) -> Unit,
    onOpenComments: (Confession) -> Unit,
    onShareConfession: (String) -> Unit,
    onSaveConfession: (String) -> Unit,
    onTipConfession: (Confession) -> Unit,
    onMessageAuthor: (Confession) -> Unit,
    onUnlockConfession: (Confession) -> Unit,
    onReportConfession: (Confession) -> Unit
) {
    var selectedFeedTab by remember { mutableStateOf("Tümü") }

    val stories = (storiesState as? UiState.Success)?.data ?: emptyList()
    val allConfessions = (confessionsState as? UiState.Success)?.data ?: emptyList()

    val filteredConfessions = remember(allConfessions, selectedFeedTab, privateState.followedUserIds) {
        when (selectedFeedTab) {
            "Gizli" -> allConfessions.filter { it.anonymousPost }
            "Açık" -> allConfessions.filter { !it.anonymousPost }
            "Trend" -> allConfessions.sortedByDescending { it.likesCount + it.commentsCount * 2 + it.tipsGemsTotal }
            "Takip Ettiklerim" -> allConfessions.filter { it.userId in privateState.followedUserIds || it.userId == myProfile.userId }
            "Hikâyeler" -> allConfessions.filter { it.content.length > 60 }
            else -> allConfessions
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_feed_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Social Header
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarRing(emoji = myProfile.avatarEmoji, size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "GİZLİ",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepPlumInk,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Sv.${myProfile.level} · 💎 ${myProfile.gemsBalance}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricViolet,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenDiscover, modifier = Modifier.testTag("top_search_btn")) {
                            Icon(Icons.Filled.Search, contentDescription = "Ara", tint = DeepPlumInk)
                        }
                        Box {
                            IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("top_notifications_btn")) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Bildirimler", tint = DeepPlumInk)
                            }
                            if (unreadNotificationsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 8.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(NeonFuchsia),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadNotificationsCount.coerceAtMost(9).toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onOpenMessages, modifier = Modifier.testTag("top_messages_btn")) {
                            Icon(Icons.Filled.Forum, contentDescription = "Mesajlar", tint = DeepPlumInk)
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF3B0764),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenPremium)
                                .testTag("top_vip_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Diamond,
                                    contentDescription = "VIP Premium",
                                    tint = Color(0xFFF472B6),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick confession prompt card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCreateConfession)
                        .testTag("quick_confess_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GizliBrushes.primaryNeon),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤫", fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bugün ne anlatmak istiyorsun?",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepPlumInk
                            )
                            Text(
                                text = "Anonim veya profilinle itiraf yaz · +35 XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftPlumMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFEDE9FE)
                        ) {
                            Text(
                                text = "Yaz",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricViolet,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Instagram-style 24h Stories Tray
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // My Story button
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable(onClick = onOpenCreateStory)
                            .testTag("add_story_button")
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AvatarRing(emoji = myProfile.avatarEmoji, size = 64.dp, hasRing = true)
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(GizliBrushes.primaryNeon),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Hikâye Ekle", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hikâyem",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepPlumInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                items(stories, key = { it.id }) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable { onOpenStoryViewer(story) }
                            .testTag("story_bubble_${story.id}")
                    ) {
                        AvatarRing(
                            emoji = story.authorAvatarEmoji,
                            size = 64.dp,
                            hasRing = true,
                            isAnonymous = story.anonymousStory
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (story.anonymousStory) "Anonim" else story.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepPlumInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Feed Category Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GizliCatalogs.feedTabs) { tab ->
                    val selected = tab == selectedFeedTab
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) ElectricViolet else Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, if (selected) ElectricViolet else LilacBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedFeedTab = tab }
                            .testTag("feed_tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else DeepPlumInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // 4. Daily Quests & VIP Spotlight Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LilacBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenQuests)
                        .testTag("home_quests_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎯", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Günlük Görevler", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                            Text(
                                "${privateState.completedQuests.size}/${GizliCatalogs.dailyQuests.size} tamamlandı",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricViolet
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenPremium)
                        .testTag("home_vip_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_premium_banner_1796133382865),
                        contentDescription = "Gizli VIP",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xBB3B0764), Color(0x88EC4899))))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("GİZLİ VIP", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("9 Tema & Öncelik", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
                        }
                    }
                }
            }
        }

        // 5. Real-time Confessions Feed
        when (confessionsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricViolet)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Akış yüklenemedi", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                            Spacer(Modifier.height(6.dp))
                            Text(confessionsState.message, style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                        }
                    }
                }
            }
            is UiState.Success -> {
                if (filteredConfessions.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🤫", fontSize = 42.sp)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Henüz bu kategoride itiraf yok",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepPlumInk
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "İlk gizli itirafı ya da gerçek hikâyeyi sen paylaş, +35 XP kazan!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftPlumMuted
                                )
                                Spacer(Modifier.height(16.dp))
                                GizliGradientButton(
                                    text = "Gizli İtiraf Yaz",
                                    onClick = onOpenCreateConfession,
                                    testTagName = "empty_state_confess_btn"
                                )
                            }
                        }
                    }
                } else {
                    items(filteredConfessions, key = { it.id }) { confession ->
                        Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                            ConfessionCard(
                                confession = confession,
                                isSaved = confession.id in privateState.savedConfessionIds,
                                isUnlocked = confession.id in privateState.unlockedConfessionIds,
                                isOwnPost = confession.userId == myProfile.userId,
                                onLike = { onLikeConfession(confession.id) },
                                onComment = { onOpenComments(confession) },
                                onShare = { onShareConfession(confession.id) },
                                onSave = { onSaveConfession(confession.id) },
                                onTip = { onTipConfession(confession) },
                                onMessage = { onMessageAuthor(confession) },
                                onUnlock = { onUnlockConfession(confession) },
                                onReport = { onReportConfession(confession) }
                            )
                        }
                    }
                }
            }
        }
    }
}
