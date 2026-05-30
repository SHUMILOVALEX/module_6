package com.example.serverdb.data.repository

import com.example.serverdb.data.database.PrizesTable
import com.example.serverdb.data.database.UserPrizesTable
import com.example.serverdb.domain.model.NobelPrize
import com.example.serverdb.domain.model.UserPrize
import com.example.serverdb.domain.repository.PrizeRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime

class PrizeRepositoryImpl : PrizeRepository {
    
    override suspend fun getAllPrizes(): List<NobelPrize> = newSuspendedTransaction {
        PrizesTable.selectAll()
            .orderBy(PrizesTable.awardYear to SortOrder.DESC)
            .map { it.toPrize() }
    }
    
    override suspend fun getPrizeById(id: Int): NobelPrize? = newSuspendedTransaction {
        PrizesTable.selectAll()
            .where { PrizesTable.id eq id }
            .map { it.toPrize() }
            .singleOrNull()
    }
    
    override suspend fun getPrizesByYear(year: Int): List<NobelPrize> = newSuspendedTransaction {
        PrizesTable.selectAll()
            .where { PrizesTable.awardYear eq year }
            .map { it.toPrize() }
    }
    
    override suspend fun getPrizesByCategory(category: String): List<NobelPrize> = newSuspendedTransaction {
        PrizesTable.selectAll()
            .where { PrizesTable.category eq category }
            .orderBy(PrizesTable.awardYear to SortOrder.DESC)
            .map { it.toPrize() }
    }
    
    override suspend fun getUserFavoritePrizes(userId: Int): List<NobelPrize> = newSuspendedTransaction {
        (PrizesTable innerJoin UserPrizesTable)
            .selectAll()
            .where { UserPrizesTable.userId eq userId }
            .map { it.toPrize() }
    }
    
    override suspend fun addUserFavoritePrize(userId: Int, prizeId: Int): Boolean = newSuspendedTransaction {
        val exists = UserPrizesTable.selectAll()
            .where { (UserPrizesTable.userId eq userId) and (UserPrizesTable.prizeId eq prizeId) }
            .count() > 0
        
        if (exists) return@newSuspendedTransaction false
        
        UserPrizesTable.insert {
            it[UserPrizesTable.userId] = userId
            it[UserPrizesTable.prizeId] = prizeId
            it[addedAt] = LocalDateTime.now()
        }
        true
    }
    
    override suspend fun removeUserFavoritePrize(userId: Int, prizeId: Int): Boolean = newSuspendedTransaction {
        val deleted = UserPrizesTable.deleteWhere {
            (UserPrizesTable.userId eq userId) and (UserPrizesTable.prizeId eq prizeId)
        }
        deleted > 0
    }
    
    private fun ResultRow.toPrize(): NobelPrize {
        return NobelPrize(
            id = this[PrizesTable.id],
            awardYear = this[PrizesTable.awardYear],
            category = this[PrizesTable.category],
            fullName = this[PrizesTable.fullName],
            motivation = this[PrizesTable.motivation],
            detailLink = this[PrizesTable.detailLink]
        )
    }
}
