package com.safenest.child.alerts;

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
public final class SosManager_Factory implements Factory<SosManager> {
  @Override
  public SosManager get() {
    return newInstance();
  }

  public static SosManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SosManager newInstance() {
    return new SosManager();
  }

  private static final class InstanceHolder {
    static final SosManager_Factory INSTANCE = new SosManager_Factory();
  }
}
