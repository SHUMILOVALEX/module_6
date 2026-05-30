package com.example.module6.nobelprize.domain.usecase

import com.example.module6.nobelprize.domain.model.NobelPrize
import com.example.module6.nobelprize.domain.repository.NobelPrizeRepository
import javax.inject.Inject

class GetNobelPrizeDetailUseCase @Inject constructor(
    private val repository: NobelPrizeRepository
) {
    suspend operator fun invoke(year: Int, category: String): Result<NobelPrize> {
        return repository.getPrizeDetail(year, category)
    }
}
