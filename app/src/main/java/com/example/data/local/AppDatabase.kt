package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ChatEntity
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        ChatEntity::class,
        MessageEntity::class,
        ContactEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "novachat_database"
                )
                .addCallback(DatabaseCallback(context))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Seed initial offline sample contacts, profile, and initial chat messages
                CoroutineScope(Dispatchers.IO).launch {
                    val database = getDatabase(context)
                    seedInitialData(database)
                }
            }

            private suspend fun seedInitialData(db: AppDatabase) {
                // Profile
                db.userProfileDao().insertOrUpdateProfile(
                    UserProfileEntity(
                        id = 1,
                        name = "Alex Vance",
                        status = "Exploring NovaChat 🚀",
                        themeMode = "DARK",
                        accentColor = "CYAN"
                    )
                )

                // Contacts
                val sampleContacts = listOf(
                    ContactEntity(
                        id = "contact_elena",
                        name = "Elena Rostova",
                        status = "Design System Architect • Active",
                        avatarColorHex = 0xFF00F2FE
                    ),
                    ContactEntity(
                        id = "contact_marcus",
                        name = "Marcus Vance",
                        status = "Cybersecurity Lead",
                        avatarColorHex = 0xFF8A2BE2
                    ),
                    ContactEntity(
                        id = "contact_nova",
                        name = "Nova Assistant",
                        status = "Automated System • Offline companion",
                        avatarColorHex = 0xFF00E676
                    ),
                    ContactEntity(
                        id = "contact_sophia",
                        name = "Sophia Chen",
                        status = "Product Designer @ Studio",
                        avatarColorHex = 0xFFFF007F
                    ),
                    ContactEntity(
                        id = "contact_group_dev",
                        name = "Nova Core Team 🌌",
                        status = "5 Members • Group",
                        avatarColorHex = 0xFFFFAB00
                    )
                )
                db.contactDao().insertContacts(sampleContacts)

                // Chats
                val now = System.currentTimeMillis()
                val chatElena = ChatEntity(
                    id = "contact_elena",
                    title = "Elena Rostova",
                    isPinned = true,
                    unreadCount = 2,
                    lastMessageText = "The glassmorphic design system looks phenomenal! ✨",
                    lastMessageTimestamp = now - 1000 * 60 * 5,
                    wallpaper = "DEFAULT"
                )
                val chatNova = ChatEntity(
                    id = "contact_nova",
                    title = "Nova Assistant",
                    isPinned = true,
                    unreadCount = 0,
                    lastMessageText = "Welcome to NovaChat! Send a message or record a voice note.",
                    lastMessageTimestamp = now - 1000 * 60 * 30,
                    wallpaper = "ABSTRACT_GLASS"
                )
                val chatMarcus = ChatEntity(
                    id = "contact_marcus",
                    title = "Marcus Vance",
                    isPinned = false,
                    unreadCount = 0,
                    lastMessageText = "Local backup verification completed cleanly.",
                    lastMessageTimestamp = now - 1000 * 60 * 120,
                    wallpaper = "DEFAULT"
                )
                val chatSophia = ChatEntity(
                    id = "contact_sophia",
                    title = "Sophia Chen",
                    isPinned = false,
                    unreadCount = 0,
                    lastMessageText = "Should we update the color palette options?",
                    lastMessageTimestamp = now - 1000 * 60 * 60 * 24,
                    wallpaper = "DEFAULT"
                )

                db.chatDao().insertOrUpdateChat(chatElena)
                db.chatDao().insertOrUpdateChat(chatNova)
                db.chatDao().insertOrUpdateChat(chatMarcus)
                db.chatDao().insertOrUpdateChat(chatSophia)

                // Sample messages for Elena
                db.messageDao().insertMessage(
                    MessageEntity(
                        id = "msg_e1",
                        chatId = "contact_elena",
                        senderId = "contact_elena",
                        senderName = "Elena Rostova",
                        text = "Hey Alex! Check out the new NovaChat gradient cards layout.",
                        timestamp = now - 1000 * 60 * 10
                    )
                )
                db.messageDao().insertMessage(
                    MessageEntity(
                        id = "msg_e2",
                        chatId = "contact_elena",
                        senderId = "me",
                        senderName = "Me",
                        text = "Love the soft neon accents and smooth animations!",
                        timestamp = now - 1000 * 60 * 8,
                        reaction = "🔥"
                    )
                )
                db.messageDao().insertMessage(
                    MessageEntity(
                        id = "msg_e3",
                        chatId = "contact_elena",
                        senderId = "contact_elena",
                        senderName = "Elena Rostova",
                        text = "The glassmorphic design system looks phenomenal! ✨",
                        timestamp = now - 1000 * 60 * 5,
                        isStarred = true
                    )
                )

                // Sample messages for Nova Assistant
                db.messageDao().insertMessage(
                    MessageEntity(
                        id = "msg_n1",
                        chatId = "contact_nova",
                        senderId = "contact_nova",
                        senderName = "Nova Assistant",
                        text = "Welcome to NovaChat! Send a message or record a voice note.",
                        timestamp = now - 1000 * 60 * 30
                    )
                )
                db.messageDao().insertMessage(
                    MessageEntity(
                        id = "msg_n2",
                        chatId = "contact_nova",
                        senderId = "contact_nova",
                        senderName = "Nova Assistant",
                        text = "All messages, attachments, and voice notes stay 100% offline on your device.",
                        timestamp = now - 1000 * 60 * 29
                    )
                )
            }
        }
    }
}
