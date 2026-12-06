package com.cashoped.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cashoped.BuildConfig
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.auth.AuthResult
import com.cashoped.databinding.ActivityOtpBinding
import com.cashoped.ui.main.MainActivity
import kotlinx.coroutines.launch

class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private val app by lazy { application as CashopedApp }
    private var timer: CountDownTimer? = null
    private lateinit var identifier: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        identifier = intent.getStringExtra(EXTRA_IDENTIFIER).orEmpty()
        binding.tvOtpSubtitle.text = getString(R.string.otp_subtitle, identifier)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnVerifyOtp.setOnClickListener { verifyCode() }
        binding.btnResendOtp.setOnClickListener { resendCode() }

        startResendCountdown()
    }

    private fun selectedChannel(): String =
        if (binding.rbWhatsapp.isChecked) "WHATSAPP" else "SMS"

    private fun verifyCode() {
        val code = binding.etOtpCode.text?.toString()?.trim().orEmpty()
        if (code.length != BuildConfig.OTP_LENGTH || !code.all { it.isDigit() }) {
            binding.tvOtpError.text = getString(R.string.otp_invalid)
            binding.tvOtpError.visibility = View.VISIBLE
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            when (val result = app.authRepository.verifyOtp(identifier, code, selectedChannel())) {
                is AuthResult.Success -> {
                    setLoading(false)
                    startActivity(Intent(this@OtpActivity, MainActivity::class.java))
                    finishAffinity()
                }
                is AuthResult.Error -> {
                    setLoading(false)
                    binding.tvOtpError.text = if (result.isNetworkError) {
                        getString(R.string.error_network_offline)
                    } else {
                        result.message
                    }
                    binding.tvOtpError.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun resendCode() {
        lifecycleScope.launch {
            app.authRepository.resendOtp(identifier, selectedChannel())
            startResendCountdown()
        }
    }

    private fun startResendCountdown() {
        timer?.cancel()
        binding.btnResendOtp.isEnabled = false
        timer = object : CountDownTimer(60_000L, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                binding.btnResendOtp.text =
                    getString(R.string.otp_resend_in, (millisUntilFinished / 1000L).toInt())
            }

            override fun onFinish() {
                binding.btnResendOtp.isEnabled = true
                binding.btnResendOtp.text = getString(R.string.otp_btn_resend)
            }
        }.start()
    }

    private fun setLoading(loading: Boolean) {
        binding.pbOtp.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnVerifyOtp.isEnabled = !loading
        if (loading) binding.tvOtpError.visibility = View.GONE
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IDENTIFIER = "extra_identifier"
    }
}
