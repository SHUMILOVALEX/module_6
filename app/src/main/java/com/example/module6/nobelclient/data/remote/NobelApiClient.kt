package com.example.module6.nobelclient.data.remote

import com.example.module6.nobelclient.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class NobelApiClient(
    private val client: HttpClient,
    private val tokenProvider: suspend () -> String?
) {
    suspend fun login(username: String, password: String): LoginResponseDto {
        return client.post("$BASE_URL/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(username, password))
        }.body()
    }
    
    suspend fun getCurrentUser(): UserDto {
        return client.get("$BASE_URL/users/me") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    suspend fun getPrizes(): List<PrizeDto> {
        return client.get("$BASE_URL/prizes").body()
    }
    
    suspend fun getFavoritePrizes(): List<PrizeDto> {
        return client.get("$BASE_URL/users/me/prizes") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    suspend fun addFavorite(prizeId: Int): MessageDto {
        return client.post("$BASE_URL/users/me/prizes/$prizeId") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    suspend fun removeFavorite(prizeId: Int): MessageDto {
        return client.delete("$BASE_URL/users/me/prizes/$prizeId") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    companion object {
        // Change this to your server URL
        // For local testing: "http://10.0.2.2:8080" (Android emulator)
        // For real device on same network: "http://YOUR_PC_IP:8080"
        const val BASE_URL = "http://10.0.2.2:8080"
    }
}
