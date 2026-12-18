package com.status.saver.domain.usecase;

import com.status.saver.domain.repository.StatusRepository;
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
public final class DetectDuplicates_Factory implements Factory<DetectDuplicates> {
  private final Provider<StatusRepository> statusRepositoryProvider;

  public DetectDuplicates_Factory(Provider<StatusRepository> statusRepositoryProvider) {
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public DetectDuplicates get() {
    return newInstance(statusRepositoryProvider.get());
  }

  public static DetectDuplicates_Factory create(
      Provider<StatusRepository> statusRepositoryProvider) {
    return new DetectDuplicates_Factory(statusRepositoryProvider);
  }

  public static DetectDuplicates newInstance(StatusRepository statusRepository) {
    return new DetectDuplicates(statusRepository);
  }
}
