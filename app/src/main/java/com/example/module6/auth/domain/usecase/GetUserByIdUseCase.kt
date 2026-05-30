package com.example.module6.auth.domain.usecase

import com.example.module6.auth.domain.model.User
import com.example.module6.auth.domain.repository.AuthRepository
import javax.inject.Inject

class GetUserByIdUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(id: Int): Result<User> {
        return repository.getUserById(id)
    }
}
