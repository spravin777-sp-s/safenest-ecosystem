package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class ForceSyncCommandHandler_Factory implements Factory<ForceSyncCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public ForceSyncCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public ForceSyncCommandHandler get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get());
  }

  public static ForceSyncCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ForceSyncCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static ForceSyncCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ForceSyncCommandHandler_Factory(contextProvider, supabaseRepoProvider);
  }

  public static ForceSyncCommandHandler newInstance(Context context,
      SupabaseRepository supabaseRepo) {
    return new ForceSyncCommandHandler(context, supabaseRepo);
  }
}
