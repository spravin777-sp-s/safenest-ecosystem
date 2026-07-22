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
public final class DeviceEventMonitor_Factory implements Factory<DeviceEventMonitor> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DeviceEventMonitor_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public DeviceEventMonitor get() {
    return newInstance(dbProvider.get());
  }

  public static DeviceEventMonitor_Factory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DeviceEventMonitor_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static DeviceEventMonitor_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new DeviceEventMonitor_Factory(dbProvider);
  }

  public static DeviceEventMonitor newInstance(SafeNestDatabase db) {
    return new DeviceEventMonitor(db);
  }
}
