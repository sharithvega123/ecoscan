package com.ideatech.ecoscan.api

import com.ideatech.ecoscan.config.ApiConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
                .header(ApiConfig.ACCEPT_HEADER, ApiConfig.APPLICATION_JSON)
                .header(ApiConfig.CONTENT_TYPE_HEADER, ApiConfig.APPLICATION_JSON)
            
            chain.proceed(requestBuilder.build())
        }
        .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
        .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
        .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
        .build()
    
    private val gson = GsonBuilder()
        .setLenient()
        .serializeNulls()
        .create()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
    
    val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)
    val sponsorsApiService: SponsorsApiService = retrofit.create(SponsorsApiService::class.java)
    val inventoryApiService: InventoryApiService = retrofit.create(InventoryApiService::class.java)
    val canjeApiService: CanjeApiService = retrofit.create(CanjeApiService::class.java)
    val redeemApiService: RedeemApiService = retrofit.create(RedeemApiService::class.java)
}
