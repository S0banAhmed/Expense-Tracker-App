package com.example.expense_tracker

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.expense_tracker.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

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
                    // Update Local Storage
                    preferenceManager.userName = newName
                    
                    // Update Firebase Profile
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(newName)
                        .build()

                    auth.currentUser?.updateProfile(profileUpdates)
                        ?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                updateUI()
                                Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Failed to update profile: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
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
        
        val ivCurrent = dialogView.findViewById<ImageView>(R.id.iv_show_current_password)
        val ivNew = dialogView.findViewById<ImageView>(R.id.iv_show_new_password)
        val ivConfirm = dialogView.findViewById<ImageView>(R.id.iv_show_confirm_password)

        var isCurrentVisible = false
        var isNewVisible = false
        var isConfirmVisible = false

        ivCurrent?.setOnClickListener {
            isCurrentVisible = !isCurrentVisible
            toggleVisibility(currentPasswordInput, ivCurrent, isCurrentVisible)
        }
        ivNew?.setOnClickListener {
            isNewVisible = !isNewVisible
            toggleVisibility(newPasswordInput, ivNew, isNewVisible)
        }
        ivConfirm?.setOnClickListener {
            isConfirmVisible = !isConfirmVisible
            toggleVisibility(confirmPasswordInput, ivConfirm, isConfirmVisible)
        }

        val forgotPasswordText = dialogView.findViewById<TextView>(R.id.tv_forgot_password_link) ?: TextView(requireContext())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Update", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            val updateButton = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            updateButton.setOnClickListener {
                val currentPassword = currentPasswordInput.text.toString()
                val newPassword = newPasswordInput.text.toString()
                val confirmPassword = confirmPasswordInput.text.toString()
                
                val userEmail = auth.currentUser?.email ?: preferenceManager.userEmail ?: ""
                if (userEmail.isEmpty()) {
                    Toast.makeText(requireContext(), "User session error. Please login again.", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    return@setOnClickListener
                }

                if (!preferenceManager.checkCredentials(userEmail, currentPassword)) {
                    Toast.makeText(requireContext(), "Incorrect current password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (newPassword.length < 8) {
                    Toast.makeText(requireContext(), "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                } else if (newPassword != confirmPassword) {
                    Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else {
                    preferenceManager.updatePassword(userEmail, newPassword)
                    auth.currentUser?.updatePassword(newPassword)?.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(requireContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Local update done. Cloud error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                    dialog.dismiss()
                }
            }
        }
        
        forgotPasswordText.setOnClickListener {
            val email = auth.currentUser?.email ?: preferenceManager.userEmail ?: ""
            if (email.isNotEmpty()) {
                sendResetEmail(email)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Email not found. Please login again.", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun toggleVisibility(editText: EditText, imageView: ImageView, isVisible: Boolean) {
        if (isVisible) {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            imageView.setImageResource(R.drawable.ic_visibility_off)
        } else {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            imageView.setImageResource(R.drawable.ic_visibility)
        }
        editText.setSelection(editText.text.length)
    }

    private fun sendResetEmail(email: String) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(requireContext(), "Reset link sent to $email. Please check your inbox.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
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
