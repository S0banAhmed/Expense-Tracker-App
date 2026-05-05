package com.example.expensetracker.ui.screens.signup

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SignupUiState(
    val fullName     : String  = "",
    val email        : String  = "",
    val password     : String  = "",
    val errorMessage : String? = null,
    val isSignedUp   : Boolean = false
)

@HiltViewModel
class SignupViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState = _uiState.asStateFlow()

    fun onFullNameChange(v: String) = _uiState.update { it.copy(fullName = v, errorMessage = null) }
    fun onEmailChange(v: String)    = _uiState.update { it.copy(email = v, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, errorMessage = null) }

    fun signup() {
        val s = _uiState.value
        when {
            s.fullName.isBlank() ->
                _uiState.update { it.copy(errorMessage = "Full name is required") }
            s.email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches() ->
                _uiState.update { it.copy(errorMessage = "Enter a valid email") }
            s.password.length < 12 ->
                _uiState.update { it.copy(errorMessage = "Minimum 12 characters required") }
            else ->
                _uiState.update { it.copy(isSignedUp = true) }
        }
    }
}