package com.ideatech.ecoscan.repository

import android.content.Context
import com.ideatech.ecoscan.api.PointsHttpService
import com.ideatech.ecoscan.data.PuntosData
import com.ideatech.ecoscan.data.SessionManager

class PointsRepository(private val context: Context) {
    private val pointsHttpService = PointsHttpService()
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

            val result = pointsHttpService.getCurrentPoints(token, userData.id)
            result.fold(
                onSuccess = { puntajesResponse ->
                    if (puntajesResponse.status) {
                        val puntos = puntajesResponse.puntos
                        sessionManager.saveUserPoints(puntos)
                        Result.success(puntos)
                    } else {
                        Result.failure(Exception("Error al obtener puntajes: ${puntajesResponse.status}"))
                    }
                },
                onFailure = { exception ->
                    Result.failure(exception)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshPoints(): Result<PuntosData> {
        return getCurrentPoints()
    }
}
