package com.example.module6.nobelprize.domain.repository

import com.example.module6.nobelprize.domain.model.NobelPrize

interface NobelPrizeRepository {
    suspend fun getPrizes(
        year: Int? = null,
        category: String? = null,
        limit: Int = 25,
        offset: Int = 0
    ): Result<List<NobelPrize>>
    
    suspend fun getPrizeDetail(year: Int, category: String): Result<NobelPrize>
}
