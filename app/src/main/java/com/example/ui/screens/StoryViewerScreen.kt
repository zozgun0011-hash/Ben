package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GizliCatalogs
import com.example.data.StoryItem
import com.example.ui.components.AvatarRing
import com.example.ui.theme.NeonFuchsia

@Composable
fun StoryViewerScreen(
    story: StoryItem,
    onClose: () -> Unit,
    onVoteA: () -> Unit,
    onVoteB: () -> Unit,
    onLike: () -> Unit
) {
    BackHandler(onBack = onClose)
    var voted by remember(story.id) { mutableStateOf(false) }
    var liked by remember(story.id) { mutableStateOf(false) }

    val bgBrush = when (story.bgStyle) {
        "lilac" -> Brush.verticalGradient(listOf(Color(0xFF5B21B6), Color(0xFFC084FC), Color(0xFFF472B6)))
        "rose" -> Brush.verticalGradient(listOf(Color(0xFF9D174D), Color(0xFFEC4899), Color(0xFFFB7185)))
        "sunset" -> Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFFEC4899), Color(0xFFFB923C)))
        "royal" -> Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF6D28D9), Color(0xFFF59E0B)))
        else -> Brush.verticalGradient(listOf(Color(0xBB120822), Color(0xCC4C1D95)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF120822))
            .testTag("story_viewer_screen")
    ) {
        if (story.bgStyle == "midnight") {
            Image(
                painter = painterResource(id = R.drawable.img_story_midnight_1796133383925),
                contentDescription = "Gece hikâye arka planı",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Progress & Author Header
            Column {
                LinearProgressIndicator(
                    progress = { 0.72f },
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarRing(emoji = story.authorAvatarEmoji, size = 42.dp, isAnonymous = story.anonymousStory)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (story.anonymousStory) "Anonim Hikâye" else story.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${GizliCatalogs.formatRelativeTime(story.createdAt)} · 24s Hikâye",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_story_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            // Center Content & Poll
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = story.caption,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp)
                    )
                }

                if (story.storyType == "poll" && story.pollOptionA.isNotBlank() && story.pollOptionB.isNotBlank()) {
                    Spacer(Modifier.height(20.dp))
                    val total = (story.pollVotesA + story.pollVotesB).coerceAtLeast(1L)
                    val pctA = ((story.pollVotesA * 100) / total).toInt()
                    val pctB = ((story.pollVotesB * 100) / total).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    if (!voted) {
                                        voted = true
                                        onVoteA()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(story.pollOptionA, color = Color(0xFF23113A), fontWeight = FontWeight.Bold)
                                Text(if (voted) "%$pctA" else "Oy ver", color = Color(0xFF7C3AED), fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    if (!voted) {
                                        voted = true
                                        onVoteB()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(story.pollOptionB, color = Color(0xFF23113A), fontWeight = FontWeight.Bold)
                                Text(if (voted) "%$pctB" else "Oy ver", color = NeonFuchsia, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (story.musicLabel.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.Black.copy(alpha = 0.35f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(story.musicLabel, style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }

            // Bottom Stats & Heart Reaction
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${story.viewsCount} görüntülenme", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }

                Surface(
                    shape = CircleShape,
                    color = if (liked) NeonFuchsia else Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable {
                            liked = true
                            onLike()
                        }
                        .testTag("story_like_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Hikâyeyi Beğen", tint = Color.White)
                    }
                }
            }
        }
    }
}
