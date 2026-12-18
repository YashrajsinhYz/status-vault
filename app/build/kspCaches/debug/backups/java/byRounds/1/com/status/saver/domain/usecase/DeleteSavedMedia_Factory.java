package com.status.saver.domain.usecase;

import com.status.saver.domain.repository.SavedMediaRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DeleteSavedMedia_Factory implements Factory<DeleteSavedMedia> {
  private final Provider<SavedMediaRepository> savedMediaRepositoryProvider;

  public DeleteSavedMedia_Factory(Provider<SavedMediaRepository> savedMediaRepositoryProvider) {
    this.savedMediaRepositoryProvider = savedMediaRepositoryProvider;
  }

  @Override
  public DeleteSavedMedia get() {
    return newInstance(savedMediaRepositoryProvider.get());
  }

  public static DeleteSavedMedia_Factory create(
      Provider<SavedMediaRepository> savedMediaRepositoryProvider) {
    return new DeleteSavedMedia_Factory(savedMediaRepositoryProvider);
  }

  public static DeleteSavedMedia newInstance(SavedMediaRepository savedMediaRepository) {
    return new DeleteSavedMedia(savedMediaRepository);
  }
}
