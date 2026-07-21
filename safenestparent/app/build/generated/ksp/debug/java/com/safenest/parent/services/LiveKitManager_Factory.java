package com.safenest.parent.services;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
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
public final class LiveKitManager_Factory implements Factory<LiveKitManager> {
  private final Provider<SupabaseClient> supabaseClientProvider;

  public LiveKitManager_Factory(Provider<SupabaseClient> supabaseClientProvider) {
    this.supabaseClientProvider = supabaseClientProvider;
  }

  @Override
  public LiveKitManager get() {
    return newInstance(supabaseClientProvider.get());
  }

  public static LiveKitManager_Factory create(
      javax.inject.Provider<SupabaseClient> supabaseClientProvider) {
    return new LiveKitManager_Factory(Providers.asDaggerProvider(supabaseClientProvider));
  }

  public static LiveKitManager_Factory create(Provider<SupabaseClient> supabaseClientProvider) {
    return new LiveKitManager_Factory(supabaseClientProvider);
  }

  public static LiveKitManager newInstance(SupabaseClient supabaseClient) {
    return new LiveKitManager(supabaseClient);
  }
}
