package com.example.module6.photocatalog.presentation.photodetail

import android.app.Application
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.photocatalog.domain.usecase.GetPhotoByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val getPhotoByIdUseCase: GetPhotoByIdUseCase,
    private val application: Application,
    @Named("PhotoCatalog") private val okHttpClient: OkHttpClient,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val photoId: String = savedStateHandle.get<String>("photoId") ?: ""

    private val _state = MutableStateFlow(PhotoDetailState())
    val state: StateFlow<PhotoDetailState> = _state.asStateFlow()

    init {
        loadPhoto()
    }

    private fun loadPhoto() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getPhotoByIdUseCase(photoId)
                .onSuccess { photo ->
                    _state.update { it.copy(photo = photo, isLoading = false) }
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

    fun downloadPhoto() {
        val photo = _state.value.photo ?: return

        viewModelScope.launch {
            _state.update { it.copy(isDownloading = true, downloadSuccess = false) }

            try {
                withContext(Dispatchers.IO) {
                    val request = Request.Builder().url(photo.downloadUrl).build()
                    val response = okHttpClient.newCall(request).execute()
                    val inputStream: InputStream = response.body?.byteStream()
                        ?: throw IllegalStateException("Empty response body")

                    val contentResolver = application.contentResolver
                    val contentValues = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, "photo_${photo.id}.jpg")
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            put(MediaStore.Images.Media.IS_PENDING, 1)
                        }
                    }

                    val uri = contentResolver.insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )

                    uri?.let { imageUri ->
                        contentResolver.openOutputStream(imageUri)?.use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            contentValues.clear()
                            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                            contentResolver.update(imageUri, contentValues, null, null)
                        }
                    }

                    inputStream.close()
                    response.close()
                }

                _state.update { it.copy(isDownloading = false, downloadSuccess = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isDownloading = false,
                        error = "Download failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun retry() {
        loadPhoto()
    }

    fun clearDownloadSuccess() {
        _state.update { it.copy(downloadSuccess = false) }
    }
}
