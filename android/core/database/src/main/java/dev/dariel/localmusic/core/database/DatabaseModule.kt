package dev.dariel.localmusic.core.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LocalMusicDatabase =
        Room.databaseBuilder(context, LocalMusicDatabase::class.java, "local-music.db").build()

    @Provides fun providePlaylistDao(database: LocalMusicDatabase): PlaylistDao = database.playlistDao()
    @Provides fun provideFavoriteDao(database: LocalMusicDatabase): FavoriteDao = database.favoriteDao()
}

