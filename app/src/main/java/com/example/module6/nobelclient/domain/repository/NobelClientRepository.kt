package com.example.module6.nobelclient.domain.repository

import com.example.module6.nobelclient.domain.model.NobelAuthResult
import com.example.module6.nobelclient.domain.model.NobelPrizeItem
import com.example.module6.nobelclient.domain.model.NobelUser

interface NobelClientRepository {
    suspend fun login(username: String, password: String): Result<NobelAuthResult>
    suspend fun getCurrentUser(): Result<NobelUser>
    suspend fun getPrizes(): Result<List<NobelPrizeItem>>
    suspend fun getFavoritePrizes(): Result<List<NobelPrizeItem>>
    suspend fun addFavorite(prizeId: Int): Result<Unit>
    suspend fun removeFavorite(prizeId: Int): Result<Unit>
    suspend fun saveToken(token: String)
    suspend fun getToken(): String?
    suspend fun clearToken()
    suspend fun isLoggedIn(): Boolean
}
