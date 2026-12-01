package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Confession
import com.example.data.GizliCatalogs
import com.example.data.LiveRoom
import com.example.data.UserPrivateState
import com.example.data.UserProfile
import com.example.ui.components.AvatarRing
import com.example.ui.components.ConfessionCard
import com.example.ui.components.GlassCard
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted

@Composable
fun DiscoverScreen(
    myProfile: UserProfile,
    privateState: UserPrivateState,
    confessions: List<Confession>,
    publicUsers: List<UserProfile>,
    liveRooms: List<LiveRoom>,
    onToggleFollow: (String) -> Unit,
    onSubscribeCreator: (UserProfile) -> Unit,
    onStartAnonMessageToUser: (UserProfile) -> Unit,
    onCreateLiveRoom: (title: String, topic: String, emoji: String) -> Unit,
    onJoinLiveRoom: (String) -> Unit,
    onLikeConfession: (String) -> Unit,
    onOpenComments: (Confession) -> Unit,
    onShareConfession: (String) -> Unit,
    onSaveConfession: (String) -> Unit,
    onTipConfession: (Confession) -> Unit,
    onMessageAuthor: (Confession) -> Unit,
    onUnlockConfession: (Confession) -> Unit,
    onReportConfession: (Confession) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedHashtag by remember { mutableStateOf<String?>(null) }
    var rankingFilter by remember { mutableStateOf("Global") }
    var showCreateRoomDialog by remember { mutableStateOf(false) }

    val matchingConfessions = remember(confessions, query, selectedCategory, selectedHashtag) {
        confessions.filter { item ->
            val qMatch = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.content.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.hashtags.any { it.contains(query, ignoreCase = true) }
            val catMatch = selectedCategory == null || item.category == selectedCategory
            val tagMatch = selectedHashtag == null || item.hashtags.any { it.equals(selectedHashtag, ignoreCase = true) }
            qMatch && catMatch && tagMatch
        }
    }

    val rankedUsers = remember(publicUsers, rankingFilter) {
        when (rankingFilter) {
            "Takipçi" -> publicUsers.sortedByDescending { it.followersCount }
            "İçerik" -> publicUsers.sortedByDescending { it.confessionsCount + it.storiesCount }
            "Destek" -> publicUsers.sortedByDescending { it.totalEarningsTry }
            else -> publicUsers.sortedByDescending { it.xp }
        }
    }

    if (showCreateRoomDialog) {
        var roomTitle by remember { mutableStateOf("Gece İtirafları") }
        var roomTopic by remember { mutableStateOf("Anonim Dertleşme") }
        AlertDialog(
            onDismissRequest = { showCreateRoomDialog = false },
            title = { Text("🎙️ Canlı Oda Başlat", color = DeepPlumInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = roomTitle,
                        onValueChange = { roomTitle = it },
                        label = { Text("Oda Başlığı") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = roomTopic,
                        onValueChange = { roomTopic = it },
                        label = { Text("Konu") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (roomTitle.isNotBlank()) {
                            onCreateLiveRoom(roomTitle, roomTopic, "🎙️")
                            showCreateRoomDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) { Text("Başlat") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateRoomDialog = false }) { Text("İptal") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("discover_screen_list"),
        contentPadding = PaddingValues(top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Search header
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text("Keşfet", style = MaterialTheme.typography.headlineLarge, color = DeepPlumInk)
                Text(
                    text = "Trend itiraflar, canlı odalar, içerik üreticileri ve sıralama",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPlumMuted
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("İtiraf, kullanıcı veya konu ara…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Ara", tint = ElectricViolet) },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = LilacBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )
            }
        }

        // 2. Trending Hashtags
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GizliCatalogs.trendingHashtags) { tag ->
                    val selected = selectedHashtag == tag
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) NeonFuchsia else Color.White,
                        border = BorderStroke(1.dp, if (selected) NeonFuchsia else LilacBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedHashtag = if (selected) null else tag }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else ElectricViolet,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 3. 16 Confession Categories
        item {
            Column {
                Text(
                    text = "Kategoriler",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPlumInk,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(GizliCatalogs.categories) { cat ->
                        val active = selectedCategory == cat.name
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) ElectricViolet else Color.White,
                            border = BorderStroke(1.dp, if (active) ElectricViolet else LilacBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedCategory = if (active) null else cat.name }
                                .testTag("category_chip_${cat.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat.emoji, fontSize = 16.sp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else DeepPlumInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Live Voice & Confession Rooms
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎙️ Canlı Odalar", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFEDE9FE),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showCreateRoomDialog = true }
                            .testTag("create_live_room_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Oda Aç", style = MaterialTheme.typography.labelMedium, color = ElectricViolet, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                val activeRooms = liveRooms.filter { it.status == "live" }
                if (activeRooms.isEmpty()) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clickable { showCreateRoomDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎙️", fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Gece İtirafları Odasını Başlat", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                                Text("Canlı sesli/metin dertleşme odanı tek tıkla aç", style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(activeRooms, key = { it.id }) { room ->
                            Box(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(GizliBrushes.vipDiamond)
                                    .clickable { onJoinLiveRoom(room.id) }
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldLive)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("CANLI · ${room.listenersCount} dinleyici", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("${room.emoji} ${room.title}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("${room.topic} · ${room.hostName}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                    Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Color(0xFFF472B6), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Odaya Katıl", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF472B6), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Creators & Global Rankings Leaderboard
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text("🏆 Global Sıralama & Creatorlar", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Global", "Seviye", "Takipçi", "İçerik", "Destek")) { mode ->
                        val sel = rankingFilter == mode
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (sel) ElectricViolet else SoftLilacSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { rankingFilter = mode }
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) Color.White else DeepPlumInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (rankedUsers.isEmpty()) {
                            Text("Topluluk sıralaması yükleniyor...", style = MaterialTheme.typography.bodyMedium, color = SoftPlumMuted)
                        } else {
                            rankedUsers.take(8).forEachIndexed { idx, user ->
                                val isFollowing = user.userId in privateState.followedUserIds
                                val isSubscribed = user.userId in privateState.subscribedCreatorIds
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when (idx) {
                                            0 -> "🥇"
                                            1 -> "🥈"
                                            2 -> "🥉"
                                            else -> "#${idx + 1}"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldCrown,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    AvatarRing(emoji = user.avatarEmoji, size = 42.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "@${user.username}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = DeepPlumInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (user.verified) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Text(
                                            text = "Sv.${user.level} ${user.rankTitle} · ${user.xp} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftPlumMuted
                                        )
                                    }
                                    if (user.userId != myProfile.userId) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = { onToggleFollow(user.userId) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(if (isFollowing) "Takipte" else "Takip Et", fontSize = 11.sp)
                                            }
                                            if (user.creatorMode && !isSubscribed) {
                                                Button(
                                                    onClick = { onSubscribeCreator(user) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonFuchsia),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text("${user.subscriptionPriceTry}₺", fontSize = 11.sp)
                                                }
                                            } else {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = SoftLilacSurface,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .clickable { onStartAnonMessageToUser(user) }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("🤫", fontSize = 15.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Filtered Confessions Results
        item {
            Text(
                text = if (selectedCategory != null) "✨ $selectedCategory İtirafları" else "🔥 Popüler İtiraflar",
                style = MaterialTheme.typography.titleLarge,
                color = DeepPlumInk,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        items(matchingConfessions, key = { "disc_${it.id}" }) { confession ->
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
