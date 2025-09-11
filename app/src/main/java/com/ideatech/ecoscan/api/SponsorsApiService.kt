package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.SponsorsResponse
import retrofit2.Response
import retrofit2.http.GET

interface SponsorsApiService {
    @GET("api/patrocinadores")
    suspend fun getSponsors(): Response<SponsorsResponse>
}
