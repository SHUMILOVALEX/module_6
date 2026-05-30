package com.example.module6.photocatalog.di

import com.example.module6.photocatalog.data.remote.api.PicsumApi
import com.example.module6.photocatalog.data.repository.PhotoRepositoryImpl
import com.example.module6.photocatalog.domain.repository.PhotoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PhotoCatalogModule {

    @Provides
    @Singleton
    @Named("PhotoCatalog")
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun providePicsumApi(@Named("PhotoCatalog") okHttpClient: OkHttpClient): PicsumApi {
        return Retrofit.Builder()
            .baseUrl(PicsumApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PicsumApi::class.java)
    }

    @Provides
    @Singleton
    fun providePhotoRepository(api: PicsumApi): PhotoRepository {
        return PhotoRepositoryImpl(api)
    }
}
