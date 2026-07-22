package com.safenest.child.monitoring.appusage;

import android.content.Context;
import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AppUsageMonitor_Factory implements Factory<AppUsageMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public AppUsageMonitor_Factory(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public AppUsageMonitor get() {
    return newInstance(contextProvider.get(), dbProvider.get());
  }

  public static AppUsageMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppUsageMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(dbProvider));
  }

  public static AppUsageMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    return new AppUsageMonitor_Factory(contextProvider, dbProvider);
  }

  public static AppUsageMonitor newInstance(Context context, SafeNestDatabase db) {
    return new AppUsageMonitor(context, db);
  }
}
