package com.ideatech.ecoscan.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ideatech.ecoscan.api.InventoryHttpService
import com.ideatech.ecoscan.api.CanjeHttpService
import com.ideatech.ecoscan.data.InventoryItem
import com.ideatech.ecoscan.data.RewardItem
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.data.Patrocinador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.ideatech.ecoscan.config.ApiConfig

sealed class InventoryState {
    object Loading : InventoryState()
    data class Success(val items: List<RewardItem>) : InventoryState()
    data class Error(val message: String) : InventoryState()
}

sealed class RedeemState {
    object Idle : RedeemState()
    object Loading : RedeemState()
    data class Success(val message: String) : RedeemState()
    data class Error(val message: String) : RedeemState()
}

class InventoryViewModel : ViewModel() {
    companion object {
        private const val TAG = "InventoryViewModel"
    }
    
    private val _inventoryState = MutableStateFlow<InventoryState>(InventoryState.Loading)
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _redeemState = MutableStateFlow<RedeemState>(RedeemState.Idle)
    val redeemState: StateFlow<RedeemState> = _redeemState.asStateFlow()

    private val inventoryHttpService: InventoryHttpService = InventoryHttpService()
    private val canjeHttpService: CanjeHttpService = CanjeHttpService()

    fun loadInventory(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _inventoryState.value = InventoryState.Loading

            try {
                val sessionManager = SessionManager(context)
                val token = sessionManager.getAuthToken()

                if (token.isNullOrBlank()) {
                    _inventoryState.value = InventoryState.Error("No hay token de acceso")
                    return@launch
                }

                Log.d("InventoryViewModel", "Intentando obtener inventario con token: ${token.take(10)}...")
                
                val result = inventoryHttpService.getInventory(token)
                result.fold(
                    onSuccess = { inventoryResponse ->
                        if (inventoryResponse.status) {
                            val rewardItems = inventoryResponse.inventario.map { item ->
                                convertToRewardItem(item)
                            }
                            _inventoryState.value = InventoryState.Success(rewardItems)
                        } else {
                            _inventoryState.value = InventoryState.Error("Error desconocido al obtener inventario")
                        }
                    },
                    onFailure = { exception ->
                        Log.e("InventoryViewModel", "Error obteniendo inventario: ${exception.message}", exception)
                        _inventoryState.value = InventoryState.Error("Error de conexión: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                println("DEBUG: Excepción capturada: ${e.message}")
                e.printStackTrace()
                _inventoryState.value = InventoryState.Error("Error de conexión: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun convertToRewardItem(item: InventoryItem): RewardItem {
        // Calcular el precio total basado en los puntos de cada categoría
        val totalPoints = item.puntosAprovechables + item.puntosNoAprovechables + item.puntosPapel
        
        // Si no hay patrocinador, usar IDEATECH como fallback
        val patrocinador = item.patrocinador ?: Patrocinador(
            id = 0,
            nombre = "IDEATECH",
            siglas = "IDEATECH",
            direccion = "",
            contacto = "",
            ciudad = "",
            departamento = "",
            logo = "",
            email = "",
            descripcion = "Patrocinador por defecto",
            web = null,
            estado = 1,
            createdAt = "",
            updatedAt = ""
        )
        
        return RewardItem(
            id = item.id,
            name = item.producto,
            description = item.descripcion,
            pointsAprovechables = item.puntosAprovechables,
            pointsNoAprovechables = item.puntosNoAprovechables,
            pointsPapel = item.puntosPapel,
            stock = item.stock,
            imageUrl = item.imagen,
            categoriaId = item.categoriaId,
            patrocinador = patrocinador
        )
    }

    fun canjearProducto(context: Context, reward: RewardItem) {
        viewModelScope.launch {
            _redeemState.value = RedeemState.Loading
            try {
                val sessionManager = SessionManager(context)
                val token = sessionManager.getAuthToken()
                val userIdStr = sessionManager.getUserData()?.id
                val userId = userIdStr?.toIntOrNull()

                if (token.isNullOrBlank() || userId == null) {
                    _redeemState.value = RedeemState.Error("No hay token o id de usuario para canjear")
                    return@launch
                }

                // Debug: Mostrar datos que se van a enviar
                Log.d(TAG, "=== INICIANDO CANJE DE PRODUCTO ===")
                Log.d(TAG, "Datos del canje:")
                Log.d(TAG, "  - Token: Bearer $token")
                Log.d(TAG, "  - Producto ID: ${'$'}{reward.id}")
                Log.d(TAG, "  - Usuario ID: ${'$'}userId")
                Log.d(TAG, "  - Puntos Aprovechables: ${'$'}{reward.pointsAprovechables}")
                Log.d(TAG, "  - Puntos No Aprovechables: ${'$'}{reward.pointsNoAprovechables}")
                Log.d(TAG, "  - Puntos Papel: ${'$'}{reward.pointsPapel}")
                Log.d(TAG, "  - Estado: pendiente")
                Log.d(TAG, "  - URL completa: ${'$'}{ApiConfig.BASE_URL}${'$'}{ApiConfig.CANJEAR_ENDPOINT}")

                val result = canjeHttpService.canjearProducto(
                    token = token,
                    productoId = reward.id,
                    canjeadoPor = userId,
                    puntosAprovechables = reward.pointsAprovechables,
                    puntosNoAprovechables = reward.pointsNoAprovechables,
                    puntosPapel = reward.pointsPapel,
                    estado = "pendiente"
                )

                Log.d(TAG, "Realizando llamada a la API...")
                
                result.fold(
                    onSuccess = { canjeResponse ->
                        Log.d(TAG, "✅ CANJE EXITOSO: ${canjeResponse.message}")
                        _redeemState.value = RedeemState.Success("Canjeo exitoso")
                        // Recargar inventario después del canje exitoso
                        loadInventory(context)
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "❌ ERROR AL CANJEAR: ${exception.message}", exception)
                        _redeemState.value = RedeemState.Error("Error de conexión: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "💥 EXCEPCIÓN en canjearProducto: ${'$'}{e.message}", e)
                _redeemState.value = RedeemState.Error("Error de conexión: ${'$'}{e.message}")
            }
        }
    }

    fun resetRedeemState() {
        _redeemState.value = RedeemState.Idle
    }

    fun refreshInventory(context: Context) {
        loadInventory(context)
    }
    
    // Función de prueba para verificar el endpoint
    fun testCanjearEndpoint(context: Context) {
        viewModelScope.launch {
            try {
                val sessionManager = SessionManager(context)
                val token = sessionManager.getAuthToken()
                val userIdStr = sessionManager.getUserData()?.id
                val userId = userIdStr?.toIntOrNull()

                if (token.isNullOrBlank() || userId == null) {
                    Log.w(TAG, "No hay token o id de usuario para la prueba")
                    return@launch
                }

                Log.d(TAG, "🧪 PROBANDO ENDPOINT /api/canjear")
                Log.d(TAG, "URL: ${'$'}{ApiConfig.BASE_URL}${'$'}{ApiConfig.CANJEAR_ENDPOINT}")
                
                // Hacer una llamada de prueba con datos mínimos
                val result = canjeHttpService.canjearProducto(
                    token = token,
                    productoId = 1, // ID de prueba
                    canjeadoPor = userId,
                    puntosAprovechables = 0,
                    puntosNoAprovechables = 0,
                    puntosPapel = 0,
                    estado = "pendiente"
                )

                result.fold(
                    onSuccess = { canjeResponse ->
                        Log.d(TAG, "Prueba exitosa: ${canjeResponse.message}")
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Error en prueba: ${exception.message}", exception)
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Excepción en prueba: ${'$'}{e.message}", e)
            }
        }
    }
}

class InventoryViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InventoryViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
