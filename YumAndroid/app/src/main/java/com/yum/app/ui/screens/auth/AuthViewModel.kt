package com.yum.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yum.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthUiState.Loading
        repository.signIn(email, password)
            .onSuccess { _state.value = AuthUiState.Success }
            .onFailure { _state.value = AuthUiState.Error(it.message ?: "Sign in failed") }
    }

    fun signUp(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthUiState.Loading
        repository.signUp(email, password)
            .onSuccess { _state.value = AuthUiState.Success }
            .onFailure { _state.value = AuthUiState.Error(it.message ?: "Sign up failed") }
    }
}
