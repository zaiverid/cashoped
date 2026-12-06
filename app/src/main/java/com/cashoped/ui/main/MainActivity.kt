package com.cashoped.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivityMainBinding
import com.cashoped.ui.auth.LoginActivity
import com.cashoped.ui.history.HistoryFragment
import com.cashoped.ui.ppob.PpobFragment
import com.cashoped.ui.profile.ProfileFragment
import com.cashoped.ui.topup.TopUpGameFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val app by lazy { application as CashopedApp }

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNav()
        if (savedInstanceState == null) {
            switchFragment(HomeFragment())
        }
        requestNotificationPermissionIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        if (!app.authRepository.isLoggedIn() || app.securePrefs.isSessionTimedOut()) {
            app.securePrefs.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        } else {
            app.securePrefs.lastActiveTimestamp = System.currentTimeMillis()
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        app.securePrefs.lastActiveTimestamp = System.currentTimeMillis()
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(HomeFragment())
                R.id.nav_topup -> switchFragment(TopUpGameFragment())
                R.id.nav_history -> switchFragment(HistoryFragment())
                R.id.nav_profile -> switchFragment(ProfileFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }
    }

    fun openTab(menuItemId: Int) {
        binding.bottomNavigation.selectedItemId = menuItemId
    }

    fun openPpobWithCategory(category: String) {
        val fragment = PpobFragment.newInstance(category)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack("ppob")
            .commit()
    }

    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
