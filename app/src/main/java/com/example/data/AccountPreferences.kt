package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.UserAccount

class AccountPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("quantum_tcg_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_USERNAME = "username"
        private const val KEY_DRIVER_TAG = "driver_tag" // legacy fallback
        private const val KEY_PASSWORD = "user_password"
        private const val KEY_AUTH_PROVIDER = "auth_provider"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_LAST_BACKUP = "last_backup"
        private const val KEY_HAPTICS = "settings_haptics"
        private const val KEY_FOIL_SHEEN = "settings_foil_sheen"
        private const val KEY_AUDIO_SFX = "settings_audio_sfx"
    }

    fun getAccount(): UserAccount? {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return null

        val id = prefs.getString(KEY_USER_ID, "quantum-pilot-01") ?: "quantum-pilot-01"
        val email = prefs.getString(KEY_EMAIL, "pilot@quantumtcg.com") ?: "pilot@quantumtcg.com"
        val username = prefs.getString(KEY_USERNAME, null)
            ?: prefs.getString(KEY_DRIVER_TAG, "APEX_RACER") ?: "APEX_RACER"
        val provider = prefs.getString(KEY_AUTH_PROVIDER, "Email") ?: "Email"
        val lastBackup = prefs.getLong(KEY_LAST_BACKUP, System.currentTimeMillis())

        return UserAccount(
            userId = id,
            email = email,
            username = username,
            isCloudSynced = true,
            authProvider = provider,
            lastBackupTimestamp = lastBackup
        )
    }

    fun saveAccount(account: UserAccount, password: String? = null) {
        val editor = prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_ID, account.userId)
            .putString(KEY_EMAIL, account.email)
            .putString(KEY_USERNAME, account.username)
            .putString(KEY_DRIVER_TAG, account.username) // save to legacy tag for safety
            .putString(KEY_AUTH_PROVIDER, account.authProvider)
            .putLong(KEY_LAST_BACKUP, account.lastBackupTimestamp)

        if (password != null) {
            editor.putString(KEY_PASSWORD, password)
        }
        editor.apply()
    }

    fun getSavedPassword(): String? {
        return prefs.getString(KEY_PASSWORD, null)
    }

    fun getSavedEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }

    fun clearAccount() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    fun updateBackupTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_BACKUP, timestamp).apply()
    }

    var isHapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var isFoilSheenEnabled: Boolean
        get() = prefs.getBoolean(KEY_FOIL_SHEEN, true)
        set(value) = prefs.edit().putBoolean(KEY_FOIL_SHEEN, value).apply()

    var isAudioSfxEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUDIO_SFX, true)
        set(value) = prefs.edit().putBoolean(KEY_AUDIO_SFX, value).apply()
}
