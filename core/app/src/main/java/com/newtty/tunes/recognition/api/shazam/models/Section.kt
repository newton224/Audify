// Adapted from Audire (https://github.com/alexmercerind/audire), GPL-3.0-only.
// Original work: Audire contributors; see THIRD_PARTY_NOTICES.md.
package com.newtty.tunes.recognition.api.shazam.models


import com.google.gson.annotations.SerializedName

data class Section(
    @SerializedName("metadata")
    val metadata: List<Metadata>?,
    @SerializedName("text")
    val text: List<String>?,
    @SerializedName("type")
    val type: String?,
)
