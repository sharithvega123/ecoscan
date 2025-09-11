package com.ideatech.ecoscan.di

import com.ideatech.ecoscan.api.NetworkModule
import com.ideatech.ecoscan.api.SponsorsApiService
import com.ideatech.ecoscan.api.InventoryApiService
import com.ideatech.ecoscan.api.CanjeApiService
import com.ideatech.ecoscan.api.RedeemApiService
import com.ideatech.ecoscan.repository.SponsorsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideSponsorsApiService(): SponsorsApiService {
        return NetworkModule.sponsorsApiService
    }
    
    @Provides
    @Singleton
    fun provideSponsorsRepository(): SponsorsRepository {
        return SponsorsRepository()
    }
    
    @Provides
    @Singleton
    fun provideInventoryApiService(): InventoryApiService {
        return NetworkModule.inventoryApiService
    }
    
    @Provides
    @Singleton
    fun provideCanjeApiService(): CanjeApiService {
        return NetworkModule.canjeApiService
    }
    
    @Provides
    @Singleton
    fun provideRedeemApiService(): RedeemApiService {
        return NetworkModule.redeemApiService
    }
}
