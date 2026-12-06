package com.cashoped.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cashoped.BuildConfig
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivitySplashBinding
import com.cashoped.security.HmacSigner
import com.cashoped.security.IntegrityChecker
import com.cashoped.security.RootDetector
import com.cashoped.ui.auth.LoginActivity
import com.cashoped.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvSplashVersion.text = getString(R.string.app_version_label, BuildConfig.VERSION_NAME)
        runStartupChecks()
    }

    private fun runStartupChecks() {
        lifecycleScope.launch {
            val securityStatus = RootDetector.evaluate(this@SplashActivity)
            if (securityStatus != RootDetector.SecurityStatus.SAFE) {
                showSecurityBlockedDialog(securityStatus)
                return@launch
            }

            // Request Play Integrity attestation token in background
            IntegrityChecker.requestIntegrityToken(this@SplashActivity, HmacSigner.generateNonce())

            val app = application as CashopedApp
            app.topupRepository.ensureLocalCatalogSeeded()

            delay(650L)

            if (app.authRepository.isLoggedIn() && !app.securePrefs.isSessionTimedOut()) {
                app.authRepository.refreshSessionIfNeeded()
                app.securePrefs.lastActiveTimestamp = System.currentTimeMillis()
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            } else {
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
            }
            finish()
        }
    }

    private fun showSecurityBlockedDialog(status: RootDetector.SecurityStatus) {
        val messageRes = when (status) {
            RootDetector.SecurityStatus.ROOTED -> R.string.security_root_detected
            RootDetector.SecurityStatus.DEBUGGER_ATTACHED -> R.string.security_debugger_detected
            else -> R.string.security_tamper_detected
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.security_blocked_title)
            .setMessage(messageRes)
            .setCancelable(false)
            .setPositiveButton(R.string.action_exit) { _, _ -> finishAffinity() }
            .show()
    }
}
