package com.example.serverdb.data.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    
    fun init() {
        val config = HikariConfig().apply {
            // Replace with your Neon.tech connection string
            // Format: jdbc:postgresql://ep-xxx.region.aws.neon.tech/dbname?sslmode=require
            jdbcUrl = System.getenv("DATABASE_URL") 
                ?: "jdbc:postgresql://localhost:5432/nobelprize"
            driverClassName = "org.postgresql.Driver"
            username = System.getenv("DATABASE_USER") ?: "postgres"
            password = System.getenv("DATABASE_PASSWORD") ?: "postgres"
            maximumPoolSize = 10
            minimumIdle = 2
            idleTimeout = 300000
            maxLifetime = 1800000
            connectionTimeout = 30000
            
            // SSL for Neon.tech
            if (jdbcUrl.contains("neon.tech")) {
                addDataSourceProperty("ssl", "true")
                addDataSourceProperty("sslmode", "require")
            }
        }
        
        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)
        
        transaction {
            SchemaUtils.create(
                UsersTable,
                PrizesTable,
                LaureatesTable,
                UserPrizesTable
            )
            
            // Insert default admin user if not exists
            if (UsersTable.select(UsersTable.username).where { UsersTable.username eq "admin" }.count() == 0L) {
                UsersTable.insert {
                    it[username] = "admin"
                    it[passwordHash] = at.favre.lib.crypto.bcrypt.BCrypt.withDefaults()
                        .hashToString(12, "admin123".toCharArray())
                    it[role] = "admin"
                }
            }
            
            // Insert sample prizes if empty
            if (PrizesTable.selectAll().count() == 0L) {
                insertSampleData()
            }
        }
    }
    
    private fun insertSampleData() {
        // Insert sample Nobel Prizes
        val prizes = listOf(
            Triple(2023, "Physics", "Pierre Agostini, Ferenc Krausz, Anne L'Huillier"),
            Triple(2023, "Chemistry", "Moungi G. Bawendi, Louis E. Brus, Alexei I. Ekimov"),
            Triple(2023, "Medicine", "Katalin Karikó, Drew Weissman"),
            Triple(2023, "Literature", "Jon Fosse"),
            Triple(2023, "Peace", "Narges Mohammadi"),
            Triple(2023, "Economics", "Claudia Goldin"),
            Triple(2022, "Physics", "Alain Aspect, John F. Clauser, Anton Zeilinger"),
            Triple(2022, "Chemistry", "Carolyn R. Bertozzi, Morten Meldal, K. Barry Sharpless")
        )
        
        prizes.forEach { (year, category, fullName) ->
            PrizesTable.insert {
                it[awardYear] = year
                it[PrizesTable.category] = category
                it[PrizesTable.fullName] = fullName
                it[motivation] = "For outstanding contributions to $category"
                it[detailLink] = "https://www.nobelprize.org/prizes/$category/$year/"
            }
        }
    }
}
