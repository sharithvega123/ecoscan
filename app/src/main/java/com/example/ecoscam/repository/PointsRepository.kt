package com.example.ecoscam.repository

import android.content.Context
import com.example.ecoscam.api.NetworkModule
import com.example.ecoscam.api.PointsRequest
import com.example.ecoscam.data.PuntosData
import com.example.ecoscam.data.SessionManager

class PointsRepository(private val context: Context) {
    private val authApiService = NetworkModule.authApiService
    private val sessionManager = SessionManager(context)

    suspend fun getCurrentPoints(): Result<PuntosData> {
        return try {
            val token = sessionManager.getAccessToken()
            if (token.isNullOrBlank()) {
                return Result.failure(Exception("No hay token de acceso"))
            }

            val userData = sessionManager.getUserData()
            if (userData == null) {
                return Result.failure(Exception("No hay información del usuario"))
            }

            val pointsRequest = PointsRequest(idusuario = userData.id)
            val response = authApiService.getCurrentPoints(pointsRequest, "Bearer $token")
            
            if (response.isSuccessful) {
                val puntajesResponse = response.body()
                if (puntajesResponse != null && puntajesResponse.status) {
                    Result.success(puntajesResponse.puntos)
                } else {
                    Result.failure(Exception("Error al obtener puntajes: ${puntajesResponse?.status}"))
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Error desconocido"
                Result.failure(Exception("Error HTTP ${response.code()}: $errorMessage"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshPoints(): Result<PuntosData> {
        return getCurrentPoints()
    }
}
