package com.safenest.child.monitoring.sms;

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
public final class SmsMonitor_Factory implements Factory<SmsMonitor> {
  @Override
  public SmsMonitor get() {
    return newInstance();
  }

  public static SmsMonitor_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SmsMonitor newInstance() {
    return new SmsMonitor();
  }

  private static final class InstanceHolder {
    static final SmsMonitor_Factory INSTANCE = new SmsMonitor_Factory();
  }
}
