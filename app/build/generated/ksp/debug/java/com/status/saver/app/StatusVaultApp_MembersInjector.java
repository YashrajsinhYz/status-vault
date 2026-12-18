package com.status.saver.app;

import coil.ImageLoader;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class StatusVaultApp_MembersInjector implements MembersInjector<StatusVaultApp> {
  private final Provider<ImageLoader> imageLoaderProvider;

  public StatusVaultApp_MembersInjector(Provider<ImageLoader> imageLoaderProvider) {
    this.imageLoaderProvider = imageLoaderProvider;
  }

  public static MembersInjector<StatusVaultApp> create(Provider<ImageLoader> imageLoaderProvider) {
    return new StatusVaultApp_MembersInjector(imageLoaderProvider);
  }

  @Override
  public void injectMembers(StatusVaultApp instance) {
    injectImageLoader(instance, imageLoaderProvider.get());
  }

  @InjectedFieldSignature("com.status.saver.app.StatusVaultApp.imageLoader")
  public static void injectImageLoader(StatusVaultApp instance, ImageLoader imageLoader) {
    instance.imageLoader = imageLoader;
  }
}
