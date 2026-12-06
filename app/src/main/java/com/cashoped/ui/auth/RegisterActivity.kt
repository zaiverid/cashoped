package com.cashoped.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.auth.AuthResult
import com.cashoped.databinding.ActivityRegisterBinding
import com.cashoped.ui.main.MainActivity
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.tvGoLogin.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { attemptRegister() }
    }

    private fun attemptRegister() {
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirmPassword.text?.toString().orEmpty()

        if (fullName.length < 2 ||
            !app.authRepository.isValidEmailOrPhone(email) ||
            !app.authRepository.isValidEmailOrPhone(phone)
        ) {
            showError(getString(R.string.error_invalid_input))
            return
        }
        if (password.length < 8) {
            showError(getString(R.string.auth_error_password_short))
            return
        }
        if (password != confirm) {
            showError(getString(R.string.auth_error_password_mismatch))
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            when (val result = app.authRepository.register(fullName, email, phone, password)) {
                is AuthResult.Success -> {
                    setLoading(false)
                    if (result.data.requiresOtp) {
                        startActivity(
                            Intent(this@RegisterActivity, OtpActivity::class.java)
                                .putExtra(OtpActivity.EXTRA_IDENTIFIER, phone)
                        )
                        finish()
                    } else {
                        startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                        finishAffinity()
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

    private fun setLoading(loading: Boolean) {
        binding.pbRegister.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
        if (loading) binding.tvRegisterError.visibility = View.GONE
    }

    private fun showError(msg: String) {
        binding.tvRegisterError.text = msg
        binding.tvRegisterError.visibility = View.VISIBLE
    }
}
