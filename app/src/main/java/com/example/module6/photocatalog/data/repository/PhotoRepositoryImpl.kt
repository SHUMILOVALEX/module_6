package com.example.module6.photocatalog.data.repository

import com.example.module6.photocatalog.data.remote.api.PicsumApi
import com.example.module6.photocatalog.data.remote.dto.toDomain
import com.example.module6.photocatalog.domain.model.Photo
import com.example.module6.photocatalog.domain.repository.PhotoRepository
import javax.inject.Inject

class PhotoRepositoryImpl @Inject constructor(
    private val api: PicsumApi
) : PhotoRepository {

    @Volatile
    private var cachedPhotos: List<Photo> = emptyList()

    @Volatile
    private var cachedPhotoMap: Map<String, Photo> = emptyMap()

    private suspend fun <T> retryApiCall(
        times: Int = 3,
        block: suspend () -> T
    ): T {
        var lastException: Exception? = null
        repeat(times) {
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
            }
        }
        throw lastException!!
    }

    override suspend fun getPhotos(page: Int, limit: Int): Result<List<Photo>> {
        // Return cache for page 1 if available
        if (page == 1 && cachedPhotos.isNotEmpty()) {
            return Result.success(cachedPhotos)
        }

        return try {
            val photos = retryApiCall { api.getPhotos(page, limit).map { it.toDomain() } }
            if (page == 1) {
                cachedPhotos = photos
            } else {
                cachedPhotos = cachedPhotos + photos
            }
            cachedPhotoMap = cachedPhotos.associateBy { it.id }
            Result.success(photos)
        } catch (e: Exception) {
            // Fallback to cache
            if (cachedPhotos.isNotEmpty()) {
                Result.success(cachedPhotos)
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getPhotoById(id: String): Result<Photo> {
        cachedPhotoMap[id]?.let { return Result.success(it) }

        return try {
            val photo = retryApiCall { api.getPhotoById(id.toInt()).toDomain() }
            cachedPhotoMap = cachedPhotoMap + (id to photo)
            Result.success(photo)
        } catch (e: Exception) {
            cachedPhotoMap[id]?.let { return Result.success(it) }
            Result.failure(e)
        }
    }
}
