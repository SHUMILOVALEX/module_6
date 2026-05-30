package com.example.module6.photocatalog.data.remote.dto

import com.example.module6.photocatalog.domain.model.Photo
import com.google.gson.annotations.SerializedName

// JSONPlaceholder photo response:
// {"albumId":1,"id":1,"title":"...","url":"https://via.placeholder.com/600/92c952","thumbnailUrl":"..."}
// via.placeholder.com is dead, so we generate working loremflickr.com URLs
data class PhotoDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("albumId")
    val albumId: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("url")
    val url: String,
    @SerializedName("thumbnailUrl")
    val thumbnailUrl: String
)

fun PhotoDto.toDomain(): Photo {
    // loremflickr.com serves real photos, ?lock=N gives consistent image per ID
    return Photo(
        id = id.toString(),
        author = title.take(30),
        width = 600,
        height = 400,
        url = "https://loremflickr.com/600/400?lock=$id",
        downloadUrl = "https://loremflickr.com/600/400?lock=$id",
        thumbnailUrl = "https://loremflickr.com/300/300?lock=$id"
    )
}
