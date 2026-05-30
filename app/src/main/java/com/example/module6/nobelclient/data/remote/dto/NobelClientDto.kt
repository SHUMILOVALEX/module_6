package com.example.module6.nobelclient.data.remote.dto

import com.example.module6.nobelclient.domain.model.NobelAuthResult
import com.example.module6.nobelclient.domain.model.NobelPrizeItem
import com.example.module6.nobelclient.domain.model.NobelUser
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    @SerialName("username")
    val username: String,
    @SerialName("password")
    val password: String
)

@Serializable
data class LoginResponseDto(
    @SerialName("token")
    val token: String,
    @SerialName("expiresIn")
    val expiresIn: Long,
    @SerialName("user")
    val user: UserDto
)

@Serializable
data class UserDto(
    @SerialName("id")
    val id: Int,
    @SerialName("username")
    val username: String,
    @SerialName("role")
    val role: String
)

@Serializable
data class PrizeDto(
    @SerialName("id")
    val id: Int,
    @SerialName("awardYear")
    val awardYear: Int,
    @SerialName("category")
    val category: String,
    @SerialName("fullName")
    val fullName: String,
    @SerialName("motivation")
    val motivation: String,
    @SerialName("detailLink")
    val detailLink: String? = null
)

@Serializable
data class MessageDto(
    @SerialName("message")
    val message: String
)

fun LoginResponseDto.toDomain(): NobelAuthResult {
    return NobelAuthResult(
        token = token,
        expiresIn = expiresIn,
        user = user.toDomain()
    )
}

fun UserDto.toDomain(): NobelUser {
    return NobelUser(
        id = id,
        username = username,
        role = role
    )
}

fun PrizeDto.toDomain(isFavorite: Boolean = false): NobelPrizeItem {
    return NobelPrizeItem(
        id = id,
        awardYear = awardYear,
        category = category,
        fullName = fullName,
        motivation = motivation,
        detailLink = detailLink,
        isFavorite = isFavorite
    )
}
