package com.example.ecoscam.repository

import com.example.ecoscam.api.AuthApiService // Asegúrate que sea el nombre correcto de tu interfaz
import com.example.ecoscam.api.NetworkModule
import com.example.ecoscam.data.AuthResult
import com.example.ecoscam.data.LoginRequest
import com.example.ecoscam.data.RegistrationRequest
import com.example.ecoscam.data.UserData
import com.example.ecoscam.data.PuntosData

class AuthRepository {
    // Usamos la instancia del servicio definida en NetworkModule
    private val authApiService: AuthApiService = NetworkModule.authApiService

    suspend fun login(email: String): AuthResult {
        return try {
            val request = LoginRequest(email = email)
            val response = authApiService.login(request)

            if (response.isSuccessful) {
                val bodyString = response.body()?.string()
                if (bodyString.isNullOrBlank()) {
                    return AuthResult.Error("La respuesta del servidor fue vacía.")
                }
                try {
                    val root = org.json.JSONObject(bodyString)
                    // Producción: { access_token, token_type, user{ id(Int), name, email, ... }, puntajes{...} }
                    if (root.has("access_token") && root.has("user")) {
                        val token = root.optString("access_token")
                        val userJson = root.getJSONObject("user")
                        val user = com.example.ecoscam.data.UserData(
                            id = userJson.optInt("id").toString(),
                            name = userJson.optString("name"),
                            email = userJson.optString("email"),
                            points = 0
                        )
                        
                        // Extraer puntajes si están disponibles
                        val puntajes: PuntosData? = if (root.has("puntajes")) {
                            val puntajesJson = root.getJSONObject("puntajes")
                            if (puntajesJson.has("original") && puntajesJson.getJSONObject("original").has("puntos")) {
                                val puntosJson = puntajesJson.getJSONObject("original").getJSONObject("puntos")
                                PuntosData(
                                    aprovechables = puntosJson.optInt("aprovechables", 0),
                                    noAprovechables = puntosJson.optInt("no_aprovechables", 0),
                                    papel = puntosJson.optInt("papel", 0)
                                )
                            } else null
                        } else null
                        
                        AuthResult.Success(token = token, user = user, puntajes = puntajes)
                    } else if (root.has("success")) {
                        // Alternativa ApiResponse: { success, message, data{ user, token } }
                        val success = root.optBoolean("success", false)
                        if (success) {
                            val data = root.optJSONObject("data")
                            val token = data?.optString("token") ?: ""
                            val userJson = data?.optJSONObject("user")
                            val user = if (userJson != null) {
                                com.example.ecoscam.data.UserData(
                                    id = userJson.optString("id"),
                                    name = userJson.optString("name"),
                                    email = userJson.optString("email"),
                                    points = userJson.optInt("points", 0)
                                )
                            } else null
                            if (token.isNotBlank() && user != null) {
                                AuthResult.Success(token = token, user = user)
                            } else {
                                AuthResult.Error("Respuesta incompleta del servidor")
                            }
                        } else {
                            val message = root.optString("message", "Credenciales inválidas")
                            AuthResult.Error(message)
                        }
                    } else {
                        AuthResult.Error("Formato de respuesta no reconocido")
                    }
                } catch (_: Exception) {
                    AuthResult.Error("Error al procesar la respuesta del servidor")
                }
            } else {
                // Intentar leer mensaje de error del cuerpo
                val errorBody = response.errorBody()?.string()
                val message = try {
                    val json = org.json.JSONObject(errorBody ?: "{}")
                    val msg = json.optString("message")
                    if (msg.isNullOrBlank()) "Error de login. Código: ${response.code()}" else msg
                } catch (_: Exception) {
                    "Error de login. Código: ${response.code()}"
                }
                AuthResult.Error(message)
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de red: ${e.message}")
        }
    }

    suspend fun register(name: String, email: String, password: String, confirmPassword: String, sexo: String? = null, grado: String? = null, jornada: String? = null): AuthResult {
        return try {
            val request = RegistrationRequest(name, email, password, confirmPassword, sexo, grado, jornada)
            val response = authApiService.register(request)

            if (response.isSuccessful) {
                val bodyString = response.body()?.string()
                if (bodyString.isNullOrBlank()) {
                    return AuthResult.Error("La respuesta del servidor fue vacía.")
                }
                try {
                    val root = org.json.JSONObject(bodyString)
                    // Caso producción: { message: "Usuario registrado exitosamente.", user: {...} }
                    val message = root.optString("message", "Usuario registrado exitosamente.")
                    val userJson = root.optJSONObject("user")
                    val user = if (userJson != null) {
                        com.example.ecoscam.data.UserData(
                            id = userJson.optInt("id").toString(),
                            name = userJson.optString("name"),
                            email = userJson.optString("email"),
                            points = 0
                        )
                    } else null

                    // No recibimos token al registrar; devolvemos Success con token vacío
                    if (user != null) {
                        AuthResult.Success(user = user, token = "")
                    } else {
                        AuthResult.Error(message)
                    }
                } catch (_: Exception) {
                    AuthResult.Error("Error al procesar la respuesta del servidor")
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    val json = org.json.JSONObject(errorBody ?: "{}")
                    // Laravel validation: { message: "Errores de validación.", errors: { field: [msg, ...] } }
                    val baseMessage = json.optString("message")
                    val errorsObj = json.optJSONObject("errors")
                    val details = if (errorsObj != null) {
                        val keys = errorsObj.keys()
                        val parts = mutableListOf<String>()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val arr = errorsObj.optJSONArray(key)
                            if (arr != null && arr.length() > 0) {
                                parts.add(arr.optString(0))
                            }
                        }
                        parts.joinToString("\n")
                    } else ""
                    when {
                        !details.isNullOrBlank() -> details
                        !baseMessage.isNullOrBlank() -> baseMessage
                        else -> "Error en el registro. Código: ${response.code()}"
                    }
                } catch (_: Exception) {
                    "Error en el registro. Código: ${response.code()}"
                }
                AuthResult.Error(message)
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de red: ${e.message}")
        }
    }

    suspend fun logout(token: String): Boolean {
        return try {
            val response = authApiService.logout("Bearer $token")
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }
}