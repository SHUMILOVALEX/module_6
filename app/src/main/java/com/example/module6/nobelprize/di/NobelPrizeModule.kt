package com.example.module6.nobelprize.di

import com.example.module6.nobelprize.data.remote.NobelPrizeApiClient
import com.example.module6.nobelprize.data.repository.NobelPrizeRepositoryImpl
import com.example.module6.nobelprize.domain.repository.NobelPrizeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NobelPrizeModule {
    
    @Provides
    @Singleton
    @Named("NobelPrizeClient")
    fun provideKtorClient(): HttpClient {
        return HttpClient(Android) {
            engine {
                connectTimeout = 10_000
                socketTimeout = 10_000
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.INFO
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 15000
                connectTimeoutMillis = 10000
                socketTimeoutMillis = 10000
            }
            defaultRequest {
                header("User-Agent", "Module6App/1.0 (Android)")
            }
        }
    }
    
    @Provides
    @Singleton
    fun provideNobelPrizeApiClient(
        @Named("NobelPrizeClient") client: HttpClient
    ): NobelPrizeApiClient {
        return NobelPrizeApiClient(client)
    }
    
    @Provides
    @Singleton
    fun provideNobelPrizeRepository(
        apiClient: NobelPrizeApiClient
    ): NobelPrizeRepository {
        return NobelPrizeRepositoryImpl(apiClient)
    }
}
