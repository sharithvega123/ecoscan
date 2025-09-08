package com.example.ecoscam.api

import com.example.ecoscam.data.InventoryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface InventoryApiService {
    @GET("api/obtenerInventario")
    suspend fun getInventory(
        @Header("Authorization") token: String,
        @Header("Accept") accept: String = "application/json"
    ): Response<InventoryResponse>
}
