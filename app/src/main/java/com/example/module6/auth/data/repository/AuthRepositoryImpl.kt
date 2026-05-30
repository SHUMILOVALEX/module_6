package com.example.module6.auth.data.repository

import com.example.module6.auth.data.local.TokenDataStore
import com.example.module6.auth.data.remote.AuthApiClient
import com.example.module6.auth.data.remote.dto.toAuthResult
import com.example.module6.auth.data.remote.dto.toDomain
import com.example.module6.auth.domain.model.AuthResult
import com.example.module6.auth.domain.model.User
import com.example.module6.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiClient: AuthApiClient,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {
    
    // Simple in-memory cache for user lists
    @Volatile
    private var cachedUsers: List<User>? = null
    
    @Volatile
    private var cachedUserMap: Map<Int, User>? = null
    
    override suspend fun login(username: String, password: String): Result<AuthResult> {
        return try {
            val response = apiClient.login(username, password)
            Result.success(response.toAuthResult())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getUsers(): Result<List<User>> {
        // Return cached data if available
        cachedUsers?.let { return Result.success(it) }
        
        return try {
            val response = apiClient.getUsers()
            val users = response.users.map { it.toDomain() }
            cachedUsers = users
            cachedUserMap = users.associateBy { it.id }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getUserById(id: Int): Result<User> {
        // Check cache first
        cachedUserMap?.get(id)?.let { return Result.success(it) }
        
        return try {
            val response = apiClient.getUserById(id)
            val user = response.toDomain()
            // Update cache
            cachedUserMap = (cachedUserMap ?: emptyMap()) + (id to user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun saveToken(token: String) {
        tokenDataStore.saveToken(token)
    }
    
    override suspend fun getToken(): String? {
        return tokenDataStore.getToken()
    }
    
    override suspend fun clearToken() {
        tokenDataStore.clearToken()
        // Clear user cache on logout
        cachedUsers = null
        cachedUserMap = null
    }
    
    override suspend fun isLoggedIn(): Boolean {
        return tokenDataStore.isLoggedIn()
    }
}
