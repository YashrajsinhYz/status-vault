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
public final class GetSavedMedia_Factory implements Factory<GetSavedMedia> {
  private final Provider<SavedMediaRepository> savedMediaRepositoryProvider;

  public GetSavedMedia_Factory(Provider<SavedMediaRepository> savedMediaRepositoryProvider) {
    this.savedMediaRepositoryProvider = savedMediaRepositoryProvider;
  }

  @Override
  public GetSavedMedia get() {
    return newInstance(savedMediaRepositoryProvider.get());
  }

  public static GetSavedMedia_Factory create(
      Provider<SavedMediaRepository> savedMediaRepositoryProvider) {
    return new GetSavedMedia_Factory(savedMediaRepositoryProvider);
  }

  public static GetSavedMedia newInstance(SavedMediaRepository savedMediaRepository) {
    return new GetSavedMedia(savedMediaRepository);
  }
}
