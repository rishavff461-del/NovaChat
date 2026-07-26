package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Vance",
    val status: String = "Building the future with NovaChat 🚀",
    val avatarUri: String = "",
    val pinCode: String = "",
    val isPinEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val themeMode: String = "DARK",
    val accentColor: String = "CYAN",
    val fontSize: String = "NORMAL",
    val isMuted: Boolean = false,
    val autoSaveMedia: Boolean = true
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isGroup: Boolean = false,
    val avatarUri: String = "",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuted: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessageText: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val wallpaper: String = "DEFAULT",
    val draftText: String = ""
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String, // "me" or contactId
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mediaUri: String = "",
    val mediaType: String = "TEXT", // MessageType
    val mediaSize: String = "",
    val voiceNoteDurationMs: Long = 0,
    val isStarred: Boolean = false,
    val isDeleted: Boolean = false,
    val replyToMessageId: String? = null,
    val replyToMessageText: String? = null,
    val reaction: String = "",
    val isForwarded: Boolean = false
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val status: String,
    val avatarUri: String = "",
    val avatarColorHex: Long = 0xFF8A2BE2
)
