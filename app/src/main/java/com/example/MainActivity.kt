package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccentColorOption
import com.example.data.model.ThemeMode
import com.example.ui.components.PinLockModalDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MediaGalleryScreen
import com.example.ui.screens.NewChatSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StarredMessagesScreen
import com.example.ui.theme.NovaChatTheme
import com.example.viewmodel.ChatViewModel
import com.example.viewmodel.MainViewModel

enum class MainTab {
    CHATS,
    STARRED,
    GALLERY,
    PROFILE,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userProfile by mainViewModel.userProfile.collectAsState()
            val themeMode = ThemeMode.valueOf(userProfile?.themeMode ?: "DARK")
            val accentOption = AccentColorOption.valueOf(userProfile?.accentColor ?: "CYAN")

            var currentTab by remember { mutableStateOf(MainTab.CHATS) }
            var activeChatId by remember { mutableStateOf<String?>(null) }
            var showNewChatSheet by remember { mutableStateOf(false) }

            // App Lock State
            val isUnlocked by mainViewModel.isUnlocked.collectAsState()
            val isPinEnabled = userProfile?.isPinEnabled == true
            val storedPin = userProfile?.pinCode ?: ""

            NovaChatTheme(
                themeMode = themeMode,
                accentOption = accentOption
            ) {
                if (isPinEnabled && !isUnlocked) {
                    PinLockModalDialog(
                        storedPin = storedPin,
                        onPinSuccess = { mainViewModel.isUnlocked.value = true },
                        onDismiss = {}
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (activeChatId != null) {
                        // Active Chat Screen View
                        val currentChat by chatViewModel.currentChat.collectAsState()
                        val messages by chatViewModel.messages.collectAsState()
                        val replyTarget by chatViewModel.replyToMessage.collectAsState()

                        ChatScreen(
                            chat = currentChat,
                            messages = messages,
                            replyTarget = replyTarget,
                            onBackClick = { activeChatId = null },
                            onSendMessage = { chatViewModel.sendText(it) },
                            onSendMedia = { uri, type, text, duration ->
                                chatViewModel.sendMedia(uri, type, text, duration)
                            },
                            onSetReplyTarget = { chatViewModel.setReplyTarget(it) },
                            onAddReaction = { msgId, reaction -> chatViewModel.addReaction(msgId, reaction) },
                            onToggleStar = { chatViewModel.toggleStar(it) },
                            onDeleteMessage = { chatViewModel.deleteMessage(it) },
                            onSetWallpaper = { chatViewModel.setWallpaper(it) }
                        )
                    } else {
                        // Main Bottom Tabbed Navigation
                        Scaffold(
                            bottomBar = {
                                CustomGlassBottomNavBar(
                                    currentTab = currentTab,
                                    onTabSelected = { currentTab = it }
                                )
                            },
                            containerColor = MaterialTheme.colorScheme.background
                        ) { innerPadding ->
                            val activeChats by mainViewModel.activeChats.collectAsState()
                            val contacts by mainViewModel.allContacts.collectAsState()
                            val searchQuery by mainViewModel.searchQuery.collectAsState()
                            val starredMessages by mainViewModel.starredMessages.collectAsState()
                            val mediaMessages by mainViewModel.mediaMessages.collectAsState()

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                AnimatedContent(
                                    targetState = currentTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "TabAnimation"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.CHATS -> HomeScreen(
                                            chats = activeChats,
                                            contacts = contacts,
                                            searchQuery = searchQuery,
                                            onSearchQueryChange = { mainViewModel.searchQuery.value = it },
                                            onChatClick = { chatId ->
                                                activeChatId = chatId
                                                chatViewModel.setChatId(chatId)
                                            },
                                            onNewChatClick = { showNewChatSheet = true },
                                            onTogglePin = { id, pinned -> mainViewModel.togglePin(id, pinned) },
                                            onToggleArchive = { id, archived -> mainViewModel.toggleArchive(id, archived) },
                                            onToggleMute = { id, muted -> mainViewModel.toggleMute(id, muted) }
                                        )
                                        MainTab.STARRED -> StarredMessagesScreen(
                                            starredMessages = starredMessages,
                                            onMessageClick = { chatId ->
                                                activeChatId = chatId
                                                chatViewModel.setChatId(chatId)
                                            }
                                        )
                                        MainTab.GALLERY -> MediaGalleryScreen(
                                            mediaMessages = mediaMessages
                                        )
                                        MainTab.PROFILE -> ProfileScreen(
                                            profile = userProfile,
                                            onSaveProfile = { name, status, avatar ->
                                                mainViewModel.updateProfileNameAndStatus(name, status, avatar)
                                            },
                                            onSetPinCode = { pin, enabled ->
                                                mainViewModel.setPinCode(pin, enabled)
                                            }
                                        )
                                        MainTab.SETTINGS -> SettingsScreen(
                                            profile = userProfile,
                                            onUpdateThemeMode = { mainViewModel.updateTheme(it) },
                                            onUpdateAccentColor = { mainViewModel.updateAccent(it) }
                                        )
                                    }
                                }

                                if (showNewChatSheet) {
                                    NewChatSheet(
                                        contacts = contacts,
                                        onDismiss = { showNewChatSheet = false },
                                        onSelectContact = { contact ->
                                            mainViewModel.startChatWithContact(contact) { chatId ->
                                                activeChatId = chatId
                                                chatViewModel.setChatId(chatId)
                                            }
                                        },
                                        onCreateContactAndChat = { name, status ->
                                            mainViewModel.createContactAndStartChat(name, status) { chatId ->
                                                activeChatId = chatId
                                                chatViewModel.setChatId(chatId)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomGlassBottomNavBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    Surface(
        color = Color(0xFF111114).copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x1EFFFFFF)),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem("Chats", Icons.Default.ChatBubble, currentTab == MainTab.CHATS) { onTabSelected(MainTab.CHATS) }
            NavBarItem("Starred", Icons.Default.Star, currentTab == MainTab.STARRED) { onTabSelected(MainTab.STARRED) }
            NavBarItem("Media", Icons.Default.Folder, currentTab == MainTab.GALLERY) { onTabSelected(MainTab.GALLERY) }
            NavBarItem("Profile", Icons.Default.Person, currentTab == MainTab.PROFILE) { onTabSelected(MainTab.PROFILE) }
            NavBarItem("Settings", Icons.Default.Settings, currentTab == MainTab.SETTINGS) { onTabSelected(MainTab.SETTINGS) }
        }
    }
}

@Composable
fun NavBarItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val activeColor = Color(0xFF818CF8)
    val inactiveColor = Color(0xFF94A3B8)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFF6366F1).copy(alpha = 0.22f) else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) activeColor else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) activeColor else inactiveColor
        )
    }
}
