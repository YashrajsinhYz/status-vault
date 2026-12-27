package com.status.saver.app.di

import android.content.Context
import androidx.room.Room
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.Dispatchers
import com.status.saver.data.local.dao.CollectionDao
import com.status.saver.data.local.dao.SavedMediaDao
import com.status.saver.data.local.database.StatusVaultDatabase
import com.status.saver.data.repository.CollectionRepositoryImpl
import com.status.saver.data.repository.PreferencesRepositoryImpl
import com.status.saver.data.repository.SavedMediaRepositoryImpl
import com.status.saver.data.repository.StatusRepositoryImpl
import com.status.saver.domain.repository.CollectionRepository
import com.status.saver.domain.repository.PreferencesRepository
import com.status.saver.domain.repository.SavedMediaRepository
import com.status.saver.domain.repository.StatusRepository
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): StatusVaultDatabase {
        return Room.databaseBuilder(
            context,
            StatusVaultDatabase::class.java,
            StatusVaultDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideSavedMediaDao(database: StatusVaultDatabase): SavedMediaDao =
        database.savedMediaDao()

    @Provides
    fun provideCollectionDao(database: StatusVaultDatabase): CollectionDao =
        database.collectionDao()

    @Provides
    @Singleton
    fun provideImageLoader(@ApplicationContext context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .fetcherDispatcher(Dispatchers.IO.limitedParallelism(4))
            .decoderDispatcher(Dispatchers.IO.limitedParallelism(2))
            .allowRgb565(true)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("media_thumbnails"))
                    .maxSizePercent(0.05)
                    .build()
            }
            .crossfade(false)
            .build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStatusRepository(impl: StatusRepositoryImpl): StatusRepository

    @Binds
    @Singleton
    abstract fun bindSavedMediaRepository(impl: SavedMediaRepositoryImpl): SavedMediaRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(impl: CollectionRepositoryImpl): CollectionRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
