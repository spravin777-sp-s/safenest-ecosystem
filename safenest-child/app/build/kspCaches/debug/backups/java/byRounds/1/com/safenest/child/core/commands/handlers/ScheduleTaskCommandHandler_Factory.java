package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.commands.CommandExecutor;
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
public final class ScheduleTaskCommandHandler_Factory implements Factory<ScheduleTaskCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<CommandExecutor> commandExecutorProvider;

  public ScheduleTaskCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<CommandExecutor> commandExecutorProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.commandExecutorProvider = commandExecutorProvider;
  }

  @Override
  public ScheduleTaskCommandHandler get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get(), commandExecutorProvider);
  }

  public static ScheduleTaskCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<CommandExecutor> commandExecutorProvider) {
    return new ScheduleTaskCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(commandExecutorProvider));
  }

  public static ScheduleTaskCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<CommandExecutor> commandExecutorProvider) {
    return new ScheduleTaskCommandHandler_Factory(contextProvider, supabaseRepoProvider, commandExecutorProvider);
  }

  public static ScheduleTaskCommandHandler newInstance(Context context,
      SupabaseRepository supabaseRepo,
      javax.inject.Provider<CommandExecutor> commandExecutorProvider) {
    return new ScheduleTaskCommandHandler(context, supabaseRepo, commandExecutorProvider);
  }
}
