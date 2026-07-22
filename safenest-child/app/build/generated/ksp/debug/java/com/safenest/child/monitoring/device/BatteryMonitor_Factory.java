package com.safenest.child.monitoring.device;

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
public final class BatteryMonitor_Factory implements Factory<BatteryMonitor> {
  @Override
  public BatteryMonitor get() {
    return newInstance();
  }

  public static BatteryMonitor_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static BatteryMonitor newInstance() {
    return new BatteryMonitor();
  }

  private static final class InstanceHolder {
    static final BatteryMonitor_Factory INSTANCE = new BatteryMonitor_Factory();
  }
}
