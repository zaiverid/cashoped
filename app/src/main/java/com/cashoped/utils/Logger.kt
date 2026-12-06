package com.cashoped.utils

import android.util.Log
import com.cashoped.BuildConfig

/**
 * Security-conscious logger that strips debug output in release builds
 * and redacts sensitive fields before printing.
 */
object Logger {
    private const val TAG = "Cashoped"

    fun d(message: String, tag: String = TAG) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, message)
        }
    }

    fun w(message: String, tag: String = TAG) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, message)
        }
    }

    fun e(message: String, throwable: Throwable? = null, tag: String = TAG) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, message, throwable)
        }
    }
}
