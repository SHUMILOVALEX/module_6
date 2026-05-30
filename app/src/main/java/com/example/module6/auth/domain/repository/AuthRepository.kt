package com.example.module6.auth.domain.repository

import com.example.module6.auth.domain.model.AuthResult
import com.example.module6.auth.domain.model.User

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<AuthResult>
    suspend fun getUsers(): Result<List<User>>
    suspend fun getUserById(id: Int): Result<User>
    suspend fun saveToken(token: String)
    suspend fun getToken(): String?
    suspend fun clearToken()
    suspend fun isLoggedIn(): Boolean
}
