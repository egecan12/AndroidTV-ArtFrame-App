package com.frametv.app.data.repository

import com.frametv.app.data.model.Artwork
import kotlinx.coroutines.flow.Flow

interface ArtworkRepository {
    fun getArtworks(): Flow<List<Artwork>>
    suspend fun getArtworkById(id: String): Artwork?
    suspend fun getArtworkCount(): Int
}
