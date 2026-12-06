package com.cashoped.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.cashoped.BuildConfig
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.auth.AuthResult
import com.cashoped.databinding.ActivityLoginBinding
import com.cashoped.ui.main.MainActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupOptionalSignInMethods()
        setupListeners()
    }

    private fun setupOptionalSignInMethods() {
        binding.btnGoogleLogin.visibility =
            if (BuildConfig.ENABLE_GOOGLE_LOGIN) View.VISIBLE else View.GONE

        val canBiometric = BuildConfig.ENABLE_BIOMETRIC &&
            app.securePrefs.biometricEnabled &&
            app.securePrefs.refreshToken != null &&
            BiometricManager.from(this).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            ) == BiometricManager.BIOMETRIC_SUCCESS

        binding.btnBiometricLogin.visibility = if (canBiometric) View.VISIBLE else View.GONE
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener { attemptPasswordLogin() }
        binding.btnBiometricLogin.setOnClickListener { launchBiometricPrompt() }
        binding.btnGoogleLogin.setOnClickListener { launchGoogleSignIn() }
        binding.tvForgotPassword.setOnClickListener { showForgotPasswordDialog() }
        binding.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptPasswordLogin() {
        val identifier = binding.etIdentifier.text?.toString().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (!app.authRepository.isValidEmailOrPhone(identifier)) {
            showError(getString(R.string.auth_error_invalid_email_phone))
            return
        }
        if (password.length < 8) {
            showError(getString(R.string.auth_error_password_short))
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            when (val result = app.authRepository.login(identifier, password)) {
                is AuthResult.Success -> {
                    setLoading(false)
                    if (result.data.requiresOtp) {
                        startActivity(
                            Intent(this@LoginActivity, OtpActivity::class.java)
                                .putExtra(OtpActivity.EXTRA_IDENTIFIER, identifier)
                        )
                    } else {
                        navigateToMain()
                    }
                }
                is AuthResult.Error -> {
                    setLoading(false)
                    val msg = if (result.isNetworkError) getString(R.string.error_network_offline)
                    else result.message
                    showError(msg)
                }
            }
        }
    }

    private fun launchBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    lifecycleScope.launch {
                        setLoading(true)
                        val refreshed = app.authRepository.refreshSessionIfNeeded()
                        setLoading(false)
                        if (refreshed) {
                            app.securePrefs.lastActiveTimestamp = System.currentTimeMillis()
                            navigateToMain()
                        } else {
                            showError(getString(R.string.error_session_expired))
                        }
                    }
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_prompt_title))
            .setSubtitle(getString(R.string.biometric_prompt_subtitle))
            .setNegativeButtonText(getString(R.string.biometric_prompt_negative))
            .build()
        prompt.authenticate(info)
    }

    private fun launchGoogleSignIn() {
        lifecycleScope.launch {
            try {
                val credentialManager = CredentialManager.create(this@LoginActivity)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(BuildConfig.APP_BASE_URL)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(this@LoginActivity, request)
                val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
                setLoading(true)
                when (val authRes = app.authRepository.loginWithGoogle(credential.idToken)) {
                    is AuthResult.Success -> {
                        setLoading(false)
                        navigateToMain()
                    }
                    is AuthResult.Error -> {
                        setLoading(false)
                        showError(authRes.message)
                    }
                }
            } catch (_: Exception) {
                showError(getString(R.string.error_generic))
            }
        }
    }

    private fun showForgotPasswordDialog() {
        val input = EditText(this).apply {
            hint = getString(R.string.auth_email_or_phone)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.auth_forgot_password)
            .setView(input)
            .setPositiveButton(R.string.action_confirm) { _, _ ->
                val target = input.text?.toString().orEmpty()
                if (app.authRepository.isValidEmailOrPhone(target)) {
                    lifecycleScope.launch {
                        app.authRepository.forgotPassword(target)
                        Toast.makeText(this@LoginActivity, R.string.auth_forgot_sent, Toast.LENGTH_LONG).show()
                    }
                } else {
                    showError(getString(R.string.auth_error_invalid_email_phone))
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun setLoading(loading: Boolean) {
        binding.pbLogin.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
        if (loading) binding.tvLoginError.visibility = View.GONE
    }

    private fun showError(msg: String) {
        binding.tvLoginError.text = msg
        binding.tvLoginError.visibility = View.VISIBLE
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
