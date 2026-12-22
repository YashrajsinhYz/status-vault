package com.status.saver.feature.settings;

import android.content.Context;
import coil.ImageLoader;
import com.status.saver.domain.repository.PreferencesRepository;
import com.status.saver.domain.repository.SavedMediaRepository;
import com.status.saver.domain.repository.StatusRepository;
import com.status.saver.platform.sharing.ShareManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<PreferencesRepository> preferencesRepositoryProvider;

  private final Provider<StatusRepository> statusRepositoryProvider;

  private final Provider<SavedMediaRepository> savedMediaRepositoryProvider;

  private final Provider<ImageLoader> imageLoaderProvider;

  private final Provider<ShareManager> shareManagerProvider;

  public SettingsViewModel_Factory(Provider<Context> contextProvider,
      Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<StatusRepository> statusRepositoryProvider,
      Provider<SavedMediaRepository> savedMediaRepositoryProvider,
      Provider<ImageLoader> imageLoaderProvider, Provider<ShareManager> shareManagerProvider) {
    this.contextProvider = contextProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.statusRepositoryProvider = statusRepositoryProvider;
    this.savedMediaRepositoryProvider = savedMediaRepositoryProvider;
    this.imageLoaderProvider = imageLoaderProvider;
    this.shareManagerProvider = shareManagerProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(contextProvider.get(), preferencesRepositoryProvider.get(), statusRepositoryProvider.get(), savedMediaRepositoryProvider.get(), imageLoaderProvider.get(), shareManagerProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<Context> contextProvider,
      Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<StatusRepository> statusRepositoryProvider,
      Provider<SavedMediaRepository> savedMediaRepositoryProvider,
      Provider<ImageLoader> imageLoaderProvider, Provider<ShareManager> shareManagerProvider) {
    return new SettingsViewModel_Factory(contextProvider, preferencesRepositoryProvider, statusRepositoryProvider, savedMediaRepositoryProvider, imageLoaderProvider, shareManagerProvider);
  }

  public static SettingsViewModel newInstance(Context context,
      PreferencesRepository preferencesRepository, StatusRepository statusRepository,
      SavedMediaRepository savedMediaRepository, ImageLoader imageLoader,
      ShareManager shareManager) {
    return new SettingsViewModel(context, preferencesRepository, statusRepository, savedMediaRepository, imageLoader, shareManager);
  }
}
