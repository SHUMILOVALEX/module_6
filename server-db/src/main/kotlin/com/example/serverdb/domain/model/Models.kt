package com.example.serverdb.domain.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class User(
    val id: Int,
    val username: String,
    val role: String
)

@Serializable
data class NobelPrize(
    val id: Int,
    val awardYear: Int,
    val category: String,
    val fullName: String,
    val motivation: String,
    val detailLink: String? = null
)

@Serializable
data class Laureate(
    val id: Int,
    val prizeId: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val portraitUrl: String? = null
)

@Serializable
data class UserPrize(
    val userId: Int,
    val prizeId: Int,
    val addedAt: String
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val expiresIn: Long,
    val user: User
)

@Serializable
data class ErrorResponse(
    val message: String,
    val code: Int
)

@Serializable
data class MessageResponse(
    val message: String
)
