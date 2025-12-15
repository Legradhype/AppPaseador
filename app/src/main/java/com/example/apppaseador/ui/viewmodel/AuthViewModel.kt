package com.example.apppaseador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppaseador.data.api.RetrofitClient
import com.example.apppaseador.data.model.LoginRequest
import com.example.apppaseador.data.model.LoginResponse
import com.example.apppaseador.data.model.RegisterRequest
import com.example.apppaseador.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val response: LoginResponse) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    init {
        checkAuthentication()
    }

    private fun checkAuthentication() {
        viewModelScope.launch {
            try {
                authRepository.getToken().collect { token ->
                    if (!token.isNullOrEmpty()) {
                        RetrofitClient.setAuthToken(token)
                        _isAuthenticated.value = true
                        val preview = if (token.length > 20) token.take(20) else token
                        println("Token loaded from DataStore: $preview...")
                    } else {
                        RetrofitClient.setAuthToken(null)
                        _isAuthenticated.value = false
                        println("No token found in DataStore")
                    }
                }
            } catch (e: Exception) {
                println("Error checking authentication: ${e.message}")
                e.printStackTrace()
                RetrofitClient.setAuthToken(null)
                _isAuthenticated.value = false
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val response = RetrofitClient.apiService.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!

                    // Validar que el token no sea null
                    if (loginResponse.token.isNullOrEmpty()) {
                        _authState.value = AuthState.Error("Token inválido recibido del servidor")
                        return@launch
                    }

                    authRepository.saveToken(loginResponse.token!!)
                    RetrofitClient.setAuthToken(loginResponse.token!!)
                    _authState.value = AuthState.Success(loginResponse)
                    _isAuthenticated.value = true
                } else {
                    val errorMessage = try {
                        response.errorBody()?.string() ?: "Credenciales inválidas"
                    } catch (e: Exception) {
                        "Credenciales inválidas"
                    }
                    _authState.value = AuthState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error de conexión")
                e.printStackTrace()
            }
        }
    }

    fun register(email: String, fullName: String, password: String, priceHour: String = "50 Bs/hora") {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val response = RetrofitClient.apiService.register(
                    RegisterRequest(fullName, email, password, priceHour)
                )

                if (response.isSuccessful && response.body() != null) {
                    val walker = response.body()!!

                    // Registro exitoso - crear una respuesta temporal para mostrar éxito
                    // El usuario debe hacer login después
                    _authState.value = AuthState.Success(
                        LoginResponse(
                            token = null, // No hay token en el registro
                            walker = walker
                        )
                    )
                } else {
                    val errorMessage = try {
                        response.errorBody()?.string() ?: "Error en el registro"
                    } catch (e: Exception) {
                        "Error en el registro"
                    }
                    _authState.value = AuthState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error de conexión")
                e.printStackTrace()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.clearToken()
            RetrofitClient.setAuthToken(null)
            _isAuthenticated.value = false
            _authState.value = AuthState.Idle
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}

