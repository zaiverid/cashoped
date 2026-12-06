package com.cashoped.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.cashoped.BuildConfig
import com.cashoped.CashopedApp
import com.cashoped.databinding.ActivitySecurityBinding
import com.cashoped.ui.payment.PinDialogHelper

class SecurityActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecurityBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecurityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnManagePin.setOnClickListener {
            PinDialogHelper.showPinSetupDialog(this, app.pinManager)
        }

        binding.switchBiometric.isEnabled = BuildConfig.ENABLE_BIOMETRIC
        binding.switchBiometric.isChecked = app.securePrefs.biometricEnabled
        binding.switchBiometric.setOnCheckedChangeListener { _, isChecked ->
            app.securePrefs.biometricEnabled = isChecked
        }

        binding.switch2fa.isEnabled = BuildConfig.ENABLE_2FA
        binding.switch2fa.isChecked = app.securePrefs.twoFaEnabled
        binding.switch2fa.setOnCheckedChangeListener { _, isChecked ->
            app.securePrefs.twoFaEnabled = isChecked
        }
    }
}
