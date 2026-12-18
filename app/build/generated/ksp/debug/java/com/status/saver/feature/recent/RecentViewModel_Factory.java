package com.status.saver.feature.recent;

import com.status.saver.domain.repository.StatusRepository;
import com.status.saver.domain.usecase.BulkSaveStatuses;
import com.status.saver.domain.usecase.SaveStatus;
import com.status.saver.domain.usecase.ScanStatuses;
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
public final class RecentViewModel_Factory implements Factory<RecentViewModel> {
  private final Provider<ScanStatuses> scanStatusesUseCaseProvider;

  private final Provider<SaveStatus> saveStatusUseCaseProvider;

  private final Provider<BulkSaveStatuses> bulkSaveStatusesUseCaseProvider;

  private final Provider<StatusRepository> statusRepositoryProvider;

  private final Provider<ShareManager> shareManagerProvider;

  public RecentViewModel_Factory(Provider<ScanStatuses> scanStatusesUseCaseProvider,
      Provider<SaveStatus> saveStatusUseCaseProvider,
      Provider<BulkSaveStatuses> bulkSaveStatusesUseCaseProvider,
      Provider<StatusRepository> statusRepositoryProvider,
      Provider<ShareManager> shareManagerProvider) {
    this.scanStatusesUseCaseProvider = scanStatusesUseCaseProvider;
    this.saveStatusUseCaseProvider = saveStatusUseCaseProvider;
    this.bulkSaveStatusesUseCaseProvider = bulkSaveStatusesUseCaseProvider;
    this.statusRepositoryProvider = statusRepositoryProvider;
    this.shareManagerProvider = shareManagerProvider;
  }

  @Override
  public RecentViewModel get() {
    return newInstance(scanStatusesUseCaseProvider.get(), saveStatusUseCaseProvider.get(), bulkSaveStatusesUseCaseProvider.get(), statusRepositoryProvider.get(), shareManagerProvider.get());
  }

  public static RecentViewModel_Factory create(Provider<ScanStatuses> scanStatusesUseCaseProvider,
      Provider<SaveStatus> saveStatusUseCaseProvider,
      Provider<BulkSaveStatuses> bulkSaveStatusesUseCaseProvider,
      Provider<StatusRepository> statusRepositoryProvider,
      Provider<ShareManager> shareManagerProvider) {
    return new RecentViewModel_Factory(scanStatusesUseCaseProvider, saveStatusUseCaseProvider, bulkSaveStatusesUseCaseProvider, statusRepositoryProvider, shareManagerProvider);
  }

  public static RecentViewModel newInstance(ScanStatuses scanStatusesUseCase,
      SaveStatus saveStatusUseCase, BulkSaveStatuses bulkSaveStatusesUseCase,
      StatusRepository statusRepository, ShareManager shareManager) {
    return new RecentViewModel(scanStatusesUseCase, saveStatusUseCase, bulkSaveStatusesUseCase, statusRepository, shareManager);
  }
}
