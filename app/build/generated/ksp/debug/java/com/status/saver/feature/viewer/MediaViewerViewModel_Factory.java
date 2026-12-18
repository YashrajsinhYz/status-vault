package com.status.saver.feature.viewer;

import com.status.saver.domain.usecase.SaveStatus;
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
public final class MediaViewerViewModel_Factory implements Factory<MediaViewerViewModel> {
  private final Provider<SaveStatus> saveStatusUseCaseProvider;

  private final Provider<ShareManager> shareManagerProvider;

  public MediaViewerViewModel_Factory(Provider<SaveStatus> saveStatusUseCaseProvider,
      Provider<ShareManager> shareManagerProvider) {
    this.saveStatusUseCaseProvider = saveStatusUseCaseProvider;
    this.shareManagerProvider = shareManagerProvider;
  }

  @Override
  public MediaViewerViewModel get() {
    return newInstance(saveStatusUseCaseProvider.get(), shareManagerProvider.get());
  }

  public static MediaViewerViewModel_Factory create(Provider<SaveStatus> saveStatusUseCaseProvider,
      Provider<ShareManager> shareManagerProvider) {
    return new MediaViewerViewModel_Factory(saveStatusUseCaseProvider, shareManagerProvider);
  }

  public static MediaViewerViewModel newInstance(SaveStatus saveStatusUseCase,
      ShareManager shareManager) {
    return new MediaViewerViewModel(saveStatusUseCase, shareManager);
  }
}
