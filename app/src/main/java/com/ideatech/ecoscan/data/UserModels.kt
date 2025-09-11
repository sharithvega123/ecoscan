package com.ideatech.ecoscan.data

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String
)

data class RegistrationRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    @SerializedName("sexo") val sexo: String? = null,
    @SerializedName("grado") val grado: String? = null,
    @SerializedName("jornada") val jornada: String? = null
)

// Respuesta de la API para login
data class AuthResponse(
    val accessToken: String,
    val tokenType: String,
    val user: UserData,
    val puntajes: PuntajesResponse? = null
)

// Modelo para los puntajes del usuario
data class PuntajesResponse(
    val status: Boolean,
    val puntos: PuntosData
)

data class PuntosData(
    val aprovechables: Int = 0,
    @SerializedName("no_aprovechables") val noAprovechables: Int = 0,
    val papel: Int = 0
)

// Laravel Sanctum Response Structure
data class SanctumAuthResponse(
    val user: UserData,
    val token: String
)

// Standard API Response
data class ApiResponse(
    val success: Boolean,
    val message: String,
    val data: SanctumAuthResponse? = null
)

// Respuesta genérica para login/register
data class LoginApiResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: SanctumAuthResponse? = null,
    val accessToken: String? = null,
    val tokenType: String? = null,
    val user: UserData? = null,
    val puntajes: PuntajesResponse? = null
)

data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val points: Int = 0
)

data class RedeemRequest(
    val codigo: String,
    @SerializedName("idusuario") val idUsuario: Int
)

data class RedeemResponse(
    val message: String,
    val captura: Captura,
    val material: Material,
    val categoria: Categoria,
    val puntaje_adicional: Int
)

data class Captura(
    val id: Int,
    val codigo: String,
    @SerializedName("material_id") val materialId: Int,
    val puntos: Int,
    @SerializedName("canjeado_por") val canjeadoPor: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val material: Material
)

data class Material(
    val id: Int,
    @SerializedName("categoria_id") val categoriaId: Int,
    val material: String,
    val puntos: Int,
    val descripcion: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val categoria: Categoria
)


data class CanjeResponse(
    val success: Boolean? = null,
    val message: String? = null
)

// Modelo para respuestas de error de la API
data class ErrorResponse(
    val error: String? = null,
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)

sealed class AuthResult {
    object Loading : AuthResult()
    data class Success(val user: UserData, val token: String, val puntajes: PuntosData? = null) : AuthResult()
    data class RegistrationSuccess(val user: UserData, val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

// Session State
sealed class SessionState {
    object Loading : SessionState()
    object Authenticated : SessionState()
    object Unauthenticated : SessionState()
}

