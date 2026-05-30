package com.example.module6.auth.domain.model

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val image: String
)

data class AuthResult(
    val token: String,
    val refreshToken: String,
    val user: User
)
