package com.ideatech.ecoscan.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideatech.ecoscan.data.PuntosData
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.api.PointsHttpService
import com.ideatech.ecoscan.config.ApiConfig
import com.ideatech.ecoscan.repository.PointsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PointsState {
    object Loading : PointsState()
    data class Success(val puntos: PuntosData) : PointsState()
    data class Error(val message: String) : PointsState()
}

sealed class RedeemUiState {
    object Idle : RedeemUiState()
    object Loading : RedeemUiState()
    data class Success(val message: String, val captura: com.ideatech.ecoscan.data.Captura, val material: com.ideatech.ecoscan.data.Material, val categoria: com.ideatech.ecoscan.data.Categoria, val puntajeAdicional: Int) : RedeemUiState()
    data class Error(val message: String) : RedeemUiState()
}

class PointsViewModel(context: Context) : ViewModel() {
    companion object {
        private const val TAG = "PointsViewModel"
    }
    
    private val pointsRepository = PointsRepository(context)
    private val sessionManager = SessionManager(context)
    
    private val _pointsState = MutableStateFlow<PointsState>(PointsState.Loading)
    val pointsState: StateFlow<PointsState> = _pointsState.asStateFlow()
    
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _redeemState = MutableStateFlow<RedeemUiState>(RedeemUiState.Idle)
    val redeemState: StateFlow<RedeemUiState> = _redeemState.asStateFlow()

    private val pointsHttpService: PointsHttpService = PointsHttpService()
    
    init {
        loadPoints()
    }
    
    fun loadPoints() {
        viewModelScope.launch {
            _pointsState.value = PointsState.Loading
            
            // Siempre verificar puntos locales primero
            val localPoints = sessionManager.getUserPoints()
            
            // Si hay puntos locales, mostrarlos
            if (sessionManager.hasUserPoints()) {
                _pointsState.value = PointsState.Success(localPoints)
            }
            
            // Verificar si hay token de acceso para actualizar desde el servidor
            val token = sessionManager.getAccessToken()
            if (token.isNullOrBlank()) {
                // Si no hay token y no hay puntos locales, mostrar mensaje de bienvenida
                if (!sessionManager.hasUserPoints()) {
                    _pointsState.value = PointsState.Error("No hay token de acceso")
                }
                return@launch
            }
            
            // Intentar obtener puntos del servidor
            val result = pointsRepository.getCurrentPoints()
            result.fold(
                onSuccess = { puntos ->
                    _pointsState.value = PointsState.Success(puntos)
                },
                onFailure = { exception ->
                    // Si falla la API pero hay puntos locales, mantener los locales
                    if (sessionManager.hasUserPoints()) {
                        _pointsState.value = PointsState.Success(localPoints)
                    } else {
                        _pointsState.value = PointsState.Error(exception.message ?: "Error al obtener puntos")
                    }
                }
            )
        }
    }
    
    fun refreshPoints() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadPoints()
            _isRefreshing.value = false
        }
    }
    
    fun getTotalPoints(): Int {
        return when (val state = _pointsState.value) {
            is PointsState.Success -> {
                state.puntos.aprovechables + state.puntos.noAprovechables + state.puntos.papel
            }
            else -> 0
        }
    }
    
    // Método para obtener puntos locales si no hay conexión
    fun getLocalPoints(): PuntosData {
        return sessionManager.getUserPoints()
    }

    fun redeemCode(code: String) {
        viewModelScope.launch {
            Log.d(TAG, "=== INICIANDO CANJEO DE CÓDIGO ===")
            Log.d(TAG, "Código a canjear: '$code'")
            
            val token = sessionManager.getAccessToken()
            val user = sessionManager.getUserData()
            
            Log.d(TAG, "Datos de sesión:")
            Log.d(TAG, "  - Token: ${if (token.isNullOrBlank()) "VACÍO" else "Bearer $token"}")
            Log.d(TAG, "  - Usuario: ${user?.name ?: "NULL"}")
            Log.d(TAG, "  - ID Usuario: ${user?.id ?: "NULL"}")
            
            if (token.isNullOrBlank() || user == null) {
                Log.e(TAG, "❌ Sesión no válida - Token o usuario faltante")
                _redeemState.value = RedeemUiState.Error("Sesión no válida")
                return@launch
            }
            
            val userId = user.id.toIntOrNull()
            if (userId == null) {
                Log.e(TAG, "❌ ID de usuario inválido: ${user.id}")
                _redeemState.value = RedeemUiState.Error("ID de usuario inválido")
                return@launch
            }
            
            Log.d(TAG, "URL del endpoint: ${ApiConfig.BASE_URL}api/capturas/canjear")
            Log.d(TAG, "Datos a enviar:")
            Log.d(TAG, "  - codigo: '${code.trim()}'")
            Log.d(TAG, "  - idusuario: $userId")
            
            _redeemState.value = RedeemUiState.Loading
            
            try {
                Log.d(TAG, "Realizando llamada a la API...")
                val result = pointsHttpService.redeemCode(
                    token = token,
                    codigo = code.trim(),
                    idUsuario = userId
                )
                
                result.fold(
                    onSuccess = { redeemResponse ->
                        Log.d(TAG, "✅ RESPUESTA EXITOSA: ${redeemResponse.message}")
                        Log.d(TAG, "Material: ${redeemResponse.material.material}")
                        Log.d(TAG, "Categoría: ${redeemResponse.categoria.categoria}")
                        Log.d(TAG, "Puntos adicionales: ${redeemResponse.puntaje_adicional}")
                        _redeemState.value = RedeemUiState.Success(
                            redeemResponse.message,
                            redeemResponse.captura,
                            redeemResponse.material,
                            redeemResponse.categoria,
                            redeemResponse.puntaje_adicional
                        )
                        // No llamar loadPoints() aquí para evitar refrescar la ventana flotante
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "❌ ERROR EN LA RESPUESTA: ${exception.message}", exception)
                        _redeemState.value = RedeemUiState.Error("Error de conexión: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "💥 EXCEPCIÓN en redeemCode: ${e.message}", e)
                _redeemState.value = RedeemUiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun resetRedeemState() {
        _redeemState.value = RedeemUiState.Idle
    }
    data class Event<T>(private val content: T) {
        private var hasBeenHandled = false
        fun getContentIfNotHandled(): T? {
            return if (hasBeenHandled) {
                null
            } else {
                hasBeenHandled = true
                content
            }
        }
        fun peekContent(): T = content
    }
}
