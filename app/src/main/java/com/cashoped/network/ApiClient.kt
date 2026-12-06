package com.cashoped.network

import com.cashoped.BuildConfig
import com.cashoped.security.SecurePrefs
import okhttp3.CertificatePinner
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Configures Retrofit with strict TLS 1.2+, optional OkHttp CertificatePinner,
 * HMAC + JWT AuthInterceptor, and release-safe logging.
 */
object ApiClient {

    @Volatile
    private var cachedService: ApiService? = null

    fun getService(securePrefs: SecurePrefs): ApiService {
        return cachedService ?: synchronized(this) {
            cachedService ?: createService(securePrefs).also { cachedService = it }
        }
    }

    private fun createService(securePrefs: SecurePrefs): ApiService {
        val tlsSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
            .tlsVersions(TlsVersion.TLS_1_3, TlsVersion.TLS_1_2)
            .build()

        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .connectionSpecs(listOf(tlsSpec))
            .addInterceptor(AuthInterceptor(securePrefs))

        // Certificate pinning (configurable via .env.kt)
        if (BuildConfig.CERT_PINNING_ENABLED && BuildConfig.CERT_PIN_SHA256.startsWith("sha256/")) {
            val host = runCatching { URI(BuildConfig.APP_BASE_URL).host }.getOrNull()
            if (!host.isNullOrBlank()) {
                val pinner = CertificatePinner.Builder()
                    .add(host, BuildConfig.CERT_PIN_SHA256)
                    .build()
                clientBuilder.certificatePinner(pinner)
            }
        }

        // Never log network bodies or auth headers in release builds
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
                redactHeader("X-Cashoped-Signature")
            }
            clientBuilder.addInterceptor(logging)
        }

        return Retrofit.Builder()
            .baseUrl(BuildConfig.APP_BASE_URL)
            .client(clientBuilder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
