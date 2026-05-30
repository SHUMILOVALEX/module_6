package com.example.module6.nobelprize.presentation.prizelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.nobelprize.domain.usecase.GetNobelPrizesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NobelPrizeListViewModel @Inject constructor(
    private val getNobelPrizesUseCase: GetNobelPrizesUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(NobelPrizeListState())
    val state: StateFlow<NobelPrizeListState> = _state.asStateFlow()
    
    init {
        loadPrizes()
    }
    
    fun loadPrizes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            getNobelPrizesUseCase(
                year = _state.value.selectedYear,
                category = _state.value.selectedCategory
            )
                .onSuccess { prizes ->
                    _state.update { it.copy(prizes = prizes, isLoading = false) }
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            isLoading = false, 
                            error = exception.message ?: "Unknown error"
                        ) 
                    }
                }
        }
    }
    
    fun setYear(year: Int?) {
        _state.update { it.copy(selectedYear = year) }
        loadPrizes()
    }
    
    fun setCategory(category: String?) {
        _state.update { it.copy(selectedCategory = category) }
        loadPrizes()
    }
    
    fun retry() {
        loadPrizes()
    }
}
