package com.safenest.child.core.enforcement;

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
public final class RulesManager_Factory implements Factory<RulesManager> {
  @Override
  public RulesManager get() {
    return newInstance();
  }

  public static RulesManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static RulesManager newInstance() {
    return new RulesManager();
  }

  private static final class InstanceHolder {
    static final RulesManager_Factory INSTANCE = new RulesManager_Factory();
  }
}
