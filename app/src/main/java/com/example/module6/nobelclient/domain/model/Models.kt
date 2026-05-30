package com.example.module6.nobelclient.domain.model

data class NobelUser(
    val id: Int,
    val username: String,
    val role: String
)

data class NobelPrizeItem(
    val id: Int,
    val awardYear: Int,
    val category: String,
    val fullName: String,
    val motivation: String,
    val detailLink: String?,
    val isFavorite: Boolean = false
)

data class NobelAuthResult(
    val token: String,
    val expiresIn: Long,
    val user: NobelUser
)
