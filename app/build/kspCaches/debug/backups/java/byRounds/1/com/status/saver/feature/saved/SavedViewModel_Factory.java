package com.status.saver.feature.saved;

import com.status.saver.domain.repository.PreferencesRepository;
import com.status.saver.domain.repository.SavedMediaRepository;
import com.status.saver.domain.usecase.DeleteSavedMedia;
import com.status.saver.domain.usecase.GetSavedMedia;
import com.status.saver.platform.sharing.ShareManager;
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
public final class SavedViewModel_Factory implements Factory<SavedViewModel> {
  private final Provider<GetSavedMedia> getSavedMediaProvider;

  private final Provider<DeleteSavedMedia> deleteSavedMediaProvider;

  private final Provider<SavedMediaRepository> savedMediaRepositoryProvider;

  private final Provider<PreferencesRepository> preferencesRepositoryProvider;

  private final Provider<ShareManager> shareManagerProvider;

  public SavedViewModel_Factory(Provider<GetSavedMedia> getSavedMediaProvider,
      Provider<DeleteSavedMedia> deleteSavedMediaProvider,
      Provider<SavedMediaRepository> savedMediaRepositoryProvider,
      Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<ShareManager> shareManagerProvider) {
    this.getSavedMediaProvider = getSavedMediaProvider;
    this.deleteSavedMediaProvider = deleteSavedMediaProvider;
    this.savedMediaRepositoryProvider = savedMediaRepositoryProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.shareManagerProvider = shareManagerProvider;
  }

  @Override
  public SavedViewModel get() {
    return newInstance(getSavedMediaProvider.get(), deleteSavedMediaProvider.get(), savedMediaRepositoryProvider.get(), preferencesRepositoryProvider.get(), shareManagerProvider.get());
  }

  public static SavedViewModel_Factory create(Provider<GetSavedMedia> getSavedMediaProvider,
      Provider<DeleteSavedMedia> deleteSavedMediaProvider,
      Provider<SavedMediaRepository> savedMediaRepositoryProvider,
      Provider<PreferencesRepository> preferencesRepositoryProvider,
      Provider<ShareManager> shareManagerProvider) {
    return new SavedViewModel_Factory(getSavedMediaProvider, deleteSavedMediaProvider, savedMediaRepositoryProvider, preferencesRepositoryProvider, shareManagerProvider);
  }

  public static SavedViewModel newInstance(GetSavedMedia getSavedMedia,
      DeleteSavedMedia deleteSavedMedia, SavedMediaRepository savedMediaRepository,
      PreferencesRepository preferencesRepository, ShareManager shareManager) {
    return new SavedViewModel(getSavedMedia, deleteSavedMedia, savedMediaRepository, preferencesRepository, shareManager);
  }
}
