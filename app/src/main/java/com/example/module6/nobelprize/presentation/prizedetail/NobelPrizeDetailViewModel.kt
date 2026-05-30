package com.example.module6.nobelprize.presentation.prizedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.nobelprize.domain.usecase.GetNobelPrizeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NobelPrizeDetailViewModel @Inject constructor(
    private val getNobelPrizeDetailUseCase: GetNobelPrizeDetailUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val year: Int = savedStateHandle.get<Int>("year") ?: 0
    private val category: String = savedStateHandle.get<String>("category") ?: ""
    
    private val _state = MutableStateFlow(NobelPrizeDetailState())
    val state: StateFlow<NobelPrizeDetailState> = _state.asStateFlow()
    
    init {
        loadPrizeDetail()
    }
    
    private fun loadPrizeDetail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            getNobelPrizeDetailUseCase(year, category)
                .onSuccess { prize ->
                    _state.update { it.copy(prize = prize, isLoading = false) }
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
    
    fun retry() {
        loadPrizeDetail()
    }
}
