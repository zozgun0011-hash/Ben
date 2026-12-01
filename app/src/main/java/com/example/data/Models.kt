package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "gizli_uye",
    val displayName: String = "Gizli Üye",
    val bio: String = "Söyleyemediklerimi burada paylaşıyorum.",
    val avatarEmoji: String = "💜",
    val photoUrl: String? = null,
    val level: Long = 1L,
    val xp: Long = 0L,
    val rankTitle: String = "Yeni Üye",
    val badges: List<String> = listOf("💜 İlk 1000 Üye"),
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val subscribersCount: Long = 0L,
    val gemsBalance: Long = 250L,
    val totalEarningsTry: Long = 0L,
    val postsCount: Long = 0L,
    val confessionsCount: Long = 0L,
    val storiesCount: Long = 0L,
    val premiumActive: Boolean = false,
    val creatorMode: Boolean = false,
    val subscriptionPriceTry: Long = 99L,
    val profileTheme: String = "purple_dream",
    val verified: Boolean = false,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivateState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val whoCanMessage: String = "everyone",
    val whoCanAnonMessage: String = "everyone",
    val whoCanSeeProfile: String = "everyone",
    val whoCanSeePosts: String = "everyone",
    val whoCanFollow: String = "everyone",
    val showOnlineStatus: Boolean = true,
    val showReadReceipts: Boolean = true,
    val defaultAnonymous: Boolean = true,
    val storyPrivacy: String = "everyone",
    val twoFactorEnabled: Boolean = false,
    val completedQuests: List<String> = emptyList(),
    val savedConfessionIds: List<String> = emptyList(),
    val unlockedConfessionIds: List<String> = emptyList(),
    val subscribedCreatorIds: List<String> = emptyList(),
    val followedUserIds: List<String> = emptyList(),
    val blockedUserIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Confession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "Anonim",
    val authorAvatarEmoji: String = "💜",
    val authorLevel: Long = 1L,
    val authorRank: String = "Yeni Üye",
    val anonymousPost: Boolean = true,
    val title: String = "",
    val content: String = "",
    val previewTeaser: String = "",
    val category: String = "Gizli Sırlar",
    val mood: String = "Duygusal",
    val moodEmoji: String = "🥹",
    val ageRange: String = "18-24",
    val hashtags: List<String> = emptyList(),
    val hideLocation: Boolean = true,
    val commentsEnabled: Boolean = true,
    val messagesEnabled: Boolean = true,
    val paidContent: Boolean = false,
    val priceTry: Long = 0L,
    val mediaTag: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val tipsGemsTotal: Long = 0L,
    val savesCount: Long = 0L,
    val sharesCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConfessionComment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val confessionId: String = "",
    val authorName: String = "Anonim",
    val authorAvatarEmoji: String = "✨",
    val anonymousComment: Boolean = true,
    val text: String = "",
    val moodEmoji: String = "💜",
    val likesCount: Long = 0L,
    val awardedGems: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "Anonim",
    val authorAvatarEmoji: String = "🌙",
    val anonymousStory: Boolean = true,
    val caption: String = "",
    val storyType: String = "text",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotesA: Long = 0L,
    val pollVotesB: Long = 0L,
    val bgStyle: String = "midnight",
    val musicLabel: String = "",
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val senderUid: String = "",
    val recipientUid: String = "",
    val peerName: String = "Gizli Mesaj",
    val peerAvatarEmoji: String = "🤫",
    val channelTab: String = "messages",
    val anonymousThread: Boolean = false,
    val lastMessage: String = "",
    val unreadCount: Long = 0L,
    val pinned: Boolean = false,
    val disappearingMode: Boolean = false,
    val onlineStatus: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val messageType: String = "text",
    val reactionEmoji: String = "",
    val replyPreview: String = "",
    val pinned: Boolean = false,
    val edited: Boolean = false,
    val ephemeralSeconds: Long = 0L,
    val viewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "like",
    val title: String = "",
    val body: String = "",
    val actorName: String = "Gizli",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveRoom(
    @DocumentId val id: String = "",
    val hostUserId: String = "",
    val hostName: String = "",
    val title: String = "",
    val topic: String = "",
    val emoji: String = "🎙️",
    val listenersCount: Long = 1L,
    val status: String = "live",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val targetType: String = "confession",
    val reason: String = "inappropriate",
    val details: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- STATIC PLATFORM CATALOGS ---

data class CategoryItem(val name: String, val emoji: String)
data class EmojiGroup(val title: String, val icon: String, val emojis: List<String>)
data class DailyQuest(val id: String, val title: String, val subtitle: String, val rewardXp: Long, val rewardGems: Long, val emoji: String)
data class RankTier(val minLevel: Int, val title: String, val emoji: String)
data class GifPreset(val id: String, val label: String, val tag: String, val emoji: String)

object GizliCatalogs {
    val slogans = listOf(
        "Söyleyemediklerini burada anlat.",
        "Bir hikâyen varsa, anlat.",
        "Bazen yabancılara anlatmak daha kolaydır.",
        "Gizli kalabilir, paylaşabilirsin.",
        "Söyle. Paylaş. Rahatla.",
        "Hikâyen yalnızca sana ait olmak zorunda değil."
    )

    val feedTabs = listOf(
        "Tümü", "Gizli", "Açık", "Hikâyeler", "Trend", "Yakınımda", "Takip Ettiklerim"
    )

    val categories = listOf(
        CategoryItem("Aşk", "❤️"),
        CategoryItem("Ayrılık", "💔"),
        CategoryItem("Aile", "👨‍👩‍👧"),
        CategoryItem("Okul", "🎓"),
        CategoryItem("İş", "💼"),
        CategoryItem("Para", "💰"),
        CategoryItem("Gizli Sırlar", "🤫"),
        CategoryItem("Duygular", "😔"),
        CategoryItem("Komik Hikâyeler", "😂"),
        CategoryItem("Şaşırtıcı Hikâyeler", "😱"),
        CategoryItem("İlişkiler", "🔥"),
        CategoryItem("Gece İtirafları", "🌙"),
        CategoryItem("Hayat", "🧠"),
        CategoryItem("Sosyal Hayat", "🎭"),
        CategoryItem("Seyahat", "✈️"),
        CategoryItem("Arkadaşlık", "👫")
    )

    val moods = listOf(
        "Sevgi" to "💜",
        "Duygusal" to "🥹",
        "Komik" to "😂",
        "Üzgün" to "😢",
        "Sinirli" to "😡",
        "Trend" to "🔥",
        "Destek" to "👏",
        "Kutlama" to "🎉",
        "Gizemli" to "🤫"
    )

    val ageRanges = listOf("18-24", "25-34", "35-44", "45+", "Gizli")

    val trendingHashtags = listOf(
        "#aşk", "#ayrılık", "#gizlisırlar", "#hayat",
        "#arkadaşlık", "#itiraf", "#geceitirafları", "#ilişkiler"
    )

    val emojiGroups = listOf(
        EmojiGroup("Duygular", "❤️", listOf("❤️", "💘", "💔", "❤️‍🔥", "💓", "💞", "🤍", "🖤")),
        EmojiGroup("Komik", "😂", listOf("😂", "🤣", "😆", "😜", "🤪", "🤭", "🙈", "💀")),
        EmojiGroup("Üzgün", "😢", listOf("😢", "😭", "🥺", "😔", "😞", "🌧️", "🥀", "🫂")),
        EmojiGroup("Sinirli", "😡", listOf("😡", "😤", "🤬", "🙄", "😒", "💢", "⚡", "🔥")),
        EmojiGroup("Trend", "🔥", listOf("🔥", "✨", "🚀", "👑", "💎", "🦋", "🌙", "🪩")),
        EmojiGroup("Sevgi", "💜", listOf("💜", "🩷", "🫶", "🥰", "😍", "😘", "🌸", "💫")),
        EmojiGroup("Duygusal", "🥹", listOf("🥹", "🤍", "🌌", "🕯️", "💭", "📖", "🎶", "🌊")),
        EmojiGroup("Destek", "👏", listOf("👏", "🙌", "💪", "🤝", "🫂", "🌟", "💐", "🫶")),
        EmojiGroup("Kutlama", "🎉", listOf("🎉", "🥳", "🥂", "🎊", "🏆", "🎁", "🎈", "⭐"))
    )

    val gifPresets = listOf(
        GifPreset("gif_mindblown", "Şok Oldum", "şaşkın tepki", "🤯"),
        GifPreset("gif_hug", "Sanal Sarılma", "destek sevgi", "🫂"),
        GifPreset("gif_secret", "Sır Bizde Kalır", "gizli sır", "🤫"),
        GifPreset("gif_fire", "Alev Aldı", "trend ateş", "🔥"),
        GifPreset("gif_cry", "Duygulandım", "duygusal ağla", "🥹"),
        GifPreset("gif_crown", "Kral / Kraliçe", "vip taç", "👑"),
        GifPreset("gif_laugh", "Kahkaha", "komik gülme", "😂"),
        GifPreset("gif_heart", "Mor Kalp Yağmuru", "aşk kalp", "💜")
    )

    val rankTiers = listOf(
        RankTier(1, "Yeni Üye", "🌱"),
        RankTier(5, "Meraklı", "🔍"),
        RankTier(10, "Anlatıcı", "✍️"),
        RankTier(20, "Hikâye Avcısı", "📖"),
        RankTier(30, "Güvenilir Anlatıcı", "🛡️"),
        RankTier(50, "Usta Hikâyeci", "✨"),
        RankTier(75, "Efsane", "🔥"),
        RankTier(100, "Gizli Kraliçe / Kral", "👑")
    )

    val allBadges = listOf(
        "💜 İlk 1000 Üye",
        "🔥 Trend Kullanıcı",
        "👑 VIP",
        "💎 Premium",
        "🏆 Top Creator",
        "💬 Mesaj Ustası",
        "📖 Hikâye Anlatıcısı",
        "🌟 Doğrulanmış",
        "🎯 30 Gün Aktif",
        "💰 Creator",
        "💜 Topluluk Favorisi"
    )

    val dailyQuests = listOf(
        DailyQuest("q_confess", "1 İtiraf Paylaş", "Anonim veya açık bir hikâye anlat", 60, 20, "✍️"),
        DailyQuest("q_story", "3 Hikâye Oku", "24 saatlik topluluk hikâyelerini keşfet", 40, 15, "📖"),
        DailyQuest("q_follow", "5 Kişiyi Takip Et", "Yeni anlatıcılarla bağlan", 50, 25, "🦋"),
        DailyQuest("q_comment", "Yorum Yap", "Bir itirafa destek veya fikir bırak", 45, 15, "💬"),
        DailyQuest("q_anon_msg", "1 Anonim Mesaj Gönder", "Gizli mesaj kutusuyla etkileşime geç", 55, 25, "🤫"),
        DailyQuest("q_support", "1 Creator Destekle", "Gems ile bir üreticiye bahşiş gönder", 80, 40, "💜")
    )

    val avatarEmojis = listOf("💜", "🦋", "🌙", "✨", "🦊", "🌸", "🔮", "👑", "💎", "🎭", "🕊️", "🔥")

    fun computeLevelAndRank(xp: Long): Pair<Long, String> {
        val level = ((xp / 100L) + 1L).coerceIn(1L, 100L)
        val rank = rankTiers.lastOrNull { level >= it.minLevel }?.title ?: "Yeni Üye"
        return level to rank
    }

    fun formatRelativeTime(timestamp: Timestamp?): String {
        if (timestamp == null) return "Az önce"
        val diffSec = ((System.currentTimeMillis() - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60 -> "Az önce"
            diffSec < 3600 -> "${diffSec / 60} dk"
            diffSec < 86400 -> "${diffSec / 3600} sa"
            else -> "${diffSec / 86400} g"
        }
    }
}
