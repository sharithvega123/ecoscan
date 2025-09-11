package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.config.ApiConfig
import com.ideatech.ecoscan.data.*
import org.json.JSONObject

class AuthHttpService {
    
    private val httpClient = HttpClient()
    
    suspend fun login(email: String): AuthResult {
        return try {
            android.util.Log.d("AuthHttpService", "=== INICIANDO LOGIN ===")
            android.util.Log.d("AuthHttpService", "Email: $email")
            android.util.Log.d("AuthHttpService", "Thread: ${Thread.currentThread().name}")
            
            val requestBody = JSONObject().apply {
                put("email", email)
            }.toString()
            
            android.util.Log.d("AuthHttpService", "Request body: $requestBody")
            
            val response = httpClient.post(
                endpoint = ApiConfig.LOGIN_ENDPOINT,
                body = requestBody
            )
            
            android.util.Log.d("AuthHttpService", "Respuesta recibida - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("AuthHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return AuthResult.Error("La respuesta del servidor fue vacía.")
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    android.util.Log.d("AuthHttpService", "JSON parseado exitosamente")
                    android.util.Log.d("AuthHttpService", "Claves disponibles en JSON: ${jsonResponse.keys().asSequence().toList()}")
                    
                    // Log de cada campo para debugging
                    try {
                        jsonResponse.keys().forEach { key ->
                            android.util.Log.d("AuthHttpService", "Campo '$key': ${jsonResponse.opt(key)}")
                        }
                    } catch (e: Exception) {
                        android.util.Log.w("AuthHttpService", "Error logging campos: ${e.message}")
                    }
                    
                    // Manejar diferentes formatos de respuesta
                    when {
                        // Formato 1: { accessToken, tokenType, user, puntajes }
                        jsonResponse.has("accessToken") && jsonResponse.has("user") -> {
                            val accessToken = jsonResponse.optString("accessToken", "")
                            val tokenType = jsonResponse.optString("tokenType", "Bearer")
                            val userJson = jsonResponse.optJSONObject("user")
                            
                            if (userJson != null && accessToken.isNotEmpty()) {
                                val user = UserData(
                                    id = userJson.optString("id", ""),
                                    name = userJson.optString("name", ""),
                                    email = userJson.optString("email", ""),
                                    points = userJson.optInt("points", 0)
                                )
                            
                                val puntajes = if (jsonResponse.has("puntajes")) {
                                    val puntajesJson = jsonResponse.optJSONObject("puntajes")
                                    val puntosJson = puntajesJson?.optJSONObject("puntos")
                                    if (puntosJson != null) {
                                        PuntosData(
                                            aprovechables = puntosJson.optInt("aprovechables", 0),
                                            noAprovechables = puntosJson.optInt("no_aprovechables", 0),
                                            papel = puntosJson.optInt("papel", 0)
                                        )
                                    } else null
                                } else null
                                
                                AuthResult.Success(token = accessToken, user = user, puntajes = puntajes)
                            } else {
                                AuthResult.Error("Datos de usuario inválidos")
                            }
                        }
                        
                        // Formato 2: { success, message, data{ user, token } }
                        jsonResponse.has("success") && jsonResponse.optBoolean("success", false) && jsonResponse.has("data") -> {
                            val dataJson = jsonResponse.optJSONObject("data")
                            if (dataJson != null) {
                                val token = dataJson.optString("token", "")
                                val userJson = dataJson.optJSONObject("user")
                                
                                if (userJson != null && token.isNotEmpty()) {
                                    val user = UserData(
                                        id = userJson.optString("id", ""),
                                        name = userJson.optString("name", ""),
                                        email = userJson.optString("email", ""),
                                        points = userJson.optInt("points", 0)
                                    )
                                    
                                    AuthResult.Success(token = token, user = user)
                                } else {
                                    AuthResult.Error("Datos de usuario inválidos")
                                }
                            } else {
                                AuthResult.Error("Datos de respuesta inválidos")
                            }
                        }
                        
                        // Formato 3: { success: false, message }
                        jsonResponse.has("success") && !jsonResponse.optBoolean("success", true) -> {
                            val message = jsonResponse.optString("message", "Credenciales inválidas")
                            AuthResult.Error(message)
                        }
                        
                        // Formato genérico: buscar cualquier campo que contenga token y user
                        else -> {
                            android.util.Log.w("AuthHttpService", "Formato no reconocido, intentando parsing genérico")
                            
                            // Buscar campos que puedan ser el token
                            val possibleTokens = listOf("token", "access_token", "accessToken", "auth_token")
                            val token = possibleTokens.firstOrNull { jsonResponse.has(it) }?.let { 
                                jsonResponse.optString(it, "") 
                            }?.takeIf { it.isNotEmpty() }
                            
                            // Buscar campos que puedan ser el usuario
                            val possibleUsers = listOf("user", "usuario", "data")
                            val userJson = possibleUsers.firstOrNull { jsonResponse.has(it) }?.let { 
                                jsonResponse.optJSONObject(it) 
                            }
                            
                            if (token != null && userJson != null) {
                                android.util.Log.d("AuthHttpService", "Formato genérico detectado - Token: $token")
                                val user = UserData(
                                    id = userJson.optString("id", ""),
                                    name = userJson.optString("name", ""),
                                    email = userJson.optString("email", ""),
                                    points = userJson.optInt("points", 0)
                                )
                                AuthResult.Success(token = token, user = user)
                            } else {
                                android.util.Log.e("AuthHttpService", "Formato de respuesta no reconocido: ${response.body}")
                                android.util.Log.e("AuthHttpService", "Token encontrado: $token, User encontrado: ${userJson != null}")
                                AuthResult.Error("Formato de respuesta no reconocido")
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AuthHttpService", "Error parseando JSON: ${e.message}", e)
                    AuthResult.Error("Error procesando respuesta del servidor")
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "Credenciales inválidas"
                    403 -> "Acceso denegado"
                    404 -> "Usuario no encontrado"
                    422 -> "Datos inválidos"
                    500 -> "Error interno del servidor"
                    else -> "Error de login. Código: ${response.code}"
                }
                AuthResult.Error(errorMessage)
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthHttpService", "=== ERROR EN LOGIN ===")
            android.util.Log.e("AuthHttpService", "Mensaje: ${e.message}")
            android.util.Log.e("AuthHttpService", "Tipo: ${e.javaClass.simpleName}")
            android.util.Log.e("AuthHttpService", "Causa: ${e.cause}")
            android.util.Log.e("AuthHttpService", "Stack trace:", e)
            
            // Capturar información adicional del sistema
            try {
                android.util.Log.e("AuthHttpService", "Memoria disponible: ${Runtime.getRuntime().freeMemory()}")
                android.util.Log.e("AuthHttpService", "Memoria total: ${Runtime.getRuntime().totalMemory()}")
            } catch (ex: Exception) {
                android.util.Log.w("AuthHttpService", "No se pudo obtener info de memoria: ${ex.message}")
            }
            
            AuthResult.Error("Error de red: ${e.message}")
        }
    }
    
    suspend fun register(
        name: String, 
        email: String, 
        password: String, 
        confirmPassword: String, 
        sexo: String? = null, 
        grado: String? = null, 
        jornada: String? = null
    ): AuthResult {
        return try {
            android.util.Log.d("AuthHttpService", "Iniciando registro para: $email")
            
            val requestBody = JSONObject().apply {
                put("name", name)
                put("email", email)
                put("password", password)
                put("password_confirmation", confirmPassword)
                if (sexo != null) put("sexo", sexo)
                if (grado != null) put("grado", grado)
                if (jornada != null) put("jornada", jornada)
            }.toString()
            
            val response = httpClient.post(
                endpoint = ApiConfig.REGISTER_ENDPOINT,
                body = requestBody
            )
            
            android.util.Log.d("AuthHttpService", "Respuesta de registro - Código: ${response.code}, Exitoso: ${response.isSuccessful}")
            android.util.Log.d("AuthHttpService", "Cuerpo de respuesta: ${response.body}")
            
            if (response.isSuccessful) {
                if (response.body.isBlank()) {
                    return AuthResult.Error("La respuesta del servidor fue vacía.")
                }
                
                try {
                    val jsonResponse = JSONObject(response.body)
                    
                    // Manejar diferentes formatos de respuesta
                    when {
                        // Formato 1: { accessToken, tokenType, user }
                        jsonResponse.has("accessToken") && jsonResponse.has("user") -> {
                            val accessToken = jsonResponse.optString("accessToken", "")
                            val userJson = jsonResponse.optJSONObject("user")
                            if (userJson != null && accessToken.isNotEmpty()) {
                                val user = UserData(
                                    id = userJson.optString("id", ""),
                                    name = userJson.optString("name", ""),
                                    email = userJson.optString("email", ""),
                                    points = userJson.optInt("points", 0)
                                )
                                AuthResult.RegistrationSuccess(user = user, message = "Registro exitoso")
                            } else {
                                AuthResult.Error("Datos de usuario inválidos")
                            }
                        }
                        
                        // Formato 2: { success, message, data{ user, token } }
                        jsonResponse.has("success") && jsonResponse.optBoolean("success", false) && jsonResponse.has("data") -> {
                            val dataJson = jsonResponse.optJSONObject("data")
                            if (dataJson != null) {
                                val userJson = dataJson.optJSONObject("user")
                                if (userJson != null) {
                                    val user = UserData(
                                        id = userJson.optString("id", ""),
                                        name = userJson.optString("name", ""),
                                        email = userJson.optString("email", ""),
                                        points = userJson.optInt("points", 0)
                                    )
                                    val message = jsonResponse.optString("message", "Registro exitoso")
                                    AuthResult.RegistrationSuccess(user = user, message = message)
                                } else {
                                    AuthResult.Error("Datos de usuario inválidos")
                                }
                            } else {
                                AuthResult.Error("Datos de respuesta inválidos")
                            }
                        }
                        
                        // Formato 3: { success: false, message }
                        jsonResponse.has("success") && !jsonResponse.optBoolean("success", true) -> {
                            val message = jsonResponse.optString("message", "Error en el registro")
                            AuthResult.Error(message)
                        }
                        
                        else -> {
                            android.util.Log.e("AuthHttpService", "Formato de respuesta no reconocido: ${response.body}")
                            AuthResult.Error("Formato de respuesta no reconocido")
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AuthHttpService", "Error parseando JSON: ${e.message}", e)
                    AuthResult.Error("Error procesando respuesta del servidor")
                }
            } else {
                val errorMessage = when (response.code) {
                    400 -> "Solicitud incorrecta"
                    401 -> "No autorizado"
                    403 -> "Acceso denegado"
                    404 -> "Endpoint no encontrado"
                    422 -> "Datos de validación inválidos"
                    500 -> "Error interno del servidor"
                    else -> "Error en el registro. Código: ${response.code}"
                }
                AuthResult.Error(errorMessage)
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthHttpService", "Error en registro: ${e.message}", e)
            AuthResult.Error("Error de red: ${e.message}")
        }
    }
    
    suspend fun logout(token: String): Boolean {
        return try {
            val response = httpClient.post(
                endpoint = "api/auth/logout",
                body = "",
                headers = mapOf("Authorization" to "Bearer $token")
            )
            response.isSuccessful
        } catch (e: Exception) {
            android.util.Log.e("AuthHttpService", "Error en logout: ${e.message}", e)
            false
        }
    }
}
