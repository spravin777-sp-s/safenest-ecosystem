package com.safenest.child.monitoring.location;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class LocationMonitor_Factory implements Factory<LocationMonitor> {
  @Override
  public LocationMonitor get() {
    return newInstance();
  }

  public static LocationMonitor_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static LocationMonitor newInstance() {
    return new LocationMonitor();
  }

  private static final class InstanceHolder {
    static final LocationMonitor_Factory INSTANCE = new LocationMonitor_Factory();
  }
}
