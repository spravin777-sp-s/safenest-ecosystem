package com.safenest.parent.data.sync;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class UltimateSyncManager_Factory implements Factory<UltimateSyncManager> {
  @Override
  public UltimateSyncManager get() {
    return newInstance();
  }

  public static UltimateSyncManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static UltimateSyncManager newInstance() {
    return new UltimateSyncManager();
  }

  private static final class InstanceHolder {
    static final UltimateSyncManager_Factory INSTANCE = new UltimateSyncManager_Factory();
  }
}
