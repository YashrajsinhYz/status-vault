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
public final class BulkSaveStatuses_Factory implements Factory<BulkSaveStatuses> {
  private final Provider<StatusRepository> statusRepositoryProvider;

  public BulkSaveStatuses_Factory(Provider<StatusRepository> statusRepositoryProvider) {
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public BulkSaveStatuses get() {
    return newInstance(statusRepositoryProvider.get());
  }

  public static BulkSaveStatuses_Factory create(
      Provider<StatusRepository> statusRepositoryProvider) {
    return new BulkSaveStatuses_Factory(statusRepositoryProvider);
  }

  public static BulkSaveStatuses newInstance(StatusRepository statusRepository) {
    return new BulkSaveStatuses(statusRepository);
  }
}
