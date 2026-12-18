package com.status.saver.feature.onboarding;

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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<StatusRepository> statusRepositoryProvider;

  public OnboardingViewModel_Factory(Provider<StatusRepository> statusRepositoryProvider) {
    this.statusRepositoryProvider = statusRepositoryProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(statusRepositoryProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<StatusRepository> statusRepositoryProvider) {
    return new OnboardingViewModel_Factory(statusRepositoryProvider);
  }

  public static OnboardingViewModel newInstance(StatusRepository statusRepository) {
    return new OnboardingViewModel(statusRepository);
  }
}
