package com.example.module6.photocatalog.domain.repository

import com.example.module6.photocatalog.domain.model.Photo

interface PhotoRepository {
    suspend fun getPhotos(page: Int, limit: Int): Result<List<Photo>>
    suspend fun getPhotoById(id: String): Result<Photo>
}
