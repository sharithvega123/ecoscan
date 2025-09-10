package com.example.ecoscam.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoscam.api.InventoryApiService
import com.example.ecoscam.api.CanjeApiService
import com.example.ecoscam.data.InventoryItem
import com.example.ecoscam.data.RewardItem
import com.example.ecoscam.data.SessionManager
import com.example.ecoscam.data.Patrocinador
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
    companion object {
        private const val TAG = "InventoryViewModel"
    }
    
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
        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                
                chain.proceed(requestBuilder.build())
            }
            .build()
            
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttpClient)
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

                val response = canjeApiService.canjearProducto(
                    token = "Bearer $token",
                    productoId = reward.id,
                    canjeadoPor = userId,
                    puntosAprovechables = reward.pointsAprovechables,
                    puntosNoAprovechables = reward.pointsNoAprovechables,
                    puntosPapel = reward.pointsPapel,
                    estado = "pendiente"
                )

                Log.d(TAG, "Realizando llamada a la API...")
                
                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d(TAG, "✅ CANJE EXITOSO: ${'$'}body")
                    _redeemState.value = RedeemState.Success("Canjeo exitoso")
                    // Recargar inventario después del canje exitoso
                    loadInventory(context)
                } else {
                    val errorText = response.errorBody()?.string()
                    Log.e(TAG, "❌ ERROR AL CANJEAR:")
                    Log.e(TAG, "  - Código: ${'$'}{response.code()}")
                    Log.e(TAG, "  - Mensaje: ${'$'}{response.message()}")
                    Log.e(TAG, "  - Error Body: ${'$'}errorText")
                    Log.e(TAG, "  - Headers: ${'$'}{response.headers()}")
                    Log.e(TAG, "  - Request URL: ${'$'}{ApiConfig.BASE_URL}${'$'}{ApiConfig.CANJEAR_ENDPOINT}")
                    
                    val errorMessage = when {
                        response.code() == 500 -> "Error interno del servidor (500). Verifica que el endpoint /api/canjear esté funcionando correctamente."
                        response.code() == 404 -> "Endpoint no encontrado (404). Verifica la URL del endpoint."
                        response.code() == 401 -> "No autorizado (401). Verifica que el token de autenticación sea válido."
                        response.code() == 422 -> "Datos inválidos (422). ${'$'}errorText"
                        response.code() == 400 -> "Solicitud incorrecta (400). ${'$'}errorText"
                        else -> "Error del servidor (${'$'}{response.code()}): ${'$'}errorText"
                    }
                    _redeemState.value = RedeemState.Error(errorMessage)
                }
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
                val response = canjeApiService.canjearProducto(
                    token = "Bearer $token",
                    productoId = 1, // ID de prueba
                    canjeadoPor = userId,
                    puntosAprovechables = 0,
                    puntosNoAprovechables = 0,
                    puntosPapel = 0,
                    estado = "pendiente"
                )

                Log.d(TAG, "Respuesta de prueba: ${'$'}{response.code()} - ${'$'}{response.message()}")
                if (!response.isSuccessful) {
                    val errorText = response.errorBody()?.string()
                    Log.e(TAG, "Error en prueba: ${'$'}errorText")
                }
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
