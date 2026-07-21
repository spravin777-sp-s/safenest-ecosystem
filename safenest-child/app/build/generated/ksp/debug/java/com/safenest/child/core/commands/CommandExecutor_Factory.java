package com.safenest.child.core.commands;

import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Map;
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
public final class CommandExecutor_Factory implements Factory<CommandExecutor> {
  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<Map<String, CommandHandler>> commandHandlersProvider;

  public CommandExecutor_Factory(Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<Map<String, CommandHandler>> commandHandlersProvider) {
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.commandHandlersProvider = commandHandlersProvider;
  }

  @Override
  public CommandExecutor get() {
    return newInstance(supabaseRepoProvider.get(), commandHandlersProvider.get());
  }

  public static CommandExecutor_Factory create(
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<Map<String, CommandHandler>> commandHandlersProvider) {
    return new CommandExecutor_Factory(Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(commandHandlersProvider));
  }

  public static CommandExecutor_Factory create(Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<Map<String, CommandHandler>> commandHandlersProvider) {
    return new CommandExecutor_Factory(supabaseRepoProvider, commandHandlersProvider);
  }

  public static CommandExecutor newInstance(SupabaseRepository supabaseRepo,
      Map<String, CommandHandler> commandHandlers) {
    return new CommandExecutor(supabaseRepo, commandHandlers);
  }
}
