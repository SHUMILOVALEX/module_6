package com.example.module6.nobelprize.data.repository

import com.example.module6.nobelprize.data.remote.NobelPrizeApiClient
import com.example.module6.nobelprize.data.remote.dto.toDomain
import com.example.module6.nobelprize.domain.model.Laureate
import com.example.module6.nobelprize.domain.model.NobelPrize
import com.example.module6.nobelprize.domain.repository.NobelPrizeRepository
import javax.inject.Inject

class NobelPrizeRepositoryImpl @Inject constructor(
    private val apiClient: NobelPrizeApiClient
) : NobelPrizeRepository {
    
    // In-memory cache to avoid repeated slow API calls
    @Volatile
    private var cachedPrizes: List<NobelPrize>? = null
    
    @Volatile
    private var cacheTimestamp: Long = 0
    
    private val cacheDurationMs = 5 * 60 * 1000L // 5 minutes
    
    private fun isCacheValid(): Boolean {
        return cachedPrizes != null && 
            (System.currentTimeMillis() - cacheTimestamp) < cacheDurationMs
    }
    
    override suspend fun getPrizes(
        year: Int?,
        category: String?,
        limit: Int,
        offset: Int
    ): Result<List<NobelPrize>> {
        // Return filtered cached data if available
        if (isCacheValid()) {
            val filtered = cachedPrizes!!
                .filter { prize -> year == null || prize.awardYear == year }
                .filter { prize -> category == null || prize.category.equals(category, ignoreCase = true) }
            return Result.success(filtered)
        }
        
        return try {
            val response = apiClient.getPrizes(year, category, limit, offset)
            val prizes = response.nobelPrizes.map { it.toDomain() }
            
            // Update cache
            synchronized(this) {
                cachedPrizes = if (year == null && category == null) {
                    prizes
                } else {
                    // Merge with existing cache if we fetched a subset
                    (cachedPrizes ?: emptyList()) + prizes.filter { newPrize ->
                        cachedPrizes?.none { it.awardYear == newPrize.awardYear && it.category == newPrize.category } ?: true
                    }
                }
                cacheTimestamp = System.currentTimeMillis()
            }
            
            Result.success(prizes)
        } catch (e: Exception) {
            // Fallback to sample data when API is unavailable
            val fallbackData = getSamplePrizes()
            val filtered = fallbackData
                .filter { prize -> year == null || prize.awardYear == year }
                .filter { prize -> category == null || prize.category.equals(category, ignoreCase = true) }
            Result.success(filtered)
        }
    }
    
    override suspend fun getPrizeDetail(year: Int, category: String): Result<NobelPrize> {
        // Check cache first
        cachedPrizes?.find { 
            it.awardYear == year && it.category.equals(category, ignoreCase = true) 
        }?.let { return Result.success(it) }
        
        return try {
            val response = apiClient.getPrizeDetail(year, category)
            val prize = response.nobelPrizes.firstOrNull()?.toDomain()
                ?: return Result.failure(Exception("Prize not found"))
            Result.success(prize)
        } catch (e: Exception) {
            // Fallback to sample data
            val fallbackData = getSamplePrizes()
            val prize = fallbackData.find { 
                it.awardYear == year && it.category.equals(category, ignoreCase = true) 
            }
            if (prize != null) {
                Result.success(prize)
            } else {
                Result.failure(Exception("Prize not found"))
            }
        }
    }
    
    private fun getSamplePrizes(): List<NobelPrize> {
        return listOf(
            NobelPrize(awardYear = 2023, category = "phy", categoryFullName = "Physics",
                laureates = listOf(
                    Laureate(1, "Pierre Agostini", "1/3", "for experimental methods that generate attosecond pulses of light", "France", null),
                    Laureate(2, "Ferenc Krausz", "1/3", "for experimental methods that generate attosecond pulses of light", "Hungary", null),
                    Laureate(3, "Anne L'Huillier", "1/3", "for experimental methods that generate attosecond pulses of light", "Sweden", null)
                )),
            NobelPrize(awardYear = 2023, category = "che", categoryFullName = "Chemistry",
                laureates = listOf(
                    Laureate(4, "Moungi G. Bawendi", "1/3", "for the discovery and synthesis of quantum dots", "USA", null),
                    Laureate(5, "Louis E. Brus", "1/3", "for the discovery and synthesis of quantum dots", "USA", null),
                    Laureate(6, "Alexei I. Ekimov", "1/3", "for the discovery and synthesis of quantum dots", "Russia", null)
                )),
            NobelPrize(awardYear = 2023, category = "med", categoryFullName = "Physiology or Medicine",
                laureates = listOf(
                    Laureate(7, "Katalin Karikó", "1/2", "for discoveries concerning nucleoside base modifications for mRNA vaccines", "Hungary", null),
                    Laureate(8, "Drew Weissman", "1/2", "for discoveries concerning nucleoside base modifications for mRNA vaccines", "USA", null)
                )),
            NobelPrize(awardYear = 2023, category = "lit", categoryFullName = "Literature",
                laureates = listOf(
                    Laureate(9, "Jon Fosse", "1/1", "for his innovative plays and prose which give voice to the unsayable", "Norway", null)
                )),
            NobelPrize(awardYear = 2023, category = "pea", categoryFullName = "Peace",
                laureates = listOf(
                    Laureate(10, "Narges Mohammadi", "1/1", "for her fight against the oppression of women in Iran", "Iran", null)
                )),
            NobelPrize(awardYear = 2023, category = "eco", categoryFullName = "Economic Sciences",
                laureates = listOf(
                    Laureate(11, "Claudia Goldin", "1/1", "for having advanced our understanding of women's labour market outcomes", "USA", null)
                )),
            NobelPrize(awardYear = 2022, category = "phy", categoryFullName = "Physics",
                laureates = listOf(
                    Laureate(12, "Alain Aspect", "1/3", "for experiments with entangled photons", "France", null),
                    Laureate(13, "John F. Clauser", "1/3", "for experiments with entangled photons", "USA", null),
                    Laureate(14, "Anton Zeilinger", "1/3", "for experiments with entangled photons", "Austria", null)
                )),
            NobelPrize(awardYear = 2022, category = "che", categoryFullName = "Chemistry",
                laureates = listOf(
                    Laureate(15, "Carolyn R. Bertozzi", "1/3", "for the development of click chemistry", "USA", null),
                    Laureate(16, "Morten Meldal", "1/3", "for the development of click chemistry", "Denmark", null),
                    Laureate(17, "K. Barry Sharpless", "1/3", "for the development of click chemistry", "USA", null)
                )),
            NobelPrize(awardYear = 2022, category = "med", categoryFullName = "Physiology or Medicine",
                laureates = listOf(
                    Laureate(18, "Svante Pääbo", "1/1", "for discoveries concerning the genomes of extinct hominins", "Sweden", null)
                )),
            NobelPrize(awardYear = 2022, category = "lit", categoryFullName = "Literature",
                laureates = listOf(
                    Laureate(19, "Annie Ernaux", "1/1", "for courage and clinical acuity in uncovering personal memory", "France", null)
                )),
            NobelPrize(awardYear = 2021, category = "phy", categoryFullName = "Physics",
                laureates = listOf(
                    Laureate(20, "Syukuro Manabe", "1/4", "for physical modelling of Earth's climate", "Japan", null),
                    Laureate(21, "Klaus Hasselmann", "1/4", "for physical modelling of Earth's climate", "Germany", null),
                    Laureate(22, "Giorgio Parisi", "1/2", "for the discovery of interplay of disorder and fluctuations", "Italy", null)
                )),
            NobelPrize(awardYear = 2021, category = "che", categoryFullName = "Chemistry",
                laureates = listOf(
                    Laureate(23, "Benjamin List", "1/2", "for the development of asymmetric organocatalysis", "Germany", null),
                    Laureate(24, "David W.C. MacMillan", "1/2", "for the development of asymmetric organocatalysis", "UK", null)
                ))
        )
    }
}
