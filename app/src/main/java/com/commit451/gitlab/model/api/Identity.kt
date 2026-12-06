package com.commit451.gitlab.model.api

import android.os.Parcelable
import com.squareup.moshi.Json
import kotlinx.parcelize.Parcelize

@Parcelize
data class Identity(
    @Json(name = "provider")
    var provider: String? = null,
    @Json(name = "extern_uid")
    var externUid: String? = null
) : Parcelable
