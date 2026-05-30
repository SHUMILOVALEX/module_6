package com.example.module6.photocatalog.domain.usecase

import com.example.module6.photocatalog.domain.model.Photo
import com.example.module6.photocatalog.domain.repository.PhotoRepository
import javax.inject.Inject

class GetPhotosUseCase @Inject constructor(
    private val repository: PhotoRepository
) {
    suspend operator fun invoke(page: Int = 1, limit: Int = 30): Result<List<Photo>> {
        return repository.getPhotos(page, limit)
    }
}
