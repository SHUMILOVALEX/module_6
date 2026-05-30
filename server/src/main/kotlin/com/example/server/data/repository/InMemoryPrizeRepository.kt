package com.example.server.data.repository

import com.example.server.domain.model.Laureate
import com.example.server.domain.model.NobelPrize
import com.example.server.domain.repository.PrizeRepository

class InMemoryPrizeRepository : PrizeRepository {
    
    private val prizes = listOf(
        NobelPrize(
            id = 1,
            awardYear = 2023,
            category = "physics",
            categoryFullName = "Physics",
            laureates = listOf(
                Laureate(
                    id = 1,
                    fullName = "Pierre Agostini",
                    portion = "1/3",
                    motivation = "for experimental methods that generate attosecond pulses of light for the study of electron dynamics in matter",
                    birthCountry = "France"
                ),
                Laureate(
                    id = 2,
                    fullName = "Ferenc Krausz",
                    portion = "1/3",
                    motivation = "for experimental methods that generate attosecond pulses of light for the study of electron dynamics in matter",
                    birthCountry = "Hungary"
                ),
                Laureate(
                    id = 3,
                    fullName = "Anne L'Huillier",
                    portion = "1/3",
                    motivation = "for experimental methods that generate attosecond pulses of light for the study of electron dynamics in matter",
                    birthCountry = "France"
                )
            )
        ),
        NobelPrize(
            id = 2,
            awardYear = 2023,
            category = "chemistry",
            categoryFullName = "Chemistry",
            laureates = listOf(
                Laureate(
                    id = 4,
                    fullName = "Moungi G. Bawendi",
                    portion = "1/3",
                    motivation = "for the discovery and synthesis of quantum dots",
                    birthCountry = "France"
                ),
                Laureate(
                    id = 5,
                    fullName = "Louis E. Brus",
                    portion = "1/3",
                    motivation = "for the discovery and synthesis of quantum dots",
                    birthCountry = "USA"
                ),
                Laureate(
                    id = 6,
                    fullName = "Alexei I. Ekimov",
                    portion = "1/3",
                    motivation = "for the discovery and synthesis of quantum dots",
                    birthCountry = "Russia"
                )
            )
        ),
        NobelPrize(
            id = 3,
            awardYear = 2023,
            category = "medicine",
            categoryFullName = "Physiology or Medicine",
            laureates = listOf(
                Laureate(
                    id = 7,
                    fullName = "Katalin Karikó",
                    portion = "1/2",
                    motivation = "for their discoveries concerning nucleoside base modifications that enabled the development of effective mRNA vaccines against COVID-19",
                    birthCountry = "Hungary"
                ),
                Laureate(
                    id = 8,
                    fullName = "Drew Weissman",
                    portion = "1/2",
                    motivation = "for their discoveries concerning nucleoside base modifications that enabled the development of effective mRNA vaccines against COVID-19",
                    birthCountry = "USA"
                )
            )
        ),
        NobelPrize(
            id = 4,
            awardYear = 2023,
            category = "literature",
            categoryFullName = "Literature",
            laureates = listOf(
                Laureate(
                    id = 9,
                    fullName = "Jon Fosse",
                    portion = "1/1",
                    motivation = "for his innovative plays and prose which give voice to the unsayable",
                    birthCountry = "Norway"
                )
            )
        ),
        NobelPrize(
            id = 5,
            awardYear = 2023,
            category = "peace",
            categoryFullName = "Peace",
            laureates = listOf(
                Laureate(
                    id = 10,
                    fullName = "Narges Mohammadi",
                    portion = "1/1",
                    motivation = "for her fight against the oppression of women in Iran and her efforts to promote human rights and freedom for all",
                    birthCountry = "Iran"
                )
            )
        ),
        NobelPrize(
            id = 6,
            awardYear = 2023,
            category = "economics",
            categoryFullName = "Economic Sciences",
            laureates = listOf(
                Laureate(
                    id = 11,
                    fullName = "Claudia Goldin",
                    portion = "1/1",
                    motivation = "for having advanced our understanding of women's labour market outcomes",
                    birthCountry = "USA"
                )
            )
        ),
        NobelPrize(
            id = 7,
            awardYear = 2022,
            category = "physics",
            categoryFullName = "Physics",
            laureates = listOf(
                Laureate(
                    id = 12,
                    fullName = "Alain Aspect",
                    portion = "1/3",
                    motivation = "for experiments with entangled photons, establishing the violation of Bell inequalities and pioneering quantum information science",
                    birthCountry = "France"
                ),
                Laureate(
                    id = 13,
                    fullName = "John F. Clauser",
                    portion = "1/3",
                    motivation = "for experiments with entangled photons, establishing the violation of Bell inequalities and pioneering quantum information science",
                    birthCountry = "USA"
                ),
                Laureate(
                    id = 14,
                    fullName = "Anton Zeilinger",
                    portion = "1/3",
                    motivation = "for experiments with entangled photons, establishing the violation of Bell inequalities and pioneering quantum information science",
                    birthCountry = "Austria"
                )
            )
        ),
        NobelPrize(
            id = 8,
            awardYear = 2022,
            category = "chemistry",
            categoryFullName = "Chemistry",
            laureates = listOf(
                Laureate(
                    id = 15,
                    fullName = "Carolyn R. Bertozzi",
                    portion = "1/3",
                    motivation = "for the development of click chemistry and bioorthogonal chemistry",
                    birthCountry = "USA"
                ),
                Laureate(
                    id = 16,
                    fullName = "Morten Meldal",
                    portion = "1/3",
                    motivation = "for the development of click chemistry and bioorthogonal chemistry",
                    birthCountry = "Denmark"
                ),
                Laureate(
                    id = 17,
                    fullName = "K. Barry Sharpless",
                    portion = "1/3",
                    motivation = "for the development of click chemistry and bioorthogonal chemistry",
                    birthCountry = "USA"
                )
            )
        )
    )
    
    override fun getAllPrizes(): List<NobelPrize> = prizes
    
    override fun getPrizeByYearAndCategory(year: Int, category: String): NobelPrize? {
        return prizes.find { it.awardYear == year && it.category.equals(category, ignoreCase = true) }
    }
    
    override fun getLaureatesByPrize(year: Int, category: String): List<Laureate> {
        return getPrizeByYearAndCategory(year, category)?.laureates ?: emptyList()
    }

    override fun getPrizeById(id: Int): NobelPrize? {
        return prizes.find { it.id == id }
    }
}
