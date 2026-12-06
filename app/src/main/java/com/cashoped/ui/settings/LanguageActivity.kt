package com.cashoped.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.cashoped.R
import com.cashoped.databinding.ActivityLanguageBinding
import com.cashoped.utils.LocaleHelper

class LanguageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLanguageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val current = LocaleHelper.getCurrentLanguageCode()
        if (current == LocaleHelper.LANG_IN) {
            binding.rbIndonesian.isChecked = true
        } else {
            binding.rbEnglish.isChecked = true
        }

        binding.rgLanguage.setOnCheckedChangeListener { _, checkedId ->
            val chosen = if (checkedId == R.id.rbIndonesian) LocaleHelper.LANG_IN else LocaleHelper.LANG_EN
            if (chosen != LocaleHelper.getCurrentLanguageCode()) {
                LocaleHelper.setLanguage(chosen)
            }
        }
    }
}
