package com.example.module6.nobelclient.presentation

import com.example.module6.nobelclient.domain.model.NobelPrizeItem
import com.example.module6.nobelclient.domain.model.NobelUser

data class NobelClientState(
    val isLoggedIn: Boolean = false,
    val user: NobelUser? = null,
    val prizes: List<NobelPrizeItem> = emptyList(),
    val favorites: List<NobelPrizeItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginUsername: String = "",
    val loginPassword: String = "",
    val selectedTab: Int = 0 // 0 = All Prizes, 1 = Favorites
)
