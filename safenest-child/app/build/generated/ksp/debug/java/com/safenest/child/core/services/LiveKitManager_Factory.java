package com.safenest.child.core.services;

import android.content.Context;
import com.safenest.child.core.supabase.SupabaseManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseManager> supabaseManagerProvider;

  public LiveKitManager_Factory(Provider<Context> contextProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    this.contextProvider = contextProvider;
    this.supabaseManagerProvider = supabaseManagerProvider;
  }

  @Override
  public LiveKitManager get() {
    return newInstance(contextProvider.get(), supabaseManagerProvider.get());
  }

  public static LiveKitManager_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider) {
    return new LiveKitManager_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseManagerProvider));
  }

  public static LiveKitManager_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    return new LiveKitManager_Factory(contextProvider, supabaseManagerProvider);
  }

  public static LiveKitManager newInstance(Context context, SupabaseManager supabaseManager) {
    return new LiveKitManager(context, supabaseManager);
  }
}
