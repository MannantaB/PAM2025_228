package com.example.drincker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drincker.data.local.TokenManager
import com.example.drincker.data.model.AuthResponse
import com.example.drincker.data.repository.AuthRepository
import com.example.drincker.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val authResponse: AuthResponse? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
): ViewModel(){
    private val _loginState = MutableStateFlow(AuthState())
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(AuthState())
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            val token = tokenManager.getToken().first()
            _isLoggedIn.value = !token.isNullOrEmpty()
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authRepository.login(email, password).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _loginState.value = AuthState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _loginState.value = AuthState(
                            isSuccess = true,
                            authResponse = result.data
                        )
                        _isLoggedIn.value = true
                    }
                    is Resource.Error -> {
                        _loginState.value = AuthState(error = result.message)
                    }
                }
            }
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            authRepository.register(email, password).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _registerState.value = AuthState(isLoading = true)
                    }
                    is Resource.Success -> {
                        _registerState.value = AuthState(
                            isSuccess = true,
                            authResponse = result.data
                        )
                        _isLoggedIn.value = true
                    }
                    is Resource.Error -> {
                        _registerState.value = AuthState(error = result.message)
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isLoggedIn.value = false
            _loginState.value = AuthState()
            _registerState.value = AuthState()
        }
    }

    fun resetLoginState() {
        _loginState.value = AuthState()
    }

    fun resetRegisterState() {
        _registerState.value = AuthState()
    }
}