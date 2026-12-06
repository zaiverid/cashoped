package com.cashoped.security

import android.app.Activity
import android.view.WindowManager
import com.cashoped.BuildConfig

/**
 * Prevents screenshots, screen recording, and recent-apps thumbnail previews
 * on sensitive financial and payment screens.
 */
object ScreenProtector {

    fun protect(activity: Activity) {
        if (BuildConfig.SCREENSHOT_PROTECTION) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }
}
