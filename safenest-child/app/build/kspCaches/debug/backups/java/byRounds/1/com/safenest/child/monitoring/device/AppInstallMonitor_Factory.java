package com.safenest.child.monitoring.device;

import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AppInstallMonitor_Factory implements Factory<AppInstallMonitor> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppInstallMonitor_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppInstallMonitor get() {
    return newInstance(dbProvider.get());
  }

  public static AppInstallMonitor_Factory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppInstallMonitor_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppInstallMonitor_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppInstallMonitor_Factory(dbProvider);
  }

  public static AppInstallMonitor newInstance(SafeNestDatabase db) {
    return new AppInstallMonitor(db);
  }
}
