package com.example.ecoscam.api

import com.example.ecoscam.data.SponsorsResponse
import retrofit2.Response
import retrofit2.http.GET

interface SponsorsApiService {
    @GET("api/patrocinadores")
    suspend fun getSponsors(): Response<SponsorsResponse>
}
