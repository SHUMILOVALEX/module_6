package com.example.serverdb.domain.repository

import com.example.serverdb.domain.model.NobelPrize

interface PrizeRepository {
    suspend fun getAllPrizes(): List<NobelPrize>
    suspend fun getPrizeById(id: Int): NobelPrize?
    suspend fun getPrizesByYear(year: Int): List<NobelPrize>
    suspend fun getPrizesByCategory(category: String): List<NobelPrize>
    suspend fun getUserFavoritePrizes(userId: Int): List<NobelPrize>
    suspend fun addUserFavoritePrize(userId: Int, prizeId: Int): Boolean
    suspend fun removeUserFavoritePrize(userId: Int, prizeId: Int): Boolean
}
