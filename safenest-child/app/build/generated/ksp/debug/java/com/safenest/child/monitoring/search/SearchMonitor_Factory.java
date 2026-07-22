package com.safenest.child.monitoring.search;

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
public final class SearchMonitor_Factory implements Factory<SearchMonitor> {
  @Override
  public SearchMonitor get() {
    return newInstance();
  }

  public static SearchMonitor_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SearchMonitor newInstance() {
    return new SearchMonitor();
  }

  private static final class InstanceHolder {
    static final SearchMonitor_Factory INSTANCE = new SearchMonitor_Factory();
  }
}
