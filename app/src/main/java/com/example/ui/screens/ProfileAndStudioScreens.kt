package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.data.AppNotification
import com.example.data.Confession
import com.example.data.DailyQuest
import com.example.data.GizliCatalogs
import com.example.data.ModerationReport
import com.example.data.StoryItem
import com.example.data.UserPrivateState
import com.example.data.UserProfile
import com.example.ui.components.AvatarRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GizliGradientButton
import com.example.ui.components.RankChip
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.GizliProfileThemes
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted
import com.example.ui.theme.findProfileTheme

enum class ProfileSubPage {
    NONE, EDIT_PROFILE, CREATOR_STUDIO, PREMIUM_WALLET, QUESTS_LEVELS,
    NOTIFICATIONS, PRIVACY_CENTER, HELP_CENTER, ADMIN_DASHBOARD
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    myProfile: UserProfile,
    privateState: UserPrivateState,
    myConfessions: List<Confession>,
    myStories: List<StoryItem>,
    allUsers: List<UserProfile>,
    allConfessions: List<Confession>,
    notifications: List<AppNotification>,
    reports: List<ModerationReport>,
    isAdmin: Boolean,
    activeSubPage: ProfileSubPage,
    onChangeSubPage: (ProfileSubPage) -> Unit,
    onSaveProfile: (username: String, displayName: String, bio: String, avatarEmoji: String, creatorMode: Boolean, priceTry: Long) -> Unit,
    onSelectTheme: (String) -> Unit,
    onActivatePremiumOrGems: (addGems: Long, enablePremium: Boolean) -> Unit,
    onClaimQuest: (DailyQuest) -> Unit,
    onUpdatePrivacy: (key: String, value: Any) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onAdminResolveReport: (String, String) -> Unit,
    onAdminModerateConfession: (String, String) -> Unit,
    onAdminToggleVerify: (String, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    if (activeSubPage != ProfileSubPage.NONE) {
        BackHandler { onChangeSubPage(ProfileSubPage.NONE) }
        when (activeSubPage) {
            ProfileSubPage.EDIT_PROFILE -> EditProfileSubScreen(
                profile = myProfile,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onSave = { u, d, b, e, c, p ->
                    onSaveProfile(u, d, b, e, c, p)
                    onChangeSubPage(ProfileSubPage.NONE)
                }
            )
            ProfileSubPage.CREATOR_STUDIO -> CreatorStudioSubScreen(
                profile = myProfile,
                myConfessions = myConfessions,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onToggleCreatorMode = { enabled, price ->
                    onSaveProfile(myProfile.username, myProfile.displayName, myProfile.bio, myProfile.avatarEmoji, enabled, price)
                }
            )
            ProfileSubPage.PREMIUM_WALLET -> PremiumWalletSubScreen(
                profile = myProfile,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onSelectTheme = onSelectTheme,
                onActivatePremiumOrGems = onActivatePremiumOrGems
            )
            ProfileSubPage.QUESTS_LEVELS -> QuestsAndLevelsSubScreen(
                profile = myProfile,
                completedQuests = privateState.completedQuests,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onClaimQuest = onClaimQuest
            )
            ProfileSubPage.NOTIFICATIONS -> NotificationsSubScreen(
                notifications = notifications,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onMarkRead = onMarkNotificationRead
            )
            ProfileSubPage.PRIVACY_CENTER -> PrivacyCenterSubScreen(
                privateState = privateState,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onUpdatePrivacy = onUpdatePrivacy
            )
            ProfileSubPage.HELP_CENTER -> HelpCenterSubScreen(
                onBack = { onChangeSubPage(ProfileSubPage.NONE) }
            )
            ProfileSubPage.ADMIN_DASHBOARD -> AdminDashboardSubScreen(
                users = allUsers,
                confessions = allConfessions,
                reports = reports,
                isAdmin = isAdmin,
                onBack = { onChangeSubPage(ProfileSubPage.NONE) },
                onResolveReport = onAdminResolveReport,
                onModerateConfession = onAdminModerateConfession,
                onToggleVerify = onAdminToggleVerify
            )
            ProfileSubPage.NONE -> Unit
        }
        return
    }

    val themeSpec = findProfileTheme(myProfile.profileTheme)
    var profileTab by remember { mutableIntStateOf(0) }
    val xpProgress = ((myProfile.xp % 100L) / 100f).coerceIn(0.05f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Cover & Dynamic Profile Card
        item {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_creator_cover_1796133384448),
                        contentDescription = "Profil Kapağı",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    themeSpec.gradientColors.map { it.copy(alpha = 0.72f) }
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.28f)) {
                            Text(
                                text = "${themeSpec.emoji} ${themeSpec.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Row {
                            IconButton(onClick = { onChangeSubPage(ProfileSubPage.EDIT_PROFILE) }, modifier = Modifier.testTag("edit_profile_btn")) {
                                Icon(Icons.Filled.Edit, contentDescription = "Profili Düzenle", tint = Color.White)
                            }
                            IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_btn")) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Çıkış Yap", tint = Color.White)
                            }
                        }
                    }
                }

                // Overlapping Profile Header Card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarRing(emoji = myProfile.avatarEmoji, size = 76.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = myProfile.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepPlumInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${myProfile.username}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricViolet,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        RankChip(
                            level = myProfile.level,
                            rankTitle = myProfile.rankTitle,
                            verified = myProfile.verified,
                            premium = myProfile.premiumActive
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = myProfile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftPlumMuted
                        )

                        Spacer(Modifier.height(14.dp))

                        // RPG XP Level Bar
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Seviye ${myProfile.level} XP", style = MaterialTheme.typography.labelSmall, color = DeepPlumInk)
                                Text("${myProfile.xp} XP · Sonraki seviye", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { xpProgress },
                                color = NeonFuchsia,
                                trackColor = Color(0xFFEDE9FE),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatPill("Takipçi", "${myProfile.followersCount}")
                            StatPill("Takip", "${myProfile.followingCount}")
                            StatPill("Abone", "${myProfile.subscribersCount}")
                            StatPill("Gems", "💎${myProfile.gemsBalance}")
                        }
                    }
                }
            }
        }

        // 2. Quick Hub Menu Grid (Creator Studio, VIP, Quests, Privacy, Notifications, Help, Admin)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionTile("Creator Studio", "₺${myProfile.totalEarningsTry} kazanç", Icons.Filled.MonetizationOn, ElectricViolet, Modifier.weight(1f), "open_creator_studio_btn") {
                        onChangeSubPage(ProfileSubPage.CREATOR_STUDIO)
                    }
                    HubActionTile("Gizli VIP & Gems", "9 Tema & Cüzdan", Icons.Filled.Diamond, NeonFuchsia, Modifier.weight(1f), "open_vip_wallet_btn") {
                        onChangeSubPage(ProfileSubPage.PREMIUM_WALLET)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionTile("Görevler & Rütbe", "XP & Ödüller", Icons.Filled.AutoAwesome, GoldCrown, Modifier.weight(1f), "open_quests_btn") {
                        onChangeSubPage(ProfileSubPage.QUESTS_LEVELS)
                    }
                    HubActionTile("Gizlilik Merkezi", "Anonim & 2FA", Icons.Filled.Shield, Color(0xFF0D9488), Modifier.weight(1f), "open_privacy_btn") {
                        onChangeSubPage(ProfileSubPage.PRIVACY_CENTER)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionTile("Bildirimler", "${notifications.count { !it.read }} yeni", Icons.Filled.Notifications, ElectricViolet, Modifier.weight(1f), "open_notifications_btn") {
                        onChangeSubPage(ProfileSubPage.NOTIFICATIONS)
                    }
                    HubActionTile("Yardım & Kurallar", "Güvenlik rehberi", Icons.Filled.Help, SoftPlumMuted, Modifier.weight(1f), "open_help_btn") {
                        onChangeSubPage(ProfileSubPage.HELP_CENTER)
                    }
                }
                if (isAdmin) {
                    HubActionTile(
                        title = "Yönetici Paneli (Admin)",
                        subtitle = "${allUsers.size} üye · ${reports.count { it.status == "pending" }} bekleyen şikâyet",
                        icon = Icons.Filled.AdminPanelSettings,
                        tint = Color(0xFF3B0764),
                        modifier = Modifier.fillMaxWidth(),
                        tag = "open_admin_dashboard_btn"
                    ) {
                        onChangeSubPage(ProfileSubPage.ADMIN_DASHBOARD)
                    }
                }
            }
        }

        // 3. Profile Content Tabs (Paylaşımlar | Hikâyeler | İtiraflar | Ücretli | Rozetler)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf("Paylaşımlar", "Hikâyeler", "İtiraflar", "Ücretli", "Rozetler")
                items(tabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = profileTab == idx,
                        onClick = { profileTab = idx },
                        label = { Text(tabs[idx]) }
                    )
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                when (profileTab) {
                    4 -> {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Kazanılan & Topluluk Rozetleri", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                                Spacer(Modifier.height(10.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GizliCatalogs.allBadges.forEach { badge ->
                                        val earned = badge in myProfile.badges
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (earned) Color(0xFFEDE9FE) else SoftLilacSurface.copy(alpha = 0.5f),
                                            border = BorderStroke(1.dp, if (earned) ElectricViolet else LilacBorder)
                                        ) {
                                            Text(
                                                text = badge,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (earned) ElectricViolet else SoftPlumMuted,
                                                fontWeight = if (earned) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        if (myStories.isEmpty()) {
                            EmptyProfileTabCard("Henüz 24 saatlik hikâye paylaşmadın.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                myStories.forEach { s ->
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(s.caption, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                                            Text("${s.viewsCount} görüntülenme · ${s.likesCount} beğeni", style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val list = when (profileTab) {
                            2 -> myConfessions.filter { it.anonymousPost }
                            3 -> myConfessions.filter { it.paidContent }
                            else -> myConfessions
                        }
                        if (list.isEmpty()) {
                            EmptyProfileTabCard("Bu sekmede henüz paylaşımın yok.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                list.forEach { item ->
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk, fontWeight = FontWeight.Bold)
                                                if (item.paidContent) {
                                                    Text("🔒 ${item.priceTry} TL", style = MaterialTheme.typography.labelSmall, color = NeonFuchsia, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(item.content, style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Spacer(Modifier.height(6.dp))
                                            Text("❤️ ${item.likesCount} · 💬 ${item.commentsCount} · 💎 ${item.tipsGemsTotal}", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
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

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = DeepPlumInk, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
    }
}

@Composable
private fun HubActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        cornerRadius = 22.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EmptyProfileTabCard(message: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = SoftPlumMuted)
        }
    }
}

@Composable
private fun SubPageHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subpage_back_btn")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = DeepPlumInk)
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, color = DeepPlumInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EditProfileSubScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onSave: (String, String, String, String, Boolean, Long) -> Unit
) {
    var username by remember { mutableStateOf(profile.username) }
    var displayName by remember { mutableStateOf(profile.displayName) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarEmoji by remember { mutableStateOf(profile.avatarEmoji) }
    var creatorMode by remember { mutableStateOf(profile.creatorMode) }
    var subPrice by remember { mutableStateOf(profile.subscriptionPriceTry.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Profili Düzenle", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Avatar Seç", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GizliCatalogs.avatarEmojis) { em ->
                            Surface(
                                shape = CircleShape,
                                color = if (avatarEmoji == em) Color(0xFFEDE9FE) else SoftLilacSurface,
                                border = BorderStroke(if (avatarEmoji == em) 2.dp else 1.dp, if (avatarEmoji == em) ElectricViolet else LilacBorder),
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .clickable { avatarEmoji = em }
                            ) {
                                Box(contentAlignment = Alignment.Center) { Text(em, fontSize = 22.sp) }
                            }
                        }
                    }
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it.take(50) }, label = { Text("Görünen Ad") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = username, onValueChange = { username = it.take(32) }, label = { Text("Kullanıcı Adı (@)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it.take(240) }, label = { Text("Biyografi") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Creator Modu (Abonelik Aç)", style = MaterialTheme.typography.bodyMedium, color = DeepPlumInk)
                        Switch(checked = creatorMode, onCheckedChange = { creatorMode = it })
                    }
                    if (creatorMode) {
                        OutlinedTextField(
                            value = subPrice,
                            onValueChange = { subPrice = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Aylık Abonelik Ücreti (TL)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            GizliGradientButton(
                text = "Değişiklikleri Kaydet",
                onClick = { onSave(username, displayName, bio, avatarEmoji, creatorMode, subPrice.toLongOrNull() ?: 99L) },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "save_profile_btn"
            )
        }
    }
}

@Composable
private fun CreatorStudioSubScreen(
    profile: UserProfile,
    myConfessions: List<Confession>,
    onBack: () -> Unit,
    onToggleCreatorMode: (Boolean, Long) -> Unit
) {
    var periodDays by remember { mutableIntStateOf(30) }
    var subPrice by remember { mutableStateOf(profile.subscriptionPriceTry.toString()) }
    val totalLikes = myConfessions.sumOf { it.likesCount }
    val totalComments = myConfessions.sumOf { it.commentsCount }
    val totalTips = myConfessions.sumOf { it.tipsGemsTotal }
    val paidPosts = myConfessions.count { it.paidContent }
    val chartValues = remember(periodDays, myConfessions.size, totalLikes, totalTips) {
        val base = (totalLikes + totalComments * 2 + totalTips).coerceAtLeast(10L).toFloat()
        listOf(0.32f, 0.48f, 0.41f, 0.68f, 0.62f, 0.85f, 1.0f).map { it * base }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Creator Studio", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Earnings Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(GizliBrushes.vipDiamond)
                    .padding(20.dp)
            ) {
                Column {
                    Text("Toplam Creator Kazancı", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(6.dp))
                    Text("₺${profile.totalEarningsTry},00", style = MaterialTheme.typography.displayLarge, color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Abone: ${profile.subscribersCount}", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        Text("Ücretli İçerik: $paidPosts", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        Text("Bahşiş: 💎$totalTips", color = Color(0xFFFDE68A), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Period Selector & Performance Chart
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 30, 90).forEach { days ->
                    FilterChip(
                        selected = periodDays == days,
                        onClick = { periodDays = days },
                        label = { Text("Son $days gün") }
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Etkileşim & Gelir Trendi ($periodDays Gün)", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                    Spacer(Modifier.height(12.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val maxVal = (chartValues.maxOrNull() ?: 1f).coerceAtLeast(1f)
                        val barWidth = size.width / (chartValues.size * 1.8f)
                        val gap = (size.width - barWidth * chartValues.size) / (chartValues.size + 1)
                        chartValues.forEachIndexed { idx, value ->
                            val barHeight = (value / maxVal) * (size.height - 16f)
                            val x = gap + idx * (barWidth + gap)
                            val y = size.height - barHeight
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(NeonFuchsia, ElectricViolet)),
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                        StatPill("Beğeni", "$totalLikes")
                        StatPill("Yorum", "$totalComments")
                        StatPill("Paylaşım", "${myConfessions.size}")
                    }
                }
            }

            // Subscription Tier Settings
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("👑 Abonelik Paketi Ayarları", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                    Text(
                        "Abonelerine özel hikâyeler, kilitli itiraflar, özel sohbet odaları ve abone rozetleri sun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftPlumMuted
                    )
                    OutlinedTextField(
                        value = subPrice,
                        onValueChange = { subPrice = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Aylık Abonelik Ücreti (TL)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GizliGradientButton(
                        text = if (profile.creatorMode) "Abonelik Ücretini Güncelle" else "Creator Aboneliğini Aktifleştir",
                        onClick = { onToggleCreatorMode(true, subPrice.toLongOrNull() ?: 99L) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumWalletSubScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onActivatePremiumOrGems: (Long, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Gizli VIP & Cüzdan", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // VIP Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_premium_banner_1796133382865),
                    contentDescription = "Gizli Premium",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x6623113A), Color(0xDD23113A))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text("💎 GİZLİ PREMIUM", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Özel temalar, daha fazla keşfedilme, gelişmiş anonimlik ve creator analizleri",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(10.dp))
                    GizliGradientButton(
                        text = if (profile.premiumActive) "👑 VIP Üyeliğin Aktif (+500 💎 Al)" else "GİZLİ VIP'i Aktifleştir (+500 💎)",
                        onClick = { onActivatePremiumOrGems(500L, true) },
                        testTagName = "activate_vip_btn"
                    )
                }
            }

            // Gems Wallet
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("💎 Gems Cüzdanım", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                        Text("${profile.gemsBalance} Gems", style = MaterialTheme.typography.titleLarge, color = ElectricViolet, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(100L to "Başlangıç", 500L to "Popüler", 1500L to "VIP Paket").forEach { (amt, label) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SoftLilacSurface,
                                border = BorderStroke(1.dp, LilacBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onActivatePremiumOrGems(amt, false) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("💎 $amt", style = MaterialTheme.typography.titleSmall, color = ElectricViolet, fontWeight = FontWeight.Bold)
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                                }
                            }
                        }
                    }
                }
            }

            // 9 Premium Profile Themes
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎨 9 Premium Profil Teması", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                    GizliProfileThemes.chunked(3).forEach { rowThemes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowThemes.forEach { t ->
                                val selected = profile.profileTheme == t.id
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(74.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.linearGradient(t.gradientColors))
                                        .clickable { onSelectTheme(t.id) }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(t.emoji, fontSize = 18.sp)
                                        Text(
                                            text = t.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                        if (selected) {
                                            Text("✓ Aktif", fontSize = 10.sp, color = Color(0xFFFDE68A))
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

@Composable
private fun QuestsAndLevelsSubScreen(
    profile: UserProfile,
    completedQuests: List<String>,
    onBack: () -> Unit,
    onClaimQuest: (DailyQuest) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Günlük Görevler & Rütbeler", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🎯 Bugünün Görevleri", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            GizliCatalogs.dailyQuests.forEach { quest ->
                val done = quest.id in completedQuests
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(quest.emoji, fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quest.title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                            Text(quest.subtitle, style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                            Text("+${quest.rewardXp} XP · +${quest.rewardGems} 💎", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                        }
                        if (done) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Tamamlandı", tint = EmeraldLive)
                        } else {
                            Button(
                                onClick = { onClaimQuest(quest) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text("Ödülü Al", fontSize = 12.sp) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("🏆 RPG Seviye & Rank Sistemi", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GizliCatalogs.rankTiers.forEach { tier ->
                        val unlocked = profile.level >= tier.minLevel
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("${tier.emoji} Seviye ${tier.minLevel} – ${tier.title}", style = MaterialTheme.typography.bodyMedium, color = if (unlocked) DeepPlumInk else SoftPlumMuted, fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal)
                            Text(if (unlocked) "✓ Açık" else "🔒", color = if (unlocked) EmeraldLive else SoftPlumMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsSubScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Bildirim Merkezi", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (notifications.isEmpty()) {
                EmptyProfileTabCard("Henüz yeni bildirimin yok 🔔")
            } else {
                notifications.forEach { n ->
                    val iconEmoji = when (n.type) {
                        "follower" -> "🔔"
                        "like" -> "💜"
                        "comment" -> "💬"
                        "message" -> "📩"
                        "anon_message" -> "🤫"
                        "subscriber" -> "👑"
                        "earning" -> "💰"
                        "badge" -> "🏆"
                        "trend" -> "🔥"
                        else -> "🎁"
                    }
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!n.read) onMarkRead(n.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(iconEmoji, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk, fontWeight = FontWeight.Bold)
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                            }
                            if (!n.read) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(NeonFuchsia))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyCenterSubScreen(
    privateState: UserPrivateState,
    onBack: () -> Unit,
    onUpdatePrivacy: (String, Any) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("🔐 Gizlilik Merkezi", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrivacyChoiceRow("Kim bana mesaj gönderebilir?", privateState.whoCanMessage, listOf("everyone" to "Herkes", "followers" to "Takipçiler", "nobody" to "Kimse")) {
                        onUpdatePrivacy("whoCanMessage", it)
                    }
                    PrivacyChoiceRow("Kim anonim mesaj gönderebilir?", privateState.whoCanAnonMessage, listOf("everyone" to "Herkes", "followers" to "Takipçiler", "nobody" to "Kimse")) {
                        onUpdatePrivacy("whoCanAnonMessage", it)
                    }
                    PrivacyChoiceRow("Profilimi kim görebilir?", privateState.whoCanSeeProfile, listOf("everyone" to "Herkes", "followers" to "Takipçiler")) {
                        onUpdatePrivacy("whoCanSeeProfile", it)
                    }
                    PrivacyChoiceRow("Hikâye gizliliği", privateState.storyPrivacy, listOf("everyone" to "Herkes", "followers" to "Takipçiler", "subscribers" to "Aboneler")) {
                        onUpdatePrivacy("storyPrivacy", it)
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrivacyToggleRow("Online durumumu göster", privateState.showOnlineStatus) { onUpdatePrivacy("showOnlineStatus", it) }
                    PrivacyToggleRow("Okundu bilgisini göster", privateState.showReadReceipts) { onUpdatePrivacy("showReadReceipts", it) }
                    PrivacyToggleRow("Anonim paylaşım varsayılanı", privateState.defaultAnonymous) { onUpdatePrivacy("defaultAnonymous", it) }
                    PrivacyToggleRow("İki aşamalı doğrulama (2FA)", privateState.twoFactorEnabled) { onUpdatePrivacy("twoFactorEnabled", it) }
                }
            }
        }
    }
}

@Composable
private fun PrivacyChoiceRow(
    title: String,
    currentValue: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (key, label) ->
                FilterChip(
                    selected = currentValue == key,
                    onClick = { onSelect(key) },
                    label = { Text(label) }
                )
            }
        }
    }
}

@Composable
private fun PrivacyToggleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = DeepPlumInk, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun HelpCenterSubScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("Yardım & Topluluk Kuralları", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                "🤫 Gerçek Anonimlik" to "Anonim paylaştığın itiraf ve mesajlarda kullanıcı adın, fotoğrafın veya konumun diğer üyelere gösterilmez.",
                "🛡️ Güvenlik & Moderasyon" to "Spam, taciz, dolandırıcılık ve uygunsuz içerikler moderasyon ekibi ve güvenlik kurallarıyla korunur.",
                "💎 Creator Gelirleri & Gems" to "Abonelik, ücretli premium içerik ve bahşiş desteklerinden elde edilen kazançlarını Creator Studio'dan izleyebilirsin.",
                "🔒 Veri & Oturum Güvenliği" to "Tüm verilerin sıfır-güven güvenlik kurallarıyla izole edilir; yalnızca kendi özel ayarlarını görebilirsin."
            ).forEach { (heading, body) ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleMedium, color = DeepPlumInk, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = SoftPlumMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardSubScreen(
    users: List<UserProfile>,
    confessions: List<Confession>,
    reports: List<ModerationReport>,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onResolveReport: (String, String) -> Unit,
    onModerateConfession: (String, String) -> Unit,
    onToggleVerify: (String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        SubPageHeader("🛡️ Yönetici Paneli", onBack)
        if (!isAdmin) {
            Box(Modifier.padding(18.dp)) {
                EmptyProfileTabCard("Bu panel yalnızca doğrulanmış yöneticilere açıktır.")
            }
            return
        }
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Platform Analytics Summary
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("📊 Platform Analitik Özeti", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                        StatPill("Üye", "${users.size}")
                        StatPill("İtiraf", "${confessions.size}")
                        StatPill("Premium", "${users.count { it.premiumActive }}")
                        StatPill("Şikâyet", "${reports.count { it.status == "pending" }}")
                    }
                }
            }

            // Moderation Queue (Reports)
            Text("🚨 Şikâyet & Moderasyon Kuyruğu", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            if (reports.isEmpty()) {
                EmptyProfileTabCard("Bekleyen güvenlik şikâyeti bulunmuyor ✅")
            } else {
                reports.forEach { rep ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${rep.targetType.uppercase()} · ${rep.reason} (${rep.status})", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                            if (rep.details.isNotBlank()) {
                                Text(rep.details, style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                            }
                            if (rep.status == "pending") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onResolveReport(rep.id, "resolved") }, colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)) {
                                        Text("Onayla / Çöz")
                                    }
                                    OutlinedButton(onClick = { onResolveReport(rep.id, "dismissed") }) {
                                        Text("Reddet")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Content Moderation
            Text("📝 Son İçerikler Moderasyonu", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            confessions.take(5).forEach { post ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.title, style = MaterialTheme.typography.titleSmall, color = DeepPlumInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${post.authorName} · ${post.category}", style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                        }
                        OutlinedButton(onClick = { onModerateConfession(post.id, "hidden") }) {
                            Text("Gizle", fontSize = 11.sp)
                        }
                    }
                }
            }

            // User Verification Management
            Text("👤 Kullanıcı Doğrulama", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            users.take(6).forEach { u ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarRing(emoji = u.avatarEmoji, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("@${u.username}", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                            Text("Sv.${u.level} · ${u.rankTitle}", style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                        }
                        Button(
                            onClick = { onToggleVerify(u.userId, !u.verified) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (u.verified) SoftPlumMuted else ElectricViolet)
                        ) {
                            Text(if (u.verified) "Doğrulandı" else "Doğrula", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
