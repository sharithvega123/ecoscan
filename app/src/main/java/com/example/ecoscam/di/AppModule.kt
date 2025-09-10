package com.example.ecoscam.di

import com.example.ecoscam.api.NetworkModule
import com.example.ecoscam.api.SponsorsApiService
import com.example.ecoscam.repository.SponsorsRepository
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
    fun provideSponsorsRepository(
        sponsorsApiService: SponsorsApiService
    ): SponsorsRepository {
        return SponsorsRepository(sponsorsApiService)
    }
}
