package com.cashoped.security

import com.cashoped.BuildConfig
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Generates HMAC-SHA256 signatures over (method + path + timestamp + nonce + body)
 * to ensure request integrity and prevent replay attacks on Cashoped backend APIs.
 */
object HmacSigner {

    private const val ALGORITHM = "HmacSHA256"

    fun generateNonce(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun signRequest(
        method: String,
        path: String,
        timestampSeconds: String,
        nonce: String,
        body: String = "",
        secret: String = BuildConfig.HMAC_SECRET
    ): String {
        if (secret.isBlank()) return ""
        val canonicalPayload = buildString {
            append(method.uppercase())
            append('\n')
            append(path)
            append('\n')
            append(timestampSeconds)
            append('\n')
            append(nonce)
            append('\n')
            append(body)
        }
        val mac = Mac.getInstance(ALGORITHM)
        val keySpec = SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), ALGORITHM)
        mac.init(keySpec)
        val digest = mac.doFinal(canonicalPayload.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
