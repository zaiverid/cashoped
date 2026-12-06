package com.cashoped.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.auth.AuthResult
import com.cashoped.databinding.FragmentProfileBinding
import com.cashoped.model.User
import com.cashoped.ui.auth.LoginActivity
import com.cashoped.ui.settings.AboutActivity
import com.cashoped.ui.settings.LanguageActivity
import com.cashoped.ui.settings.SecurityActivity
import com.cashoped.ui.settings.SettingsActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val app by lazy { requireActivity().application as CashopedApp }
    private var currentUser: User? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            app.authRepository.observeCurrentUser().collectLatest { user ->
                currentUser = user
                binding.tvProfileName.text = user?.fullName ?: getString(R.string.app_name)
                binding.tvProfileContact.text = user?.email ?: user?.phone ?: ""
                binding.tvKycBadge.setText(
                    if (user?.kycVerified == true) R.string.profile_kyc_badge_verified
                    else R.string.profile_kyc_badge_unverified
                )
            }
        }

        binding.btnEditProfile.setOnClickListener { showEditProfileDialog() }
        binding.menuSecurity.setOnClickListener {
            startActivity(Intent(requireContext(), SecurityActivity::class.java))
        }
        binding.menuLanguage.setOnClickListener {
            startActivity(Intent(requireContext(), LanguageActivity::class.java))
        }
        binding.menuSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
        binding.menuAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AboutActivity::class.java))
        }
        binding.btnLogout.setOnClickListener { confirmLogout() }
    }

    private fun showEditProfileDialog() {
        val user = currentUser
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val etName = EditText(requireContext()).apply {
            hint = getString(R.string.auth_full_name)
            setText(user?.fullName.orEmpty())
        }
        val etEmail = EditText(requireContext()).apply {
            hint = getString(R.string.auth_email)
            setText(user?.email.orEmpty())
        }
        val etPhone = EditText(requireContext()).apply {
            hint = getString(R.string.auth_phone)
            setText(user?.phone.orEmpty())
        }
        container.addView(etName)
        container.addView(etEmail)
        container.addView(etPhone)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.profile_edit)
            .setView(container)
            .setPositiveButton(R.string.action_save) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val res = app.authRepository.updateProfile(
                        etName.text.toString(),
                        etEmail.text.toString(),
                        etPhone.text.toString()
                    )
                    val msgRes = if (res is AuthResult.Success) R.string.profile_updated else R.string.error_generic
                    Toast.makeText(requireContext(), msgRes, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.profile_menu_logout)
            .setMessage(R.string.profile_logout_confirm)
            .setPositiveButton(R.string.profile_menu_logout) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    app.authRepository.logout()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finishAffinity()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
