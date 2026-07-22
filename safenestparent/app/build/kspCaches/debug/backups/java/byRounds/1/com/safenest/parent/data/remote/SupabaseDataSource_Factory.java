package com.safenest.parent.data.remote;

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
public final class SupabaseDataSource_Factory implements Factory<SupabaseDataSource> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  public SupabaseDataSource_Factory(Provider<SupabaseManager> supabaseManagerProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
  }

  @Override
  public SupabaseDataSource get() {
    return newInstance(supabaseManagerProvider.get());
  }

  public static SupabaseDataSource_Factory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider) {
    return new SupabaseDataSource_Factory(Providers.asDaggerProvider(supabaseManagerProvider));
  }

  public static SupabaseDataSource_Factory create(
      Provider<SupabaseManager> supabaseManagerProvider) {
    return new SupabaseDataSource_Factory(supabaseManagerProvider);
  }

  public static SupabaseDataSource newInstance(SupabaseManager supabaseManager) {
    return new SupabaseDataSource(supabaseManager);
  }
}
