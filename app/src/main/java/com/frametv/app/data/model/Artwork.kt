package com.frametv.app.data.model

import androidx.annotation.DrawableRes

data class Artwork(
    val id: String,
    val title: String,
    val artist: String,
    val year: String = "",
    val source: ArtworkSource,
    val aspectRatio: Float = 0f
)

sealed class ArtworkSource {
    data class Bundled(@DrawableRes val resId: Int) : ArtworkSource()
    data class LocalFile(val path: String) : ArtworkSource()
    data class RemoteUrl(val url: String) : ArtworkSource()
}
