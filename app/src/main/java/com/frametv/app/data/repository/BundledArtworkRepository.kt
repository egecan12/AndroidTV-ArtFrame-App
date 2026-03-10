package com.frametv.app.data.repository

import android.content.Context
import com.frametv.app.data.model.Artwork
import com.frametv.app.data.model.ArtworkSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BundledArtworkRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : ArtworkRepository {

    private val artworks: List<Artwork> by lazy {
        val imageExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
        val files = context.assets.list("artworks")
            ?.filter { name -> imageExtensions.any { name.lowercase().endsWith(it) } }
            ?.sorted()
            ?: emptyList()
        files.mapIndexed { index, filename ->
            val title = filename.substringBeforeLast(".")
                .replace("_", " ")
                .replace(Regex("\\s+-\\s+"), " — ")
            Artwork(
                id = (index + 1).toString(),
                title = title,
                artist = "",
                year = "",
                source = ArtworkSource.Asset("artworks/$filename"),
                aspectRatio = 1.5f
            )
        }
    }

    override fun getArtworks(): Flow<List<Artwork>> = flowOf(artworks)

    override suspend fun getArtworkById(id: String): Artwork? =
        artworks.find { it.id == id }

    override suspend fun getArtworkCount(): Int = artworks.size
}
