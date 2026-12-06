package com.cashoped.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.cashoped.BuildConfig
import com.cashoped.R
import com.cashoped.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.tvAboutVersion.text = getString(R.string.app_version_label, BuildConfig.VERSION_NAME)
    }
}
