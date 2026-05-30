package com.example.module6.nobelprize.presentation.prizelist

import com.example.module6.nobelprize.domain.model.NobelPrize

data class NobelPrizeListState(
    val prizes: List<NobelPrize> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedYear: Int? = null,
    val selectedCategory: String? = null,
    val categories: List<String> = listOf(
        "phy", "che", "med", "lit", "pea", "eco"
    ),
    val categoryNames: Map<String, String> = mapOf(
        "phy" to "Physics",
        "che" to "Chemistry",
        "med" to "Medicine",
        "lit" to "Literature",
        "pea" to "Peace",
        "eco" to "Economics"
    )
)
