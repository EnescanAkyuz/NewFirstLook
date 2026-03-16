package com.crosshyper.firstlook.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crosshyper.firstlook.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false)

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    sealed class UiEvent {
        object Success : UiEvent()
        data class Error(val message: String) : UiEvent()
    }

    fun onLoginClick() {
        viewModelScope.launch {
            isLoading = true
            val result = authRepository.login(email, password)
            isLoading = false
            if (result.isSuccess) {
                _eventFlow.emit(UiEvent.Success)
            } else {
                _eventFlow.emit(UiEvent.Error(result.exceptionOrNull()?.message ?: "Login failed"))
            }
        }
    }

    fun onGoogleSignIn(idToken: String) {
        viewModelScope.launch {
            isLoading = true
            val result = authRepository.signInWithGoogle(idToken)
            isLoading = false
            if (result.isSuccess) {
                _eventFlow.emit(UiEvent.Success)
            } else {
                _eventFlow.emit(UiEvent.Error(result.exceptionOrNull()?.message ?: "Google Login failed"))
            }
        }
    }
}
