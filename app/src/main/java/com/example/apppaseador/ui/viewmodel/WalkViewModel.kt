package com.example.apppaseador.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppaseador.data.model.Walk
import com.example.apppaseador.data.model.WalkPhoto
import com.example.apppaseador.data.repository.WalkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WalkListState {
    object Idle : WalkListState()
    object Loading : WalkListState()
    data class Success(val walks: List<Walk>) : WalkListState()
    data class Error(val message: String) : WalkListState()
}

sealed class WalkActionState {
    object Idle : WalkActionState()
    object Loading : WalkActionState()
    data class Success(val walk: Walk) : WalkActionState()
    data class PhotoUploaded(val photo: WalkPhoto) : WalkActionState()
    data class Error(val message: String) : WalkActionState()
}

class WalkViewModel : ViewModel() {

    private val _pendingWalks = MutableStateFlow<WalkListState>(WalkListState.Idle)
    val pendingWalks: StateFlow<WalkListState> = _pendingWalks.asStateFlow()

    private val _acceptedWalks = MutableStateFlow<WalkListState>(WalkListState.Idle)
    val acceptedWalks: StateFlow<WalkListState> = _acceptedWalks.asStateFlow()

    private val _walkHistory = MutableStateFlow<WalkListState>(WalkListState.Idle)
    val walkHistory: StateFlow<WalkListState> = _walkHistory.asStateFlow()

    private val _walkActionState = MutableStateFlow<WalkActionState>(WalkActionState.Idle)
    val walkActionState: StateFlow<WalkActionState> = _walkActionState.asStateFlow()

    private val _selectedWalk = MutableStateFlow<Walk?>(null)
    val selectedWalk: StateFlow<Walk?> = _selectedWalk.asStateFlow()

    private val _walkPhotos = MutableStateFlow<List<WalkPhoto>>(emptyList())
    val walkPhotos: StateFlow<List<WalkPhoto>> = _walkPhotos.asStateFlow()

    // StateFlow para rastrear si hay paseos en curso
    private val _hasActiveWalks = MutableStateFlow(false)
    val hasActiveWalks: StateFlow<Boolean> = _hasActiveWalks.asStateFlow()

    fun loadPendingWalks() {
        viewModelScope.launch {
            _pendingWalks.value = WalkListState.Loading

            // Primero obtener el walker actual para filtrar
            val walkerResult = com.example.apppaseador.data.repository.WalkerRepository.getCurrentWalker()

            walkerResult.onSuccess { currentWalker ->
                val result = WalkRepository.getPendingWalks()
                result.onSuccess { walks ->
                    // Filtrar solo los paseos que pertenecen al walker actual
                    val myWalks = walks.filter { it.walker?.id == currentWalker.id }
                    _pendingWalks.value = WalkListState.Success(myWalks)
                }.onFailure { exception ->
                    _pendingWalks.value = WalkListState.Error(exception.message ?: "Error al cargar paseos pendientes")
                }
            }.onFailure { exception ->
                _pendingWalks.value = WalkListState.Error(exception.message ?: "Error al obtener información del paseador")
            }
        }
    }

    fun loadAcceptedWalks() {
        viewModelScope.launch {
            _acceptedWalks.value = WalkListState.Loading

            // Primero obtener el walker actual para filtrar
            val walkerResult = com.example.apppaseador.data.repository.WalkerRepository.getCurrentWalker()

            walkerResult.onSuccess { currentWalker ->
                val result = WalkRepository.getAcceptedWalks()
                result.onSuccess { walks ->
                    // Filtrar solo los paseos que pertenecen al walker actual
                    val myWalks = walks.filter { it.walker?.id == currentWalker.id }
                    _acceptedWalks.value = WalkListState.Success(myWalks)

                    // Actualizar si hay paseos en curso
                    _hasActiveWalks.value = myWalks.any { it.status == "in_progress" }
                }.onFailure { exception ->
                    _acceptedWalks.value = WalkListState.Error(exception.message ?: "Error al cargar paseos aceptados")
                }
            }.onFailure { exception ->
                _acceptedWalks.value = WalkListState.Error(exception.message ?: "Error al obtener información del paseador")
            }
        }
    }

    fun loadWalkHistory() {
        viewModelScope.launch {
            _walkHistory.value = WalkListState.Loading

            // Primero obtener el walker actual para filtrar
            val walkerResult = com.example.apppaseador.data.repository.WalkerRepository.getCurrentWalker()

            walkerResult.onSuccess { currentWalker ->
                val result = WalkRepository.getWalkHistory()
                result.onSuccess { walks ->
                    // Filtrar solo los paseos que pertenecen al walker actual
                    val myWalks = walks.filter { it.walker?.id == currentWalker.id }
                    _walkHistory.value = WalkListState.Success(myWalks)
                }.onFailure { exception ->
                    _walkHistory.value = WalkListState.Error(exception.message ?: "Error al cargar historial de paseos")
                }
            }.onFailure { exception ->
                _walkHistory.value = WalkListState.Error(exception.message ?: "Error al obtener información del paseador")
            }
        }
    }

