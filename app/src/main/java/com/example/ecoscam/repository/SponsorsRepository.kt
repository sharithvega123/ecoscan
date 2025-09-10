package com.example.ecoscam.repository

import com.example.ecoscam.api.SponsorsApiService
import com.example.ecoscam.data.Patrocinador
import com.example.ecoscam.data.SponsorsResponse
import javax.inject.Inject

class SponsorsRepository @Inject constructor(
    private val sponsorsApiService: SponsorsApiService
) {
    suspend fun getSponsors(): Result<List<Patrocinador>> {
        return try {
            val response = sponsorsApiService.getSponsors()
            if (response.isSuccessful && response.body() != null) {
                val sponsorsResponse = response.body()!!
                if (sponsorsResponse.status) {
                    Result.success(sponsorsResponse.patrocinadores)
                } else {
                    Result.failure(Exception("API returned status false"))
                }
            } else {
                Result.failure(Exception("Failed to fetch sponsors: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
