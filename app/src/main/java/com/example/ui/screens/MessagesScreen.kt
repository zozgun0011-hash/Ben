package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.GizliCatalogs
import com.example.data.UserProfile
import com.example.ui.components.AvatarRing
import com.example.ui.components.EmojiAndGifPickerSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.GizliGradientButton
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.LilacBorder
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftLilacSurface
import com.example.ui.theme.SoftPlumMuted

@Composable
fun MessagesScreen(
    myUid: String,
    conversations: List<Conversation>,
    activeConversationId: String?,
    activeMessages: List<ChatMessage>,
    publicUsers: List<UserProfile>,
    onSelectConversation: (String?) -> Unit,
    onStartConversation: (
        targetUid: String,
        peerName: String,
        peerAvatarEmoji: String,
        channelTab: String,
        anonymousThread: Boolean,
        initialMessage: String
    ) -> Unit,
    onSendMessage: (Conversation, text: String, type: String, replyPreview: String, ephemeralSec: Long) -> Unit,
    onReactMessage: (conversationId: String, messageId: String, emoji: String) -> Unit,
    onPinMessage: (conversationId: String, messageId: String, pinned: Boolean) -> Unit,
    onEditMessage: (conversationId: String, messageId: String, newText: String) -> Unit,
    onDeleteMessage: (conversationId: String, messageId: String) -> Unit,
    onMarkSnapViewed: (conversationId: String, messageId: String) -> Unit,
    onToggleDisappearing: (conversationId: String, enabled: Boolean) -> Unit
) {
    val activeConversation = conversations.firstOrNull { it.id == activeConversationId }

    if (activeConversation != null) {
        BackHandler { onSelectConversation(null) }
        ChatDetailView(
            myUid = myUid,
            conversation = activeConversation,
            messages = activeMessages,
            onBack = { onSelectConversation(null) },
            onSend = { text, type, reply, eph ->
                onSendMessage(activeConversation, text, type, reply, eph)
            },
            onReact = { msgId, emoji -> onReactMessage(activeConversation.id, msgId, emoji) },
            onPin = { msgId, pin -> onPinMessage(activeConversation.id, msgId, pin) },
            onEdit = { msgId, txt -> onEditMessage(activeConversation.id, msgId, txt) },
            onDelete = { msgId -> onDeleteMessage(activeConversation.id, msgId) },
            onMarkSnapViewed = { msgId -> onMarkSnapViewed(activeConversation.id, msgId) },
            onToggleDisappearing = { enabled -> onToggleDisappearing(activeConversation.id, enabled) }
        )
        return
    }

    val tabs = listOf(
        "messages" to "Mesajlar",
        "anonymous" to "Anonim",
        "requests" to "İstekler",
        "vip" to "VIP",
        "archive" to "Arşiv"
    )
    var selectedTab by remember { mutableStateOf("messages") }
    var showAnonComposer by remember { mutableStateOf(false) }

    val filteredThreads = remember(conversations, selectedTab) {
        if (selectedTab == "messages") {
            conversations.filter { it.channelTab == "messages" || !it.anonymousThread }
        } else {
            conversations.filter { it.channelTab == selectedTab }
        }
    }

    if (showAnonComposer) {
        var anonText by remember { mutableStateOf("") }
        var targetName by remember { mutableStateOf("Gizli Kutu") }
        var targetUid by remember { mutableStateOf(myUid) }
        AlertDialog(
            onDismissRequest = { showAnonComposer = false },
            title = { Text("🤫 Anonim Mesaj Gönder", color = DeepPlumInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Kimliğin karşı tarafa gösterilmez. Güvenli anonim sohbet başlat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftPlumMuted
                    )
                    if (publicUsers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(publicUsers.take(6)) { u ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (targetUid == u.userId) ElectricViolet else SoftLilacSurface,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            targetUid = u.userId
                                            targetName = "@${u.username}"
                                        }
                                ) {
                                    Text(
                                        text = "${u.avatarEmoji} @${u.username}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (targetUid == u.userId) Color.White else DeepPlumInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = anonText,
                        onValueChange = { anonText = it.take(300) },
                        label = { Text("Anonim mesajın") },
                        placeholder = { Text("Sana söyleyemediğim bir şey var...") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (anonText.isNotBlank()) {
                            onStartConversation(
                                targetUid,
                                "Anonim · $targetName",
                                "🤫",
                                "anonymous",
                                true,
                                anonText
                            )
                            showAnonComposer = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                ) { Text("Gönder") }
            },
            dismissButton = {
                TextButton(onClick = { showAnonComposer = false }) { Text("İptal") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("messages_inbox_list"),
        contentPadding = PaddingValues(top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text("Mesajlar", style = MaterialTheme.typography.headlineLarge, color = DeepPlumInk)
                Text(
                    text = "Anlık sohbet, anonim mesaj kutusu ve kaybolan fotoğraflar",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPlumMuted
                )
                Spacer(Modifier.height(12.dp))
                GizliGradientButton(
                    text = "🤫 Bana / Birine Anonim Mesaj Gönder",
                    onClick = { showAnonComposer = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "start_anon_message_btn"
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { (key, label) ->
                    val sel = selectedTab == key
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (sel) ElectricViolet else Color.White,
                        border = BorderStroke(1.dp, if (sel) ElectricViolet else LilacBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedTab = key }
                            .testTag("msg_tab_$key")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) Color.White else DeepPlumInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredThreads.isEmpty()) {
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
                        Text("💌", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Bu kutuda henüz mesaj yok", style = MaterialTheme.typography.titleMedium, color = DeepPlumInk)
                        Text(
                            "Yeni bir anonim mesaj başlat veya akıştaki bir itiraf sahibine yaz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlumMuted
                        )
                    }
                }
            }
        } else {
            items(filteredThreads, key = { it.id }) { thread ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clickable { onSelectConversation(thread.id) }
                        .testTag("conversation_row_${thread.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AvatarRing(emoji = thread.peerAvatarEmoji, size = 50.dp, isAnonymous = thread.anonymousThread)
                            if (thread.onlineStatus) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldLive)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = thread.peerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepPlumInk,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (thread.anonymousThread) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEDE9FE)) {
                                        Text(
                                            "Anonim",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricViolet,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = thread.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftPlumMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = GizliCatalogs.formatRelativeTime(thread.updatedAt ?: thread.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPlumMuted
                            )
                            if (thread.disappearingMode) {
                                Text("⏳", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatDetailView(
    myUid: String,
    conversation: Conversation,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onSend: (text: String, type: String, replyPreview: String, ephemeralSec: Long) -> Unit,
    onReact: (messageId: String, emoji: String) -> Unit,
    onPin: (messageId: String, pinned: Boolean) -> Unit,
    onEdit: (messageId: String, newText: String) -> Unit,
    onDelete: (messageId: String) -> Unit,
    onMarkSnapViewed: (messageId: String) -> Unit,
    onToggleDisappearing: (Boolean) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var replyPreview by remember { mutableStateOf("") }
    var showEmojiGif by remember { mutableStateOf(false) }
    var showSnapOptions by remember { mutableStateOf(false) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }

    val snapPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            showSnapOptions = true
        }
    }

    if (showEmojiGif) {
        EmojiAndGifPickerSheet(
            onDismiss = { showEmojiGif = false },
            onSelectEmoji = { em -> inputText += em },
            onSelectGif = { gif ->
                onSend("GIF: ${gif.emoji} ${gif.label}", "gif", replyPreview, 0L)
                replyPreview = ""
            }
        )
    }

    if (showSnapOptions) {
        AlertDialog(
            onDismissRequest = { showSnapOptions = false },
            title = { Text("📸 Anlık Fotoğraf Gönder", color = DeepPlumInk) },
            text = { Text("Görüntüleme modunu seç. Ekran görüntüsü alındığında karşı tarafa güvenlik bildirimi iletilir.") },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            onSend("🔒 Anlık Fotoğraf (Tek Görüntüleme)", "snap_once", replyPreview, 1L)
                            showSnapOptions = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonFuchsia)
                    ) { Text("1x Tek Görüntüleme") }
                    Button(
                        onClick = {
                            onSend("⏱️ Anlık Fotoğraf (3 Saniye)", "snap_3s", replyPreview, 3L)
                            showSnapOptions = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                    ) { Text("3 Saniye Görüntüleme") }
                    TextButton(
                        onClick = {
                            onSend("📷 Fotoğraf paylaşıldı", "text", replyPreview, 0L)
                            showSnapOptions = false
                        }
                    ) { Text("Normal Gönderim") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSnapOptions = false }) { Text("Vazgeç") }
            }
        )
    }

    if (editingMessage != null) {
        var editedDraft by remember(editingMessage) { mutableStateOf(editingMessage!!.text) }
        AlertDialog(
            onDismissRequest = { editingMessage = null },
            title = { Text("Mesajı Düzenle") },
            text = {
                OutlinedTextField(value = editedDraft, onValueChange = { editedDraft = it })
            },
            confirmButton = {
                Button(onClick = {
                    onEdit(editingMessage!!.id, editedDraft)
                    editingMessage = null
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) { Text("İptal") }
            }
        )
    }

    val pinnedMessage = messages.lastOrNull { it.pinned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp)
    ) {
        // Chat Header
        Surface(
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = DeepPlumInk)
                }
                AvatarRing(emoji = conversation.peerAvatarEmoji, size = 40.dp, isAnonymous = conversation.anonymousThread)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = conversation.peerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepPlumInk,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (conversation.onlineStatus) "● Çevrimiçi · Güvenli sohbet" else "Son görülme az önce",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive
                    )
                }
                IconButton(
                    onClick = { onToggleDisappearing(!conversation.disappearingMode) },
                    modifier = Modifier.testTag("toggle_disappearing_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = "Kaybolan Mesajlar",
                        tint = if (conversation.disappearingMode) NeonFuchsia else SoftPlumMuted
                    )
                }
            }
        }

        if (pinnedMessage != null) {
            Surface(color = Color(0xFFEDE9FE), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PushPin, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Sabitlendi: ${pinnedMessage.text}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepPlumInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Message list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderUid == myUid
                var menuOpen by remember { mutableStateOf(false) }
                val isSnap = msg.messageType == "snap_once" || msg.messageType == "snap_3s"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = if (isMine) 20.dp else 6.dp,
                                bottomEnd = if (isMine) 6.dp else 20.dp
                            ),
                            color = if (isMine) ElectricViolet else Color.White,
                            border = if (isMine) null else BorderStroke(1.dp, LilacBorder),
                            modifier = Modifier
                                .clickable {
                                    if (isSnap && !msg.viewed) {
                                        onMarkSnapViewed(msg.id)
                                    } else {
                                        menuOpen = true
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                if (msg.replyPreview.isNotBlank()) {
                                    Text(
                                        text = "↪ ${msg.replyPreview}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.78f) else ElectricViolet,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                }

                                val displayText = if (isSnap && msg.viewed) {
                                    "💨 Anlık fotoğraf görüntülendi ve silindi"
                                } else {
                                    msg.text
                                }

                                Text(
                                    text = displayText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) Color.White else DeepPlumInk
                                )

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (msg.reactionEmoji.isNotBlank()) {
                                        Text(msg.reactionEmoji, fontSize = 13.sp)
                                    }
                                    if (msg.edited) {
                                        Text(
                                            "düzenlendi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) Color.White.copy(alpha = 0.7f) else SoftPlumMuted
                                        )
                                    }
                                    Text(
                                        text = GizliCatalogs.formatRelativeTime(msg.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.75f) else SoftPlumMuted
                                    )
                                    if (isMine) {
                                        Icon(
                                            imageVector = Icons.Filled.DoneAll,
                                            contentDescription = "Görüldü",
                                            tint = Color(0xFFFBCFE8),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("💜 Tepki Ver") },
                                onClick = {
                                    onReact(msg.id, "💜")
                                    menuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("↪ Yanıtla") },
                                onClick = {
                                    replyPreview = msg.text.take(60)
                                    menuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (msg.pinned) "📌 Sabitlemeyi Kaldır" else "📌 Mesajı Sabitle") },
                                onClick = {
                                    onPin(msg.id, !msg.pinned)
                                    menuOpen = false
                                }
                            )
                            if (isMine) {
                                DropdownMenuItem(
                                    text = { Text("✏️ Düzenle") },
                                    onClick = {
                                        editingMessage = msg
                                        menuOpen = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🗑️ Sil") },
                                    leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                    onClick = {
                                        onDelete(msg.id)
                                        menuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reply bar
        if (replyPreview.isNotBlank()) {
            Surface(color = SoftLilacSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Yanıtlanıyor: $replyPreview", style = MaterialTheme.typography.labelSmall, color = ElectricViolet, modifier = Modifier.weight(1f))
                    TextButton(onClick = { replyPreview = "" }) { Text("Kapat") }
                }
            }
        }

        // Rich Input Bar (Camera Snap, Emoji/GIF, Voice note, Send)
        Surface(color = Color.White, shadowElevation = 6.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        snapPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("chat_snap_camera_btn")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Anlık Fotoğraf", tint = NeonFuchsia)
                }
                IconButton(onClick = { showEmojiGif = true }, modifier = Modifier.testTag("chat_emoji_gif_btn")) {
                    Icon(Icons.Filled.EmojiEmotions, contentDescription = "Emoji ve GIF", tint = ElectricViolet)
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(if (conversation.anonymousThread) "Anonim mesaj yaz..." else "Mesaj yaz...") },
                    shape = RoundedCornerShape(22.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                Spacer(Modifier.width(6.dp))
                if (inputText.isBlank()) {
                    IconButton(
                        onClick = {
                            onSend("🎙️ Sesli Mesaj (0:08)", "voice", replyPreview, 0L)
                            replyPreview = ""
                        },
                        modifier = Modifier.testTag("chat_voice_btn")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = "Sesli Mesaj", tint = ElectricViolet)
                    }
                } else {
                    IconButton(
                        onClick = {
                            val type = if (conversation.anonymousThread) "anon" else "text"
                            val eph = if (conversation.disappearingMode) 10L else 0L
                            onSend(inputText, type, replyPreview, eph)
                            inputText = ""
                            replyPreview = ""
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GizliBrushes.primaryNeon)
                            .testTag("chat_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = Color.White)
                    }
                }
            }
        }
    }
}
