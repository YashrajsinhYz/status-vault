package com.status.saver.data.repository;

import com.status.saver.data.datasource.MediaStoreDataSource;
import com.status.saver.data.local.dao.CollectionDao;
import com.status.saver.data.local.dao.SavedMediaDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class SavedMediaRepositoryImpl_Factory implements Factory<SavedMediaRepositoryImpl> {
  private final Provider<SavedMediaDao> savedMediaDaoProvider;

  private final Provider<CollectionDao> collectionDaoProvider;

  private final Provider<MediaStoreDataSource> mediaStoreDataSourceProvider;

  public SavedMediaRepositoryImpl_Factory(Provider<SavedMediaDao> savedMediaDaoProvider,
      Provider<CollectionDao> collectionDaoProvider,
      Provider<MediaStoreDataSource> mediaStoreDataSourceProvider) {
    this.savedMediaDaoProvider = savedMediaDaoProvider;
    this.collectionDaoProvider = collectionDaoProvider;
    this.mediaStoreDataSourceProvider = mediaStoreDataSourceProvider;
  }

  @Override
  public SavedMediaRepositoryImpl get() {
    return newInstance(savedMediaDaoProvider.get(), collectionDaoProvider.get(), mediaStoreDataSourceProvider.get());
  }

  public static SavedMediaRepositoryImpl_Factory create(
      Provider<SavedMediaDao> savedMediaDaoProvider, Provider<CollectionDao> collectionDaoProvider,
      Provider<MediaStoreDataSource> mediaStoreDataSourceProvider) {
    return new SavedMediaRepositoryImpl_Factory(savedMediaDaoProvider, collectionDaoProvider, mediaStoreDataSourceProvider);
  }

  public static SavedMediaRepositoryImpl newInstance(SavedMediaDao savedMediaDao,
      CollectionDao collectionDao, MediaStoreDataSource mediaStoreDataSource) {
    return new SavedMediaRepositoryImpl(savedMediaDao, collectionDao, mediaStoreDataSource);
  }
}