    fun loadWalkById(id: Int) {
        viewModelScope.launch {
            val result = WalkRepository.getWalkById(id)
            result.onSuccess { walk ->
                _selectedWalk.value = walk
            }.onFailure {
                _selectedWalk.value = null
            }
        }
    }

    fun acceptWalk(id: Int) {
        viewModelScope.launch {
            _walkActionState.value = WalkActionState.Loading

            val result = WalkRepository.acceptWalk(id)
            result.onSuccess { walk ->
                _walkActionState.value = WalkActionState.Success(walk)
                loadPendingWalks()
                loadAcceptedWalks()
            }.onFailure { exception ->
                _walkActionState.value = WalkActionState.Error(exception.message ?: "Error al aceptar paseo")
            }
        }
    }

    fun rejectWalk(id: Int) {
        viewModelScope.launch {
            _walkActionState.value = WalkActionState.Loading

            val result = WalkRepository.rejectWalk(id)
            result.onSuccess { walk ->
                _walkActionState.value = WalkActionState.Success(walk)
                loadPendingWalks()
            }.onFailure { exception ->
                _walkActionState.value = WalkActionState.Error(exception.message ?: "Error al rechazar paseo")
            }
        }
    }

    fun startWalk(id: Int) {
        viewModelScope.launch {
            _walkActionState.value = WalkActionState.Loading

            val result = WalkRepository.startWalk(id)
            result.onSuccess { walk ->
                _walkActionState.value = WalkActionState.Success(walk)
                _selectedWalk.value = walk
                loadAcceptedWalks()

                _hasActiveWalks.value = true
            }.onFailure { exception ->
                _walkActionState.value = WalkActionState.Error(exception.message ?: "Error al iniciar paseo")
            }
        }
    }

    fun endWalk(id: Int) {
        viewModelScope.launch {
            _walkActionState.value = WalkActionState.Loading

            val result = WalkRepository.endWalk(id)
            result.onSuccess { walk ->
                _walkActionState.value = WalkActionState.Success(walk)
                _selectedWalk.value = walk
                loadAcceptedWalks()
                loadWalkHistory()
                val walkerResult = com.example.apppaseador.data.repository.WalkerRepository.getCurrentWalker()
                walkerResult.onSuccess { currentWalker ->
                    val acceptedResult = WalkRepository.getAcceptedWalks()
                    acceptedResult.onSuccess { walks ->
                        val myWalks = walks.filter { it.walker?.id == currentWalker.id }
                        _hasActiveWalks.value = myWalks.any { it.status == "in_progress" }
                    }
                }
            }.onFailure { exception ->
                _walkActionState.value = WalkActionState.Error(exception.message ?: "Error al finalizar paseo")
            }
        }
    }

    fun uploadWalkPhoto(id: Int, photoBase64: String) {
        viewModelScope.launch {
            try {
                _walkActionState.value = WalkActionState.Loading

                println("WalkViewModel: Iniciando subida de foto para walk $id")
                println("WalkViewModel: Tamaño de foto: ${photoBase64.length} caracteres")

                val result = WalkRepository.uploadWalkPhoto(id, photoBase64)
                result.onSuccess { photo ->
                    println("WalkViewModel: Foto subida exitosamente")
                    _walkActionState.value = WalkActionState.PhotoUploaded(photo)
                    loadWalkById(id)
                }.onFailure { exception ->
                    println("WalkViewModel: Error al subir foto: ${exception.message}")
                    exception.printStackTrace()
                    _walkActionState.value = WalkActionState.Error(exception.message ?: "Error al subir foto")
                }
            } catch (e: Exception) {
                println("WalkViewModel: Excepción capturada: ${e.message}")
                e.printStackTrace()
                _walkActionState.value = WalkActionState.Error("Error inesperado: ${e.message}")
            }
        }
    }

    fun resetActionState() {
        _walkActionState.value = WalkActionState.Idle
    }

    fun setSelectedWalk(walk: Walk?) {
        _selectedWalk.value = walk
    }

    fun loadWalkPhotos(walkId: Int) {
        viewModelScope.launch {
            try {
                println("WalkViewModel: Cargando fotos para walk $walkId")
                val result = WalkRepository.getWalkPhotos(walkId)
                result.onSuccess { photos ->
                    println("WalkViewModel: ${photos.size} fotos cargadas")
                    _walkPhotos.value = photos
                }.onFailure { exception ->
                    println("WalkViewModel: Error al cargar fotos: ${exception.message}")
                    _walkPhotos.value = emptyList()
                }
            } catch (e: Exception) {
                println("WalkViewModel: Excepción al cargar fotos: ${e.message}")
                _walkPhotos.value = emptyList()
            }
        }
    }
}

