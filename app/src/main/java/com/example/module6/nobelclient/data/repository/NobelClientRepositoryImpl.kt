package com.example.module6.nobelclient.data.repository

import com.example.module6.nobelclient.data.local.NobelTokenDataStore
import com.example.module6.nobelclient.data.remote.NobelApiClient
import com.example.module6.nobelclient.data.remote.dto.toDomain
import com.example.module6.nobelclient.domain.model.NobelAuthResult
import com.example.module6.nobelclient.domain.model.NobelPrizeItem
import com.example.module6.nobelclient.domain.model.NobelUser
import com.example.module6.nobelclient.domain.repository.NobelClientRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class NobelClientRepositoryImpl @Inject constructor(
    private val apiClient: NobelApiClient,
    private val tokenDataStore: NobelTokenDataStore
) : NobelClientRepository {
    
    override suspend fun login(username: String, password: String): Result<NobelAuthResult> {
        return try {
            val response = apiClient.login(username, password)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCurrentUser(): Result<NobelUser> {
        return try {
            val response = apiClient.getCurrentUser()
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getPrizes(): Result<List<NobelPrizeItem>> {
        return try {
            coroutineScope {
                val prizesDeferred = async { apiClient.getPrizes() }
                val favoritesDeferred = async {
                    try {
                        if (isLoggedIn()) apiClient.getFavoritePrizes().map { it.id }.toSet()
                        else emptySet()
                    } catch (_: Exception) { emptySet() }
                }
                val prizes = prizesDeferred.await()
                val favorites = favoritesDeferred.await()
                Result.success(prizes.map { it.toDomain(isFavorite = it.id in favorites) })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getFavoritePrizes(): Result<List<NobelPrizeItem>> {
        return try {
            val response = apiClient.getFavoritePrizes()
            Result.success(response.map { it.toDomain(isFavorite = true) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addFavorite(prizeId: Int): Result<Unit> {
        return try {
            apiClient.addFavorite(prizeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeFavorite(prizeId: Int): Result<Unit> {
        return try {
            apiClient.removeFavorite(prizeId)
            Result.success(Unit)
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
    }
    
    override suspend fun isLoggedIn(): Boolean {
        return tokenDataStore.isLoggedIn()
    }
}
