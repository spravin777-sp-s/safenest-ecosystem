package com.safenest.child.core.supabase;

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
public final class SupabaseRepository_Factory implements Factory<SupabaseRepository> {
  @Override
  public SupabaseRepository get() {
    return newInstance();
  }

  public static SupabaseRepository_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SupabaseRepository newInstance() {
    return new SupabaseRepository();
  }

  private static final class InstanceHolder {
    static final SupabaseRepository_Factory INSTANCE = new SupabaseRepository_Factory();
  }
}
