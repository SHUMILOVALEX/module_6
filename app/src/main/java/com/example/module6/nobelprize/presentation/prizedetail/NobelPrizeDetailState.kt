package com.example.module6.nobelprize.presentation.prizedetail

import com.example.module6.nobelprize.domain.model.NobelPrize

data class NobelPrizeDetailState(
    val prize: NobelPrize? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
