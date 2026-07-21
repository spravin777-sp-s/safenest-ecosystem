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
public final class PlaySoundCommandHandler_Factory implements Factory<PlaySoundCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public PlaySoundCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public PlaySoundCommandHandler get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get());
  }

  public static PlaySoundCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new PlaySoundCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static PlaySoundCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new PlaySoundCommandHandler_Factory(contextProvider, supabaseRepoProvider);
  }

  public static PlaySoundCommandHandler newInstance(Context context,
      SupabaseRepository supabaseRepo) {
    return new PlaySoundCommandHandler(context, supabaseRepo);
  }
}
