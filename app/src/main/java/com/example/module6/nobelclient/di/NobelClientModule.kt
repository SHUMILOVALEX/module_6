package com.example.module6.nobelclient.di

import android.content.Context
import com.example.module6.nobelclient.data.local.NobelTokenDataStore
import com.example.module6.nobelclient.data.remote.NobelApiClient
import com.example.module6.nobelclient.data.repository.NobelClientRepositoryImpl
import com.example.module6.nobelclient.domain.repository.NobelClientRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NobelClientModule {
    
    @Provides
    @Singleton
    fun provideNobelTokenDataStore(
        @ApplicationContext context: Context
    ): NobelTokenDataStore {
        return NobelTokenDataStore(context)
    }
    
    @Provides
    @Singleton
    @Named("NobelClient")
    fun provideNobelKtorClient(): HttpClient {
        return HttpClient(Android) {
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
        }
    }
    
    @Provides
    @Singleton
    fun provideNobelApiClient(
        @Named("NobelClient") client: HttpClient,
        tokenDataStore: NobelTokenDataStore
    ): NobelApiClient {
        return NobelApiClient(client) { tokenDataStore.getToken() }
    }
    
    @Provides
    @Singleton
    fun provideNobelClientRepository(
        apiClient: NobelApiClient,
        tokenDataStore: NobelTokenDataStore
    ): NobelClientRepository {
        return NobelClientRepositoryImpl(apiClient, tokenDataStore)
    }
}
