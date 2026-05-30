package com.example.module6.nobelprize.domain.usecase

import com.example.module6.nobelprize.domain.model.NobelPrize
import com.example.module6.nobelprize.domain.repository.NobelPrizeRepository
import javax.inject.Inject

class GetNobelPrizesUseCase @Inject constructor(
    private val repository: NobelPrizeRepository
) {
    suspend operator fun invoke(
        year: Int? = null,
        category: String? = null
    ): Result<List<NobelPrize>> {
        return repository.getPrizes(year = year, category = category)
    }
}
