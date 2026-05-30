package com.example.module6.auth.data.remote

import com.example.module6.auth.data.remote.dto.LoginRequestDto
import com.example.module6.auth.data.remote.dto.LoginResponseDto
import com.example.module6.auth.data.remote.dto.UserDto
import com.example.module6.auth.data.remote.dto.UsersResponseDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthApiClient(
    private val client: HttpClient,
    private val tokenProvider: suspend () -> String?
) {
    suspend fun login(username: String, password: String): LoginResponseDto {
        return client.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(username, password))
        }.body()
    }
    
    suspend fun getUsers(): UsersResponseDto {
        return client.get("$BASE_URL/users") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    suspend fun getUserById(id: Int): UserDto {
        return client.get("$BASE_URL/users/$id") {
            tokenProvider()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.body()
    }
    
    companion object {
        const val BASE_URL = "https://dummyjson.com"
    }
}
