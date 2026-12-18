package com.status.saver.platform.sharing;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ShareManager_Factory implements Factory<ShareManager> {
  private final Provider<Context> contextProvider;

  public ShareManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ShareManager get() {
    return newInstance(contextProvider.get());
  }

  public static ShareManager_Factory create(Provider<Context> contextProvider) {
    return new ShareManager_Factory(contextProvider);
  }

  public static ShareManager newInstance(Context context) {
    return new ShareManager(context);
  }
}
