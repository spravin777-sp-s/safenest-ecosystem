package com.safenest.child.core.capture;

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
public final class ScreenCaptureManager_Factory implements Factory<ScreenCaptureManager> {
  @Override
  public ScreenCaptureManager get() {
    return newInstance();
  }

  public static ScreenCaptureManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ScreenCaptureManager newInstance() {
    return new ScreenCaptureManager();
  }

  private static final class InstanceHolder {
    static final ScreenCaptureManager_Factory INSTANCE = new ScreenCaptureManager_Factory();
  }
}
