package com.example.server.data.repository

import com.example.server.domain.model.UserData
import com.example.server.domain.repository.UserRepository

class InMemoryUserRepository : UserRepository {
    
    private val users = mutableListOf(
        UserData(
            id = 1,
            username = "admin",
            passwordHash = "admin123",
            role = "admin"
        ),
        UserData(
            id = 2,
            username = "user",
            passwordHash = "user123",
            role = "user"
        )
    )
    
    override fun findByUsername(username: String): UserData? {
        return users.find { it.username == username }
    }
    
    override fun validatePassword(user: UserData, password: String): Boolean {
        return user.passwordHash == password
    }
    
    override fun addFavoritePrize(username: String, prizeId: Int) {
        users.find { it.username == username }?.favoritePrizeIds?.add(prizeId)
    }
    
    override fun removeFavoritePrize(username: String, prizeId: Int) {
        users.find { it.username == username }?.favoritePrizeIds?.remove(prizeId)
    }
    
    override fun getFavoritePrizeIds(username: String): Set<Int> {
        return users.find { it.username == username }?.favoritePrizeIds?.toSet() ?: emptySet()
    }
}
