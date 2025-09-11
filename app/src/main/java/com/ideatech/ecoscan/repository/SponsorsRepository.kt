package com.ideatech.ecoscan.repository

import com.ideatech.ecoscan.api.SponsorsHttpService
import com.ideatech.ecoscan.data.Patrocinador

class SponsorsRepository {
    private val sponsorsHttpService = SponsorsHttpService()
    suspend fun getSponsors(token: String): Result<List<Patrocinador>> {
        return try {
            val result = sponsorsHttpService.getSponsors(token)
            result.fold(
                onSuccess = { sponsorsResponse ->
                    if (sponsorsResponse.status) {
                        Result.success(sponsorsResponse.patrocinadores)
                    } else {
                        Result.failure(Exception("API returned status false"))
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
}
