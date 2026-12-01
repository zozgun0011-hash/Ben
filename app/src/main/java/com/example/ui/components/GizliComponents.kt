package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Confession
import com.example.data.ConfessionComment
import com.example.data.GifPreset
import com.example.data.GizliCatalogs
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FrostWhiteCard
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted

@Composable
fun GizliGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = GizliBrushes.primaryNeon,
    enabled: Boolean = true,
    testTagName: String = "gradient_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(if (enabled) 10.dp else 0.dp, RoundedCornerShape(26.dp), ambientColor = ElectricViolet, spotColor = NeonFuchsia)
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) brush else Brush.horizontalGradient(listOf(Color(0xFFD1C4E9), Color(0xFFD1C4E9))))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    borderColor: Color = LilacBorder,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(cornerRadius), ambientColor = ElectricViolet.copy(alpha = 0.12f), spotColor = NeonFuchsia.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(cornerRadius),
        color = FrostWhiteCard.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun AvatarRing(
    emoji: String,
    size: Dp = 46.dp,
    hasRing: Boolean = true,
    isAnonymous: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (hasRing) Modifier.border(2.5.dp, if (isAnonymous) GizliBrushes.anonBadge else GizliBrushes.storyRing, CircleShape)
                else Modifier
            )
            .padding(3.dp)
            .clip(CircleShape)
            .background(if (isAnonymous) Color(0xFF2D1154) else SoftLilacSurface),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji.ifBlank { "💜" }, fontSize = (size.value * 0.44f).sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfessionCard(
    confession: Confession,
    isSaved: Boolean,
    isUnlocked: Boolean,
    isOwnPost: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onTip: () -> Unit,
    onMessage: () -> Unit,
    onUnlock: () -> Unit,
    onReport: () -> Unit
) {
    var localLiked by remember(confession.id) { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (localLiked) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale"
    )
    val locked = confession.paidContent && !isUnlocked && !isOwnPost

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("confession_card_${confession.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarRing(
                    emoji = confession.authorAvatarEmoji,
                    size = 46.dp,
                    isAnonymous = confession.anonymousPost
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (confession.anonymousPost) "Anonim" else confession.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepPlumInk,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!confession.anonymousPost) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Doğrulanmış",
                                tint = ElectricViolet,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (confession.anonymousPost) Color(0xFFEDE9FE) else Color(0xFFFCE7F3)
                        ) {
                            Text(
                                text = "Sv.${confession.authorLevel} • ${confession.moodEmoji}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${confession.authorRank} · ${GizliCatalogs.formatRelativeTime(confession.createdAt)} · ${confession.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftPlumMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onReport,
                    modifier = Modifier.testTag("report_post_${confession.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = "Şikâyet Et",
                        tint = SoftPlumMuted.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Title + Paid badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (confession.paidContent) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF3B0764)
                    ) {
                        Text(
                            text = "🔒 Premium • ${confession.priceTry} TL",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = confession.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPlumInk,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            // Body or Blurred Paid Content Preview
            if (locked) {
                Text(
                    text = "«\"${confession.previewTeaser.ifBlank { confession.content.take(70) + "..." }}\"»",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ElectricViolet,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFEDE9FE), Color(0xFFFCE7F3))
                            )
                        )
                        .border(1.dp, ElectricViolet.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = confession.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepPlumInk.copy(alpha = 0.45f),
                        maxLines = 3,
                        modifier = Modifier.blur(10.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Kilitli Premium İçerik",
                            tint = ElectricViolet,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "🔒 Premium İçerik",
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepPlumInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Devamını görmek için kilidi aç",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlumMuted
                        )
                        Spacer(Modifier.height(10.dp))
                        GizliGradientButton(
                            text = "Kilidi Aç • ${confession.priceTry} 💎",
                            onClick = onUnlock,
                            testTagName = "unlock_confession_${confession.id}"
                        )
                    }
                }
            } else {
                Text(
                    text = confession.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DeepPlumInk.copy(alpha = 0.92f)
                )
            }

            if (confession.mediaTag.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftLilacSurface
                ) {
                    Text(
                        text = "✨ ${confession.mediaTag}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricViolet,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (confession.hashtags.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    confession.hashtags.forEach { tag ->
                        Text(
                            text = if (tag.startsWith("#")) tag else "#$tag",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonFuchsia,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Quick emoji reactions strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("💜", "🥹", "🔥", "😂", "👏").forEach { emoji ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftLilacSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                localLiked = true
                                onLike()
                            }
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (confession.tipsGemsTotal > 0L) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = "💎 ${confession.tipsGemsTotal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            localLiked = true
                            onLike()
                        },
                        modifier = Modifier.testTag("like_btn_${confession.id}")
                    ) {
                        Icon(
                            imageVector = if (localLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Beğen",
                            tint = if (localLiked) NeonFuchsia else DeepPlumInk,
                            modifier = Modifier.scale(heartScale)
                        )
                    }
                    Text("${confession.likesCount}", style = MaterialTheme.typography.labelMedium, color = DeepPlumInk)

                    if (confession.commentsEnabled) {
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = onComment,
                            modifier = Modifier.testTag("comment_btn_${confession.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubbleOutline,
                                contentDescription = "Yorumlar",
                                tint = DeepPlumInk
                            )
                        }
                        Text("${confession.commentsCount}", style = MaterialTheme.typography.labelMedium, color = DeepPlumInk)
                    }

                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_btn_${confession.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Paylaş",
                            tint = DeepPlumInk
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFEDE9FE),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onTip)
                            .testTag("tip_btn_${confession.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolunteerActivism,
                                contentDescription = "Destekle",
                                tint = ElectricViolet,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Destekle", style = MaterialTheme.typography.labelSmall, color = ElectricViolet, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (confession.messagesEnabled) {
                        IconButton(
                            onClick = onMessage,
                            modifier = Modifier.testTag("message_author_${confession.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Mesaj Gönder",
                                tint = ElectricViolet
                            )
                        }
                    }

                    IconButton(
                        onClick = onSave,
                        modifier = Modifier.testTag("save_btn_${confession.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Kaydet",
                            tint = if (isSaved) ElectricViolet else DeepPlumInk
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipSupportSheet(
    targetName: String,
    gemsBalance: Long,
    onDismiss: () -> Unit,
    onSendTip: (Long) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = FrostWhiteCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 12.dp)
        ) {
            Text(
                text = "💜 $targetName Destekle",
                style = MaterialTheme.typography.headlineMedium,
                color = DeepPlumInk
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Mevcut bakiyen: $gemsBalance 💎 Gems",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftPlumMuted
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(10L, 50L, 100L, 500L).forEach { amount ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftLilacSurface,
                        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSendTip(amount)
                                onDismiss()
                            }
                            .testTag("tip_amount_$amount")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("💜", fontSize = 20.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$amount",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricViolet,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Gems", style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    confession: Confession,
    comments: List<ConfessionComment>,
    onDismiss: () -> Unit,
    onPostComment: (text: String, anonymous: Boolean, moodEmoji: String) -> Unit,
    onLikeComment: (String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    var postAnon by remember { mutableStateOf(true) }
    var selectedEmoji by remember { mutableStateOf("💜") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = FrostWhiteCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Yorumlar (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                color = DeepPlumInk
            )
            Text(
                text = confession.title,
                style = MaterialTheme.typography.bodySmall,
                color = SoftPlumMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "İlk destekleyici yorumu sen bırak ✨",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftPlumMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftLilacSurface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                AvatarRing(emoji = comment.authorAvatarEmoji, size = 34.dp, isAnonymous = comment.anonymousComment)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (comment.anonymousComment) "Anonim" else comment.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepPlumInk
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = GizliCatalogs.formatRelativeTime(comment.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftPlumMuted
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepPlumInk
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(onClick = { onLikeComment(comment.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.FavoriteBorder,
                                            contentDescription = "Yorumu Beğen",
                                            tint = NeonFuchsia,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text("${comment.likesCount}", style = MaterialTheme.typography.labelSmall, color = SoftPlumMuted)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Anonim yorum", style = MaterialTheme.typography.labelMedium, color = DeepPlumInk)
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = postAnon, onCheckedChange = { postAnon = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("💜", "🥹", "🔥", "👏", "😂").forEach { em ->
                        Text(
                            text = em,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selectedEmoji == em) Color(0xFFEDE9FE) else Color.Transparent)
                                .clickable { selectedEmoji = em }
                                .padding(6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Yorumunu veya desteğini yaz...") },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onPostComment(commentText, postAnon, selectedEmoji)
                            commentText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GizliBrushes.primaryNeon)
                        .testTag("send_comment_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Gönder",
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiAndGifPickerSheet(
    onDismiss: () -> Unit,
    onSelectEmoji: (String) -> Unit,
    onSelectGif: (GifPreset) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Emoji, 1 = GIF
    var gifQuery by remember { mutableStateOf("") }
    var selectedGroupIdx by remember { mutableStateOf(0) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FrostWhiteCard) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    label = { Text("😊 Emojiler") }
                )
                FilterChip(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    label = { Text("✨ GIF Ara") }
                )
            }
            Spacer(Modifier.height(10.dp))

            if (activeTab == 0) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GizliCatalogs.emojiGroups.indices.toList()) { idx ->
                        val grp = GizliCatalogs.emojiGroups[idx]
                        FilterChip(
                            selected = selectedGroupIdx == idx,
                            onClick = { selectedGroupIdx = idx },
                            label = { Text("${grp.icon} ${grp.title}") }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                val emojis = GizliCatalogs.emojiGroups[selectedGroupIdx].emojis
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 28.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onSelectEmoji(emoji)
                                    onDismiss()
                                }
                                .padding(6.dp)
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = gifQuery,
                    onValueChange = { gifQuery = it },
                    placeholder = { Text("GIF ara…") },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                val filteredGifs = GizliCatalogs.gifPresets.filter {
                    gifQuery.isBlank() ||
                        it.label.contains(gifQuery, ignoreCase = true) ||
                        it.tag.contains(gifQuery, ignoreCase = true)
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filteredGifs) { gif ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftLilacSurface,
                            border = BorderStroke(1.dp, LilacBorder),
                            modifier = Modifier
                                .width(126.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onSelectGif(gif)
                                    onDismiss()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(gif.emoji, fontSize = 32.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = gif.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepPlumInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("GIF", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBottomSheet(
    targetId: String,
    targetType: String,
    onDismiss: () -> Unit,
    onSubmitReport: (reason: String, details: String) -> Unit
) {
    val reasons = listOf(
        "spam" to "Spam / Bot İçerik",
        "harassment" to "Taciz veya Zorbalık",
        "fraud" to "Dolandırıcılık",
        "inappropriate" to "Uygunsuz İçerik",
        "underage" to "Yaş Sınırı İhlali"
    )
    var selectedReason by remember { mutableStateOf("inappropriate") }
    var details by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FrostWhiteCard) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text("🛡️ Güvenlik Şikâyeti", style = MaterialTheme.typography.titleLarge, color = DeepPlumInk)
            Text(
                text = "Topluluk kurallarını ihlal eden içerikleri incelemek için bildir.",
                style = MaterialTheme.typography.bodySmall,
                color = SoftPlumMuted
            )
            Spacer(Modifier.height(12.dp))
            reasons.forEach { (key, label) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedReason == key) Color(0xFFEDE9FE) else SoftLilacSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedReason = key }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedReason == key) ElectricViolet else DeepPlumInk,
                        fontWeight = if (selectedReason == key) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                placeholder = { Text("Ek açıklama (isteğe bağlı)...") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Vazgeç")
                }
                Button(
                    onClick = {
                        onSubmitReport(selectedReason, details)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Bildir")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun RankChip(level: Long, rankTitle: String, verified: Boolean = false, premium: Boolean = false) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFEDE9FE)) {
            Text(
                text = "Seviye $level · $rankTitle",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricViolet,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        if (premium) {
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFEF3C7)) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Star, contentDescription = "VIP", tint = GoldCrown, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("VIP", style = MaterialTheme.typography.labelSmall, color = Color(0xFF92400E), fontWeight = FontWeight.Bold)
                }
            }
        }
        if (verified) {
            Icon(Icons.Filled.Verified, contentDescription = "Doğrulanmış", tint = ElectricViolet, modifier = Modifier.size(18.dp))
        }
    }
}
