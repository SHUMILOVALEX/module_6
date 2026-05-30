package com.example.module6.auth.data.remote.dto

import com.example.module6.auth.domain.model.AuthResult
import com.example.module6.auth.domain.model.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    @SerialName("username")
    val username: String,
    @SerialName("password")
    val password: String,
    @SerialName("expiresInMins")
    val expiresInMins: Int = 30
)

@Serializable
data class LoginResponseDto(
    @SerialName("accessToken")
    val accessToken: String,
    @SerialName("refreshToken")
    val refreshToken: String,
    @SerialName("id")
    val id: Int,
    @SerialName("username")
    val username: String,
    @SerialName("email")
    val email: String,
    @SerialName("firstName")
    val firstName: String,
    @SerialName("lastName")
    val lastName: String,
    @SerialName("image")
    val image: String
)

@Serializable
data class UsersResponseDto(
    @SerialName("users")
    val users: List<UserDto>
)

@Serializable
data class UserDto(
    @SerialName("id")
    val id: Int,
    @SerialName("username")
    val username: String,
    @SerialName("email")
    val email: String,
    @SerialName("firstName")
    val firstName: String,
    @SerialName("lastName")
    val lastName: String,
    @SerialName("image")
    val image: String
)

fun LoginResponseDto.toAuthResult(): AuthResult {
    return AuthResult(
        token = accessToken,
        refreshToken = refreshToken,
        user = User(
            id = id,
            username = username,
            email = email,
            firstName = firstName,
            lastName = lastName,
            image = image
        )
    )
}

fun UserDto.toDomain(): User {
    return User(
        id = id,
        username = username,
        email = email,
        firstName = firstName,
        lastName = lastName,
        image = image
    )
}
