package com.example.serverdb.data.repository

import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.serverdb.data.database.UsersTable
import com.example.serverdb.domain.model.User
import com.example.serverdb.domain.repository.UserRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class UserRepositoryImpl : UserRepository {
    
    override suspend fun findByUsername(username: String): User? = newSuspendedTransaction {
        UsersTable.selectAll()
            .where { UsersTable.username eq username }
            .map { it.toUser() }
            .singleOrNull()
    }
    
    override suspend fun findById(id: Int): User? = newSuspendedTransaction {
        UsersTable.selectAll()
            .where { UsersTable.id eq id }
            .map { it.toUser() }
            .singleOrNull()
    }
    
    override suspend fun validatePassword(username: String, password: String): Boolean = newSuspendedTransaction {
        val user = UsersTable.selectAll()
            .where { UsersTable.username eq username }
            .singleOrNull() ?: return@newSuspendedTransaction false
        
        val storedHash = user[UsersTable.passwordHash]
        BCrypt.verifyer().verify(password.toCharArray(), storedHash).verified
    }
    
    override suspend fun createUser(username: String, password: String, role: String): User = newSuspendedTransaction {
        val hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        
        val id = UsersTable.insert {
            it[UsersTable.username] = username
            it[passwordHash] = hashedPassword
            it[UsersTable.role] = role
        } get UsersTable.id
        
        User(id, username, role)
    }
    
    private fun ResultRow.toUser(): User {
        return User(
            id = this[UsersTable.id],
            username = this[UsersTable.username],
            role = this[UsersTable.role]
        )
    }
}
