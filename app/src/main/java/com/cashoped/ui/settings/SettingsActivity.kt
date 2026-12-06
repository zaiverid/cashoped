package com.cashoped.ui.settings

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivitySettingsBinding
import com.cashoped.utils.ThemeHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        when (app.securePrefs.themeMode) {
            ThemeHelper.MODE_LIGHT -> binding.rbThemeLight.isChecked = true
            ThemeHelper.MODE_DARK -> binding.rbThemeDark.isChecked = true
            else -> binding.rbThemeSystem.isChecked = true
        }

        binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.rbThemeLight -> ThemeHelper.MODE_LIGHT
                R.id.rbThemeDark -> ThemeHelper.MODE_DARK
                else -> ThemeHelper.MODE_SYSTEM
            }
            app.securePrefs.themeMode = mode
            ThemeHelper.applyTheme(mode)
        }

        binding.switchNotifTx.isChecked = app.securePrefs.notifTxEnabled
        binding.switchNotifPromo.isChecked = app.securePrefs.notifPromoEnabled

        binding.switchNotifTx.setOnCheckedChangeListener { _, isChecked ->
            app.securePrefs.notifTxEnabled = isChecked
        }
        binding.switchNotifPromo.setOnCheckedChangeListener { _, isChecked ->
            app.securePrefs.notifPromoEnabled = isChecked
        }

        binding.btnClearCache.setOnClickListener {
            cacheDir.deleteRecursively()
            Toast.makeText(this, R.string.settings_cache_cleared, Toast.LENGTH_SHORT).show()
        }
    }
}
