package com.example.server.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class NobelPrize(
    val id: Int,
    val awardYear: Int,
    val category: String,
    val categoryFullName: String,
    val laureates: List<Laureate>
)

@Serializable
data class Laureate(
    val id: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val birthCountry: String? = null,
    val portraitUrl: String? = null
)

// User data for auth (not serialized to client)
class UserData(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val role: String,
    val favoritePrizeIds: MutableSet<Int> = mutableSetOf()
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val expiresIn: Long
)

@Serializable
data class UserInfo(
    val id: Int,
    val username: String,
    val role: String
)

@Serializable
data class PrizeListItem(
    val id: Int,
    val awardYear: Int,
    val category: String,
    val fullName: String,
    val motivation: String,
    val detailLink: String? = null
)

@Serializable
data class ErrorResponse(
    val message: String,
    val code: Int
)
