package com.example.module6.photocatalog.presentation.photolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.photocatalog.domain.usecase.GetPhotosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    private val getPhotosUseCase: GetPhotosUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PhotoListState())
    val state: StateFlow<PhotoListState> = _state.asStateFlow()

    private val pageSize = 30

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, page = 1) }

            getPhotosUseCase(page = 1, limit = pageSize)
                .onSuccess { photos ->
                    _state.update {
                        it.copy(
                            photos = photos,
                            isLoading = false,
                            page = 2,
                            canLoadMore = photos.size >= pageSize
                        )
                    }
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

    fun loadMore() {
        val current = _state.value
        if (current.isLoadingMore || !current.canLoadMore) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            getPhotosUseCase(page = current.page, limit = pageSize)
                .onSuccess { photos ->
                    _state.update {
                        it.copy(
                            photos = it.photos + photos,
                            isLoadingMore = false,
                            page = it.page + 1,
                            canLoadMore = photos.size >= pageSize
                        )
                    }
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            error = exception.message ?: "Failed to load more"
                        )
                    }
                }
        }
    }

    fun retry() {
        loadPhotos()
    }
}
