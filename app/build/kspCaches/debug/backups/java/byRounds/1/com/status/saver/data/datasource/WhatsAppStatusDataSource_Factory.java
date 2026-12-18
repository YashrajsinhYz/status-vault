package com.status.saver.data.datasource;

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
public final class WhatsAppStatusDataSource_Factory implements Factory<WhatsAppStatusDataSource> {
  private final Provider<Context> contextProvider;

  public WhatsAppStatusDataSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public WhatsAppStatusDataSource get() {
    return newInstance(contextProvider.get());
  }

  public static WhatsAppStatusDataSource_Factory create(Provider<Context> contextProvider) {
    return new WhatsAppStatusDataSource_Factory(contextProvider);
  }

  public static WhatsAppStatusDataSource newInstance(Context context) {
    return new WhatsAppStatusDataSource(context);
  }
}
