package com.cashoped.security

import android.content.Context
import com.cashoped.BuildConfig
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.IntegrityTokenRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Wraps Google Play Integrity API to request an attestation token verified by Cashoped's backend.
 */
object IntegrityChecker {

    suspend fun requestIntegrityToken(context: Context, nonce: String): Result<String> {
        if (!BuildConfig.PLAY_INTEGRITY_ENABLED || BuildConfig.DEBUG) {
            return Result.success("debug-integrity-bypass")
        }

        return suspendCancellableCoroutine { cont ->
            try {
                val integrityManager = IntegrityManagerFactory.create(context.applicationContext)
                val request = IntegrityTokenRequest.builder()
                    .setNonce(nonce)
                    .build()
                integrityManager.requestIntegrityToken(request)
                    .addOnSuccessListener { response ->
                        if (cont.isActive) cont.resume(Result.success(response.token()))
                    }
                    .addOnFailureListener { ex ->
                        if (cont.isActive) cont.resume(Result.failure(ex))
                    }
            } catch (ex: Exception) {
                if (cont.isActive) cont.resume(Result.failure(ex))
            }
        }
    }
}
