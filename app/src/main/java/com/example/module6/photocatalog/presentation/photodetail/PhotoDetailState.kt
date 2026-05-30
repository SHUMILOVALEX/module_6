package com.example.module6.photocatalog.presentation.photodetail

import com.example.module6.photocatalog.domain.model.Photo

data class PhotoDetailState(
    val photo: Photo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isDownloading: Boolean = false,
    val downloadSuccess: Boolean = false
)
