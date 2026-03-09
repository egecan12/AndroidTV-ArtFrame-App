package com.frametv.app.di

import com.frametv.app.data.repository.ArtworkRepository
import com.frametv.app.data.repository.BundledArtworkRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindArtworkRepository(
        impl: BundledArtworkRepository
    ): ArtworkRepository
}
