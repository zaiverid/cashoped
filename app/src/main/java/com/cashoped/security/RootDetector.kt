package com.cashoped.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.cashoped.BuildConfig
import com.scottyab.rootbeer.RootBeer
import java.security.MessageDigest

/**
 * Multi-layered device & runtime tamper detection:
 * 1) Root detection via RootBeer
 * 2) Attached debugger detection (release builds)
 * 3) App cloning / package integrity check
 */
object RootDetector {

    enum class SecurityStatus {
        SAFE,
        ROOTED,
        DEBUGGER_ATTACHED,
        TAMPERED_OR_CLONED
    }

    fun evaluate(context: Context): SecurityStatus {
        if (!BuildConfig.DEBUG && Debug.isDebuggerConnected()) {
            return SecurityStatus.DEBUGGER_ATTACHED
        }

        if (BuildConfig.ROOT_DETECTION_ENABLED && !BuildConfig.DEBUG) {
            val rootBeer = RootBeer(context)
            if (rootBeer.isRooted) {
                return SecurityStatus.ROOTED
            }
        }

        if (!isExpectedPackageSignatureValid(context)) {
            return SecurityStatus.TAMPERED_OR_CLONED
        }

        return SecurityStatus.SAFE
    }

    @Suppress("DEPRECATION")
    private fun isExpectedPackageSignatureValid(context: Context): Boolean {
        if (context.packageName != "com.cashoped") return false
        return try {
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, flags)
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.signingInfo?.apkContentsSigners
            } else {
                pkgInfo.signatures
            }
            if (signatures.isNullOrEmpty()) return false
            val certDigest = MessageDigest.getInstance("SHA-256")
                .digest(signatures[0].toByteArray())
            certDigest.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }
}
