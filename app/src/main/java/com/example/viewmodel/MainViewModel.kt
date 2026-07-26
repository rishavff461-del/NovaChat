package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AccentColorOption
import com.example.data.model.ChatEntity
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfileEntity
import com.example.data.repository.ChatRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val chatRepository = ChatRepository(db.chatDao(), db.messageDao(), db.contactDao())
    val settingsRepository = SettingsRepository(db.userProfileDao(), db.chatDao(), db.messageDao(), db.contactDao())

    val userProfile: StateFlow<UserProfileEntity?> = settingsRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val searchQuery = MutableStateFlow("")

    val activeChats: StateFlow<List<ChatEntity>> = combine(
        chatRepository.activeChats,
        searchQuery
    ) { chats, query ->
        if (query.isBlank()) chats
        else chats.filter { it.title.contains(query, ignoreCase = true) || it.lastMessageText.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedChats: StateFlow<List<ChatEntity>> = chatRepository.archivedChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allContacts: StateFlow<List<ContactEntity>> = chatRepository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredMessages: StateFlow<List<MessageEntity>> = chatRepository.starredMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaMessages: StateFlow<List<MessageEntity>> = chatRepository.allMediaMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var isUnlocked = MutableStateFlow(true)

    fun updateProfileNameAndStatus(name: String, status: String, avatarUri: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            settingsRepository.saveProfile(
                current.copy(
                    name = name,
                    status = status,
                    avatarUri = avatarUri
                )
            )
        }
    }

    fun updateTheme(mode: ThemeMode) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            settingsRepository.saveProfile(current.copy(themeMode = mode.name))
        }
    }

    fun updateAccent(accent: AccentColorOption) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            settingsRepository.saveProfile(current.copy(accentColor = accent.name))
        }
    }

    fun setPinCode(pin: String, enabled: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            settingsRepository.saveProfile(current.copy(pinCode = pin, isPinEnabled = enabled))
        }
    }

    fun togglePin(chatId: String, isPinned: Boolean) {
        viewModelScope.launch { chatRepository.pinChat(chatId, isPinned) }
    }

    fun toggleArchive(chatId: String, isArchived: Boolean) {
        viewModelScope.launch { chatRepository.archiveChat(chatId, isArchived) }
    }

    fun toggleMute(chatId: String, isMuted: Boolean) {
        viewModelScope.launch { chatRepository.muteChat(chatId, isMuted) }
    }

    fun createContactAndStartChat(name: String, status: String, onChatCreated: (String) -> Unit) {
        viewModelScope.launch {
            val contact = chatRepository.addNewContact(name, status)
            val chatId = chatRepository.createNewChatFromContact(contact)
            onChatCreated(chatId)
        }
    }

    fun startChatWithContact(contact: ContactEntity, onChatCreated: (String) -> Unit) {
        viewModelScope.launch {
            val chatId = chatRepository.createNewChatFromContact(contact)
            onChatCreated(chatId)
        }
    }
}
