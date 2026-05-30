package com.example.module6.auth.presentation.userdetail

import com.example.module6.auth.domain.model.User

data class UserDetailState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
