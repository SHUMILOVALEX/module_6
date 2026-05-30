package com.example.module6.auth.di

import android.content.Context
import com.example.module6.auth.data.local.TokenDataStore
import com.example.module6.auth.data.remote.AuthApiClient
import com.example.module6.auth.data.repository.AuthRepositoryImpl
import com.example.module6.auth.domain.repository.AuthRepository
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
object AuthModule {
    
    @Provides
    @Singleton
    fun provideTokenDataStore(
        @ApplicationContext context: Context
    ): TokenDataStore {
        return TokenDataStore(context)
    }
    
    @Provides
    @Singleton
    @Named("AuthClient")
    fun provideAuthKtorClient(): HttpClient {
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
    fun provideAuthApiClient(
        @Named("AuthClient") client: HttpClient,
        tokenDataStore: TokenDataStore
    ): AuthApiClient {
        return AuthApiClient(client) { tokenDataStore.getToken() }
    }
    
    @Provides
    @Singleton
    fun provideAuthRepository(
        apiClient: AuthApiClient,
        tokenDataStore: TokenDataStore
    ): AuthRepository {
        return AuthRepositoryImpl(apiClient, tokenDataStore)
    }
}
