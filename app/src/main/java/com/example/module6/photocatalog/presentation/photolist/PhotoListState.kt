package com.example.module6.photocatalog.presentation.photolist

import com.example.module6.photocatalog.domain.model.Photo

data class PhotoListState(
    val photos: List<Photo> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val canLoadMore: Boolean = true
)
