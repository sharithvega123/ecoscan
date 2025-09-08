package com.example.ecoscam.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoscam.api.InventoryApiService
import com.example.ecoscam.api.CanjeApiService
import com.example.ecoscam.data.InventoryItem
import com.example.ecoscam.data.RewardItem
import com.example.ecoscam.data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.ecoscam.config.ApiConfig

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
    private val _inventoryState = MutableStateFlow<InventoryState>(InventoryState.Loading)
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _redeemState = MutableStateFlow<RedeemState>(RedeemState.Idle)
    val redeemState: StateFlow<RedeemState> = _redeemState.asStateFlow()

    private val inventoryApiService: InventoryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InventoryApiService::class.java)
    }

    private val canjeApiService: CanjeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CanjeApiService::class.java)
    }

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

                println("DEBUG: Intentando obtener inventario con token: ${token.take(10)}...")
                println("DEBUG: URL completa: ${ApiConfig.BASE_URL}api/obtenerInventario")
                
                val response = inventoryApiService.getInventory("Bearer $token")
                println("DEBUG: Respuesta del servidor - Código: ${response.code()}")
                
                if (response.isSuccessful) {
                    val inventoryResponse = response.body()
                    if (inventoryResponse?.status == true) {
                        val rewardItems = inventoryResponse.inventario.map { item ->
                            convertToRewardItem(item)
                        }
                        _inventoryState.value = InventoryState.Success(rewardItems)
                    } else {
                        _inventoryState.value = InventoryState.Error("Error desconocido al obtener inventario")
                    }
                } else {
                    println("DEBUG: Error del servidor - Código: ${response.code()}, Mensaje: ${response.message()}")
                    _inventoryState.value = InventoryState.Error("Error del servidor: ${response.code()} - ${response.message()}")
                }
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
        
        return RewardItem(
            id = item.id,
            name = item.producto,
            description = item.descripcion,
            pointsAprovechables = item.puntosAprovechables,
            pointsNoAprovechables = item.puntosNoAprovechables,
            pointsPapel = item.puntosPapel,
            stock = item.stock,
            imageUrl = item.imagen,
            categoriaId = item.categoriaId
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

                val response = canjeApiService.canjearProducto(
                    token = "Bearer $token",
                    productoId = reward.id,
                    canjeadoPor = userId,
                    puntosAprovechables = reward.pointsAprovechables,
                    puntosNoAprovechables = reward.pointsNoAprovechables,
                    puntosPapel = reward.pointsPapel,
                    estado = "pendiente"
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    println("DEBUG: Canje exitoso: ${'$'}body")
                    _redeemState.value = RedeemState.Success("Canjeo exitoso")
                    // Recargar inventario después del canje exitoso
                    loadInventory(context)
                } else {
                    val errorText = response.errorBody()?.string()
                    println("DEBUG: Error al canjear: ${'$'}{response.code()} - ${'$'}{response.message()} - ${'$'}errorText")
                    _redeemState.value = RedeemState.Error("Error al canjear producto")
                }
            } catch (e: Exception) {
                println("DEBUG: Excepción en canjearProducto: ${'$'}{e.message}")
                e.printStackTrace()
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
