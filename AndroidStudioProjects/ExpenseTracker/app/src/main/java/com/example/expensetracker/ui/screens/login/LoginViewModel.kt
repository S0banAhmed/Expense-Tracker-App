package com.example.expensetracker.ui.screens.login

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class LoginUiState(
    val email        : String  = "",
    val password     : String  = "",
    val isLoading    : Boolean = false,
    val errorMessage : String? = null,
    val isLoggedIn   : Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChange(v: String) =
        _uiState.update { it.copy(email = v, errorMessage = null) }

    fun onPasswordChange(v: String) =
        _uiState.update { it.copy(password = v, errorMessage = null) }

    fun login() {
        val s = _uiState.value
        when {
            s.email.isBlank() || s.password.isBlank() ->
                _uiState.update { it.copy(errorMessage = "Please fill all fields") }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches() ->
                _uiState.update { it.copy(errorMessage = "Invalid email address") }
            s.password.length < 8 ->
                _uiState.update { it.copy(errorMessage = "Minimum 8 characters required") }
            else ->
                _uiState.update { it.copy(isLoggedIn = true) }
        }
    }
}