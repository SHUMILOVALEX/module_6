package com.example.module6.photocatalog.data.remote.api

import com.example.module6.photocatalog.data.remote.dto.PhotoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PicsumApi {

    @GET("photos")
    suspend fun getPhotos(
        @Query("_page") page: Int = 1,
        @Query("_limit") limit: Int = 30
    ): List<PhotoDto>

    @GET("photos/{id}")
    suspend fun getPhotoById(
        @Path("id") id: Int
    ): PhotoDto

    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}
