package com.example.apppaseador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppaseador.data.model.Walker
import com.example.apppaseador.data.repository.AuthRepository
import com.example.apppaseador.data.repository.WalkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WalkerState {
    object Idle : WalkerState()
    object Loading : WalkerState()
    data class Success(val walker: Walker) : WalkerState()
    data class Error(val message: String) : WalkerState()
}

class WalkerViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _walkerState = MutableStateFlow<WalkerState>(WalkerState.Idle)
    val walkerState: StateFlow<WalkerState> = _walkerState.asStateFlow()

    private val _isAvailable = MutableStateFlow(false)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    init {
        loadAvailability()
    }

    private fun loadAvailability() {
        viewModelScope.launch {
            authRepository.getAvailability().collect { available ->
                _isAvailable.value = available
            }
        }
    }

    @Suppress("unused")
    fun loadCurrentWalker() {
        viewModelScope.launch {
            _walkerState.value = WalkerState.Loading

            val result = WalkerRepository.getCurrentWalker()
            result.onSuccess { walker ->
                _isAvailable.value = walker.available
                authRepository.saveAvailability(walker.available)
                _walkerState.value = WalkerState.Success(walker)
            }.onFailure { exception ->
                val errorMessage = exception.message ?: "Error al cargar perfil"
                _walkerState.value = WalkerState.Error(errorMessage)
                println("Error loadCurrentWalker: $errorMessage")
            }
        }
    }

    fun updateAvailability(available: Boolean) {
        viewModelScope.launch {
            _walkerState.value = WalkerState.Loading

            // Guardar el estado anterior por si falla
            val previousState = _isAvailable.value

            val result = WalkerRepository.updateAvailability(available)
            result.onSuccess { walker ->
                _isAvailable.value = walker.available
                authRepository.saveAvailability(walker.available)
                _walkerState.value = WalkerState.Success(walker)
            }.onFailure { exception ->
                // Revertir al estado anterior si falla
                _isAvailable.value = previousState
                val errorMessage = exception.message ?: "Error al actualizar disponibilidad"
                _walkerState.value = WalkerState.Error(errorMessage)
                // Log para debug
                println("Error updateAvailability: $errorMessage")
            }
        }
    }

    fun updateLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            WalkerRepository.updateLocation(latitude, longitude)
        }
    }
}

