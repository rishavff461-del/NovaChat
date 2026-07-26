package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ChatEntity
import com.example.data.model.ChatWallpaper
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.ui.components.AttachmentPickerSheet
import com.example.ui.components.AvatarView
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.VoiceNotePlayerWidget
import com.example.ui.components.VoiceNoteRecorderBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chat: ChatEntity?,
    messages: List<MessageEntity>,
    replyTarget: MessageEntity?,
    onBackClick: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendMedia: (uri: String, type: MessageType, text: String, durationMs: Long) -> Unit,
    onSetReplyTarget: (MessageEntity?) -> Unit,
    onAddReaction: (messageId: String, reaction: String) -> Unit,
    onToggleStar: (MessageEntity) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSetWallpaper: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var textInput by remember { mutableStateOf("") }
    var isRecordingVoiceNote by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showChatSearch by remember { mutableStateOf(false) }
    var searchFilter by remember { mutableStateOf("") }
    var showWallpaperMenu by remember { mutableStateOf(false) }
    var selectedMessageForMenu by remember { mutableStateOf<MessageEntity?>(null) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val displayMessages = if (searchFilter.isBlank()) messages
    else messages.filter { it.text.contains(searchFilter, ignoreCase = true) }

    val backgroundBrush = getWallpaperBrush(chat?.wallpaper ?: "DEFAULT")

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AvatarView(
                            name = chat?.title ?: "Chat",
                            avatarUri = chat?.avatarUri ?: "",
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = chat?.title ?: "Chat",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Active • Offline Storage",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showChatSearch = !showChatSearch }) {
                        Icon(Icons.Default.Search, contentDescription = "Search inside chat")
                    }
                    Box {
                        IconButton(onClick = { showWallpaperMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Chat settings")
                        }

                        DropdownMenu(
                            expanded = showWallpaperMenu,
                            onDismissRequest = { showWallpaperMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export Chat (.txt)") },
                                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                onClick = {
                                    showWallpaperMenu = false
                                    Toast.makeText(context, "Exported chat history to local storage", Toast.LENGTH_SHORT).show()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Change Wallpaper") },
                                leadingIcon = { Icon(Icons.Default.EmojiEmotions, contentDescription = null) },
                                onClick = {
                                    showWallpaperMenu = false
                                    onSetWallpaper("NEON_GRID")
                                    Toast.makeText(context, "Updated wallpaper preset!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(backgroundBrush)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // In-Chat Search Bar if active
                AnimatedVisibility(visible = showChatSearch) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchFilter,
                                onValueChange = { searchFilter = it },
                                placeholder = { Text("Filter messages...") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                showChatSearch = false
                                searchFilter = ""
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search")
                            }
                        }
                    }
                }

                // Messages List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayMessages, key = { it.id }) { msg ->
                        MessageBubbleItem(
                            message = msg,
                            onLongClick = { selectedMessageForMenu = msg },
                            onReaction = { reaction -> onAddReaction(msg.id, reaction) }
                        )
                    }
                }

                // Reply Target Preview Box
                if (replyTarget != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Reply,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Replying to ${replyTarget.senderName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = replyTarget.text,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { onSetReplyTarget(null) }) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel reply")
                            }
                        }
                    }
                }

                // Voice Note Recorder Bar or Normal Input Bar
                if (isRecordingVoiceNote) {
                    VoiceNoteRecorderBar(
                        onSendVoiceNote = { durationMs ->
                            isRecordingVoiceNote = false
                            onSendMedia("", MessageType.VOICE_NOTE, "", durationMs)
                        },
                        onCancel = { isRecordingVoiceNote = false },
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    ChatInputBar(
                        text = textInput,
                        onTextChanged = { textInput = it },
                        onSendMessage = {
                            onSendMessage(textInput)
                            textInput = ""
                        },
                        onOpenEmoji = { showEmojiPicker = true },
                        onOpenAttachment = { showAttachmentSheet = true },
                        onStartVoiceNote = { isRecordingVoiceNote = true }
                    )
                }
            }

            // Bottom Sheets & Modals
            if (showAttachmentSheet) {
                AttachmentPickerSheet(
                    onDismiss = { showAttachmentSheet = false },
                    onOptionSelected = { type ->
                        when (type) {
                            MessageType.IMAGE -> onSendMedia("sample_photo.jpg", MessageType.IMAGE, "Photo Attachment", 0)
                            MessageType.VIDEO -> onSendMedia("sample_video.mp4", MessageType.VIDEO, "Video Attachment", 0)
                            MessageType.AUDIO -> onSendMedia("sample_audio.mp3", MessageType.AUDIO, "Audio File", 0)
                            MessageType.DOCUMENT -> onSendMedia("sample_document.pdf", MessageType.DOCUMENT, "PDF Document", 0)
                            else -> {}
                        }
                    }
                )
            }

            if (showEmojiPicker) {
                EmojiPickerSheet(
                    onDismiss = { showEmojiPicker = false },
                    onEmojiSelected = { emoji -> textInput += emoji }
                )
            }

            // Context Menu Dialog for selected message
            selectedMessageForMenu?.let { msg ->
                MessageActionMenuDialog(
                    message = msg,
                    onDismiss = { selectedMessageForMenu = null },
                    onReply = {
                        onSetReplyTarget(msg)
                        selectedMessageForMenu = null
                    },
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(msg.text))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        selectedMessageForMenu = null
                    },
                    onToggleStar = {
                        onToggleStar(msg)
                        selectedMessageForMenu = null
                    },
                    onDelete = {
                        onDeleteMessage(msg.id)
                        selectedMessageForMenu = null
                    },
                    onReaction = { reaction ->
                        onAddReaction(msg.id, reaction)
                        selectedMessageForMenu = null
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubbleItem(
    message: MessageEntity,
    onLongClick: () -> Unit,
    onReaction: (String) -> Unit
) {
    val isMe = message.senderId == "me"
    val bubbleAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart

    val bubbleShape = if (isMe) {
        RoundedCornerShape(topStart = 22.dp, topEnd = 6.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    }

    val bubbleBrush = if (isMe) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary
            )
        )
    } else null

    val cardColor = if (isMe) Color.Unspecified else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = bubbleAlignment
    ) {
        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Surface(
                shape = bubbleShape,
                color = cardColor,
                border = if (!isMe) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .clip(bubbleShape)
                    .then(
                        if (isMe) Modifier.background(bubbleBrush!!) else Modifier
                    )
                    .combinedClickable(
                        onClick = {},
                        onLongClick = onLongClick
                    )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {

                    // Forwarded Tag
                    if (message.isForwarded) {
                        Text(
                            text = "↪️ Forwarded",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMe) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Reply target snippet if exists
                    if (!message.replyToMessageText.isNull_or_empty_compat()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.15f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = message.replyToMessageText ?: "",
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }

                    // Content Rendering based on MessageType
                    when (message.mediaType) {
                        MessageType.VOICE_NOTE.name -> {
                            VoiceNotePlayerWidget(
                                durationMs = message.voiceNoteDurationMs,
                                isSentByMe = isMe
                            )
                        }
                        MessageType.IMAGE.name -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.DarkGray)
                            ) {
                                Text(
                                    text = "📷 Image Media Asset",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            if (message.text.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = message.text,
                                    fontSize = 14.sp,
                                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        MessageType.DOCUMENT.name -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = if (isMe) Color.White else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = message.text.ifBlank { "Document File" },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = message.text,
                                fontSize = 14.sp,
                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Timestamp and Star Status
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        if (message.isStarred) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Starred",
                                tint = Color(0xFFFFAB00),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
                        Text(
                            text = time,
                            fontSize = 10.sp,
                            color = if (isMe) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Reaction pill overlay
            if (message.reaction.isNotBlank()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.padding(top = 2.dp, start = 8.dp, end = 8.dp)
                ) {
                    Text(
                        text = message.reaction,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    onTextChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onOpenEmoji: () -> Unit,
    onOpenAttachment: () -> Unit,
    onStartVoiceNote: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenEmoji) {
                Icon(
                    imageVector = Icons.Default.EmojiEmotions,
                    contentDescription = "Emojis",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onOpenAttachment) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Attach File",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = onTextChanged,
                placeholder = { Text("Type a message...", fontSize = 14.sp) },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            if (text.isNotBlank()) {
                IconButton(
                    onClick = onSendMessage,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            } else {
                IconButton(
                    onClick = onStartVoiceNote,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Note",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MessageActionMenuDialog(
    message: MessageEntity,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: () -> Unit,
    onReaction: (String) -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Message Actions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Reactions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val quickEmojis = listOf("❤️", "👍", "😂", "🔥", "😮", "😢")
                    quickEmojis.forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onReaction(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DropdownMenuItem(
                    text = { Text("Reply") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null) },
                    onClick = onReply
                )
                DropdownMenuItem(
                    text = { Text("Copy Text") },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                    onClick = onCopy
                )
                DropdownMenuItem(
                    text = { Text(if (message.isStarred) "Unstar Message" else "Star Message") },
                    leadingIcon = { Icon(if (message.isStarred) Icons.Default.Star else Icons.Default.StarBorder, contentDescription = null) },
                    onClick = onToggleStar
                )
                DropdownMenuItem(
                    text = { Text("Delete Message", color = Color.Red) },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) },
                    onClick = onDelete
                )
            }
        }
    }
}

private fun String?.isNull_or_empty_compat(): Boolean = this.isNullOrEmpty()

@Composable
private fun getWallpaperBrush(wallpaperName: String): Brush {
    return when (wallpaperName) {
        "NEON_GRID" -> Brush.verticalGradient(listOf(Color(0xFF0F0C20), Color(0xFF1E1B4B)))
        "SOFT_GRADIENT" -> Brush.verticalGradient(listOf(Color(0xFF2A1B40), Color(0xFF120E28)))
        "ABSTRACT_GLASS" -> Brush.verticalGradient(listOf(Color(0xFF0A192F), Color(0xFF0F0C20)))
        else -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        )
    }
}
