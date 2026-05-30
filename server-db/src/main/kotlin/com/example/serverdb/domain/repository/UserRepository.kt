package com.example.serverdb.domain.repository

import com.example.serverdb.domain.model.User

interface UserRepository {
    suspend fun findByUsername(username: String): User?
    suspend fun findById(id: Int): User?
    suspend fun validatePassword(username: String, password: String): Boolean
    suspend fun createUser(username: String, password: String, role: String = "user"): User
}
