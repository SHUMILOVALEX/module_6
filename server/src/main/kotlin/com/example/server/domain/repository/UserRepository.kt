package com.example.server.domain.repository

import com.example.server.domain.model.UserData

interface UserRepository {
    fun findByUsername(username: String): UserData?
    fun validatePassword(user: UserData, password: String): Boolean
    fun addFavoritePrize(username: String, prizeId: Int)
    fun removeFavoritePrize(username: String, prizeId: Int)
    fun getFavoritePrizeIds(username: String): Set<Int>
}
