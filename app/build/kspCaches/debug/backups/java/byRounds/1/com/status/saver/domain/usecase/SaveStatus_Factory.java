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
public final class SaveStatus_Factory implements Factory<SaveStatus> {
  private final Provider<StatusRepository> statusRepositoryProvider;

  public SaveStatus_Factory(Provider<StatusRepository> statusRepositoryProvider) {
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public SaveStatus get() {
    return newInstance(statusRepositoryProvider.get());
  }

  public static SaveStatus_Factory create(Provider<StatusRepository> statusRepositoryProvider) {
    return new SaveStatus_Factory(statusRepositoryProvider);
  }

  public static SaveStatus newInstance(StatusRepository statusRepository) {
    return new SaveStatus(statusRepository);
  }
}
