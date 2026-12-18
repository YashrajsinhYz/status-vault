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
public final class ScanStatuses_Factory implements Factory<ScanStatuses> {
  private final Provider<StatusRepository> statusRepositoryProvider;

  public ScanStatuses_Factory(Provider<StatusRepository> statusRepositoryProvider) {
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public ScanStatuses get() {
    return newInstance(statusRepositoryProvider.get());
  }

  public static ScanStatuses_Factory create(Provider<StatusRepository> statusRepositoryProvider) {
    return new ScanStatuses_Factory(statusRepositoryProvider);
  }

  public static ScanStatuses newInstance(StatusRepository statusRepository) {
    return new ScanStatuses(statusRepository);
  }
}
