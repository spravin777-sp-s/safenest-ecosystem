package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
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
public final class ScreenRecordCommandHandler_Factory implements Factory<ScreenRecordCommandHandler> {
  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public ScreenRecordCommandHandler_Factory(Provider<SupabaseRepository> supabaseRepoProvider) {
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public ScreenRecordCommandHandler get() {
    return newInstance(supabaseRepoProvider.get());
  }

  public static ScreenRecordCommandHandler_Factory create(
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ScreenRecordCommandHandler_Factory(Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static ScreenRecordCommandHandler_Factory create(
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ScreenRecordCommandHandler_Factory(supabaseRepoProvider);
  }

  public static ScreenRecordCommandHandler newInstance(SupabaseRepository supabaseRepo) {
    return new ScreenRecordCommandHandler(supabaseRepo);
  }
}
