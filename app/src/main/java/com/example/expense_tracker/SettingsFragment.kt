package com.example.expense_tracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.expense_tracker.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferenceManager: PreferenceManager
    private val viewModel: TransactionViewModel by viewModels()
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        auth = FirebaseAuth.getInstance()

        updateUI()

        binding.itemPersonalInfo.root.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }
        
        binding.itemChangePassword.root.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.itemTheme.root.setOnClickListener {
            showThemeSelectionDialog()
        }
    }

    private fun updateUI() {
        binding.tvProfileName.text = auth.currentUser?.displayName ?: preferenceManager.userName ?: "User"
        
        // Setup Account Settings Item
        binding.itemPersonalInfo.apply {
            ivItemIcon.setImageResource(R.drawable.ic_profile)
            tvItemTitle.text = getString(R.string.personal_info)
            tvItemDesc.text = getString(R.string.personal_info_desc)
        }
        
        // Setup Theme Item
        binding.itemTheme.apply {
            ivItemIcon.setImageResource(R.drawable.ic_brightness)
            tvItemTitle.text = getString(R.string.theme_toggle)
            tvItemDesc.text = when (preferenceManager.theme) {
                AppCompatDelegate.MODE_NIGHT_NO -> "Light"
                AppCompatDelegate.MODE_NIGHT_YES -> "Dark"
                else -> "System Default"
            }
        }
        
        // Setup Security Item
        binding.itemChangePassword.apply {
            ivItemIcon.setImageResource(R.drawable.ic_lock)
            tvItemTitle.text = getString(R.string.change_password)
            tvItemDesc.text = getString(R.string.password_last_updated)
        }
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null)
        val nameInput = dialogView.findViewById<EditText>(R.id.et_edit_name)

        nameInput.setText(auth.currentUser?.displayName ?: preferenceManager.userName)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = nameInput.text.toString().trim()
                if (newName.isNotEmpty()) {
                    preferenceManager.userName = newName
                    updateUI()
                    Toast.makeText(requireContext(), "Profile updated locally", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showThemeSelectionDialog() {
        val themes = arrayOf("System Default", "Light", "Dark")
        val checkedItem = when (preferenceManager.theme) {
            AppCompatDelegate.MODE_NIGHT_NO -> 1
            AppCompatDelegate.MODE_NIGHT_YES -> 2
            else -> 0
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Choose Theme")
            .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                val mode = when (which) {
                    1 -> AppCompatDelegate.MODE_NIGHT_NO
                    2 -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
                preferenceManager.theme = mode
                AppCompatDelegate.setDefaultNightMode(mode)
                updateUI()
                dialog.dismiss()
            }
            .show()
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null)
        val currentPasswordInput = dialogView.findViewById<EditText>(R.id.et_current_password)
        val newPasswordInput = dialogView.findViewById<EditText>(R.id.et_new_password)
        val confirmPasswordInput = dialogView.findViewById<EditText>(R.id.et_confirm_new_password)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val currentPassword = currentPasswordInput.text.toString()
                val newPassword = newPasswordInput.text.toString()
                val confirmPassword = confirmPasswordInput.text.toString()
                
                val userEmail = preferenceManager.userEmail ?: ""
                if (userEmail.isEmpty()) {
                    Toast.makeText(requireContext(), "User session error. Please login again.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Check if current password is correct locally
                if (!preferenceManager.checkCredentials(userEmail, currentPassword)) {
                    Toast.makeText(requireContext(), "Incorrect current password", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newPassword.length < 8) {
                    Toast.makeText(requireContext(), "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                } else if (newPassword != confirmPassword) {
                    Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else {
                    // Update password locally in PreferenceManager
                    preferenceManager.updatePassword(userEmail, newPassword)
                    Toast.makeText(requireContext(), "Password updated successfully", Toast.LENGTH_SHORT).show()

                    // Also try to update in Firebase if user is logged in there
                    auth.currentUser?.updatePassword(newPassword)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {
        auth.signOut()
        preferenceManager.isLoggedIn = false
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, true)
            .build()
        findNavController().navigate(R.id.FirstFragment, null, navOptions)
        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
