package com.example.module6.nobelprize.data.remote.dto

import com.example.module6.nobelprize.domain.model.Laureate
import com.example.module6.nobelprize.domain.model.NobelPrize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NobelPrizesResponseDto(
    @SerialName("nobelPrizes")
    val nobelPrizes: List<NobelPrizeDto>
)

@Serializable
data class NobelPrizeDto(
    @SerialName("awardYear")
    val awardYear: String,
    @SerialName("category")
    val category: CategoryDto,
    @SerialName("categoryFullName")
    val categoryFullName: CategoryDto? = null,
    @SerialName("laureates")
    val laureates: List<LaureateDto>? = null
)

@Serializable
data class CategoryDto(
    @SerialName("en")
    val en: String,
    @SerialName("no")
    val no: String? = null,
    @SerialName("se")
    val se: String? = null
)

@Serializable
data class LaureateDto(
    @SerialName("id")
    val id: String,
    @SerialName("knownName")
    val knownName: KnownNameDto? = null,
    @SerialName("fullName")
    val fullName: KnownNameDto? = null,
    @SerialName("portion")
    val portion: String,
    @SerialName("motivation")
    val motivation: MotivationDto? = null,
    @SerialName("links")
    val links: LinksDto? = null
)

@Serializable
data class KnownNameDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class MotivationDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class LinksDto(
    @SerialName("rel")
    val rel: String? = null,
    @SerialName("href")
    val href: String? = null
)

fun NobelPrizeDto.toDomain(): NobelPrize {
    return NobelPrize(
        awardYear = awardYear.toIntOrNull() ?: 0,
        category = category.en,
        categoryFullName = categoryFullName?.en ?: category.en,
        laureates = laureates?.map { it.toDomain() } ?: emptyList()
    )
}

fun LaureateDto.toDomain(): Laureate {
    return Laureate(
        id = id.toIntOrNull() ?: 0,
        fullName = fullName?.en ?: knownName?.en ?: "Unknown",
        portion = portion,
        motivation = motivation?.en ?: "",
        birthCountry = null,
        portraitUrl = null
    )
}
