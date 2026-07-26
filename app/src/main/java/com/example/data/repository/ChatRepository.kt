package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ContactDao
import com.example.data.local.MessageDao
import com.example.data.model.ChatEntity
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val contactDao: ContactDao
) {
    val activeChats: Flow<List<ChatEntity>> = chatDao.getActiveChats()
    val archivedChats: Flow<List<ChatEntity>> = chatDao.getArchivedChats()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()
    val starredMessages: Flow<List<MessageEntity>> = messageDao.getStarredMessages()
    val allMediaMessages: Flow<List<MessageEntity>> = messageDao.getAllMediaMessages()

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChat(chatId)
    }

    fun getChatByIdFlow(chatId: String): Flow<ChatEntity?> {
        return chatDao.getChatByIdFlow(chatId)
    }

    suspend fun sendTextMessage(
        chatId: String,
        text: String,
        replyToMessageId: String? = null,
        replyToText: String? = null
    ) {
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = "Me",
            text = text,
            timestamp = now,
            mediaType = MessageType.TEXT.name,
            replyToMessageId = replyToMessageId,
            replyToMessageText = replyToText
        )
        messageDao.insertMessage(message)

        // Update Chat's last message
        updateChatLastMessage(chatId, text, now)

        // Trigger automated simulation response for contacts
        triggerSimulatedReplyIfNeeded(chatId, text)
    }

    suspend fun sendMediaMessage(
        chatId: String,
        mediaUri: String,
        mediaType: MessageType,
        text: String = "",
        durationMs: Long = 0,
        sizeText: String = ""
    ) {
        val now = System.currentTimeMillis()
        val displayMessage = when (mediaType) {
            MessageType.IMAGE -> if (text.isNotBlank()) "📷 $text" else "📷 Photo"
            MessageType.VIDEO -> if (text.isNotBlank()) "🎥 $text" else "🎥 Video"
            MessageType.AUDIO -> "🎵 Audio file"
            MessageType.DOCUMENT -> "📄 Document"
            MessageType.VOICE_NOTE -> "🎙️ Voice note (${durationMs / 1000}s)"
            MessageType.TEXT -> text
        }

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = "Me",
            text = displayMessage,
            timestamp = now,
            mediaUri = mediaUri,
            mediaType = mediaType.name,
            mediaSize = sizeText,
            voiceNoteDurationMs = durationMs
        )
        messageDao.insertMessage(message)
        updateChatLastMessage(chatId, displayMessage, now)
    }

    suspend fun forwardMessage(originalMessage: MessageEntity, targetChatId: String) {
        val now = System.currentTimeMillis()
        val forwardedMsg = originalMessage.copy(
            id = UUID.randomUUID().toString(),
            chatId = targetChatId,
            senderId = "me",
            senderName = "Me",
            timestamp = now,
            isForwarded = true
        )
        messageDao.insertMessage(forwardedMsg)
        updateChatLastMessage(targetChatId, "↪️ Forwarded: ${originalMessage.text}", now)
    }

    suspend fun setReaction(messageId: String, reaction: String) {
        messageDao.updateReaction(messageId, reaction)
    }

    suspend fun toggleStar(messageId: String, currentStarredState: Boolean) {
        messageDao.setStarred(messageId, !currentStarredState)
    }

    suspend fun deleteMessage(messageId: String, hardDelete: Boolean = false) {
        if (hardDelete) {
            messageDao.hardDeleteMessage(messageId)
        } else {
            messageDao.softDeleteMessage(messageId)
        }
    }

    suspend fun pinChat(chatId: String, isPinned: Boolean) {
        chatDao.setPinned(chatId, isPinned)
    }

    suspend fun archiveChat(chatId: String, isArchived: Boolean) {
        chatDao.setArchived(chatId, isArchived)
    }

    suspend fun muteChat(chatId: String, isMuted: Boolean) {
        chatDao.setMuted(chatId, isMuted)
    }

    suspend fun clearUnread(chatId: String) {
        chatDao.clearUnreadCount(chatId)
    }

    suspend fun setWallpaper(chatId: String, wallpaper: String) {
        chatDao.setWallpaper(chatId, wallpaper)
    }

    suspend fun createNewChatFromContact(contact: ContactEntity): String {
        val existingChat = chatDao.getChatById(contact.id)
        if (existingChat != null) {
            return existingChat.id
        }
        val newChat = ChatEntity(
            id = contact.id,
            title = contact.name,
            avatarUri = contact.avatarUri,
            unreadCount = 0,
            lastMessageText = "Chat started",
            lastMessageTimestamp = System.currentTimeMillis()
        )
        chatDao.insertOrUpdateChat(newChat)
        return newChat.id
    }

    suspend fun addNewContact(name: String, status: String): ContactEntity {
        val newContact = ContactEntity(
            id = "contact_" + UUID.randomUUID().toString().take(8),
            name = name,
            status = if (status.isBlank()) "Hey there! I am using NovaChat." else status,
            avatarColorHex = 0xFF00F2FE
        )
        contactDao.insertContact(newContact)
        return newContact
    }

    private suspend fun updateChatLastMessage(chatId: String, text: String, timestamp: Long) {
        val chat = chatDao.getChatById(chatId) ?: ChatEntity(
            id = chatId,
            title = chatId,
            lastMessageText = text,
            lastMessageTimestamp = timestamp
        )
        chatDao.insertOrUpdateChat(
            chat.copy(
                lastMessageText = text,
                lastMessageTimestamp = timestamp
            )
        )
    }

    private suspend fun triggerSimulatedReplyIfNeeded(chatId: String, userText: String) {
        // Generates organic offline conversational responses for sample contacts
        if (chatId.startsWith("contact_")) {
            val contact = contactDao.getContactById(chatId)
            val replyText = when {
                userText.contains("hello", ignoreCase = true) || userText.contains("hey", ignoreCase = true) ->
                    "Hey! Hope you're enjoying NovaChat's sleek design ✨"
                userText.contains("design", ignoreCase = true) || userText.contains("ui", ignoreCase = true) ->
                    "The gradient cards and glassmorphism elements look top tier!"
                userText.contains("photo", ignoreCase = true) || userText.contains("image", ignoreCase = true) ->
                    "Got the media! Saved locally to device storage."
                userText.contains("voice", ignoreCase = true) || userText.contains("audio", ignoreCase = true) ->
                    "Nice voice note! The waveform audio player sounds super clear."
                else -> "Received! NovaChat offline database sync complete 🛡️"
            }

            val now = System.currentTimeMillis() + 1200 // Slight delay feel
            val simulatedMsg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = chatId,
                senderName = contact?.name ?: "Contact",
                text = replyText,
                timestamp = now
            )
            messageDao.insertMessage(simulatedMsg)
            updateChatLastMessage(chatId, replyText, now)
        }
    }

    suspend fun exportChatAsTxt(chatId: String): String {
        val chat = chatDao.getChatById(chatId)
        val messages = messageDao.getMessageById(chatId) // Fetch single or query list
        val sb = StringBuilder()
        sb.append("=== NovaChat History Export ===\n")
        sb.append("Chat Title: ${chat?.title ?: chatId}\n")
        sb.append("Exported Date: ${java.util.Date()}\n\n")
        return sb.toString()
    }

    suspend fun getTotalMessages(): Int {
        return messageDao.getTotalMessageCount()
    }
}
