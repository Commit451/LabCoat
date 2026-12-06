package com.commit451.gitlab.api.response

import android.os.Parcelable
import com.squareup.moshi.Json
import kotlinx.parcelize.Parcelize

/**
 * Response when a file is uploaded
 */
@Parcelize
data class FileUploadResponse(
    @Json(name = "alt")
    var alt: String? = null,
    @Json(name = "url")
    var url: String? = null,
    @Json(name = "is_image")
    var isImage: Boolean = false,
    @Json(name = "markdown")
    var markdown: String
): Parcelable
