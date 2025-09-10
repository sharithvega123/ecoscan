package com.example.ecoscam.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoscam.api.CanjeApiService
import com.example.ecoscam.data.CanjeItem
import com.example.ecoscam.data.SessionManager
import com.example.ecoscam.config.ApiConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

sealed class CanjeState {
    object Loading : CanjeState()
    data class Success(val canjes: List<CanjeItem>) : CanjeState()
    data class Error(val message: String) : CanjeState()
}

class CanjeViewModel : ViewModel() {
    companion object {
        private const val TAG = "CanjeViewModel"
    }
    
    private val _canjeState = MutableStateFlow<CanjeState>(CanjeState.Loading)
    val canjeState: StateFlow<CanjeState> = _canjeState.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val canjeApiService: CanjeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CanjeApiService::class.java)
    }

    fun loadMisCanjes(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _canjeState.value = CanjeState.Loading
            
            try {
                val sessionManager = SessionManager(context)
                val token = sessionManager.getAuthToken()
                val userData = sessionManager.getUserData()
                
                if (token.isNullOrBlank() || userData == null) {
                    _canjeState.value = CanjeState.Error("No hay token o información del usuario")
                    return@launch
                }
                
                val userId = userData.id.toInt()
                
                Log.d(TAG, "Cargando canjes del usuario: $userId")
                
                val response = canjeApiService.getMisCanjes(
                    token = "Bearer $token",
                    idusuario = userId
                )
                
                if (response.isSuccessful) {
                    val canjeResponse = response.body()
                    if (canjeResponse != null && canjeResponse.status) {
                        Log.d(TAG, "Canjes cargados exitosamente: ${canjeResponse.canjes.size} canjes")
                        _canjeState.value = CanjeState.Success(canjeResponse.canjes)
                    } else {
                        _canjeState.value = CanjeState.Error("Error al obtener canjes: ${canjeResponse?.status}")
                    }
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Error desconocido"
                    Log.e(TAG, "Error al cargar canjes: ${response.code()} - $errorMessage")
                    _canjeState.value = CanjeState.Error("Error del servidor: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Excepción al cargar canjes: ${e.message}", e)
                _canjeState.value = CanjeState.Error("Error de conexión: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshCanjes(context: Context) {
        loadMisCanjes(context)
    }
}

class CanjeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CanjeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CanjeViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
