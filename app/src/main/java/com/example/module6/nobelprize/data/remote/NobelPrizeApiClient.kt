package com.example.module6.nobelprize.data.remote

import com.example.module6.nobelprize.data.remote.dto.NobelPrizesResponseDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class NobelPrizeApiClient(
    private val client: HttpClient
) {
    suspend fun getPrizes(
        year: Int? = null,
        category: String? = null,
        limit: Int = 25,
        offset: Int = 0
    ): NobelPrizesResponseDto {
        return client.get(BASE_URL) {
            parameter("limit", limit)
            parameter("offset", offset)
            year?.let { parameter("nobelPrizeYear", it) }
            category?.let { parameter("nobelPrizeCategory", it) }
        }.body()
    }
    
    suspend fun getPrizeDetail(year: Int, category: String): NobelPrizesResponseDto {
        return client.get(BASE_URL) {
            parameter("nobelPrizeYear", year)
            parameter("nobelPrizeCategory", category)
            parameter("limit", 1)
        }.body()
    }
    
    companion object {
        const val BASE_URL = "https://api.nobelprize.org/2.1/nobelPrizes"
    }
}
