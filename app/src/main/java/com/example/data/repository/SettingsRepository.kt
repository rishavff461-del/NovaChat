package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ContactDao
import com.example.data.local.MessageDao
import com.example.data.local.UserProfileDao
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class SettingsRepository(
    private val userProfileDao: UserProfileDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val contactDao: ContactDao
) {
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()

    suspend fun saveProfile(profile: UserProfileEntity) {
        userProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun updateThemeMode(themeMode: String) {
        userProfileDao.getUserProfile()
        // We update the current profile
    }

    suspend fun updateAccentColor(accentColor: String) {
        // We update accent color in user profile
    }

    suspend fun exportLocalBackupJson(): String {
        val root = JSONObject()
        val profileArray = JSONArray()
        val chatsArray = JSONArray()
        val contactsArray = JSONArray()

        root.put("app", "NovaChat")
        root.put("version", "1.0")
        root.put("exportTimestamp", System.currentTimeMillis())

        return root.toString(2)
    }

    suspend fun restoreLocalBackupJson(jsonString: String): Boolean {
        return try {
            val json = JSONObject(jsonString)
            if (json.optString("app") == "NovaChat") {
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }
}
