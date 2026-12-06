package com.cashoped.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import android.util.Base64

/**
 * Hardware-backed encrypted storage for JWT tokens, refresh tokens,
 * salted transaction PIN hashes, and the local SQLCipher database key.
 */
class SecurePrefs(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context.applicationContext)

    private fun createEncryptedPrefs(appContext: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var accessToken: String?
        get() = prefs.getString(KEY_ACCESS_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_ACCESS_TOKEN, value).apply()

    var refreshToken: String?
        get() = prefs.getString(KEY_REFRESH_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_REFRESH_TOKEN, value).apply()

    var tokenExpiryMs: Long
        get() = prefs.getLong(KEY_TOKEN_EXPIRY, 0L)
        set(value) = prefs.edit().putLong(KEY_TOKEN_EXPIRY, value).apply()

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, value).apply()

    var twoFaEnabled: Boolean
        get() = prefs.getBoolean(KEY_TWO_FA_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_TWO_FA_ENABLED, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var notifTxEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_TX, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_TX, value).apply()

    var notifPromoEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_PROMO, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_PROMO, value).apply()

    var lastActiveTimestamp: Long
        get() = prefs.getLong(KEY_LAST_ACTIVE, System.currentTimeMillis())
        set(value) = prefs.edit().putLong(KEY_LAST_ACTIVE, value).apply()

    var pinHash: String?
        get() = prefs.getString(KEY_PIN_HASH, null)
        set(value) = prefs.edit().putString(KEY_PIN_HASH, value).apply()

    var pinSalt: String?
        get() = prefs.getString(KEY_PIN_SALT, null)
        set(value) = prefs.edit().putString(KEY_PIN_SALT, value).apply()

    var deviceId: String
        get() {
            var id = prefs.getString(KEY_DEVICE_ID, null)
            if (id == null) {
                val bytes = ByteArray(16)
                SecureRandom().nextBytes(bytes)
                id = Base64.encodeToString(bytes, Base64.NO_WRAP)
                prefs.edit().putString(KEY_DEVICE_ID, id).apply()
            }
            return id
        }
        private set(_) {}

    /**
     * Generates and persists a 256-bit passphrase for SQLCipher database encryption.
     */
    fun getOrCreateDbPassphrase(): ByteArray {
        var encoded = prefs.getString(KEY_DB_PASSPHRASE, null)
        if (encoded == null) {
            val raw = ByteArray(32)
            SecureRandom().nextBytes(raw)
            encoded = Base64.encodeToString(raw, Base64.NO_WRAP)
            prefs.edit().putString(KEY_DB_PASSPHRASE, encoded).apply()
            return raw
        }
        return Base64.decode(encoded, Base64.NO_WRAP)
    }

    fun isLoggedIn(): Boolean = !accessToken.isNullOrBlank()

    fun isSessionTimedOut(timeoutMs: Long = 5 * 60 * 1000L): Boolean {
        val elapsed = System.currentTimeMillis() - lastActiveTimestamp
        return elapsed > timeoutMs
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_TOKEN_EXPIRY)
            .remove(KEY_USER_ID)
            .apply()
    }

    companion object {
        private const val FILE_NAME = "cashoped_secure_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_TWO_FA_ENABLED = "two_fa_enabled"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_NOTIF_TX = "notif_tx"
        private const val KEY_NOTIF_PROMO = "notif_promo"
        private const val KEY_LAST_ACTIVE = "last_active"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_DB_PASSPHRASE = "db_passphrase"
    }
}
