package com.example.module6.auth.domain.usecase

import com.example.module6.auth.domain.model.AuthResult
import com.example.module6.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<AuthResult> {
        if (username.isBlank()) {
            return Result.failure(Exception("Username cannot be empty"))
        }
        if (password.isBlank()) {
            return Result.failure(Exception("Password cannot be empty"))
        }
        
        return repository.login(username, password).also { result ->
            result.onSuccess { authResult ->
                repository.saveToken(authResult.token)
            }
        }
    }
}
