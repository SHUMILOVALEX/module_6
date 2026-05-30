package com.example.module6.nobelprize.domain.model

data class NobelPrize(
    val awardYear: Int,
    val category: String,
    val categoryFullName: String,
    val laureates: List<Laureate>
)

data class Laureate(
    val id: Int,
    val fullName: String,
    val portion: String,
    val motivation: String,
    val birthCountry: String?,
    val portraitUrl: String?
)
