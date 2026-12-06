package com.cashoped.network

import com.cashoped.security.HmacSigner
import com.cashoped.security.SecurePrefs
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.util.concurrent.ConcurrentHashMap

/**
 * Security interceptor attaching:
 * 1) JWT Bearer Authorization header
 * 2) Anti-replay Timestamp + Nonce headers
 * 3) HMAC-SHA256 request signature
 * 4) Lightweight client-side rate limiting on identical mutation paths
 */
class AuthInterceptor(private val securePrefs: SecurePrefs) : Interceptor {

    private val lastCallByEndpoint = ConcurrentHashMap<String, Long>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        // Client-side spam / double-submit throttle (400ms on POST/PUT)
        if (original.method in listOf("POST", "PUT")) {
            val now = System.currentTimeMillis()
            val prev = lastCallByEndpoint[path] ?: 0L
            if (now - prev < 400L) {
                return Response.Builder()
                    .request(original)
                    .protocol(Protocol.HTTP_1_1)
                    .code(429)
                    .message("Too Many Requests")
                    .body("""{"success":false,"message":"Rate limited"}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            lastCallByEndpoint[path] = now
        }

        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val nonce = HmacSigner.generateNonce()
        val bodyString = original.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        } ?: ""

        val signature = HmacSigner.signRequest(
            method = original.method,
            path = path,
            timestampSeconds = timestamp,
            nonce = nonce,
            body = bodyString
        )

        val builder = original.newBuilder()
            .header("Accept", "application/json")
            .header("X-Cashoped-Timestamp", timestamp)
            .header("X-Cashoped-Nonce", nonce)
            .header("X-Cashoped-Signature", signature)
            .header("X-Device-Id", securePrefs.deviceId)

        securePrefs.accessToken?.takeIf { it.isNotBlank() }?.let { token ->
            builder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(builder.build())
    }
}
