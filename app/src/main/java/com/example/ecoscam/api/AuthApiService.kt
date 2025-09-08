package com.example.ecoscam.api

import com.example.ecoscam.data.ApiResponse
import com.example.ecoscam.data.AuthResponse
import com.example.ecoscam.data.RegistrationRequest
import com.example.ecoscam.data.PuntajesResponse
import com.example.ecoscam.config.ApiConfig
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
    suspend fun login(@Body request: com.example.ecoscam.data.LoginRequest): Response<ResponseBody>
    
    @POST(ApiConfig.REGISTER_ENDPOINT)
    suspend fun register(@Body registrationRequest: RegistrationRequest): Response<ResponseBody>
    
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

