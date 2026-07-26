package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ChatEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(db.chatDao(), db.messageDao(), db.contactDao())

    val currentChatId = MutableStateFlow<String?>(null)
    val chatSearchQuery = MutableStateFlow("")
    val replyToMessage = MutableStateFlow<MessageEntity?>(null)

    val currentChat: StateFlow<ChatEntity?> = currentChatId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else repository.getChatByIdFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val messages: StateFlow<List<MessageEntity>> = combine(
        currentChatId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getMessagesForChat(id)
        },
        chatSearchQuery
    ) { msgList, query ->
        if (query.isBlank()) msgList
        else msgList.filter { it.text.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setChatId(id: String) {
        currentChatId.value = id
        viewModelScope.launch {
            repository.clearUnread(id)
        }
    }

    fun sendText(text: String) {
        val chatId = currentChatId.value ?: return
        if (text.isBlank()) return
        val reply = replyToMessage.value
        viewModelScope.launch {
            repository.sendTextMessage(
                chatId = chatId,
                text = text.trim(),
                replyToMessageId = reply?.id,
                replyToText = reply?.text
            )
            replyToMessage.value = null
        }
    }

    fun sendMedia(uri: String, type: MessageType, text: String = "", durationMs: Long = 0, sizeText: String = "") {
        val chatId = currentChatId.value ?: return
        viewModelScope.launch {
            repository.sendMediaMessage(
                chatId = chatId,
                mediaUri = uri,
                mediaType = type,
                text = text,
                durationMs = durationMs,
                sizeText = sizeText
            )
        }
    }

    fun forwardToChat(message: MessageEntity, targetChatId: String) {
        viewModelScope.launch {
            repository.forwardMessage(message, targetChatId)
        }
    }

    fun addReaction(messageId: String, reaction: String) {
        viewModelScope.launch {
            repository.setReaction(messageId, reaction)
        }
    }

    fun toggleStar(message: MessageEntity) {
        viewModelScope.launch {
            repository.toggleStar(message.id, message.isStarred)
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun setWallpaper(wallpaperName: String) {
        val chatId = currentChatId.value ?: return
        viewModelScope.launch {
            repository.setWallpaper(chatId, wallpaperName)
        }
    }

    fun setReplyTarget(message: MessageEntity?) {
        replyToMessage.value = message
    }
}
