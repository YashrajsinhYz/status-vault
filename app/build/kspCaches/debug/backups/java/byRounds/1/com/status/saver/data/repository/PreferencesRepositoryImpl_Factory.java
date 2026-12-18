package com.status.saver.data.repository;

import com.status.saver.core.datastore.PreferencesDataStore;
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
public final class PreferencesRepositoryImpl_Factory implements Factory<PreferencesRepositoryImpl> {
  private final Provider<PreferencesDataStore> dataStoreProvider;

  public PreferencesRepositoryImpl_Factory(Provider<PreferencesDataStore> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public PreferencesRepositoryImpl get() {
    return newInstance(dataStoreProvider.get());
  }

  public static PreferencesRepositoryImpl_Factory create(
      Provider<PreferencesDataStore> dataStoreProvider) {
    return new PreferencesRepositoryImpl_Factory(dataStoreProvider);
  }

  public static PreferencesRepositoryImpl newInstance(PreferencesDataStore dataStore) {
    return new PreferencesRepositoryImpl(dataStore);
  }
}
