package com.frametv.app.data.repository

import com.frametv.app.R
import com.frametv.app.data.model.Artwork
import com.frametv.app.data.model.ArtworkSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BundledArtworkRepository @Inject constructor() : ArtworkRepository {

    private val artworks = listOf(
        Artwork(
            id = "1",
            title = "Starry Night",
            artist = "Vincent van Gogh",
            year = "1889",
            source = ArtworkSource.Bundled(R.drawable.artwork_starry_night),
            aspectRatio = 1.26f // landscape
        ),
        Artwork(
            id = "2",
            title = "Girl with a Pearl Earring",
            artist = "Johannes Vermeer",
            year = "1665",
            source = ArtworkSource.Bundled(R.drawable.artwork_pearl_earring),
            aspectRatio = 0.86f // portrait
        ),
        Artwork(
            id = "3",
            title = "The Great Wave off Kanagawa",
            artist = "Katsushika Hokusai",
            year = "1831",
            source = ArtworkSource.Bundled(R.drawable.artwork_great_wave),
            aspectRatio = 1.50f // landscape
        ),
        Artwork(
            id = "4",
            title = "Water Lilies",
            artist = "Claude Monet",
            year = "1906",
            source = ArtworkSource.Bundled(R.drawable.artwork_water_lilies),
            aspectRatio = 1.33f // landscape
        ),
        Artwork(
            id = "5",
            title = "The Birth of Venus",
            artist = "Sandro Botticelli",
            year = "1485",
            source = ArtworkSource.Bundled(R.drawable.artwork_birth_of_venus),
            aspectRatio = 1.62f // landscape
        ),
        Artwork(
            id = "6",
            title = "A Sunday on La Grande Jatte",
            artist = "Georges Seurat",
            year = "1886",
            source = ArtworkSource.Bundled(R.drawable.artwork_grande_jatte),
            aspectRatio = 1.50f // landscape
        )
    )

    override fun getArtworks(): Flow<List<Artwork>> = flowOf(artworks)

    override suspend fun getArtworkById(id: String): Artwork? =
        artworks.find { it.id == id }

    override suspend fun getArtworkCount(): Int = artworks.size
}
