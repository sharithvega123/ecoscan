package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.ApiResponse
import com.ideatech.ecoscan.data.AuthResponse
import com.ideatech.ecoscan.data.RegistrationRequest
import com.ideatech.ecoscan.data.PuntajesResponse
import com.ideatech.ecoscan.data.LoginApiResponse
import com.ideatech.ecoscan.config.ApiConfig
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Header

// Modelo para enviar el ID del usuario en la solicitud de puntajes
data class PointsRequest(
    val idusuario: String
)

interface AuthApiService {

    @POST(ApiConfig.LOGIN_ENDPOINT)
    suspend fun login(@Body request: com.ideatech.ecoscan.data.LoginRequest): Response<LoginApiResponse>
    
    @POST(ApiConfig.REGISTER_ENDPOINT)
    suspend fun register(@Body registrationRequest: RegistrationRequest): Response<LoginApiResponse>
    
    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<ApiResponse>
    
    @POST("api/auth/user")
    suspend fun getUserProfile(@Header("Authorization") token: String): Response<ApiResponse>
    
    @POST("api/obtenerPuntosActuales")
    suspend fun getCurrentPoints(
        @Body request: PointsRequest,
        @Header("Authorization") token: String
    ): Response<PuntajesResponse>
}

