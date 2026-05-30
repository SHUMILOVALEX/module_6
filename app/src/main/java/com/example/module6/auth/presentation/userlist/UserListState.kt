package com.example.module6.auth.presentation.userlist

import com.example.module6.auth.domain.model.User

data class UserListState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
