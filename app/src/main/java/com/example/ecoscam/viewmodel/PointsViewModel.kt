package com.example.ecoscam.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecoscam.data.PuntosData
import com.example.ecoscam.data.SessionManager
import com.example.ecoscam.api.RedeemApiService
import com.example.ecoscam.config.ApiConfig
import com.example.ecoscam.repository.PointsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

sealed class PointsState {
    object Loading : PointsState()
    data class Success(val puntos: PuntosData) : PointsState()
    data class Error(val message: String) : PointsState()
}

sealed class RedeemUiState {
    object Idle : RedeemUiState()
    object Loading : RedeemUiState()
    data class Success(val message: String) : RedeemUiState()
    data class Error(val message: String) : RedeemUiState()
}

class PointsViewModel(context: Context) : ViewModel() {
    private val pointsRepository = PointsRepository(context)
    private val sessionManager = SessionManager(context)
    
    private val _pointsState = MutableStateFlow<PointsState>(PointsState.Loading)
    val pointsState: StateFlow<PointsState> = _pointsState.asStateFlow()
    
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _redeemState = MutableStateFlow<RedeemUiState>(RedeemUiState.Idle)
    val redeemState: StateFlow<RedeemUiState> = _redeemState.asStateFlow()

    private val redeemApiService: RedeemApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RedeemApiService::class.java)
    }
    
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
            val token = sessionManager.getAccessToken()
            val user = sessionManager.getUserData()
            if (token.isNullOrBlank() || user == null) {
                _redeemState.value = RedeemUiState.Error("Sesión no válida")
                return@launch
            }
            val userId = user.id.toIntOrNull()
            if (userId == null) {
                _redeemState.value = RedeemUiState.Error("ID de usuario inválido")
                return@launch
            }
            _redeemState.value = RedeemUiState.Loading
            try {
                val resp = redeemApiService.redeemCode(
                    token = "Bearer $token",
                    codigo = code.trim(),
                    idUsuario = userId
                )
                if (resp.isSuccessful) {
                    val body = resp.body()
                    when {
                        body?.message != null -> {
                            _redeemState.value = RedeemUiState.Success(body.message)
                            loadPoints()
                        }
                        body?.error != null -> {
                            _redeemState.value = RedeemUiState.Error(body.error)
                        }
                        else -> {
                            _redeemState.value = RedeemUiState.Error("Respuesta inesperada")
                        }
                    }
                } else {
                    val errorText = resp.errorBody()?.string()
                    val parsed = try { org.json.JSONObject(errorText ?: "") } catch (_: Exception) { null }
                    val msg = when {
                        parsed?.has("error") == true -> parsed.optString("error")
                        parsed?.has("message") == true -> parsed.optString("message")
                        !errorText.isNullOrBlank() -> errorText
                        else -> "${resp.code()} ${resp.message()}"
                    }
                    _redeemState.value = RedeemUiState.Error(msg)
                }
            } catch (e: Exception) {
                _redeemState.value = RedeemUiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun resetRedeemState() {
        _redeemState.value = RedeemUiState.Idle
    }
}
