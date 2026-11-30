package dev.dariel.localmusic.core.media

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MediaModule {
    @Binds @Singleton abstract fun bindPermissionManager(value: AndroidAudioPermissionManager): AudioPermissionManager
    @Binds @Singleton abstract fun bindMediaStoreGateway(value: AndroidMediaStoreGateway): MediaStoreGateway
    @Binds @Singleton abstract fun bindLibraryRepository(value: OfflineLibraryRepository): LibraryRepository
    @Binds @Singleton abstract fun bindPlaylistRepository(value: RoomPlaylistRepository): PlaylistRepository
}

