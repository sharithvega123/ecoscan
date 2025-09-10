package com.example.ecoscam.viewmodel

import android.content.Context
import android.util.Log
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
    data class Success(val message: String, val captura: com.example.ecoscam.data.Captura, val material: com.example.ecoscam.data.Material, val categoria: com.example.ecoscam.data.Categoria, val puntajeAdicional: Int) : RedeemUiState()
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
                val resp = redeemApiService.redeemCode(
                    token = "Bearer $token",
                    codigo = code.trim(),
                    idUsuario = userId
                )
                
                Log.d(TAG, "Respuesta recibida:")
                Log.d(TAG, "  - Código: ${resp.code()}")
                Log.d(TAG, "  - Mensaje: ${resp.message()}")
                Log.d(TAG, "  - Exitoso: ${resp.isSuccessful}")
                
                if (resp.isSuccessful) {
                    val body = resp.body()
                    Log.d(TAG, "✅ RESPUESTA EXITOSA: $body")
                    
                    if (body != null) {
                        Log.d(TAG, "Mensaje de éxito: ${body.message}")
                        Log.d(TAG, "Material: ${body.material.material}")
                        Log.d(TAG, "Categoría: ${body.categoria.categoria}")
                        Log.d(TAG, "Puntos adicionales: ${body.puntaje_adicional}")
                        _redeemState.value = RedeemUiState.Success(
                            body.message,
                            body.captura,
                            body.material,
                            body.categoria,
                            body.puntaje_adicional
                        )
                        // No llamar loadPoints() aquí para evitar refrescar la ventana flotante
                    } else {
                        Log.w(TAG, "Respuesta vacía")
                        _redeemState.value = RedeemUiState.Error("Respuesta vacía del servidor")
                    }
                } else {
                    val errorText = resp.errorBody()?.string()
                    Log.e(TAG, "❌ ERROR EN LA RESPUESTA:")
                    Log.e(TAG, "  - Código HTTP: ${resp.code()}")
                    Log.e(TAG, "  - Mensaje: ${resp.message()}")
                    Log.e(TAG, "  - Error Body: $errorText")
                    Log.e(TAG, "  - Headers: ${resp.headers()}")
                    
                    val parsed = try { org.json.JSONObject(errorText ?: "") } catch (_: Exception) { null }
                    val msg = when {
                        parsed?.has("error") == true -> parsed.optString("error")
                        parsed?.has("message") == true -> parsed.optString("message")
                        !errorText.isNullOrBlank() -> errorText
                        else -> "${resp.code()} ${resp.message()}"
                    }
                    Log.e(TAG, "Mensaje de error final: $msg")
                    _redeemState.value = RedeemUiState.Error(msg)
                }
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
