package com.example.module6.nobelclient.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.nobelclient.domain.repository.NobelClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NobelClientViewModel @Inject constructor(
    private val repository: NobelClientRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NobelClientState())
    val state: StateFlow<NobelClientState> = _state.asStateFlow()

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            val isLoggedIn = repository.isLoggedIn()
            _state.update { it.copy(isLoggedIn = isLoggedIn) }

            if (isLoggedIn) {
                loadUserAndPrizes()
            }
        }
    }

    fun onUsernameChange(username: String) {
        _state.update { it.copy(loginUsername = username, error = null) }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(loginPassword = password, error = null) }
    }

    fun login() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            repository.login(_state.value.loginUsername, _state.value.loginPassword)
                .onSuccess { authResult ->
                    repository.saveToken(authResult.token)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            user = authResult.user,
                            loginUsername = "",
                            loginPassword = ""
                        )
                    }
                    loadPrizes()
                    loadFavorites()
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Login failed"
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.clearToken()
            _state.update {
                NobelClientState(isLoggedIn = false)
            }
        }
    }

    private fun loadUserAndPrizes() {
        viewModelScope.launch {
            repository.getCurrentUser()
                .onSuccess { user -> _state.update { it.copy(user = user) } }
            // prizes и favorites загружаются в своих собственных coroutine (параллельно)
            loadPrizes()
            loadFavorites()
        }
    }

    fun loadPrizes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            repository.getPrizes()
                .onSuccess { prizes ->
                    // getPrizes() уже загружает favorites параллельно и помечает isFavorite
                    val favoritePrizes = prizes.filter { it.isFavorite }
                    _state.update { it.copy(prizes = prizes, favorites = favoritePrizes, isLoading = false) }
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load prizes"
                        ) 
                    }
                }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavoritePrizes()
                .onSuccess { favorites ->
                    _state.update { it.copy(favorites = favorites) }
                }
        }
    }

    fun toggleFavorite(prizeId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(prizeId)
                    .onSuccess {
                        _state.update { state ->
                            state.copy(
                                prizes = state.prizes.map {
                                    if (it.id == prizeId) it.copy(isFavorite = false) else it
                                },
                                favorites = state.favorites.filter { it.id != prizeId }
                            )
                        }
                    }
            } else {
                repository.addFavorite(prizeId)
                    .onSuccess {
                        _state.update { state ->
                            val updatedPrize = state.prizes.find { it.id == prizeId }?.copy(isFavorite = true)
                            state.copy(
                                prizes = state.prizes.map {
                                    if (it.id == prizeId) it.copy(isFavorite = true) else it
                                },
                                favorites = if (updatedPrize != null) state.favorites + updatedPrize else state.favorites
                            )
                        }
                    }
            }
        }
    }

    fun selectTab(tab: Int) {
        _state.update { it.copy(selectedTab = tab) }
    }

    fun retry() {
        loadPrizes()
        loadFavorites()
    }
}
