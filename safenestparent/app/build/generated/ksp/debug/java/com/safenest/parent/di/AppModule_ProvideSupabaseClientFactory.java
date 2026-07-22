package com.safenest.parent.di;

import com.safenest.parent.data.remote.SupabaseManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideSupabaseClientFactory implements Factory<SupabaseClient> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  public AppModule_ProvideSupabaseClientFactory(Provider<SupabaseManager> supabaseManagerProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
  }

  @Override
  public SupabaseClient get() {
    return provideSupabaseClient(supabaseManagerProvider.get());
  }

  public static AppModule_ProvideSupabaseClientFactory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider) {
    return new AppModule_ProvideSupabaseClientFactory(Providers.asDaggerProvider(supabaseManagerProvider));
  }

  public static AppModule_ProvideSupabaseClientFactory create(
      Provider<SupabaseManager> supabaseManagerProvider) {
    return new AppModule_ProvideSupabaseClientFactory(supabaseManagerProvider);
  }

  public static SupabaseClient provideSupabaseClient(SupabaseManager supabaseManager) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSupabaseClient(supabaseManager));
  }
}
