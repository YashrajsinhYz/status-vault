package com.status.saver.app.di;

import com.status.saver.data.local.dao.CollectionDao;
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
public final class DatabaseModule_ProvideCollectionDaoFactory implements Factory<CollectionDao> {
  private final Provider<StatusVaultDatabase> databaseProvider;

  public DatabaseModule_ProvideCollectionDaoFactory(
      Provider<StatusVaultDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public CollectionDao get() {
    return provideCollectionDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideCollectionDaoFactory create(
      Provider<StatusVaultDatabase> databaseProvider) {
    return new DatabaseModule_ProvideCollectionDaoFactory(databaseProvider);
  }

  public static CollectionDao provideCollectionDao(StatusVaultDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCollectionDao(database));
  }
}
