package com.status.saver.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import coil.ImageLoader;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.status.saver.app.di.DatabaseModule_ProvideCollectionDaoFactory;
import com.status.saver.app.di.DatabaseModule_ProvideDatabaseFactory;
import com.status.saver.app.di.DatabaseModule_ProvideImageLoaderFactory;
import com.status.saver.app.di.DatabaseModule_ProvideSavedMediaDaoFactory;
import com.status.saver.core.datastore.PreferencesDataStore;
import com.status.saver.data.datasource.MediaStoreDataSource;
import com.status.saver.data.datasource.WhatsAppStatusDataSource;
import com.status.saver.data.local.dao.CollectionDao;
import com.status.saver.data.local.dao.SavedMediaDao;
import com.status.saver.data.local.database.StatusVaultDatabase;
import com.status.saver.data.repository.CollectionRepositoryImpl;
import com.status.saver.data.repository.PreferencesRepositoryImpl;
import com.status.saver.data.repository.SavedMediaRepositoryImpl;
import com.status.saver.data.repository.StatusRepositoryImpl;
import com.status.saver.domain.usecase.BulkSaveStatuses;
import com.status.saver.domain.usecase.DeleteSavedMedia;
import com.status.saver.domain.usecase.GetSavedMedia;
import com.status.saver.domain.usecase.SaveStatus;
import com.status.saver.domain.usecase.ScanStatuses;
import com.status.saver.feature.collections.CollectionsViewModel;
import com.status.saver.feature.collections.CollectionsViewModel_HiltModules;
import com.status.saver.feature.onboarding.OnboardingViewModel;
import com.status.saver.feature.onboarding.OnboardingViewModel_HiltModules;
import com.status.saver.feature.recent.RecentViewModel;
import com.status.saver.feature.recent.RecentViewModel_HiltModules;
import com.status.saver.feature.saved.SavedViewModel;
import com.status.saver.feature.saved.SavedViewModel_HiltModules;
import com.status.saver.feature.settings.SettingsViewModel;
import com.status.saver.feature.settings.SettingsViewModel_HiltModules;
import com.status.saver.feature.viewer.MediaViewerViewModel;
import com.status.saver.feature.viewer.MediaViewerViewModel_HiltModules;
import com.status.saver.platform.sharing.ShareManager;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerStatusVaultApp_HiltComponents_SingletonC {
  private DaggerStatusVaultApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public StatusVaultApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements StatusVaultApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements StatusVaultApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements StatusVaultApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements StatusVaultApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements StatusVaultApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements StatusVaultApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements StatusVaultApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public StatusVaultApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends StatusVaultApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends StatusVaultApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends StatusVaultApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends StatusVaultApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>builderWithExpectedSize(7).put(LazyClassKeyProvider.com_status_saver_feature_collections_CollectionsViewModel, CollectionsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_app_MainViewModel, MainViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_feature_viewer_MediaViewerViewModel, MediaViewerViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_feature_onboarding_OnboardingViewModel, OnboardingViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_feature_recent_RecentViewModel, RecentViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_feature_saved_SavedViewModel, SavedViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_status_saver_feature_settings_SettingsViewModel, SettingsViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_status_saver_feature_collections_CollectionsViewModel = "com.status.saver.feature.collections.CollectionsViewModel";

      static String com_status_saver_feature_saved_SavedViewModel = "com.status.saver.feature.saved.SavedViewModel";

      static String com_status_saver_feature_viewer_MediaViewerViewModel = "com.status.saver.feature.viewer.MediaViewerViewModel";

      static String com_status_saver_feature_recent_RecentViewModel = "com.status.saver.feature.recent.RecentViewModel";

      static String com_status_saver_app_MainViewModel = "com.status.saver.app.MainViewModel";

      static String com_status_saver_feature_onboarding_OnboardingViewModel = "com.status.saver.feature.onboarding.OnboardingViewModel";

      static String com_status_saver_feature_settings_SettingsViewModel = "com.status.saver.feature.settings.SettingsViewModel";

      @KeepFieldType
      CollectionsViewModel com_status_saver_feature_collections_CollectionsViewModel2;

      @KeepFieldType
      SavedViewModel com_status_saver_feature_saved_SavedViewModel2;

      @KeepFieldType
      MediaViewerViewModel com_status_saver_feature_viewer_MediaViewerViewModel2;

      @KeepFieldType
      RecentViewModel com_status_saver_feature_recent_RecentViewModel2;

      @KeepFieldType
      MainViewModel com_status_saver_app_MainViewModel2;

      @KeepFieldType
      OnboardingViewModel com_status_saver_feature_onboarding_OnboardingViewModel2;

      @KeepFieldType
      SettingsViewModel com_status_saver_feature_settings_SettingsViewModel2;
    }
  }

  private static final class ViewModelCImpl extends StatusVaultApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<CollectionsViewModel> collectionsViewModelProvider;

    private Provider<MainViewModel> mainViewModelProvider;

    private Provider<MediaViewerViewModel> mediaViewerViewModelProvider;

    private Provider<OnboardingViewModel> onboardingViewModelProvider;

    private Provider<RecentViewModel> recentViewModelProvider;

    private Provider<SavedViewModel> savedViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    private SaveStatus saveStatus() {
      return new SaveStatus(singletonCImpl.statusRepositoryImplProvider.get());
    }

    private ScanStatuses scanStatuses() {
      return new ScanStatuses(singletonCImpl.statusRepositoryImplProvider.get());
    }

    private BulkSaveStatuses bulkSaveStatuses() {
      return new BulkSaveStatuses(singletonCImpl.statusRepositoryImplProvider.get());
    }

    private GetSavedMedia getSavedMedia() {
      return new GetSavedMedia(singletonCImpl.savedMediaRepositoryImplProvider.get());
    }

    private DeleteSavedMedia deleteSavedMedia() {
      return new DeleteSavedMedia(singletonCImpl.savedMediaRepositoryImplProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.collectionsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.mainViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.mediaViewerViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.recentViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.savedViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(7).put(LazyClassKeyProvider.com_status_saver_feature_collections_CollectionsViewModel, ((Provider) collectionsViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_app_MainViewModel, ((Provider) mainViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_feature_viewer_MediaViewerViewModel, ((Provider) mediaViewerViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_feature_onboarding_OnboardingViewModel, ((Provider) onboardingViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_feature_recent_RecentViewModel, ((Provider) recentViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_feature_saved_SavedViewModel, ((Provider) savedViewModelProvider)).put(LazyClassKeyProvider.com_status_saver_feature_settings_SettingsViewModel, ((Provider) settingsViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_status_saver_feature_viewer_MediaViewerViewModel = "com.status.saver.feature.viewer.MediaViewerViewModel";

      static String com_status_saver_feature_saved_SavedViewModel = "com.status.saver.feature.saved.SavedViewModel";

      static String com_status_saver_feature_collections_CollectionsViewModel = "com.status.saver.feature.collections.CollectionsViewModel";

      static String com_status_saver_feature_recent_RecentViewModel = "com.status.saver.feature.recent.RecentViewModel";

      static String com_status_saver_app_MainViewModel = "com.status.saver.app.MainViewModel";

      static String com_status_saver_feature_settings_SettingsViewModel = "com.status.saver.feature.settings.SettingsViewModel";

      static String com_status_saver_feature_onboarding_OnboardingViewModel = "com.status.saver.feature.onboarding.OnboardingViewModel";

      @KeepFieldType
      MediaViewerViewModel com_status_saver_feature_viewer_MediaViewerViewModel2;

      @KeepFieldType
      SavedViewModel com_status_saver_feature_saved_SavedViewModel2;

      @KeepFieldType
      CollectionsViewModel com_status_saver_feature_collections_CollectionsViewModel2;

      @KeepFieldType
      RecentViewModel com_status_saver_feature_recent_RecentViewModel2;

      @KeepFieldType
      MainViewModel com_status_saver_app_MainViewModel2;

      @KeepFieldType
      SettingsViewModel com_status_saver_feature_settings_SettingsViewModel2;

      @KeepFieldType
      OnboardingViewModel com_status_saver_feature_onboarding_OnboardingViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.status.saver.feature.collections.CollectionsViewModel 
          return (T) new CollectionsViewModel(singletonCImpl.collectionRepositoryImplProvider.get());

          case 1: // com.status.saver.app.MainViewModel 
          return (T) new MainViewModel(singletonCImpl.preferencesRepositoryImplProvider.get(), singletonCImpl.statusRepositoryImplProvider.get());

          case 2: // com.status.saver.feature.viewer.MediaViewerViewModel 
          return (T) new MediaViewerViewModel(viewModelCImpl.saveStatus(), singletonCImpl.shareManagerProvider.get());

          case 3: // com.status.saver.feature.onboarding.OnboardingViewModel 
          return (T) new OnboardingViewModel(singletonCImpl.statusRepositoryImplProvider.get());

          case 4: // com.status.saver.feature.recent.RecentViewModel 
          return (T) new RecentViewModel(viewModelCImpl.scanStatuses(), viewModelCImpl.saveStatus(), viewModelCImpl.bulkSaveStatuses(), singletonCImpl.statusRepositoryImplProvider.get(), singletonCImpl.shareManagerProvider.get());

          case 5: // com.status.saver.feature.saved.SavedViewModel 
          return (T) new SavedViewModel(viewModelCImpl.getSavedMedia(), viewModelCImpl.deleteSavedMedia(), singletonCImpl.savedMediaRepositoryImplProvider.get(), singletonCImpl.preferencesRepositoryImplProvider.get(), singletonCImpl.shareManagerProvider.get());

          case 6: // com.status.saver.feature.settings.SettingsViewModel 
          return (T) new SettingsViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.preferencesRepositoryImplProvider.get(), singletonCImpl.statusRepositoryImplProvider.get(), singletonCImpl.savedMediaRepositoryImplProvider.get(), singletonCImpl.provideImageLoaderProvider.get(), singletonCImpl.shareManagerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends StatusVaultApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends StatusVaultApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends StatusVaultApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<ImageLoader> provideImageLoaderProvider;

    private Provider<StatusVaultDatabase> provideDatabaseProvider;

    private Provider<CollectionRepositoryImpl> collectionRepositoryImplProvider;

    private Provider<PreferencesDataStore> preferencesDataStoreProvider;

    private Provider<PreferencesRepositoryImpl> preferencesRepositoryImplProvider;

    private Provider<WhatsAppStatusDataSource> whatsAppStatusDataSourceProvider;

    private Provider<MediaStoreDataSource> mediaStoreDataSourceProvider;

    private Provider<StatusRepositoryImpl> statusRepositoryImplProvider;

    private Provider<ShareManager> shareManagerProvider;

    private Provider<SavedMediaRepositoryImpl> savedMediaRepositoryImplProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private CollectionDao collectionDao() {
      return DatabaseModule_ProvideCollectionDaoFactory.provideCollectionDao(provideDatabaseProvider.get());
    }

    private SavedMediaDao savedMediaDao() {
      return DatabaseModule_ProvideSavedMediaDaoFactory.provideSavedMediaDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideImageLoaderProvider = DoubleCheck.provider(new SwitchingProvider<ImageLoader>(singletonCImpl, 0));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<StatusVaultDatabase>(singletonCImpl, 2));
      this.collectionRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<CollectionRepositoryImpl>(singletonCImpl, 1));
      this.preferencesDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<PreferencesDataStore>(singletonCImpl, 4));
      this.preferencesRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<PreferencesRepositoryImpl>(singletonCImpl, 3));
      this.whatsAppStatusDataSourceProvider = DoubleCheck.provider(new SwitchingProvider<WhatsAppStatusDataSource>(singletonCImpl, 6));
      this.mediaStoreDataSourceProvider = DoubleCheck.provider(new SwitchingProvider<MediaStoreDataSource>(singletonCImpl, 7));
      this.statusRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<StatusRepositoryImpl>(singletonCImpl, 5));
      this.shareManagerProvider = DoubleCheck.provider(new SwitchingProvider<ShareManager>(singletonCImpl, 8));
      this.savedMediaRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<SavedMediaRepositoryImpl>(singletonCImpl, 9));
    }

    @Override
    public void injectStatusVaultApp(StatusVaultApp statusVaultApp) {
      injectStatusVaultApp2(statusVaultApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private StatusVaultApp injectStatusVaultApp2(StatusVaultApp instance) {
      StatusVaultApp_MembersInjector.injectImageLoader(instance, provideImageLoaderProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // coil.ImageLoader 
          return (T) DatabaseModule_ProvideImageLoaderFactory.provideImageLoader(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.status.saver.data.repository.CollectionRepositoryImpl 
          return (T) new CollectionRepositoryImpl(singletonCImpl.collectionDao());

          case 2: // com.status.saver.data.local.database.StatusVaultDatabase 
          return (T) DatabaseModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.status.saver.data.repository.PreferencesRepositoryImpl 
          return (T) new PreferencesRepositoryImpl(singletonCImpl.preferencesDataStoreProvider.get());

          case 4: // com.status.saver.core.datastore.PreferencesDataStore 
          return (T) new PreferencesDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 5: // com.status.saver.data.repository.StatusRepositoryImpl 
          return (T) new StatusRepositoryImpl(singletonCImpl.whatsAppStatusDataSourceProvider.get(), singletonCImpl.mediaStoreDataSourceProvider.get(), singletonCImpl.savedMediaDao(), singletonCImpl.preferencesDataStoreProvider.get());

          case 6: // com.status.saver.data.datasource.WhatsAppStatusDataSource 
          return (T) new WhatsAppStatusDataSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 7: // com.status.saver.data.datasource.MediaStoreDataSource 
          return (T) new MediaStoreDataSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // com.status.saver.platform.sharing.ShareManager 
          return (T) new ShareManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 9: // com.status.saver.data.repository.SavedMediaRepositoryImpl 
          return (T) new SavedMediaRepositoryImpl(singletonCImpl.savedMediaDao(), singletonCImpl.collectionDao(), singletonCImpl.mediaStoreDataSourceProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
