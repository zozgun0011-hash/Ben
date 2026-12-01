package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GizliCatalogs
import com.example.data.UserProfile
import com.example.ui.components.EmojiAndGifPickerSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.GizliGradientButton
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted

@Composable
fun CreateScreen(
    myProfile: UserProfile,
    defaultAnonymous: Boolean,
    initialModeStory: Boolean = false,
    onPublishConfession: (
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
    ) -> Unit,
    onPublishStory: (
        caption: String,
        storyType: String,
        anonymousStory: Boolean,
        bgStyle: String,
        musicLabel: String,
        pollOptionA: String,
        pollOptionB: String
    ) -> Unit
) {
    var modeTab by remember(initialModeStory) { mutableIntStateOf(if (initialModeStory) 1 else 0) }
    var showEmojiGifSheet by remember { mutableStateOf(false) }

    // Confession fields
    var anonymousPost by remember(defaultAnonymous) { mutableStateOf(defaultAnonymous) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Gizli Sırlar") }
    var selectedMood by remember { mutableStateOf("Duygusal" to "🥹") }
    var selectedAge by remember { mutableStateOf("18-24") }
    var hashtagsInput by remember { mutableStateOf("#itiraf #gizlisırlar") }
    var hideLocation by remember { mutableStateOf(true) }
    var commentsEnabled by remember { mutableStateOf(true) }
    var messagesEnabled by remember { mutableStateOf(true) }
    var paidContent by remember { mutableStateOf(false) }
    var priceInput by remember { mutableStateOf("49") }
    var previewTeaser by remember { mutableStateOf("") }
    var mediaTag by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // Story fields
    var storyCaption by remember { mutableStateOf("") }
    var storyType by remember { mutableStateOf("confession") }
    var storyAnon by remember { mutableStateOf(true) }
    var storyBg by remember { mutableStateOf("midnight") }
    var storyMusic by remember { mutableStateOf("🌙 Midnight Lo-Fi · Gizli Mix") }
    var pollA by remember { mutableStateOf("Kesinlikle anlat!") }
    var pollB by remember { mutableStateOf("Sır olarak kalsın 🤫") }

    // Zero-permission Android Photo Picker (Google Play policy compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            mediaTag = "📸 Fotoğraf eklendi"
        }
    }

    if (showEmojiGifSheet) {
        EmojiAndGifPickerSheet(
            onDismiss = { showEmojiGifSheet = false },
            onSelectEmoji = { em ->
                if (modeTab == 0) content += " $em" else storyCaption += " $em"
            },
            onSelectGif = { gif ->
                mediaTag = "GIF: ${gif.emoji} ${gif.label}"
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (modeTab == 0) "Gizli İtiraf Yaz" else "24 Saatlik Hikâye",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepPlumInk
        )

        // Mode switcher: Confession vs Story
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = modeTab == 0,
                onClick = { modeTab = 0 },
                label = { Text("🤫 İtiraf / İçerik") },
                modifier = Modifier.testTag("create_tab_confession")
            )
            FilterChip(
                selected = modeTab == 1,
                onClick = { modeTab = 1 },
                label = { Text("✨ 24s Hikâye") },
                modifier = Modifier.testTag("create_tab_story")
            )
        }

        if (modeTab == 0) {
            // Identity Mode Card (Anonim vs Profilimle)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (anonymousPost) "🤫 Anonim Paylaşım" else "👤 @${myProfile.username} ile Paylaş",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepPlumInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (anonymousPost)
                                "Anonim • Seviye ${myProfile.level} • ${selectedMood.second} şeklinde görünür"
                            else
                                "Gerçek profilin ve rozetlerin görünür",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlumMuted
                        )
                    }
                    Switch(
                        checked = anonymousPost,
                        onCheckedChange = { anonymousPost = it },
                        modifier = Modifier.testTag("anon_switch")
                    )
                }
            }

            // Title & Content
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(140) },
                        label = { Text("Başlık") },
                        placeholder = { Text("Örn: Yıllardır kimseye söyleyemediğim şey...") },
                        shape = RoundedCornerShape(18.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confession_title_input")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it.take(2000) },
                        label = { Text("İtirafın veya Hikâyen") },
                        placeholder = { Text("İçinde tuttuklarını özgürce anlat...") },
                        shape = RoundedCornerShape(18.dp),
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confession_body_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fotoğraf")
                        }
                        OutlinedButton(
                            onClick = { showEmojiGifSheet = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.GifBox, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GIF / Emoji")
                        }
                    }

                    if (selectedPhotoUri != null) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Seçilen fotoğraf",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                    if (mediaTag.isNotBlank()) {
                        Text("Eklenen medya: $mediaTag", style = MaterialTheme.typography.labelMedium, color = ElectricViolet)
                    }
                }
            }

            // Category, Mood, Age Range, Hashtags
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Kategori", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GizliCatalogs.categories) { cat ->
                            val sel = selectedCategory == cat.name
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (sel) ElectricViolet else SoftLilacSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedCategory = cat.name }
                            ) {
                                Text(
                                    text = "${cat.emoji} ${cat.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) Color.White else DeepPlumInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Text("Duygu", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GizliCatalogs.moods) { moodPair ->
                            val sel = selectedMood.first == moodPair.first
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (sel) NeonFuchsia else SoftLilacSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedMood = moodPair }
                            ) {
                                Text(
                                    text = "${moodPair.second} ${moodPair.first}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) Color.White else DeepPlumInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Text("Yaş Aralığı", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GizliCatalogs.ageRanges) { age ->
                            FilterChip(
                                selected = selectedAge == age,
                                onClick = { selectedAge = age },
                                label = { Text(age) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = hashtagsInput,
                        onValueChange = { hashtagsInput = it },
                        label = { Text("Hashtagler") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Paid Content & Privacy Controls
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🔒 Ücretli Premium İçerik", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                            Text("Bulanık önizleme ile Gems kazan", style = MaterialTheme.typography.bodySmall, color = SoftPlumMuted)
                        }
                        Switch(checked = paidContent, onCheckedChange = { paidContent = it })
                    }
                    if (paidContent) {
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("Kilit Açma Ücreti (TL / 💎)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = previewTeaser,
                            onValueChange = { previewTeaser = it.take(240) },
                            label = { Text("Önizleme Cümlesi (Bulanıklaştırma üstünde görünür)") },
                            placeholder = { Text("Bunu yıllardır kimseye anlatamadım...") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Konum bilgisini gizle", style = MaterialTheme.typography.bodyMedium, color = DeepPlumInk)
                        Switch(checked = hideLocation, onCheckedChange = { hideLocation = it })
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Yorumlara izin ver", style = MaterialTheme.typography.bodyMedium, color = DeepPlumInk)
                        Switch(checked = commentsEnabled, onCheckedChange = { commentsEnabled = it })
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Mesaj kabul et", style = MaterialTheme.typography.bodyMedium, color = DeepPlumInk)
                        Switch(checked = messagesEnabled, onCheckedChange = { messagesEnabled = it })
                    }
                }
            }

            GizliGradientButton(
                text = if (anonymousPost) "Anonim Olarak Paylaş 🤫" else "Profilimle Paylaş ✨",
                enabled = title.isNotBlank() && content.isNotBlank(),
                onClick = {
                    val parsedTags = hashtagsInput.split(" ", ",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .map { if (it.startsWith("#")) it else "#$it" }
                        .take(8)
                    val parsedPrice = priceInput.toLongOrNull() ?: 49L
                    onPublishConfession(
                        title,
                        content,
                        previewTeaser,
                        selectedCategory,
                        selectedMood.first,
                        selectedMood.second,
                        selectedAge,
                        parsedTags,
                        anonymousPost,
                        hideLocation,
                        commentsEnabled,
                        messagesEnabled,
                        paidContent,
                        parsedPrice,
                        mediaTag
                    )
                    title = ""
                    content = ""
                    previewTeaser = ""
                    mediaTag = ""
                    selectedPhotoUri = null
                },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "publish_confession_button"
            )
        } else {
            // 24-Hour Story Composer
            val bgPreviewBrush = when (storyBg) {
                "lilac" -> Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFFC084FC)))
                "rose" -> Brush.verticalGradient(listOf(Color(0xFFEC4899), Color(0xFFFB7185)))
                "sunset" -> Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFFFB923C)))
                "royal" -> Brush.verticalGradient(listOf(Color(0xFF3B0764), Color(0xFFF59E0B)))
                else -> Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF6D28D9)))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(bgPreviewBrush)
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (storyAnon) "Anonim Hikâye · 24s" else "@${myProfile.username} · 24s",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = storyCaption.ifBlank { "Hikâye önizlemen burada görünecek..." },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    if (storyMusic.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.2f)) {
                            Text(
                                text = storyMusic,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Anonim Hikâye", style = MaterialTheme.typography.titleSmall, color = DeepPlumInk)
                        Switch(checked = storyAnon, onCheckedChange = { storyAnon = it })
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf(
                                "confession" to "🤫 İtiraf",
                                "poll" to "📊 Anket",
                                "question" to "❓ Soru",
                                "text" to "✍️ Metin"
                            )
                        ) { (type, label) ->
                            FilterChip(
                                selected = storyType == type,
                                onClick = { storyType = type },
                                label = { Text(label) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("midnight", "lilac", "rose", "sunset", "royal")) { bg ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (storyBg == bg) ElectricViolet else SoftLilacSurface,
                                border = BorderStroke(1.dp, LilacBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { storyBg = bg }
                            ) {
                                Text(
                                    text = bg.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (storyBg == bg) Color.White else DeepPlumInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = storyCaption,
                        onValueChange = { storyCaption = it.take(400) },
                        label = { Text("Hikâye Metni / Soru") },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_caption_input")
                    )

                    if (storyType == "poll") {
                        OutlinedTextField(
                            value = pollA,
                            onValueChange = { pollA = it.take(80) },
                            label = { Text("Anket Seçeneği A") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pollB,
                            onValueChange = { pollB = it.take(80) },
                            label = { Text("Anket Seçeneği B") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = storyMusic,
                        onValueChange = { storyMusic = it.take(80) },
                        label = { Text("Müzik Etiketi") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            GizliGradientButton(
                text = "24 Saatlik Hikâyeyi Paylaş ✨",
                enabled = storyCaption.isNotBlank(),
                onClick = {
                    onPublishStory(storyCaption, storyType, storyAnon, storyBg, storyMusic, pollA, pollB)
                    storyCaption = ""
                },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "publish_story_button"
            )
        }
    }
}
