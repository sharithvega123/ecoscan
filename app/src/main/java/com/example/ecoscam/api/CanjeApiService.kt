package com.example.ecoscam.api

import com.example.ecoscam.data.CanjeResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface CanjeApiService {
    @FormUrlEncoded
    @POST(com.example.ecoscam.config.ApiConfig.CANJEAR_ENDPOINT)
    suspend fun canjearProducto(
        @Header("Authorization") token: String,
        @Header("Accept") accept: String = "application/json",
        @Field("producto_id") productoId: Int,
        @Field("canjeado_por") canjeadoPor: Int,
        @Field("puntos_aprovechables") puntosAprovechables: Int,
        @Field("puntos_no_aprovechables") puntosNoAprovechables: Int,
        @Field("puntos_papel") puntosPapel: Int,
        @Field("estado") estado: String = "pendiente"
    ): Response<CanjeResponse>
}


