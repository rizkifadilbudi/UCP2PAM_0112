package com.example.ucp2.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterResponse
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<LoginResponse>>(Resource.Idle)
    val loginState: StateFlow<Resource<LoginResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<RegisterResponse>>(Resource.Idle)
    val registerState: StateFlow<Resource<RegisterResponse>> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _loginState.value = Resource.Error("Format email tidak valid")
            return
        }
        if (password.isBlank()) {
            _loginState.value = Resource.Error("Password wajib diisi")
            return
        }

        viewModelScope.launch {
            _loginState.value = Resource.Loading
            _loginState.value = authRepository.login(cleanEmail, password)
        }
    }

    fun register(username: String, email: String, password: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        when {
            cleanUsername.length < 3 -> {
                _registerState.value = Resource.Error("Username minimal 3 karakter")
                return
            }
            cleanUsername.any { it.isWhitespace() } -> {
                _registerState.value = Resource.Error("Username tidak boleh mengandung spasi")
                return
            }
            cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                _registerState.value = Resource.Error("Format email tidak valid")
                return
            }
            password.length < 8 -> {
                _registerState.value = Resource.Error("Password minimal 8 karakter")
                return
            }
        }

        viewModelScope.launch {
            _registerState.value = Resource.Loading
            _registerState.value = authRepository.register(cleanUsername, cleanEmail, password)
        }
    }

    fun resetLoginState() {
        _loginState.value = Resource.Idle
    }

    fun resetRegisterState() {
        _registerState.value = Resource.Idle
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
