package com.status.saver.data.repository;

import com.status.saver.core.datastore.PreferencesDataStore;
import com.status.saver.data.datasource.MediaStoreDataSource;
import com.status.saver.data.datasource.WhatsAppStatusDataSource;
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
public final class StatusRepositoryImpl_Factory implements Factory<StatusRepositoryImpl> {
  private final Provider<WhatsAppStatusDataSource> whatsAppStatusDataSourceProvider;

  private final Provider<MediaStoreDataSource> mediaStoreDataSourceProvider;

  private final Provider<SavedMediaDao> savedMediaDaoProvider;

  private final Provider<PreferencesDataStore> preferencesDataStoreProvider;

  public StatusRepositoryImpl_Factory(
      Provider<WhatsAppStatusDataSource> whatsAppStatusDataSourceProvider,
      Provider<MediaStoreDataSource> mediaStoreDataSourceProvider,
      Provider<SavedMediaDao> savedMediaDaoProvider,
      Provider<PreferencesDataStore> preferencesDataStoreProvider) {
    this.whatsAppStatusDataSourceProvider = whatsAppStatusDataSourceProvider;
    this.mediaStoreDataSourceProvider = mediaStoreDataSourceProvider;
    this.savedMediaDaoProvider = savedMediaDaoProvider;
    this.preferencesDataStoreProvider = preferencesDataStoreProvider;
  }

  @Override
  public StatusRepositoryImpl get() {
    return newInstance(whatsAppStatusDataSourceProvider.get(), mediaStoreDataSourceProvider.get(), savedMediaDaoProvider.get(), preferencesDataStoreProvider.get());
  }

  public static StatusRepositoryImpl_Factory create(
      Provider<WhatsAppStatusDataSource> whatsAppStatusDataSourceProvider,
      Provider<MediaStoreDataSource> mediaStoreDataSourceProvider,
      Provider<SavedMediaDao> savedMediaDaoProvider,
      Provider<PreferencesDataStore> preferencesDataStoreProvider) {
    return new StatusRepositoryImpl_Factory(whatsAppStatusDataSourceProvider, mediaStoreDataSourceProvider, savedMediaDaoProvider, preferencesDataStoreProvider);
  }

  public static StatusRepositoryImpl newInstance(WhatsAppStatusDataSource whatsAppStatusDataSource,
      MediaStoreDataSource mediaStoreDataSource, SavedMediaDao savedMediaDao,
      PreferencesDataStore preferencesDataStore) {
    return new StatusRepositoryImpl(whatsAppStatusDataSource, mediaStoreDataSource, savedMediaDao, preferencesDataStore);
  }
}
