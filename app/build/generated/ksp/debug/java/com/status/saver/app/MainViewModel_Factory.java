package com.status.saver.app;

import com.status.saver.domain.repository.PreferencesRepository;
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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<PreferencesRepository> preferencesRepositoryProvider;

  private final Provider<StatusRepository> statusRepositoryProvider;

  public MainViewModel_Factory(Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<StatusRepository> statusRepositoryProvider) {
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(preferencesRepositoryProvider.get(), statusRepositoryProvider.get());
  }

  public static MainViewModel_Factory create(
      Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<StatusRepository> statusRepositoryProvider) {
    return new MainViewModel_Factory(preferencesRepositoryProvider, statusRepositoryProvider);
  }

  public static MainViewModel newInstance(PreferencesRepository preferencesRepository,
      StatusRepository statusRepository) {
    return new MainViewModel(preferencesRepository, statusRepository);
  }
}
