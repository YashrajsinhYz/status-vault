package com.status.saver.app.di;

import com.status.saver.data.local.dao.SavedMediaDao;
import com.status.saver.data.local.database.StatusVaultDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class DatabaseModule_ProvideSavedMediaDaoFactory implements Factory<SavedMediaDao> {
  private final Provider<StatusVaultDatabase> databaseProvider;

  public DatabaseModule_ProvideSavedMediaDaoFactory(
      Provider<StatusVaultDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public SavedMediaDao get() {
    return provideSavedMediaDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideSavedMediaDaoFactory create(
      Provider<StatusVaultDatabase> databaseProvider) {
    return new DatabaseModule_ProvideSavedMediaDaoFactory(databaseProvider);
  }

  public static SavedMediaDao provideSavedMediaDao(StatusVaultDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideSavedMediaDao(database));
  }
}
