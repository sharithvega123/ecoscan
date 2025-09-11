package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.MisCanjesResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface CanjeApiService {
    @GET("api/miscanjes")
    suspend fun getMisCanjes(
        @Header("Authorization") token: String,
        @Query("idusuario") idusuario: Int
    ): Response<MisCanjesResponse>
    
    @FormUrlEncoded
    @POST("api/canjear")
    suspend fun canjearProducto(
        @Header("Authorization") token: String,
        @Field("producto_id") productoId: Int,
        @Field("canjeado_por") canjeadoPor: Int,
        @Field("puntos_aprovechables") puntosAprovechables: Int,
        @Field("puntos_no_aprovechables") puntosNoAprovechables: Int,
        @Field("puntos_papel") puntosPapel: Int,
        @Field("estado") estado: String
    ): Response<com.ideatech.ecoscan.data.CanjeResponse>
}
