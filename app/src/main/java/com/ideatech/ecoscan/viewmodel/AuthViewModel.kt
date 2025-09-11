package com.ideatech.ecoscan.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideatech.ecoscan.data.AuthResult
import com.ideatech.ecoscan.data.SessionManager
import com.ideatech.ecoscan.data.SessionState
import com.ideatech.ecoscan.data.UserData
import com.ideatech.ecoscan.data.PuntosData
import com.ideatech.ecoscan.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(context: Context) : ViewModel() {
    private val repository = AuthRepository()
    private val sessionManager = SessionManager(context)

    private val _authState = MutableStateFlow<AuthResult>(AuthResult.Loading)
    val authState: StateFlow<AuthResult> = _authState.asStateFlow()

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        checkSessionState()
    }

    private fun checkSessionState() {
        if (sessionManager.isLoggedIn()) {
            _sessionState.value = SessionState.Authenticated
        } else {
            _sessionState.value = SessionState.Unauthenticated
        }
    }

    fun login(email: String) { // Se elimina el parámetro 'password'
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthResult.Error("Por favor, ingresa un correo válido")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthResult.Loading

            // Llama al método del repositorio ya actualizado
            val result = repository.login(trimmedEmail)
            _authState.value = result

            if (result is AuthResult.Success) {
                sessionManager.saveAuthSession(result.token, result.user)
                
                // Guardar puntajes si están disponibles
                result.puntajes?.let { puntajes ->
                    sessionManager.saveUserPoints(puntajes)
                }
                
                _sessionState.value = SessionState.Authenticated
            }

            _isLoading.value = false
        }
    }

    // El método de registro se mantiene sin cambios por si lo necesitas
    fun register(name: String, email: String, sexo: String, grado: String, jornada: String) {
        if (name.isBlank() || email.isBlank() || sexo.isBlank() || grado.isBlank() || jornada.isBlank()) {
            _authState.value = AuthResult.Error("Por favor completa todos los campos")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthResult.Loading

            // Generar una contraseña interna para el registro, no solicitada al usuario
            val generatedPassword = email // Requisito: password = email

            val result = repository.register(name, email, generatedPassword, generatedPassword, sexo, grado, jornada)
            _authState.value = result

            if (result is AuthResult.Success) {
                Log.d("AuthViewModel", "Registro exitoso, intentando login automático...")
                // Después del registro exitoso, hacer login automáticamente para obtener el token
                val loginResult = repository.login(email)
                if (loginResult is AuthResult.Success) {
                    Log.d("AuthViewModel", "Login automático exitoso, guardando sesión...")
                    // Guardar la sesión con el token real del login
                    sessionManager.saveAuthSession(loginResult.token, loginResult.user)
                    
                    // Guardar puntajes si están disponibles
                    loginResult.puntajes?.let { puntajes ->
                        sessionManager.saveUserPoints(puntajes)
                    }
                    
                    sessionManager.saveExtraUserInfo(sexo, grado)
                    
                    Log.d("AuthViewModel", "Enviando RegistrationSuccess con login automático...")
                    // Cambiar a estado de registro exitoso para mostrar mensaje al usuario
                    _authState.value = AuthResult.RegistrationSuccess(
                        user = result.user,
                        message = "¡Cuenta creada exitosamente! Has sido logueado automáticamente. ¡Bienvenido a EcoScan!"
                    )
                    return@launch
                } else {
                    Log.d("AuthViewModel", "Login automático falló, guardando solo información básica...")
                    // Si el login falla, guardar solo la información del usuario registrado
                    sessionManager.saveAuthSession(result.token, result.user)
                    
                    // Inicializar puntos en 0 para usuarios nuevos
                    val puntosIniciales = PuntosData(0, 0, 0)
                    sessionManager.saveUserPoints(puntosIniciales)
                    
                    sessionManager.saveExtraUserInfo(sexo, grado)
                    
                    Log.d("AuthViewModel", "Enviando RegistrationSuccess sin login automático...")
                    // Cambiar a estado de registro exitoso en lugar de autenticado
                    _authState.value = AuthResult.RegistrationSuccess(
                        user = result.user,
                        message = "¡Cuenta creada exitosamente! Ahora puedes iniciar sesión con tu correo electrónico."
                    )
                    return@launch
                }
            }

            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            // Con la nueva lógica, no es necesario llamar a la API para logout.
            // Simplemente borramos la sesión local.
            sessionManager.clearSession()
            _sessionState.value = SessionState.Unauthenticated
            _authState.value = AuthResult.Loading
        }
    }

    fun resetAuthState() {
        _authState.value = AuthResult.Loading
    }

    fun getCurrentUser(): UserData? {
        return sessionManager.getUserData()
    }

    fun getAuthToken(): String? {
        return sessionManager.getAuthToken()
    }

    fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }
}
