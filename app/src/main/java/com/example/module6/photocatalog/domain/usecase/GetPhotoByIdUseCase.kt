package com.example.module6.photocatalog.domain.usecase

import com.example.module6.photocatalog.domain.model.Photo
import com.example.module6.photocatalog.domain.repository.PhotoRepository
import javax.inject.Inject

class GetPhotoByIdUseCase @Inject constructor(
    private val repository: PhotoRepository
) {
    suspend operator fun invoke(id: String): Result<Photo> {
        return repository.getPhotoById(id)
    }
}
