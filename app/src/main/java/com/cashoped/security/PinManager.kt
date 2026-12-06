package com.cashoped.security

import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Manages the 6-digit transaction PIN using per-user salted SHA-256 hashing.
 * Raw PINs are never stored on disk or transmitted in plaintext.
 */
class PinManager(private val securePrefs: SecurePrefs) {

    fun hasPin(): Boolean = !securePrefs.pinHash.isNullOrBlank() && !securePrefs.pinSalt.isNullOrBlank()

    fun isValidPinFormat(pin: String): Boolean = pin.length == 6 && pin.all { it.isDigit() }

    fun setPin(pin: String): Boolean {
        if (!isValidPinFormat(pin)) return false
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPin(pin, salt)
        securePrefs.pinSalt = salt
        securePrefs.pinHash = hash
        return true
    }

    fun verifyPin(pin: String): Boolean {
        if (!isValidPinFormat(pin)) return false
        val salt = securePrefs.pinSalt ?: return false
        val expectedHash = securePrefs.pinHash ?: return false
        val actualHash = hashPin(pin, salt)
        return MessageDigest.isEqual(
            expectedHash.toByteArray(StandardCharsets.UTF_8),
            actualHash.toByteArray(StandardCharsets.UTF_8)
        )
    }

    /**
     * Produces a salted SHA-256 digest to send to the backend during payment confirmation.
     */
    fun getSaltedDigestForRequest(pin: String): String {
        val salt = securePrefs.pinSalt ?: "cashoped_pin_salt"
        return hashPin(pin, salt)
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(StandardCharsets.UTF_8)
        val hashBytes = digest.digest(input)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
