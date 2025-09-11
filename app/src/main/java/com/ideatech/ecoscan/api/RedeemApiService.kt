package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.data.RedeemResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface RedeemApiService {
    @FormUrlEncoded
    @POST("api/capturas/canjear")
    suspend fun redeemCode(
        @Header("Authorization") token: String,
        @Header("Accept") accept: String = "application/json",
        @Field("codigo") codigo: String,
        @Field("idusuario") idUsuario: Int
    ): Response<RedeemResponse>
}


