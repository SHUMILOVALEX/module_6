package com.example.server.domain.repository

import com.example.server.domain.model.NobelPrize

interface PrizeRepository {
    fun getAllPrizes(): List<NobelPrize>
    fun getPrizeByYearAndCategory(year: Int, category: String): NobelPrize?
    fun getLaureatesByPrize(year: Int, category: String): List<com.example.server.domain.model.Laureate>
    fun getPrizeById(id: Int): NobelPrize?
}
